-- Autor: Camilo Torres
-- 02_datos.sql - Datos (mielectronica - versión nueva)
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
INSERT INTO public.ciudades VALUES ('MNT', 'Manta');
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
INSERT INTO public.ciudades VALUES ('QUE', 'Quevedo');
INSERT INTO public.ciudades VALUES ('MIL', 'Milagro');
INSERT INTO public.ciudades VALUES ('DUR', 'Durán');
INSERT INTO public.ciudades VALUES ('BAB', 'Babahoyo');
INSERT INTO public.ciudades VALUES ('OTV', 'Otavalo');
INSERT INTO public.ciudades VALUES ('LAG', 'Lago Agrio');
INSERT INTO public.ciudades VALUES ('TEN', 'Tena');
INSERT INTO public.ciudades VALUES ('PUY', 'Puyo');
INSERT INTO public.ciudades VALUES ('ZAM', 'Zamora');
INSERT INTO public.ciudades VALUES ('GUA', 'Guaranda');


ALTER TABLE public.ciudades ENABLE TRIGGER ALL;

--

-- Data for Name: unidades_medidas; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.unidades_medidas DISABLE TRIGGER ALL;

INSERT INTO public.unidades_medidas VALUES ('UND', 'Unidad');
INSERT INTO public.unidades_medidas VALUES ('CAJ', 'Caja');
INSERT INTO public.unidades_medidas VALUES ('PAQ', 'Paquete');
INSERT INTO public.unidades_medidas VALUES ('PAR', 'Par');
INSERT INTO public.unidades_medidas VALUES ('KIT', 'Kit');
INSERT INTO public.unidades_medidas VALUES ('ROL', 'Rollo');
INSERT INTO public.unidades_medidas VALUES ('MTR', 'Metro');
INSERT INTO public.unidades_medidas VALUES ('BLT', 'Blíster');
INSERT INTO public.unidades_medidas VALUES ('BOL', 'Bolsa');
INSERT INTO public.unidades_medidas VALUES ('DIS', 'Display');
INSERT INTO public.unidades_medidas VALUES ('TUB', 'Tubo');
INSERT INTO public.unidades_medidas VALUES ('PZA', 'Pieza');
INSERT INTO public.unidades_medidas VALUES ('JGO', 'Juego');
INSERT INTO public.unidades_medidas VALUES ('MOD', 'Módulo');
INSERT INTO public.unidades_medidas VALUES ('TAR', 'Tarjeta');
INSERT INTO public.unidades_medidas VALUES ('CJ2', 'Caja pequeña');
INSERT INTO public.unidades_medidas VALUES ('SOB', 'Sobre');
INSERT INTO public.unidades_medidas VALUES ('BOT', 'Botella');
INSERT INTO public.unidades_medidas VALUES ('BAN', 'Bandeja');
INSERT INTO public.unidades_medidas VALUES ('RES', 'Resma');
INSERT INTO public.unidades_medidas VALUES ('SET', 'Set');
INSERT INTO public.unidades_medidas VALUES ('BOB', 'Bobina');
INSERT INTO public.unidades_medidas VALUES ('FRA', 'Frasco');
INSERT INTO public.unidades_medidas VALUES ('LTA', 'Lata');
INSERT INTO public.unidades_medidas VALUES ('CNR', 'Canastilla');


ALTER TABLE public.unidades_medidas ENABLE TRIGGER ALL;

--

-- Data for Name: bodegas; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.bodegas DISABLE TRIGGER ALL;

INSERT INTO public.bodegas VALUES ('BOD000001', 'Bodega Central Quito', 'Av. Galo Plaza Lasso N52-10, Quito', 'ACT');
INSERT INTO public.bodegas VALUES ('BOD000002', 'Bodega Sur Quito', 'Av. Maldonado S28-50, Quito', 'ACT');
INSERT INTO public.bodegas VALUES ('BOD000003', 'Bodega Guayaquil', 'Av. Carlos Julio Arosemena, Guayaquil', 'ACT');
INSERT INTO public.bodegas VALUES ('BOD000004', 'Bodega Cuenca', 'Av. España 1200, Cuenca', 'ACT');
INSERT INTO public.bodegas VALUES ('BOD000005', 'Bodega Manta', 'Av. 4 de Noviembre 300, Manta', 'ACT');
INSERT INTO public.bodegas VALUES ('BOD000006', 'Bodega Ambato', 'Av. Bolivariana 500, Ambato', 'ACT');
INSERT INTO public.bodegas VALUES ('BOD000007', 'Bodega Loja', 'Av. Cuxibamba 200, Loja', 'ACT');
INSERT INTO public.bodegas VALUES ('BOD000008', 'Bodega Santo Domingo', 'Av. Abraham Calazacón 100, Santo Domingo', 'ACT');
INSERT INTO public.bodegas VALUES ('BOD000009', 'Bodega Machala', 'Av. 25 de Junio 900, Machala', 'ACT');
INSERT INTO public.bodegas VALUES ('BOD000010', 'Bodega Ibarra', 'Av. Atahualpa 150, Ibarra', 'ACT');
INSERT INTO public.bodegas VALUES ('BOD000011', 'Bodega Portoviejo', 'Av. Manabí 400, Portoviejo', 'ACT');
INSERT INTO public.bodegas VALUES ('BOD000012', 'Bodega Riobamba', 'Av. Daniel León Borja 50, Riobamba', 'ACT');
INSERT INTO public.bodegas VALUES ('BOD000013', 'Bodega Esmeraldas', 'Av. Libertad 200, Esmeraldas', 'ACT');
INSERT INTO public.bodegas VALUES ('BOD000014', 'Bodega Latacunga', 'Av. Unidad Nacional 80, Latacunga', 'ACT');
INSERT INTO public.bodegas VALUES ('BOD000015', 'Bodega Quevedo', 'Av. Walter Andrade 300, Quevedo', 'ACT');
INSERT INTO public.bodegas VALUES ('BOD000016', 'Bodega Milagro', 'Av. García Moreno 120, Milagro', 'ACT');
INSERT INTO public.bodegas VALUES ('BOD000017', 'Bodega Durán', 'Av. Nicolás Lapentti 45, Durán', 'ACT');
INSERT INTO public.bodegas VALUES ('BOD000018', 'Bodega Babahoyo', 'Av. 27 de Mayo 60, Babahoyo', 'ACT');
INSERT INTO public.bodegas VALUES ('BOD000019', 'Bodega Otavalo', 'Av. Teodoro Gómez 30, Otavalo', 'ACT');
INSERT INTO public.bodegas VALUES ('BOD000020', 'Bodega Salinas', 'Av. Malecón 10, Salinas', 'ACT');


ALTER TABLE public.bodegas ENABLE TRIGGER ALL;

--

-- Data for Name: bancos; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.bancos DISABLE TRIGGER ALL;

INSERT INTO public.bancos VALUES ('BAN0001', 'Banco Pichincha', 'ACT');
INSERT INTO public.bancos VALUES ('BAN0002', 'Banco Guayaquil', 'ACT');
INSERT INTO public.bancos VALUES ('BAN0003', 'Banco del Pacífico', 'ACT');
INSERT INTO public.bancos VALUES ('BAN0004', 'Produbanco', 'ACT');
INSERT INTO public.bancos VALUES ('BAN0005', 'Banco Bolivariano', 'ACT');
INSERT INTO public.bancos VALUES ('BAN0006', 'Banco Internacional', 'ACT');
INSERT INTO public.bancos VALUES ('BAN0007', 'Banco Austro', 'ACT');
INSERT INTO public.bancos VALUES ('BAN0008', 'Banco de Loja', 'ACT');
INSERT INTO public.bancos VALUES ('BAN0009', 'Banco Solidario', 'ACT');
INSERT INTO public.bancos VALUES ('BAN0010', 'Banco General Rumiñahui', 'ACT');
INSERT INTO public.bancos VALUES ('BAN0011', 'Cooperativa JEP', 'ACT');
INSERT INTO public.bancos VALUES ('BAN0012', 'Cooperativa Policía Nacional', 'ACT');
INSERT INTO public.bancos VALUES ('BAN0013', 'Cooperativa Alianza del Valle', 'ACT');
INSERT INTO public.bancos VALUES ('BAN0014', 'Banco ProCredit', 'ACT');
INSERT INTO public.bancos VALUES ('BAN0015', 'Banco Amazonas', 'ACT');
INSERT INTO public.bancos VALUES ('BAN0016', 'Banco del Litoral', 'ACT');
INSERT INTO public.bancos VALUES ('BAN0017', 'Diners Club Ecuador', 'ACT');
INSERT INTO public.bancos VALUES ('BAN0018', 'Banco D-MIRO', 'ACT');
INSERT INTO public.bancos VALUES ('BAN0019', 'Banco Capital', 'ACT');
INSERT INTO public.bancos VALUES ('BAN0020', 'Banco Finca', 'ACT');

ALTER TABLE public.bancos ENABLE TRIGGER ALL;

--

-- Data for Name: formas_pago; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.formas_pago DISABLE TRIGGER ALL;

INSERT INTO public.formas_pago VALUES ('FP0001', 'Efectivo', 'ACT');
INSERT INTO public.formas_pago VALUES ('FP0002', 'Transferencia bancaria', 'ACT');
INSERT INTO public.formas_pago VALUES ('FP0003', 'Tarjeta de débito', 'ACT');
INSERT INTO public.formas_pago VALUES ('FP0004', 'Tarjeta de crédito', 'ACT');
INSERT INTO public.formas_pago VALUES ('FP0005', 'Crédito 30 días', 'ACT');
INSERT INTO public.formas_pago VALUES ('FP0006', 'Crédito 15 días', 'ACT');
INSERT INTO public.formas_pago VALUES ('FP0007', 'Crédito 45 días', 'ACT');
INSERT INTO public.formas_pago VALUES ('FP0008', 'Crédito 60 días', 'ACT');
INSERT INTO public.formas_pago VALUES ('FP0009', 'Pago con PayPhone', 'ACT');
INSERT INTO public.formas_pago VALUES ('FP0010', 'Pago con Deuna', 'ACT');
INSERT INTO public.formas_pago VALUES ('FP0011', 'Cheque', 'ACT');
INSERT INTO public.formas_pago VALUES ('FP0012', 'Depósito bancario', 'ACT');
INSERT INTO public.formas_pago VALUES ('FP0013', 'Contraentrega', 'ACT');
INSERT INTO public.formas_pago VALUES ('FP0014', 'Retención en factura', 'ACT');
INSERT INTO public.formas_pago VALUES ('FP0015', 'Nota de crédito', 'ACT');
INSERT INTO public.formas_pago VALUES ('FP0016', 'Crédito interno', 'ACT');
INSERT INTO public.formas_pago VALUES ('FP0017', 'Pago mixto', 'ACT');
INSERT INTO public.formas_pago VALUES ('FP0018', 'Tarjeta corporativa', 'ACT');
INSERT INTO public.formas_pago VALUES ('FP0019', 'Link de pago', 'ACT');
INSERT INTO public.formas_pago VALUES ('FP0020', 'Crédito 7 días', 'ACT');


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

INSERT INTO public.departamentos VALUES ('DEP0001', 'Gerencia General', '022450101', 'gerencia@tecnohouse.ec', 'ACT', NULL);
INSERT INTO public.departamentos VALUES ('DEP0002', 'Contabilidad', '022450102', 'contabilidad@tecnohouse.ec', 'ACT', NULL);
INSERT INTO public.departamentos VALUES ('DEP0003', 'Compras', '022450103', 'compras@tecnohouse.ec', 'ACT', NULL);
INSERT INTO public.departamentos VALUES ('DEP0004', 'Ventas Mostrador', '022450104', 'ventas@tecnohouse.ec', 'ACT', NULL);
INSERT INTO public.departamentos VALUES ('DEP0005', 'Talento Humano', '022450105', 'talento@tecnohouse.ec', 'ACT', NULL);
INSERT INTO public.departamentos VALUES ('DEP0006', 'Bodega', '022450106', 'bodega@tecnohouse.ec', 'ACT', NULL);
INSERT INTO public.departamentos VALUES ('DEP0007', 'Logística', '022450107', 'logistica@tecnohouse.ec', 'ACT', NULL);
INSERT INTO public.departamentos VALUES ('DEP0008', 'Caja', '022450108', 'caja@tecnohouse.ec', 'ACT', NULL);
INSERT INTO public.departamentos VALUES ('DEP0009', 'Sistemas', '022450109', 'sistemas@tecnohouse.ec', 'ACT', NULL);
INSERT INTO public.departamentos VALUES ('DEP0010', 'Servicio Técnico', '022450110', 'soporte@tecnohouse.ec', 'ACT', NULL);
INSERT INTO public.departamentos VALUES ('DEP0011', 'Marketing', '022450111', 'marketing@tecnohouse.ec', 'ACT', NULL);
INSERT INTO public.departamentos VALUES ('DEP0012', 'Garantías', '022450112', 'garantias@tecnohouse.ec', 'ACT', NULL);
INSERT INTO public.departamentos VALUES ('DEP0013', 'Ventas Corporativas', '022450113', 'corporativo@tecnohouse.ec', 'ACT', NULL);
INSERT INTO public.departamentos VALUES ('DEP0014', 'Importaciones', '022450114', 'importaciones@tecnohouse.ec', 'ACT', NULL);
INSERT INTO public.departamentos VALUES ('DEP0015', 'Seguridad', '022450115', 'seguridad@tecnohouse.ec', 'ACT', NULL);
INSERT INTO public.departamentos VALUES ('DEP0016', 'Mantenimiento', '022450116', 'mantenimiento@tecnohouse.ec', 'ACT', NULL);
INSERT INTO public.departamentos VALUES ('DEP0017', 'Atención al Cliente', '022450117', 'atencion@tecnohouse.ec', 'ACT', NULL);
INSERT INTO public.departamentos VALUES ('DEP0018', 'Despacho', '022450118', 'despacho@tecnohouse.ec', 'ACT', NULL);
INSERT INTO public.departamentos VALUES ('DEP0019', 'Inventario', '022450119', 'inventario@tecnohouse.ec', 'ACT', NULL);
INSERT INTO public.departamentos VALUES ('DEP0020', 'Administración', '022450120', 'administracion@tecnohouse.ec', 'ACT', NULL);


ALTER TABLE public.departamentos ENABLE TRIGGER ALL;

--

-- Data for Name: roles; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.roles DISABLE TRIGGER ALL;

INSERT INTO public.roles VALUES ('CAR0001', 'Gerente General', 'ACT');
INSERT INTO public.roles VALUES ('CAR0002', 'Contador General', 'ACT');
INSERT INTO public.roles VALUES ('CAR0003', 'Jefe de Compras', 'ACT');
INSERT INTO public.roles VALUES ('CAR0004', 'Jefe de Ventas', 'ACT');
INSERT INTO public.roles VALUES ('CAR0005', 'Analista de Talento Humano', 'ACT');
INSERT INTO public.roles VALUES ('CAR0006', 'Asistente Contable', 'ACT');
INSERT INTO public.roles VALUES ('CAR0007', 'Vendedor de Mostrador', 'ACT');
INSERT INTO public.roles VALUES ('CAR0008', 'Bodeguero', 'ACT');
INSERT INTO public.roles VALUES ('CAR0009', 'Mensajero', 'ACT');
INSERT INTO public.roles VALUES ('CAR0010', 'Técnico de Soporte', 'ACT');
INSERT INTO public.roles VALUES ('CAR0011', 'Cajero', 'ACT');
INSERT INTO public.roles VALUES ('CAR0012', 'Administrador de Sistemas', 'ACT');
INSERT INTO public.roles VALUES ('CAR0013', 'Asesor Corporativo', 'ACT');
INSERT INTO public.roles VALUES ('CAR0014', 'Auxiliar de Bodega', 'ACT');
INSERT INTO public.roles VALUES ('CAR0015', 'Encargado de Garantías', 'ACT');
INSERT INTO public.roles VALUES ('CAR0016', 'Ejecutivo de Marketing', 'ACT');
INSERT INTO public.roles VALUES ('CAR0017', 'Supervisor de Inventario', 'ACT');
INSERT INTO public.roles VALUES ('CAR0018', 'Asistente Administrativo', 'ACT');
INSERT INTO public.roles VALUES ('CAR0019', 'Chofer de Reparto', 'ACT');
INSERT INTO public.roles VALUES ('CAR0020', 'Guardia de Seguridad', 'ACT');


ALTER TABLE public.roles ENABLE TRIGGER ALL;

--

-- Data for Name: empleados; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.empleados DISABLE TRIGGER ALL;

INSERT INTO public.empleados VALUES ('EMP0001', 'DEP0001', 'CAR0001', '1712345678', 'Guamán', 'Pérez', 'María', 'Fernanda', 'F', '1985-03-12', 2500.00000, 'mguaman@tecnohouse.ec', 'ACT', NULL);
INSERT INTO public.empleados VALUES ('EMP0002', 'DEP0002', 'CAR0002', '0912345678', 'Andrade', 'Vera', 'Luis', 'Alberto', 'M', '1982-07-24', 1800.00000, 'landrade@tecnohouse.ec', 'ACT', NULL);
INSERT INTO public.empleados VALUES ('EMP0003', 'DEP0003', 'CAR0003', '1712345679', 'Paredes', 'Mora', 'Jorge', 'Vinicio', 'M', '1988-11-05', 1500.00000, 'jparedes@tecnohouse.ec', 'ACT', NULL);
INSERT INTO public.empleados VALUES ('EMP0004', 'DEP0004', 'CAR0004', '0112345678', 'Chávez', 'Ruiz', 'Rosa', 'Elena', 'F', '1990-02-18', 1400.00000, 'rchavez@tecnohouse.ec', 'ACT', NULL);
INSERT INTO public.empleados VALUES ('EMP0005', 'DEP0005', 'CAR0005', '1312345678', 'Cedeño', 'López', 'Ana', 'Lucía', 'F', '1993-06-30', 1200.00000, 'acedeno@tecnohouse.ec', 'ACT', NULL);
INSERT INTO public.empleados VALUES ('EMP0006', 'DEP0006', 'CAR0008', '0912345679', 'Mera', 'Zambrano', 'Carlos', 'Eduardo', 'M', '1987-09-14', 900.00000, 'cmera@tecnohouse.ec', 'ACT', NULL);
INSERT INTO public.empleados VALUES ('EMP0007', 'DEP0002', 'CAR0006', '1712345670', 'Torres', 'Molina', 'María', 'Isabel', 'F', '1995-12-01', 1100.00000, 'mtorres@tecnohouse.ec', 'ACT', NULL);
INSERT INTO public.empleados VALUES ('EMP0008', 'DEP0007', 'CAR0009', '0912345670', 'Sarmiento', 'Ortiz', 'José', 'Miguel', 'M', '1991-04-22', 850.00000, 'jsarmiento@tecnohouse.ec', 'ACT', NULL);
INSERT INTO public.empleados VALUES ('EMP0009', 'DEP0004', 'CAR0007', '1712345671', 'Vinueza', 'Salazar', 'Diana', 'Carolina', 'F', '1997-08-09', 800.00000, 'dvinueza@tecnohouse.ec', 'ACT', NULL);
INSERT INTO public.empleados VALUES ('EMP0010', 'DEP0010', 'CAR0010', '1712345672', 'Quishpe', 'Lema', 'Pedro', 'Antonio', 'M', '1980-01-27', 950.00000, 'pquishpe@tecnohouse.ec', 'ACT', NULL);
INSERT INTO public.empleados VALUES ('EMP0011', 'DEP0008', 'CAR0011', '1803456789', 'Caicedo', 'Benítez', 'Valeria', 'Estefanía', 'F', '1996-05-14', 750.00000, 'vcaicedo@tecnohouse.ec', 'ACT', NULL);
INSERT INTO public.empleados VALUES ('EMP0012', 'DEP0009', 'CAR0012', '1721987654', 'Tipán', 'Cajas', 'Byron', 'Patricio', 'M', '1992-10-03', 1350.00000, 'btipan@tecnohouse.ec', 'ACT', NULL);
INSERT INTO public.empleados VALUES ('EMP0013', 'DEP0004', 'CAR0007', '0604123456', 'Maldonado', 'Reyes', 'Sebastián', 'Andrés', 'M', '1994-09-19', 800.00000, 'smaldonado@tecnohouse.ec', 'ACT', NULL);
INSERT INTO public.empleados VALUES ('EMP0014', 'DEP0006', 'CAR0008', '1002987654', 'Yépez', 'Proaño', 'Kléber', 'Geovanny', 'M', '1989-12-11', 850.00000, 'kyepez@tecnohouse.ec', 'ACT', NULL);
INSERT INTO public.empleados VALUES ('EMP0015', 'DEP0007', 'CAR0019', '0705123456', 'Espinoza', 'Aguilar', 'Marco', 'Vinicio', 'M', '1993-03-28', 850.00000, 'mespinoza@tecnohouse.ec', 'ACT', NULL);
INSERT INTO public.empleados VALUES ('EMP0016', 'DEP0013', 'CAR0013', '1714567890', 'Narváez', 'Cruz', 'Paola', 'Cristina', 'F', '1991-01-15', 1300.00000, 'pnarvaez@tecnohouse.ec', 'ACT', NULL);
INSERT INTO public.empleados VALUES ('EMP0017', 'DEP0012', 'CAR0015', '0915678901', 'Moreira', 'Pico', 'Henry', 'Javier', 'M', '1986-04-08', 1000.00000, 'hmoreira@tecnohouse.ec', 'ACT', NULL);
INSERT INTO public.empleados VALUES ('EMP0018', 'DEP0011', 'CAR0016', '1723456781', 'López', 'Ríos', 'Camila', 'Belén', 'F', '1998-07-21', 950.00000, 'clopez@tecnohouse.ec', 'ACT', NULL);
INSERT INTO public.empleados VALUES ('EMP0019', 'DEP0019', 'CAR0017', '0926789012', 'Intriago', 'Vera', 'David', 'Alejandro', 'M', '1990-10-30', 1050.00000, 'dintriago@tecnohouse.ec', 'ACT', NULL);
INSERT INTO public.empleados VALUES ('EMP0020', 'DEP0018', 'CAR0014', '1317890123', 'Zambrano', 'Mero', 'Erick', 'Josué', 'M', '1999-12-05', 700.00000, 'ezambrano@tecnohouse.ec', 'ACT', NULL);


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
INSERT INTO public.usuarios VALUES ('USR_SOPORTE', 'EMP0010', '$2b$12$hashSoporteEcuador2025', 'SOPORTE', 'ACT');
INSERT INTO public.usuarios VALUES ('USR_CORP1', 'EMP0016', '$2b$12$hashCorp1Ecuador2025', 'VENTAS', 'ACT');
INSERT INTO public.usuarios VALUES ('USR_GARANT', 'EMP0017', '$2b$12$hashGarantEcuador2025', 'GARANTIAS', 'ACT');
INSERT INTO public.usuarios VALUES ('USR_MKT', 'EMP0018', '$2b$12$hashMktEcuador2025', 'MARKETING', 'ACT');
INSERT INTO public.usuarios VALUES ('USR_INV', 'EMP0019', '$2b$12$hashInvEcuador2025', 'INVENTARIO', 'ACT');
INSERT INTO public.usuarios VALUES ('USR_DESP', 'EMP0020', '$2b$12$hashDespEcuador2025', 'BODEGA', 'ACT');


ALTER TABLE public.usuarios ENABLE TRIGGER ALL;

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
INSERT INTO public.cargas VALUES ('CARFAM0016', 'EMP0016', '1754321013', 'Narváez', 'Cruz', 'Martín', 'David', 'M', '2018-02-10', 'ACT');
INSERT INTO public.cargas VALUES ('CARFAM0017', 'EMP0017', '0954321014', 'Moreira', 'Pico', 'Valentina', 'Amy', 'F', '2019-09-03', 'ACT');
INSERT INTO public.cargas VALUES ('CARFAM0018', 'EMP0018', '1754321015', 'López', 'Ríos', 'Samuel', 'Isaac', 'M', '2022-05-12', 'ACT');
INSERT INTO public.cargas VALUES ('CARFAM0019', 'EMP0019', '0954321016', 'Intriago', 'Vera', 'Ariana', 'Paula', 'F', '2017-11-25', 'ACT');
INSERT INTO public.cargas VALUES ('CARFAM0020', 'EMP0020', '1354321017', 'Zambrano', 'Mero', 'Ian', 'Jahir', 'M', '2023-03-08', 'ACT');


ALTER TABLE public.cargas ENABLE TRIGGER ALL;

--

-- Data for Name: clientes; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.clientes DISABLE TRIGGER ALL;

INSERT INTO public.clientes VALUES ('CLI0001', 'UIO', 'María Fernanda Guamán', '1712345678', '022512345', '0991234567', 'maria.guaman@mail.ec', 'Av. Amazonas N34-120, Quito', 'ACT');
INSERT INTO public.clientes VALUES ('CLI0002', 'GYE', 'Luis Alberto Andrade', '0912345678', '042312345', '0987654321', 'luis.andrade@mail.ec', 'Av. 9 de Octubre 1234, Guayaquil', 'ACT');
INSERT INTO public.clientes VALUES ('CLI0003', 'UIO', 'Soluciones TI Quito Cía. Ltda.', '1791234567001', '022345678', '0992223303', 'compras@solutiq.ec', 'Av. 6 de Diciembre N24-56, Quito', 'ACT');
INSERT INTO public.clientes VALUES ('CLI0004', 'CUE', 'Rosa Elena Chávez', '0112345678', '072812345', '0976543210', 'rosa.chavez@mail.ec', 'Calle Larga 4-56, Cuenca', 'ACT');
INSERT INTO public.clientes VALUES ('CLI0005', 'GYE', 'Cyber Maya S.A.', '0991234567001', '042567890', '0992223305', 'compras@cybermaya.ec', 'Av. Francisco de Orellana 450, Guayaquil', 'ACT');
INSERT INTO public.clientes VALUES ('CLI0006', 'LOJ', 'Jorge Vinicio Paredes', '1112345679', '072561234', '0965432109', 'jorge.paredes@mail.ec', 'Av. Universitaria, Loja', 'ACT');
INSERT INTO public.clientes VALUES ('CLI0007', 'AMB', 'TecnoAula Ambato', '1890123456001', '032345678', '0992223307', 'compras@tecnoaula.ec', 'Av. Cevallos 12-34, Ambato', 'ACT');
INSERT INTO public.clientes VALUES ('CLI0008', 'POR', 'Ana Lucía Cedeño', '1312345678', '052631234', '0954321098', 'ana.cedeno@mail.ec', 'Av. Universitaria, Portoviejo', 'ACT');
INSERT INTO public.clientes VALUES ('CLI0009', 'CUE', 'OfiComp Austro S.A.', '0190123456001', '072345678', '0992223309', 'contacto@oficomp.ec', 'Av. Las Américas 210, Cuenca', 'ACT');
INSERT INTO public.clientes VALUES ('CLI0010', 'MNT', 'Carlos Eduardo Mera', '1312345679', '052621234', '0943210987', 'carlos.mera@mail.ec', 'Av. Malecón 456, Manta', 'ACT');
INSERT INTO public.clientes VALUES ('CLI0011', 'UIO', 'Corporación Favorita C.A.', '1790016919001', '022996500', '0992223311', 'proveedores@favorita.com', 'Av. General Enríquez, Sangolquí', 'ACT');
INSERT INTO public.clientes VALUES ('CLI0012', 'GYE', 'Tiendas TIA S.A.', '0990017514001', '042598800', '0992223312', 'compras@tia.com.ec', 'Chimborazo 217 y Luque, Guayaquil', 'ACT');
INSERT INTO public.clientes VALUES ('CLI0013', 'IBA', 'DataPoint Imbabura', '1091234567001', '062951234', '0992223313', 'ventas@datapoint.ec', 'Av. Mariano Acosta 8-10, Ibarra', 'ACT');
INSERT INTO public.clientes VALUES ('CLI0014', 'STO', 'CompuCentro Tsáchila', '2390123456001', '022751234', '0992223314', 'compras@compucentro.ec', 'Av. Quito y Tsáchila, Santo Domingo', 'ACT');
INSERT INTO public.clientes VALUES ('CLI0015', 'UIO', 'Consumidor Final', '9999999999999', '022000000', '0999999999', 'consumidor@final.ec', 'Quito, Ecuador', 'ACT');
INSERT INTO public.clientes VALUES ('CLI0016', 'MAC', 'NetService Machala', '0791234567001', '072931100', '0992223316', 'info@netservice.ec', 'Av. Bolívar 520, Machala', 'ACT');
INSERT INTO public.clientes VALUES ('CLI0017', 'RIO', 'Instituto Andes Digital', '0691234567001', '032960100', '0992223317', 'compras@andesdigital.ec', 'Av. Antonio José de Sucre, Riobamba', 'ACT');
INSERT INTO public.clientes VALUES ('CLI0018', 'LAT', 'Paúl Herrera', '0502345678', '032800100', '0981112233', 'paul.herrera@mail.ec', 'Calle Guayaquil 10-20, Latacunga', 'ACT');
INSERT INTO public.clientes VALUES ('CLI0019', 'ESM', 'TechCosta Esmeraldas', '0891234567001', '062700200', '0992223319', 'ventas@techcosta.ec', 'Av. Libertad 300, Esmeraldas', 'ACT');
INSERT INTO public.clientes VALUES ('CLI0020', 'QUE', 'Sistemas Quevedo S.A.', '1291234567001', '052750300', '0992223320', 'compras@sisq.ec', 'Av. Walter Andrade 120, Quevedo', 'ACT');


ALTER TABLE public.clientes ENABLE TRIGGER ALL;

--

-- Data for Name: proveedores; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.proveedores DISABLE TRIGGER ALL;

INSERT INTO public.proveedores VALUES ('PRV0001', 'UIO', 'TecnoImport Quito S.A.', '1792345678001', '022456789', '0991112201', 'ventas@tecnoimport.ec', 'Av. 10 de Agosto N35-120, Quito', 'ACT');
INSERT INTO public.proveedores VALUES ('PRV0002', 'GYE', 'CompuMega Guayaquil', '0991234567001', '042567890', '0991112202', 'ventas@compumega.ec', 'Av. Francisco de Orellana 234, Guayaquil', 'ACT');
INSERT INTO public.proveedores VALUES ('PRV0003', 'UIO', 'CellTech Distribuciones', '1793456789001', '022398765', '0991112203', 'pedidos@celltech.ec', 'Av. América N23-45, Quito', 'ACT');
INSERT INTO public.proveedores VALUES ('PRV0004', 'GYE', 'ElectroRedes S.A.', '0992345678001', '042345111', '0991112204', 'info@electroredes.ec', 'Av. 9 de Octubre 1500, Guayaquil', 'ACT');
INSERT INTO public.proveedores VALUES ('PRV0005', 'CUE', 'Digital Sur Cía. Ltda.', '0191234567001', '072456789', '0991112205', 'ventas@digitalsur.ec', 'Av. Remigio Crespo 4-10, Cuenca', 'ACT');
INSERT INTO public.proveedores VALUES ('PRV0006', 'UIO', 'MegaPC Ecuador', '1794567890001', '022501234', '0991112206', 'compras@megapc.ec', 'Av. República E7-123, Quito', 'ACT');
INSERT INTO public.proveedores VALUES ('PRV0007', 'MNT', 'TechManabí S.A.', '1391234567001', '052345678', '0991112207', 'ventas@techmanabi.ec', 'Av. 4 de Noviembre 210, Manta', 'ACT');
INSERT INTO public.proveedores VALUES ('PRV0008', 'UIO', 'Andes Computación', '1795678901001', '022601234', '0991112208', 'ventas@andescomp.ec', 'Av. Naciones Unidas E10-45, Quito', 'ACT');
INSERT INTO public.proveedores VALUES ('PRV0009', 'GYE', 'Global Parts Gye', '0993456789001', '042601234', '0991112209', 'ventas@globalparts.ec', 'Cdla. Kennedy Norte, Guayaquil', 'ACT');
INSERT INTO public.proveedores VALUES ('PRV0010', 'AMB', 'Sierra Tech Ambato', '1891234567001', '032456789', '0991112210', 'ventas@sierratech.ec', 'Av. Cevallos 12-34, Ambato', 'ACT');
INSERT INTO public.proveedores VALUES ('PRV0011', 'CUE', 'InnovaTech Azuay', '0192345678001', '072567890', '0991112211', 'pedidos@innovatech.ec', 'Av. Ordóñez Lasso 5-20, Cuenca', 'ACT');
INSERT INTO public.proveedores VALUES ('PRV0012', 'STO', 'ElectroPunto Santo Domingo', '2390123456001', '022751234', '0991112212', 'ventas@electropunto.ec', 'Av. Quito y Abraham Calazacón, Santo Domingo', 'ACT');
INSERT INTO public.proveedores VALUES ('PRV0013', 'UIO', 'Redes y Cables del Norte', '1796789012001', '022334455', '0991112213', 'info@redescables.ec', 'Av. Galo Plaza Lasso N52-10, Quito', 'ACT');
INSERT INTO public.proveedores VALUES ('PRV0014', 'GYE', 'SmartHome Ecuador', '0994567890001', '042778899', '0991112214', 'ventas@smarthome.ec', 'Av. Samborondón Km 2.5, Guayaquil', 'ACT');
INSERT INTO public.proveedores VALUES ('PRV0015', 'IBA', 'TecnoImbabura', '1091234567001', '062951234', '0991112215', 'ventas@tecnoimbabura.ec', 'Av. Mariano Acosta 14-20, Ibarra', 'ACT');
INSERT INTO public.proveedores VALUES ('PRV0016', 'LOJ', 'Lojatech Suministros', '1191234567001', '072561234', '0991112216', 'ventas@lojatech.ec', 'Av. Universitaria y Rocafuerte, Loja', 'ACT');
INSERT INTO public.proveedores VALUES ('PRV0017', 'MAC', 'Computel El Oro', '0790123456001', '072934567', '0991112217', 'ventas@computel.ec', 'Av. 25 de Junio 110, Machala', 'ACT');
INSERT INTO public.proveedores VALUES ('PRV0018', 'UIO', 'Accesorios Móvil EC', '1797890123001', '022889900', '0991112218', 'pedidos@accesoriosmovil.ec', 'Av. Colón E4-56, Quito', 'ACT');
INSERT INTO public.proveedores VALUES ('PRV0019', 'GYE', 'PowerTech Importadores', '0995678901001', '042889900', '0991112219', 'ventas@powertech.ec', 'Av. Carlos Julio Arosemena, Guayaquil', 'ACT');
INSERT INTO public.proveedores VALUES ('PRV0020', 'RIO', 'Chimborazo Digital', '0690123456001', '032961234', '0991112220', 'ventas@chimbodigital.ec', 'Av. Daniel León Borja 35-10, Riobamba', 'ACT');


ALTER TABLE public.proveedores ENABLE TRIGGER ALL;

--

-- -------------------
--       inventario
-- -------------------

-- Data for Name: productos; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.productos DISABLE TRIGGER ALL;

INSERT INTO public.productos VALUES ('PROD0001', 'Samsung Galaxy A15 128GB', 'Celular Samsung A15 128GB', 'CAJ', 'UND', 145.00000, 189.00000, true, 20, 50, 35, 0, 35, 'ACT');
INSERT INTO public.productos VALUES ('PROD0002', 'Xiaomi Redmi Note 13 128GB', 'Celular Redmi Note 13', 'CAJ', 'UND', 160.00000, 209.00000, true, 15, 40, 28, 0, 27, 'ACT');
INSERT INTO public.productos VALUES ('PROD0003', 'Infinix Hot 40i 128GB', 'Celular Infinix Hot 40i', 'CAJ', 'UND', 95.00000, 129.00000, true, 25, 60, 45, 0, 40, 'ACT');
INSERT INTO public.productos VALUES ('PROD0004', 'Cargador USB-C 25W', 'Cargador rápido USB-C 25W', 'CAJ', 'UND', 6.50000, 11.50000, true, 50, 120, 90, 0, 80, 'ACT');
INSERT INTO public.productos VALUES ('PROD0005', 'Cable USB-C 1m', 'Cable USB-C de 1 metro', 'PAQ', 'UND', 1.80000, 4.00000, true, 100, 200, 150, 0, 150, 'ACT');
INSERT INTO public.productos VALUES ('PROD0006', 'Audífonos Bluetooth TWS', 'Audífonos inalámbricos TWS', 'CAJ', 'UND', 8.50000, 15.00000, true, 40, 100, 70, 0, 70, 'ACT');
INSERT INTO public.productos VALUES ('PROD0007', 'Mouse inalámbrico Logitech', 'Mouse inalámbrico USB', 'CAJ', 'UND', 9.00000, 16.00000, true, 30, 80, 55, 0, 55, 'ACT');
INSERT INTO public.productos VALUES ('PROD0008', 'Teclado USB Logitech K120', 'Teclado USB básico', 'CAJ', 'UND', 7.50000, 13.50000, true, 25, 60, 40, 0, 45, 'ACT');
INSERT INTO public.productos VALUES ('PROD0009', 'Memoria USB 64GB Kingston', 'Memoria USB 64GB', 'DIS', 'UND', 4.20000, 7.50000, true, 60, 150, 110, 0, 100, 'ACT');
INSERT INTO public.productos VALUES ('PROD0010', 'Disco SSD 480GB Kingston', 'Disco sólido SSD 480GB', 'CAJ', 'UND', 28.00000, 42.00000, true, 20, 50, 30, 0, 40, 'ACT');
INSERT INTO public.productos VALUES ('PROD0011', 'Laptop HP 15.6 i5 8GB', 'Laptop HP 15 pulgadas i5', 'CAJ', 'UND', 520.00000, 649.00000, true, 8, 20, 12, 0, 16, 'ACT');
INSERT INTO public.productos VALUES ('PROD0012', 'Monitor LED 24 pulgadas', 'Monitor LED 24 pulgadas', 'CAJ', 'UND', 95.00000, 135.00000, true, 10, 30, 18, 0, 22, 'ACT');
INSERT INTO public.productos VALUES ('PROD0013', 'Impresora Epson EcoTank L1250', 'Impresora tinta continua', 'CAJ', 'UND', 135.00000, 179.00000, true, 6, 15, 9, 0, 12, 'ACT');
INSERT INTO public.productos VALUES ('PROD0014', 'Router WiFi TP-Link AC1200', 'Router inalámbrico doble banda', 'CAJ', 'UND', 24.00000, 36.00000, true, 15, 40, 25, 0, 30, 'ACT');
INSERT INTO public.productos VALUES ('PROD0015', 'Disco duro externo 1TB', 'Disco externo USB 1TB', 'CAJ', 'UND', 45.00000, 62.00000, true, 12, 35, 20, 0, 27, 'ACT');
INSERT INTO public.productos VALUES ('PROD0016', 'Webcam HD 1080p', 'Cámara web HD 1080p', 'CAJ', 'UND', 12.00000, 20.00000, true, 20, 50, 30, 0, 40, 'ACT');
INSERT INTO public.productos VALUES ('PROD0017', 'Parlante Bluetooth JBL Go', 'Parlante Bluetooth portátil', 'CAJ', 'UND', 22.00000, 34.00000, true, 18, 45, 28, 0, 35, 'ACT');
INSERT INTO public.productos VALUES ('PROD0018', 'Power Bank 10000mAh', 'Batería portátil 10000mAh', 'CAJ', 'UND', 10.50000, 18.00000, true, 30, 80, 50, 0, 60, 'ACT');
INSERT INTO public.productos VALUES ('PROD0019', 'Funda silicona celular', 'Funda de silicona para celular', 'PAQ', 'UND', 0.90000, 2.50000, true, 100, 300, 200, 0, 200, 'ACT');
INSERT INTO public.productos VALUES ('PROD0020', 'Protector de pantalla vidrio', 'Vidrio templado para celular', 'PAQ', 'UND', 0.70000, 2.00000, true, 120, 300, 220, 0, 200, 'ACT');
INSERT INTO public.productos VALUES ('PROD0021', 'Tablet Lenovo 10 pulgadas', 'Tablet Lenovo 10 pulgadas', 'CAJ', 'UND', 120.00000, 165.00000, true, 10, 25, 15, 0, 20, 'ACT');
INSERT INTO public.productos VALUES ('PROD0022', 'Mouse pad gamer', 'Mouse pad antideslizante', 'PAQ', 'UND', 2.50000, 6.00000, true, 40, 100, 60, 0, 80, 'ACT');
INSERT INTO public.productos VALUES ('PROD0023', 'Cable HDMI 1.5m', 'Cable HDMI de 1.5 metros', 'PAQ', 'UND', 2.20000, 5.00000, true, 50, 120, 80, 0, 90, 'ACT');
INSERT INTO public.productos VALUES ('PROD0024', 'UPS 800VA', 'UPS para computador 800VA', 'CAJ', 'UND', 48.00000, 69.00000, true, 10, 20, 12, 0, 18, 'ACT');
INSERT INTO public.productos VALUES ('PROD0025', 'Memoria RAM DDR4 8GB', 'Memoria RAM 8GB DDR4', 'BLT', 'UND', 22.00000, 35.00000, true, 20, 60, 35, 0, 45, 'ACT');


ALTER TABLE public.productos ENABLE TRIGGER ALL;

-- Data for Name: ajustes; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.ajustes DISABLE TRIGGER ALL;

INSERT INTO public.ajustes VALUES ('AJU0001', 'USR_BODEGA1', 'BOD000001', 'ASI00012', 'Conteo físico - sobrante', '2025-06-15 09:00:00', 1, 'ABI');
INSERT INTO public.ajustes VALUES ('AJU0002', 'USR_BODEGA1', 'BOD000001', 'ASI00013', 'Producto dañado por humedad', '2025-06-16 10:00:00', 1, 'ABI');
INSERT INTO public.ajustes VALUES ('AJU0003', 'USR_BODEGA1', 'BOD000001', NULL, 'Ajuste por empaque roto', '2025-06-17 11:00:00', 1, 'ABI');
INSERT INTO public.ajustes VALUES ('AJU0004', 'USR_BODEGA2', 'BOD000002', NULL, 'Diferencia en conteo', '2025-06-18 12:00:00', 1, 'ABI');
INSERT INTO public.ajustes VALUES ('AJU0005', 'USR_BODEGA2', 'BOD000002', NULL, 'Accesorio dañado en transporte', '2025-06-19 13:00:00', 1, 'ABI');
INSERT INTO public.ajustes VALUES ('AJU0006', 'USR_BODEGA1', 'BOD000001', NULL, 'Ajuste por exhibición', '2025-06-20 14:00:00', 1, 'ABI');
INSERT INTO public.ajustes VALUES ('AJU0007', 'USR_BODEGA2', 'BOD000002', NULL, 'Conteo semanal bodega', '2025-06-21 15:00:00', 1, 'ABI');
INSERT INTO public.ajustes VALUES ('AJU0008', 'USR_BODEGA1', 'BOD000001', NULL, 'Merma por falla de fábrica', '2025-06-22 16:00:00', 1, 'ABI');
INSERT INTO public.ajustes VALUES ('AJU0009', 'USR_BODEGA2', 'BOD000002', NULL, 'Producto demo asignado', '2025-06-23 17:00:00', 1, 'ABI');
INSERT INTO public.ajustes VALUES ('AJU0010', 'USR_BODEGA1', 'BOD000001', NULL, 'Ajuste por kit promocional', '2025-06-24 18:00:00', 1, 'ABI');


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

INSERT INTO public.compras VALUES ('OC0001', 'PROV0001', 'BOD000001', 'ASI00002', '2025-01-10 10:00:00', NULL, 14500.00000, 2175.00000, ABI);
INSERT INTO public.compras VALUES ('OC0002', 'PROV0002', 'BOD000001', 'ASI00003', '2025-01-15 09:30:00', NULL, 32000.00000, 4800.00000, ABI);
INSERT INTO public.compras VALUES ('OC0003', 'PROV0003', 'BOD000001', 'ASI00004', '2025-02-05 11:00:00', NULL, 975.00000, 146.25000, ABI);
INSERT INTO public.compras VALUES ('OC0004', 'PROV0004', 'BOD000001', 'ASI00005', '2025-02-20 15:00:00', NULL, 3750.00000, 562.50000, ABI);
INSERT INTO public.compras VALUES ('OC0005', 'PROV0005', 'BOD000001', 'ASI00006', '2025-03-08 10:15:00', NULL, 11400.00000, 1710.00000, ABI);
INSERT INTO public.compras VALUES ('OC0006', 'PROV0009', 'BOD000001', NULL, '2025-03-22 14:45:00', NULL, 540.00000, 81.00000, ABI);
INSERT INTO public.compras VALUES ('OC0007', 'PROV0007', 'BOD000001', NULL, '2025-04-11 08:30:00', NULL, 2125.00000, 318.75000, ABI);
INSERT INTO public.compras VALUES ('OC0008', 'PROV0008', 'BOD000001', NULL, '2025-04-25 16:00:00', NULL, 720.00000, 108.00000, ABI);
INSERT INTO public.compras VALUES ('OC0009', 'PROV0010', 'BOD000001', NULL, '2025-05-09 09:00:00', NULL, 756.00000, 113.40000, ABI);
INSERT INTO public.compras VALUES ('OC0010', 'PROV0010', 'BOD000001', NULL, '2025-05-23 13:30:00', NULL, 4200.00000, 630.00000, ABI);
INSERT INTO public.compras VALUES ('OC0011', 'PROV0011', 'BOD000001', NULL, '2025-06-02 09:15:00', NULL, 63400.00000, 9510.00000, ABI);
INSERT INTO public.compras VALUES ('OC0012', 'PROV0006', 'BOD000001', NULL, '2025-06-10 11:20:00', NULL, 18098.00000, 2714.70000, ABI);


ALTER TABLE public.compras ENABLE TRIGGER ALL;

--

-- Data for Name: proxoc; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.proxoc DISABLE TRIGGER ALL;

INSERT INTO public.proxoc VALUES ('OC0001', 'PROD0001', 100, 145.00000, 'ABI');
INSERT INTO public.proxoc VALUES ('OC0002', 'PROD0002', 200, 160.00000, 'ABI');
INSERT INTO public.proxoc VALUES ('OC0003', 'PROD0004', 150, 6.50000, 'ABI');
INSERT INTO public.proxoc VALUES ('OC0004', 'PROD0008', 500, 7.50000, 'ABI');
INSERT INTO public.proxoc VALUES ('OC0005', 'PROD0003', 120, 95.00000, 'ABI');
INSERT INTO public.proxoc VALUES ('OC0006', 'PROD0005', 300, 1.80000, 'ABI');
INSERT INTO public.proxoc VALUES ('OC0007', 'PROD0006', 250, 8.50000, 'ABI');
INSERT INTO public.proxoc VALUES ('OC0008', 'PROD0007', 80, 9.00000, 'ABI');
INSERT INTO public.proxoc VALUES ('OC0009', 'PROD0009', 180, 4.20000, 'ABI');
INSERT INTO public.proxoc VALUES ('OC0010', 'PROD0010', 150, 28.00000, 'ABI');
INSERT INTO public.proxoc VALUES ('OC0011', 'PROD0011', 100, 520.00000, 'ABI');
INSERT INTO public.proxoc VALUES ('OC0011', 'PROD0012', 120, 95.00000, 'ABI');
INSERT INTO public.proxoc VALUES ('OC0012', 'PROD0020', 140, 0.70000, 'ABI');
INSERT INTO public.proxoc VALUES ('OC0012', 'PROD0021', 150, 120.00000, 'ABI');


ALTER TABLE public.proxoc ENABLE TRIGGER ALL;

--

-- Data for Name: recepciones; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.recepciones DISABLE TRIGGER ALL;

INSERT INTO public.recepciones VALUES ('REC0001', 'OC0001', 'USR_BODEGA1', 'Recepción celulares y accesorios', '2025-01-12 10:00:00', 1, 'REC');
INSERT INTO public.recepciones VALUES ('REC0002', 'OC0002', 'USR_BODEGA1', 'Recepción accesorios varios', '2025-01-17 09:30:00', 1, 'REC');
INSERT INTO public.recepciones VALUES ('REC0003', 'OC0003', 'USR_BODEGA1', 'Recepción audio y periféricos', '2025-02-07 11:00:00', 1, 'REC');
INSERT INTO public.recepciones VALUES ('REC0004', 'OC0004', 'USR_BODEGA1', 'Recepción cables y cargadores', '2025-02-22 15:00:00', 1, 'REC');
INSERT INTO public.recepciones VALUES ('REC0005', 'OC0005', 'USR_BODEGA1', 'Recepción computadoras', '2025-03-10 10:15:00', 1, 'REC');
INSERT INTO public.recepciones VALUES ('REC0006', 'OC0006', 'USR_BODEGA2', 'Recepción almacenamiento', '2025-03-24 14:45:00', 1, 'REC');
INSERT INTO public.recepciones VALUES ('REC0007', 'OC0007', 'USR_BODEGA2', 'Recepción redes y conectividad', '2025-04-13 08:30:00', 1, 'REC');
INSERT INTO public.recepciones VALUES ('REC0008', 'OC0008', 'USR_BODEGA2', 'Recepción monitores', '2025-04-27 16:00:00', 1, 'REC');
INSERT INTO public.recepciones VALUES ('REC0009', 'OC0009', 'USR_BODEGA1', 'Recepción impresión', '2025-05-11 09:00:00', 1, 'REC');
INSERT INTO public.recepciones VALUES ('REC0010', 'OC0010', 'USR_BODEGA1', 'Recepción periféricos gamer', '2025-05-25 13:30:00', 1, 'REC');
INSERT INTO public.recepciones VALUES ('REC0011', 'OC0011', 'USR_BODEGA2', 'Recepción tablets y audio', '2025-06-04 10:00:00', 2, 'REC');
INSERT INTO public.recepciones VALUES ('REC0012', 'OC0012', 'USR_BODEGA2', 'Recepción seguridad y domótica', '2025-06-12 14:15:00', 2, 'REC');


ALTER TABLE public.recepciones ENABLE TRIGGER ALL;

--

-- Data for Name: proxrec; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.proxrec DISABLE TRIGGER ALL;

INSERT INTO public.proxrec VALUES ('REC0001', 'PROD0001', 100, 100, 'REC');
INSERT INTO public.proxrec VALUES ('REC0002', 'PROD0002', 200, 200, 'REC');
INSERT INTO public.proxrec VALUES ('REC0003', 'PROD0004', 150, 150, 'REC');
INSERT INTO public.proxrec VALUES ('REC0004', 'PROD0008', 500, 500, 'REC');
INSERT INTO public.proxrec VALUES ('REC0005', 'PROD0003', 120, 120, 'REC');
INSERT INTO public.proxrec VALUES ('REC0006', 'PROD0005', 300, 300, 'REC');
INSERT INTO public.proxrec VALUES ('REC0007', 'PROD0006', 250, 250, 'REC');
INSERT INTO public.proxrec VALUES ('REC0008', 'PROD0007', 80, 80, 'REC');
INSERT INTO public.proxrec VALUES ('REC0009', 'PROD0009', 180, 180, 'REC');
INSERT INTO public.proxrec VALUES ('REC0010', 'PROD0010', 150, 150, 'REC');
INSERT INTO public.proxrec VALUES ('REC0011', 'PROD0011', 100, 100, 'REC');
INSERT INTO public.proxrec VALUES ('REC0011', 'PROD0012', 120, 120, 'REC');
INSERT INTO public.proxrec VALUES ('REC0012', 'PROD0020', 140, 140, 'REC');
INSERT INTO public.proxrec VALUES ('REC0012', 'PROD0021', 150, 150, 'REC');


ALTER TABLE public.proxrec ENABLE TRIGGER ALL;

--

-- -------------------
--       ventas
-- -------------------

-- Data for Name: facturas; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.facturas DISABLE TRIGGER ALL;

INSERT INTO public.facturas VALUES ('FAC0001', 'CLI0001', 'ASI00008', 'Venta mostrador Quito Norte', '2025-06-03 10:00:00', 1890.00000, 283.50000, ACT, NULL);
INSERT INTO public.facturas VALUES ('FAC0002', 'CLI0002', 'ASI00010', 'Venta cliente Guayaquil', '2025-06-04 11:00:00', 4180.00000, 627.00000, ACT, NULL);
INSERT INTO public.facturas VALUES ('FAC0003', 'CLI0003', NULL, 'Venta corporativa Quito', '2025-06-05 12:00:00', 1290.00000, 193.50000, ACT, NULL);
INSERT INTO public.facturas VALUES ('FAC0004', 'CLI0004', NULL, 'Venta mostrador Cuenca', '2025-06-06 13:00:00', 230.00000, 34.50000, ACT, NULL);
INSERT INTO public.facturas VALUES ('FAC0005', 'CLI0005', NULL, 'Venta mayorista Guayaquil', '2025-06-07 14:00:00', 80.00000, 12.00000, ACT, NULL);
INSERT INTO public.facturas VALUES ('FAC0006', 'CLI0006', NULL, 'Venta mostrador Loja', '2025-06-08 15:00:00', 300.00000, 45.00000, ACT, NULL);
INSERT INTO public.facturas VALUES ('FAC0007', 'CLI0007', NULL, 'Venta accesorios Ambato', '2025-06-09 16:00:00', 160.00000, 24.00000, ACT, NULL);
INSERT INTO public.facturas VALUES ('FAC0008', 'CLI0008', NULL, 'Venta mostrador Portoviejo', '2025-06-10 17:00:00', 1350.00000, 202.50000, ACT, NULL);
INSERT INTO public.facturas VALUES ('FAC0009', 'CLI0009', NULL, 'Venta corporativa Cuenca', '2025-06-11 18:00:00', 150.00000, 22.50000, ACT, NULL);
INSERT INTO public.facturas VALUES ('FAC0010', 'CLI0010', NULL, 'Venta mostrador Manta', '2025-06-12 19:00:00', 420.00000, 63.00000, ACT, NULL);
INSERT INTO public.facturas VALUES ('FAC0011', 'CLI0011', 'ASI00014', 'Venta corporativa Quito', '2025-06-18 10:30:00', 1600.00000, 240.00000, ACT, NULL);
INSERT INTO public.facturas VALUES ('FAC0012', 'CLI0012', NULL, 'Venta mayorista Guayaquil', '2025-06-20 14:15:00', 9570.00000, 1435.50000, ACT, NULL);
INSERT INTO public.facturas VALUES ('FAC0013', 'CLI0013', NULL, 'Venta mayorista Ibarra', '2025-06-22 11:45:00', 26110.00000, 3916.50000, ACT, NULL);
INSERT INTO public.facturas VALUES ('FAC0014', 'CLI0014', NULL, 'Venta corporativa Santo Domingo', '2025-06-25 16:20:00', 10395.00000, 1559.25000, ACT, NULL);
INSERT INTO public.facturas VALUES ('FAC0015', 'CLI0015', NULL, 'Venta consumidor final Quito', '2025-06-28 18:10:00', 1110.00000, 166.50000, ACT, NULL);


ALTER TABLE public.facturas ENABLE TRIGGER ALL;

--

-- Data for Name: proxfac; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.proxfac DISABLE TRIGGER ALL;

INSERT INTO public.proxfac VALUES ('FAC0001', 'PROD0001', 10, 189.00000, 'ACT');
INSERT INTO public.proxfac VALUES ('FAC0002', 'PROD0002', 20, 209.00000, 'ACT');
INSERT INTO public.proxfac VALUES ('FAC0003', 'PROD0003', 10, 129.00000, 'ACT');
INSERT INTO public.proxfac VALUES ('FAC0004', 'PROD0004', 20, 11.50000, 'ACT');
INSERT INTO public.proxfac VALUES ('FAC0005', 'PROD0005', 20, 4.00000, 'ACT');
INSERT INTO public.proxfac VALUES ('FAC0006', 'PROD0006', 20, 15.00000, 'ACT');
INSERT INTO public.proxfac VALUES ('FAC0007', 'PROD0007', 10, 16.00000, 'ACT');
INSERT INTO public.proxfac VALUES ('FAC0008', 'PROD0008', 100, 13.50000, 'ACT');
INSERT INTO public.proxfac VALUES ('FAC0009', 'PROD0009', 20, 7.50000, 'ACT');
INSERT INTO public.proxfac VALUES ('FAC0010', 'PROD0010', 10, 42.00000, 'ACT');
INSERT INTO public.proxfac VALUES ('FAC0011', 'PROD0005', 200, 4.00000, 'ACT');
INSERT INTO public.proxfac VALUES ('FAC0011', 'PROD0007', 50, 16.00000, 'ACT');
INSERT INTO public.proxfac VALUES ('FAC0012', 'PROD0001', 50, 189.00000, 'ACT');
INSERT INTO public.proxfac VALUES ('FAC0012', 'PROD0020', 60, 2.00000, 'ACT');
INSERT INTO public.proxfac VALUES ('FAC0013', 'PROD0011', 40, 649.00000, 'ACT');
INSERT INTO public.proxfac VALUES ('FAC0013', 'PROD0023', 30, 5.00000, 'ACT');
INSERT INTO public.proxfac VALUES ('FAC0014', 'PROD0018', 60, 18.00000, 'ACT');
INSERT INTO public.proxfac VALUES ('FAC0014', 'PROD0024', 135, 69.00000, 'ACT');
INSERT INTO public.proxfac VALUES ('FAC0015', 'PROD0025', 26, 35.00000, 'ACT');
INSERT INTO public.proxfac VALUES ('FAC0015', 'PROD0016', 10, 20.00000, 'ACT');


ALTER TABLE public.proxfac ENABLE TRIGGER ALL;

--

-- Data for Name: entregas; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.entregas DISABLE TRIGGER ALL;

INSERT INTO public.entregas VALUES ('ENT0001', 'FAC0001', 'USR_LOGIST1', 'Despacho Quito Norte', '2025-06-03 15:00:00', 1, 'ENT');
INSERT INTO public.entregas VALUES ('ENT0002', 'FAC0002', 'USR_LOGIST1', 'Envío Guayaquil', '2025-06-04 16:00:00', 1, 'ENT');
INSERT INTO public.entregas VALUES ('ENT0003', 'FAC0003', 'USR_LOGIST1', 'Despacho local Quito', '2025-06-05 16:30:00', 1, 'ENT');
INSERT INTO public.entregas VALUES ('ENT0004', 'FAC0004', 'USR_LOGIST2', 'Envío Cuenca', '2025-06-06 17:00:00', 1, 'ENT');
INSERT INTO public.entregas VALUES ('ENT0005', 'FAC0005', 'USR_LOGIST2', 'Envío mayorista Guayaquil', '2025-06-07 17:30:00', 1, 'ENT');
INSERT INTO public.entregas VALUES ('ENT0006', 'FAC0006', 'USR_LOGIST1', 'Envío Loja', '2025-06-08 18:00:00', 1, 'ENT');
INSERT INTO public.entregas VALUES ('ENT0007', 'FAC0007', 'USR_LOGIST2', 'Envío Ambato', '2025-06-09 18:30:00', 1, 'ENT');
INSERT INTO public.entregas VALUES ('ENT0008', 'FAC0008', 'USR_LOGIST1', 'Envío Portoviejo', '2025-06-10 19:00:00', 1, 'ENT');
INSERT INTO public.entregas VALUES ('ENT0009', 'FAC0009', 'USR_LOGIST2', 'Despacho Cuenca', '2025-06-11 19:30:00', 1, 'ENT');
INSERT INTO public.entregas VALUES ('ENT0010', 'FAC0010', 'USR_LOGIST1', 'Envío Manta', '2025-06-12 20:00:00', 1, 'ENT');
INSERT INTO public.entregas VALUES ('ENT0011', 'FAC0011', 'USR_LOGIST2', 'Entrega corporativa Quito', '2025-06-18 15:00:00', 2, 'ENT');
INSERT INTO public.entregas VALUES ('ENT0012', 'FAC0012', 'USR_LOGIST1', 'Despacho mayorista Guayaquil', '2025-06-21 09:30:00', 2, 'ENT');


ALTER TABLE public.entregas ENABLE TRIGGER ALL;

--

-- Data for Name: proxent; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.proxent DISABLE TRIGGER ALL;

INSERT INTO public.proxent VALUES ('ENT0001', 'PROD0001', 10, 10, 'ENT');
INSERT INTO public.proxent VALUES ('ENT0002', 'PROD0002', 20, 20, 'ENT');
INSERT INTO public.proxent VALUES ('ENT0003', 'PROD0003', 10, 10, 'ENT');
INSERT INTO public.proxent VALUES ('ENT0004', 'PROD0004', 20, 20, 'ENT');
INSERT INTO public.proxent VALUES ('ENT0005', 'PROD0005', 20, 20, 'ENT');
INSERT INTO public.proxent VALUES ('ENT0006', 'PROD0006', 20, 20, 'ENT');
INSERT INTO public.proxent VALUES ('ENT0007', 'PROD0007', 10, 10, 'ENT');
INSERT INTO public.proxent VALUES ('ENT0008', 'PROD0008', 100, 100, 'ENT');
INSERT INTO public.proxent VALUES ('ENT0009', 'PROD0009', 20, 20, 'ENT');
INSERT INTO public.proxent VALUES ('ENT0010', 'PROD0010', 10, 10, 'ENT');
INSERT INTO public.proxent VALUES ('ENT0011', 'PROD0005', 200, 200, 'ENT');
INSERT INTO public.proxent VALUES ('ENT0011', 'PROD0007', 50, 50, 'ENT');
INSERT INTO public.proxent VALUES ('ENT0012', 'PROD0001', 50, 50, 'ENT');
INSERT INTO public.proxent VALUES ('ENT0012', 'PROD0020', 60, 60, 'ENT');


ALTER TABLE public.proxent ENABLE TRIGGER ALL;

--

-- -------------------
--       contabilidad
-- -------------------

-- Data for Name: asientos; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.asientos DISABLE TRIGGER ALL;

INSERT INTO public.asientos VALUES ('ASI00001', 'USR_CONTAB1', 'Asiento de apertura ejercicio fiscal 2025', '2025-01-01 08:00:00', 65000.00000, 65000.00000, 'MAY');
INSERT INTO public.asientos VALUES ('ASI00002', 'USR_CONTAB1', 'Compra OC0001 - proveedor tecnología', '2025-01-12 19:00:00', 16675.00000, 16675.00000, MAY);
INSERT INTO public.asientos VALUES ('ASI00003', 'USR_CONTAB1', 'Compra OC0002 - proveedor tecnología', '2025-01-17 19:00:00', 36800.00000, 36800.00000, MAY);
INSERT INTO public.asientos VALUES ('ASI00004', 'USR_CONTAB1', 'Compra OC0003 - proveedor tecnología', '2025-02-07 19:00:00', 1121.25000, 1121.25000, MAY);
INSERT INTO public.asientos VALUES ('ASI00005', 'USR_CONTAB1', 'Compra OC0004 - proveedor tecnología', '2025-02-22 19:00:00', 4312.50000, 4312.50000, MAY);
INSERT INTO public.asientos VALUES ('ASI00006', 'USR_CONTAB1', 'Compra OC0005 - proveedor tecnología', '2025-03-10 19:00:00', 13110.00000, 13110.00000, MAY);
INSERT INTO public.asientos VALUES ('ASI00007', 'USR_CONTAB2', 'Pago Rol de Pagos Mensual Mayo 2025 (15 emp.)', '2025-05-31 19:00:00', 17850.00000, 17850.00000, 'MAY');
INSERT INTO public.asientos VALUES ('ASI00008', 'USR_CONTAB2', 'Venta FAC0001 - mostrador', '2025-06-03 19:00:00', 2173.50000, 2173.50000, MAY);
INSERT INTO public.asientos VALUES ('ASI00009', 'USR_CONTAB2', 'Costo de venta FAC0001', '2025-06-03 20:00:00', 1450.00000, 1450.00000, MAY);
INSERT INTO public.asientos VALUES ('ASI00010', 'USR_CONTAB2', 'Venta FAC0002 - mostrador', '2025-06-04 19:00:00', 4807.00000, 4807.00000, MAY);
INSERT INTO public.asientos VALUES ('ASI00011', 'USR_CONTAB2', 'Costo de venta FAC0002', '2025-06-04 20:00:00', 3200.00000, 3200.00000, MAY);
INSERT INTO public.asientos VALUES ('ASI00012', 'USR_CONTAB1', 'Ajuste inventario AJU0001 sobrante', '2025-06-15 19:00:00', 11.00000, 11.00000, 'MAY');
INSERT INTO public.asientos VALUES ('ASI00013', 'USR_CONTAB1', 'Ajuste inventario AJU0002 merma', '2025-06-16 19:00:00', 2.55000, 2.55000, 'MAY');
INSERT INTO public.asientos VALUES ('ASI00014', 'USR_CONTAB2', 'Venta corporativa FAC0011', '2025-06-18 17:30:00', 1840.00000, 1840.00000, MAY);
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
INSERT INTO public.ctaxasi VALUES ('ASI00002', 1, '1.01.03.01', 14500.00000, 0.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00002', 2, '1.01.05.01', 2175.00000, 0.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00002', 3, '2.01.03.01', 0.00000, 16675.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00003', 1, '1.01.03.01', 32000.00000, 0.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00003', 2, '1.01.05.01', 4800.00000, 0.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00003', 3, '2.01.03.01', 0.00000, 36800.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00004', 1, '1.01.03.01', 975.00000, 0.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00004', 2, '1.01.05.01', 146.25000, 0.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00004', 3, '2.01.03.01', 0.00000, 1121.25000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00005', 1, '1.01.03.01', 3750.00000, 0.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00005', 2, '1.01.05.01', 562.50000, 0.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00005', 3, '2.01.03.01', 0.00000, 4312.50000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00006', 1, '1.01.03.01', 11400.00000, 0.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00006', 2, '1.01.05.01', 1710.00000, 0.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00006', 3, '2.01.03.01', 0.00000, 13110.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00007', 1, '5.02.01', 17050.00000, 0.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00007', 2, '5.02.02', 800.00000, 0.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00007', 3, '2.01.07.02', 0.00000, 1611.22500, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00007', 4, '1.01.01.02', 0.00000, 16238.77500, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00008', 1, '1.01.01.01', 2173.50000, 0.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00008', 2, '4.01.01', 0.00000, 1890.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00008', 3, '2.01.07.01', 0.00000, 283.50000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00009', 1, '5.01.01', 1450.00000, 0.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00009', 2, '1.01.03.01', 0.00000, 1450.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00010', 1, '1.01.01.01', 4807.00000, 0.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00010', 2, '4.01.01', 0.00000, 4180.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00010', 3, '2.01.07.01', 0.00000, 627.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00011', 1, '5.01.01', 3200.00000, 0.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00011', 2, '1.01.03.01', 0.00000, 3200.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00012', 1, '1.01.03.01', 11.00000, 0.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00012', 2, '5.02.03', 0.00000, 11.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00013', 1, '5.02.03', 2.55000, 0.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00013', 2, '1.01.03.01', 0.00000, 2.55000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00014', 1, '1.01.01.01', 1840.00000, 0.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00014', 2, '4.01.01', 0.00000, 1600.00000, 'ACT');
INSERT INTO public.ctaxasi VALUES ('ASI00014', 3, '2.01.07.01', 0.00000, 240.00000, 'ACT');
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

INSERT INTO public.bonificaciones VALUES ('BON001', '5.02.01', 'Comisión por ventas mensual', 'PORC', 5.00000, 'ACT');
INSERT INTO public.bonificaciones VALUES ('BON002', '5.02.01', 'Bono por puntualidad', 'FIJO', 50.00000, 'ACT');
INSERT INTO public.bonificaciones VALUES ('BON003', '5.02.01', 'Horas suplementarias 50%', 'FIJO', 30.00000, 'ACT');
INSERT INTO public.bonificaciones VALUES ('BON004', '5.02.01', 'Horas extraordinarias 100%', 'FIJO', 45.00000, 'ACT');
INSERT INTO public.bonificaciones VALUES ('BON005', '5.02.02', 'Bono de alimentación', 'FIJO', 80.00000, 'ACT');
INSERT INTO public.bonificaciones VALUES ('BON006', '5.02.01', 'Bono por desempeño', 'FIJO', 60.00000, 'ACT');
INSERT INTO public.bonificaciones VALUES ('BON007', '5.02.01', 'Comisión venta corporativa', 'PORC', 3.00000, 'ACT');
INSERT INTO public.bonificaciones VALUES ('BON008', '5.02.01', 'Bono por meta mensual', 'FIJO', 100.00000, 'ACT');
INSERT INTO public.bonificaciones VALUES ('BON009', '5.02.02', 'Bono de transporte', 'FIJO', 35.00000, 'ACT');
INSERT INTO public.bonificaciones VALUES ('BON010', '5.02.01', 'Bono por antigüedad', 'FIJO', 40.00000, 'ACT');
INSERT INTO public.bonificaciones VALUES ('BON011', '5.02.01', 'Incentivo por capacitación', 'FIJO', 25.00000, 'ACT');
INSERT INTO public.bonificaciones VALUES ('BON012', '5.02.01', 'Bono nocturno', 'FIJO', 20.00000, 'ACT');
INSERT INTO public.bonificaciones VALUES ('BON013', '5.02.01', 'Comisión servicio técnico', 'PORC', 4.00000, 'ACT');
INSERT INTO public.bonificaciones VALUES ('BON014', '5.02.01', 'Bono por referidos', 'FIJO', 30.00000, 'ACT');
INSERT INTO public.bonificaciones VALUES ('BON015', '5.02.02', 'Bono festivo trabajado', 'FIJO', 50.00000, 'ACT');
INSERT INTO public.bonificaciones VALUES ('BON016', '5.02.01', 'Bono por inventario', 'FIJO', 25.00000, 'ACT');
INSERT INTO public.bonificaciones VALUES ('BON017', '5.02.01', 'Incentivo tienda', 'FIJO', 45.00000, 'ACT');
INSERT INTO public.bonificaciones VALUES ('BON018', '5.02.01', 'Bono por cobertura', 'FIJO', 35.00000, 'ACT');
INSERT INTO public.bonificaciones VALUES ('BON019', '5.02.01', 'Comisión accesorios', 'PORC', 2.00000, 'ACT');
INSERT INTO public.bonificaciones VALUES ('BON020', '5.02.01', 'Bono especial anual', 'FIJO', 150.00000, 'ACT');


ALTER TABLE public.bonificaciones ENABLE TRIGGER ALL;

-- Data for Name: descuentos; Type: TABLE DATA; Schema: public; Owner: -
--

ALTER TABLE public.descuentos DISABLE TRIGGER ALL;

INSERT INTO public.descuentos VALUES ('DES001', '2.01.07.02', 'Aporte personal IESS (9.45%)', 'PORC', 9.45000, 'ACT');
INSERT INTO public.descuentos VALUES ('DES002', '2.01.07.03', 'Anticipo quincenal de sueldo', 'FIJO', 200.00000, 'ACT');
INSERT INTO public.descuentos VALUES ('DES003', '2.01.07.02', 'Préstamo quirografario IESS', 'FIJO', 115.50000, 'ACT');
INSERT INTO public.descuentos VALUES ('DES004', '2.01.07.03', 'Multa por atraso', 'FIJO', 15.00000, 'ACT');
INSERT INTO public.descuentos VALUES ('DES005', '2.01.07.03', 'Seguro médico privado', 'FIJO', 25.00000, 'ACT');
INSERT INTO public.descuentos VALUES ('DES006', '2.01.07.03', 'Préstamo interno empresa', 'FIJO', 80.00000, 'ACT');
INSERT INTO public.descuentos VALUES ('DES007', '2.01.07.03', 'Consumo en tienda', 'FIJO', 30.00000, 'ACT');
INSERT INTO public.descuentos VALUES ('DES008', '2.01.07.02', 'Préstamo hipotecario IESS', 'FIJO', 150.00000, 'ACT');
INSERT INTO public.descuentos VALUES ('DES009', '2.01.07.03', 'Falta injustificada', 'FIJO', 40.00000, 'ACT');
INSERT INTO public.descuentos VALUES ('DES010', '2.01.07.03', 'Póliza de responsabilidad', 'FIJO', 10.00000, 'ACT');
INSERT INTO public.descuentos VALUES ('DES011', '2.01.07.03', 'Descuento por parqueo', 'FIJO', 12.00000, 'ACT');
INSERT INTO public.descuentos VALUES ('DES012', '2.01.07.03', 'Comisariato', 'FIJO', 60.00000, 'ACT');
INSERT INTO public.descuentos VALUES ('DES013', '2.01.07.03', 'Cuota sindicato', 'FIJO', 5.00000, 'ACT');
INSERT INTO public.descuentos VALUES ('DES014', '2.01.07.02', 'Extensión de salud IESS', 'FIJO', 20.00000, 'ACT');
INSERT INTO public.descuentos VALUES ('DES015', '2.01.07.03', 'Descuento celular empresa', 'FIJO', 18.00000, 'ACT');
INSERT INTO public.descuentos VALUES ('DES016', '2.01.07.03', 'Ajuste inventario a cargo', 'FIJO', 50.00000, 'ACT');
INSERT INTO public.descuentos VALUES ('DES017', '2.01.07.03', 'Uniforme', 'FIJO', 8.00000, 'ACT');
INSERT INTO public.descuentos VALUES ('DES018', '2.01.07.03', 'Capacitación externa', 'FIJO', 35.00000, 'ACT');
INSERT INTO public.descuentos VALUES ('DES019', '2.01.07.03', 'Sanción administrativa', 'FIJO', 25.00000, 'ACT');
INSERT INTO public.descuentos VALUES ('DES020', '2.01.07.03', 'Otro descuento', 'FIJO', 10.00000, 'ACT');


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

INSERT INTO public.logs VALUES ('LOG000001', '2026-11-29 08:15:00', 'admin', 'INSERT', 'productos', 'Producto PROD0001 registrado');
INSERT INTO public.logs VALUES ('LOG000002', '2026-11-29 09:20:00', 'admin', 'UPDATE', 'productos', 'Precio actualizado para PROD0002');
INSERT INTO public.logs VALUES ('LOG000003', '2026-11-29 10:05:00', 'sistema', 'DELETE', 'facturas', 'Factura FAC0001 anulada por error');
INSERT INTO public.logs VALUES ('LOG000004', '2026-11-29 11:30:00', 'admin', 'APROBAR', 'compras', 'Compra OC0001 aprobada');
INSERT INTO public.logs VALUES ('LOG000005', '2026-11-29 12:45:00', 'admin', 'ANULAR', 'facturas', 'Factura FAC0002 anulada');
INSERT INTO public.logs VALUES ('LOG000006', '2026-11-30 08:10:00', 'sistema', 'INSERT', 'cuentas', 'Cuenta 1.01.01.01 creada');
INSERT INTO public.logs VALUES ('LOG000007', '2026-11-30 09:00:00', 'admin', 'UPDATE', 'cuentas', 'Descripcion de cuenta actualizada');
INSERT INTO public.logs VALUES ('LOG000008', '2026-11-30 09:45:00', 'admin', 'DELETE', 'productos', 'Producto PROD0003 dado de baja');


ALTER TABLE public.logs ENABLE TRIGGER ALL;

--

-- Fin de datos
