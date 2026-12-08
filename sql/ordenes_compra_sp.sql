BEGIN;

UPDATE public.compras SET estado_oc = 'ABI' WHERE estado_oc = 'ACT';
UPDATE public.proxoc SET estado_pxoc = 'ABI' WHERE estado_pxoc = 'ACT';

ALTER TABLE public.compras
    ALTER COLUMN estado_oc SET DEFAULT 'ABI';
ALTER TABLE public.proxoc
    ALTER COLUMN estado_pxoc SET DEFAULT 'ABI';

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint
        WHERE conname = 'compras_estado_oc_check'
          AND conrelid = 'public.compras'::regclass
    ) THEN
        ALTER TABLE public.compras
            ADD CONSTRAINT compras_estado_oc_check
            CHECK (estado_oc IN ('ABI', 'APR', 'ANU'));
    END IF;
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint
        WHERE conname = 'proxoc_estado_pxoc_check'
          AND conrelid = 'public.proxoc'::regclass
    ) THEN
        ALTER TABLE public.proxoc
            ADD CONSTRAINT proxoc_estado_pxoc_check
            CHECK (estado_pxoc IN ('ABI', 'APR', 'ANU'));
    END IF;
END;
$$;

CREATE OR REPLACE VIEW public.vw_ordenes_compra AS
SELECT c.id_compra,
       c.id_proveedor,
       p.prv_nombre,
       c.id_bodega,
       b.bod_nombre,
       c.oc_fecha_hora,
       c.oc_fecha_entrega,
       COALESCE(t.subtotal, 0)::numeric(15, 2) AS oc_subtotal,
       COALESCE(t.iva, 0)::numeric(15, 2) AS oc_iva,
       (COALESCE(t.subtotal, 0) + COALESCE(t.iva, 0))::numeric(15, 2) AS oc_total,
       c.estado_oc,
       COALESCE(t.lineas, 0)::integer AS total_lineas
FROM public.compras c
JOIN public.proveedores p ON p.id_proveedor = c.id_proveedor
LEFT JOIN public.bodegas b ON b.id_bodega = c.id_bodega
LEFT JOIN LATERAL (
    SELECT ROUND(SUM(d.pxo_cantidad * d.pxo_valor), 2) AS subtotal,
           ROUND(SUM(
               CASE WHEN pr.pro_grava_iva
                    THEN d.pxo_cantidad * d.pxo_valor * 0.15
                    ELSE 0
               END
           ), 2) AS iva,
           COUNT(*) AS lineas
    FROM public.proxoc d
    JOIN public.productos pr ON pr.id_producto = d.id_producto
    WHERE d.id_compra = c.id_compra
) t ON TRUE;

CREATE OR REPLACE VIEW public.vw_detalle_orden_compra AS
SELECT d.id_compra,
       d.id_producto,
       p.pro_descripcion,
       p.pro_um_compra,
       d.pxo_cantidad,
       d.pxo_valor,
       ROUND(d.pxo_cantidad * d.pxo_valor, 2) AS subtotal,
       d.estado_pxoc
FROM public.proxoc d
JOIN public.productos p ON p.id_producto = d.id_producto;

DROP FUNCTION IF EXISTS public.fn_listar_ordenes_compra();

CREATE FUNCTION public.fn_listar_ordenes_compra()
RETURNS TABLE (
    id_compra character varying(10),
    id_proveedor character varying(10),
    prv_nombre character varying(60),
    id_bodega character varying(10),
    bod_nombre character varying(60),
    oc_fecha_hora timestamp without time zone,
    oc_fecha_entrega date,
    oc_subtotal numeric,
    oc_iva numeric,
    oc_total numeric,
    estado_oc character varying(3)
)
LANGUAGE sql
STABLE
AS $$
    SELECT v.id_compra,
           v.id_proveedor,
           v.prv_nombre,
           v.id_bodega,
           v.bod_nombre,
           v.oc_fecha_hora,
           v.oc_fecha_entrega,
           v.oc_subtotal,
           v.oc_iva,
           v.oc_total,
           v.estado_oc
    FROM public.vw_ordenes_compra v
    ORDER BY v.oc_fecha_hora DESC, v.id_compra DESC
$$;

DROP FUNCTION IF EXISTS public.fn_consultar_orden_compra(character varying);

CREATE FUNCTION public.fn_consultar_orden_compra(p_id_compra character varying)
RETURNS TABLE (
    id_compra character varying(10),
    id_proveedor character varying(10),
    prv_nombre character varying(60),
    id_bodega character varying(10),
    bod_nombre character varying(60),
    oc_fecha_hora timestamp without time zone,
    oc_fecha_entrega date,
    oc_subtotal numeric,
    oc_iva numeric,
    oc_total numeric,
    estado_oc character varying(3),
    id_producto character varying(10),
    pro_descripcion character varying(60),
    pxo_cantidad integer,
    pxo_valor numeric,
    estado_pxoc character varying(3)
)
LANGUAGE sql
STABLE
AS $$
    SELECT c.id_compra,
           c.id_proveedor,
           pr.prv_nombre,
           c.id_bodega,
           b.bod_nombre,
           c.oc_fecha_hora,
           c.oc_fecha_entrega,
           v.oc_subtotal,
           v.oc_iva,
           v.oc_total,
           c.estado_oc,
           d.id_producto,
           p.pro_descripcion,
           d.pxo_cantidad,
           d.pxo_valor,
           d.estado_pxoc
    FROM public.compras c
    JOIN public.vw_ordenes_compra v ON v.id_compra = c.id_compra
    JOIN public.proveedores pr ON pr.id_proveedor = c.id_proveedor
    LEFT JOIN public.bodegas b ON b.id_bodega = c.id_bodega
    LEFT JOIN public.proxoc d ON d.id_compra = c.id_compra
    LEFT JOIN public.productos p ON p.id_producto = d.id_producto
    WHERE c.id_compra = p_id_compra
    ORDER BY d.id_producto
$$;

CREATE OR REPLACE FUNCTION public.fn_registrar_log_compra(
    p_usuario character varying,
    p_accion character varying,
    p_detalle character varying
)
RETURNS void
LANGUAGE plpgsql
AS $$
DECLARE
    v_numero integer;
BEGIN
    PERFORM pg_advisory_xact_lock(hashtext('logs_id'));

    SELECT COALESCE(MAX(SUBSTRING(l.id_log FROM 4)::integer), 0) + 1
      INTO v_numero
      FROM public.logs l
     WHERE l.id_log ~ '^LOG[0-9]+$';

    INSERT INTO public.logs (id_log, log_usuario, log_accion, log_tabla, log_detalle)
    VALUES (
        'LOG' || LPAD(v_numero::text, 6, '0'),
        COALESCE(NULLIF(BTRIM(p_usuario), ''), 'admin'),
        p_accion,
        'compras',
        p_detalle
    );
END;
$$;

CREATE OR REPLACE FUNCTION public.fn_proveedores_orden_compra()
RETURNS TABLE (id_proveedor character varying(10), prv_nombre character varying(60))
LANGUAGE sql STABLE
AS $$
    SELECT p.id_proveedor, p.prv_nombre
    FROM public.proveedores p
    WHERE p.estado_prv = 'ACT'
    ORDER BY p.prv_nombre
$$;

CREATE OR REPLACE FUNCTION public.fn_bodegas_orden_compra()
RETURNS TABLE (id_bodega character varying(10), bod_nombre character varying(60))
LANGUAGE sql STABLE
AS $$
    SELECT b.id_bodega, b.bod_nombre
    FROM public.bodegas b
    WHERE b.estado_bod = 'ACT'
    ORDER BY b.bod_nombre
$$;

CREATE OR REPLACE FUNCTION public.fn_unidades_orden_compra()
RETURNS TABLE (id_unidad_medida character varying(5), um_descripcion character varying(30))
LANGUAGE sql STABLE
AS $$
    SELECT u.id_unidad_medida, u.um_descripcion
    FROM public.unidades_medidas u
    ORDER BY u.um_descripcion
$$;

CREATE OR REPLACE FUNCTION public.fn_productos_orden_compra()
RETURNS TABLE (
    id_producto character varying(10),
    pro_descripcion character varying(60),
    pro_valor_compra numeric(15, 5),
    pro_grava_iva boolean
)
LANGUAGE sql STABLE
AS $$
    SELECT p.id_producto, p.pro_descripcion, p.pro_valor_compra, p.pro_grava_iva
    FROM public.productos p
    WHERE p.estado_prod = 'ACT'
    ORDER BY p.pro_descripcion
$$;

CREATE OR REPLACE FUNCTION public.fn_departamentos_orden_compra()
RETURNS TABLE (id_departamento character varying(10), dep_nombre character varying(50))
LANGUAGE sql STABLE
AS $$
    SELECT d.id_departamento, d.dep_nombre
    FROM public.departamentos d
    WHERE d.estado_dep = 'ACT'
    ORDER BY d.dep_nombre
$$;

CREATE OR REPLACE FUNCTION public.fn_empleados_orden_compra()
RETURNS TABLE (
    id_empleado character varying(10),
    emp_nombre1 character varying(30),
    emp_apellido1 character varying(30),
    emp_apellido2 character varying(30)
)
LANGUAGE sql STABLE
AS $$
    SELECT e.id_empleado, e.emp_nombre1, e.emp_apellido1, e.emp_apellido2
    FROM public.empleados e
    WHERE e.estado_emp = 'ACT'
    ORDER BY e.emp_apellido1, e.emp_nombre1
$$;

DROP FUNCTION IF EXISTS public.sp_crear_orden_compra(
    character varying, jsonb, character varying
);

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
$$;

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
$$;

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
$$;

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
$$;

COMMIT;
