--
-- PostgreSQL database dump
--


-- Dumped from database version 18.7 (Debian 18.7-1.pgdg13+2)
-- Dumped by pg_dump version 18.7 (Debian 18.7-1.pgdg13+2)

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: ajustes; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ajustes (
    id_ajuste character varying(10) NOT NULL,
    id_usuario character varying(20) NOT NULL,
    id_bodega character varying(10),
    id_asiento character varying(10),
    aju_descripcion character varying(60),
    aju_fechahora timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    aju_num_produc integer DEFAULT 0 NOT NULL,
    estado_aju character varying(3) DEFAULT 'ABI'::character varying NOT NULL,
    CONSTRAINT ajustes_estado_aju_check CHECK (estado_aju IN ('ABI', 'APR', 'ANU')),
    CONSTRAINT ajustes_aju_num_produc_check CHECK (aju_num_produc >= 0)
);


--
-- Name: asientos; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.asientos (
    id_asiento character varying(10) NOT NULL,
    id_usuario character varying(20) NOT NULL,
    asi_descripcion character varying(120) NOT NULL,
    asi_fechahora timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    asi_total_debe numeric(15,5) DEFAULT 0 NOT NULL,
    asi_total_haber numeric(15,5) DEFAULT 0 NOT NULL,
    estado_asi character varying(3) DEFAULT 'ABI'::character varying NOT NULL,
    CONSTRAINT asientos_estado_asi_check CHECK (estado_asi IN ('ABI', 'PEN', 'CON', 'APR', 'ERR', 'MAY', 'ANU')),
    CONSTRAINT asientos_asi_total_debe_check CHECK (asi_total_debe >= 0),
    CONSTRAINT asientos_asi_total_haber_check CHECK (asi_total_haber >= 0),
    CONSTRAINT chk_partida_doble CHECK ((((estado_asi)::text <> 'MAY'::text) OR (asi_total_debe = asi_total_haber)))
);


--
-- Name: bonificaciones; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.bonificaciones (
    id_bonificacion character varying(10) NOT NULL,
    id_cuenta character varying(20),
    bon_descripcion character varying(60) NOT NULL,
    bon_tipo_calculo character varying(4) DEFAULT 'FIJO'::character varying NOT NULL,
    bon_valor numeric(15,5) DEFAULT 0 NOT NULL,
    estado_bon character varying(3) DEFAULT 'ACT'::character varying NOT NULL,
    CONSTRAINT bonificaciones_bon_tipo_calculo_check CHECK (((bon_tipo_calculo)::text = ANY ((ARRAY['FIJO'::character varying, 'PORC'::character varying])::text[]))),
    CONSTRAINT bonificaciones_bon_valor_check CHECK (bon_valor >= 0),
    CONSTRAINT bonificaciones_estado_bon_check CHECK (estado_bon IN ('ACT', 'INA')),
    CONSTRAINT bonificaciones_bon_descripcion_check CHECK (btrim(bon_descripcion) <> '')
);


--
-- Name: bonxempxpag; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.bonxempxpag (
    id_pago character varying(10) NOT NULL,
    id_empleado character varying(10) NOT NULL,
    id_bonificacion character varying(10) NOT NULL,
    bxe_fecha date NOT NULL,
    bxe_valor numeric(15,5) NOT NULL,
    estado_bxe character varying(3) DEFAULT 'ACT'::character varying NOT NULL,
    CONSTRAINT bonxempxpag_bxe_valor_check CHECK ((bxe_valor >= (0)::numeric)),
    CONSTRAINT bonxempxpag_estado_bxe_check CHECK (estado_bxe IN ('ACT', 'INA'))
);


--
-- Name: cargas; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.cargas (
    id_carga character varying(10) NOT NULL,
    id_empleado character varying(10) NOT NULL,
    car_cedula character varying(13),
    car_apellido1 character varying(30) NOT NULL,
    car_apellido2 character varying(30),
    car_nombre1 character varying(30) NOT NULL,
    car_nombre2 character varying(30),
    car_sexo character(1),
    car_fechanacimiento date,
    estado_car character varying(3) DEFAULT 'ACT'::character varying NOT NULL,
    CONSTRAINT cargas_car_sexo_check CHECK ((car_sexo = ANY (ARRAY['M'::bpchar, 'F'::bpchar]))),
    CONSTRAINT cargas_estado_car_check CHECK (((estado_car)::text = ANY ((ARRAY['ACT'::character varying, 'INA'::character varying])::text[]))),
    CONSTRAINT cargas_car_cedula_check CHECK (car_cedula IS NULL OR btrim(car_cedula) = ''
        OR btrim(car_cedula) ~ '^[0-9]{10}([0-9]{3})?$'),
    CONSTRAINT cargas_car_apellido1_check CHECK (btrim(car_apellido1) <> ''),
    CONSTRAINT cargas_car_nombre1_check CHECK (btrim(car_nombre1) <> '')
);


--
-- Name: ciudades; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ciudades (
    id_ciudad character varying(5) NOT NULL,
    ciu_descripcion character varying(40) NOT NULL,
    CONSTRAINT ciudades_ciu_descripcion_check CHECK (btrim(ciu_descripcion) <> '')
);


--
-- Name: bancos; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.bancos (
    id_banco character varying(10) NOT NULL,
    ban_nombre character varying(60) NOT NULL,
    estado_ban character varying(3) DEFAULT 'ACT'::character varying NOT NULL,
    CONSTRAINT bancos_estado_ban_check CHECK (estado_ban IN ('ACT', 'INA')),
    CONSTRAINT bancos_ban_nombre_check CHECK (btrim(ban_nombre) <> ''),
    CONSTRAINT bancos_ban_nombre_key UNIQUE (ban_nombre)
);


--
-- Name: bodegas; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.bodegas (
    id_bodega character varying(10) NOT NULL,
    bod_nombre character varying(60) NOT NULL,
    bod_direccion character varying(100),
    estado_bod character varying(3) DEFAULT 'ACT'::character varying NOT NULL,
    CONSTRAINT bodegas_estado_bod_check CHECK (((estado_bod)::text = ANY ((ARRAY['ACT'::character varying, 'INA'::character varying])::text[]))),
    CONSTRAINT bodegas_bod_nombre_check CHECK (btrim(bod_nombre) <> '')
);


--
-- Name: clientes; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.clientes (
    id_cliente character varying(10) NOT NULL,
    id_ciudad character varying(5) NOT NULL,
    cli_nombre character varying(60) NOT NULL,
    cli_ruc_ced character varying(13) NOT NULL,
    cli_telefono character varying(15),
    cli_celular character varying(15),
    cli_mail character varying(80),
    cli_direccion character varying(100),
    estado_cli character varying(3) DEFAULT 'ACT'::character varying NOT NULL,
    CONSTRAINT clientes_estado_cli_check CHECK (estado_cli IN ('ACT', 'INA')),
    CONSTRAINT clientes_cli_nombre_check CHECK (btrim(cli_nombre) <> ''),
    CONSTRAINT clientes_cli_ruc_ced_check CHECK (btrim(cli_ruc_ced) = ''
        OR btrim(cli_ruc_ced) ~ '^[0-9]{10}([0-9]{3})?$'),
    CONSTRAINT clientes_cli_telefono_check CHECK (cli_telefono IS NULL OR btrim(cli_telefono) = ''
        OR regexp_replace(cli_telefono, '[[:space:]()-]', '', 'g') ~ '^[0-9]{7,15}$'),
    CONSTRAINT clientes_cli_celular_check CHECK (cli_celular IS NULL OR btrim(cli_celular) = ''
        OR regexp_replace(cli_celular, '[[:space:]()-]', '', 'g') ~ '^[0-9]{7,15}$'),
    CONSTRAINT clientes_cli_mail_check CHECK (cli_mail IS NULL OR btrim(cli_mail) = ''
        OR btrim(cli_mail) ~ '^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$')
);


--
-- Name: compras; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.compras (
    id_compra character varying(10) NOT NULL,
    id_proveedor character varying(10) NOT NULL,
    id_bodega character varying(10),
    id_asiento character varying(10),
    oc_fecha_hora timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    oc_fecha_entrega date,
    oc_subtotal numeric(15,5) DEFAULT 0 NOT NULL,
    oc_iva numeric(15,5) DEFAULT 0 NOT NULL,
    estado_oc character varying(3) DEFAULT 'ABI'::character varying NOT NULL,
    CONSTRAINT compras_estado_oc_check CHECK (estado_oc IN ('ABI', 'APR', 'ANU')),
    CONSTRAINT compras_oc_subtotal_check CHECK (oc_subtotal >= 0),
    CONSTRAINT compras_oc_iva_check CHECK (oc_iva >= 0)
);


--
-- Name: ctaxasi; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ctaxasi (
    id_asiento character varying(10) NOT NULL,
    cxa_linea smallint NOT NULL,
    id_cuenta character varying(20) NOT NULL,
    cxa_debe numeric(15,5) DEFAULT 0 NOT NULL,
    cxa_haber numeric(15,5) DEFAULT 0 NOT NULL,
    estado_cxa character varying(3) DEFAULT 'ACT'::character varying NOT NULL,
    CONSTRAINT chk_debe_o_haber CHECK ((((cxa_debe > (0)::numeric) AND (cxa_haber = (0)::numeric)) OR ((cxa_haber > (0)::numeric) AND (cxa_debe = (0)::numeric)))),
    CONSTRAINT ctaxasi_cxa_debe_check CHECK ((cxa_debe >= (0)::numeric)),
    CONSTRAINT ctaxasi_cxa_haber_check CHECK ((cxa_haber >= (0)::numeric)),
    CONSTRAINT ctaxasi_estado_cxa_check CHECK (estado_cxa IN ('ACT', 'INA'))
);


--
-- Name: cuentas; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.cuentas (
    id_cuenta character varying(20) NOT NULL,
    id_cuenta_padre character varying(20),
    cue_tipo character varying(3) NOT NULL,
    cue_nivel smallint NOT NULL,
    cue_descripcion character varying(80) NOT NULL,
    estado_cue character varying(3) DEFAULT 'ACT'::character varying NOT NULL,
    CONSTRAINT cuentas_cue_nivel_check CHECK (((cue_nivel >= 1) AND (cue_nivel <= 6))),
    CONSTRAINT cuentas_estado_cue_check CHECK (((estado_cue)::text = ANY ((ARRAY['ACT'::character varying, 'INA'::character varying])::text[]))),
    CONSTRAINT cuentas_cue_descripcion_check CHECK (btrim(cue_descripcion) <> '')
);


--
-- Name: cuentas_bancarias; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.cuentas_bancarias (
    id_cuenta character varying(20) NOT NULL,
    id_banco character varying(10) NOT NULL,
    cba_numero character varying(34) NOT NULL,
    cba_tipo character varying(3) NOT NULL,
    CONSTRAINT cuentas_bancarias_cba_numero_check CHECK (btrim(cba_numero) ~ '^[0-9]{1,34}$'),
    CONSTRAINT cuentas_bancarias_cba_tipo_check CHECK (cba_tipo IN ('COR', 'AHO')),
    CONSTRAINT cuentas_bancarias_id_banco_cba_numero_key UNIQUE (id_banco, cba_numero)
);


--
-- Name: departamentos; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.departamentos (
    id_departamento character varying(10) NOT NULL,
    dep_nombre character varying(50) NOT NULL,
    dep_telefono character varying(15),
    dep_mail character varying(80),
    estado_dep character varying(3) DEFAULT 'ACT'::character varying NOT NULL,
    dep_descripcion text,
    CONSTRAINT departamentos_estado_dep_check CHECK (((estado_dep)::text = ANY ((ARRAY['ACT'::character varying, 'INA'::character varying])::text[]))),
    CONSTRAINT departamentos_dep_nombre_check CHECK (btrim(dep_nombre) <> ''),
    CONSTRAINT departamentos_dep_telefono_check CHECK (dep_telefono IS NULL OR btrim(dep_telefono) = ''
        OR regexp_replace(dep_telefono, '[[:space:]()-]', '', 'g') ~ '^[0-9]{7,15}$'),
    CONSTRAINT departamentos_dep_mail_check CHECK (dep_mail IS NULL OR btrim(dep_mail) = ''
        OR btrim(dep_mail) ~ '^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$')
);


--
-- Name: descuentos; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.descuentos (
    id_descuento character varying(10) NOT NULL,
    id_cuenta character varying(20),
    des_descripcion character varying(60) NOT NULL,
    des_tipo_calculo character varying(4) DEFAULT 'FIJO'::character varying NOT NULL,
    des_valor numeric(15,5) DEFAULT 0 NOT NULL,
    estado_des character varying(3) DEFAULT 'ACT'::character varying NOT NULL,
    CONSTRAINT descuentos_des_tipo_calculo_check CHECK (((des_tipo_calculo)::text = ANY ((ARRAY['FIJO'::character varying, 'PORC'::character varying])::text[]))),
    CONSTRAINT descuentos_des_valor_check CHECK (des_valor >= 0),
    CONSTRAINT descuentos_estado_des_check CHECK (estado_des IN ('ACT', 'INA')),
    CONSTRAINT descuentos_des_descripcion_check CHECK (btrim(des_descripcion) <> '')
);


--
-- Name: desxempxpag; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.desxempxpag (
    id_pago character varying(10) NOT NULL,
    id_empleado character varying(10) NOT NULL,
    id_descuento character varying(10) NOT NULL,
    dxe_fecha date NOT NULL,
    dxe_valor numeric(15,5) NOT NULL,
    estado_dxe character varying(3) DEFAULT 'ACT'::character varying NOT NULL,
    CONSTRAINT desxempxpag_dxe_valor_check CHECK ((dxe_valor >= (0)::numeric)),
    CONSTRAINT desxempxpag_estado_dxe_check CHECK (estado_dxe IN ('ACT', 'INA'))
);


--
-- Name: empleados; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.empleados (
    id_empleado character varying(10) NOT NULL,
    id_departamento character varying(10) NOT NULL,
    id_rol character varying(10) NOT NULL,
    emp_cedula character varying(13) NOT NULL,
    emp_apellido1 character varying(30) NOT NULL,
    emp_apellido2 character varying(30),
    emp_nombre1 character varying(30) NOT NULL,
    emp_nombre2 character varying(30),
    emp_sexo character(1),
    emp_fechanacimiento date NOT NULL,
    emp_sueldo numeric(15,5) NOT NULL,
    emp_mail character varying(80),
    estado_emp character varying(3) DEFAULT 'ACT'::character varying NOT NULL,
    emp_mail_personal character varying(80),
    CONSTRAINT empleados_emp_sexo_check CHECK ((emp_sexo = ANY (ARRAY['M'::bpchar, 'F'::bpchar]))),
    CONSTRAINT empleados_emp_sueldo_check CHECK ((emp_sueldo > (0)::numeric)),
    CONSTRAINT empleados_emp_sueldo_decimales_check CHECK (emp_sueldo = round(emp_sueldo, 4)),
    CONSTRAINT empleados_estado_emp_check CHECK (((estado_emp)::text = ANY ((ARRAY['ACT'::character varying, 'INA'::character varying])::text[]))),
    CONSTRAINT empleados_emp_cedula_check CHECK (btrim(emp_cedula) ~ '^[0-9]{10}([0-9]{3})?$'),
    CONSTRAINT empleados_emp_apellido1_check CHECK (btrim(emp_apellido1) <> ''),
    CONSTRAINT empleados_emp_nombre1_check CHECK (btrim(emp_nombre1) <> ''),
    CONSTRAINT empleados_emp_mail_check CHECK (emp_mail IS NULL OR btrim(emp_mail) = ''
        OR btrim(emp_mail) ~ '^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$'),
    CONSTRAINT empleados_emp_mail_personal_check CHECK (emp_mail_personal IS NULL OR btrim(emp_mail_personal) = ''
        OR btrim(emp_mail_personal) ~ '^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$')
);


--
-- Name: entregas; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.entregas (
    id_entrega character varying(10) NOT NULL,
    id_factura character varying(10) NOT NULL,
    id_usuario character varying(20) NOT NULL,
    ent_descripcion character varying(60),
    ent_fechahora timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    ent_num_produc integer DEFAULT 0 NOT NULL,
    estado_ent character varying(3) DEFAULT 'PEN'::character varying NOT NULL,
    CONSTRAINT entregas_ent_num_produc_check CHECK (ent_num_produc >= 0),
    CONSTRAINT entregas_estado_ent_check CHECK (estado_ent IN ('PEN', 'ENT', 'CAN'))
);


--
-- Name: formas_pago; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.formas_pago (
    id_forma_pago character varying(10) NOT NULL,
    fpa_descripcion character varying(40) NOT NULL,
    estado_fpa character varying(3) DEFAULT 'ACT'::character varying NOT NULL,
    CONSTRAINT formas_pago_estado_fpa_check CHECK (estado_fpa IN ('ACT', 'INA')),
    CONSTRAINT formas_pago_fpa_descripcion_check CHECK (btrim(fpa_descripcion) <> ''),
    CONSTRAINT formas_pago_fpa_descripcion_key UNIQUE (fpa_descripcion)
);


--
-- Name: facturas; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.facturas (
    id_factura character varying(10) NOT NULL,
    id_cliente character varying(10) NOT NULL,
    id_asiento character varying(10),
    fac_descripcion character varying(60),
    fac_fecha_hora timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    fac_subtotal numeric(15,5) DEFAULT 0 NOT NULL,
    fac_iva numeric(15,5) DEFAULT 0 NOT NULL,
    estado_fac character varying(3) DEFAULT 'ABI'::character varying NOT NULL,
    fac_id_forma_pago character varying(10),
    CONSTRAINT facturas_estado_fac_check CHECK (estado_fac IN ('ABI', 'APR', 'ANU')),
    CONSTRAINT facturas_fac_subtotal_check CHECK (fac_subtotal >= 0),
    CONSTRAINT facturas_fac_iva_check CHECK (fac_iva >= 0)
);


--
-- Name: logs; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.logs (
    id_log character varying(10) NOT NULL,
    log_fecha timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    log_usuario character varying(50),
    log_accion character varying(30) NOT NULL,
    log_tabla character varying(40),
    log_detalle character varying(255),
    dispositivo character varying(100),
    data_antes text,
    data_despues text,
    CONSTRAINT logs_log_accion_check CHECK (btrim(log_accion) <> '')
);


--
-- Name: pagos; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pagos (
    id_pago character varying(10) NOT NULL,
    id_asiento character varying(10),
    pag_descripcion character varying(60) NOT NULL,
    pag_fecha_inicio date NOT NULL,
    pag_fecha_fin date NOT NULL,
    estado_pag character varying(3) DEFAULT 'ABI'::character varying NOT NULL,
    CONSTRAINT pagos_estado_pag_check CHECK (((estado_pag)::text = ANY ((ARRAY['ABI'::character varying, 'CER'::character varying, 'ANU'::character varying])::text[]))),
    CONSTRAINT pagos_fechas_check CHECK (pag_fecha_inicio <= pag_fecha_fin),
    CONSTRAINT pagos_pag_descripcion_check CHECK (btrim(pag_descripcion) <> '')
);


--
-- Name: pagxemp; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.pagxemp (
    id_pago character varying(10) NOT NULL,
    id_empleado character varying(10) NOT NULL,
    emp_sueldo numeric(15,5) NOT NULL,
    emp_bonificaciones numeric(15,5) DEFAULT 0 NOT NULL,
    emp_descuentos numeric(15,5) DEFAULT 0 NOT NULL,
    emp_valor_neto numeric(15,5) NOT NULL,
    estado_pxe character varying(3) DEFAULT 'ACT'::character varying NOT NULL,
    CONSTRAINT pagxemp_estado_pxe_check CHECK (estado_pxe IN ('ACT', 'INA')),
    CONSTRAINT pagxemp_emp_sueldo_check CHECK (emp_sueldo >= 0),
    CONSTRAINT pagxemp_emp_bonificaciones_check CHECK (emp_bonificaciones >= 0),
    CONSTRAINT pagxemp_emp_descuentos_check CHECK (emp_descuentos >= 0),
    CONSTRAINT pagxemp_emp_valor_neto_check CHECK (emp_valor_neto >= 0)
);


--
-- Name: productos; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.productos (
    id_producto character varying(10) NOT NULL,
    pro_nombre character varying(60) NOT NULL,
    pro_descripcion character varying(60) NOT NULL,
    pro_um_compra character varying(5) NOT NULL,
    pro_um_venta character varying(5) NOT NULL,
    pro_valor_compra numeric(15,5) DEFAULT 0 NOT NULL,
    pro_precio_venta numeric(15,5) DEFAULT 0 NOT NULL,
    pro_grava_iva boolean DEFAULT true NOT NULL,
    pro_saldo_inicial integer DEFAULT 0 NOT NULL,
    pro_qty_ingresos integer DEFAULT 0 NOT NULL,
    pro_qty_egresos integer DEFAULT 0 NOT NULL,
    pro_qty_ajustes integer DEFAULT 0 NOT NULL,
    pro_saldo_final integer DEFAULT 0 NOT NULL,
    estado_prod character varying(3) DEFAULT 'ACT'::character varying NOT NULL,
    CONSTRAINT productos_pro_precio_venta_check CHECK ((pro_precio_venta > (0)::numeric)),
    CONSTRAINT productos_pro_valor_compra_check CHECK ((pro_valor_compra > (0)::numeric)),
    CONSTRAINT productos_precio_venta_decimales_check CHECK (pro_precio_venta = round(pro_precio_venta, 4)),
    CONSTRAINT productos_valor_compra_decimales_check CHECK (pro_valor_compra = round(pro_valor_compra, 4)),
    CONSTRAINT productos_estado_prod_check CHECK (estado_prod IN ('ACT', 'INA')),
    CONSTRAINT productos_pro_nombre_check CHECK (btrim(pro_nombre) <> ''),
    CONSTRAINT productos_pro_descripcion_check CHECK (btrim(pro_descripcion) <> ''),
    CONSTRAINT productos_pro_saldo_inicial_check CHECK (pro_saldo_inicial >= 0),
    CONSTRAINT productos_pro_qty_ingresos_check CHECK (pro_qty_ingresos >= 0),
    CONSTRAINT productos_pro_qty_egresos_check CHECK (pro_qty_egresos >= 0),
    CONSTRAINT productos_pro_saldo_final_check CHECK (pro_saldo_final >= 0)
);


--
-- Name: proveedores; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.proveedores (
    id_proveedor character varying(10) NOT NULL,
    id_ciudad character varying(5) NOT NULL,
    prv_nombre character varying(60) NOT NULL,
    prv_ruc_ced character varying(13) NOT NULL,
    prv_telefono character varying(15),
    prv_celular character varying(15),
    prv_mail character varying(80),
    prv_direccion character varying(100),
    estado_prv character varying(3) DEFAULT 'ACT'::character varying NOT NULL,
    CONSTRAINT proveedores_estado_prv_check CHECK (estado_prv IN ('ACT', 'INA')),
    CONSTRAINT proveedores_prv_nombre_check CHECK (btrim(prv_nombre) <> ''),
    CONSTRAINT proveedores_prv_ruc_ced_check CHECK (btrim(prv_ruc_ced) = ''
        OR btrim(prv_ruc_ced) ~ '^[0-9]{10}([0-9]{3})?$'),
    CONSTRAINT proveedores_prv_telefono_check CHECK (prv_telefono IS NULL OR btrim(prv_telefono) = ''
        OR regexp_replace(prv_telefono, '[[:space:]()-]', '', 'g') ~ '^[0-9]{7,15}$'),
    CONSTRAINT proveedores_prv_celular_check CHECK (prv_celular IS NULL OR btrim(prv_celular) = ''
        OR regexp_replace(prv_celular, '[[:space:]()-]', '', 'g') ~ '^[0-9]{7,15}$'),
    CONSTRAINT proveedores_prv_mail_check CHECK (prv_mail IS NULL OR btrim(prv_mail) = ''
        OR btrim(prv_mail) ~ '^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$')
);


--
-- Name: proxaju; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.proxaju (
    id_ajuste character varying(10) NOT NULL,
    id_producto character varying(10) NOT NULL,
    pxa_cantidad integer NOT NULL,
    pxa_qty_ajustada integer NOT NULL,
    estado_pxa character varying(3) DEFAULT 'ABI'::character varying NOT NULL,
    CONSTRAINT proxaju_estado_pxa_check CHECK (estado_pxa IN ('ABI', 'APR', 'ANU')),
    CONSTRAINT proxaju_pxa_cantidad_check CHECK (pxa_cantidad > 0),
    CONSTRAINT proxaju_pxa_qty_ajustada_check CHECK (pxa_qty_ajustada >= 0)
);


--
-- Name: proxent; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.proxent (
    id_entrega character varying(10) NOT NULL,
    id_producto character varying(10) NOT NULL,
    pxe_cantidad integer NOT NULL,
    pxe_qty_entregada integer NOT NULL,
    estado_pxe character varying(3) DEFAULT 'PEN'::character varying NOT NULL,
    CONSTRAINT proxent_pxe_qty_entregada_check CHECK ((pxe_qty_entregada >= 0)),
    CONSTRAINT proxent_pxe_cantidad_check CHECK (pxe_cantidad > 0),
    CONSTRAINT proxent_pxe_qty_no_excede_check CHECK (pxe_qty_entregada <= pxe_cantidad),
    CONSTRAINT proxent_estado_pxe_check CHECK (estado_pxe IN ('PEN', 'ENT', 'CAN'))
);


--
-- Name: proxfac; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.proxfac (
    id_factura character varying(10) NOT NULL,
    id_producto character varying(10) NOT NULL,
    pxf_cantidad integer NOT NULL,
    pxf_valor numeric(15,5) NOT NULL,
    estado_pxf character varying(3) DEFAULT 'ABI'::character varying NOT NULL,
    CONSTRAINT proxfac_pxf_cantidad_check CHECK ((pxf_cantidad > 0)),
    CONSTRAINT proxfac_pxf_valor_check CHECK ((pxf_valor >= (0)::numeric)),
    CONSTRAINT proxfac_estado_pxf_check CHECK (estado_pxf IN ('ABI', 'APR', 'ANU'))
);


--
-- Name: proxoc; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.proxoc (
    id_compra character varying(10) NOT NULL,
    id_producto character varying(10) NOT NULL,
    pxo_cantidad integer NOT NULL,
    pxo_valor numeric(15,5) NOT NULL,
    estado_pxoc character varying(3) DEFAULT 'ABI'::character varying NOT NULL,
    CONSTRAINT proxoc_pxo_cantidad_check CHECK ((pxo_cantidad > 0)),
    CONSTRAINT proxoc_pxo_valor_check CHECK ((pxo_valor >= (0)::numeric)),
    CONSTRAINT proxoc_estado_pxoc_check CHECK (estado_pxoc IN ('ABI', 'APR', 'ANU'))
);


--
-- Name: proxrec; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.proxrec (
    id_recibo character varying(10) NOT NULL,
    id_producto character varying(10) NOT NULL,
    pxr_cantidad integer NOT NULL,
    pxr_qty_recibida integer NOT NULL,
    estado_pxr character varying(3) DEFAULT 'PEN'::character varying NOT NULL,
    CONSTRAINT proxrec_pxr_qty_recibida_check CHECK ((pxr_qty_recibida >= 0)),
    CONSTRAINT proxrec_pxr_cantidad_check CHECK (pxr_cantidad > 0),
    CONSTRAINT proxrec_pxr_qty_no_excede_check CHECK (pxr_qty_recibida <= pxr_cantidad),
    CONSTRAINT proxrec_estado_pxr_check CHECK (estado_pxr IN ('PEN', 'REC', 'CAN'))
);


--
-- Name: recepciones; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.recepciones (
    id_recibo character varying(10) NOT NULL,
    id_compra character varying(10) NOT NULL,
    id_usuario character varying(20) NOT NULL,
    rec_descripcion character varying(60),
    rec_fechahora timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    rec_num_produc integer DEFAULT 0 NOT NULL,
    estado_rec character varying(3) DEFAULT 'PEN'::character varying NOT NULL,
    CONSTRAINT recepciones_rec_num_produc_check CHECK (rec_num_produc >= 0),
    CONSTRAINT recepciones_estado_rec_check CHECK (estado_rec IN ('PEN', 'REC', 'CAN'))
);


--
-- Name: roles; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.roles (
    id_rol character varying(10) NOT NULL,
    rol_descripcion character varying(60) NOT NULL,
    estado_rol character varying(3) DEFAULT 'ACT'::character varying NOT NULL,
    CONSTRAINT roles_estado_rol_check CHECK (((estado_rol)::text = ANY ((ARRAY['ACT'::character varying, 'INA'::character varying])::text[]))),
    CONSTRAINT roles_rol_descripcion_check CHECK (btrim(rol_descripcion) <> '')
);


--
-- Name: saldos_cuenta; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.saldos_cuenta (
    id_cuenta character varying(20) NOT NULL,
    sal_anio smallint NOT NULL,
    sal_mes smallint NOT NULL,
    sal_debe numeric(15,5) DEFAULT 0 NOT NULL,
    sal_haber numeric(15,5) DEFAULT 0 NOT NULL,
    CONSTRAINT saldos_cuenta_sal_mes_check CHECK (((sal_mes >= 0) AND (sal_mes <= 13))),
    CONSTRAINT saldos_cuenta_sal_debe_check CHECK (sal_debe >= 0),
    CONSTRAINT saldos_cuenta_sal_haber_check CHECK (sal_haber >= 0)
);


--
-- Name: tipo_cuenta; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.tipo_cuenta (
    id_tipo_cta character varying(3) NOT NULL,
    tip_descripcion character varying(20) NOT NULL,
    CONSTRAINT tipo_cuenta_tip_descripcion_check CHECK (btrim(tip_descripcion) <> '')
);


--
-- Name: unidades_medidas; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.unidades_medidas (
    id_unidad_medida character varying(5) NOT NULL,
    um_descripcion character varying(30) NOT NULL,
    CONSTRAINT unidades_medidas_um_descripcion_check CHECK (btrim(um_descripcion) <> '')
);


--
-- Name: usuarios; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.usuarios (
    id_usuario character varying(20) NOT NULL,
    id_empleado character varying(10),
    usr_password character varying(255) NOT NULL,
    usr_perfil character varying(20) NOT NULL,
    estado_usr character varying(3) DEFAULT 'ACT'::character varying NOT NULL,
    CONSTRAINT usuarios_estado_usr_check CHECK (((estado_usr)::text = ANY ((ARRAY['ACT'::character varying, 'INA'::character varying])::text[]))),
    CONSTRAINT usuarios_usr_perfil_check CHECK (btrim(usr_perfil) <> '')
);


--
-- Name: ajustes ajustes_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ajustes
    ADD CONSTRAINT ajustes_pkey PRIMARY KEY (id_ajuste);


--
-- Name: asientos asientos_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.asientos
    ADD CONSTRAINT asientos_pkey PRIMARY KEY (id_asiento);


--
-- Name: bonificaciones bonificaciones_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.bonificaciones
    ADD CONSTRAINT bonificaciones_pkey PRIMARY KEY (id_bonificacion);


--
-- Name: bonxempxpag bonxempxpag_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.bonxempxpag
    ADD CONSTRAINT bonxempxpag_pkey PRIMARY KEY (id_pago, id_empleado, id_bonificacion);


--
-- Name: cargas cargas_car_cedula_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.cargas
    ADD CONSTRAINT cargas_car_cedula_key UNIQUE (car_cedula);


--
-- Name: cargas cargas_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.cargas
    ADD CONSTRAINT cargas_pkey PRIMARY KEY (id_carga);


--
-- Name: ciudades ciudades_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ciudades
    ADD CONSTRAINT ciudades_pkey PRIMARY KEY (id_ciudad);


--
-- Name: clientes clientes_cli_ruc_ced_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.clientes
    ADD CONSTRAINT clientes_cli_ruc_ced_key UNIQUE (cli_ruc_ced);


--
-- Name: clientes clientes_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.clientes
    ADD CONSTRAINT clientes_pkey PRIMARY KEY (id_cliente);


--
-- Name: compras compras_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.compras
    ADD CONSTRAINT compras_pkey PRIMARY KEY (id_compra);


--
-- Name: bodegas bodegas_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.bodegas
    ADD CONSTRAINT bodegas_pkey PRIMARY KEY (id_bodega);


--
-- Name: ctaxasi ctaxasi_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ctaxasi
    ADD CONSTRAINT ctaxasi_pkey PRIMARY KEY (id_asiento, cxa_linea);


--
-- Name: cuentas cuentas_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.cuentas
    ADD CONSTRAINT cuentas_pkey PRIMARY KEY (id_cuenta);


--
-- Name: bancos bancos_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.bancos
    ADD CONSTRAINT bancos_pkey PRIMARY KEY (id_banco);


--
-- Name: cuentas_bancarias cuentas_bancarias_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.cuentas_bancarias
    ADD CONSTRAINT cuentas_bancarias_pkey PRIMARY KEY (id_cuenta);


--
-- Name: departamentos departamentos_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.departamentos
    ADD CONSTRAINT departamentos_pkey PRIMARY KEY (id_departamento);


--
-- Name: descuentos descuentos_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.descuentos
    ADD CONSTRAINT descuentos_pkey PRIMARY KEY (id_descuento);


--
-- Name: desxempxpag desxempxpag_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.desxempxpag
    ADD CONSTRAINT desxempxpag_pkey PRIMARY KEY (id_pago, id_empleado, id_descuento);


--
-- Name: empleados empleados_emp_cedula_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.empleados
    ADD CONSTRAINT empleados_emp_cedula_key UNIQUE (emp_cedula);


--
-- Name: empleados empleados_emp_mail_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.empleados
    ADD CONSTRAINT empleados_emp_mail_key UNIQUE (emp_mail);


--
-- Name: empleados empleados_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.empleados
    ADD CONSTRAINT empleados_pkey PRIMARY KEY (id_empleado);


--
-- Name: entregas entregas_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.entregas
    ADD CONSTRAINT entregas_pkey PRIMARY KEY (id_entrega);


--
-- Name: facturas facturas_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.facturas
    ADD CONSTRAINT facturas_pkey PRIMARY KEY (id_factura);


--
-- Name: formas_pago formas_pago_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.formas_pago
    ADD CONSTRAINT formas_pago_pkey PRIMARY KEY (id_forma_pago);


--
-- Name: logs logs_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.logs
    ADD CONSTRAINT logs_pkey PRIMARY KEY (id_log);


--
-- Name: pagos pagos_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pagos
    ADD CONSTRAINT pagos_pkey PRIMARY KEY (id_pago);


--
-- Name: pagxemp pagxemp_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pagxemp
    ADD CONSTRAINT pagxemp_pkey PRIMARY KEY (id_pago, id_empleado);


--
-- Name: productos productos_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.productos
    ADD CONSTRAINT productos_pkey PRIMARY KEY (id_producto);


--
-- Name: proveedores proveedores_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.proveedores
    ADD CONSTRAINT proveedores_pkey PRIMARY KEY (id_proveedor);


--
-- Name: proveedores proveedores_prv_ruc_ced_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.proveedores
    ADD CONSTRAINT proveedores_prv_ruc_ced_key UNIQUE (prv_ruc_ced);


--
-- Name: proxaju proxaju_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.proxaju
    ADD CONSTRAINT proxaju_pkey PRIMARY KEY (id_ajuste, id_producto);


--
-- Name: proxent proxent_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.proxent
    ADD CONSTRAINT proxent_pkey PRIMARY KEY (id_entrega, id_producto);


--
-- Name: proxfac proxfac_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.proxfac
    ADD CONSTRAINT proxfac_pkey PRIMARY KEY (id_factura, id_producto);


--
-- Name: proxoc proxoc_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.proxoc
    ADD CONSTRAINT proxoc_pkey PRIMARY KEY (id_compra, id_producto);


--
-- Name: proxrec proxrec_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.proxrec
    ADD CONSTRAINT proxrec_pkey PRIMARY KEY (id_recibo, id_producto);


--
-- Name: recepciones recepciones_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recepciones
    ADD CONSTRAINT recepciones_pkey PRIMARY KEY (id_recibo);


--
-- Name: roles roles_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.roles
    ADD CONSTRAINT roles_pkey PRIMARY KEY (id_rol);


--
-- Name: saldos_cuenta saldos_cuenta_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.saldos_cuenta
    ADD CONSTRAINT saldos_cuenta_pkey PRIMARY KEY (id_cuenta, sal_anio, sal_mes);


--
-- Name: tipo_cuenta tipo_cuenta_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.tipo_cuenta
    ADD CONSTRAINT tipo_cuenta_pkey PRIMARY KEY (id_tipo_cta);


--
-- Name: unidades_medidas unidades_medidas_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.unidades_medidas
    ADD CONSTRAINT unidades_medidas_pkey PRIMARY KEY (id_unidad_medida);


--
-- Name: usuarios usuarios_id_empleado_key; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.usuarios
    ADD CONSTRAINT usuarios_id_empleado_key UNIQUE (id_empleado);


--
-- Name: usuarios usuarios_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.usuarios
    ADD CONSTRAINT usuarios_pkey PRIMARY KEY (id_usuario);


--
-- Name: ajustes ajustes_id_asiento_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ajustes
    ADD CONSTRAINT ajustes_id_asiento_fkey FOREIGN KEY (id_asiento) REFERENCES public.asientos(id_asiento);


--
-- Name: ajustes ajustes_id_usuario_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ajustes
    ADD CONSTRAINT ajustes_id_usuario_fkey FOREIGN KEY (id_usuario) REFERENCES public.usuarios(id_usuario);


--
-- Name: asientos asientos_id_usuario_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.asientos
    ADD CONSTRAINT asientos_id_usuario_fkey FOREIGN KEY (id_usuario) REFERENCES public.usuarios(id_usuario);


--
-- Name: bonificaciones bonificaciones_id_cuenta_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.bonificaciones
    ADD CONSTRAINT bonificaciones_id_cuenta_fkey FOREIGN KEY (id_cuenta) REFERENCES public.cuentas(id_cuenta);


--
-- Name: bonxempxpag bonxempxpag_id_bonificacion_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.bonxempxpag
    ADD CONSTRAINT bonxempxpag_id_bonificacion_fkey FOREIGN KEY (id_bonificacion) REFERENCES public.bonificaciones(id_bonificacion);


--
-- Name: bonxempxpag bonxempxpag_id_pago_id_empleado_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.bonxempxpag
    ADD CONSTRAINT bonxempxpag_id_pago_id_empleado_fkey FOREIGN KEY (id_pago, id_empleado) REFERENCES public.pagxemp(id_pago, id_empleado);


--
-- Name: cargas cargas_id_empleado_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.cargas
    ADD CONSTRAINT cargas_id_empleado_fkey FOREIGN KEY (id_empleado) REFERENCES public.empleados(id_empleado) ON DELETE CASCADE;


--
-- Name: clientes clientes_id_ciudad_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.clientes
    ADD CONSTRAINT clientes_id_ciudad_fkey FOREIGN KEY (id_ciudad) REFERENCES public.ciudades(id_ciudad);


--
-- Name: compras compras_id_asiento_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.compras
    ADD CONSTRAINT compras_id_asiento_fkey FOREIGN KEY (id_asiento) REFERENCES public.asientos(id_asiento);


--
-- Name: compras compras_id_bodega_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.compras
    ADD CONSTRAINT compras_id_bodega_fkey FOREIGN KEY (id_bodega) REFERENCES public.bodegas(id_bodega);


--
-- Name: compras compras_id_proveedor_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.compras
    ADD CONSTRAINT compras_id_proveedor_fkey FOREIGN KEY (id_proveedor) REFERENCES public.proveedores(id_proveedor);


--
-- Name: ctaxasi ctaxasi_id_asiento_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ctaxasi
    ADD CONSTRAINT ctaxasi_id_asiento_fkey FOREIGN KEY (id_asiento) REFERENCES public.asientos(id_asiento) ON DELETE CASCADE;


--
-- Name: ctaxasi ctaxasi_id_cuenta_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.ctaxasi
    ADD CONSTRAINT ctaxasi_id_cuenta_fkey FOREIGN KEY (id_cuenta) REFERENCES public.cuentas(id_cuenta);


--
-- Name: cuentas cuentas_cue_tipo_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.cuentas
    ADD CONSTRAINT cuentas_cue_tipo_fkey FOREIGN KEY (cue_tipo) REFERENCES public.tipo_cuenta(id_tipo_cta);


--
-- Name: cuentas cuentas_id_cuenta_padre_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.cuentas
    ADD CONSTRAINT cuentas_id_cuenta_padre_fkey FOREIGN KEY (id_cuenta_padre) REFERENCES public.cuentas(id_cuenta);


--
-- Name: cuentas_bancarias cuentas_bancarias_id_banco_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.cuentas_bancarias
    ADD CONSTRAINT cuentas_bancarias_id_banco_fkey FOREIGN KEY (id_banco) REFERENCES public.bancos(id_banco);


--
-- Name: cuentas_bancarias cuentas_bancarias_id_cuenta_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.cuentas_bancarias
    ADD CONSTRAINT cuentas_bancarias_id_cuenta_fkey FOREIGN KEY (id_cuenta) REFERENCES public.cuentas(id_cuenta);


--
-- Name: descuentos descuentos_id_cuenta_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.descuentos
    ADD CONSTRAINT descuentos_id_cuenta_fkey FOREIGN KEY (id_cuenta) REFERENCES public.cuentas(id_cuenta);


--
-- Name: desxempxpag desxempxpag_id_descuento_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.desxempxpag
    ADD CONSTRAINT desxempxpag_id_descuento_fkey FOREIGN KEY (id_descuento) REFERENCES public.descuentos(id_descuento);


--
-- Name: desxempxpag desxempxpag_id_pago_id_empleado_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.desxempxpag
    ADD CONSTRAINT desxempxpag_id_pago_id_empleado_fkey FOREIGN KEY (id_pago, id_empleado) REFERENCES public.pagxemp(id_pago, id_empleado);


--
-- Name: empleados empleados_id_departamento_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.empleados
    ADD CONSTRAINT empleados_id_departamento_fkey FOREIGN KEY (id_departamento) REFERENCES public.departamentos(id_departamento);


--
-- Name: empleados empleados_id_rol_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.empleados
    ADD CONSTRAINT empleados_id_rol_fkey FOREIGN KEY (id_rol) REFERENCES public.roles(id_rol);


--
-- Name: entregas entregas_id_factura_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.entregas
    ADD CONSTRAINT entregas_id_factura_fkey FOREIGN KEY (id_factura) REFERENCES public.facturas(id_factura);


--
-- Name: entregas entregas_id_usuario_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.entregas
    ADD CONSTRAINT entregas_id_usuario_fkey FOREIGN KEY (id_usuario) REFERENCES public.usuarios(id_usuario);


--
-- Name: facturas facturas_id_asiento_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.facturas
    ADD CONSTRAINT facturas_id_asiento_fkey FOREIGN KEY (id_asiento) REFERENCES public.asientos(id_asiento);


--
-- Name: facturas facturas_id_cliente_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.facturas
    ADD CONSTRAINT facturas_id_cliente_fkey FOREIGN KEY (id_cliente) REFERENCES public.clientes(id_cliente);


--
-- Name: facturas facturas_fac_id_forma_pago_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.facturas
    ADD CONSTRAINT facturas_fac_id_forma_pago_fkey FOREIGN KEY (fac_id_forma_pago) REFERENCES public.formas_pago(id_forma_pago);


--
-- Name: pagos pagos_id_asiento_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pagos
    ADD CONSTRAINT pagos_id_asiento_fkey FOREIGN KEY (id_asiento) REFERENCES public.asientos(id_asiento);


--
-- Name: pagxemp pagxemp_id_empleado_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pagxemp
    ADD CONSTRAINT pagxemp_id_empleado_fkey FOREIGN KEY (id_empleado) REFERENCES public.empleados(id_empleado);


--
-- Name: pagxemp pagxemp_id_pago_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.pagxemp
    ADD CONSTRAINT pagxemp_id_pago_fkey FOREIGN KEY (id_pago) REFERENCES public.pagos(id_pago);


--
-- Name: productos productos_pro_um_compra_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.productos
    ADD CONSTRAINT productos_pro_um_compra_fkey FOREIGN KEY (pro_um_compra) REFERENCES public.unidades_medidas(id_unidad_medida);


--
-- Name: productos productos_pro_um_venta_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.productos
    ADD CONSTRAINT productos_pro_um_venta_fkey FOREIGN KEY (pro_um_venta) REFERENCES public.unidades_medidas(id_unidad_medida);


--
-- Name: proveedores proveedores_id_ciudad_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.proveedores
    ADD CONSTRAINT proveedores_id_ciudad_fkey FOREIGN KEY (id_ciudad) REFERENCES public.ciudades(id_ciudad);


--
-- Name: proxaju proxaju_id_ajuste_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.proxaju
    ADD CONSTRAINT proxaju_id_ajuste_fkey FOREIGN KEY (id_ajuste) REFERENCES public.ajustes(id_ajuste) ON DELETE CASCADE;


--
-- Name: proxaju proxaju_id_producto_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.proxaju
    ADD CONSTRAINT proxaju_id_producto_fkey FOREIGN KEY (id_producto) REFERENCES public.productos(id_producto);


--
-- Name: proxent proxent_id_entrega_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.proxent
    ADD CONSTRAINT proxent_id_entrega_fkey FOREIGN KEY (id_entrega) REFERENCES public.entregas(id_entrega) ON DELETE CASCADE;


--
-- Name: proxent proxent_id_producto_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.proxent
    ADD CONSTRAINT proxent_id_producto_fkey FOREIGN KEY (id_producto) REFERENCES public.productos(id_producto);


--
-- Name: proxfac proxfac_id_factura_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.proxfac
    ADD CONSTRAINT proxfac_id_factura_fkey FOREIGN KEY (id_factura) REFERENCES public.facturas(id_factura) ON DELETE CASCADE;


--
-- Name: proxfac proxfac_id_producto_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.proxfac
    ADD CONSTRAINT proxfac_id_producto_fkey FOREIGN KEY (id_producto) REFERENCES public.productos(id_producto);


--
-- Name: proxoc proxoc_id_compra_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.proxoc
    ADD CONSTRAINT proxoc_id_compra_fkey FOREIGN KEY (id_compra) REFERENCES public.compras(id_compra) ON DELETE CASCADE;


--
-- Name: proxoc proxoc_id_producto_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.proxoc
    ADD CONSTRAINT proxoc_id_producto_fkey FOREIGN KEY (id_producto) REFERENCES public.productos(id_producto);


--
-- Name: proxrec proxrec_id_producto_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.proxrec
    ADD CONSTRAINT proxrec_id_producto_fkey FOREIGN KEY (id_producto) REFERENCES public.productos(id_producto);


--
-- Name: proxrec proxrec_id_recibo_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.proxrec
    ADD CONSTRAINT proxrec_id_recibo_fkey FOREIGN KEY (id_recibo) REFERENCES public.recepciones(id_recibo) ON DELETE CASCADE;


--
-- Name: recepciones recepciones_id_compra_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recepciones
    ADD CONSTRAINT recepciones_id_compra_fkey FOREIGN KEY (id_compra) REFERENCES public.compras(id_compra);


--
-- Name: recepciones recepciones_id_usuario_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.recepciones
    ADD CONSTRAINT recepciones_id_usuario_fkey FOREIGN KEY (id_usuario) REFERENCES public.usuarios(id_usuario);


--
-- Name: saldos_cuenta saldos_cuenta_id_cuenta_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.saldos_cuenta
    ADD CONSTRAINT saldos_cuenta_id_cuenta_fkey FOREIGN KEY (id_cuenta) REFERENCES public.cuentas(id_cuenta);


--
-- Name: usuarios usuarios_id_empleado_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.usuarios
    ADD CONSTRAINT usuarios_id_empleado_fkey FOREIGN KEY (id_empleado) REFERENCES public.empleados(id_empleado);


--
-- Name: fn_auditar_cambios(); Type: FUNCTION; Schema: public; Owner: -
--

CREATE OR REPLACE FUNCTION public.fn_auditar_cambios()
RETURNS trigger
LANGUAGE plpgsql
AS $$
DECLARE
    v_clave text;
    v_numero bigint;
BEGIN
    SELECT string_agg(
               format('%s=%s',
                      a.attname,
                      CASE WHEN TG_OP = 'DELETE' THEN to_jsonb(OLD) ->> a.attname
                           ELSE to_jsonb(NEW) ->> a.attname END),
               ', ' ORDER BY k.ordinality
           )
      INTO v_clave
      FROM pg_catalog.pg_index i
      CROSS JOIN LATERAL unnest(i.indkey) WITH ORDINALITY AS k(attnum, ordinality)
      JOIN pg_catalog.pg_attribute a
        ON a.attrelid = i.indrelid
       AND a.attnum = k.attnum
     WHERE i.indrelid = TG_RELID
       AND i.indisprimary
       AND k.ordinality <= i.indnkeyatts;

    PERFORM pg_advisory_xact_lock(hashtext('logs_id'));

    SELECT COALESCE(MAX(SUBSTRING(id_log FROM 4)::bigint), 0) + 1
      INTO v_numero
      FROM public.logs
     WHERE id_log ~ '^LOG[0-9]+$';

    INSERT INTO public.logs (
        id_log, log_usuario, log_accion, log_tabla, log_detalle,
        dispositivo, data_antes, data_despues
    )
    VALUES (
        'LOG' || LPAD(v_numero::text, 6, '0'),
        LEFT(current_user, 50),
        TG_OP,
        TG_TABLE_NAME,
        LEFT(COALESCE('Clave: ' || v_clave, 'Registro sin clave primaria'), 255),
        inet_client_addr()::text,
        CASE WHEN TG_OP IN ('UPDATE', 'DELETE') THEN to_jsonb(OLD)::text ELSE NULL END,
        CASE WHEN TG_OP IN ('INSERT', 'UPDATE') THEN to_jsonb(NEW)::text ELSE NULL END
    );

    RETURN NULL;
END;
$$;


--
-- Name: trg_auditoria_logs; Type: TRIGGER; Schema: public; Owner: -
--

DO $$
DECLARE
    v_tabla record;
BEGIN
    FOR v_tabla IN
        SELECT c.relname
          FROM pg_catalog.pg_class c
          JOIN pg_catalog.pg_namespace n ON n.oid = c.relnamespace
         WHERE n.nspname = 'public'
           AND c.relkind = 'r'
           AND c.relname <> 'logs'
         ORDER BY c.relname
    LOOP
        EXECUTE format(
            'DROP TRIGGER IF EXISTS trg_auditoria_logs ON public.%I',
            v_tabla.relname
        );
        EXECUTE format(
            'CREATE TRIGGER trg_auditoria_logs
             AFTER INSERT OR UPDATE OR DELETE ON public.%I
             FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios()',
            v_tabla.relname
        );
    END LOOP;
END;
$$;


--
-- PostgreSQL database dump complete
--


