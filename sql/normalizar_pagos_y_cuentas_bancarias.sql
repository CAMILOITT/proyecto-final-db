BEGIN;

CREATE TABLE IF NOT EXISTS public.formas_pago (
    id_forma_pago character varying(10) PRIMARY KEY,
    fpa_descripcion character varying(40) NOT NULL UNIQUE,
    estado_fpa character varying(3) DEFAULT 'ACT' NOT NULL,
    CONSTRAINT formas_pago_estado_fpa_check CHECK (estado_fpa IN ('ACT', 'INA')),
    CONSTRAINT formas_pago_fpa_descripcion_check CHECK (btrim(fpa_descripcion) <> '')
);

INSERT INTO public.formas_pago (id_forma_pago, fpa_descripcion, estado_fpa)
VALUES
    ('FP0001', 'Efectivo', 'ACT'),
    ('FP0002', 'Transferencia', 'ACT'),
    ('FP0003', 'Tarjeta', 'ACT'),
    ('FP0004', 'Crédito 30 días', 'ACT')
ON CONFLICT (id_forma_pago) DO NOTHING;

ALTER TABLE public.facturas
    ADD COLUMN IF NOT EXISTS fac_id_forma_pago character varying(10);

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint
        WHERE conname = 'facturas_fac_id_forma_pago_fkey'
          AND conrelid = 'public.facturas'::regclass
    ) THEN
        ALTER TABLE public.facturas
            ADD CONSTRAINT facturas_fac_id_forma_pago_fkey
            FOREIGN KEY (fac_id_forma_pago)
            REFERENCES public.formas_pago (id_forma_pago);
    END IF;
END
$$;

UPDATE public.facturas f
SET fac_id_forma_pago = fp.id_forma_pago
FROM public.formas_pago fp
WHERE f.fac_id_forma_pago IS NULL
  AND f.fac_descripcion ILIKE fp.fpa_descripcion || ' - %';

CREATE TABLE IF NOT EXISTS public.bancos (
    id_banco character varying(10) PRIMARY KEY,
    ban_nombre character varying(60) NOT NULL UNIQUE,
    estado_ban character varying(3) DEFAULT 'ACT' NOT NULL,
    CONSTRAINT bancos_estado_ban_check CHECK (estado_ban IN ('ACT', 'INA')),
    CONSTRAINT bancos_ban_nombre_check CHECK (btrim(ban_nombre) <> '')
);

INSERT INTO public.bancos (id_banco, ban_nombre, estado_ban)
VALUES
    ('BAN0001', 'Banco Pichincha', 'ACT'),
    ('BAN0002', 'Banco Guayaquil', 'ACT')
ON CONFLICT (id_banco) DO NOTHING;

CREATE TABLE IF NOT EXISTS public.cuentas_bancarias (
    id_cuenta character varying(20) PRIMARY KEY
        REFERENCES public.cuentas (id_cuenta),
    id_banco character varying(10) NOT NULL
        REFERENCES public.bancos (id_banco),
    cba_numero character varying(34) NOT NULL,
    cba_tipo character varying(3) NOT NULL,
    CONSTRAINT cuentas_bancarias_cba_numero_check CHECK (btrim(cba_numero) ~ '^[0-9]{1,34}$'),
    CONSTRAINT cuentas_bancarias_cba_tipo_check CHECK (cba_tipo IN ('COR', 'AHO')),
    CONSTRAINT cuentas_bancarias_id_banco_cba_numero_key UNIQUE (id_banco, cba_numero)
);

INSERT INTO public.cuentas_bancarias (id_cuenta, id_banco, cba_numero, cba_tipo)
SELECT c.id_cuenta,
       b.id_banco,
       substring(c.cue_descripcion FROM '#([0-9]+)$'),
       CASE
           WHEN c.cue_descripcion ILIKE '%Cta. Aho.%' THEN 'AHO'
           ELSE 'COR'
       END
FROM public.cuentas c
JOIN public.bancos b
  ON c.cue_descripcion ILIKE b.ban_nombre || ' Cta.%'
WHERE c.cue_descripcion ~ '#[0-9]+$'
ON CONFLICT (id_cuenta) DO NOTHING;

COMMIT;
