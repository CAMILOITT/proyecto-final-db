BEGIN;

CREATE TEMP TABLE tmp_entregas_keep ON COMMIT DROP AS
WITH ranked AS (
  SELECT e.id_entrega,
         e.id_factura,
         ROW_NUMBER() OVER (
           PARTITION BY e.id_factura
           ORDER BY e.ent_fechahora DESC, e.id_entrega DESC
         ) rn
  FROM public.entregas e
)
SELECT id_entrega, id_factura
FROM ranked
WHERE rn = 1;

CREATE TEMP TABLE tmp_entregas_dup ON COMMIT DROP AS
WITH ranked AS (
  SELECT e.id_entrega,
         e.id_factura,
         ROW_NUMBER() OVER (
           PARTITION BY e.id_factura
           ORDER BY e.ent_fechahora DESC, e.id_entrega DESC
         ) rn
  FROM public.entregas e
)
SELECT id_entrega, id_factura
FROM ranked
WHERE rn > 1;

UPDATE public.productos p
SET pro_qty_egresos = p.pro_qty_egresos - d.cant,
    pro_saldo_final = p.pro_saldo_final + d.cant
FROM (
  SELECT id_producto, SUM(pxe_cantidad) AS cant
  FROM public.proxent
  WHERE id_entrega IN (SELECT id_entrega FROM tmp_entregas_dup)
  GROUP BY id_producto
) d
WHERE p.id_producto = d.id_producto;

DELETE FROM public.proxent
WHERE id_entrega IN (SELECT id_entrega FROM tmp_entregas_dup);

DELETE FROM public.entregas
WHERE id_entrega IN (SELECT id_entrega FROM tmp_entregas_dup);

DELETE FROM public.proxent
WHERE id_entrega IN (
  SELECT e.id_entrega
  FROM public.entregas e
  JOIN public.facturas f ON f.id_factura = e.id_factura
  WHERE f.estado_fac IN ('APR', 'ACT')
);

INSERT INTO public.proxent (id_entrega, id_producto, pxe_cantidad, pxe_qty_entregada, estado_pxe)
SELECT e.id_entrega, d.id_producto, d.pxf_cantidad, 0, 'PEN'
FROM public.entregas e
JOIN public.facturas f ON f.id_factura = e.id_factura
JOIN public.proxfac d ON d.id_factura = e.id_factura
WHERE f.estado_fac IN ('APR', 'ACT');

UPDATE public.entregas e
SET ent_num_produc = (
      SELECT COUNT(*)
      FROM public.proxfac p
      WHERE p.id_factura = e.id_factura
    ),
    ent_descripcion = 'Entrega pendiente de ' || e.id_factura
WHERE EXISTS (
  SELECT 1
  FROM public.facturas f
  WHERE f.id_factura = e.id_factura
    AND f.estado_fac IN ('APR', 'ACT')
);

DELETE FROM public.ctaxasi
WHERE id_asiento IN (
  SELECT a.id_asiento
  FROM public.asientos a
  JOIN public.facturas f ON a.asi_descripcion = 'Factura ' || f.id_factura
  WHERE f.id_asiento IS NOT NULL
    AND a.id_asiento <> f.id_asiento
);

DELETE FROM public.asientos a
USING public.facturas f
WHERE a.asi_descripcion = 'Factura ' || f.id_factura
  AND f.id_asiento IS NOT NULL
  AND a.id_asiento <> f.id_asiento
  AND NOT EXISTS (SELECT 1 FROM public.facturas fx WHERE fx.id_asiento = a.id_asiento)
  AND NOT EXISTS (SELECT 1 FROM public.compras cx WHERE cx.id_asiento = a.id_asiento)
  AND NOT EXISTS (SELECT 1 FROM public.ajustes ax WHERE ax.id_asiento = a.id_asiento)
  AND NOT EXISTS (SELECT 1 FROM public.pagos px WHERE px.id_asiento = a.id_asiento);

DELETE FROM public.ctaxasi c
WHERE EXISTS (
  SELECT 1
  FROM public.facturas f
  WHERE f.id_asiento = c.id_asiento
    AND f.estado_fac IN ('APR', 'ACT')
);

UPDATE public.asientos a
SET asi_descripcion = 'Factura ' || f.id_factura,
    asi_fechahora = COALESCE(f.fac_fecha_hora, a.asi_fechahora),
    asi_total_debe = COALESCE(f.fac_subtotal,0) + COALESCE(f.fac_iva,0) + COALESCE(t.costo,0),
    asi_total_haber = COALESCE(f.fac_subtotal,0) + COALESCE(f.fac_iva,0) + COALESCE(t.costo,0),
    estado_asi = 'PEN'
FROM public.facturas f
LEFT JOIN LATERAL (
  SELECT COALESCE(SUM(d.pxf_cantidad * p.pro_valor_compra), 0) AS costo
  FROM public.proxfac d
  JOIN public.productos p ON p.id_producto = d.id_producto
  WHERE d.id_factura = f.id_factura
) t ON TRUE
WHERE a.id_asiento = f.id_asiento
  AND f.estado_fac IN ('APR', 'ACT');

INSERT INTO public.ctaxasi (id_asiento, cxa_linea, id_cuenta, cxa_debe, cxa_haber, estado_cxa)
SELECT f.id_asiento, 1, '1.01.02.01', COALESCE(f.fac_subtotal,0) + COALESCE(f.fac_iva,0), 0, 'ACT'
FROM public.facturas f
WHERE f.id_asiento IS NOT NULL
  AND f.estado_fac IN ('APR', 'ACT')
  AND EXISTS (SELECT 1 FROM public.cuentas c WHERE c.id_cuenta = '1.01.02.01')
UNION ALL
SELECT f.id_asiento, 2, '4.01.01', 0, COALESCE(f.fac_subtotal,0), 'ACT'
FROM public.facturas f
WHERE f.id_asiento IS NOT NULL
  AND f.estado_fac IN ('APR', 'ACT')
  AND EXISTS (SELECT 1 FROM public.cuentas c WHERE c.id_cuenta = '4.01.01')
UNION ALL
SELECT f.id_asiento, 3, '2.01.07.01', 0, COALESCE(f.fac_iva,0), 'ACT'
FROM public.facturas f
WHERE f.id_asiento IS NOT NULL
  AND f.estado_fac IN ('APR', 'ACT')
  AND COALESCE(f.fac_iva,0) > 0
  AND EXISTS (SELECT 1 FROM public.cuentas c WHERE c.id_cuenta = '2.01.07.01')
UNION ALL
SELECT f.id_asiento, 4, '5.01.01', COALESCE(t.costo,0), 0, 'ACT'
FROM public.facturas f
JOIN LATERAL (
  SELECT COALESCE(SUM(d.pxf_cantidad * p.pro_valor_compra), 0) AS costo
  FROM public.proxfac d
  JOIN public.productos p ON p.id_producto = d.id_producto
  WHERE d.id_factura = f.id_factura
) t ON TRUE
WHERE f.id_asiento IS NOT NULL
  AND f.estado_fac IN ('APR', 'ACT')
  AND COALESCE(t.costo,0) > 0
  AND EXISTS (SELECT 1 FROM public.cuentas c WHERE c.id_cuenta = '5.01.01')
UNION ALL
SELECT f.id_asiento, 5, '1.01.03.01', 0, COALESCE(t.costo,0), 'ACT'
FROM public.facturas f
JOIN LATERAL (
  SELECT COALESCE(SUM(d.pxf_cantidad * p.pro_valor_compra), 0) AS costo
  FROM public.proxfac d
  JOIN public.productos p ON p.id_producto = d.id_producto
  WHERE d.id_factura = f.id_factura
) t ON TRUE
WHERE f.id_asiento IS NOT NULL
  AND f.estado_fac IN ('APR', 'ACT')
  AND COALESCE(t.costo,0) > 0
  AND EXISTS (SELECT 1 FROM public.cuentas c WHERE c.id_cuenta = '1.01.03.01');

CREATE UNIQUE INDEX IF NOT EXISTS uq_entregas_id_factura ON public.entregas(id_factura);

COMMIT;
