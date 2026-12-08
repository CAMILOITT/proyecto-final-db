BEGIN;

ALTER TABLE public.productos
    ADD COLUMN pro_nombre character varying(60);

UPDATE public.productos
SET pro_nombre = pro_descripcion;

ALTER TABLE public.productos
    ALTER COLUMN pro_nombre SET NOT NULL;

ALTER TABLE public.productos
    ADD CONSTRAINT productos_pro_nombre_check
    CHECK (btrim(pro_nombre) <> '');

COMMIT;
