-- Auditoría: llena data_antes/data_despues en logs para cada cambio
-- Función ya existe (fn_auditar_cambios). Se (re)crean triggers por tabla.

CREATE OR REPLACE FUNCTION public.fn_auditar_cambios()
 RETURNS trigger
 LANGUAGE plpgsql
AS $function$
DECLARE
  v_clave text;
  v_numero bigint;
BEGIN
  SELECT string_agg(format('%s=%s', a.attname,
         CASE WHEN TG_OP = 'DELETE' THEN to_jsonb(OLD)->>a.attname
              ELSE to_jsonb(NEW)->>a.attname END),
         ', ' ORDER BY k.ordinality)
    INTO v_clave
    FROM pg_index i
    CROSS JOIN LATERAL unnest(i.indkey) WITH ORDINALITY k(attnum, ordinality)
    JOIN pg_attribute a ON a.attrelid = i.indrelid AND a.attnum = k.attnum
   WHERE i.indrelid = TG_RELID AND i.indisprimary;

  PERFORM pg_advisory_xact_lock(hashtext('logs_id'));
  SELECT COALESCE(MAX(SUBSTRING(id_log FROM 4)::bigint), 0) + 1
    INTO v_numero FROM public.logs WHERE id_log ~ '^LOG[0-9]+$';

  INSERT INTO public.logs (
    id_log, log_fecha, log_usuario, log_accion, log_tabla, log_detalle,
    dispositivo, data_antes, data_despues
  ) VALUES (
    'LOG' || LPAD(v_numero::text, 6, '0'),
    CURRENT_TIMESTAMP,
    LEFT(current_user, 50),
    TG_OP,
    TG_TABLE_NAME,
    LEFT(COALESCE('Clave: ' || v_clave, 'Registro sin clave primaria'), 255),
    inet_client_addr()::text,
    CASE WHEN TG_OP IN ('UPDATE', 'DELETE') THEN to_jsonb(OLD)::text ELSE NULL END,
    CASE WHEN TG_OP IN ('INSERT', 'UPDATE') THEN to_jsonb(NEW)::text ELSE NULL END
  );
  RETURN COALESCE(NEW, OLD);
END;
$function$;

DROP TRIGGER IF EXISTS trg_auditar_ajustes ON public.ajustes;
CREATE TRIGGER trg_auditar_ajustes AFTER INSERT OR UPDATE OR DELETE ON public.ajustes
FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_asientos ON public.asientos;
CREATE TRIGGER trg_auditar_asientos AFTER INSERT OR UPDATE OR DELETE ON public.asientos
FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_bancos ON public.bancos;
CREATE TRIGGER trg_auditar_bancos AFTER INSERT OR UPDATE OR DELETE ON public.bancos
FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_bodegas ON public.bodegas;
CREATE TRIGGER trg_auditar_bodegas AFTER INSERT OR UPDATE OR DELETE ON public.bodegas
FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_bonificaciones ON public.bonificaciones;
CREATE TRIGGER trg_auditar_bonificaciones AFTER INSERT OR UPDATE OR DELETE ON public.bonificaciones
FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_bonxempxpag ON public.bonxempxpag;
CREATE TRIGGER trg_auditar_bonxempxpag AFTER INSERT OR UPDATE OR DELETE ON public.bonxempxpag
FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_cargas ON public.cargas;
CREATE TRIGGER trg_auditar_cargas AFTER INSERT OR UPDATE OR DELETE ON public.cargas
FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_ciudades ON public.ciudades;
CREATE TRIGGER trg_auditar_ciudades AFTER INSERT OR UPDATE OR DELETE ON public.ciudades
FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_clientes ON public.clientes;
CREATE TRIGGER trg_auditar_clientes AFTER INSERT OR UPDATE OR DELETE ON public.clientes
FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_compras ON public.compras;
CREATE TRIGGER trg_auditar_compras AFTER INSERT OR UPDATE OR DELETE ON public.compras
FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_ctaxasi ON public.ctaxasi;
CREATE TRIGGER trg_auditar_ctaxasi AFTER INSERT OR UPDATE OR DELETE ON public.ctaxasi
FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_cuentas ON public.cuentas;
CREATE TRIGGER trg_auditar_cuentas AFTER INSERT OR UPDATE OR DELETE ON public.cuentas
FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_cuentas_bancarias ON public.cuentas_bancarias;
CREATE TRIGGER trg_auditar_cuentas_bancarias AFTER INSERT OR UPDATE OR DELETE ON public.cuentas_bancarias
FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_departamentos ON public.departamentos;
CREATE TRIGGER trg_auditar_departamentos AFTER INSERT OR UPDATE OR DELETE ON public.departamentos
FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_descuentos ON public.descuentos;
CREATE TRIGGER trg_auditar_descuentos AFTER INSERT OR UPDATE OR DELETE ON public.descuentos
FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_desxempxpag ON public.desxempxpag;
CREATE TRIGGER trg_auditar_desxempxpag AFTER INSERT OR UPDATE OR DELETE ON public.desxempxpag
FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_empleados ON public.empleados;
CREATE TRIGGER trg_auditar_empleados AFTER INSERT OR UPDATE OR DELETE ON public.empleados
FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_entregas ON public.entregas;
CREATE TRIGGER trg_auditar_entregas AFTER INSERT OR UPDATE OR DELETE ON public.entregas
FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_facturas ON public.facturas;
CREATE TRIGGER trg_auditar_facturas AFTER INSERT OR UPDATE OR DELETE ON public.facturas
FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_formas_pago ON public.formas_pago;
CREATE TRIGGER trg_auditar_formas_pago AFTER INSERT OR UPDATE OR DELETE ON public.formas_pago
FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_pagos ON public.pagos;
CREATE TRIGGER trg_auditar_pagos AFTER INSERT OR UPDATE OR DELETE ON public.pagos
FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_pagxemp ON public.pagxemp;
CREATE TRIGGER trg_auditar_pagxemp AFTER INSERT OR UPDATE OR DELETE ON public.pagxemp
FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_productos ON public.productos;
CREATE TRIGGER trg_auditar_productos AFTER INSERT OR UPDATE OR DELETE ON public.productos
FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_proveedores ON public.proveedores;
CREATE TRIGGER trg_auditar_proveedores AFTER INSERT OR UPDATE OR DELETE ON public.proveedores
FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_proxaju ON public.proxaju;
CREATE TRIGGER trg_auditar_proxaju AFTER INSERT OR UPDATE OR DELETE ON public.proxaju
FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_proxent ON public.proxent;
CREATE TRIGGER trg_auditar_proxent AFTER INSERT OR UPDATE OR DELETE ON public.proxent
FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_proxfac ON public.proxfac;
CREATE TRIGGER trg_auditar_proxfac AFTER INSERT OR UPDATE OR DELETE ON public.proxfac
FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_proxoc ON public.proxoc;
CREATE TRIGGER trg_auditar_proxoc AFTER INSERT OR UPDATE OR DELETE ON public.proxoc
FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_proxrec ON public.proxrec;
CREATE TRIGGER trg_auditar_proxrec AFTER INSERT OR UPDATE OR DELETE ON public.proxrec
FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_recepciones ON public.recepciones;
CREATE TRIGGER trg_auditar_recepciones AFTER INSERT OR UPDATE OR DELETE ON public.recepciones
FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_roles ON public.roles;
CREATE TRIGGER trg_auditar_roles AFTER INSERT OR UPDATE OR DELETE ON public.roles
FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_saldos_cuenta ON public.saldos_cuenta;
CREATE TRIGGER trg_auditar_saldos_cuenta AFTER INSERT OR UPDATE OR DELETE ON public.saldos_cuenta
FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_tipo_cuenta ON public.tipo_cuenta;
CREATE TRIGGER trg_auditar_tipo_cuenta AFTER INSERT OR UPDATE OR DELETE ON public.tipo_cuenta
FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_unidades_medidas ON public.unidades_medidas;
CREATE TRIGGER trg_auditar_unidades_medidas AFTER INSERT OR UPDATE OR DELETE ON public.unidades_medidas
FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_usuarios ON public.usuarios;
CREATE TRIGGER trg_auditar_usuarios AFTER INSERT OR UPDATE OR DELETE ON public.usuarios
FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();

DROP TRIGGER IF EXISTS trg_auditar_v_usuario ON public.v_usuario;
CREATE TRIGGER trg_auditar_v_usuario AFTER INSERT OR UPDATE OR DELETE ON public.v_usuario
FOR EACH ROW EXECUTE FUNCTION public.fn_auditar_cambios();
