-- Autor: Camilo Torres
-- 03_funciones.sql - Funciones
-- Solo funciones (sin triggers ni procedimientos de negocio).

SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;

-- -------------------
--       catalogos
-- -------------------

-- Utilitaria: generación de códigos secuenciales
DROP FUNCTION IF EXISTS public.fn_siguiente_codigo(text, text, text);
CREATE OR REPLACE FUNCTION public.fn_siguiente_codigo(p_tabla text, p_columna text, p_prefijo text)
RETURNS character varying
LANGUAGE plpgsql
AS $$
DECLARE
  v_numero bigint;
BEGIN
  EXECUTE format(
    'SELECT COALESCE(MAX(CAST(SUBSTRING(%I FROM %s) AS BIGINT)), 0) + 1 FROM %I',
    p_columna, (length(p_prefijo) + 1)::text, p_tabla)
  INTO v_numero;
  RETURN p_prefijo || lpad(v_numero::text, 6, '0');
END;
$$;;

-- -------------------
--       compras
-- -------------------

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
$$;;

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
$$;;

DROP FUNCTION IF EXISTS public.fn_registrar_log_compra(character varying, character varying, character varying);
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
$$;;

DROP FUNCTION IF EXISTS public.fn_proveedores_orden_compra();
CREATE OR REPLACE FUNCTION public.fn_proveedores_orden_compra()
RETURNS TABLE (id_proveedor character varying(10), prv_nombre character varying(60))
LANGUAGE sql STABLE
AS $$
    SELECT p.id_proveedor, p.prv_nombre
    FROM public.proveedores p
    WHERE p.estado_prv = 'ACT'
    ORDER BY p.prv_nombre
$$;;

DROP FUNCTION IF EXISTS public.fn_bodegas_orden_compra();
CREATE OR REPLACE FUNCTION public.fn_bodegas_orden_compra()
RETURNS TABLE (id_bodega character varying(10), bod_nombre character varying(60))
LANGUAGE sql STABLE
AS $$
    SELECT b.id_bodega, b.bod_nombre
    FROM public.bodegas b
    WHERE b.estado_bod = 'ACT'
    ORDER BY b.bod_nombre
$$;;

DROP FUNCTION IF EXISTS public.fn_unidades_orden_compra();
CREATE OR REPLACE FUNCTION public.fn_unidades_orden_compra()
RETURNS TABLE (id_unidad_medida character varying(5), um_descripcion character varying(30))
LANGUAGE sql STABLE
AS $$
    SELECT u.id_unidad_medida, u.um_descripcion
    FROM public.unidades_medidas u
    ORDER BY u.um_descripcion
$$;;

DROP FUNCTION IF EXISTS public.fn_productos_orden_compra();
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
$$;;

DROP FUNCTION IF EXISTS public.fn_departamentos_orden_compra();
CREATE OR REPLACE FUNCTION public.fn_departamentos_orden_compra()
RETURNS TABLE (id_departamento character varying(10), dep_nombre character varying(50))
LANGUAGE sql STABLE
AS $$
    SELECT d.id_departamento, d.dep_nombre
    FROM public.departamentos d
    WHERE d.estado_dep = 'ACT'
    ORDER BY d.dep_nombre
$$;;

DROP FUNCTION IF EXISTS public.fn_empleados_orden_compra();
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
$$;;

-- -------------------
--       auditoria
-- -------------------

-- Función de auditoría: registra INSERT/UPDATE/DELETE en public.logs
CREATE OR REPLACE FUNCTION public.fn_auditar_cambios()
 RETURNS trigger
 LANGUAGE plpgsql
AS $function$
DECLARE
  v_clave text;
  v_numero bigint;
BEGIN
  SELECT string_agg(format('%s=%s', a.attname,
         CASE WHEN TG_OP = 'DELETE' THEN to_jsonb(OLD)->>a.attname
              ELSE to_jsonb(NEW)->>a.attname END),
         ', ' ORDER BY k.ordinality)
    INTO v_clave
    FROM pg_index i
    CROSS JOIN LATERAL unnest(i.indkey) WITH ORDINALITY k(attnum, ordinality)
    JOIN pg_attribute a ON a.attrelid = i.indrelid AND a.attnum = k.attnum
   WHERE i.indrelid = TG_RELID AND i.indisprimary;

  PERFORM pg_advisory_xact_lock(hashtext('logs_id'));
  SELECT COALESCE(MAX(SUBSTRING(id_log FROM 4)::bigint), 0) + 1
    INTO v_numero FROM public.logs WHERE id_log ~ '^LOG[0-9]+$';

  INSERT INTO public.logs (
    id_log, log_fecha, log_usuario, log_accion, log_tabla, log_detalle,
    dispositivo, data_antes, data_despues
  ) VALUES (
    'LOG' || LPAD(v_numero::text, 6, '0'),
    CURRENT_TIMESTAMP,
    LEFT(current_user, 50),
    TG_OP,
    TG_TABLE_NAME,
    LEFT(COALESCE('Clave: ' || v_clave, 'Registro sin clave primaria'), 255),
    inet_client_addr()::text,
    CASE WHEN TG_OP IN ('UPDATE', 'DELETE') THEN to_jsonb(OLD)::text ELSE NULL END,
    CASE WHEN TG_OP IN ('INSERT', 'UPDATE') THEN to_jsonb(NEW)::text ELSE NULL END
  );
  RETURN COALESCE(NEW, OLD);
END;
$function$;;

-- Fin de funciones
