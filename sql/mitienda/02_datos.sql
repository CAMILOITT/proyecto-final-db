-- Autor: Camilo Torres
-- 02_datos.sql - Datos (mitienda - versión anterior)
-- Solo INSERT/COPY de datos, separados por módulo.

SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;

-- -------------------
--       catalogos
-- -------------------

-- Data for Name: ciudades; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.ciudades DISABLE TRIGGER ALL;

INSERT INTO public.ciudades VALUES ('UIO', 'Quito');
INSERT INTO public.ciudades VALUES ('GYE', 'Guayaquil');
INSERT INTO public.ciudades VALUES ('CUE', 'Cuenca');
INSERT INTO public.ciudades VALUES ('AMB', 'Ambato');
INSERT INTO public.ciudades VALUES ('MAN', 'Manta');
INSERT INTO public.ciudades VALUES ('LOJ', 'Loja');
INSERT INTO public.ciudades VALUES ('POR', 'Portoviejo');
INSERT INTO public.ciudades VALUES ('RIO', 'Riobamba');
INSERT INTO public.ciudades VALUES ('IBA', 'Ibarra');
INSERT INTO public.ciudades VALUES ('STO', 'Santo Domingo');
INSERT INTO public.ciudades VALUES ('MAC', 'Machala');
INSERT INTO public.ciudades VALUES ('ESM', 'Esmeraldas');
INSERT INTO public.ciudades VALUES ('LAT', 'Latacunga');
INSERT INTO public.ciudades VALUES ('TUL', 'Tulcán');
INSERT INTO public.ciudades VALUES ('SAL', 'Salinas');


ALTER TABLE public.ciudades ENABLE TRIGGER ALL;

--

-- Data for Name: unidades_medidas; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.unidades_medidas DISABLE TRIGGER ALL;

INSERT INTO public.unidades_medidas VALUES ('UNI', 'Unidad');
INSERT INTO public.unidades_medidas VALUES ('FUN', 'Funda');
INSERT INTO public.unidades_medidas VALUES ('CAJ', 'Caja');
INSERT INTO public.unidades_medidas VALUES ('BOL', 'Bolsa');
INSERT INTO public.unidades_medidas VALUES ('PAQ', 'Paquete');
INSERT INTO public.unidades_medidas VALUES ('SAC', 'Saco / Quintal');
INSERT INTO public.unidades_medidas VALUES ('LIT', 'Litro');
INSERT INTO public.unidades_medidas VALUES ('KG', 'Kilogramo');
INSERT INTO public.unidades_medidas VALUES ('CUB', 'Cubeta');
INSERT INTO public.unidades_medidas VALUES ('JAB', 'Jaba');


ALTER TABLE public.unidades_medidas ENABLE TRIGGER ALL;

--

-- Data for Name: bodegas; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.bodegas DISABLE TRIGGER ALL;

INSERT INTO public.bodegas VALUES ('BOD000001', 'Bodega Central', 'Bodega principal', 'ACT');

ALTER TABLE public.bodegas ENABLE TRIGGER ALL;

--

-- Data for Name: bancos; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.bancos DISABLE TRIGGER ALL;

INSERT INTO public.bancos VALUES ('BAN0001', 'Banco Pichincha', 'ACT');
INSERT INTO public.bancos VALUES ('BAN0002', 'Banco Guayaquil', 'ACT');

ALTER TABLE public.bancos ENABLE TRIGGER ALL;

--

-- Data for Name: formas_pago; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.formas_pago DISABLE TRIGGER ALL;

INSERT INTO public.formas_pago VALUES ('FP0001', 'Efectivo', 'ACT');
INSERT INTO public.formas_pago VALUES ('FP0002', 'Transferencia', 'ACT');
INSERT INTO public.formas_pago VALUES ('FP0003', 'Tarjeta', 'ACT');
INSERT INTO public.formas_pago VALUES ('FP0004', 'Crédito 30 días', 'ACT');

ALTER TABLE public.formas_pago ENABLE TRIGGER ALL;

--

-- Data for Name: tipo_cuenta; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.tipo_cuenta DISABLE TRIGGER ALL;

INSERT INTO public.tipo_cuenta VALUES ('MAY', 'Cuenta de Mayor');
INSERT INTO public.tipo_cuenta VALUES ('DET', 'Cuenta de Detalle');


ALTER TABLE public.tipo_cuenta ENABLE TRIGGER ALL;

--

-- Data for Name: cuentas; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.cuentas DISABLE TRIGGER ALL;

INSERT INTO public.cuentas VALUES ('1', NULL, 'MAY', 1, 'ACTIVOS', 'ACT');
INSERT INTO public.cuentas VALUES ('1.01', '1', 'MAY', 2, 'ACTIVO CORRIENTE', 'ACT');
INSERT INTO public.cuentas VALUES ('1.01.01', '1.01', 'MAY', 3, 'EFECTIVO Y EQUIVALENTES AL EFECTIVO', 'ACT');
INSERT INTO public.cuentas VALUES ('1.01.01.01', '1.01.01', 'DET', 4, 'Caja General', 'ACT');
INSERT INTO public.cuentas VALUES ('1.01.01.02', '1.01.01', 'DET', 4, 'Banco Pichincha Cta. Cte. #2100458912', 'ACT');
INSERT INTO public.cuentas VALUES ('1.01.01.03', '1.01.01', 'DET', 4, 'Banco Guayaquil Cta. Cte. #0045129874', 'ACT');
INSERT INTO public.cuentas VALUES ('1.01.02', '1.01', 'MAY', 3, 'ACTIVOS FINANCIEROS / CUENTAS POR COBRAR', 'ACT');
INSERT INTO public.cuentas VALUES ('1.01.02.01', '1.01.02', 'DET', 4, 'Cuentas por Cobrar Clientes Locales', 'ACT');
INSERT INTO public.cuentas VALUES ('1.01.03', '1.01', 'MAY', 3, 'INVENTARIOS', 'ACT');
INSERT INTO public.cuentas VALUES ('1.01.03.01', '1.01.03', 'DET', 4, 'Inventario de Mercaderías en Bodega', 'ACT');
INSERT INTO public.cuentas VALUES ('1.01.05', '1.01', 'MAY', 3, 'ACTIVOS POR IMPUESTOS CORRIENTES', 'ACT');
INSERT INTO public.cuentas VALUES ('1.01.05.01', '1.01.05', 'DET', 4, 'Crédito Tributario IVA en Compras (15%)', 'ACT');
INSERT INTO public.cuentas VALUES ('2', NULL, 'MAY', 1, 'PASIVOS', 'ACT');
INSERT INTO public.cuentas VALUES ('2.01', '2', 'MAY', 2, 'PASIVO CORRIENTE', 'ACT');
INSERT INTO public.cuentas VALUES ('2.01.03', '2.01', 'MAY', 3, 'CUENTAS Y DOCUMENTOS POR PAGAR', 'ACT');
INSERT INTO public.cuentas VALUES ('2.01.03.01', '2.01.03', 'DET', 4, 'Proveedores Locales por Pagar', 'ACT');
INSERT INTO public.cuentas VALUES ('2.01.07', '2.01', 'MAY', 3, 'OTRAS OBLIGACIONES CORRIENTES', 'ACT');
INSERT INTO public.cuentas VALUES ('2.01.07.01', '2.01.07', 'DET', 4, 'IVA Cobrado en Ventas por Pagar SRI (15%)', 'ACT');
INSERT INTO public.cuentas VALUES ('2.01.07.02', '2.01.07', 'DET', 4, 'Aporte Personal IESS por Pagar (9.45%)', 'ACT');
INSERT INTO public.cuentas VALUES ('2.01.07.03', '2.01.07', 'DET', 4, 'Sueldos y Salarios por Pagar', 'ACT');
INSERT INTO public.cuentas VALUES ('2.01.07.04', '2.01.07', 'DET', 4, 'Beneficios Sociales / Décimos por Pagar', 'ACT');
INSERT INTO public.cuentas VALUES ('3', NULL, 'MAY', 1, 'PATRIMONIO NETO', 'ACT');
INSERT INTO public.cuentas VALUES ('3.01', '3', 'MAY', 2, 'CAPITAL', 'ACT');
INSERT INTO public.cuentas VALUES ('3.01.01', '3.01', 'DET', 3, 'Capital Suscrito o Asignado', 'ACT');
INSERT INTO public.cuentas VALUES ('4', NULL, 'MAY', 1, 'INGRESOS', 'ACT');
INSERT INTO public.cuentas VALUES ('4.01', '4', 'MAY', 2, 'INGRESOS DE ACTIVIDADES ORDINARIAS', 'ACT');
INSERT INTO public.cuentas VALUES ('4.01.01', '4.01', 'DET', 3, 'Ventas Netas Locales Gravadas con Tarifa 15%', 'ACT');
INSERT INTO public.cuentas VALUES ('4.01.02', '4.01', 'DET', 3, 'Ventas Netas Locales Gravadas con Tarifa 0%', 'ACT');
INSERT INTO public.cuentas VALUES ('5', NULL, 'MAY', 1, 'COSTOS Y GASTOS', 'ACT');
INSERT INTO public.cuentas VALUES ('5.01', '5', 'MAY', 2, 'COSTO DE VENTAS Y PRODUCCIÓN', 'ACT');
INSERT INTO public.cuentas VALUES ('5.01.01', '5.01', 'DET', 3, 'Costo de Ventas Mercaderías', 'ACT');
INSERT INTO public.cuentas VALUES ('5.02', '5', 'MAY', 2, 'GASTOS ADMINISTRATIVOS Y DE VENTAS', 'ACT');
INSERT INTO public.cuentas VALUES ('5.02.01', '5.02', 'DET', 3, 'Sueldos, Salarios y Demás Remuneraciones', 'ACT');
INSERT INTO public.cuentas VALUES ('5.02.02', '5.02', 'DET', 3, 'Bonificaciones y Horas Extras', 'ACT');
INSERT INTO public.cuentas VALUES ('5.02.03', '5.02', 'DET', 3, 'Pérdidas y Mermas en Inventario', 'ACT');


ALTER TABLE public.cuentas ENABLE TRIGGER ALL;

--

-- Data for Name: cuentas_bancarias; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.cuentas_bancarias DISABLE TRIGGER ALL;

INSERT INTO public.cuentas_bancarias VALUES ('1.01.01.02', 'BAN0001', '2100458912', 'COR');
INSERT INTO public.cuentas_bancarias VALUES ('1.01.01.03', 'BAN0002', '0045129874', 'COR');

ALTER TABLE public.cuentas_bancarias ENABLE TRIGGER ALL;

--

-- -------------------
--       personas
-- -------------------

-- Data for Name: departamentos; Type: TABLE DATA; Schema: public; Owner: -
--

SET SESSION AUTHORIZATION DEFAULT;

ALTER TABLE public.departamentos DISABLE TRIGGER ALL;

INSERT INTO public.departamentos VALUES ('DEP0001', 'Gerencia General', '022450101', 'gerencia@empresa.ec', 'ACT', NULL);
INSERT INTO public.departamentos VALUES ('DEP0002', 'Contabilidad', '022450102', 'contabilidad@empresa.ec', 'ACT', NULL);
INSERT INTO public.departamentos VALUES ('DEP0003', 'Compras', '022450103', 'compras@empresa.ec', 'ACT', NULL);
INSERT INTO public.departamentos VALUES ('DEP0004', 'Ventas', '022450104', 'ventas@empresa.ec', 'ACT', NULL);
INSERT INTO public.departamentos VALUES ('DEP0005', 'Recursos Humanos', '022450105', 'rrhh@empresa.ec', 'ACT', NULL);
INSERT INTO public.departamentos VALUES ('DEP0006', 'Bodega', '022450106', 'bodega@empresa.ec', 'ACT', NULL);
INSERT INTO public.departamentos VALUES ('DEP0007', 'Logística', '022450107', 'logistica@empresa.ec', 'ACT', NULL);
INSERT INTO public.departamentos VALUES ('DEP0008', 'Caja', '022450108', 'caja@empresa.ec', 'ACT', NULL);
INSERT INTO public.departamentos VALUES ('DEP0009', 'Sistemas', '022450109', 'sistemas@empresa.ec', 'ACT', NULL);
INSERT INTO public.departamentos VALUES ('DEP0010', 'Limpieza', '022450110', 'servicios@empresa.ec', 'ACT', NULL);


ALTER TABLE public.departamentos ENABLE TRIGGER ALL;

--

-- Data for Name: roles; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.roles DISABLE TRIGGER ALL;

INSERT INTO public.roles VALUES ('CAR0001', 'Gerente General', 'ACT');
INSERT INTO public.roles VALUES ('CAR0002', 'Contador General', 'ACT');
INSERT INTO public.roles VALUES ('CAR0003', 'Jefe de Compras', 'ACT');
INSERT INTO public.roles VALUES ('CAR0004', 'Jefe de Ventas', 'ACT');
INSERT INTO public.roles VALUES ('CAR0005', 'Analista de Recursos Humanos', 'ACT');
INSERT INTO public.roles VALUES ('CAR0006', 'Asistente Contable', 'ACT');
INSERT INTO public.roles VALUES ('CAR0007', 'Vendedor de Mostrador', 'ACT');
INSERT INTO public.roles VALUES ('CAR0008', 'Bodeguero', 'ACT');
INSERT INTO public.roles VALUES ('CAR0009', 'Repartidor', 'ACT');
INSERT INTO public.roles VALUES ('CAR0010', 'Auxiliar de Limpieza', 'ACT');
INSERT INTO public.roles VALUES ('CAR0011', 'Cajero Facturador', 'ACT');
INSERT INTO public.roles VALUES ('CAR0012', 'Administrador de Sistemas', 'ACT');


ALTER TABLE public.roles ENABLE TRIGGER ALL;

--

-- Data for Name: empleados; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.empleados DISABLE TRIGGER ALL;

INSERT INTO public.empleados VALUES ('EMP0001', 'DEP0001', 'CAR0001', '1712345678', 'Guamán', 'Pérez', 'María', 'Fernanda', 'F', '1985-03-12', 2500.00000, 'mguaman@empresa.ec', 'ACT', NULL);
INSERT INTO public.empleados VALUES ('EMP0002', 'DEP0002', 'CAR0002', '0912345678', 'Andrade', 'Vera', 'Luis', 'Alberto', 'M', '1982-07-24', 1800.00000, 'landrade@empresa.ec', 'ACT', NULL);
INSERT INTO public.empleados VALUES ('EMP0003', 'DEP0003', 'CAR0003', '1712345679', 'Paredes', 'Mora', 'Jorge', 'Vinicio', 'M', '1988-11-05', 1500.00000, 'jparedes@empresa.ec', 'ACT', NULL);
INSERT INTO public.empleados VALUES ('EMP0004', 'DEP0004', 'CAR0004', '0112345678', 'Chávez', 'Ruiz', 'Rosa', 'Elena', 'F', '1990-02-18', 1400.00000, 'rchavez@empresa.ec', 'ACT', NULL);
INSERT INTO public.empleados VALUES ('EMP0005', 'DEP0005', 'CAR0005', '1312345678', 'Cedeño', 'López', 'Ana', 'Lucía', 'F', '1993-06-30', 1200.00000, 'acedeno@empresa.ec', 'ACT', NULL);
INSERT INTO public.empleados VALUES ('EMP0006', 'DEP0006', 'CAR0008', '0912345679', 'Mera', 'Zambrano', 'Carlos', 'Eduardo', 'M', '1987-09-14', 900.00000, 'cmera@empresa.ec', 'ACT', NULL);
INSERT INTO public.empleados VALUES ('EMP0007', 'DEP0002', 'CAR0006', '1712345670', 'Torres', 'Molina', 'María', 'Isabel', 'F', '1995-12-01', 1100.00000, 'mtorres@empresa.ec', 'ACT', NULL);
INSERT INTO public.empleados VALUES ('EMP0008', 'DEP0007', 'CAR0009', '0912345670', 'Sarmiento', 'Ortiz', 'José', 'Miguel', 'M', '1991-04-22', 850.00000, 'jsarmiento@empresa.ec', 'ACT', NULL);
INSERT INTO public.empleados VALUES ('EMP0009', 'DEP0004', 'CAR0007', '1712345671', 'Vinueza', 'Salazar', 'Diana', 'Carolina', 'F', '1997-08-09', 800.00000, 'dvinueza@empresa.ec', 'ACT', NULL);
INSERT INTO public.empleados VALUES ('EMP0010', 'DEP0010', 'CAR0010', '1712345672', 'Quishpe', 'Lema', 'Pedro', 'Antonio', 'M', '1980-01-27', 600.00000, 'pquishpe@empresa.ec', 'ACT', NULL);
INSERT INTO public.empleados VALUES ('EMP0011', 'DEP0008', 'CAR0011', '1803456789', 'Caicedo', 'Benítez', 'Valeria', 'Estefanía', 'F', '1996-05-14', 750.00000, 'vcaicedo@empresa.ec', 'ACT', NULL);
INSERT INTO public.empleados VALUES ('EMP0012', 'DEP0009', 'CAR0012', '1721987654', 'Tipán', 'Cajas', 'Byron', 'Patricio', 'M', '1992-10-03', 1350.00000, 'btipan@empresa.ec', 'ACT', NULL);
INSERT INTO public.empleados VALUES ('EMP0013', 'DEP0004', 'CAR0007', '0604123456', 'Maldonado', 'Reyes', 'Sebastián', 'Andrés', 'M', '1994-09-19', 800.00000, 'smaldonado@empresa.ec', 'ACT', NULL);
INSERT INTO public.empleados VALUES ('EMP0014', 'DEP0006', 'CAR0008', '1002987654', 'Yépez', 'Proaño', 'Kléber', 'Geovanny', 'M', '1989-12-11', 850.00000, 'kyepez@empresa.ec', 'ACT', NULL);
INSERT INTO public.empleados VALUES ('EMP0015', 'DEP0007', 'CAR0009', '0705123456', 'Espinoza', 'Aguilar', 'Marco', 'Vinicio', 'M', '1993-03-28', 850.00000, 'mespinoza@empresa.ec', 'ACT', NULL);


ALTER TABLE public.empleados ENABLE TRIGGER ALL;

--

-- Data for Name: usuarios; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.usuarios DISABLE TRIGGER ALL;

INSERT INTO public.usuarios VALUES ('USR_ADMIN', 'EMP0012', '$2b$12$hashAdminEcuador2025', 'ADMINISTRADOR', 'ACT');
INSERT INTO public.usuarios VALUES ('USR_GERENTE', 'EMP0001', '$2b$12$hashGerenteEcuador2025', 'GERENCIA', 'ACT');
INSERT INTO public.usuarios VALUES ('USR_CONTAB1', 'EMP0002', '$2b$12$hashContab1Ecuador2025', 'CONTABILIDAD', 'ACT');
INSERT INTO public.usuarios VALUES ('USR_CONTAB2', 'EMP0007', '$2b$12$hashContab2Ecuador2025', 'CONTABILIDAD', 'ACT');
INSERT INTO public.usuarios VALUES ('USR_COMPRAS', 'EMP0003', '$2b$12$hashComprasEcuador2025', 'COMPRAS', 'ACT');
INSERT INTO public.usuarios VALUES ('USR_VENTAS1', 'EMP0004', '$2b$12$hashVentas1Ecuador2025', 'VENTAS', 'ACT');
INSERT INTO public.usuarios VALUES ('USR_VENTAS2', 'EMP0009', '$2b$12$hashVentas2Ecuador2025', 'VENTAS', 'ACT');
INSERT INTO public.usuarios VALUES ('USR_VENTAS3', 'EMP0013', '$2b$12$hashVentas3Ecuador2025', 'VENTAS', 'ACT');
INSERT INTO public.usuarios VALUES ('USR_BODEGA1', 'EMP0006', '$2b$12$hashBodega1Ecuador2025', 'BODEGA', 'ACT');
INSERT INTO public.usuarios VALUES ('USR_BODEGA2', 'EMP0014', '$2b$12$hashBodega2Ecuador2025', 'BODEGA', 'ACT');
INSERT INTO public.usuarios VALUES ('USR_LOGIST1', 'EMP0008', '$2b$12$hashLogist1Ecuador2025', 'LOGISTICA', 'ACT');
INSERT INTO public.usuarios VALUES ('USR_LOGIST2', 'EMP0015', '$2b$12$hashLogist2Ecuador2025', 'LOGISTICA', 'ACT');
INSERT INTO public.usuarios VALUES ('USR_CAJA1', 'EMP0011', '$2b$12$hashCaja1Ecuador2025', 'CAJERO', 'ACT');
INSERT INTO public.usuarios VALUES ('USR_RRHH', 'EMP0005', '$2b$12$hashRrhhEcuador2025', 'TALENTO_HUMANO', 'ACT');


ALTER TABLE public.usuarios ENABLE TRIGGER ALL;

--

-- Data for Name: cargas; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.cargas DISABLE TRIGGER ALL;

INSERT INTO public.cargas VALUES ('CARFAM0001', 'EMP0001', '1754321001', 'Guamán', 'Pérez', 'María', 'José', 'F', '2012-04-15', 'ACT');
INSERT INTO public.cargas VALUES ('CARFAM0002', 'EMP0002', '0923456701', 'Andrade', 'Meza', 'Andrea', 'Carolina', 'F', '1986-08-20', 'ACT');
INSERT INTO public.cargas VALUES ('CARFAM0003', 'EMP0003', '1754321002', 'Paredes', 'Cevallos', 'Mateo', 'Sebastián', 'M', '2015-01-10', 'ACT');
INSERT INTO public.cargas VALUES ('CARFAM0004', 'EMP0004', '0154321003', 'Chávez', 'Mendoza', 'Sofía', 'Valentina', 'F', '2018-09-05', 'ACT');
INSERT INTO public.cargas VALUES ('CARFAM0005', 'EMP0005', '1354321004', 'Cedeño', 'Bravo', 'Daniel', 'Alejandro', 'M', '2016-11-22', 'ACT');
INSERT INTO public.cargas VALUES ('CARFAM0006', 'EMP0006', '0904321005', 'Zambrano', 'Véliz', 'Carmen', 'Rosa', 'F', '1958-02-14', 'ACT');
INSERT INTO public.cargas VALUES ('CARFAM0007', 'EMP0007', '1704321006', 'Torres', 'Gavilánez', 'Luis', 'Eduardo', 'M', '1962-07-30', 'ACT');
INSERT INTO public.cargas VALUES ('CARFAM0008', 'EMP0008', '0923456702', 'Ortiz', 'Ponce', 'Elena', 'Beatriz', 'F', '1993-05-19', 'ACT');
INSERT INTO public.cargas VALUES ('CARFAM0009', 'EMP0009', '1754321007', 'Vinueza', 'Ramos', 'Paula', 'Camila', 'F', '2020-03-11', 'ACT');
INSERT INTO public.cargas VALUES ('CARFAM0010', 'EMP0010', '1709876543', 'Lema', 'Toapanta', 'Rosa', 'María', 'F', '1983-12-04', 'ACT');
INSERT INTO public.cargas VALUES ('CARFAM0011', 'EMP0001', '1754321008', 'Guamán', 'Pérez', 'Joaquín', 'Emilio', 'M', '2016-06-18', 'ACT');
INSERT INTO public.cargas VALUES ('CARFAM0012', 'EMP0002', '0954321009', 'Andrade', 'Andrade', 'Luciana', 'Gabriela', 'F', '2014-10-25', 'ACT');
INSERT INTO public.cargas VALUES ('CARFAM0013', 'EMP0003', '1754321010', 'Paredes', 'Cevallos', 'Emilia', 'Renata', 'F', '2019-07-02', 'ACT');
INSERT INTO public.cargas VALUES ('CARFAM0014', 'EMP0012', '1754321011', 'Tipán', 'Narváez', 'Nicolás', 'Matías', 'M', '2021-01-29', 'ACT');
INSERT INTO public.cargas VALUES ('CARFAM0015', 'EMP0014', '1054321012', 'Yépez', 'Almeida', 'Doménica', 'Salomé', 'F', '2017-08-14', 'ACT');


ALTER TABLE public.cargas ENABLE TRIGGER ALL;

--

-- Data for Name: clientes; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.clientes DISABLE TRIGGER ALL;

INSERT INTO public.clientes VALUES ('CLI0001', 'UIO', 'María Fernanda Guamán', '1712345678', '022512345', '0991234567', 'maria.guaman@mail.ec', 'Av. Amazonas N34-120, Quito', 'ACT');
INSERT INTO public.clientes VALUES ('CLI0002', 'GYE', 'Luis Alberto Andrade', '0912345678', '042312345', '0987654321', 'luis.andrade@mail.ec', 'Av. 9 de Octubre 1234, Guayaquil', 'ACT');
INSERT INTO public.clientes VALUES ('CLI0003', 'UIO', 'Comercial El Pichincha Cía. Ltda.', '1791234567001', '022345678', '0992223303', 'ventas@elpichincha.ec', 'Av. 10 de Agosto N24-56, Quito', 'ACT');
INSERT INTO public.clientes VALUES ('CLI0004', 'CUE', 'Rosa Elena Chávez', '0112345678', '072812345', '0976543210', 'rosa.chavez@mail.ec', 'Calle Larga 4-56, Cuenca', 'ACT');
INSERT INTO public.clientes VALUES ('CLI0005', 'GYE', 'Distribuidora La Economía S.A.', '0991234567001', '042567890', '0992223305', 'compras@laeconomia.ec', 'Av. Francisco de Orellana, Guayaquil', 'ACT');
INSERT INTO public.clientes VALUES ('CLI0006', 'LOJ', 'Jorge Vinicio Paredes', '1112345679', '072561234', '0965432109', 'jorge.paredes@mail.ec', 'Av. Universitaria, Loja', 'ACT');
INSERT INTO public.clientes VALUES ('CLI0007', 'AMB', 'Panadería El Trigal Ambato', '1890123456001', '032345678', '0992223307', 'pedidos@eltrigal.ec', 'Av. Cevallos 12-34, Ambato', 'ACT');
INSERT INTO public.clientes VALUES ('CLI0008', 'POR', 'Ana Lucía Cedeño', '1312345678', '052631234', '0954321098', 'ana.cedeno@mail.ec', 'Av. Universitaria, Portoviejo', 'ACT');
INSERT INTO public.clientes VALUES ('CLI0009', 'CUE', 'Supermercados del Austro S.A.', '0190123456001', '072345678', '0992223309', 'contacto@superaustro.ec', 'Av. Las Américas, Cuenca', 'ACT');
INSERT INTO public.clientes VALUES ('CLI0010', 'MAN', 'Carlos Eduardo Mera', '1312345679', '052621234', '0943210987', 'carlos.mera@mail.ec', 'Av. Malecón 456, Manta', 'ACT');
INSERT INTO public.clientes VALUES ('CLI0011', 'UIO', 'Corporación Favorita C.A.', '1790016919001', '022996500', '0992223311', 'proveedores@favorita.com', 'Av. General Enríquez, Sangolquí', 'ACT');
INSERT INTO public.clientes VALUES ('CLI0012', 'GYE', 'Tiendas Industriales Asociadas TIA', '0990017514001', '042598800', '0992223312', 'compras@tia.com.ec', 'Chimborazo 217 y Luque, Guayaquil', 'ACT');
INSERT INTO public.clientes VALUES ('CLI0013', 'IBA', 'Minimarket Imbabura Express', '1091234567001', '062951234', '0992223313', 'gerencia@imbaburaexpress.ec', 'Av. Mariano Acosta, Ibarra', 'ACT');
INSERT INTO public.clientes VALUES ('CLI0014', 'STO', 'Comisariato Tsáchila S.A.', '2390123456001', '022751234', '0992223314', 'compras@tsachila.ec', 'Av. Quito y Tsáchila, Santo Domingo', 'ACT');
INSERT INTO public.clientes VALUES ('CLI0015', 'UIO', 'Consumidor Final', '9999999999999', '022000000', '0999999999', 'consumidor@final.ec', 'Quito, Ecuador', 'ACT');


ALTER TABLE public.clientes ENABLE TRIGGER ALL;

--

-- Data for Name: proveedores; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.proveedores DISABLE TRIGGER ALL;

INSERT INTO public.proveedores VALUES ('PROV0002', 'GYE', 'Abarrotes del Pacífico Cía. Ltda.', '0991234567001', '042567890', '0991112202', 'pedidos@abarrotespacifico.ec', 'Av. Francisco de Orellana, Guayaquil', 'ACT');
INSERT INTO public.proveedores VALUES ('PROV0003', 'AMB', 'Lácteos San Gabriel S.A.', '1890123456001', '032345678', '0991112203', 'ventas@lacteossangabriel.ec', 'Av. Cevallos 12-34, Ambato', 'ACT');
INSERT INTO public.proveedores VALUES ('PROV0004', 'CUE', 'Panificadora El Trigal Cía. Ltda.', '0190123456001', '072345678', '0991112204', 'pedidos@eltrigal.ec', 'Calle Larga 4-56, Cuenca', 'ACT');
INSERT INTO public.proveedores VALUES ('PROV0005', 'MAN', 'Comercial El Ahorro Manabita', '1391234567001', '052345678', '0991112205', 'compras@elahorro.ec', 'Av. Malecón 456, Manta', 'ACT');
INSERT INTO public.proveedores VALUES ('PROV0006', 'UIO', 'Inversiones Andinas Alimentos S.A.', '1792345678001', '022456789', '0991112206', 'contacto@andinas.ec', 'Av. Amazonas N34-120, Quito', 'ACT');
INSERT INTO public.proveedores VALUES ('PROV0007', 'CUE', 'Alimentos del Austro Cía. Ltda.', '0191234567001', '072456789', '0991112207', 'ventas@alimentosdelaustro.ec', 'Av. Las Américas, Cuenca', 'ACT');
INSERT INTO public.proveedores VALUES ('PROV0008', 'LOJ', 'María Isabel Torres (Cafetal Loja)', '1102345678001', '072578912', '0998765432', 'maria.torres@mail.ec', 'Av. Universitaria y Rocafuerte, Loja', 'ACT');
INSERT INTO public.proveedores VALUES ('PROV0009', 'GYE', 'Conservas Real del Pacífico S.A.', '0992345678001', '042678901', '0987654320', 'ventas@conservasreal.ec', 'Km 6.5 Vía a Daule, Guayaquil', 'ACT');
INSERT INTO public.proveedores VALUES ('PROV0010', 'AMB', 'Suministros El Cóndor S.A.', '1891234567001', '032456789', '0991112210', 'ventas@elcondor.ec', 'Av. Cevallos 56-78, Ambato', 'ACT');
INSERT INTO public.proveedores VALUES ('PROV0011', 'RIO', 'Molinos del Chimborazo Cía. Ltda.', '0690123456001', '032961234', '0991112211', 'pedidos@molinoschimborazo.ec', 'Parque Industrial, Riobamba', 'ACT');
INSERT INTO public.proveedores VALUES ('PROV0012', 'MAC', 'Agrícola Bananera El Oro S.A.', '0790123456001', '072934567', '0991112212', 'ventas@agricolaeloro.ec', 'Av. 25 de Junio, Machala', 'ACT');
INSERT INTO public.proveedores VALUES ('PROV0001', 'UIO', 'Distribuidora La Economía S.A.', '1791234567001', '022345678', '0991112201', 'ventas@laeconomia.ec', 'Av. 10 de Agosto N24-56, Quito', 'INA');


ALTER TABLE public.proveedores ENABLE TRIGGER ALL;

--

-- -------------------
--       inventario
-- -------------------

-- Data for Name: productos; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.productos DISABLE TRIGGER ALL;

INSERT INTO public.productos VALUES ('PROD0001', 'Arroz blanco superior Flor 2 kg', 'Arroz blanco superior Flor 2 kg', 'FUN', 'UNI', 2.20000, 3.10000, false, 100, 120, 95, 5, 130, 'ACT');
INSERT INTO public.productos VALUES ('PROD0002', 'Azúcar refinada Valdez 1 kg', 'Azúcar refinada Valdez 1 kg', 'FUN', 'UNI', 0.85000, 1.25000, false, 120, 200, 167, -3, 150, 'ACT');
INSERT INTO public.productos VALUES ('PROD0003', 'Aceite vegetal La Favorita 1 L', 'Aceite vegetal La Favorita 1 L', 'CAJ', 'UNI', 2.10000, 2.95000, true, 60, 120, 98, -2, 80, 'ACT');
INSERT INTO public.productos VALUES ('PROD0004', 'Leche entera Vita UHT 1 L', 'Leche entera Vita UHT 1 L', 'CAJ', 'UNI', 0.90000, 1.30000, false, 150, 150, 104, 4, 200, 'ACT');
INSERT INTO public.productos VALUES ('PROD0005', 'Atún Real en aceite girasol 170 g', 'Atún Real en aceite girasol 170 g', 'CAJ', 'UNI', 1.05000, 1.55000, true, 100, 300, 214, -6, 180, 'ACT');
INSERT INTO public.productos VALUES ('PROD0006', 'Fideos tallarín Don Vittorio 250 g', 'Fideos tallarín Don Vittorio 250 g', 'FUN', 'UNI', 0.55000, 0.90000, false, 110, 250, 197, -3, 160, 'ACT');
INSERT INTO public.productos VALUES ('PROD0007', 'Café molido Minerva Loja 250 g', 'Café molido Minerva Loja 250 g', 'CAJ', 'UNI', 2.80000, 3.80000, true, 40, 80, 62, 2, 60, 'ACT');
INSERT INTO public.productos VALUES ('PROD0008', 'Pan de sal artesanal unidad', 'Pan de sal artesanal unidad', 'BOL', 'UNI', 0.12000, 0.20000, false, 200, 500, 390, -10, 300, 'ACT');
INSERT INTO public.productos VALUES ('PROD0009', 'Jabón de tocador Protex 110 g', 'Jabón de tocador Protex 110 g', 'CAJ', 'UNI', 0.65000, 1.00000, true, 70, 180, 156, -4, 90, 'ACT');
INSERT INTO public.productos VALUES ('PROD0010', 'Papel higiénico Familia 4 rollos', 'Papel higiénico Familia 4 rollos', 'PAQ', 'UNI', 1.80000, 2.60000, true, 50, 150, 120, -5, 75, 'ACT');
INSERT INTO public.productos VALUES ('PROD0011', 'Avena en hojuelas Quaker 500 g', 'Avena en hojuelas Quaker 500 g', 'FUN', 'UNI', 0.95000, 1.45000, false, 80, 100, 70, 0, 110, 'ACT');
INSERT INTO public.productos VALUES ('PROD0012', 'Harina de trigo Ya 1 kg', 'Harina de trigo Ya 1 kg', 'FUN', 'UNI', 0.88000, 1.35000, false, 90, 120, 85, 0, 125, 'ACT');
INSERT INTO public.productos VALUES ('PROD0013', 'Sal yodada Cris-Sal 1 kg', 'Sal yodada Cris-Sal 1 kg', 'FUN', 'UNI', 0.35000, 0.55000, false, 150, 200, 140, 0, 210, 'ACT');
INSERT INTO public.productos VALUES ('PROD0014', 'Mantequilla Bonella con sal 250 g', 'Mantequilla Bonella con sal 250 g', 'CAJ', 'UNI', 1.40000, 2.10000, true, 60, 90, 65, 0, 85, 'ACT');
INSERT INTO public.productos VALUES ('PROD0015', 'Queso fresco pasteurizado Reyqueso 500g', 'Queso fresco pasteurizado Reyqueso 500g', 'CAJ', 'UNI', 2.30000, 3.40000, false, 40, 80, 60, 0, 60, 'ACT');
INSERT INTO public.productos VALUES ('PROD0016', 'Yogurt Toni fresa 1 L', 'Yogurt Toni fresa 1 L', 'CAJ', 'UNI', 1.75000, 2.50000, true, 50, 100, 75, 0, 75, 'ACT');
INSERT INTO public.productos VALUES ('PROD0017', 'Sardinas Isabel en salsa tomate 425 g', 'Sardinas Isabel en salsa tomate 425 g', 'CAJ', 'UNI', 1.30000, 1.95000, true, 80, 120, 90, 0, 110, 'ACT');
INSERT INTO public.productos VALUES ('PROD0018', 'Lenteja seleccionada 500 g', 'Lenteja seleccionada 500 g', 'FUN', 'UNI', 0.75000, 1.15000, false, 100, 150, 110, 0, 140, 'ACT');
INSERT INTO public.productos VALUES ('PROD0019', 'Fréjol canario 500 g', 'Fréjol canario 500 g', 'FUN', 'UNI', 0.95000, 1.45000, false, 90, 120, 80, 0, 130, 'ACT');
INSERT INTO public.productos VALUES ('PROD0020', 'Detergente en polvo Deja 1 kg', 'Detergente en polvo Deja 1 kg', 'FUN', 'UNI', 2.15000, 3.15000, true, 70, 140, 100, 0, 110, 'ACT');
INSERT INTO public.productos VALUES ('PROD0021', 'Cloro líquido Clorox 1 L', 'Cloro líquido Clorox 1 L', 'CAJ', 'UNI', 0.80000, 1.25000, true, 90, 150, 115, 0, 125, 'ACT');
INSERT INTO public.productos VALUES ('PROD0022', 'Pasta dental Colgate Triple Acción 75ml', 'Pasta dental Colgate Triple Acción 75ml', 'CAJ', 'UNI', 1.10000, 1.65000, true, 80, 120, 85, 0, 115, 'ACT');
INSERT INTO public.productos VALUES ('PROD0023', 'Chocolate en polvo Ricacao 400 g', 'Chocolate en polvo Ricacao 400 g', 'FUN', 'UNI', 1.95000, 2.85000, true, 60, 100, 70, 0, 90, 'ACT');
INSERT INTO public.productos VALUES ('PROD0024', 'Galletas Amor oblea vainilla 175 g', 'Galletas Amor oblea vainilla 175 g', 'CAJ', 'UNI', 0.70000, 1.10000, true, 100, 180, 130, 0, 150, 'ACT');
INSERT INTO public.productos VALUES ('PROD0025', 'Agua sin gas Guitig / Tesalia 1.5 L', 'Agua sin gas Guitig / Tesalia 1.5 L', 'PAQ', 'UNI', 0.45000, 0.75000, false, 150, 300, 220, 0, 230, 'ACT');


ALTER TABLE public.productos ENABLE TRIGGER ALL;

--

-- Data for Name: ajustes; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.ajustes DISABLE TRIGGER ALL;

INSERT INTO public.ajustes VALUES ('AJU0001', 'USR_BODEGA1', 'ASI00012', 'Inventario físico mensual - Sobrante', '2025-06-15 09:00:00', 1, 'ACT');
INSERT INTO public.ajustes VALUES ('AJU0002', 'USR_BODEGA1', 'ASI00013', 'Producto dañado en bodega por humedad', '2025-06-16 10:00:00', 1, 'ACT');
INSERT INTO public.ajustes VALUES ('AJU0003', 'USR_BODEGA1', NULL, 'Merma por vencimiento lote aceite', '2025-06-17 11:00:00', 1, 'ACT');
INSERT INTO public.ajustes VALUES ('AJU0004', 'USR_BODEGA2', NULL, 'Diferencia positiva en conteo lácteos', '2025-06-18 12:00:00', 1, 'ACT');
INSERT INTO public.ajustes VALUES ('AJU0005', 'USR_BODEGA2', NULL, 'Latas abolladas en transporte', '2025-06-19 13:00:00', 1, 'ACT');
INSERT INTO public.ajustes VALUES ('AJU0006', 'USR_BODEGA1', NULL, 'Ajuste por rotura de empaques', '2025-06-20 14:00:00', 1, 'ACT');
INSERT INTO public.ajustes VALUES ('AJU0007', 'USR_BODEGA2', NULL, 'Inventario físico semanal café', '2025-06-21 15:00:00', 1, 'ACT');
INSERT INTO public.ajustes VALUES ('AJU0008', 'USR_BODEGA1', NULL, 'Merma panadería del día', '2025-06-22 16:00:00', 1, 'ACT');
INSERT INTO public.ajustes VALUES ('AJU0009', 'USR_BODEGA2', NULL, 'Muestras entregadas a clientes', '2025-06-23 17:00:00', 1, 'ACT');
INSERT INTO public.ajustes VALUES ('AJU0010', 'USR_BODEGA1', NULL, 'Ajuste por promoción 2x1', '2025-06-24 18:00:00', 1, 'ACT');


ALTER TABLE public.ajustes ENABLE TRIGGER ALL;

--

-- Data for Name: proxaju; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.proxaju DISABLE TRIGGER ALL;

INSERT INTO public.proxaju VALUES ('AJU0001', 'PROD0001', 5, 5, 'ACT');
INSERT INTO public.proxaju VALUES ('AJU0002', 'PROD0002', -3, -3, 'ACT');
INSERT INTO public.proxaju VALUES ('AJU0003', 'PROD0003', -2, -2, 'ACT');
INSERT INTO public.proxaju VALUES ('AJU0004', 'PROD0004', 4, 4, 'ACT');
INSERT INTO public.proxaju VALUES ('AJU0005', 'PROD0005', -6, -6, 'ACT');
INSERT INTO public.proxaju VALUES ('AJU0006', 'PROD0006', -3, -3, 'ACT');
INSERT INTO public.proxaju VALUES ('AJU0007', 'PROD0007', 2, 2, 'ACT');
INSERT INTO public.proxaju VALUES ('AJU0008', 'PROD0008', -10, -10, 'ACT');
INSERT INTO public.proxaju VALUES ('AJU0009', 'PROD0009', -4, -4, 'ACT');
INSERT INTO public.proxaju VALUES ('AJU0010', 'PROD0010', -5, -5, 'ACT');


ALTER TABLE public.proxaju ENABLE TRIGGER ALL;

--

-- -------------------
--       compras
-- -------------------

-- Data for Name: compras; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.compras DISABLE TRIGGER ALL;

INSERT INTO public.compras VALUES ('OC0001', 'PROV0001', 'BOD000001', 'ASI00002', '2025-01-10 10:00:00', NULL, 220.00000, 33.00000, 'ABI');
INSERT INTO public.compras VALUES ('OC0002', 'PROV0002', 'BOD000001', 'ASI00003', '2025-01-15 09:30:00', NULL, 170.00000, 25.50000, 'ABI');
INSERT INTO public.compras VALUES ('OC0003', 'PROV0003', 'BOD000001', 'ASI00004', '2025-02-05 11:00:00', NULL, 135.00000, 0.00000, 'ABI');
INSERT INTO public.compras VALUES ('OC0004', 'PROV0004', 'BOD000001', 'ASI00005', '2025-02-20 15:00:00', NULL, 60.00000, 0.00000, 'ABI');
INSERT INTO public.compras VALUES ('OC0005', 'PROV0005', 'BOD000001', 'ASI00006', '2025-03-08 10:15:00', NULL, 252.00000, 37.80000, 'ABI');
INSERT INTO public.compras VALUES ('OC0006', 'PROV0009', 'BOD000001', NULL, '2025-03-22 14:45:00', NULL, 315.00000, 47.25000, 'ABI');
INSERT INTO public.compras VALUES ('OC0007', 'PROV0007', 'BOD000001', NULL, '2025-04-11 08:30:00', NULL, 137.50000, 0.00000, 'ABI');
INSERT INTO public.compras VALUES ('OC0008', 'PROV0008', 'BOD000001', NULL, '2025-04-25 16:00:00', NULL, 224.00000, 33.60000, 'ABI');
INSERT INTO public.compras VALUES ('OC0009', 'PROV0010', 'BOD000001', NULL, '2025-05-09 09:00:00', NULL, 117.00000, 17.55000, 'ABI');
INSERT INTO public.compras VALUES ('OC0010', 'PROV0010', 'BOD000001', NULL, '2025-05-23 13:30:00', NULL, 270.00000, 40.50000, 'ABI');
INSERT INTO public.compras VALUES ('OC0011', 'PROV0011', 'BOD000001', NULL, '2025-06-02 09:15:00', NULL, 200.60000, 0.00000, 'ABI');
INSERT INTO public.compras VALUES ('OC0012', 'PROV0006', 'BOD000001', NULL, '2025-06-10 11:20:00', NULL, 421.00000, 63.15000, 'ABI');


ALTER TABLE public.compras ENABLE TRIGGER ALL;

--

-- Data for Name: proxoc; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.proxoc DISABLE TRIGGER ALL;

INSERT INTO public.proxoc VALUES ('OC0001', 'PROD0001', 100, 2.20000, 'ABI');
INSERT INTO public.proxoc VALUES ('OC0002', 'PROD0002', 200, 0.85000, 'ABI');
INSERT INTO public.proxoc VALUES ('OC0003', 'PROD0004', 150, 0.90000, 'ABI');
INSERT INTO public.proxoc VALUES ('OC0004', 'PROD0008', 500, 0.12000, 'ABI');
INSERT INTO public.proxoc VALUES ('OC0005', 'PROD0003', 120, 2.10000, 'ABI');
INSERT INTO public.proxoc VALUES ('OC0006', 'PROD0005', 300, 1.05000, 'ABI');
INSERT INTO public.proxoc VALUES ('OC0007', 'PROD0006', 250, 0.55000, 'ABI');
INSERT INTO public.proxoc VALUES ('OC0008', 'PROD0007', 80, 2.80000, 'ABI');
INSERT INTO public.proxoc VALUES ('OC0009', 'PROD0009', 180, 0.65000, 'ABI');
INSERT INTO public.proxoc VALUES ('OC0010', 'PROD0010', 150, 1.80000, 'ABI');
INSERT INTO public.proxoc VALUES ('OC0011', 'PROD0011', 100, 0.95000, 'ABI');
INSERT INTO public.proxoc VALUES ('OC0011', 'PROD0012', 120, 0.88000, 'ABI');
INSERT INTO public.proxoc VALUES ('OC0012', 'PROD0020', 140, 2.15000, 'ABI');
INSERT INTO public.proxoc VALUES ('OC0012', 'PROD0021', 150, 0.80000, 'ABI');


ALTER TABLE public.proxoc ENABLE TRIGGER ALL;

--

-- Data for Name: recepciones; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.recepciones DISABLE TRIGGER ALL;

INSERT INTO public.recepciones VALUES ('REC0001', 'OC0001', 'USR_BODEGA1', 'Recepción completa bodega central Quito', '2025-01-12 10:00:00', 1, 'ACT');
INSERT INTO public.recepciones VALUES ('REC0002', 'OC0002', 'USR_BODEGA1', 'Recepción completa azúcar Valdez', '2025-01-17 09:30:00', 1, 'ACT');
INSERT INTO public.recepciones VALUES ('REC0003', 'OC0003', 'USR_BODEGA1', 'Recepción leche UHT Vita', '2025-02-07 11:00:00', 1, 'ACT');
INSERT INTO public.recepciones VALUES ('REC0004', 'OC0004', 'USR_BODEGA1', 'Recepción panadería diaria', '2025-02-22 15:00:00', 1, 'ACT');
INSERT INTO public.recepciones VALUES ('REC0005', 'OC0005', 'USR_BODEGA1', 'Recepción cajas aceite Favorita', '2025-03-10 10:15:00', 1, 'ACT');
INSERT INTO public.recepciones VALUES ('REC0006', 'OC0006', 'USR_BODEGA2', 'Recepción lotes atún Real', '2025-03-24 14:45:00', 1, 'ACT');
INSERT INTO public.recepciones VALUES ('REC0007', 'OC0007', 'USR_BODEGA2', 'Recepción fideos Don Vittorio', '2025-04-13 08:30:00', 1, 'ACT');
INSERT INTO public.recepciones VALUES ('REC0008', 'OC0008', 'USR_BODEGA2', 'Recepción café molido Loja', '2025-04-27 16:00:00', 1, 'ACT');
INSERT INTO public.recepciones VALUES ('REC0009', 'OC0009', 'USR_BODEGA1', 'Recepción jabones Protex', '2025-05-11 09:00:00', 1, 'ACT');
INSERT INTO public.recepciones VALUES ('REC0010', 'OC0010', 'USR_BODEGA1', 'Recepción papel higiénico Familia', '2025-05-25 13:30:00', 1, 'ACT');
INSERT INTO public.recepciones VALUES ('REC0011', 'OC0011', 'USR_BODEGA2', 'Recepción avena y harina Riobamba', '2025-06-04 10:00:00', 2, 'ACT');
INSERT INTO public.recepciones VALUES ('REC0012', 'OC0012', 'USR_BODEGA2', 'Recepción productos limpieza Deja/Clorox', '2025-06-12 14:15:00', 2, 'ACT');


ALTER TABLE public.recepciones ENABLE TRIGGER ALL;

--

-- Data for Name: proxrec; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.proxrec DISABLE TRIGGER ALL;

INSERT INTO public.proxrec VALUES ('REC0001', 'PROD0001', 100, 100, 'ACT');
INSERT INTO public.proxrec VALUES ('REC0002', 'PROD0002', 200, 200, 'ACT');
INSERT INTO public.proxrec VALUES ('REC0003', 'PROD0004', 150, 150, 'ACT');
INSERT INTO public.proxrec VALUES ('REC0004', 'PROD0008', 500, 500, 'ACT');
INSERT INTO public.proxrec VALUES ('REC0005', 'PROD0003', 120, 120, 'ACT');
INSERT INTO public.proxrec VALUES ('REC0006', 'PROD0005', 300, 300, 'ACT');
INSERT INTO public.proxrec VALUES ('REC0007', 'PROD0006', 250, 250, 'ACT');
INSERT INTO public.proxrec VALUES ('REC0008', 'PROD0007', 80, 80, 'ACT');
INSERT INTO public.proxrec VALUES ('REC0009', 'PROD0009', 180, 180, 'ACT');
INSERT INTO public.proxrec VALUES ('REC0010', 'PROD0010', 150, 150, 'ACT');
INSERT INTO public.proxrec VALUES ('REC0011', 'PROD0011', 100, 100, 'ACT');
INSERT INTO public.proxrec VALUES ('REC0011', 'PROD0012', 120, 120, 'ACT');
INSERT INTO public.proxrec VALUES ('REC0012', 'PROD0020', 140, 140, 'ACT');
INSERT INTO public.proxrec VALUES ('REC0012', 'PROD0021', 150, 150, 'ACT');


ALTER TABLE public.proxrec ENABLE TRIGGER ALL;

--

-- -------------------
--       ventas
-- -------------------

-- Data for Name: facturas; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.facturas DISABLE TRIGGER ALL;

INSERT INTO public.facturas VALUES ('FAC0001', 'CLI0001', 'ASI00008', 'Factura venta mostrador Quito Norte', '2025-06-03 10:00:00', 31.00000, 0.00000, 'ACT', NULL);
INSERT INTO public.facturas VALUES ('FAC0002', 'CLI0002', 'ASI00010', 'Factura venta cliente Guayaquil', '2025-06-04 11:00:00', 25.00000, 0.00000, 'ACT', NULL);
INSERT INTO public.facturas VALUES ('FAC0003', 'CLI0003', NULL, 'Factura Comercial El Pichincha', '2025-06-05 12:00:00', 29.50000, 4.42500, 'ACT', NULL);
INSERT INTO public.facturas VALUES ('FAC0004', 'CLI0004', NULL, 'Factura venta Cuenca Centro', '2025-06-06 13:00:00', 26.00000, 0.00000, 'ACT', NULL);
INSERT INTO public.facturas VALUES ('FAC0005', 'CLI0005', NULL, 'Factura Distribuidora La Economía', '2025-06-07 14:00:00', 31.00000, 4.65000, 'ACT', NULL);
INSERT INTO public.facturas VALUES ('FAC0006', 'CLI0006', NULL, 'Factura venta Loja', '2025-06-08 15:00:00', 18.00000, 0.00000, 'ACT', NULL);
INSERT INTO public.facturas VALUES ('FAC0007', 'CLI0007', NULL, 'Factura Panadería El Trigal', '2025-06-09 16:00:00', 38.00000, 5.70000, 'ACT', NULL);
INSERT INTO public.facturas VALUES ('FAC0008', 'CLI0008', NULL, 'Factura venta Portoviejo', '2025-06-10 17:00:00', 20.00000, 0.00000, 'ACT', NULL);
INSERT INTO public.facturas VALUES ('FAC0009', 'CLI0009', NULL, 'Factura Supermercados del Austro', '2025-06-11 18:00:00', 20.00000, 3.00000, 'ACT', NULL);
INSERT INTO public.facturas VALUES ('FAC0010', 'CLI0010', NULL, 'Factura venta Manta', '2025-06-12 19:00:00', 26.00000, 3.90000, 'ACT', NULL);
INSERT INTO public.facturas VALUES ('FAC0011', 'CLI0011', 'ASI00014', 'Factura corporativa Corporación Favorita', '2025-06-18 10:30:00', 500.00000, 75.00000, 'ACT', NULL);
INSERT INTO public.facturas VALUES ('FAC0012', 'CLI0012', NULL, 'Factura mayorista Almacenes TIA', '2025-06-20 14:15:00', 345.00000, 31.50000, 'ACT', NULL);
INSERT INTO public.facturas VALUES ('FAC0013', 'CLI0013', NULL, 'Factura Minimarket Imbabura Express', '2025-06-22 11:45:00', 142.50000, 12.37500, 'ACT', NULL);
INSERT INTO public.facturas VALUES ('FAC0014', 'CLI0014', NULL, 'Factura Comisariato Tsáchila', '2025-06-25 16:20:00', 218.00000, 21.75000, 'ACT', NULL);
INSERT INTO public.facturas VALUES ('FAC0015', 'CLI0015', NULL, 'Factura Consumidor Final Caja 1', '2025-06-28 18:10:00', 44.50000, 3.67500, 'ACT', NULL);


ALTER TABLE public.facturas ENABLE TRIGGER ALL;

--

-- Data for Name: proxfac; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.proxfac DISABLE TRIGGER ALL;

INSERT INTO public.proxfac VALUES ('FAC0001', 'PROD0001', 10, 3.10000, 'ACT');
INSERT INTO public.proxfac VALUES ('FAC0002', 'PROD0002', 20, 1.25000, 'ACT');
INSERT INTO public.proxfac VALUES ('FAC0003', 'PROD0003', 10, 2.95000, 'ACT');
INSERT INTO public.proxfac VALUES ('FAC0004', 'PROD0004', 20, 1.30000, 'ACT');
INSERT INTO public.proxfac VALUES ('FAC0005', 'PROD0005', 20, 1.55000, 'ACT');
INSERT INTO public.proxfac VALUES ('FAC0006', 'PROD0006', 20, 0.90000, 'ACT');
INSERT INTO public.proxfac VALUES ('FAC0007', 'PROD0007', 10, 3.80000, 'ACT');
INSERT INTO public.proxfac VALUES ('FAC0008', 'PROD0008', 100, 0.20000, 'ACT');
INSERT INTO public.proxfac VALUES ('FAC0009', 'PROD0009', 20, 1.00000, 'ACT');
INSERT INTO public.proxfac VALUES ('FAC0010', 'PROD0010', 10, 2.60000, 'ACT');
INSERT INTO public.proxfac VALUES ('FAC0011', 'PROD0005', 200, 1.55000, 'ACT');
INSERT INTO public.proxfac VALUES ('FAC0011', 'PROD0007', 50, 3.80000, 'ACT');
INSERT INTO public.proxfac VALUES ('FAC0012', 'PROD0001', 50, 3.10000, 'ACT');
INSERT INTO public.proxfac VALUES ('FAC0012', 'PROD0020', 60, 3.15000, 'ACT');
INSERT INTO public.proxfac VALUES ('FAC0013', 'PROD0011', 40, 1.45000, 'ACT');
INSERT INTO public.proxfac VALUES ('FAC0013', 'PROD0023', 30, 2.85000, 'ACT');
INSERT INTO public.proxfac VALUES ('FAC0014', 'PROD0018', 60, 1.15000, 'ACT');
INSERT INTO public.proxfac VALUES ('FAC0014', 'PROD0024', 135, 1.10000, 'ACT');
INSERT INTO public.proxfac VALUES ('FAC0015', 'PROD0025', 26, 0.75000, 'ACT');
INSERT INTO public.proxfac VALUES ('FAC0015', 'PROD0016', 10, 2.50000, 'ACT');


ALTER TABLE public.proxfac ENABLE TRIGGER ALL;

--

-- Data for Name: entregas; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.entregas DISABLE TRIGGER ALL;

INSERT INTO public.entregas VALUES ('ENT0001', 'FAC0001', 'USR_LOGIST1', 'Despacho domicilio Quito Norte', '2025-06-03 15:00:00', 1, 'ACT');
INSERT INTO public.entregas VALUES ('ENT0002', 'FAC0002', 'USR_LOGIST1', 'Encomienda Servientrega Guayaquil', '2025-06-04 16:00:00', 1, 'ACT');
INSERT INTO public.entregas VALUES ('ENT0003', 'FAC0003', 'USR_LOGIST1', 'Despacho local Av. 10 de Agosto', '2025-06-05 16:30:00', 1, 'ACT');
INSERT INTO public.entregas VALUES ('ENT0004', 'FAC0004', 'USR_LOGIST2', 'Transporte interprovincial Cuenca', '2025-06-06 17:00:00', 1, 'ACT');
INSERT INTO public.entregas VALUES ('ENT0005', 'FAC0005', 'USR_LOGIST2', 'Carga pesada Guayaquil', '2025-06-07 17:30:00', 1, 'ACT');
INSERT INTO public.entregas VALUES ('ENT0006', 'FAC0006', 'USR_LOGIST1', 'Encomienda Loja', '2025-06-08 18:00:00', 1, 'ACT');
INSERT INTO public.entregas VALUES ('ENT0007', 'FAC0007', 'USR_LOGIST2', 'Entrega ruta Sierra Centro Ambato', '2025-06-09 18:30:00', 1, 'ACT');
INSERT INTO public.entregas VALUES ('ENT0008', 'FAC0008', 'USR_LOGIST1', 'Entrega ruta Costa Portoviejo', '2025-06-10 19:00:00', 1, 'ACT');
INSERT INTO public.entregas VALUES ('ENT0009', 'FAC0009', 'USR_LOGIST2', 'Despacho Austro Cuenca', '2025-06-11 19:30:00', 1, 'ACT');
INSERT INTO public.entregas VALUES ('ENT0010', 'FAC0010', 'USR_LOGIST1', 'Entrega Manta Puerto', '2025-06-12 20:00:00', 1, 'ACT');
INSERT INTO public.entregas VALUES ('ENT0011', 'FAC0011', 'USR_LOGIST2', 'Entrega CD Sangolquí Corp. Favorita', '2025-06-18 15:00:00', 2, 'ACT');
INSERT INTO public.entregas VALUES ('ENT0012', 'FAC0012', 'USR_LOGIST1', 'Despacho bodega TIA Guayaquil', '2025-06-21 09:30:00', 2, 'ACT');


ALTER TABLE public.entregas ENABLE TRIGGER ALL;

--

-- Data for Name: proxent; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.proxent DISABLE TRIGGER ALL;

INSERT INTO public.proxent VALUES ('ENT0001', 'PROD0001', 10, 10, 'ACT');
INSERT INTO public.proxent VALUES ('ENT0002', 'PROD0002', 20, 20, 'ACT');
INSERT INTO public.proxent VALUES ('ENT0003', 'PROD0003', 10, 10, 'ACT');
INSERT INTO public.proxent VALUES ('ENT0004', 'PROD0004', 20, 20, 'ACT');
INSERT INTO public.proxent VALUES ('ENT0005', 'PROD0005', 20, 20, 'ACT');
INSERT INTO public.proxent VALUES ('ENT0006', 'PROD0006', 20, 20, 'ACT');
INSERT INTO public.proxent VALUES ('ENT0007', 'PROD0007', 10, 10, 'ACT');
INSERT INTO public.proxent VALUES ('ENT0008', 'PROD0008', 100, 100, 'ACT');
INSERT INTO public.proxent VALUES ('ENT0009', 'PROD0009', 20, 20, 'ACT');
INSERT INTO public.proxent VALUES ('ENT0010', 'PROD0010', 10, 10, 'ACT');
INSERT INTO public.proxent VALUES ('ENT0011', 'PROD0005', 200, 200, 'ACT');
INSERT INTO public.proxent VALUES ('ENT0011', 'PROD0007', 50, 50, 'ACT');
INSERT INTO public.proxent VALUES ('ENT0012', 'PROD0001', 50, 50, 'ACT');
INSERT INTO public.proxent VALUES ('ENT0012', 'PROD0020', 60, 60, 'ACT');


ALTER TABLE public.proxent ENABLE TRIGGER ALL;

--

-- -------------------
--       contabilidad
-- -------------------

-- Data for Name: asientos; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.asientos DISABLE TRIGGER ALL;

INSERT INTO public.asientos VALUES ('ASI00001', 'USR_CONTAB1', 'Asiento de apertura ejercicio fiscal 2025', '2025-01-01 08:00:00', 65000.00000, 65000.00000, 'MAY');
INSERT INTO public.asientos VALUES ('ASI00002', 'USR_CONTAB1', 'Compra según orden OC0001 - Dist. La Economía', '2025-01-12 19:00:00', 253.00000, 253.00000, 'MAY');
INSERT INTO public.asientos VALUES ('ASI00003', 'USR_CONTAB1', 'Compra según orden OC0002 - Abarrotes Pacífico', '2025-01-17 19:00:00', 195.50000, 195.50000, 'MAY');
INSERT INTO public.asientos VALUES ('ASI00004', 'USR_CONTAB1', 'Compra según orden OC0003 - Lácteos San Gabriel', '2025-02-07 19:00:00', 135.00000, 135.00000, 'MAY');
INSERT INTO public.asientos VALUES ('ASI00005', 'USR_CONTAB1', 'Compra según orden OC0004 - Panificadora El Trigal', '2025-02-22 19:00:00', 60.00000, 60.00000, 'MAY');
INSERT INTO public.asientos VALUES ('ASI00006', 'USR_CONTAB1', 'Compra según orden OC0005 - Comercial El Ahorro', '2025-03-10 19:00:00', 289.80000, 289.80000, 'MAY');
INSERT INTO public.asientos VALUES ('ASI00007', 'USR_CONTAB2', 'Pago Rol de Pagos Mensual Mayo 2025 (15 emp.)', '2025-05-31 19:00:00', 17850.00000, 17850.00000, 'MAY');
INSERT INTO public.asientos VALUES ('ASI00008', 'USR_CONTAB2', 'Venta según factura FAC0001 - María Guamán', '2025-06-03 19:00:00', 35.65000, 35.65000, 'MAY');
INSERT INTO public.asientos VALUES ('ASI00009', 'USR_CONTAB2', 'Costo de venta entrega ENT0001 - Factura FAC0001', '2025-06-03 20:00:00', 22.00000, 22.00000, 'MAY');
INSERT INTO public.asientos VALUES ('ASI00010', 'USR_CONTAB2', 'Venta según factura FAC0002 - Luis Andrade', '2025-06-04 19:00:00', 28.75000, 28.75000, 'MAY');
INSERT INTO public.asientos VALUES ('ASI00011', 'USR_CONTAB2', 'Costo de venta entrega ENT0002 - Factura FAC0002', '2025-06-04 20:00:00', 17.00000, 17.00000, 'MAY');
INSERT INTO public.asientos VALUES ('ASI00012', 'USR_CONTAB1', 'Ajuste de inventario AJU0001 - Sobrante conteo', '2025-06-15 19:00:00', 11.00000, 11.00000, 'MAY');
INSERT INTO public.asientos VALUES ('ASI00013', 'USR_CONTAB1', 'Ajuste de inventario AJU0002 - Merma producto', '2025-06-16 19:00:00', 2.55000, 2.55000, 'MAY');
INSERT INTO public.asientos VALUES ('ASI00014', 'USR_CONTAB2', 'Venta corporativa FAC0011 - Supermaxi / Corp.', '2025-06-18 17:30:00', 575.00000, 575.00000, 'MAY');
INSERT INTO public.asientos VALUES ('ASI00015', 'USR_CONTAB2', 'Pago Rol de Pagos Mensual Junio 2025 (15 emp.)', '2025-06-30 19:00:00', 17920.00000, 17920.00000, 'MAY');


ALTER TABLE public.asientos ENABLE TRIGGER ALL;

--

-- Data for Name: ctaxasi; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.ctaxasi DISABLE TRIGGER ALL;

INSERT INTO public.ctaxasi VALUES ('ASI00001', 1, '1.01.01.01', 5000.00000, 0.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00001', 2, '1.01.01.02', 45000.00000, 0.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00001', 3, '1.01.03.01', 15000.00000, 0.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00001', 4, '3.01.01', 0.00000, 65000.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00002', 1, '1.01.03.01', 220.00000, 0.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00002', 2, '1.01.05.01', 33.00000, 0.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00002', 3, '2.01.03.01', 0.00000, 253.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00003', 1, '1.01.03.01', 170.00000, 0.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00003', 2, '1.01.05.01', 25.50000, 0.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00003', 3, '2.01.03.01', 0.00000, 195.50000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00004', 1, '1.01.03.01', 135.00000, 0.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00004', 2, '2.01.03.01', 0.00000, 135.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00005', 1, '1.01.03.01', 60.00000, 0.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00005', 2, '2.01.03.01', 0.00000, 60.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00006', 1, '1.01.03.01', 252.00000, 0.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00006', 2, '1.01.05.01', 37.80000, 0.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00006', 3, '2.01.03.01', 0.00000, 289.80000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00007', 1, '5.02.01', 17050.00000, 0.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00007', 2, '5.02.02', 800.00000, 0.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00007', 3, '2.01.07.02', 0.00000, 1611.22500, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00007', 4, '1.01.01.02', 0.00000, 16238.77500, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00008', 1, '1.01.01.01', 35.65000, 0.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00008', 2, '4.01.01', 0.00000, 31.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00008', 3, '2.01.07.01', 0.00000, 4.65000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00009', 1, '5.01.01', 22.00000, 0.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00009', 2, '1.01.03.01', 0.00000, 22.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00010', 1, '1.01.01.01', 28.75000, 0.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00010', 2, '4.01.01', 0.00000, 25.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00010', 3, '2.01.07.01', 0.00000, 3.75000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00011', 1, '5.01.01', 17.00000, 0.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00011', 2, '1.01.03.01', 0.00000, 17.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00012', 1, '1.01.03.01', 11.00000, 0.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00012', 2, '5.02.03', 0.00000, 11.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00013', 1, '5.02.03', 2.55000, 0.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00013', 2, '1.01.03.01', 0.00000, 2.55000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00014', 1, '1.01.02.01', 575.00000, 0.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00014', 2, '4.01.01', 0.00000, 500.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00014', 3, '2.01.07.01', 0.00000, 75.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00015', 1, '5.02.01', 17050.00000, 0.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00015', 2, '5.02.02', 870.00000, 0.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00015', 3, '2.01.07.02', 0.00000, 1611.22500, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00015', 4, '1.01.01.02', 0.00000, 16308.77500, 'ACT');


ALTER TABLE public.ctaxasi ENABLE TRIGGER ALL;

--

-- Data for Name: saldos_cuenta; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.saldos_cuenta DISABLE TRIGGER ALL;

INSERT INTO public.saldos_cuenta VALUES ('1.01.01.01', 2025, 0, 5000.00000, 0.00000);
INSERT INTO public.saldos_cuenta VALUES ('1.01.01.02', 2025, 0, 45000.00000, 0.00000);
INSERT INTO public.saldos_cuenta VALUES ('1.01.03.01', 2025, 0, 15000.00000, 0.00000);
INSERT INTO public.saldos_cuenta VALUES ('3.01.01', 2025, 0, 0.00000, 65000.00000);


ALTER TABLE public.saldos_cuenta ENABLE TRIGGER ALL;

--

-- -------------------
--       nomina
-- -------------------

-- Data for Name: pagos; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.pagos DISABLE TRIGGER ALL;

INSERT INTO public.pagos VALUES ('ROL202505', 'ASI00007', 'Rol de Pagos General - Mayo 2025', '2025-05-01', '2025-05-31', 'CER');
INSERT INTO public.pagos VALUES ('ROL202506', 'ASI00015', 'Rol de Pagos General - Junio 2025', '2025-06-01', '2025-06-30', 'CER');


ALTER TABLE public.pagos ENABLE TRIGGER ALL;

--

-- Data for Name: pagxemp; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.pagxemp DISABLE TRIGGER ALL;

INSERT INTO public.pagxemp VALUES ('ROL202505', 'EMP0001', 2500.00000, 50.00000, 236.25000, 2313.75000, 'ACT');
INSERT INTO public.pagxemp VALUES ('ROL202505', 'EMP0002', 1800.00000, 50.00000, 170.10000, 1679.90000, 'ACT');
INSERT INTO public.pagxemp VALUES ('ROL202505', 'EMP0003', 1500.00000, 50.00000, 141.75000, 1408.25000, 'ACT');
INSERT INTO public.pagxemp VALUES ('ROL202505', 'EMP0004', 1400.00000, 50.00000, 132.30000, 1317.70000, 'ACT');
INSERT INTO public.pagxemp VALUES ('ROL202505', 'EMP0005', 1200.00000, 50.00000, 113.40000, 1136.60000, 'ACT');
INSERT INTO public.pagxemp VALUES ('ROL202505', 'EMP0006', 900.00000, 50.00000, 85.05000, 864.95000, 'ACT');
INSERT INTO public.pagxemp VALUES ('ROL202505', 'EMP0007', 1100.00000, 50.00000, 103.95000, 1046.05000, 'ACT');
INSERT INTO public.pagxemp VALUES ('ROL202505', 'EMP0008', 850.00000, 50.00000, 80.32500, 819.67500, 'ACT');
INSERT INTO public.pagxemp VALUES ('ROL202505', 'EMP0009', 800.00000, 50.00000, 75.60000, 774.40000, 'ACT');
INSERT INTO public.pagxemp VALUES ('ROL202505', 'EMP0010', 600.00000, 50.00000, 56.70000, 593.30000, 'ACT');
INSERT INTO public.pagxemp VALUES ('ROL202505', 'EMP0011', 750.00000, 50.00000, 70.87500, 729.12500, 'ACT');
INSERT INTO public.pagxemp VALUES ('ROL202505', 'EMP0012', 1350.00000, 50.00000, 127.57500, 1272.42500, 'ACT');
INSERT INTO public.pagxemp VALUES ('ROL202505', 'EMP0013', 800.00000, 50.00000, 75.60000, 774.40000, 'ACT');
INSERT INTO public.pagxemp VALUES ('ROL202505', 'EMP0014', 850.00000, 50.00000, 80.32500, 819.67500, 'ACT');
INSERT INTO public.pagxemp VALUES ('ROL202505', 'EMP0015', 850.00000, 50.00000, 80.32500, 819.67500, 'ACT');
INSERT INTO public.pagxemp VALUES ('ROL202506', 'EMP0001', 2500.00000, 58.00000, 236.25000, 2321.75000, 'ACT');
INSERT INTO public.pagxemp VALUES ('ROL202506', 'EMP0002', 1800.00000, 58.00000, 170.10000, 1687.90000, 'ACT');
INSERT INTO public.pagxemp VALUES ('ROL202506', 'EMP0003', 1500.00000, 58.00000, 141.75000, 1416.25000, 'ACT');
INSERT INTO public.pagxemp VALUES ('ROL202506', 'EMP0004', 1400.00000, 58.00000, 132.30000, 1325.70000, 'ACT');
INSERT INTO public.pagxemp VALUES ('ROL202506', 'EMP0005', 1200.00000, 58.00000, 113.40000, 1144.60000, 'ACT');
INSERT INTO public.pagxemp VALUES ('ROL202506', 'EMP0006', 900.00000, 58.00000, 85.05000, 872.95000, 'ACT');
INSERT INTO public.pagxemp VALUES ('ROL202506', 'EMP0007', 1100.00000, 58.00000, 103.95000, 1054.05000, 'ACT');
INSERT INTO public.pagxemp VALUES ('ROL202506', 'EMP0008', 850.00000, 58.00000, 80.32500, 827.67500, 'ACT');
INSERT INTO public.pagxemp VALUES ('ROL202506', 'EMP0009', 800.00000, 58.00000, 75.60000, 782.40000, 'ACT');
INSERT INTO public.pagxemp VALUES ('ROL202506', 'EMP0010', 600.00000, 58.00000, 56.70000, 601.30000, 'ACT');
INSERT INTO public.pagxemp VALUES ('ROL202506', 'EMP0011', 750.00000, 58.00000, 70.87500, 737.12500, 'ACT');
INSERT INTO public.pagxemp VALUES ('ROL202506', 'EMP0012', 1350.00000, 58.00000, 127.57500, 1280.42500, 'ACT');
INSERT INTO public.pagxemp VALUES ('ROL202506', 'EMP0013', 800.00000, 58.00000, 75.60000, 782.40000, 'ACT');
INSERT INTO public.pagxemp VALUES ('ROL202506', 'EMP0014', 850.00000, 58.00000, 80.32500, 827.67500, 'ACT');
INSERT INTO public.pagxemp VALUES ('ROL202506', 'EMP0015', 850.00000, 58.00000, 80.32500, 827.67500, 'ACT');


ALTER TABLE public.pagxemp ENABLE TRIGGER ALL;

--

-- Data for Name: bonificaciones; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.bonificaciones DISABLE TRIGGER ALL;

INSERT INTO public.bonificaciones VALUES ('BON001', '5.02.02', 'Horas Suplementarias (50%)', 'FIJO', 80.00000, 'ACT');
INSERT INTO public.bonificaciones VALUES ('BON002', '5.02.02', 'Horas Extraordinarias (100%)', 'FIJO', 120.00000, 'ACT');
INSERT INTO public.bonificaciones VALUES ('BON003', '5.02.02', 'Bono por Cumplimiento de Metas', 'FIJO', 150.00000, 'ACT');
INSERT INTO public.bonificaciones VALUES ('BON004', '5.02.02', 'Subsidio de Alimentación y Transporte', 'FIJO', 50.00000, 'ACT');
INSERT INTO public.bonificaciones VALUES ('BON005', '5.02.02', 'Fondos de Reserva Mensualizado (8.33%)', 'PORC', 8.33000, 'ACT');


ALTER TABLE public.bonificaciones ENABLE TRIGGER ALL;

--

-- Data for Name: descuentos; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.descuentos DISABLE TRIGGER ALL;

INSERT INTO public.descuentos VALUES ('DES001', '2.01.07.02', 'Aporte Personal IESS (9.45%)', 'PORC', 9.45000, 'ACT');
INSERT INTO public.descuentos VALUES ('DES002', '2.01.07.03', 'Anticipo Quincenal de Sueldo', 'FIJO', 200.00000, 'ACT');
INSERT INTO public.descuentos VALUES ('DES003', '2.01.07.02', 'Préstamo Quirografario BIESS', 'FIJO', 115.50000, 'ACT');
INSERT INTO public.descuentos VALUES ('DES004', '2.01.07.03', 'Multa por Atrasos Injustificados', 'FIJO', 15.00000, 'ACT');
INSERT INTO public.descuentos VALUES ('DES005', '2.01.07.03', 'Seguro Médico Privado Colectivo', 'FIJO', 25.00000, 'ACT');


ALTER TABLE public.descuentos ENABLE TRIGGER ALL;

--

-- Data for Name: bonxempxpag; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.bonxempxpag DISABLE TRIGGER ALL;

INSERT INTO public.bonxempxpag VALUES ('ROL202505', 'EMP0001', 'BON004', '2025-05-31', 50.00000, 'ACT');
INSERT INTO public.bonxempxpag VALUES ('ROL202505', 'EMP0002', 'BON004', '2025-05-31', 50.00000, 'ACT');
INSERT INTO public.bonxempxpag VALUES ('ROL202505', 'EMP0003', 'BON004', '2025-05-31', 50.00000, 'ACT');
INSERT INTO public.bonxempxpag VALUES ('ROL202505', 'EMP0004', 'BON004', '2025-05-31', 50.00000, 'ACT');
INSERT INTO public.bonxempxpag VALUES ('ROL202505', 'EMP0005', 'BON004', '2025-05-31', 50.00000, 'ACT');
INSERT INTO public.bonxempxpag VALUES ('ROL202505', 'EMP0006', 'BON004', '2025-05-31', 50.00000, 'ACT');
INSERT INTO public.bonxempxpag VALUES ('ROL202505', 'EMP0007', 'BON004', '2025-05-31', 50.00000, 'ACT');
INSERT INTO public.bonxempxpag VALUES ('ROL202505', 'EMP0008', 'BON004', '2025-05-31', 50.00000, 'ACT');
INSERT INTO public.bonxempxpag VALUES ('ROL202505', 'EMP0009', 'BON004', '2025-05-31', 50.00000, 'ACT');
INSERT INTO public.bonxempxpag VALUES ('ROL202505', 'EMP0010', 'BON004', '2025-05-31', 50.00000, 'ACT');
INSERT INTO public.bonxempxpag VALUES ('ROL202505', 'EMP0011', 'BON004', '2025-05-31', 50.00000, 'ACT');
INSERT INTO public.bonxempxpag VALUES ('ROL202505', 'EMP0012', 'BON004', '2025-05-31', 50.00000, 'ACT');
INSERT INTO public.bonxempxpag VALUES ('ROL202505', 'EMP0013', 'BON004', '2025-05-31', 50.00000, 'ACT');
INSERT INTO public.bonxempxpag VALUES ('ROL202505', 'EMP0014', 'BON004', '2025-05-31', 50.00000, 'ACT');
INSERT INTO public.bonxempxpag VALUES ('ROL202505', 'EMP0015', 'BON004', '2025-05-31', 50.00000, 'ACT');
INSERT INTO public.bonxempxpag VALUES ('ROL202506', 'EMP0001', 'BON004', '2025-06-30', 58.00000, 'ACT');
INSERT INTO public.bonxempxpag VALUES ('ROL202506', 'EMP0002', 'BON004', '2025-06-30', 58.00000, 'ACT');
INSERT INTO public.bonxempxpag VALUES ('ROL202506', 'EMP0003', 'BON004', '2025-06-30', 58.00000, 'ACT');
INSERT INTO public.bonxempxpag VALUES ('ROL202506', 'EMP0004', 'BON004', '2025-06-30', 58.00000, 'ACT');
INSERT INTO public.bonxempxpag VALUES ('ROL202506', 'EMP0005', 'BON004', '2025-06-30', 58.00000, 'ACT');
INSERT INTO public.bonxempxpag VALUES ('ROL202506', 'EMP0006', 'BON004', '2025-06-30', 58.00000, 'ACT');
INSERT INTO public.bonxempxpag VALUES ('ROL202506', 'EMP0007', 'BON004', '2025-06-30', 58.00000, 'ACT');
INSERT INTO public.bonxempxpag VALUES ('ROL202506', 'EMP0008', 'BON004', '2025-06-30', 58.00000, 'ACT');
INSERT INTO public.bonxempxpag VALUES ('ROL202506', 'EMP0009', 'BON004', '2025-06-30', 58.00000, 'ACT');
INSERT INTO public.bonxempxpag VALUES ('ROL202506', 'EMP0010', 'BON004', '2025-06-30', 58.00000, 'ACT');
INSERT INTO public.bonxempxpag VALUES ('ROL202506', 'EMP0011', 'BON004', '2025-06-30', 58.00000, 'ACT');
INSERT INTO public.bonxempxpag VALUES ('ROL202506', 'EMP0012', 'BON004', '2025-06-30', 58.00000, 'ACT');
INSERT INTO public.bonxempxpag VALUES ('ROL202506', 'EMP0013', 'BON004', '2025-06-30', 58.00000, 'ACT');
INSERT INTO public.bonxempxpag VALUES ('ROL202506', 'EMP0014', 'BON004', '2025-06-30', 58.00000, 'ACT');
INSERT INTO public.bonxempxpag VALUES ('ROL202506', 'EMP0015', 'BON004', '2025-06-30', 58.00000, 'ACT');


ALTER TABLE public.bonxempxpag ENABLE TRIGGER ALL;

--

-- Data for Name: desxempxpag; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.desxempxpag DISABLE TRIGGER ALL;

INSERT INTO public.desxempxpag VALUES ('ROL202505', 'EMP0001', 'DES001', '2025-05-31', 236.25000, 'ACT');
INSERT INTO public.desxempxpag VALUES ('ROL202505', 'EMP0002', 'DES001', '2025-05-31', 170.10000, 'ACT');
INSERT INTO public.desxempxpag VALUES ('ROL202505', 'EMP0003', 'DES001', '2025-05-31', 141.75000, 'ACT');
INSERT INTO public.desxempxpag VALUES ('ROL202505', 'EMP0004', 'DES001', '2025-05-31', 132.30000, 'ACT');
INSERT INTO public.desxempxpag VALUES ('ROL202505', 'EMP0005', 'DES001', '2025-05-31', 113.40000, 'ACT');
INSERT INTO public.desxempxpag VALUES ('ROL202505', 'EMP0006', 'DES001', '2025-05-31', 85.05000, 'ACT');
INSERT INTO public.desxempxpag VALUES ('ROL202505', 'EMP0007', 'DES001', '2025-05-31', 103.95000, 'ACT');
INSERT INTO public.desxempxpag VALUES ('ROL202505', 'EMP0008', 'DES001', '2025-05-31', 80.32500, 'ACT');
INSERT INTO public.desxempxpag VALUES ('ROL202505', 'EMP0009', 'DES001', '2025-05-31', 75.60000, 'ACT');
INSERT INTO public.desxempxpag VALUES ('ROL202505', 'EMP0010', 'DES001', '2025-05-31', 56.70000, 'ACT');
INSERT INTO public.desxempxpag VALUES ('ROL202505', 'EMP0011', 'DES001', '2025-05-31', 70.87500, 'ACT');
INSERT INTO public.desxempxpag VALUES ('ROL202505', 'EMP0012', 'DES001', '2025-05-31', 127.57500, 'ACT');
INSERT INTO public.desxempxpag VALUES ('ROL202505', 'EMP0013', 'DES001', '2025-05-31', 75.60000, 'ACT');
INSERT INTO public.desxempxpag VALUES ('ROL202505', 'EMP0014', 'DES001', '2025-05-31', 80.32500, 'ACT');
INSERT INTO public.desxempxpag VALUES ('ROL202505', 'EMP0015', 'DES001', '2025-05-31', 80.32500, 'ACT');
INSERT INTO public.desxempxpag VALUES ('ROL202506', 'EMP0001', 'DES001', '2025-06-30', 236.25000, 'ACT');
INSERT INTO public.desxempxpag VALUES ('ROL202506', 'EMP0002', 'DES001', '2025-06-30', 170.10000, 'ACT');
INSERT INTO public.desxempxpag VALUES ('ROL202506', 'EMP0003', 'DES001', '2025-06-30', 141.75000, 'ACT');
INSERT INTO public.desxempxpag VALUES ('ROL202506', 'EMP0004', 'DES001', '2025-06-30', 132.30000, 'ACT');
INSERT INTO public.desxempxpag VALUES ('ROL202506', 'EMP0005', 'DES001', '2025-06-30', 113.40000, 'ACT');
INSERT INTO public.desxempxpag VALUES ('ROL202506', 'EMP0006', 'DES001', '2025-06-30', 85.05000, 'ACT');
INSERT INTO public.desxempxpag VALUES ('ROL202506', 'EMP0007', 'DES001', '2025-06-30', 103.95000, 'ACT');
INSERT INTO public.desxempxpag VALUES ('ROL202506', 'EMP0008', 'DES001', '2025-06-30', 80.32500, 'ACT');
INSERT INTO public.desxempxpag VALUES ('ROL202506', 'EMP0009', 'DES001', '2025-06-30', 75.60000, 'ACT');
INSERT INTO public.desxempxpag VALUES ('ROL202506', 'EMP0010', 'DES001', '2025-06-30', 56.70000, 'ACT');
INSERT INTO public.desxempxpag VALUES ('ROL202506', 'EMP0011', 'DES001', '2025-06-30', 70.87500, 'ACT');
INSERT INTO public.desxempxpag VALUES ('ROL202506', 'EMP0012', 'DES001', '2025-06-30', 127.57500, 'ACT');
INSERT INTO public.desxempxpag VALUES ('ROL202506', 'EMP0013', 'DES001', '2025-06-30', 75.60000, 'ACT');
INSERT INTO public.desxempxpag VALUES ('ROL202506', 'EMP0014', 'DES001', '2025-06-30', 80.32500, 'ACT');
INSERT INTO public.desxempxpag VALUES ('ROL202506', 'EMP0015', 'DES001', '2025-06-30', 80.32500, 'ACT');


ALTER TABLE public.desxempxpag ENABLE TRIGGER ALL;

--

-- -------------------
--       auditoria
-- -------------------

-- Data for Name: logs; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.logs DISABLE TRIGGER ALL;

INSERT INTO public.logs VALUES ('LOG000001', '2026-11-29 08:15:00', 'admin', 'INSERT', 'productos', 'Producto PROD000001 creado');
INSERT INTO public.logs VALUES ('LOG000002', '2026-11-29 09:20:00', 'admin', 'UPDATE', 'productos', 'Precio actualizado para PROD000002');
INSERT INTO public.logs VALUES ('LOG000003', '2026-11-29 10:05:00', 'sistema', 'DELETE', 'facturas', 'Factura FAC000001 anulada por error');
INSERT INTO public.logs VALUES ('LOG000004', '2026-11-29 11:30:00', 'admin', 'APROBAR', 'compras', 'Compra OC000001 aprobada');
INSERT INTO public.logs VALUES ('LOG000005', '2026-11-29 12:45:00', 'admin', 'ANULAR', 'facturas', 'Factura FAC000002 anulada');
INSERT INTO public.logs VALUES ('LOG000006', '2026-11-30 08:10:00', 'sistema', 'INSERT', 'cuentas', 'Cuenta CTA000001 creada');
INSERT INTO public.logs VALUES ('LOG000007', '2026-11-30 09:00:00', 'admin', 'UPDATE', 'cuentas', 'Descripcion de cuenta actualizada');
INSERT INTO public.logs VALUES ('LOG000008', '2026-11-30 09:45:00', 'admin', 'DELETE', 'productos', 'Producto PROD000003 eliminado');


ALTER TABLE public.logs ENABLE TRIGGER ALL;

--

-- Fin de datos
