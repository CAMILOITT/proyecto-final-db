-- Autor: Camilo Torres
-- 04_vistas.sql - Vistas
-- Vistas del sistema, separadas por módulo.

SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;

-- -------------------
--       compras
-- -------------------

DROP VIEW IF EXISTS public.vw_ordenes_compra CASCADE;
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
) t ON TRUE;;

DROP VIEW IF EXISTS public.vw_detalle_orden_compra CASCADE;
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
JOIN public.productos p ON p.id_producto = d.id_producto;;

-- Fin de vistas
