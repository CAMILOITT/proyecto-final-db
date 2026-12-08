# RÚBRICA DE EVALUACIÓN: DEFENSA PRÁCTICA DE CRUDs CABECERA-DETALLE CON PROCEDIMIENTOS ALMACENADOS Y FUNCIONES EN BD

**Evaluación de Desarrollo de Aplicaciones Cliente-Servidor (RdA3: Java Swing / JDBC / DBMS)**

---

## 1. Especificación del Dominio y Reglas Transaccionales de la Orden de Compra (OC)

La evaluación práctica exige la defensa de un módulo transaccional de Orden de Compra (OC) estructurado mediante el modelo relacional de dos capas (Cabecera ORDEN_COMPRA y Detalle DETALLE_OC). Las operaciones CRUD deben ser gestionadas íntegramente desde la base de datos a través de Procedimientos Almacenados (Stored Procedures) y Funciones (PL/pgSQL, T-SQL o PL/SQL), invocados desde botones en Java Swing mediante `java.sql.CallableStatement`. Cada operación debe cumplir con las restricciones de integridad relacional, consistencia de estado y propiedades ACID.

| Operación | Componente UI (Botón) | Objeto en Base de Datos | Restricciones de Integridad, Consistencia y ACID |
| --- | --- | --- | --- |
| **1. Crear OC** | [ Guardar / Crear OC ] | PROCEDURE / FUNCTION `sp_crear_orden_compra` | **Integridad:** Claves foráneas válidas (`id_Proveedor` existe y `ESTADO_PRV = 'ACT'`, `id_Producto` existe). Clave primaria autogenerada única.<br>**Consistencia:** Estado inicial obligatorio en `'ABI'` (Abierto). Cantidades > 0 y precios unitarios >= 0. Subtotal e IVA inicializados.<br>**ACID (Atomicidad):** Si falla la inserción de un ítem del detalle, la transacción ejecuta ROLLBACK total devolviendo el estado previo. |
| **2. Ver / Consultar OC** | [ Ver / Detalles OC ] | FUNCTION ... RETURNS TABLE `fn_consultar_orden_compra` | **Integridad:** Enlace relacional entre ORDEN_COMPRA, DETALLE_OC, PROVEEDORES y PRODUCTOS.<br>**Consistencia:** Cálculo exacto en tiempo de ejecución de Subtotal, IVA (15%) y Total a Pagar.<br>**ACID (Aislamiento):** Lectura de datos confirmados (Read Committed) sin bloquear operaciones concurrentes. |
| **3. Anular OC** | [ Anular OC ] | PROCEDURE / FUNCTION `sp_anular_orden_compra` | **Integridad:** Borrado lógico obligatorio. Transición de estado a `'ANU'`.<br>**Consistencia (Regla de Estado):** Solo se puede anular si la OC está en estado `'ABI'`. Si está en `'APR'` (Aprobada) o `'ANU'`, la función genera una excepción explícita impidiendo la modificación.<br>**ACID:** Actualización atómica de cabecera e ítems de detalle asociados. |
| **4. Aprobar OC** | [ Aprobar OC ] | PROCEDURE / FUNCTION `sp_aprobar_orden_compra` | **Integridad:** Verificación obligatoria de al menos un detalle válido registrado antes de cerrar la orden.<br>**Consistencia:** Transición irreversible `'ABI' -> 'APR'`. Disparo automático del incremento de stock en PRODUCTOS y/o registro de obligación contable por pagar.<br>**ACID (Durabilidad & Atomicidad):** Persistencia definitiva en disco con registro de auditoría en la tabla LOG. |

---

## 2. Matriz de Evaluación Cuantitativa y Cualitativa (Rúbrica)

La siguiente matriz establece los criterios de desempeño para la calificación de la defensa técnica individual frente al docente. La puntuación total asignada es de **100 Puntos** (o su equivalente proporcional sobre 10 Puntos).

| Criterio de Evaluación | Ponderación | Excelente (100%) | Bueno (80%) | Aceptable (50%) | Deficiente / No Presenta (0%) |
| --- | --- | --- | --- | --- | --- |
| **1. Arquitectura en BD (Stored Procedures / Functions)** | 20% | Diseña e implementa procedimientos/funciones almacenadas en el DBMS (PL/pgSQL, T-SQL o PL/SQL) encauzando el 100% de las operaciones CRUD de la OC sin incrustar SQL en el cliente. | Implementa los procedimientos/funciones para las operaciones principales, pero deja alguna consulta menor (ej. listado simple) con SQL incrustado. | Crea procedimientos almacenados incompletos o con fallas en la declaración de parámetros IN/OUT o tipos de retorno (RETURNS TABLE). | No presenta procedimientos ni funciones en el DBMS. Ejecuta consultas directamente desde la interfaz. |
| **2. Operación 'Crear OC' (Transacción & ACID)** | 15% | La función/procedimiento crea la cabecera y recorre/inserta los ítems de detalle dentro de un bloque transaccional atómico. Valida FKs activas y revierte (ROLLBACK) si ocurre cualquier error. | Registra cabecera y detalles en el SP, pero no gestiona adecuadamente las excepciones o el ROLLBACK explícito ante un fallo en un ítem intermedio. | Inserción separada e independiente de cabecera y detalle desde el cliente Java, sin garantía de atomicidad. | La creación de la OC no guarda el detalle o genera inconsistencias graves en la base de datos. |
| **3. Operaciones 'Anular OC' y 'Aprobar OC' (Control de Estados)** | 20% | Implementa la máquina de estados estricta (`'ABI' -> 'APR'` o `'ABI' -> 'ANU'`). El SP valida que una OC aprobada o anulada jamás pueda modificarse o anularse de nuevo, disparando afectaciones de stock. | Ejecuta el cambio de estado a `'APR'` y `'ANU'`, pero las validaciones de bloqueo para estados ya cerrados son incompletas o se realizan en Java y no en el DBMS. | Cambia el estado en la tabla pero omite la afectación de existencias/asientos contables o permite anular OCs previamente aprobadas. | No implementa la lógica de cambio de estados o utiliza borrado físico (`DELETE FROM`) violando la integridad relacional. |
| **4. Consulta y Cálculo de Totales ('Ver OC')** | 10% | Recupera la cabecera y el detalle mediante funciones que retornan conjuntos de datos (RETURNS TABLE o cursores), presentando Subtotal, IVA (15%) y Total recalculados de forma consistente. | Visualiza la cabecera y el detalle correctamente, pero los totales son calculados únicamente en el cliente Java y no validados contra el DBMS. | La consulta muestra datos pero tiene problemas de formato, omite campos clave o no recalcula los totales adecuadamente. | No logra cargar los detalles asociados a una cabecera seleccionada. |
| **5. Integración JDBC en Java (CallableStatement)** | 15% | Asocia cada botón Swing ([Guardar], [Aprobar], [Anular]) a llamadas mediante `java.sql.CallableStatement` (`{call sp_...()}` o `SELECT * FROM fn_...()`), pasando parámetros de forma segura. | Invoca los SPs desde los botones Swing usando CallableStatement, pero comete errores leves en la gestión de tipos de datos o cierre de recursos JDBC. | Utiliza PreparedStatement o Statement convencional enviando cadenas de texto en lugar de CallableStatement. | No conecta los botones Swing con la base de datos o presenta errores de sintaxis que impiden la ejecución. |
| **6. Defensa Oral, Argumentación ACID e Integridad** | 20% | Explica con soltura la diferencia entre atomicidad, consistencia, aislamiento y durabilidad en la OC; justifica el uso de SPs para la seguridad y demuestra en vivo la captura de excepciones. | Explica el flujo del programa y el funcionamiento de los SPs, pero muestra vacíos menores al justificar el comportamiento de la transacción o las propiedades ACID. | Responde a preguntas básicas sobre el código Java, pero no comprende la lógica interna de las funciones creadas en el DBMS. | No logra justificar la solución presentada ni responder a las preguntas del docente sobre el proyecto. |

---

## 3. Ficha de Evaluación Individual para el Docente

Formato impreso oficial para el registro individual de notas y observaciones durante la defensa práctica del laboratorio.

| Estudiante: | __________________________________________ | Fecha: | ____ / ____ / ________ |
|---|---|---|---|
| **Asignatura / RdA:** | Bases de Datos I / RdA3 | **DBMS:** | [  ] Postgres  [  ] MySQL  [  ] Oracle |

| Dimensión Evaluada | Puntaje Máximo | Puntaje Obtenido | Observaciones Técnicas |
| --- | --- | --- | --- |
| 1. Arquitectura en BD (Stored Procedures / Functions) | 20 pts | | |
| 2. Transaccionalidad en Crear OC (ACID / Rollback) | 15 pts | | |
| 3. Máquina de Estados (Aprobar / Anular) | 20 pts | | |
| 4. Consulta y Consistencia (Ver OC / Recálculo) | 10 pts | | |
| 5. Invocación JDBC (CallableStatement en Java) | 15 pts | | |
| 6. Sustentación Oral y Propiedades ACID | 20 pts | | |
| **CALIFICACIÓN TOTAL** | **100 pts** | | |

---

_________________________________________
**Firma del Docente Evaluador**
