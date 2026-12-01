
table cargos (
  carcodigo varchar(12) not null,
  carnombre varchar(80),
  carestado char(3),
  primary key (carcodigo)
) engine=innodb default charset=utf8mb4;

table clientes (
  clicodigo varchar(12) not null,
  clinombre varchar(100),
  cliidentificacion varchar(15),
  clidireccion varchar(150),
  clitelefono varchar(15),
  cliemail varchar(80),
  clitipo char(3),
  cliestado char(3),
  primary key (clicodigo)
) engine=innodb default charset=utf8mb4;

create table departamentos (
  depcodigo varchar(12) not null,
  depnombre varchar(60),
  depestado char(3),
  primary key (depcodigo)
) engine=innodb default charset=utf8mb4;

create table productos (
  prodcodigo varchar(12) not null,
  prodnombre varchar(100),
  produnidadcompra varchar(10),
  produnidadventa varchar(10),
  prodcosto decimal(10,2),
  prodprecio decimal(10,2),
  prodstock decimal(10,2),
  prodestado char(3),
  primary key (prodcodigo)
) engine=innodb default charset=utf8mb4;

create table proveedores (
  provcodigo varchar(10) not null,
  provrazonsocial varchar(100),
  provruc varchar(13),
  provdireccion varchar(150),
  provtelefono varchar(15),
  provemail varchar(80),
  provtipo char(3),
  provestado char(3),
  primary key (provcodigo)
) engine=innodb default charset=utf8mb4;

create table cuentas_contables (
  cuencodigo varchar(12) not null,
  cuennombre varchar(80),
  cuentipo varchar(20),
  cuenestado char(3),
  primary key (cuencodigo)
) engine=innodb default charset=utf8mb4;

create table empleado (
  empcodigo varchar(12) not null,
  depcodigo varchar(12),
  carcodigo varchar(12),
  empcedula varchar(15),
  empapellido varchar(60),
  empnombre varchar(60),
  empfechanacimiento datetime,
  empsexo char(1),
  empsueldo decimal(10,2),
  empestado char(3),
  primary key (empcodigo),
  index es_constituido_fk (depcodigo),
  index se_asigna_cargo_fk (carcodigo),
  constraint fk_empleado_departamento foreign key (depcodigo) references departamentos (depcodigo),
  constraint fk_empleado_cargo foreign key (carcodigo) references cargos (carcodigo)
) engine=innodb default charset=utf8mb4;

create table orden_compra (
  occodigo varchar(12) not null,
  empcodigo varchar(12),
  provcodigo varchar(10),
  ocfecha datetime,
  ocsubtotal decimal(10,2),
  ociva decimal(10,2),
  octotal decimal(10,2),
  ocestado char(3),
  primary key (occodigo),
  index registra_ordenes_fk (empcodigo),
  index se_asigna_prov_fk (provcodigo),
  constraint fk_oc_empleado foreign key (empcodigo) references empleado (empcodigo),
  constraint fk_oc_proveedor foreign key (provcodigo) references proveedores (provcodigo)
) engine=innodb default charset=utf8mb4;

create table detalle_orden_compra (
  dtoccodigo varchar(12) not null,
  prodcodigo varchar(12),
  occodigo varchar(12),
  dtoccantidad decimal(10,2),
  dtocprecio decimal(10,2),
  dtocunidad varchar(10),
  primary key (dtoccodigo),
  index detalla_ordendecompra_fk (occodigo),
  index tienen_varios_fk (prodcodigo),
  constraint fk_detoc_oc foreign key (occodigo) references orden_compra (occodigo),
  constraint fk_detoc_producto foreign key (prodcodigo) references productos (prodcodigo)
) engine=innodb default charset=utf8mb4;

create table recepcion (
  reccodigo varchar(12) not null,
  occodigo varchar(12),
  empcodigo varchar(12),
  recfecha datetime,
  recestado char(3),
  primary key (reccodigo),
  index es_registrada_fk (occodigo),
  index confirma_ingreso_fk (empcodigo),
  constraint fk_recepcion_oc foreign key (occodigo) references orden_compra (occodigo),
  constraint fk_recepcion_empleado foreign key (empcodigo) references empleado (empcodigo)
) engine=innodb default charset=utf8mb4;

create table detalle_recepcion (
  detreccodigo varchar(12) not null,
  reccodigo varchar(12),
  prodcodigo varchar(12),
  detreccantidad decimal(10,2),
  primary key (detreccodigo),
  index corresponde_producto_rec_fk (prodcodigo),
  index detalla_recepcion_fk (reccodigo),
  constraint fk_detrec_recepcion foreign key (reccodigo) references recepcion (reccodigo),
  constraint fk_detrec_producto foreign key (prodcodigo) references productos (prodcodigo)
) engine=innodb default charset=utf8mb4;

create table asistencias (
  asicodigo varchar(12) not null,
  empcodigo varchar(12),
  asifecha datetime,
  asitipo varchar(15),
  primary key (asicodigo),
  index registra_asistencias_fk (empcodigo),
  constraint fk_asistencias_empleado foreign key (empcodigo) references empleado (empcodigo)
) engine=innodb default charset=utf8mb4;

create table cargas_familiares (
  carfamcodigo varchar(10) not null,
  empcodigo varchar(12),
  carfamnombre varchar(60),
  carfamparentesco varchar(30),
  carfamestado char(3),
  primary key (carfamcodigo),
  index corresponde_cargas_fk (empcodigo),
  constraint fk_cargas_empleado foreign key (empcodigo) references empleado (empcodigo)
) engine=innodb default charset=utf8mb4;

create table historial_cargo (
  histcodigo varchar(12) not null,
  empcodigo varchar(12),
  carcodigo varchar(12),
  histfechainicio datetime,
  histfechafin datetime,
  primary key (histcodigo),
  index almacena_cargo_fk (empcodigo),
  index describe_cargo_fk (carcodigo),
  constraint fk_historial_empleado foreign key (empcodigo) references empleado (empcodigo),
  constraint fk_historial_cargo foreign key (carcodigo) references cargos (carcodigo)
) engine=innodb default charset=utf8mb4;

create table rol_pagos (
  rolcodigo varchar(12) not null,
  empcodigo varchar(12),
  rolanio int,
  rolmes int,
  rolneto decimal(10,2),
  rolestado char(3),
  primary key (rolcodigo),
  index registra_rol_fk (empcodigo),
  constraint fk_rol_empleado foreign key (empcodigo) references empleado (empcodigo)
) engine=innodb default charset=utf8mb4;

create table detalle_rolpagos (
  detrolcodigo varchar(12) not null,
  rolcodigo varchar(12),
  detrolconcepto varchar(150),
  detroltipo varchar(10),
  detrolvalor decimal(10,2),
  primary key (detrolcodigo),
  index detalla_rol_fk (rolcodigo),
  constraint fk_detrol_rol foreign key (rolcodigo) references rol_pagos (rolcodigo)
) engine=innodb default charset=utf8mb4;

create table factura (
  faccodigo varchar(12) not null,
  empcodigo varchar(12),
  clicodigo varchar(12),
  facfecha datetime,
  facsubtotal decimal(10,2),
  faciva decimal(10,2),
  factotal decimal(10,2),
  facestado char(3),
  primary key (faccodigo),
  index corresponde_facturas_fk (clicodigo),
  index registra_facturas_fk (empcodigo),
  constraint fk_factura_cliente foreign key (clicodigo) references clientes (clicodigo),
  constraint fk_factura_empleado foreign key (empcodigo) references empleado (empcodigo)
) engine=innodb default charset=utf8mb4;

create table detalle_factura (
  detfaccodigo varchar(12) not null,
  faccodigo varchar(12),
  prodcodigo varchar(12),
  detfaccantidad decimal(10,2),
  detfacprecio decimal(10,2),
  primary key (detfaccodigo),
  index describe_factura_fk (faccodigo),
  index corresponde_producto_fac_fk (prodcodigo),
  constraint fk_detfac_factura foreign key (faccodigo) references factura (faccodigo),
  constraint fk_detfac_producto foreign key (prodcodigo) references productos (prodcodigo)
) engine=innodb default charset=utf8mb4;

create table entrega (
  entcodigo varchar(12) not null,
  empcodigo varchar(12),
  faccodigo varchar(12),
  entfecha datetime,
  entestado char(3),
  primary key (entcodigo),
  index corresponde_entrega_fk (faccodigo),
  index registra_entrega_fk (empcodigo),
  constraint fk_entrega_factura foreign key (faccodigo) references factura (faccodigo),
  constraint fk_entrega_empleado foreign key (empcodigo) references empleado (empcodigo)
) engine=innodb default charset=utf8mb4;

create table detalle_entrega (
  detencodigo varchar(12) not null,
  entcodigo varchar(12),
  prodcodigo varchar(12),
  detencantidad decimal(10,2),
  primary key (detencodigo),
  index describe_entrega_fk (entcodigo),
  index corresponde_producto_ent_fk (prodcodigo),
  constraint fk_detent_entrega foreign key (entcodigo) references entrega (entcodigo),
  constraint fk_detent_producto foreign key (prodcodigo) references productos (prodcodigo)
) engine=innodb default charset=utf8mb4;

create table ajuste_inventario (
  ajucodigo varchar(12) not null,
  empcodigo varchar(12),
  ajufecha datetime,
  ajumotivo varchar(100),
  ajuestado char(3),
  primary key (ajucodigo),
  index ajusta_inventario_fk (empcodigo),
  constraint fk_ajuste_empleado foreign key (empcodigo) references empleado (empcodigo)
) engine=innodb default charset=utf8mb4;

create table detalle_ajuste (
  detajcodigo varchar(12) not null,
  ajucodigo varchar(12),
  prodcodigo varchar(12),
  detajcantidad decimal(10,2),
  primary key (detajcodigo),
  index describe_detalles_fk (prodcodigo),
  index tiene_detalles_fk (ajucodigo),
  constraint fk_detaj_ajuste foreign key (ajucodigo) references ajuste_inventario (ajucodigo),
  constraint fk_detaj_producto foreign key (prodcodigo) references productos (prodcodigo)
) engine=innodb default charset=utf8mb4;

create table asiento_contable (
  asientocodigo varchar(12) not null,
  ajucodigo varchar(12),
  occodigo varchar(12),
  rolcodigo varchar(12),
  faccodigo varchar(12),
  entcodigo varchar(12),
  asientofecha datetime,
  asientodescripcion varchar(150),
  asienestado char(3),
  primary key (asientocodigo),
  index corresponde_asiento_aju_fk (ajucodigo),
  index corresponde_asiento_oc_fk (occodigo),
  index registra_asientocontable_fk (entcodigo),
  index se_asigna_asientoc_fk (rolcodigo),
  index se_asigna_fac_fk (faccodigo),
  constraint fk_asiento_ajuste foreign key (ajucodigo) references ajuste_inventario (ajucodigo),
  constraint fk_asiento_oc foreign key (occodigo) references orden_compra (occodigo),
  constraint fk_asiento_rol foreign key (rolcodigo) references rol_pagos (rolcodigo),
  constraint fk_asiento_factura foreign key (faccodigo) references factura (faccodigo),
  constraint fk_asiento_entrega foreign key (entcodigo) references entrega (entcodigo)
) engine=innodb default charset=utf8mb4;

create table detalle_asiento_contable (
  detasicodigo varchar(12) not null,
  asientocodigo varchar(12),
  cuencodigo varchar(12),
  detasidebe decimal(10,2),
  detasihaber decimal(10,2),
  primary key (detasicodigo),
  index detalla_asiento_fk (asientocodigo),
  index usa_cuenta_contable_fk (cuencodigo),
  constraint fk_detasi_asiento foreign key (asientocodigo) references asiento_contable (asientocodigo),
  constraint fk_detasi_cuenta foreign key (cuencodigo) references cuentas_contables (cuencodigo)
) engine=innodb default charset=utf8mb4;
INSERT INTO logs (id_log, log_fecha, log_usuario, log_accion, log_tabla, log_detalle) VALUES
('LOG000001', '2026-11-29 08:15:00', 'admin', 'INSERT', 'productos', 'Producto PROD000001 creado'),
('LOG000002', '2026-11-29 09:20:00', 'admin', 'UPDATE', 'productos', 'Precio actualizado para PROD000002'),
('LOG000003', '2026-11-29 10:05:00', 'sistema', 'DELETE', 'facturas', 'Factura FAC000001 anulada por error'),
('LOG000004', '2026-11-29 11:30:00', 'admin', 'APROBAR', 'compras', 'Compra OC000001 aprobada'),
('LOG000005', '2026-11-29 12:45:00', 'admin', 'ANULAR', 'facturas', 'Factura FAC000002 anulada'),
('LOG000006', '2026-11-30 08:10:00', 'sistema', 'INSERT', 'cuentas', 'Cuenta CTA000001 creada'),
('LOG000007', '2026-11-30 09:00:00', 'admin', 'UPDATE', 'cuentas', 'Descripcion de cuenta actualizada'),
('LOG000008', '2026-11-30 09:45:00', 'admin', 'DELETE', 'productos', 'Producto PROD000003 eliminado');
