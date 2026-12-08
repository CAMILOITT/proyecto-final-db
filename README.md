# Proyecto final

Aplicacion de escritorio Java Swing con PostgreSQL para la gestion comercial.

El esquema de la base de datos esta en `sql/creacion.sql` y los datos de ejemplo en
`sql/datos.sql`. En una base nueva, ejecutar los scripts en este orden:

1. `sql/creacion.sql`
2. `sql/datos.sql`
3. `sql/bodegas.sql`
4. `sql/ordenes_compra_sp.sql`

Para una base ya creada, `sql/normalizar_pagos_y_cuentas_bancarias.sql` agrega el
catalogo de formas de pago y las tablas normalizadas de bancos/cuentas bancarias.
La migracion conserva las descripciones existentes de Cuentas y solo asocia formas
de pago a facturas antiguas cuando el valor puede reconocerse sin ambiguedad.

Los dos ultimos son scripts de actualizacion re-ejecutables. `bodegas.sql` agrega la
bodega y las columnas de entrega; el script de compras instala las vistas, funciones
y procedimientos que encapsulan sus consultas y operaciones transaccionales. No
ejecutar `sql/backup.sql` como parte de esta secuencia: es un volcado historico que
incluye datos y definiciones anteriores.

Las operaciones de crear, editar, consultar, aprobar y anular una orden, y las
consultas auxiliares de catalogos de Compras, se invocan desde JDBC mediante
`CallableStatement`. La creacion siempre comienza en estado `ABI`; la aprobacion o
anulacion se realiza despues como una transicion separada. Cada llamada valida el
estado y los datos en PostgreSQL; las operaciones sobre cabecera, detalle, stock y
bitacora se ejecutan atomicamente en la transaccion de la base.

`sql/rubrica_oc_sp.sql` instala unicamente vistas e indices de reportes. Ejecutarlo
despues de los cuatro scripts anteriores solo cuando se necesiten esos informes; no
reemplaza las funciones ni los procedimientos de compras.
