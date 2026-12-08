BEGIN;

CREATE OR REPLACE FUNCTION public.fn_listar_ordenes_compra()
RETURNS TABLE (
    id_compra character varying(10),
    id_proveedor character varying(10),
    oc_fecha_hora timestamp without time zone,
    oc_subtotal numeric,
    oc_iva numeric,
    oc_total numeric,
    estado_oc character varying(3)
)
LANGUAGE sql
STABLE
AS $$
    SELECT c.id_compra,
           c.id_proveedor,
           c.oc_fecha_hora,
           c.oc_subtotal,
           c.oc_iva,
           c.oc_subtotal + c.oc_iva,
           c.estado_oc
    FROM public.compras c
    ORDER BY c.oc_fecha_hora DESC, c.id_compra DESC
$$;

CREATE OR REPLACE FUNCTION public.fn_consultar_orden_compra(p_id_compra character varying)
RETURNS TABLE (
    id_compra character varying(10),
    id_proveedor character varying(10),
    oc_fecha_hora timestamp without time zone,
    oc_subtotal numeric,
    oc_iva numeric,
    oc_total numeric,
    estado_oc character varying(3),
    id_producto character varying(10),
    pxo_cantidad integer,
    pxo_valor numeric,
    estado_pxoc character varying(3)
)
LANGUAGE sql
STABLE
AS $$
    SELECT c.id_compra,
           c.id_proveedor,
           c.oc_fecha_hora,
           c.oc_subtotal,
           c.oc_iva,
           c.oc_subtotal + c.oc_iva,
           c.estado_oc,
           d.id_producto,
           d.pxo_cantidad,
           d.pxo_valor,
           d.estado_pxoc
    FROM public.compras c
    LEFT JOIN public.proxoc d ON d.id_compra = c.id_compra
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

CREATE OR REPLACE FUNCTION public.sp_crear_orden_compra(
    p_id_proveedor character varying,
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
        oc_subtotal,
        oc_iva,
        estado_oc
    )
    VALUES (v_id_compra, p_id_proveedor, v_subtotal, v_iva, 'ABI');

    INSERT INTO public.proxoc (
        id_compra,
        id_producto,
        pxo_cantidad,
        pxo_valor,
        estado_pxoc
    )
    SELECT v_id_compra, d.id_producto, d.cantidad, d.valor, 'ACT'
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

    UPDATE public.productos p
       SET pro_qty_ingresos = p.pro_qty_ingresos + d.cantidad,
           pro_saldo_final = p.pro_saldo_final + d.cantidad
      FROM (
          SELECT x.id_producto, SUM(x.pxo_cantidad)::integer AS cantidad
          FROM public.proxoc x
          WHERE x.id_compra = p_id_compra
          GROUP BY x.id_producto
      ) d
     WHERE p.id_producto = d.id_producto;

    GET DIAGNOSTICS v_lineas = ROW_COUNT;
    IF v_lineas = 0 THEN
        RAISE EXCEPTION 'No se puede aprobar una orden sin productos.';
    END IF;

    UPDATE public.compras
       SET estado_oc = 'APR'
     WHERE id_compra = p_id_compra;

    PERFORM public.fn_registrar_log_compra(
        p_usuario,
        'APROBAR',
        'Orden de compra ' || p_id_compra || ' aprobada'
    );
END;
$$;

COMMIT;
