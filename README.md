# Proyecto final

Aplicacion de escritorio Java Swing con PostgreSQL para la gestion comercial.

El esquema de la base de datos esta en `sql/creacion.sql` y los datos de ejemplo en
`sql/datos.sql`. Para actualizar una base existente con bodegas y fechas de entrega
en compras, ejecutar `sql/bodegas.sql`. Antes de abrir el modulo de compras, ejecutar
tambien `sql/ordenes_compra_sp.sql` para instalar las funciones y procedimientos
que utiliza la aplicacion. Ambos scripts se pueden volver a ejecutar.
