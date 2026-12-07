-- ============================================================================
-- ENTREGABLE P4.4: REPORTES E INFORMES (VIEWS + INDEXES)
-- Base de datos: comercial (PostgreSQL)
-- Compatible con creacion.sql y datos.sql
-- ============================================================================

BEGIN;

-- ----------------------------------------------------------------------------
-- 1. INDICES PARA OPTIMIZAR CONSULTAS Y FILTROS DE REPORTES
-- ----------------------------------------------------------------------------
CREATE INDEX IF NOT EXISTS idx_compras_fecha_estado
    ON public.compras (oc_fecha_hora DESC, estado_oc);

CREATE INDEX IF NOT EXISTS idx_compras_proveedor
    ON public.compras (id_proveedor);

CREATE INDEX IF NOT EXISTS idx_facturas_fecha_estado
    ON public.facturas (fac_fecha_hora DESC, estado_fac);

CREATE INDEX IF NOT EXISTS idx_facturas_cliente
    ON public.facturas (id_cliente);

CREATE INDEX IF NOT EXISTS idx_productos_descripcion_estado
    ON public.productos (pro_descripcion, estado_prod);

CREATE INDEX IF NOT EXISTS idx_clientes_ciudad_nombre
    ON public.clientes (id_ciudad, cli_nombre);

CREATE INDEX IF NOT EXISTS idx_proveedores_ciudad_nombre
    ON public.proveedores (id_ciudad, prv_nombre);

CREATE INDEX IF NOT EXISTS idx_empleados_depto_estado
    ON public.empleados (id_departamento, estado_emp);

CREATE INDEX IF NOT EXISTS idx_asientos_fecha_estado
    ON public.asientos (asi_fechahora DESC, estado_asi);

CREATE INDEX IF NOT EXISTS idx_ctaxasi_cuenta
    ON public.ctaxasi (id_cuenta);

CREATE INDEX IF NOT EXISTS idx_ajustes_fecha_estado
    ON public.ajustes (aju_fechahora DESC, estado_aju);

-- ----------------------------------------------------------------------------
-- 2. VISTAS DE REPORTES POR MODULO (CONSOLIDADAS)
-- ----------------------------------------------------------------------------

-- [COMPRAS 1] Reporte de Ordenes de Compra Consolidadas
CREATE OR REPLACE VIEW public.vw_rep_ordenes_compra AS
SELECT
    c.id_compra,
    c.oc_fecha_hora AS fecha_emision,
    c.id_proveedor,
    pv.prv_nombre AS proveedor,
    ci.ciu_descripcion AS ciudad,
    COUNT(d.id_producto)::integer AS total_lineas,
    ROUND(c.oc_subtotal, 2) AS subtotal,
    ROUND(c.oc_iva, 2) AS iva,
    ROUND(c.oc_subtotal + c.oc_iva, 2) AS total,
    c.estado_oc AS estado
FROM public.compras c
JOIN public.proveedores pv ON pv.id_proveedor = c.id_proveedor
JOIN public.ciudades ci ON ci.id_ciudad = pv.id_ciudad
LEFT JOIN public.proxoc d ON d.id_compra = c.id_compra
GROUP BY c.id_compra, c.oc_fecha_hora, c.id_proveedor, pv.prv_nombre,
         ci.ciu_descripcion, c.oc_subtotal, c.oc_iva, c.estado_oc;

-- [COMPRAS 2] Proveedores y Articulos Comercializados (Costo vs Venta y Utilidad)
CREATE OR REPLACE VIEW public.vw_rep_proveedores_productos AS
SELECT DISTINCT
    pv.id_proveedor,
    pv.prv_nombre AS proveedor,
    ci.ciu_descripcion AS ciudad,
    pr.id_producto,
    pr.pro_descripcion AS producto,
    ROUND(pr.pro_valor_compra, 2) AS costo_compra,
    ROUND(pr.pro_precio_venta, 2) AS precio_venta,
    ROUND(pr.pro_precio_venta - pr.pro_valor_compra, 2) AS utilidad_unitaria,
    CASE
        WHEN pr.pro_precio_venta >= pr.pro_valor_compra THEN 'UTILIDAD'
        ELSE 'PERDIDA'
    END AS resultado,
    pv.estado_prv AS estado
FROM public.proveedores pv
JOIN public.ciudades ci ON ci.id_ciudad = pv.id_ciudad
JOIN public.compras c ON c.id_proveedor = pv.id_proveedor
JOIN public.proxoc d ON d.id_compra = c.id_compra
JOIN public.productos pr ON pr.id_producto = d.id_producto;

-- [INVENTARIOS 1] Reporte de Existencias y Valorizacion de Productos
CREATE OR REPLACE VIEW public.vw_rep_inventario_productos AS
SELECT
    p.id_producto,
    p.pro_descripcion AS producto,
    umc.um_descripcion AS um_compra,
    umv.um_descripcion AS um_venta,
    ROUND(p.pro_valor_compra, 2) AS costo_unitario,
    ROUND(p.pro_precio_venta, 2) AS precio_venta,
    p.pro_saldo_inicial AS saldo_inicial,
    p.pro_qty_ingresos AS ingresos,
    p.pro_qty_egresos AS egresos,
    p.pro_qty_ajustes AS ajustes,
    p.pro_saldo_final AS saldo_final,
    ROUND(p.pro_saldo_final * p.pro_valor_compra, 2) AS valor_inventario,
    p.estado_prod AS estado
FROM public.productos p
JOIN public.unidades_medidas umc ON umc.id_unidad_medida = p.pro_um_compra
JOIN public.unidades_medidas umv ON umv.id_unidad_medida = p.pro_um_venta;

-- [INVENTARIOS 2] Reporte de Ajustes de Inventario y Responsables
CREATE OR REPLACE VIEW public.vw_rep_ajustes_inventario AS
SELECT
    a.id_ajuste,
    a.aju_fechahora AS fecha_emision,
    a.id_usuario AS responsable,
    COALESCE(a.aju_descripcion, '') AS motivo,
    pa.id_producto,
    pr.pro_descripcion AS producto,
    pa.pxa_cantidad AS cantidad_ajuste,
    ROUND(ABS(pa.pxa_cantidad) * pr.pro_valor_compra, 2) AS monto_ajuste,
    a.estado_aju AS estado
FROM public.ajustes a
JOIN public.proxaju pa ON pa.id_ajuste = a.id_ajuste
JOIN public.productos pr ON pr.id_producto = pa.id_producto;

-- [VENTAS 1] Reporte de Facturas por Cliente y Ciudad (incluye % IVA para P4.4)
CREATE OR REPLACE VIEW public.vw_rep_facturas_clientes AS
SELECT
    f.id_factura,
    f.fac_fecha_hora AS fecha_emision,
    f.id_cliente,
    cl.cli_nombre AS cliente,
    cl.cli_ruc_ced AS ruc_cedula,
    ci.id_ciudad,
    ci.ciu_descripcion AS ciudad,
    ROUND(f.fac_subtotal, 2) AS subtotal,
    ROUND(f.fac_iva, 2) AS iva,
    ROUND(f.fac_subtotal + f.fac_iva, 2) AS total,
    f.estado_fac AS estado,
    CASE
        WHEN f.fac_subtotal > 0 THEN ROUND((f.fac_iva / f.fac_subtotal) * 100, 2)
        ELSE 0.00
    END AS porcentaje_iva
FROM public.facturas f
JOIN public.clientes cl ON cl.id_cliente = f.id_cliente
JOIN public.ciudades ci ON ci.id_ciudad = cl.id_ciudad;

-- [VENTAS 2] Top Clientes por Monto de Compra
CREATE OR REPLACE VIEW public.vw_rep_top_clientes AS
SELECT
    cl.id_cliente,
    cl.cli_nombre AS cliente,
    cl.cli_ruc_ced AS ruc_cedula,
    ci.ciu_descripcion AS ciudad,
    COUNT(f.id_factura)::integer AS total_facturas,
    ROUND(COALESCE(SUM(f.fac_subtotal + f.fac_iva), 0), 2) AS monto_total,
    cl.estado_cli AS estado
FROM public.clientes cl
JOIN public.ciudades ci ON ci.id_ciudad = cl.id_ciudad
LEFT JOIN public.facturas f ON f.id_cliente = cl.id_cliente AND f.estado_fac <> 'ANU'
GROUP BY cl.id_cliente, cl.cli_nombre, cl.cli_ruc_ced, ci.ciu_descripcion, cl.estado_cli;

-- [TALENTO HUMANO 1] Cargas Familiares por Empleado (con Edad)
CREATE OR REPLACE VIEW public.vw_rep_cargas_familiares AS
SELECT
    e.id_empleado,
    TRIM(e.emp_apellido1 || ' ' || COALESCE(e.emp_apellido2, '') || ' ' ||
         e.emp_nombre1 || ' ' || COALESCE(e.emp_nombre2, '')) AS empleado,
    d.dep_nombre AS departamento,
    c.id_carga,
    TRIM(c.car_apellido1 || ' ' || COALESCE(c.car_apellido2, '') || ' ' ||
         c.car_nombre1 || ' ' || COALESCE(c.car_nombre2, '')) AS carga_familiar,
    COALESCE(c.car_sexo::text, '') AS sexo,
    c.car_fechanacimiento AS fecha_nacimiento,
    DATE_PART('year', AGE(CURRENT_DATE, c.car_fechanacimiento))::integer AS edad,
    c.estado_car AS estado
FROM public.cargas c
JOIN public.empleados e ON e.id_empleado = c.id_empleado
JOIN public.departamentos d ON d.id_departamento = e.id_departamento;

-- [TALENTO HUMANO 2] Rol de Pagos Detallado por Empleado
CREATE OR REPLACE VIEW public.vw_rep_rol_pagos AS
SELECT
    p.id_pago,
    p.pag_descripcion AS periodo,
    p.pag_fecha_inicio AS fecha_emision,
    e.id_empleado,
    TRIM(e.emp_apellido1 || ' ' || COALESCE(e.emp_apellido2, '') || ' ' ||
         e.emp_nombre1 || ' ' || COALESCE(e.emp_nombre2, '')) AS empleado,
    d.dep_nombre AS departamento,
    ROUND(pe.emp_sueldo, 2) AS sueldo_base,
    ROUND(pe.emp_bonificaciones, 2) AS bonificaciones,
    ROUND(pe.emp_descuentos, 2) AS descuentos,
    ROUND(pe.emp_valor_neto, 2) AS neto_depositar,
    p.estado_pag AS estado
FROM public.pagxemp pe
JOIN public.pagos p ON p.id_pago = pe.id_pago
JOIN public.empleados e ON e.id_empleado = pe.id_empleado
JOIN public.departamentos d ON d.id_departamento = e.id_departamento;

-- [CONTABILIDAD 1] Diario General (Asientos y Detalle de Cuentas)
CREATE OR REPLACE VIEW public.vw_rep_diario_general AS
SELECT
    a.id_asiento,
    a.asi_fechahora AS fecha_emision,
    a.asi_descripcion AS descripcion,
    ca.cxa_linea AS linea,
    ca.id_cuenta,
    cu.cue_descripcion AS cuenta,
    ROUND(ca.cxa_debe, 2) AS debe,
    ROUND(ca.cxa_haber, 2) AS haber,
    a.estado_asi AS estado
FROM public.asientos a
JOIN public.ctaxasi ca ON ca.id_asiento = a.id_asiento
JOIN public.cuentas cu ON cu.id_cuenta = ca.id_cuenta;

-- [CONTABILIDAD 2] Balance de Comprobacion por Cuenta Contable
CREATE OR REPLACE VIEW public.vw_rep_balance_cuentas AS
SELECT
    cu.id_cuenta,
    cu.cue_descripcion AS cuenta,
    cu.cue_tipo AS tipo,
    cu.cue_nivel AS nivel,
    ROUND(COALESCE(SUM(ca.cxa_debe), 0), 2) AS total_debe,
    ROUND(COALESCE(SUM(ca.cxa_haber), 0), 2) AS total_haber,
    ROUND(COALESCE(SUM(ca.cxa_debe), 0) - COALESCE(SUM(ca.cxa_haber), 0), 2) AS saldo,
    cu.estado_cue AS estado
FROM public.cuentas cu
LEFT JOIN public.ctaxasi ca ON ca.id_cuenta = cu.id_cuenta AND ca.estado_cxa = 'ACT'
GROUP BY cu.id_cuenta, cu.cue_descripcion, cu.cue_tipo, cu.cue_nivel, cu.estado_cue;

COMMIT;