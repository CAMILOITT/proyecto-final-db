-- Autor: Camilo Torres
-- 05_procedimientos_y_triggers.sql - Procedimientos y Triggers
-- Única excepción de mezcla: primero PROCEDIMIENTOS, luego TRIGGERS. Separado por módulo.

SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;

-- ============================================================
--                      PROCEDIMIENTOS
-- ============================================================

-- -------------------
--       inventario
-- -------------------

CREATE OR REPLACE PROCEDURE public.sp_aprobar_ajuste(p_id_ajuste character varying)
LANGUAGE plpgsql
AS $$
DECLARE
  v_estado character varying(3);
  v_usuario character varying(20);
  v_asiento character varying(10);
  v_debe numeric(15,5) := 0;
  v_haber numeric(15,5) := 0;
BEGIN
  SELECT estado_aju, id_usuario INTO v_estado, v_usuario
    FROM public.ajustes WHERE id_ajuste = p_id_ajuste FOR UPDATE;
  IF NOT FOUND THEN RAISE EXCEPTION 'Ajuste no encontrado'; END IF;
  IF v_estado <> 'ABI' THEN RAISE EXCEPTION 'Solo se pueden aprobar ajustes abiertos'; END IF;
  IF NOT EXISTS (SELECT 1 FROM public.proxaju WHERE id_ajuste = p_id_ajuste) THEN
    RAISE EXCEPTION 'El ajuste no tiene líneas';
  END IF;

  UPDATE public.productos p
     SET pro_qty_ajustes = p.pro_qty_ajustes + ABS(d.cantidad),
         pro_saldo_final = p.pro_saldo_final + d.cantidad
    FROM (
      SELECT id_producto, SUM(pxa_qty_ajustada - pxa_cantidad)::integer AS cantidad
      FROM public.proxaju WHERE id_ajuste = p_id_ajuste GROUP BY id_producto
    ) d
   WHERE p.id_producto = d.id_producto;

  UPDATE public.ajustes SET estado_aju = 'APR' WHERE id_ajuste = p_id_ajuste;
  UPDATE public.proxaju SET estado_pxa = 'APR', pxa_qty_ajustada =
    CASE WHEN pxa_qty_ajustada >= 0 THEN pxa_qty_ajustada ELSE pxa_qty_ajustada END
   WHERE id_ajuste = p_id_ajuste;

  SELECT SUM(ABS(a.pxa_qty_ajustada - a.pxa_cantidad) * p.pro_valor_compra)
    INTO v_haber FROM public.proxaju a
    JOIN public.productos p ON p.id_producto = a.id_producto
   WHERE a.id_ajuste = p_id_ajuste;
  v_debe := COALESCE(v_haber, 0);
  v_asiento := public.fn_siguiente_codigo('asientos', 'id_asiento', 'ASI');

  INSERT INTO public.asientos (
    id_asiento, id_usuario, asi_descripcion, asi_fechahora,
    asi_total_debe, asi_total_haber, estado_asi
  ) VALUES (
    v_asiento, COALESCE(v_usuario, 'admin'), 'Ajuste de inventario ' || p_id_ajuste,
    CURRENT_TIMESTAMP, v_debe, v_haber, 'PEN'
  );

  INSERT INTO public.ctaxasi (
    id_asiento, cxa_linea, id_cuenta, cxa_debe, cxa_haber, estado_cxa
  )
  SELECT v_asiento, 1, '5.02.01', v_debe, 0, 'ACT'
  WHERE EXISTS (SELECT 1 FROM public.cuentas WHERE id_cuenta = '5.02.01')
  UNION ALL
  SELECT v_asiento, 2, '1.01.01', 0, v_haber, 'ACT'
  WHERE EXISTS (SELECT 1 FROM public.cuentas WHERE id_cuenta = '1.01.01');

  UPDATE public.ajustes SET id_asiento = v_asiento WHERE id_ajuste = p_id_ajuste;
END;
$$;;

-- -------------------
--       compras
-- -------------------

CREATE OR REPLACE PROCEDURE public.sp_guardar_avance_recepcion(
  p_id_recibo character varying,
  p_cantidades jsonb,
  p_motivo character varying
)
LANGUAGE plpgsql
AS $$
DECLARE
  v_estado character varying(3);
BEGIN
  SELECT estado_rec INTO v_estado FROM public.recepciones WHERE id_recibo = p_id_recibo FOR UPDATE;
  IF NOT FOUND THEN RAISE EXCEPTION 'Recepción no encontrada'; END IF;
  IF v_estado <> 'PEN' THEN RAISE EXCEPTION 'La recepción ya fue procesada'; END IF;
  IF p_cantidades IS NULL OR jsonb_typeof(p_cantidades) <> 'array' THEN
    RAISE EXCEPTION 'El detalle de cantidades debe ser una lista';
  END IF;
  IF jsonb_array_length(p_cantidades) = 0
     OR jsonb_array_length(p_cantidades) <> (
       SELECT COUNT(*) FROM public.proxrec WHERE id_recibo = p_id_recibo
     ) THEN RAISE EXCEPTION 'El detalle de cantidades está incompleto'; END IF;
  IF EXISTS (
    SELECT 1
      FROM jsonb_to_recordset(p_cantidades) d(id_producto varchar, cantidad integer)
      LEFT JOIN public.proxrec r
        ON r.id_recibo = p_id_recibo AND r.id_producto = d.id_producto
     WHERE d.id_producto IS NULL OR d.cantidad IS NULL OR d.cantidad < 0
        OR r.id_producto IS NULL OR d.cantidad > r.pxr_cantidad
  ) THEN RAISE EXCEPTION 'Cantidad recibida inválida'; END IF;

  UPDATE public.proxrec r SET pxr_qty_recibida = d.cantidad
    FROM jsonb_to_recordset(p_cantidades) d(id_producto varchar, cantidad integer)
   WHERE r.id_recibo = p_id_recibo AND r.id_producto = d.id_producto;

  UPDATE public.recepciones
     SET rec_descripcion = NULLIF(BTRIM(p_motivo),'')
   WHERE id_recibo=p_id_recibo;
END;
$$;;

CREATE OR REPLACE PROCEDURE public.sp_confirmar_recepcion(
  p_id_recibo character varying,
  p_cantidades jsonb,
  p_motivo character varying
)
LANGUAGE plpgsql
AS $$
DECLARE
  v_estado character varying(3);
BEGIN
  CALL public.sp_guardar_avance_recepcion(p_id_recibo,p_cantidades,p_motivo);
  SELECT estado_rec INTO v_estado FROM public.recepciones WHERE id_recibo=p_id_recibo FOR UPDATE;
  IF EXISTS (SELECT 1 FROM public.proxrec
             WHERE id_recibo=p_id_recibo AND pxr_qty_recibida<>pxr_cantidad)
     AND NULLIF(BTRIM(p_motivo),'') IS NULL THEN
    RAISE EXCEPTION 'Indique el motivo de cada diferencia para confirmar la recepción';
  END IF;
  UPDATE public.productos p
     SET pro_qty_ingresos=p.pro_qty_ingresos+d.pxr_qty_recibida,
         pro_saldo_final=p.pro_saldo_final+d.pxr_qty_recibida
    FROM public.proxrec d
   WHERE d.id_recibo=p_id_recibo AND p.id_producto=d.id_producto;
  UPDATE public.recepciones SET estado_rec='REC' WHERE id_recibo=p_id_recibo;
  UPDATE public.proxrec SET estado_pxr='REC' WHERE id_recibo=p_id_recibo;
END;
$$;;

CREATE OR REPLACE PROCEDURE public.sp_cancelar_recepcion(
  p_id_recibo character varying,
  p_motivo character varying
)
LANGUAGE plpgsql
AS $$
BEGIN
  UPDATE public.recepciones SET estado_rec='CAN',rec_descripcion=NULLIF(BTRIM(p_motivo),'')
   WHERE id_recibo=p_id_recibo AND estado_rec='PEN';
  IF NOT FOUND THEN RAISE EXCEPTION 'La recepción no existe o ya fue procesada'; END IF;
  UPDATE public.proxrec SET estado_pxr='CAN' WHERE id_recibo=p_id_recibo;
END;
$$;;

DROP FUNCTION IF EXISTS public.sp_crear_orden_compra(character varying, character varying, date, jsonb, character varying);
CREATE OR REPLACE FUNCTION public.sp_crear_orden_compra(
    p_id_proveedor character varying,
    p_id_bodega character varying,
    p_fecha_entrega date,
    p_detalles jsonb,
    p_usuario character varying
)
RETURNS character varying(10)
LANGUAGE plpgsql
AS $$
DECLARE
    v_numero integer;
    v_id_compra character varying(10);
    v_subtotal numeric(15, 2);
    v_iva numeric(15, 2);
BEGIN
    IF p_detalles IS NULL OR jsonb_typeof(p_detalles) <> 'array' THEN
        RAISE EXCEPTION 'Las líneas de la orden no tienen un formato válido.';
    END IF;

    IF jsonb_array_length(p_detalles) = 0 THEN
        RAISE EXCEPTION 'La orden debe tener al menos una línea.';
    END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM public.proveedores p
        WHERE p.id_proveedor = p_id_proveedor
          AND p.estado_prv = 'ACT'
    ) THEN
        RAISE EXCEPTION 'El proveedor no existe o no está activo.';
    END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM public.bodegas b
        WHERE b.id_bodega = p_id_bodega
          AND b.estado_bod = 'ACT'
    ) THEN
        RAISE EXCEPTION 'La bodega no existe o no está activa.';
    END IF;

    IF EXISTS (
        SELECT 1
        FROM jsonb_to_recordset(p_detalles) AS d(
            id_producto character varying(10),
            cantidad integer,
            valor numeric
        )
        LEFT JOIN public.productos p
               ON p.id_producto = d.id_producto
              AND p.estado_prod = 'ACT'
        WHERE d.id_producto IS NULL
           OR d.cantidad IS NULL
           OR d.cantidad <= 0
           OR d.valor IS NULL
           OR d.valor < 0
           OR p.id_producto IS NULL
    ) THEN
        RAISE EXCEPTION 'Una línea contiene un producto inactivo o datos inválidos.';
    END IF;

    IF EXISTS (
        SELECT d.id_producto
        FROM jsonb_to_recordset(p_detalles) AS d(
            id_producto character varying(10),
            cantidad integer,
            valor numeric
        )
        GROUP BY d.id_producto
        HAVING COUNT(*) > 1
    ) THEN
        RAISE EXCEPTION 'No se puede repetir un producto en la orden.';
    END IF;

    SELECT ROUND(SUM(d.cantidad * d.valor), 2),
           ROUND(SUM(
               CASE WHEN p.pro_grava_iva
                    THEN d.cantidad * d.valor * 0.15
                    ELSE 0
               END
           ), 2)
      INTO v_subtotal, v_iva
      FROM jsonb_to_recordset(p_detalles) AS d(
          id_producto character varying(10),
          cantidad integer,
          valor numeric
      )
      JOIN public.productos p ON p.id_producto = d.id_producto;

    PERFORM pg_advisory_xact_lock(hashtext('ordenes_compra_id'));

    SELECT COALESCE(MAX(SUBSTRING(c.id_compra FROM 3)::integer), 0) + 1
      INTO v_numero
      FROM public.compras c
     WHERE c.id_compra ~ '^OC[0-9]+$';

    v_id_compra := 'OC' || LPAD(v_numero::text, 4, '0');

    INSERT INTO public.compras (
        id_compra,
        id_proveedor,
        id_bodega,
        oc_fecha_entrega,
        oc_subtotal,
        oc_iva,
        estado_oc
    )
    VALUES (v_id_compra, p_id_proveedor, p_id_bodega, p_fecha_entrega,
            v_subtotal, v_iva, 'ABI');

    INSERT INTO public.proxoc (
        id_compra,
        id_producto,
        pxo_cantidad,
        pxo_valor,
        estado_pxoc
    )
    SELECT v_id_compra, d.id_producto, d.cantidad, d.valor, 'ABI'
    FROM jsonb_to_recordset(p_detalles) AS d(
        id_producto character varying(10),
        cantidad integer,
        valor numeric
    );

    PERFORM public.fn_registrar_log_compra(
        p_usuario,
        'INSERT',
        'Orden de compra ' || v_id_compra || ' creada'
    );

    RETURN v_id_compra;
END;
$$;;

CREATE OR REPLACE PROCEDURE public.sp_actualizar_orden_compra(
    p_id_compra character varying,
    p_id_proveedor character varying,
    p_id_bodega character varying,
    p_fecha_entrega date,
    p_detalles jsonb,
    p_usuario character varying
)
LANGUAGE plpgsql
AS $$
DECLARE
    v_estado character varying(3);
    v_subtotal numeric(15, 2);
    v_iva numeric(15, 2);
BEGIN
    SELECT c.estado_oc
      INTO v_estado
      FROM public.compras c
     WHERE c.id_compra = p_id_compra
     FOR UPDATE;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'No existe la orden de compra %.', p_id_compra;
    END IF;
    IF v_estado <> 'ABI' THEN
        RAISE EXCEPTION 'Solo se pueden modificar órdenes abiertas.';
    END IF;
    IF p_detalles IS NULL OR jsonb_typeof(p_detalles) <> 'array'
       OR jsonb_array_length(p_detalles) = 0 THEN
        RAISE EXCEPTION 'La orden debe tener al menos una línea válida.';
    END IF;
    IF NOT EXISTS (
        SELECT 1 FROM public.proveedores p
        WHERE p.id_proveedor = p_id_proveedor AND p.estado_prv = 'ACT'
    ) THEN
        RAISE EXCEPTION 'El proveedor no existe o no está activo.';
    END IF;
    IF NOT EXISTS (
        SELECT 1 FROM public.bodegas b
        WHERE b.id_bodega = p_id_bodega AND b.estado_bod = 'ACT'
    ) THEN
        RAISE EXCEPTION 'La bodega no existe o no está activa.';
    END IF;
    IF EXISTS (
        SELECT 1
        FROM jsonb_to_recordset(p_detalles) AS d(
            id_producto character varying(10), cantidad integer, valor numeric
        )
        LEFT JOIN public.productos p
          ON p.id_producto = d.id_producto AND p.estado_prod = 'ACT'
        WHERE d.id_producto IS NULL OR d.cantidad IS NULL OR d.cantidad <= 0
           OR d.valor IS NULL OR d.valor < 0 OR p.id_producto IS NULL
    ) THEN
        RAISE EXCEPTION 'Una línea contiene un producto inactivo o datos inválidos.';
    END IF;
    IF EXISTS (
        SELECT d.id_producto
        FROM jsonb_to_recordset(p_detalles) AS d(
            id_producto character varying(10), cantidad integer, valor numeric
        )
        GROUP BY d.id_producto
        HAVING COUNT(*) > 1
    ) THEN
        RAISE EXCEPTION 'No se puede repetir un producto en la orden.';
    END IF;

    SELECT ROUND(SUM(d.cantidad * d.valor), 2),
           ROUND(SUM(CASE WHEN p.pro_grava_iva
                          THEN d.cantidad * d.valor * 0.15 ELSE 0 END), 2)
      INTO v_subtotal, v_iva
      FROM jsonb_to_recordset(p_detalles) AS d(
          id_producto character varying(10), cantidad integer, valor numeric
      )
      JOIN public.productos p ON p.id_producto = d.id_producto;

    UPDATE public.compras
       SET id_proveedor = p_id_proveedor,
           id_bodega = p_id_bodega,
           oc_fecha_entrega = p_fecha_entrega,
           oc_subtotal = v_subtotal,
           oc_iva = v_iva
     WHERE id_compra = p_id_compra;

    DELETE FROM public.proxoc WHERE id_compra = p_id_compra;
    INSERT INTO public.proxoc (
        id_compra, id_producto, pxo_cantidad, pxo_valor, estado_pxoc
    )
    SELECT p_id_compra, d.id_producto, d.cantidad, d.valor, 'ABI'
    FROM jsonb_to_recordset(p_detalles) AS d(
        id_producto character varying(10), cantidad integer, valor numeric
    );

    PERFORM public.fn_registrar_log_compra(
        p_usuario, 'UPDATE', 'Orden de compra ' || p_id_compra || ' actualizada'
    );
END;
$$;;

CREATE OR REPLACE PROCEDURE public.sp_anular_orden_compra(
    p_id_compra character varying,
    p_usuario character varying
)
LANGUAGE plpgsql
AS $$
DECLARE
    v_estado character varying(3);
BEGIN
    SELECT c.estado_oc
      INTO v_estado
      FROM public.compras c
     WHERE c.id_compra = p_id_compra
     FOR UPDATE;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'No existe la orden de compra %.', p_id_compra;
    END IF;

    IF v_estado <> 'ABI' THEN
        RAISE EXCEPTION 'Solo se pueden anular órdenes abiertas.';
    END IF;

    UPDATE public.compras
       SET estado_oc = 'ANU'
     WHERE id_compra = p_id_compra;

    UPDATE public.proxoc
       SET estado_pxoc = 'ANU'
     WHERE id_compra = p_id_compra;

    PERFORM public.fn_registrar_log_compra(
        p_usuario,
        'ANULAR',
        'Orden de compra ' || p_id_compra || ' anulada'
    );
END;
$$;;

CREATE OR REPLACE PROCEDURE public.sp_aprobar_orden_compra(
    p_id_compra character varying,
    p_usuario character varying
)
LANGUAGE plpgsql
AS $$
DECLARE
    v_estado character varying(3);
    v_lineas integer;
    v_recibo character varying(10);
    v_asiento character varying(10);
    v_subtotal numeric(15,5);
    v_iva numeric(15,5);
    v_fecha_compra timestamp without time zone;
BEGIN
    SELECT c.estado_oc
      INTO v_estado
      FROM public.compras c
     WHERE c.id_compra = p_id_compra
     FOR UPDATE;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'No existe la orden de compra %.', p_id_compra;
    END IF;

    IF v_estado <> 'ABI' THEN
        RAISE EXCEPTION 'Solo se pueden aprobar órdenes abiertas.';
    END IF;

    SELECT COUNT(*)::integer
      INTO v_lineas
      FROM public.proxoc d
     WHERE d.id_compra = p_id_compra
       AND d.pxo_cantidad > 0
       AND d.pxo_valor >= 0;
    IF v_lineas = 0 THEN
        RAISE EXCEPTION 'No se puede aprobar una orden sin productos válidos.';
    END IF;
    IF EXISTS (
        SELECT 1
        FROM public.proxoc d
        LEFT JOIN public.productos p
          ON p.id_producto = d.id_producto AND p.estado_prod = 'ACT'
        WHERE d.id_compra = p_id_compra
          AND (p.id_producto IS NULL OR d.pxo_cantidad <= 0 OR d.pxo_valor < 0)
    ) THEN
        RAISE EXCEPTION 'La orden contiene productos inactivos o líneas inválidas.';
    END IF;

    UPDATE public.compras
       SET estado_oc = 'APR'
     WHERE id_compra = p_id_compra;

    UPDATE public.proxoc
       SET estado_pxoc = 'APR'
     WHERE id_compra = p_id_compra;

    SELECT oc_fecha_hora
      INTO v_fecha_compra
      FROM public.compras
     WHERE id_compra = p_id_compra;

    SELECT ROUND(SUM(d.pxo_cantidad*d.pxo_valor),2),
           ROUND(SUM(CASE WHEN p.pro_grava_iva THEN d.pxo_cantidad*d.pxo_valor*0.15 ELSE 0 END),2)
      INTO v_subtotal, v_iva
      FROM public.proxoc d
      JOIN public.productos p ON p.id_producto = d.id_producto
     WHERE d.id_compra = p_id_compra;
    UPDATE public.compras SET oc_subtotal = v_subtotal, oc_iva = v_iva WHERE id_compra = p_id_compra;

    SELECT COALESCE(MAX(CAST(SUBSTRING(id_recibo FROM 4) AS BIGINT)), 0) + 1
      INTO v_lineas FROM public.recepciones;
    v_recibo := 'REC' || LPAD(v_lineas::text, 6, '0');
    INSERT INTO public.recepciones (
        id_recibo, id_compra, id_usuario, rec_descripcion,
        rec_fechahora, rec_num_produc, estado_rec
    )
    SELECT v_recibo, p_id_compra,
           COALESCE(NULLIF(BTRIM(p_usuario), ''), 'admin'),
           'Recepción pendiente de ' || p_id_compra,
           GREATEST(LOCALTIMESTAMP, v_fecha_compra), COUNT(*), 'PEN'
      FROM public.proxoc d
     WHERE d.id_compra = p_id_compra;

    INSERT INTO public.proxrec (
        id_recibo, id_producto, pxr_cantidad, pxr_qty_recibida, estado_pxr
    )
    SELECT v_recibo, id_producto, pxo_cantidad, 0, 'PEN'
      FROM public.proxoc
     WHERE id_compra = p_id_compra;

    SELECT COALESCE(MAX(CAST(SUBSTRING(id_asiento FROM 4) AS BIGINT)), 0) + 1
      INTO v_lineas FROM public.asientos;
    v_asiento := 'ASI' || LPAD(v_lineas::text, 6, '0');
    INSERT INTO public.asientos (
        id_asiento, id_usuario, asi_descripcion, asi_fechahora,
        asi_total_debe, asi_total_haber, estado_asi
    )
    VALUES (
        v_asiento, COALESCE(NULLIF(BTRIM(p_usuario), ''), 'admin'),
        'Compra ' || p_id_compra, CURRENT_TIMESTAMP,
        COALESCE(v_subtotal,0) + COALESCE(v_iva,0),
        COALESCE(v_subtotal,0) + COALESCE(v_iva,0), 'PEN'
    );
    INSERT INTO public.ctaxasi (
        id_asiento, cxa_linea, id_cuenta, cxa_debe, cxa_haber, estado_cxa
    )
    SELECT v_asiento, 1, '1.01.03.01', COALESCE(v_subtotal,0), 0, 'ACT'
    WHERE EXISTS (SELECT 1 FROM public.cuentas WHERE id_cuenta = '1.01.03.01')
    UNION ALL
    SELECT v_asiento, 2, '1.01.05.01', COALESCE(v_iva,0), 0, 'ACT'
    WHERE COALESCE(v_iva,0) > 0
      AND EXISTS (SELECT 1 FROM public.cuentas WHERE id_cuenta = '1.01.05.01')
    UNION ALL
    SELECT v_asiento, 3, '2.01.03.01', 0, COALESCE(v_subtotal,0) + COALESCE(v_iva,0), 'ACT'
    WHERE EXISTS (SELECT 1 FROM public.cuentas WHERE id_cuenta = '2.01.03.01');
    UPDATE public.compras SET id_asiento = v_asiento WHERE id_compra = p_id_compra;

    PERFORM public.fn_registrar_log_compra(
        p_usuario,
        'APROBAR',
        'Orden de compra ' || p_id_compra || ' aprobada'
    );
END;
$$;;

-- -------------------
--       ventas
-- -------------------

CREATE OR REPLACE PROCEDURE public.sp_aprobar_factura(p_id_factura character varying)
LANGUAGE plpgsql
AS $$
DECLARE
  v_estado character varying(3);
  v_usuario character varying(20);
  v_cliente character varying(10);
  v_entrega character varying(10);
  v_asiento character varying(10);
  v_subtotal numeric(15,5);
  v_iva numeric(15,5);
  v_costo numeric(15,5) := 0;
  v_fecha_factura timestamp without time zone;
BEGIN
  SELECT estado_fac, id_cliente, fac_fecha_hora
    INTO v_estado, v_cliente, v_fecha_factura
    FROM public.facturas
   WHERE id_factura = p_id_factura FOR UPDATE;
  IF NOT FOUND THEN RAISE EXCEPTION 'Factura no encontrada'; END IF;
  SELECT id_usuario INTO v_usuario FROM public.usuarios
   WHERE estado_usr='ACT' ORDER BY id_usuario LIMIT 1;
  IF v_estado <> 'ABI' THEN RAISE EXCEPTION 'Solo se pueden aprobar facturas abiertas'; END IF;
  IF EXISTS (SELECT 1 FROM public.entregas WHERE id_factura = p_id_factura) THEN
    RAISE EXCEPTION 'La factura ya tiene una salida de bodega.';
  END IF;

  SELECT fac_subtotal, fac_iva INTO v_subtotal, v_iva
    FROM public.facturas WHERE id_factura = p_id_factura;

  UPDATE public.productos p
     SET pro_qty_egresos = p.pro_qty_egresos + d.cantidad,
         pro_saldo_final = p.pro_saldo_final - d.cantidad
    FROM (
      SELECT id_producto, SUM(pxf_cantidad)::integer AS cantidad
      FROM public.proxfac WHERE id_factura = p_id_factura GROUP BY id_producto
    ) d
   WHERE p.id_producto = d.id_producto;

  v_entrega := public.fn_siguiente_codigo('entregas', 'id_entrega', 'ENT');
  INSERT INTO public.entregas (
    id_entrega, id_factura, id_usuario, ent_descripcion,
    ent_fechahora, ent_num_produc, estado_ent
  ) VALUES (
    v_entrega, p_id_factura, COALESCE(v_usuario, 'admin'),
    'Entrega pendiente de ' || p_id_factura, GREATEST(LOCALTIMESTAMP,v_fecha_factura),
    (SELECT COUNT(*)::integer FROM public.proxfac WHERE id_factura = p_id_factura), 'PEN'
  );

  INSERT INTO public.proxent (
    id_entrega, id_producto, pxe_cantidad, pxe_qty_entregada, estado_pxe
  )
  SELECT v_entrega, id_producto, pxf_cantidad, 0, 'PEN'
    FROM public.proxfac WHERE id_factura = p_id_factura;

  UPDATE public.facturas SET estado_fac = 'APR' WHERE id_factura = p_id_factura;
  UPDATE public.proxfac SET estado_pxf = 'APR' WHERE id_factura = p_id_factura;

  SELECT COALESCE(SUM(d.pxf_cantidad * p.pro_valor_compra), 0)
    INTO v_costo FROM public.proxfac d
    JOIN public.productos p ON p.id_producto = d.id_producto
   WHERE d.id_factura = p_id_factura;

  v_asiento := public.fn_siguiente_codigo('asientos', 'id_asiento', 'ASI');
  INSERT INTO public.asientos (
    id_asiento, id_usuario, asi_descripcion, asi_fechahora,
    asi_total_debe, asi_total_haber, estado_asi
  ) VALUES (
    v_asiento, COALESCE(v_usuario, 'admin'), 'Factura ' || p_id_factura,
    CURRENT_TIMESTAMP,
    COALESCE(v_subtotal,0)+COALESCE(v_iva,0)+COALESCE(v_costo,0),
    COALESCE(v_subtotal,0)+COALESCE(v_iva,0)+COALESCE(v_costo,0),
    'PEN'
  );
  INSERT INTO public.ctaxasi (id_asiento,cxa_linea,id_cuenta,cxa_debe,cxa_haber,estado_cxa)
  SELECT v_asiento, 1, '1.01.02.01', COALESCE(v_subtotal,0)+COALESCE(v_iva,0), 0, 'ACT'
  WHERE EXISTS (SELECT 1 FROM public.cuentas WHERE id_cuenta='1.01.02.01')
  UNION ALL
  SELECT v_asiento, 2, '4.01.01', 0, COALESCE(v_subtotal,0), 'ACT'
  WHERE EXISTS (SELECT 1 FROM public.cuentas WHERE id_cuenta='4.01.01')
  UNION ALL
  SELECT v_asiento, 3, '2.01.07.01', 0, COALESCE(v_iva,0), 'ACT'
  WHERE COALESCE(v_iva,0) > 0
    AND EXISTS (SELECT 1 FROM public.cuentas WHERE id_cuenta='2.01.07.01')
  UNION ALL
  SELECT v_asiento, 4, '5.01.01', COALESCE(v_costo,0), 0, 'ACT'
  WHERE COALESCE(v_costo,0) > 0
    AND EXISTS (SELECT 1 FROM public.cuentas WHERE id_cuenta='5.01.01')
  UNION ALL
  SELECT v_asiento, 5, '1.01.03.01', 0, COALESCE(v_costo,0), 'ACT'
  WHERE COALESCE(v_costo,0) > 0
    AND EXISTS (SELECT 1 FROM public.cuentas WHERE id_cuenta='1.01.03.01');
  UPDATE public.facturas SET id_asiento = v_asiento WHERE id_factura = p_id_factura;
END;
$$;;

CREATE OR REPLACE PROCEDURE public.sp_confirmar_entrega(
  p_id_entrega character varying,
  p_cantidades jsonb,
  p_motivo character varying
)
LANGUAGE plpgsql
AS $$
DECLARE
  v_estado character varying(3);
BEGIN
  CALL public.sp_guardar_avance_entrega(p_id_entrega,p_cantidades,p_motivo);
  SELECT estado_ent INTO v_estado FROM public.entregas WHERE id_entrega=p_id_entrega FOR UPDATE;
  IF NOT FOUND THEN RAISE EXCEPTION 'Entrega no encontrada'; END IF;
  IF v_estado <> 'PEN' THEN RAISE EXCEPTION 'Solo se pueden confirmar salidas pendientes.'; END IF;
  IF EXISTS (SELECT 1 FROM public.proxent
             WHERE id_entrega=p_id_entrega AND pxe_qty_entregada<>pxe_cantidad)
     AND NULLIF(BTRIM(p_motivo),'') IS NULL THEN
    RAISE EXCEPTION 'Indique el motivo de cada diferencia para confirmar la entrega';
  END IF;
  UPDATE public.entregas
     SET estado_ent='ENT'
   WHERE id_entrega=p_id_entrega;
  UPDATE public.proxent SET estado_pxe='ENT' WHERE id_entrega=p_id_entrega;
END;
$$;;

CREATE OR REPLACE PROCEDURE public.sp_guardar_avance_entrega(
  p_id_entrega character varying,
  p_cantidades jsonb,
  p_motivo character varying
)
LANGUAGE plpgsql
AS $$
DECLARE
  v_estado character varying(3);
BEGIN
  SELECT estado_ent INTO v_estado FROM public.entregas WHERE id_entrega=p_id_entrega FOR UPDATE;
  IF NOT FOUND THEN RAISE EXCEPTION 'Entrega no encontrada'; END IF;
  IF v_estado <> 'PEN' THEN RAISE EXCEPTION 'Solo se pueden modificar salidas pendientes.'; END IF;
  IF p_cantidades IS NULL OR jsonb_typeof(p_cantidades)<>'array' THEN
    RAISE EXCEPTION 'El detalle de cantidades debe ser una lista';
  END IF;
  IF jsonb_array_length(p_cantidades)=0
     OR jsonb_array_length(p_cantidades)<>(
       SELECT COUNT(*) FROM public.proxent WHERE id_entrega=p_id_entrega
     ) THEN RAISE EXCEPTION 'El detalle de cantidades está incompleto'; END IF;
  IF EXISTS (
    SELECT 1
      FROM jsonb_to_recordset(p_cantidades) d(id_producto varchar,cantidad integer)
      LEFT JOIN public.proxent e
        ON e.id_entrega=p_id_entrega AND e.id_producto=d.id_producto
     WHERE d.id_producto IS NULL OR d.cantidad IS NULL OR d.cantidad<0
        OR e.id_producto IS NULL OR d.cantidad>e.pxe_cantidad
  ) THEN RAISE EXCEPTION 'Cantidad entregada inválida'; END IF;
  UPDATE public.proxent e SET pxe_qty_entregada=d.cantidad
    FROM jsonb_to_recordset(p_cantidades) d(id_producto varchar,cantidad integer)
   WHERE e.id_entrega=p_id_entrega AND e.id_producto=d.id_producto;
  UPDATE public.entregas SET ent_descripcion=NULLIF(BTRIM(p_motivo),'')
   WHERE id_entrega=p_id_entrega;
END;
$$;;

CREATE OR REPLACE PROCEDURE public.sp_cancelar_entrega(
  p_id_entrega character varying,
  p_motivo character varying
)
LANGUAGE plpgsql
AS $$
DECLARE
  v_estado character varying(3);
BEGIN
  SELECT estado_ent INTO v_estado FROM public.entregas WHERE id_entrega=p_id_entrega FOR UPDATE;
  IF NOT FOUND THEN RAISE EXCEPTION 'Entrega no encontrada'; END IF;
  IF v_estado <> 'PEN' THEN RAISE EXCEPTION 'Solo se pueden cancelar salidas pendientes.'; END IF;
  UPDATE public.entregas SET estado_ent='CAN',ent_descripcion=NULLIF(BTRIM(p_motivo),'')
   WHERE id_entrega=p_id_entrega AND estado_ent='PEN';
  IF NOT FOUND THEN RAISE EXCEPTION 'La entrega no existe o ya fue procesada'; END IF;
  UPDATE public.proxent SET estado_pxe='CAN' WHERE id_entrega=p_id_entrega;
END;
$$;;

-- -------------------
--       contabilidad
-- -------------------

CREATE OR REPLACE PROCEDURE public.sp_mayorizar_asiento(p_id_asiento character varying)
LANGUAGE plpgsql
AS $$
DECLARE
  v_debe numeric(15,5);
  v_haber numeric(15,5);
  v_fecha timestamp without time zone;
BEGIN
  SELECT asi_fechahora,COALESCE(SUM(cxa_debe),0),COALESCE(SUM(cxa_haber),0)
    INTO v_fecha,v_debe,v_haber
    FROM public.asientos a
    LEFT JOIN public.ctaxasi c ON c.id_asiento=a.id_asiento
   WHERE a.id_asiento=p_id_asiento GROUP BY a.id_asiento,a.asi_fechahora;
  IF NOT FOUND THEN RAISE EXCEPTION 'Asiento no encontrado'; END IF;
  IF v_debe<>v_haber OR v_debe<=0 THEN
    UPDATE public.asientos SET estado_asi='ERR' WHERE id_asiento=p_id_asiento;
    RAISE EXCEPTION 'El asiento no está cuadrado';
  END IF;
  INSERT INTO public.saldos_cuenta(id_cuenta,sal_anio,sal_mes,sal_debe,sal_haber)
  SELECT c.id_cuenta,EXTRACT(YEAR FROM v_fecha)::integer,EXTRACT(MONTH FROM v_fecha)::integer,
         SUM(c.cxa_debe),SUM(c.cxa_haber)
    FROM public.ctaxasi c WHERE c.id_asiento=p_id_asiento GROUP BY c.id_cuenta
  ON CONFLICT (id_cuenta,sal_anio,sal_mes) DO UPDATE
    SET sal_debe=saldos_cuenta.sal_debe+EXCLUDED.sal_debe,
        sal_haber=saldos_cuenta.sal_haber+EXCLUDED.sal_haber;
  UPDATE public.asientos
     SET estado_asi='MAY',asi_total_debe=v_debe,asi_total_haber=v_haber
   WHERE id_asiento=p_id_asiento;
END;
$$;;

-- -------------------
--       nomina
-- -------------------

CREATE OR REPLACE PROCEDURE public.sp_aprobar_rol_pago(p_id_pago character varying)
LANGUAGE plpgsql
AS $$
DECLARE
  v_estado character varying(3);
  v_usuario character varying(20);
  v_asiento character varying(10);
  v_ingresos numeric(15,5):=0;
  v_descuentos numeric(15,5):=0;
BEGIN
  SELECT estado_pag INTO v_estado FROM public.pagos WHERE id_pago=p_id_pago FOR UPDATE;
  IF NOT FOUND THEN RAISE EXCEPTION 'Rol no encontrado'; END IF;
  IF v_estado <> 'ABI' THEN RAISE EXCEPTION 'Solo se pueden aprobar roles abiertos'; END IF;

  SELECT COALESCE(SUM(emp_sueldo+emp_bonificaciones),0),
         COALESCE(SUM(emp_descuentos),0)
    INTO v_ingresos,v_descuentos
    FROM public.pagxemp WHERE id_pago=p_id_pago;

  SELECT id_usuario INTO v_usuario FROM public.usuarios
   WHERE estado_usr='ACT' ORDER BY id_usuario LIMIT 1;
  v_asiento:=public.fn_siguiente_codigo('asientos','id_asiento','ASI');
  INSERT INTO public.asientos (
    id_asiento,id_usuario,asi_descripcion,asi_fechahora,
    asi_total_debe,asi_total_haber,estado_asi
  ) VALUES (
    v_asiento,COALESCE(v_usuario,'admin'),'Rol de Pagos '||p_id_pago,CURRENT_TIMESTAMP,
    v_ingresos,v_ingresos,'PEN'
  );
  INSERT INTO public.ctaxasi (id_asiento,cxa_linea,id_cuenta,cxa_debe,cxa_haber,estado_cxa)
  VALUES
    (v_asiento,1,'5.02.01',v_ingresos,0,'ACT'),
    (v_asiento,2,'2.01.07.02',0,v_descuentos,'ACT'),
    (v_asiento,3,'2.01.07.03',0,v_ingresos-v_descuentos,'ACT');
  UPDATE public.pagos SET estado_pag='CER',id_asiento=v_asiento WHERE id_pago=p_id_pago;
END;
$$;;

-- ============================================================
--                         TRIGGERS
-- ============================================================

-- La función fn_auditar_cambios() está definida en 03_funciones.sql (no se duplica aquí).
-- Se crea un trigger por tabla de negocio (todas excepto logs).

-- -------------------
--       catalogos
-- -------------------

DROP TRIGGER IF EXISTS trg_auditar_ciudades ON public.ciudades;
CREATE TRIGGER trg_auditar_ciudades
  AFTER INSERT OR UPDATE OR DELETE ON public.ciudades
  FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_unidades_medidas ON public.unidades_medidas;
CREATE TRIGGER trg_auditar_unidades_medidas
  AFTER INSERT OR UPDATE OR DELETE ON public.unidades_medidas
  FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_bodegas ON public.bodegas;
CREATE TRIGGER trg_auditar_bodegas
  AFTER INSERT OR UPDATE OR DELETE ON public.bodegas
  FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_bancos ON public.bancos;
CREATE TRIGGER trg_auditar_bancos
  AFTER INSERT OR UPDATE OR DELETE ON public.bancos
  FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_formas_pago ON public.formas_pago;
CREATE TRIGGER trg_auditar_formas_pago
  AFTER INSERT OR UPDATE OR DELETE ON public.formas_pago
  FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_tipo_cuenta ON public.tipo_cuenta;
CREATE TRIGGER trg_auditar_tipo_cuenta
  AFTER INSERT OR UPDATE OR DELETE ON public.tipo_cuenta
  FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_cuentas ON public.cuentas;
CREATE TRIGGER trg_auditar_cuentas
  AFTER INSERT OR UPDATE OR DELETE ON public.cuentas
  FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_cuentas_bancarias ON public.cuentas_bancarias;
CREATE TRIGGER trg_auditar_cuentas_bancarias
  AFTER INSERT OR UPDATE OR DELETE ON public.cuentas_bancarias
  FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

-- -------------------
--       personas
-- -------------------

DROP TRIGGER IF EXISTS trg_auditar_departamentos ON public.departamentos;
CREATE TRIGGER trg_auditar_departamentos
  AFTER INSERT OR UPDATE OR DELETE ON public.departamentos
  FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_roles ON public.roles;
CREATE TRIGGER trg_auditar_roles
  AFTER INSERT OR UPDATE OR DELETE ON public.roles
  FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_empleados ON public.empleados;
CREATE TRIGGER trg_auditar_empleados
  AFTER INSERT OR UPDATE OR DELETE ON public.empleados
  FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_usuarios ON public.usuarios;
CREATE TRIGGER trg_auditar_usuarios
  AFTER INSERT OR UPDATE OR DELETE ON public.usuarios
  FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_cargas ON public.cargas;
CREATE TRIGGER trg_auditar_cargas
  AFTER INSERT OR UPDATE OR DELETE ON public.cargas
  FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_clientes ON public.clientes;
CREATE TRIGGER trg_auditar_clientes
  AFTER INSERT OR UPDATE OR DELETE ON public.clientes
  FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_proveedores ON public.proveedores;
CREATE TRIGGER trg_auditar_proveedores
  AFTER INSERT OR UPDATE OR DELETE ON public.proveedores
  FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

-- -------------------
--       inventario
-- -------------------

DROP TRIGGER IF EXISTS trg_auditar_productos ON public.productos;
CREATE TRIGGER trg_auditar_productos
  AFTER INSERT OR UPDATE OR DELETE ON public.productos
  FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_ajustes ON public.ajustes;
CREATE TRIGGER trg_auditar_ajustes
  AFTER INSERT OR UPDATE OR DELETE ON public.ajustes
  FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_proxaju ON public.proxaju;
CREATE TRIGGER trg_auditar_proxaju
  AFTER INSERT OR UPDATE OR DELETE ON public.proxaju
  FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

-- -------------------
--       compras
-- -------------------

DROP TRIGGER IF EXISTS trg_auditar_compras ON public.compras;
CREATE TRIGGER trg_auditar_compras
  AFTER INSERT OR UPDATE OR DELETE ON public.compras
  FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_proxoc ON public.proxoc;
CREATE TRIGGER trg_auditar_proxoc
  AFTER INSERT OR UPDATE OR DELETE ON public.proxoc
  FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_recepciones ON public.recepciones;
CREATE TRIGGER trg_auditar_recepciones
  AFTER INSERT OR UPDATE OR DELETE ON public.recepciones
  FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_proxrec ON public.proxrec;
CREATE TRIGGER trg_auditar_proxrec
  AFTER INSERT OR UPDATE OR DELETE ON public.proxrec
  FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

-- -------------------
--       ventas
-- -------------------

DROP TRIGGER IF EXISTS trg_auditar_facturas ON public.facturas;
CREATE TRIGGER trg_auditar_facturas
  AFTER INSERT OR UPDATE OR DELETE ON public.facturas
  FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_proxfac ON public.proxfac;
CREATE TRIGGER trg_auditar_proxfac
  AFTER INSERT OR UPDATE OR DELETE ON public.proxfac
  FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_entregas ON public.entregas;
CREATE TRIGGER trg_auditar_entregas
  AFTER INSERT OR UPDATE OR DELETE ON public.entregas
  FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_proxent ON public.proxent;
CREATE TRIGGER trg_auditar_proxent
  AFTER INSERT OR UPDATE OR DELETE ON public.proxent
  FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

-- -------------------
--       contabilidad
-- -------------------

DROP TRIGGER IF EXISTS trg_auditar_asientos ON public.asientos;
CREATE TRIGGER trg_auditar_asientos
  AFTER INSERT OR UPDATE OR DELETE ON public.asientos
  FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_ctaxasi ON public.ctaxasi;
CREATE TRIGGER trg_auditar_ctaxasi
  AFTER INSERT OR UPDATE OR DELETE ON public.ctaxasi
  FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_saldos_cuenta ON public.saldos_cuenta;
CREATE TRIGGER trg_auditar_saldos_cuenta
  AFTER INSERT OR UPDATE OR DELETE ON public.saldos_cuenta
  FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

-- -------------------
--       nomina
-- -------------------

DROP TRIGGER IF EXISTS trg_auditar_pagos ON public.pagos;
CREATE TRIGGER trg_auditar_pagos
  AFTER INSERT OR UPDATE OR DELETE ON public.pagos
  FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_pagxemp ON public.pagxemp;
CREATE TRIGGER trg_auditar_pagxemp
  AFTER INSERT OR UPDATE OR DELETE ON public.pagxemp
  FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_bonificaciones ON public.bonificaciones;
CREATE TRIGGER trg_auditar_bonificaciones
  AFTER INSERT OR UPDATE OR DELETE ON public.bonificaciones
  FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_descuentos ON public.descuentos;
CREATE TRIGGER trg_auditar_descuentos
  AFTER INSERT OR UPDATE OR DELETE ON public.descuentos
  FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_bonxempxpag ON public.bonxempxpag;
CREATE TRIGGER trg_auditar_bonxempxpag
  AFTER INSERT OR UPDATE OR DELETE ON public.bonxempxpag
  FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_desxempxpag ON public.desxempxpag;
CREATE TRIGGER trg_auditar_desxempxpag
  AFTER INSERT OR UPDATE OR DELETE ON public.desxempxpag
  FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

-- -------------------
--       auditoria
-- -------------------

-- La tabla logs no tiene trigger de auto-auditoría para evitar recursión.

-- Fin de procedimientos y triggers
