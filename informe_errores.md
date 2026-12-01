# Informe breve de errores

Pruebas realizadas interactuando con la aplicación en ejecución.

## Errores encontrados

1. **Ajustes de inventario acepta cantidad vacía:** en `Inventarios > Ajustes`, al pulsar `Agregar` sin ingresar cantidad, se agrega automáticamente una unidad y aumenta el stock. Debería mostrar una validación.

2. **Facturas acepta cantidad vacía:** en `Ventas > Facturas`, al pulsar `Agregar` con la cantidad vacía, se agrega automáticamente una unidad al detalle. Debería impedirlo y solicitar la cantidad.

3. **Solapamiento en Rol de pago:** el campo `Buscar rol` se superpone con los botones `Buscar` y `Agregar/Calcular`; el texto del botón queda cortado y dificulta su uso.

4. **Tablas con información truncada:** en varios listados (`Clientes`, `Proveedores`, `Empleados` y `Cuentas`) los encabezados y valores aparecen cortados por el ancho de las columnas, ocultando información relevante.

