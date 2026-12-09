-- Autor: Camilo Torres
-- 00_general.sql - Script general de ejecución
-- Ejecuta todo en orden. Usar con psql: \i 00_general.sql

-- Orden de ejecución:
--   1) 01_esquema.sql                -> DDL (tablas, constraints, PK/FK)
--   2) 02_datos.sql                  -> Datos (INSERT/COPY)
--   3) 03_funciones.sql              -> Funciones
--   4) 04_vistas.sql                 -> Vistas
--   5) 05_procedimientos_y_triggers.sql -> Procedimientos y triggers

\ir 01_esquema.sql
\ir 02_datos.sql
\ir 03_funciones.sql
\ir 04_vistas.sql
\ir 05_procedimientos_y_triggers.sql

-- Fin de ejecución general
