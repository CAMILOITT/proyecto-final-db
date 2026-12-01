# AGENTS.md

## Contexto y alcance

- Proyecto final de BD: app de escritorio para un comercio de alimentos no perecibles, Java Swing + PostgreSQL.
- El repo es un esqueleto NetBeans: `src/proyectofinal/ProyectoFinal.java` tiene el `main` vacío. Las carpetas de arquitectura ya existen; solo `Resources/icons` tiene archivos.
- Por ahora: sin tests, sin menú/panel de inicio y sin login/contraseñas. No agregarlos sin pedido explícito.
- Textos de interfaz y mensajes en español.

## Estructura (respetar mayúsculas)

- `src/proyectofinal/Repositories/`: DAOs y SQL. Aquí van las consultas tipo DAO.
- `src/proyectofinal/Utils/`: `Validaciones`, `Iconos`, `Mensajes`, generador de IDs y helpers. Sin lógica de negocio.
- `src/proyectofinal/config/`: conexión y configuración de la base de datos.
- `src/proyectofinal/Controladores/`: controladores finos entre Views y Repositories; no duplicar SQL.
- `src/proyectofinal/Views/`: pantallas Swing.
- `src/proyectofinal/Widgets/`: componentes reutilizables (botones con icono, tablas, diálogos).
- `src/proyectofinal/Resources/icons/`: PNG de Fluent Emoji (MIT); conservar `LICENSE.txt`. Escalar a 16/24 px en `Iconos`.
- Los paquetes distinguen mayúsculas: usar `proyectofinal.Views`, `proyectofinal.Utils`, etc.; no crear `views`/`utils` en minúscula.

## Build

- NetBeans + Ant, no Maven/Gradle. Main: `proyectofinal.ProyectoFinal`; configuración en `nbproject/project.properties`.
- `mise.toml` fija Java 26.0.2.1+1. El `java` global es 17: ejecutar los builds con `mise exec -- ...` o seleccionar en NetBeans el JDK que devuelve `mise which java`.
- `ant` no está en PATH. Compilar: `mise exec -- "C:\Program Files\Apache NetBeans\extide\ant\bin\ant.bat" compile` (también `run`, `jar`, `clean`).
- Sin gestor de dependencias ni driver JDBC configurado (`javac.classpath` vacío): agregar `postgresql-*.jar` en Libraries antes de conectar.
- No editar `nbproject/build-impl.xml` (generado); personalizar `build.xml`/`project.properties`. No tocar `nbproject/private/private.properties` (rutas de la máquina).

## Base de datos

- `docker compose up -d` levanta Postgres 18 como `db-comercial`: base `comercial`, `admin`/`admin`, puerto 5432, URL `jdbc:postgresql://localhost:5432/comercial`.
- La BD tiene 31 tablas (el README dice 30), todas vacías. `sql/creacion.sql` y `sql/datos.sql` están vacíos: el esquema solo vive en el contenedor. Hacer `pg_dump` a `sql/creacion.sql` y cargar catálogos (`ciudades`, `unidades_medidas`, `roles`, `departamentos`, `tipo_cuenta`, `cuentas`) en `sql/datos.sql` antes de construir formularios.
- El contenedor usa el volumen `db-comercial_data` en `/var/lib/postgresql`; el compose dice `./data:/var/lib/postgresql/data` y no coincide. No recrear el contenedor ni usar `down -v` hasta respaldar el esquema; corregir el montaje antes de un `up`.
- Sin secuencias/triggers/vistas/funciones. IDs `varchar(10)` generados en la app como prefijo + número (`PROD000001`), consultando el máximo y sumando 1.
- `pagos` es nómina, no pagos de clientes. `prox*` (`proxfac`, `proxoc`, `proxrec`, `proxent`, `proxaju`) son detalles con PK compuesta.
- `productos` guarda stock en `pro_saldo_inicial`, `pro_qty_ingresos`, `pro_qty_egresos`, `pro_qty_ajustes`, `pro_saldo_final`; actualizarlo en la misma transacción que compras, ventas o ajustes.
- Estados variables por tabla: `ACT/INA`, `ABI/CER/ANU`, `ABI/MAY/ANU`. Revisar el CHECK antes de filtrar o dar de baja.
- `facturas`/`compras` guardan subtotal e IVA; la tasa no está en el esquema: una sola constante configurable, aplicada solo si `pro_grava_iva` es true.
- Contabilidad (`asientos`, `ctaxasi`, `cuentas`) y nómina (`empleados`, `cargas`, `pagos`, `pagxemp`, etc.) existen pero no se implementan sin pedido; `id_asiento` es nullable.

## Código y UI

- JDBC plano con `PreparedStatement` y try-with-resources; una sola conexión en `config`. Sin ORM ni frameworks.
- Código simple: métodos pequeños, bucles explícitos, sin interfaces/fábricas innecesarias. Reutilizar `Utils`/`Widgets` antes de duplicar.
- DAOs con métodos consistentes: `listar`, `buscarPorId`, `insertar`, `actualizar`, `cambiarEstado`. Baja lógica con `estado_* = 'INA'` cuando aplique.
- Cabecera + detalle (`facturas`+`proxfac`, `compras`+`proxoc`, etc.): una conexión y transacción con commit/rollback.
- Validar en `Utils/Validaciones` antes del DAO: obligatorios, longitud, email, RUC/cédula de 13 dígitos, teléfono, números y fechas. No duplicar validaciones en las vistas.
- Swing nativo con Nimbus (incluido en el JDK), configurado una vez en `main`; layouts `BorderLayout`/`GridBagLayout`/`BoxLayout`/`GridLayout`, con espaciado y tipografía consistentes. Un `JFrame` por módulo.
- Todo `JButton` con icono PNG y tooltip en español, usando `Utils/Iconos.crear(...)`. Si falta un icono de acción, agregarlo a `Resources/icons` (Fluent Emoji/MIT) antes de dejar el botón solo con texto. Listados con `JTable` + búsqueda; confirmar acciones destructivas.

## Repo

- `.gitignore` ya ignora `build/`, `dist/`, `data/` y `nbproject/`; no versionar artefactos. `nbproject/` sigue trackeado: no borrarlo.
