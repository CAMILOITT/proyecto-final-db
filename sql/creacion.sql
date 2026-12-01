CREATE TYPE "estado_general" AS ENUM (
  'ACT',
  'INA'
);

CREATE TYPE "estado_documento" AS ENUM (
  'ABI',
  'APR',
  'ANU'
);

CREATE TYPE "estado_recepcion" AS ENUM (
  'PEN',
  'REC',
  'CAN'
);

CREATE TYPE "estado_entrega" AS ENUM (
  'PEN',
  'ENT',
  'CAN'
);

CREATE TYPE "estado_asiento" AS ENUM (
  'ABI',
  'PEN',
  'ERR',
  'APR',
  'ANU'
);

CREATE TYPE "estado_cuenta_corriente" AS ENUM (
  'PEN',
  'PAG',
  'VEN'
);

CREATE TYPE "estado_periodo" AS ENUM (
  'ABI',
  'CER'
);

CREATE TYPE "tipo_persona" AS ENUM (
  'NAT',
  'JUR'
);

CREATE TYPE "sexo" AS ENUM (
  'H',
  'M',
  'NA'
);

CREATE TYPE "tipo_contrato" AS ENUM (
  'PERMANENTE',
  'TEMPORAL',
  'TERCERIZADO',
  'SERV_PROF'
);

CREATE TYPE "parentesco" AS ENUM (
  'HIJO',
  'CONYUGE',
  'PADRE',
  'MADRE',
  'OTRO'
);

CREATE TYPE "tipo_asistencia" AS ENUM (
  'ASISTENCIA',
  'FALTA_JUSTIFICADA',
  'FALTA_INJUSTIFICADA',
  'ATRASO'
);

CREATE TYPE "tipo_rubro" AS ENUM (
  'ING',
  'DES'
);

CREATE TYPE "tipo_movimiento_inv" AS ENUM (
  'ING',
  'EGR',
  'AJU'
);

CREATE TYPE "tipo_ajuste" AS ENUM (
  'ING',
  'EGR'
);

CREATE TYPE "origen_movimiento" AS ENUM (
  'RECEPCION',
  'ENTREGA',
  'AJUSTE',
  'DEVOLUCION'
);

CREATE TYPE "tipo_devolucion" AS ENUM (
  'VEN',
  'COM'
);

CREATE TYPE "tipo_cuenta_contable" AS ENUM (
  'MAY',
  'DET'
);

CREATE TYPE "naturaleza_cuenta" AS ENUM (
  'D',
  'A'
);

CREATE TYPE "origen_asiento" AS ENUM (
  'MANUAL',
  'COMPRA',
  'VENTA',
  'AJUSTE',
  'NOMINA',
  'DEVOLUCION',
  'TESORERIA'
);

CREATE TABLE "regiones" (
  "reg_codigo" varchar(10) PRIMARY KEY NOT NULL,
  "reg_nombre" varchar(60) NOT NULL,
  "reg_estado" estado_general NOT NULL DEFAULT 'ACT'
);

CREATE TABLE "provincias" (
  "prov_geo_codigo" varchar(10) PRIMARY KEY NOT NULL,
  "reg_codigo" varchar(10) NOT NULL,
  "prov_geo_nombre" varchar(60) NOT NULL,
  "prov_geo_estado" estado_general NOT NULL DEFAULT 'ACT'
);

CREATE TABLE "ciudades" (
  "ciu_codigo" varchar(10) PRIMARY KEY NOT NULL,
  "prov_geo_codigo" varchar(10) NOT NULL,
  "ciu_nombre" varchar(60) NOT NULL,
  "ciu_estado" estado_general NOT NULL DEFAULT 'ACT'
);

CREATE TABLE "departamentos" (
  "dep_codigo" varchar(12) PRIMARY KEY NOT NULL,
  "dep_nombre" varchar(60) NOT NULL,
  "dep_presupuesto_compras" decimal(12,2) NOT NULL DEFAULT 0,
  "emp_codigo_jefe" varchar(12),
  "dep_estado" estado_general NOT NULL DEFAULT 'ACT'
);

CREATE TABLE "centros_costo" (
  "cc_codigo" varchar(12) PRIMARY KEY NOT NULL,
  "dep_codigo" varchar(12) NOT NULL,
  "cc_nombre" varchar(80) NOT NULL,
  "cc_estado" estado_general NOT NULL DEFAULT 'ACT'
);

CREATE TABLE "cargos" (
  "car_codigo" varchar(12) PRIMARY KEY NOT NULL,
  "car_nombre" varchar(80) NOT NULL,
  "car_estado" estado_general NOT NULL DEFAULT 'ACT'
);

CREATE TABLE "bodegas" (
  "bod_codigo" varchar(10) PRIMARY KEY NOT NULL,
  "ciu_codigo" varchar(10) NOT NULL,
  "bod_nombre" varchar(60) NOT NULL,
  "bod_direccion" varchar(150),
  "bod_estado" estado_general NOT NULL DEFAULT 'ACT'
);

CREATE TABLE "perchas" (
  "per_codigo" varchar(12) PRIMARY KEY NOT NULL,
  "bod_codigo" varchar(10) NOT NULL,
  "per_letra" varchar(5) NOT NULL,
  "per_nivel" int NOT NULL,
  "per_estado" estado_general NOT NULL DEFAULT 'ACT'
);

CREATE TABLE "empleados" (
  "emp_codigo" varchar(12) PRIMARY KEY NOT NULL,
  "dep_codigo" varchar(12) NOT NULL,
  "cc_codigo" varchar(12) NOT NULL,
  "car_codigo" varchar(12) NOT NULL,
  "ciu_codigo" varchar(10) NOT NULL,
  "emp_identificacion" varchar(15) UNIQUE NOT NULL,
  "emp_nombre1" varchar(40) NOT NULL,
  "emp_nombre2" varchar(40),
  "emp_apellido_paterno" varchar(40) NOT NULL,
  "emp_apellido_materno" varchar(40),
  "emp_fecha_nacimiento" date NOT NULL,
  "emp_sexo" sexo NOT NULL,
  "emp_tipo_sangre" varchar(5),
  "emp_direccion" varchar(150),
  "emp_telefono_convencional" varchar(15),
  "emp_celular" varchar(15),
  "emp_email" varchar(80) UNIQUE NOT NULL,
  "emp_foto_url" varchar(255),
  "emp_tipo_contrato" tipo_contrato NOT NULL,
  "emp_sueldo_base" decimal(10,2) NOT NULL,
  "emp_porcentaje_comision" decimal(5,2) NOT NULL DEFAULT 0,
  "emp_banco" varchar(60),
  "emp_numero_cuenta" varchar(30),
  "emp_fecha_ingreso" date NOT NULL,
  "emp_estado" estado_general NOT NULL DEFAULT 'ACT'
);

CREATE TABLE "historial_cargos" (
  "hist_codigo" varchar(12) PRIMARY KEY NOT NULL,
  "emp_codigo" varchar(12) NOT NULL,
  "car_codigo" varchar(12) NOT NULL,
  "dep_codigo" varchar(12) NOT NULL,
  "hist_sueldo" decimal(10,2) NOT NULL,
  "hist_fecha_inicio" date NOT NULL,
  "hist_fecha_fin" date,
  "hist_motivo" varchar(100)
);

CREATE TABLE "capacitaciones_empleado" (
  "cap_codigo" varchar(12) PRIMARY KEY NOT NULL,
  "emp_codigo" varchar(12) NOT NULL,
  "cap_nombre" varchar(120) NOT NULL,
  "cap_institucion" varchar(100),
  "cap_horas" int NOT NULL,
  "cap_fecha_inicio" date NOT NULL,
  "cap_fecha_fin" date,
  "cap_reconocimiento" varchar(120)
);

CREATE TABLE "cargas_familiares" (
  "carfam_codigo" varchar(12) PRIMARY KEY NOT NULL,
  "emp_codigo" varchar(12) NOT NULL,
  "carfam_cedula" varchar(15) UNIQUE,
  "carfam_nombre1" varchar(40) NOT NULL,
  "carfam_nombre2" varchar(40),
  "carfam_apellido_paterno" varchar(40) NOT NULL,
  "carfam_apellido_materno" varchar(40),
  "carfam_fecha_nacimiento" date NOT NULL,
  "carfam_sexo" sexo NOT NULL,
  "carfam_parentesco" parentesco NOT NULL,
  "carfam_estado_civil" varchar(20),
  "carfam_dependiente" boolean NOT NULL DEFAULT true,
  "carfam_estado" estado_general NOT NULL DEFAULT 'ACT'
);

CREATE TABLE "asistencias" (
  "asi_codigo" varchar(12) PRIMARY KEY NOT NULL,
  "emp_codigo" varchar(12) NOT NULL,
  "asi_fecha" date NOT NULL,
  "asi_tipo" tipo_asistencia NOT NULL,
  "asi_observacion" varchar(150)
);

CREATE TABLE "rubros_nomina" (
  "rub_codigo" varchar(10) PRIMARY KEY NOT NULL,
  "rub_nombre" varchar(80) NOT NULL,
  "rub_tipo" tipo_rubro NOT NULL,
  "rub_estado" estado_general NOT NULL DEFAULT 'ACT'
);

CREATE TABLE "rol_pagos" (
  "rol_codigo" varchar(12) PRIMARY KEY NOT NULL,
  "emp_codigo" varchar(12) NOT NULL,
  "rol_anio" int NOT NULL,
  "rol_mes" int NOT NULL,
  "rol_fecha_pago" date,
  "rol_total_ingresos" decimal(10,2) NOT NULL,
  "rol_total_descuentos" decimal(10,2) NOT NULL,
  "rol_neto" decimal(10,2) NOT NULL,
  "rol_estado" estado_documento NOT NULL DEFAULT 'ABI'
);

CREATE TABLE "detalle_rol_pagos" (
  "detrol_codigo" varchar(12) PRIMARY KEY NOT NULL,
  "rol_codigo" varchar(12) NOT NULL,
  "rub_codigo" varchar(10) NOT NULL,
  "detrol_cantidad" decimal(8,2) NOT NULL DEFAULT 1,
  "detrol_valor" decimal(10,2) NOT NULL,
  "detrol_estado" estado_documento NOT NULL DEFAULT 'ABI'
);

CREATE TABLE "categorias_producto" (
  "cat_codigo" varchar(10) PRIMARY KEY NOT NULL,
  "cat_nombre" varchar(60) NOT NULL,
  "cat_estado" estado_general NOT NULL DEFAULT 'ACT'
);

CREATE TABLE "unidades_medida" (
  "uni_codigo" varchar(10) PRIMARY KEY NOT NULL,
  "uni_nombre" varchar(40) NOT NULL
);

CREATE TABLE "productos" (
  "prod_codigo" varchar(12) PRIMARY KEY NOT NULL,
  "cat_codigo" varchar(10) NOT NULL,
  "prod_codigo_barras" varchar(30) UNIQUE,
  "prod_nombre" varchar(100) NOT NULL,
  "uni_codigo_compra" varchar(10) NOT NULL,
  "uni_codigo_venta" varchar(10) NOT NULL,
  "prod_factor_conversion" decimal(10,4) NOT NULL DEFAULT 1,
  "prod_costo" decimal(10,2) NOT NULL,
  "prod_precio" decimal(10,2) NOT NULL,
  "prod_porcentaje_iva" decimal(5,2) NOT NULL DEFAULT 15,
  "prod_aplica_ice" boolean NOT NULL DEFAULT false,
  "prod_estado" estado_general NOT NULL DEFAULT 'ACT'
);

CREATE TABLE "producto_percha" (
  "prod_codigo" varchar(12) NOT NULL,
  "per_codigo" varchar(12) NOT NULL,
  "pp_stock" decimal(12,2) NOT NULL DEFAULT 0,
  "pp_stock_minimo" decimal(12,2) NOT NULL DEFAULT 0,
  PRIMARY KEY ("prod_codigo", "per_codigo")
);

CREATE TABLE "movimientos_inventario" (
  "mov_codigo" varchar(15) PRIMARY KEY NOT NULL,
  "prod_codigo" varchar(12) NOT NULL,
  "per_codigo" varchar(12) NOT NULL,
  "mov_fecha" timestamp NOT NULL,
  "mov_tipo" tipo_movimiento_inv NOT NULL,
  "mov_origen_tipo" origen_movimiento NOT NULL,
  "mov_origen_codigo" varchar(15) NOT NULL,
  "mov_cantidad" decimal(12,2) NOT NULL,
  "mov_costo_unitario" decimal(10,2) NOT NULL,
  "mov_saldo_anterior" decimal(12,2) NOT NULL,
  "mov_saldo_actual" decimal(12,2) NOT NULL
);

CREATE TABLE "proveedores" (
  "prov_codigo" varchar(10) PRIMARY KEY NOT NULL,
  "ciu_codigo" varchar(10) NOT NULL,
  "prov_razon_social" varchar(100) NOT NULL,
  "prov_ruc" varchar(13) UNIQUE NOT NULL,
  "prov_direccion" varchar(150),
  "prov_telefono_convencional" varchar(15),
  "prov_celular" varchar(15),
  "prov_email" varchar(80),
  "prov_tipo" tipo_persona NOT NULL,
  "prov_estado" estado_general NOT NULL DEFAULT 'ACT'
);

CREATE TABLE "producto_proveedor" (
  "prod_codigo" varchar(12) NOT NULL,
  "prov_codigo" varchar(10) NOT NULL,
  "pp_costo_referencial" decimal(10,2) NOT NULL,
  "pp_tiempo_entrega_dias" int,
  "pp_calidad_score" int,
  "pp_cumplimiento_score" int,
  "pp_entrega_oficina" boolean NOT NULL DEFAULT true,
  "pp_estado" estado_general NOT NULL DEFAULT 'ACT',
  PRIMARY KEY ("prod_codigo", "prov_codigo")
);

CREATE TABLE "ordenes_compra" (
  "oc_codigo" varchar(12) PRIMARY KEY NOT NULL,
  "oc_numero" varchar(20) UNIQUE NOT NULL,
  "emp_codigo_solicita" varchar(12) NOT NULL,
  "emp_codigo_aprueba" varchar(12),
  "prov_codigo" varchar(10) NOT NULL,
  "dep_codigo" varchar(12) NOT NULL,
  "oc_fecha" timestamp NOT NULL,
  "oc_fecha_entrega_estimada" date,
  "oc_subtotal" decimal(12,2) NOT NULL,
  "oc_descuento" decimal(12,2) NOT NULL DEFAULT 0,
  "oc_iva" decimal(12,2) NOT NULL,
  "oc_ice" decimal(12,2) NOT NULL DEFAULT 0,
  "oc_total" decimal(12,2) NOT NULL,
  "oc_estado" estado_documento NOT NULL DEFAULT 'ABI'
);

CREATE TABLE "detalle_orden_compra" (
  "dtoc_codigo" varchar(12) PRIMARY KEY NOT NULL,
  "oc_codigo" varchar(12) NOT NULL,
  "prod_codigo" varchar(12) NOT NULL,
  "uni_codigo" varchar(10) NOT NULL,
  "dtoc_cantidad" decimal(10,2) NOT NULL,
  "dtoc_precio_unitario" decimal(10,2) NOT NULL,
  "dtoc_estado" estado_documento NOT NULL DEFAULT 'ABI'
);

CREATE TABLE "recepciones" (
  "rec_codigo" varchar(12) PRIMARY KEY NOT NULL,
  "oc_codigo" varchar(12) NOT NULL,
  "bod_codigo" varchar(10) NOT NULL,
  "emp_codigo" varchar(12) NOT NULL,
  "rec_fecha" timestamp NOT NULL,
  "rec_estado" estado_recepcion NOT NULL DEFAULT 'PEN'
);

CREATE TABLE "detalle_recepcion" (
  "detrec_codigo" varchar(12) PRIMARY KEY NOT NULL,
  "rec_codigo" varchar(12) NOT NULL,
  "prod_codigo" varchar(12) NOT NULL,
  "per_codigo" varchar(12) NOT NULL,
  "detrec_cantidad_recibida" decimal(10,2) NOT NULL,
  "detrec_diferencia" decimal(10,2) NOT NULL DEFAULT 0,
  "detrec_motivo_diferencia" varchar(150),
  "detrec_estado" estado_recepcion NOT NULL DEFAULT 'PEN'
);

CREATE TABLE "ajustes_inventario" (
  "aju_codigo" varchar(12) PRIMARY KEY NOT NULL,
  "aju_numero" varchar(20) UNIQUE NOT NULL,
  "bod_codigo" varchar(10) NOT NULL,
  "emp_codigo_solicita" varchar(12) NOT NULL,
  "emp_codigo_autoriza" varchar(12),
  "aju_fecha" timestamp NOT NULL,
  "aju_motivo" varchar(150) NOT NULL,
  "aju_total" decimal(12,2) NOT NULL DEFAULT 0,
  "aju_estado" estado_documento NOT NULL DEFAULT 'ABI'
);

CREATE TABLE "detalle_ajuste" (
  "detaj_codigo" varchar(12) PRIMARY KEY NOT NULL,
  "aju_codigo" varchar(12) NOT NULL,
  "prod_codigo" varchar(12) NOT NULL,
  "per_codigo" varchar(12) NOT NULL,
  "detaj_tipo" tipo_ajuste NOT NULL,
  "detaj_cantidad" decimal(10,2) NOT NULL,
  "detaj_nueva_cantidad" decimal(10,2) NOT NULL,
  "detaj_costo_unitario" decimal(10,2) NOT NULL,
  "detaj_subtotal" decimal(12,2) NOT NULL,
  "detaj_estado" estado_documento NOT NULL DEFAULT 'ABI'
);

CREATE TABLE "cuentas_por_pagar" (
  "cxp_codigo" varchar(12) PRIMARY KEY NOT NULL,
  "oc_codigo" varchar(12) NOT NULL,
  "prov_codigo" varchar(10) NOT NULL,
  "cxp_numero_factura_prov" varchar(25) NOT NULL,
  "cxp_fecha_emision" date NOT NULL,
  "cxp_fecha_vencimiento" date NOT NULL,
  "cxp_valor_total" decimal(12,2) NOT NULL,
  "cxp_retencion_iva" decimal(12,2) NOT NULL DEFAULT 0,
  "cxp_retencion_renta" decimal(12,2) NOT NULL DEFAULT 0,
  "cxp_saldo" decimal(12,2) NOT NULL,
  "cxp_estado" estado_cuenta_corriente NOT NULL DEFAULT 'PEN'
);

CREATE TABLE "pagos_cxp" (
  "pagcxp_codigo" varchar(12) PRIMARY KEY NOT NULL,
  "cxp_codigo" varchar(12) NOT NULL,
  "fp_codigo" varchar(10) NOT NULL,
  "pagcxp_fecha" date NOT NULL,
  "pagcxp_monto" decimal(12,2) NOT NULL,
  "pagcxp_referencia" varchar(50)
);

CREATE TABLE "clientes" (
  "cli_codigo" varchar(12) PRIMARY KEY NOT NULL,
  "ciu_codigo" varchar(10) NOT NULL,
  "cli_identificacion" varchar(15) UNIQUE NOT NULL,
  "cli_tipo" tipo_persona NOT NULL,
  "cli_razon_social" varchar(120),
  "cli_nombre1" varchar(40),
  "cli_nombre2" varchar(40),
  "cli_apellido_paterno" varchar(40),
  "cli_apellido_materno" varchar(40),
  "cli_direccion" varchar(150),
  "cli_telefono_convencional" varchar(15),
  "cli_celular" varchar(15),
  "cli_email" varchar(80),
  "cli_porcentaje_descuento" decimal(5,2) NOT NULL DEFAULT 0,
  "cli_cupo_credito" decimal(12,2) NOT NULL DEFAULT 0,
  "cli_estado" estado_general NOT NULL DEFAULT 'ACT'
);

CREATE TABLE "formas_pago" (
  "fp_codigo" varchar(10) PRIMARY KEY NOT NULL,
  "fp_nombre" varchar(40) NOT NULL
);

CREATE TABLE "facturas" (
  "fac_codigo" varchar(15) PRIMARY KEY NOT NULL,
  "fac_numero" varchar(20) UNIQUE NOT NULL,
  "fac_clave_acceso" varchar(49) UNIQUE,
  "cli_codigo" varchar(12) NOT NULL,
  "emp_codigo_vendedor" varchar(12) NOT NULL,
  "emp_codigo_aprueba" varchar(12),
  "fp_codigo" varchar(10) NOT NULL,
  "fac_cuotas" int NOT NULL DEFAULT 1,
  "fac_fecha" timestamp NOT NULL,
  "fac_descripcion" varchar(150),
  "fac_subtotal" decimal(12,2) NOT NULL,
  "fac_descuento" decimal(12,2) NOT NULL DEFAULT 0,
  "fac_iva" decimal(12,2) NOT NULL,
  "fac_ice" decimal(12,2) NOT NULL DEFAULT 0,
  "fac_total" decimal(12,2) NOT NULL,
  "fac_estado" estado_documento NOT NULL DEFAULT 'ABI'
);

CREATE TABLE "detalle_factura" (
  "detfac_codigo" varchar(12) PRIMARY KEY NOT NULL,
  "fac_codigo" varchar(15) NOT NULL,
  "prod_codigo" varchar(12) NOT NULL,
  "detfac_cantidad" decimal(10,2) NOT NULL,
  "detfac_precio_unitario" decimal(10,2) NOT NULL,
  "detfac_descuento" decimal(10,2) NOT NULL DEFAULT 0,
  "detfac_iva" decimal(10,2) NOT NULL DEFAULT 0,
  "detfac_ice" decimal(10,2) NOT NULL DEFAULT 0,
  "detfac_estado" estado_documento NOT NULL DEFAULT 'ABI'
);

CREATE TABLE "cuentas_por_cobrar" (
  "cxc_codigo" varchar(12) PRIMARY KEY NOT NULL,
  "fac_codigo" varchar(15) NOT NULL,
  "cxc_numero_cuota" int NOT NULL,
  "cxc_fecha_vencimiento" date NOT NULL,
  "cxc_valor_cuota" decimal(12,2) NOT NULL,
  "cxc_retencion_iva" decimal(12,2) NOT NULL DEFAULT 0,
  "cxc_retencion_renta" decimal(12,2) NOT NULL DEFAULT 0,
  "cxc_saldo" decimal(12,2) NOT NULL,
  "cxc_estado" estado_cuenta_corriente NOT NULL DEFAULT 'PEN'
);

CREATE TABLE "pagos_cxc" (
  "pagcxc_codigo" varchar(12) PRIMARY KEY NOT NULL,
  "cxc_codigo" varchar(12) NOT NULL,
  "fp_codigo" varchar(10) NOT NULL,
  "pagcxc_fecha" date NOT NULL,
  "pagcxc_monto" decimal(12,2) NOT NULL,
  "pagcxc_referencia" varchar(50)
);

CREATE TABLE "entregas" (
  "ent_codigo" varchar(12) PRIMARY KEY NOT NULL,
  "ent_numero" varchar(20) UNIQUE NOT NULL,
  "fac_codigo" varchar(15) NOT NULL,
  "bod_codigo" varchar(10) NOT NULL,
  "emp_codigo" varchar(12) NOT NULL,
  "ent_fecha" timestamp NOT NULL,
  "ent_motivo" varchar(100) NOT NULL,
  "ent_destino" varchar(150) NOT NULL,
  "ent_estado" estado_entrega NOT NULL DEFAULT 'PEN'
);

CREATE TABLE "detalle_entrega" (
  "deten_codigo" varchar(12) PRIMARY KEY NOT NULL,
  "ent_codigo" varchar(12) NOT NULL,
  "prod_codigo" varchar(12) NOT NULL,
  "per_codigo" varchar(12) NOT NULL,
  "deten_cantidad_entregada" decimal(10,2) NOT NULL,
  "deten_diferencia" decimal(10,2) NOT NULL DEFAULT 0,
  "deten_motivo_diferencia" varchar(150),
  "deten_estado" estado_entrega NOT NULL DEFAULT 'PEN'
);

CREATE TABLE "devoluciones" (
  "dev_codigo" varchar(12) PRIMARY KEY NOT NULL,
  "dev_tipo" tipo_devolucion NOT NULL,
  "fac_codigo" varchar(15),
  "oc_codigo" varchar(12),
  "bod_codigo" varchar(10) NOT NULL,
  "emp_codigo" varchar(12) NOT NULL,
  "dev_fecha" timestamp NOT NULL,
  "dev_motivo" varchar(150) NOT NULL,
  "dev_estado" estado_documento NOT NULL DEFAULT 'ABI'
);

CREATE TABLE "detalle_devolucion" (
  "detdev_codigo" varchar(12) PRIMARY KEY NOT NULL,
  "dev_codigo" varchar(12) NOT NULL,
  "prod_codigo" varchar(12) NOT NULL,
  "per_codigo" varchar(12) NOT NULL,
  "detdev_cantidad" decimal(10,2) NOT NULL,
  "detdev_precio_unitario" decimal(10,2) NOT NULL,
  "detdev_estado" estado_documento NOT NULL DEFAULT 'ABI'
);

CREATE TABLE "cuentas_contables" (
  "cuen_codigo" varchar(20) PRIMARY KEY NOT NULL,
  "cuen_codigo_padre" varchar(20),
  "cuen_tipo" tipo_cuenta_contable NOT NULL,
  "cuen_nombre" varchar(100) NOT NULL,
  "cuen_naturaleza" naturaleza_cuenta NOT NULL,
  "cuen_estado" estado_general NOT NULL DEFAULT 'ACT'
);

CREATE TABLE "periodos_contables" (
  "percon_codigo" varchar(10) PRIMARY KEY NOT NULL,
  "percon_anio" int NOT NULL,
  "percon_mes" int NOT NULL,
  "percon_estado" estado_periodo NOT NULL DEFAULT 'ABI'
);

CREATE TABLE "asientos_contables" (
  "asi_codigo" varchar(12) PRIMARY KEY NOT NULL,
  "percon_codigo" varchar(10) NOT NULL,
  "emp_codigo" varchar(12) NOT NULL,
  "asi_origen_tipo" origen_asiento NOT NULL,
  "asi_origen_codigo" varchar(15),
  "asi_fecha" timestamp NOT NULL,
  "asi_descripcion" varchar(150) NOT NULL,
  "asi_total_debe" decimal(12,2) NOT NULL,
  "asi_total_haber" decimal(12,2) NOT NULL,
  "asi_estado" estado_asiento NOT NULL DEFAULT 'ABI'
);

CREATE TABLE "detalle_asiento_contable" (
  "detasi_codigo" varchar(12) PRIMARY KEY NOT NULL,
  "asi_codigo" varchar(12) NOT NULL,
  "cuen_codigo" varchar(20) NOT NULL,
  "cc_codigo" varchar(12),
  "detasi_debe" decimal(12,2) NOT NULL DEFAULT 0,
  "detasi_haber" decimal(12,2) NOT NULL DEFAULT 0,
  "detasi_estado" estado_asiento NOT NULL DEFAULT 'ABI'
);

CREATE TABLE "cuentas_bancarias_empresa" (
  "cbe_codigo" varchar(12) PRIMARY KEY NOT NULL,
  "cuen_codigo" varchar(20) NOT NULL,
  "cbe_banco" varchar(60) NOT NULL,
  "cbe_numero_cuenta" varchar(30) UNIQUE NOT NULL,
  "cbe_estado" estado_general NOT NULL DEFAULT 'ACT'
);

CREATE TABLE "conciliaciones_bancarias" (
  "conb_codigo" varchar(12) PRIMARY KEY NOT NULL,
  "cbe_codigo" varchar(12) NOT NULL,
  "percon_codigo" varchar(10) NOT NULL,
  "conb_fecha" date NOT NULL,
  "conb_saldo_libros" decimal(12,2) NOT NULL,
  "conb_saldo_banco" decimal(12,2) NOT NULL,
  "conb_diferencia" decimal(12,2) NOT NULL,
  "conb_estado" estado_documento NOT NULL DEFAULT 'ABI'
);

CREATE UNIQUE INDEX ON "perchas" ("bod_codigo", "per_letra", "per_nivel");

CREATE UNIQUE INDEX ON "asistencias" ("emp_codigo", "asi_fecha");

CREATE UNIQUE INDEX ON "rol_pagos" ("emp_codigo", "rol_anio", "rol_mes");

CREATE UNIQUE INDEX ON "periodos_contables" ("percon_anio", "percon_mes");

COMMENT ON COLUMN "departamentos"."emp_codigo_jefe" IS 'Agregar FK vía ALTER TABLE por referencia circular con empleados';

COMMENT ON COLUMN "producto_proveedor"."pp_calidad_score" IS 'Escala 1-5';

COMMENT ON COLUMN "producto_proveedor"."pp_cumplimiento_score" IS 'Escala 1-5';

COMMENT ON COLUMN "facturas"."fac_numero" IS 'Formato SRI: 001-002-000000007';

COMMENT ON COLUMN "facturas"."fac_cuotas" IS 'Máximo 12 cuotas según regla de negocio';

COMMENT ON COLUMN "devoluciones"."fac_codigo" IS 'Exclusivo con oc_codigo según dev_tipo';

COMMENT ON COLUMN "detalle_asiento_contable"."cuen_codigo" IS 'Solo cuentas con cuen_tipo = DET';

ALTER TABLE "provincias" ADD FOREIGN KEY ("reg_codigo") REFERENCES "regiones" ("reg_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "ciudades" ADD FOREIGN KEY ("prov_geo_codigo") REFERENCES "provincias" ("prov_geo_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "departamentos" ADD FOREIGN KEY ("emp_codigo_jefe") REFERENCES "empleados" ("emp_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "centros_costo" ADD FOREIGN KEY ("dep_codigo") REFERENCES "departamentos" ("dep_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "bodegas" ADD FOREIGN KEY ("ciu_codigo") REFERENCES "ciudades" ("ciu_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "perchas" ADD FOREIGN KEY ("bod_codigo") REFERENCES "bodegas" ("bod_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "empleados" ADD FOREIGN KEY ("dep_codigo") REFERENCES "departamentos" ("dep_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "empleados" ADD FOREIGN KEY ("cc_codigo") REFERENCES "centros_costo" ("cc_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "empleados" ADD FOREIGN KEY ("car_codigo") REFERENCES "cargos" ("car_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "empleados" ADD FOREIGN KEY ("ciu_codigo") REFERENCES "ciudades" ("ciu_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "historial_cargos" ADD FOREIGN KEY ("emp_codigo") REFERENCES "empleados" ("emp_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "historial_cargos" ADD FOREIGN KEY ("car_codigo") REFERENCES "cargos" ("car_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "historial_cargos" ADD FOREIGN KEY ("dep_codigo") REFERENCES "departamentos" ("dep_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "capacitaciones_empleado" ADD FOREIGN KEY ("emp_codigo") REFERENCES "empleados" ("emp_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "cargas_familiares" ADD FOREIGN KEY ("emp_codigo") REFERENCES "empleados" ("emp_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "asistencias" ADD FOREIGN KEY ("emp_codigo") REFERENCES "empleados" ("emp_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "rol_pagos" ADD FOREIGN KEY ("emp_codigo") REFERENCES "empleados" ("emp_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "detalle_rol_pagos" ADD FOREIGN KEY ("rol_codigo") REFERENCES "rol_pagos" ("rol_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "detalle_rol_pagos" ADD FOREIGN KEY ("rub_codigo") REFERENCES "rubros_nomina" ("rub_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "productos" ADD FOREIGN KEY ("cat_codigo") REFERENCES "categorias_producto" ("cat_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "productos" ADD FOREIGN KEY ("uni_codigo_compra") REFERENCES "unidades_medida" ("uni_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "productos" ADD FOREIGN KEY ("uni_codigo_venta") REFERENCES "unidades_medida" ("uni_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "producto_percha" ADD FOREIGN KEY ("prod_codigo") REFERENCES "productos" ("prod_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "producto_percha" ADD FOREIGN KEY ("per_codigo") REFERENCES "perchas" ("per_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "movimientos_inventario" ADD FOREIGN KEY ("prod_codigo") REFERENCES "productos" ("prod_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "movimientos_inventario" ADD FOREIGN KEY ("per_codigo") REFERENCES "perchas" ("per_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "proveedores" ADD FOREIGN KEY ("ciu_codigo") REFERENCES "ciudades" ("ciu_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "producto_proveedor" ADD FOREIGN KEY ("prod_codigo") REFERENCES "productos" ("prod_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "producto_proveedor" ADD FOREIGN KEY ("prov_codigo") REFERENCES "proveedores" ("prov_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "ordenes_compra" ADD FOREIGN KEY ("emp_codigo_solicita") REFERENCES "empleados" ("emp_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "ordenes_compra" ADD FOREIGN KEY ("emp_codigo_aprueba") REFERENCES "empleados" ("emp_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "ordenes_compra" ADD FOREIGN KEY ("prov_codigo") REFERENCES "proveedores" ("prov_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "ordenes_compra" ADD FOREIGN KEY ("dep_codigo") REFERENCES "departamentos" ("dep_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "detalle_orden_compra" ADD FOREIGN KEY ("oc_codigo") REFERENCES "ordenes_compra" ("oc_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "detalle_orden_compra" ADD FOREIGN KEY ("prod_codigo") REFERENCES "productos" ("prod_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "detalle_orden_compra" ADD FOREIGN KEY ("uni_codigo") REFERENCES "unidades_medida" ("uni_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "recepciones" ADD FOREIGN KEY ("oc_codigo") REFERENCES "ordenes_compra" ("oc_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "recepciones" ADD FOREIGN KEY ("bod_codigo") REFERENCES "bodegas" ("bod_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "recepciones" ADD FOREIGN KEY ("emp_codigo") REFERENCES "empleados" ("emp_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "detalle_recepcion" ADD FOREIGN KEY ("rec_codigo") REFERENCES "recepciones" ("rec_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "detalle_recepcion" ADD FOREIGN KEY ("prod_codigo") REFERENCES "productos" ("prod_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "detalle_recepcion" ADD FOREIGN KEY ("per_codigo") REFERENCES "perchas" ("per_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "ajustes_inventario" ADD FOREIGN KEY ("bod_codigo") REFERENCES "bodegas" ("bod_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "ajustes_inventario" ADD FOREIGN KEY ("emp_codigo_solicita") REFERENCES "empleados" ("emp_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "ajustes_inventario" ADD FOREIGN KEY ("emp_codigo_autoriza") REFERENCES "empleados" ("emp_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "detalle_ajuste" ADD FOREIGN KEY ("aju_codigo") REFERENCES "ajustes_inventario" ("aju_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "detalle_ajuste" ADD FOREIGN KEY ("prod_codigo") REFERENCES "productos" ("prod_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "detalle_ajuste" ADD FOREIGN KEY ("per_codigo") REFERENCES "perchas" ("per_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "cuentas_por_pagar" ADD FOREIGN KEY ("oc_codigo") REFERENCES "ordenes_compra" ("oc_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "cuentas_por_pagar" ADD FOREIGN KEY ("prov_codigo") REFERENCES "proveedores" ("prov_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "pagos_cxp" ADD FOREIGN KEY ("cxp_codigo") REFERENCES "cuentas_por_pagar" ("cxp_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "pagos_cxp" ADD FOREIGN KEY ("fp_codigo") REFERENCES "formas_pago" ("fp_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "clientes" ADD FOREIGN KEY ("ciu_codigo") REFERENCES "ciudades" ("ciu_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "facturas" ADD FOREIGN KEY ("cli_codigo") REFERENCES "clientes" ("cli_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "facturas" ADD FOREIGN KEY ("emp_codigo_vendedor") REFERENCES "empleados" ("emp_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "facturas" ADD FOREIGN KEY ("emp_codigo_aprueba") REFERENCES "empleados" ("emp_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "facturas" ADD FOREIGN KEY ("fp_codigo") REFERENCES "formas_pago" ("fp_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "detalle_factura" ADD FOREIGN KEY ("fac_codigo") REFERENCES "facturas" ("fac_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "detalle_factura" ADD FOREIGN KEY ("prod_codigo") REFERENCES "productos" ("prod_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "cuentas_por_cobrar" ADD FOREIGN KEY ("fac_codigo") REFERENCES "facturas" ("fac_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "pagos_cxc" ADD FOREIGN KEY ("cxc_codigo") REFERENCES "cuentas_por_cobrar" ("cxc_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "pagos_cxc" ADD FOREIGN KEY ("fp_codigo") REFERENCES "formas_pago" ("fp_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "entregas" ADD FOREIGN KEY ("fac_codigo") REFERENCES "facturas" ("fac_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "entregas" ADD FOREIGN KEY ("bod_codigo") REFERENCES "bodegas" ("bod_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "entregas" ADD FOREIGN KEY ("emp_codigo") REFERENCES "empleados" ("emp_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "detalle_entrega" ADD FOREIGN KEY ("ent_codigo") REFERENCES "entregas" ("ent_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "detalle_entrega" ADD FOREIGN KEY ("prod_codigo") REFERENCES "productos" ("prod_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "detalle_entrega" ADD FOREIGN KEY ("per_codigo") REFERENCES "perchas" ("per_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "devoluciones" ADD FOREIGN KEY ("fac_codigo") REFERENCES "facturas" ("fac_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "devoluciones" ADD FOREIGN KEY ("oc_codigo") REFERENCES "ordenes_compra" ("oc_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "devoluciones" ADD FOREIGN KEY ("bod_codigo") REFERENCES "bodegas" ("bod_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "devoluciones" ADD FOREIGN KEY ("emp_codigo") REFERENCES "empleados" ("emp_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "detalle_devolucion" ADD FOREIGN KEY ("dev_codigo") REFERENCES "devoluciones" ("dev_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "detalle_devolucion" ADD FOREIGN KEY ("prod_codigo") REFERENCES "productos" ("prod_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "detalle_devolucion" ADD FOREIGN KEY ("per_codigo") REFERENCES "perchas" ("per_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "cuentas_contables" ADD FOREIGN KEY ("cuen_codigo_padre") REFERENCES "cuentas_contables" ("cuen_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "asientos_contables" ADD FOREIGN KEY ("percon_codigo") REFERENCES "periodos_contables" ("percon_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "asientos_contables" ADD FOREIGN KEY ("emp_codigo") REFERENCES "empleados" ("emp_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "detalle_asiento_contable" ADD FOREIGN KEY ("asi_codigo") REFERENCES "asientos_contables" ("asi_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "detalle_asiento_contable" ADD FOREIGN KEY ("cuen_codigo") REFERENCES "cuentas_contables" ("cuen_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "detalle_asiento_contable" ADD FOREIGN KEY ("cc_codigo") REFERENCES "centros_costo" ("cc_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "cuentas_bancarias_empresa" ADD FOREIGN KEY ("cuen_codigo") REFERENCES "cuentas_contables" ("cuen_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "conciliaciones_bancarias" ADD FOREIGN KEY ("cbe_codigo") REFERENCES "cuentas_bancarias_empresa" ("cbe_codigo") DEFERRABLE INITIALLY IMMEDIATE;

ALTER TABLE "conciliaciones_bancarias" ADD FOREIGN KEY ("percon_codigo") REFERENCES "periodos_contables" ("percon_codigo") DEFERRABLE INITIALLY IMMEDIATE;

CREATE TABLE logs (
  id_log      varchar(10) PRIMARY KEY,
  log_fecha   timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  log_usuario varchar(50),
  log_accion  varchar(30) NOT NULL,
  log_tabla   varchar(40),
  log_detalle varchar(255)
);
