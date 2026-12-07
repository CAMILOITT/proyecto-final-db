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
    id_asiento character varying(10),
    aju_descripcion character varying(60),
    aju_fechahora timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    aju_num_produc integer DEFAULT 0 NOT NULL,
    estado_aju character varying(3) DEFAULT 'ACT'::character varying NOT NULL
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
    CONSTRAINT asientos_estado_asi_check CHECK (((estado_asi)::text = ANY ((ARRAY['ABI'::character varying, 'MAY'::character varying, 'ANU'::character varying])::text[]))),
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
    CONSTRAINT bonificaciones_bon_tipo_calculo_check CHECK (((bon_tipo_calculo)::text = ANY ((ARRAY['FIJO'::character varying, 'PORC'::character varying])::text[])))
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
    CONSTRAINT bonxempxpag_bxe_valor_check CHECK ((bxe_valor >= (0)::numeric))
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
    CONSTRAINT cargas_estado_car_check CHECK (((estado_car)::text = ANY ((ARRAY['ACT'::character varying, 'INA'::character varying])::text[])))
);


--
-- Name: ciudades; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.ciudades (
    id_ciudad character varying(5) NOT NULL,
    ciu_descripcion character varying(40) NOT NULL
);


--
-- Name: bodegas; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.bodegas (
    id_bodega character varying(10) NOT NULL,
    bod_nombre character varying(60) NOT NULL,
    bod_direccion character varying(100),
    estado_bod character varying(3) DEFAULT 'ACT'::character varying NOT NULL,
    CONSTRAINT bodegas_estado_bod_check CHECK (((estado_bod)::text = ANY ((ARRAY['ACT'::character varying, 'INA'::character varying])::text[])))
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
    estado_cli character varying(3) DEFAULT 'ACT'::character varying NOT NULL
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
    estado_oc character varying(3) DEFAULT 'ACT'::character varying NOT NULL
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
    CONSTRAINT ctaxasi_cxa_haber_check CHECK ((cxa_haber >= (0)::numeric))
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
    CONSTRAINT cuentas_estado_cue_check CHECK (((estado_cue)::text = ANY ((ARRAY['ACT'::character varying, 'INA'::character varying])::text[])))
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
    CONSTRAINT departamentos_estado_dep_check CHECK (((estado_dep)::text = ANY ((ARRAY['ACT'::character varying, 'INA'::character varying])::text[])))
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
    CONSTRAINT descuentos_des_tipo_calculo_check CHECK (((des_tipo_calculo)::text = ANY ((ARRAY['FIJO'::character varying, 'PORC'::character varying])::text[])))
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
    CONSTRAINT desxempxpag_dxe_valor_check CHECK ((dxe_valor >= (0)::numeric))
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
    CONSTRAINT empleados_emp_sueldo_check CHECK ((emp_sueldo >= (0)::numeric)),
    CONSTRAINT empleados_estado_emp_check CHECK (((estado_emp)::text = ANY ((ARRAY['ACT'::character varying, 'INA'::character varying])::text[])))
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
    estado_ent character varying(3) DEFAULT 'ACT'::character varying NOT NULL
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
    estado_fac character varying(3) DEFAULT 'ACT'::character varying NOT NULL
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
    log_detalle character varying(255)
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
    CONSTRAINT pagos_estado_pag_check CHECK (((estado_pag)::text = ANY ((ARRAY['ABI'::character varying, 'CER'::character varying, 'ANU'::character varying])::text[])))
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
    estado_pxe character varying(3) DEFAULT 'ACT'::character varying NOT NULL
);


--
-- Name: productos; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.productos (
    id_producto character varying(10) NOT NULL,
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
    CONSTRAINT productos_pro_precio_venta_check CHECK ((pro_precio_venta >= (0)::numeric)),
    CONSTRAINT productos_pro_valor_compra_check CHECK ((pro_valor_compra >= (0)::numeric))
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
    estado_prv character varying(3) DEFAULT 'ACT'::character varying NOT NULL
);


--
-- Name: proxaju; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.proxaju (
    id_ajuste character varying(10) NOT NULL,
    id_producto character varying(10) NOT NULL,
    pxa_cantidad integer NOT NULL,
    pxa_qty_ajustada integer NOT NULL,
    estado_pxa character varying(3) DEFAULT 'ACT'::character varying NOT NULL
);


--
-- Name: proxent; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.proxent (
    id_entrega character varying(10) NOT NULL,
    id_producto character varying(10) NOT NULL,
    pxe_cantidad integer NOT NULL,
    pxe_qty_entregada integer NOT NULL,
    estado_pxe character varying(3) DEFAULT 'ACT'::character varying NOT NULL,
    CONSTRAINT proxent_pxe_qty_entregada_check CHECK ((pxe_qty_entregada >= 0))
);


--
-- Name: proxfac; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.proxfac (
    id_factura character varying(10) NOT NULL,
    id_producto character varying(10) NOT NULL,
    pxf_cantidad integer NOT NULL,
    pxf_valor numeric(15,5) NOT NULL,
    estado_pxf character varying(3) DEFAULT 'ACT'::character varying NOT NULL,
    CONSTRAINT proxfac_pxf_cantidad_check CHECK ((pxf_cantidad > 0)),
    CONSTRAINT proxfac_pxf_valor_check CHECK ((pxf_valor >= (0)::numeric))
);


--
-- Name: proxoc; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.proxoc (
    id_compra character varying(10) NOT NULL,
    id_producto character varying(10) NOT NULL,
    pxo_cantidad integer NOT NULL,
    pxo_valor numeric(15,5) NOT NULL,
    estado_pxoc character varying(3) DEFAULT 'ACT'::character varying NOT NULL,
    CONSTRAINT proxoc_pxo_cantidad_check CHECK ((pxo_cantidad > 0)),
    CONSTRAINT proxoc_pxo_valor_check CHECK ((pxo_valor >= (0)::numeric))
);


--
-- Name: proxrec; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.proxrec (
    id_recibo character varying(10) NOT NULL,
    id_producto character varying(10) NOT NULL,
    pxr_cantidad integer NOT NULL,
    pxr_qty_recibida integer NOT NULL,
    estado_pxr character varying(3) DEFAULT 'ACT'::character varying NOT NULL,
    CONSTRAINT proxrec_pxr_qty_recibida_check CHECK ((pxr_qty_recibida >= 0))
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
    estado_rec character varying(3) DEFAULT 'ACT'::character varying NOT NULL
);


--
-- Name: roles; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.roles (
    id_rol character varying(10) NOT NULL,
    rol_descripcion character varying(60) NOT NULL,
    estado_rol character varying(3) DEFAULT 'ACT'::character varying NOT NULL,
    CONSTRAINT roles_estado_rol_check CHECK (((estado_rol)::text = ANY ((ARRAY['ACT'::character varying, 'INA'::character varying])::text[])))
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
    CONSTRAINT saldos_cuenta_sal_mes_check CHECK (((sal_mes >= 0) AND (sal_mes <= 13)))
);


--
-- Name: tipo_cuenta; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.tipo_cuenta (
    id_tipo_cta character varying(3) NOT NULL,
    tip_descripcion character varying(20) NOT NULL
);


--
-- Name: unidades_medidas; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.unidades_medidas (
    id_unidad_medida character varying(5) NOT NULL,
    um_descripcion character varying(30) NOT NULL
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
    CONSTRAINT usuarios_estado_usr_check CHECK (((estado_usr)::text = ANY ((ARRAY['ACT'::character varying, 'INA'::character varying])::text[])))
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
-- PostgreSQL database dump complete
--


