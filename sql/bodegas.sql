BEGIN;

CREATE TABLE IF NOT EXISTS public.bodegas (
    id_bodega character varying(10) NOT NULL,
    bod_nombre character varying(60) NOT NULL,
    bod_direccion character varying(100),
    estado_bod character varying(3) DEFAULT 'ACT'::character varying NOT NULL,
    CONSTRAINT bodegas_estado_bod_check
        CHECK (estado_bod IN ('ACT', 'INA')),
    CONSTRAINT bodegas_pkey PRIMARY KEY (id_bodega)
);

ALTER TABLE public.compras
    ADD COLUMN IF NOT EXISTS id_bodega character varying(10);

ALTER TABLE public.compras
    ADD COLUMN IF NOT EXISTS oc_fecha_entrega date;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM pg_constraint
        WHERE conname = 'compras_id_bodega_fkey'
          AND conrelid = 'public.compras'::regclass
    ) THEN
        ALTER TABLE public.compras
            ADD CONSTRAINT compras_id_bodega_fkey
            FOREIGN KEY (id_bodega) REFERENCES public.bodegas(id_bodega);
    END IF;
END
$$;

INSERT INTO public.bodegas (id_bodega, bod_nombre, bod_direccion, estado_bod)
VALUES ('BOD000001', 'Bodega Central', 'Bodega principal', 'ACT')
ON CONFLICT (id_bodega) DO NOTHING;

COMMIT;
