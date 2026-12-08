BEGIN;

ALTER TABLE public.ajustes ADD COLUMN IF NOT EXISTS id_bodega character varying(10);
ALTER TABLE public.logs ADD COLUMN IF NOT EXISTS dispositivo character varying(100);
ALTER TABLE public.logs ADD COLUMN IF NOT EXISTS data_antes text;
ALTER TABLE public.logs ADD COLUMN IF NOT EXISTS data_despues text;

ALTER TABLE public.recepciones DROP CONSTRAINT IF EXISTS recepciones_estado_rec_check;
ALTER TABLE public.recepciones ALTER COLUMN estado_rec SET DEFAULT 'PEN';
UPDATE public.recepciones SET estado_rec = 'PEN' WHERE estado_rec IN ('ACT', 'INA');
ALTER TABLE public.recepciones ADD CONSTRAINT recepciones_estado_rec_check
  CHECK (estado_rec IN ('PEN', 'REC', 'CAN'));

ALTER TABLE public.proxrec DROP CONSTRAINT IF EXISTS proxrec_estado_pxr_check;
ALTER TABLE public.proxrec ALTER COLUMN estado_pxr SET DEFAULT 'PEN';
UPDATE public.proxrec SET estado_pxr = 'PEN' WHERE estado_pxr IN ('ACT', 'INA');
ALTER TABLE public.proxrec ADD CONSTRAINT proxrec_estado_pxr_check
  CHECK (estado_pxr IN ('PEN', 'REC', 'CAN'));

ALTER TABLE public.entregas DROP CONSTRAINT IF EXISTS entregas_estado_ent_check;
ALTER TABLE public.entregas ALTER COLUMN estado_ent SET DEFAULT 'PEN';
UPDATE public.entregas SET estado_ent = 'PEN' WHERE estado_ent IN ('ACT', 'INA');
UPDATE public.entregas SET estado_ent = 'CAN' WHERE estado_ent = 'ANU';
ALTER TABLE public.entregas ADD CONSTRAINT entregas_estado_ent_check
  CHECK (estado_ent IN ('PEN', 'ENT', 'CAN'));

ALTER TABLE public.proxent DROP CONSTRAINT IF EXISTS proxent_estado_pxe_check;
ALTER TABLE public.proxent ALTER COLUMN estado_pxe SET DEFAULT 'PEN';
UPDATE public.proxent SET estado_pxe = 'PEN' WHERE estado_pxe IN ('ACT', 'INA');
UPDATE public.proxent SET estado_pxe = 'CAN' WHERE estado_pxe = 'ANU';
ALTER TABLE public.proxent ADD CONSTRAINT proxent_estado_pxe_check
  CHECK (estado_pxe IN ('PEN', 'ENT', 'CAN'));

ALTER TABLE public.asientos DROP CONSTRAINT IF EXISTS asientos_estado_asi_check;
ALTER TABLE public.asientos DROP CONSTRAINT IF EXISTS chk_partida_doble;
ALTER TABLE public.asientos ADD CONSTRAINT asientos_estado_asi_check
  CHECK (estado_asi IN ('ABI', 'PEN', 'CON', 'APR', 'ERR', 'MAY', 'ANU'));
ALTER TABLE public.asientos ADD CONSTRAINT chk_partida_doble
  CHECK (estado_asi <> 'MAY' OR asi_total_debe = asi_total_haber);

CREATE OR REPLACE FUNCTION public.fn_siguiente_codigo(p_tabla text, p_columna text, p_prefijo text)
RETURNS character varying
LANGUAGE plpgsql
AS $$
DECLARE
  v_numero bigint;
BEGIN
  EXECUTE format(
    'SELECT COALESCE(MAX(CAST(SUBSTRING(%I FROM %s) AS BIGINT)), 0) + 1 FROM %I',
    p_columna, (length(p_prefijo) + 1)::text, p_tabla)
  INTO v_numero;
  RETURN p_prefijo || lpad(v_numero::text, 6, '0');
END;
$$;

CREATE OR REPLACE FUNCTION public.fn_auditar_cambios()
RETURNS trigger
LANGUAGE plpgsql
AS $$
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
$$;

CREATE OR REPLACE PROCEDURE public.sp_aprobar_ajuste(p_id_ajuste character varying)
LANGUAGE plpgsql
AS $$
DECLARE
  v_estado character varying(3);
  v_usuario character varying(20);
  v_asiento character varying(10);
  v_debe numeric(15,5) := 0;
  v_haber numeric(15,5) := 0;
BEGIN
  SELECT estado_aju, id_usuario INTO v_estado, v_usuario
    FROM public.ajustes WHERE id_ajuste = p_id_ajuste FOR UPDATE;
  IF NOT FOUND THEN RAISE EXCEPTION 'Ajuste no encontrado'; END IF;
  IF v_estado <> 'ABI' THEN RAISE EXCEPTION 'Solo se pueden aprobar ajustes abiertos'; END IF;
  IF NOT EXISTS (SELECT 1 FROM public.proxaju WHERE id_ajuste = p_id_ajuste) THEN
    RAISE EXCEPTION 'El ajuste no tiene líneas';
  END IF;

  UPDATE public.productos p
     SET pro_qty_ajustes = p.pro_qty_ajustes + ABS(d.cantidad),
         pro_saldo_final = p.pro_saldo_final + d.cantidad
    FROM (
      SELECT id_producto, SUM(pxa_qty_ajustada - pxa_cantidad)::integer AS cantidad
      FROM public.proxaju WHERE id_ajuste = p_id_ajuste GROUP BY id_producto
    ) d
   WHERE p.id_producto = d.id_producto;

  UPDATE public.ajustes SET estado_aju = 'APR' WHERE id_ajuste = p_id_ajuste;
  UPDATE public.proxaju SET estado_pxa = 'APR', pxa_qty_ajustada =
    CASE WHEN pxa_qty_ajustada >= 0 THEN pxa_qty_ajustada ELSE pxa_qty_ajustada END
   WHERE id_ajuste = p_id_ajuste;

  SELECT SUM(ABS(a.pxa_qty_ajustada - a.pxa_cantidad) * p.pro_valor_compra)
    INTO v_haber FROM public.proxaju a
    JOIN public.productos p ON p.id_producto = a.id_producto
   WHERE a.id_ajuste = p_id_ajuste;
  v_debe := COALESCE(v_haber, 0);
  v_asiento := public.fn_siguiente_codigo('asientos', 'id_asiento', 'ASI');

  INSERT INTO public.asientos (
    id_asiento, id_usuario, asi_descripcion, asi_fechahora,
    asi_total_debe, asi_total_haber, estado_asi
  ) VALUES (
    v_asiento, COALESCE(v_usuario, 'admin'), 'Ajuste de inventario ' || p_id_ajuste,
    CURRENT_TIMESTAMP, v_debe, v_haber, 'PEN'
  );

  INSERT INTO public.ctaxasi (
    id_asiento, cxa_linea, id_cuenta, cxa_debe, cxa_haber, estado_cxa
  )
  SELECT v_asiento, 1, '5.02.01', v_debe, 0, 'ACT'
  WHERE EXISTS (SELECT 1 FROM public.cuentas WHERE id_cuenta = '5.02.01')
  UNION ALL
  SELECT v_asiento, 2, '1.01.01', 0, v_haber, 'ACT'
  WHERE EXISTS (SELECT 1 FROM public.cuentas WHERE id_cuenta = '1.01.01');

  UPDATE public.ajustes SET id_asiento = v_asiento WHERE id_ajuste = p_id_ajuste;
END;
$$;

CREATE OR REPLACE PROCEDURE public.sp_aprobar_factura(p_id_factura character varying)
LANGUAGE plpgsql
AS $$
DECLARE
  v_estado character varying(3);
  v_usuario character varying(20);
  v_cliente character varying(10);
  v_entrega character varying(10);
  v_asiento character varying(10);
  v_subtotal numeric(15,5);
  v_iva numeric(15,5);
  v_costo numeric(15,5) := 0;
  v_fecha_factura timestamp without time zone;
BEGIN
  SELECT estado_fac, id_cliente, fac_fecha_hora
    INTO v_estado, v_cliente, v_fecha_factura
    FROM public.facturas
   WHERE id_factura = p_id_factura FOR UPDATE;
  IF NOT FOUND THEN RAISE EXCEPTION 'Factura no encontrada'; END IF;
  SELECT id_usuario INTO v_usuario FROM public.usuarios
   WHERE estado_usr='ACT' ORDER BY id_usuario LIMIT 1;
  IF v_estado <> 'ABI' THEN RAISE EXCEPTION 'Solo se pueden aprobar facturas abiertas'; END IF;
  IF EXISTS (SELECT 1 FROM public.entregas WHERE id_factura = p_id_factura) THEN
    RAISE EXCEPTION 'La factura ya tiene una salida de bodega.';
  END IF;

  SELECT fac_subtotal, fac_iva INTO v_subtotal, v_iva
    FROM public.facturas WHERE id_factura = p_id_factura;

  UPDATE public.productos p
     SET pro_qty_egresos = p.pro_qty_egresos + d.cantidad,
         pro_saldo_final = p.pro_saldo_final - d.cantidad
    FROM (
      SELECT id_producto, SUM(pxf_cantidad)::integer AS cantidad
      FROM public.proxfac WHERE id_factura = p_id_factura GROUP BY id_producto
    ) d
   WHERE p.id_producto = d.id_producto;

  v_entrega := public.fn_siguiente_codigo('entregas', 'id_entrega', 'ENT');
  INSERT INTO public.entregas (
    id_entrega, id_factura, id_usuario, ent_descripcion,
    ent_fechahora, ent_num_produc, estado_ent
  ) VALUES (
    v_entrega, p_id_factura, COALESCE(v_usuario, 'admin'),
    'Entrega pendiente de ' || p_id_factura, GREATEST(LOCALTIMESTAMP,v_fecha_factura),
    (SELECT COUNT(*)::integer FROM public.proxfac WHERE id_factura = p_id_factura), 'PEN'
  );

  INSERT INTO public.proxent (
    id_entrega, id_producto, pxe_cantidad, pxe_qty_entregada, estado_pxe
  )
  SELECT v_entrega, id_producto, pxf_cantidad, 0, 'PEN'
    FROM public.proxfac WHERE id_factura = p_id_factura;

  UPDATE public.facturas SET estado_fac = 'APR' WHERE id_factura = p_id_factura;
  UPDATE public.proxfac SET estado_pxf = 'APR' WHERE id_factura = p_id_factura;

  SELECT COALESCE(SUM(d.pxf_cantidad * p.pro_valor_compra), 0)
    INTO v_costo FROM public.proxfac d
    JOIN public.productos p ON p.id_producto = d.id_producto
   WHERE d.id_factura = p_id_factura;

  v_asiento := public.fn_siguiente_codigo('asientos', 'id_asiento', 'ASI');
  INSERT INTO public.asientos (
    id_asiento, id_usuario, asi_descripcion, asi_fechahora,
    asi_total_debe, asi_total_haber, estado_asi
  ) VALUES (
    v_asiento, COALESCE(v_usuario, 'admin'), 'Factura ' || p_id_factura,
    CURRENT_TIMESTAMP,
    COALESCE(v_subtotal,0)+COALESCE(v_iva,0)+COALESCE(v_costo,0),
    COALESCE(v_subtotal,0)+COALESCE(v_iva,0)+COALESCE(v_costo,0),
    'PEN'
  );
  INSERT INTO public.ctaxasi (id_asiento,cxa_linea,id_cuenta,cxa_debe,cxa_haber,estado_cxa)
  SELECT v_asiento, 1, '1.01.02.01', COALESCE(v_subtotal,0)+COALESCE(v_iva,0), 0, 'ACT'
  WHERE EXISTS (SELECT 1 FROM public.cuentas WHERE id_cuenta='1.01.02.01')
  UNION ALL
  SELECT v_asiento, 2, '4.01.01', 0, COALESCE(v_subtotal,0), 'ACT'
  WHERE EXISTS (SELECT 1 FROM public.cuentas WHERE id_cuenta='4.01.01')
  UNION ALL
  SELECT v_asiento, 3, '2.01.07.01', 0, COALESCE(v_iva,0), 'ACT'
  WHERE COALESCE(v_iva,0) > 0
    AND EXISTS (SELECT 1 FROM public.cuentas WHERE id_cuenta='2.01.07.01')
  UNION ALL
  SELECT v_asiento, 4, '5.01.01', COALESCE(v_costo,0), 0, 'ACT'
  WHERE COALESCE(v_costo,0) > 0
    AND EXISTS (SELECT 1 FROM public.cuentas WHERE id_cuenta='5.01.01')
  UNION ALL
  SELECT v_asiento, 5, '1.01.03.01', 0, COALESCE(v_costo,0), 'ACT'
  WHERE COALESCE(v_costo,0) > 0
    AND EXISTS (SELECT 1 FROM public.cuentas WHERE id_cuenta='1.01.03.01');
  UPDATE public.facturas SET id_asiento = v_asiento WHERE id_factura = p_id_factura;
END;
$$;

CREATE OR REPLACE PROCEDURE public.sp_guardar_avance_recepcion(
  p_id_recibo character varying,
  p_cantidades jsonb,
  p_motivo character varying
)
LANGUAGE plpgsql
AS $$
DECLARE
  v_estado character varying(3);
BEGIN
  SELECT estado_rec INTO v_estado FROM public.recepciones WHERE id_recibo = p_id_recibo FOR UPDATE;
  IF NOT FOUND THEN RAISE EXCEPTION 'Recepción no encontrada'; END IF;
  IF v_estado <> 'PEN' THEN RAISE EXCEPTION 'La recepción ya fue procesada'; END IF;
  IF p_cantidades IS NULL OR jsonb_typeof(p_cantidades) <> 'array' THEN
    RAISE EXCEPTION 'El detalle de cantidades debe ser una lista';
  END IF;
  IF jsonb_array_length(p_cantidades) = 0
     OR jsonb_array_length(p_cantidades) <> (
       SELECT COUNT(*) FROM public.proxrec WHERE id_recibo = p_id_recibo
     ) THEN RAISE EXCEPTION 'El detalle de cantidades está incompleto'; END IF;
  IF EXISTS (
    SELECT 1
      FROM jsonb_to_recordset(p_cantidades) d(id_producto varchar, cantidad integer)
      LEFT JOIN public.proxrec r
        ON r.id_recibo = p_id_recibo AND r.id_producto = d.id_producto
     WHERE d.id_producto IS NULL OR d.cantidad IS NULL OR d.cantidad < 0
        OR r.id_producto IS NULL OR d.cantidad > r.pxr_cantidad
  ) THEN RAISE EXCEPTION 'Cantidad recibida inválida'; END IF;

  UPDATE public.proxrec r SET pxr_qty_recibida = d.cantidad
    FROM jsonb_to_recordset(p_cantidades) d(id_producto varchar, cantidad integer)
   WHERE r.id_recibo = p_id_recibo AND r.id_producto = d.id_producto;

  UPDATE public.recepciones
     SET rec_descripcion = NULLIF(BTRIM(p_motivo),'')
   WHERE id_recibo=p_id_recibo;
END;
$$;

CREATE OR REPLACE PROCEDURE public.sp_confirmar_recepcion(
  p_id_recibo character varying,
  p_cantidades jsonb,
  p_motivo character varying
)
LANGUAGE plpgsql
AS $$
DECLARE
  v_estado character varying(3);
BEGIN
  CALL public.sp_guardar_avance_recepcion(p_id_recibo,p_cantidades,p_motivo);
  SELECT estado_rec INTO v_estado FROM public.recepciones WHERE id_recibo=p_id_recibo FOR UPDATE;
  IF EXISTS (SELECT 1 FROM public.proxrec
             WHERE id_recibo=p_id_recibo AND pxr_qty_recibida<>pxr_cantidad)
     AND NULLIF(BTRIM(p_motivo),'') IS NULL THEN
    RAISE EXCEPTION 'Indique el motivo de cada diferencia para confirmar la recepción';
  END IF;
  UPDATE public.productos p
     SET pro_qty_ingresos=p.pro_qty_ingresos+d.pxr_qty_recibida,
         pro_saldo_final=p.pro_saldo_final+d.pxr_qty_recibida
    FROM public.proxrec d
   WHERE d.id_recibo=p_id_recibo AND p.id_producto=d.id_producto;
  UPDATE public.recepciones SET estado_rec='REC' WHERE id_recibo=p_id_recibo;
  UPDATE public.proxrec SET estado_pxr='REC' WHERE id_recibo=p_id_recibo;
END;
$$;

CREATE OR REPLACE PROCEDURE public.sp_confirmar_entrega(
  p_id_entrega character varying,
  p_cantidades jsonb,
  p_motivo character varying
)
LANGUAGE plpgsql
AS $$
DECLARE
  v_estado character varying(3);
BEGIN
  CALL public.sp_guardar_avance_entrega(p_id_entrega,p_cantidades,p_motivo);
  SELECT estado_ent INTO v_estado FROM public.entregas WHERE id_entrega=p_id_entrega FOR UPDATE;
  IF NOT FOUND THEN RAISE EXCEPTION 'Entrega no encontrada'; END IF;
  IF v_estado <> 'PEN' THEN RAISE EXCEPTION 'Solo se pueden confirmar salidas pendientes.'; END IF;
  IF EXISTS (SELECT 1 FROM public.proxent
             WHERE id_entrega=p_id_entrega AND pxe_qty_entregada<>pxe_cantidad)
     AND NULLIF(BTRIM(p_motivo),'') IS NULL THEN
    RAISE EXCEPTION 'Indique el motivo de cada diferencia para confirmar la entrega';
  END IF;
  UPDATE public.entregas
     SET estado_ent='ENT'
   WHERE id_entrega=p_id_entrega;
  UPDATE public.proxent SET estado_pxe='ENT' WHERE id_entrega=p_id_entrega;
END;
$$;

CREATE OR REPLACE PROCEDURE public.sp_guardar_avance_entrega(
  p_id_entrega character varying,
  p_cantidades jsonb,
  p_motivo character varying
)
LANGUAGE plpgsql
AS $$
DECLARE
  v_estado character varying(3);
BEGIN
  SELECT estado_ent INTO v_estado FROM public.entregas WHERE id_entrega=p_id_entrega FOR UPDATE;
  IF NOT FOUND THEN RAISE EXCEPTION 'Entrega no encontrada'; END IF;
  IF v_estado <> 'PEN' THEN RAISE EXCEPTION 'Solo se pueden modificar salidas pendientes.'; END IF;
  IF p_cantidades IS NULL OR jsonb_typeof(p_cantidades)<>'array' THEN
    RAISE EXCEPTION 'El detalle de cantidades debe ser una lista';
  END IF;
  IF jsonb_array_length(p_cantidades)=0
     OR jsonb_array_length(p_cantidades)<>(
       SELECT COUNT(*) FROM public.proxent WHERE id_entrega=p_id_entrega
     ) THEN RAISE EXCEPTION 'El detalle de cantidades está incompleto'; END IF;
  IF EXISTS (
    SELECT 1
      FROM jsonb_to_recordset(p_cantidades) d(id_producto varchar,cantidad integer)
      LEFT JOIN public.proxent e
        ON e.id_entrega=p_id_entrega AND e.id_producto=d.id_producto
     WHERE d.id_producto IS NULL OR d.cantidad IS NULL OR d.cantidad<0
        OR e.id_producto IS NULL OR d.cantidad>e.pxe_cantidad
  ) THEN RAISE EXCEPTION 'Cantidad entregada inválida'; END IF;
  UPDATE public.proxent e SET pxe_qty_entregada=d.cantidad
    FROM jsonb_to_recordset(p_cantidades) d(id_producto varchar,cantidad integer)
   WHERE e.id_entrega=p_id_entrega AND e.id_producto=d.id_producto;
  UPDATE public.entregas SET ent_descripcion=NULLIF(BTRIM(p_motivo),'')
   WHERE id_entrega=p_id_entrega;
END;
$$;

CREATE OR REPLACE PROCEDURE public.sp_cancelar_recepcion(
  p_id_recibo character varying,
  p_motivo character varying
)
LANGUAGE plpgsql
AS $$
BEGIN
  UPDATE public.recepciones SET estado_rec='CAN',rec_descripcion=NULLIF(BTRIM(p_motivo),'')
   WHERE id_recibo=p_id_recibo AND estado_rec='PEN';
  IF NOT FOUND THEN RAISE EXCEPTION 'La recepción no existe o ya fue procesada'; END IF;
  UPDATE public.proxrec SET estado_pxr='CAN' WHERE id_recibo=p_id_recibo;
END;
$$;

CREATE OR REPLACE PROCEDURE public.sp_cancelar_entrega(
  p_id_entrega character varying,
  p_motivo character varying
)
LANGUAGE plpgsql
AS $$
DECLARE
  v_estado character varying(3);
BEGIN
  SELECT estado_ent INTO v_estado FROM public.entregas WHERE id_entrega=p_id_entrega FOR UPDATE;
  IF NOT FOUND THEN RAISE EXCEPTION 'Entrega no encontrada'; END IF;
  IF v_estado <> 'PEN' THEN RAISE EXCEPTION 'Solo se pueden cancelar salidas pendientes.'; END IF;
  UPDATE public.entregas SET estado_ent='CAN',ent_descripcion=NULLIF(BTRIM(p_motivo),'')
   WHERE id_entrega=p_id_entrega AND estado_ent='PEN';
  IF NOT FOUND THEN RAISE EXCEPTION 'La entrega no existe o ya fue procesada'; END IF;
  UPDATE public.proxent SET estado_pxe='CAN' WHERE id_entrega=p_id_entrega;
END;
$$;

CREATE OR REPLACE PROCEDURE public.sp_aprobar_rol_pago(p_id_pago character varying)
LANGUAGE plpgsql
AS $$
DECLARE
  v_estado character varying(3);
  v_usuario character varying(20);
  v_asiento character varying(10);
  v_ingresos numeric(15,5):=0;
  v_descuentos numeric(15,5):=0;
BEGIN
  SELECT estado_pag INTO v_estado FROM public.pagos WHERE id_pago=p_id_pago FOR UPDATE;
  IF NOT FOUND THEN RAISE EXCEPTION 'Rol no encontrado'; END IF;
  IF v_estado <> 'ABI' THEN RAISE EXCEPTION 'Solo se pueden aprobar roles abiertos'; END IF;

  SELECT COALESCE(SUM(emp_sueldo+emp_bonificaciones),0),
         COALESCE(SUM(emp_descuentos),0)
    INTO v_ingresos,v_descuentos
    FROM public.pagxemp WHERE id_pago=p_id_pago;

  SELECT id_usuario INTO v_usuario FROM public.usuarios
   WHERE estado_usr='ACT' ORDER BY id_usuario LIMIT 1;
  v_asiento:=public.fn_siguiente_codigo('asientos','id_asiento','ASI');
  INSERT INTO public.asientos (
    id_asiento,id_usuario,asi_descripcion,asi_fechahora,
    asi_total_debe,asi_total_haber,estado_asi
  ) VALUES (
    v_asiento,COALESCE(v_usuario,'admin'),'Rol de Pagos '||p_id_pago,CURRENT_TIMESTAMP,
    v_ingresos,v_ingresos,'PEN'
  );
  INSERT INTO public.ctaxasi (id_asiento,cxa_linea,id_cuenta,cxa_debe,cxa_haber,estado_cxa)
  VALUES
    (v_asiento,1,'5.02.01',v_ingresos,0,'ACT'),
    (v_asiento,2,'2.01.07.02',0,v_descuentos,'ACT'),
    (v_asiento,3,'2.01.07.03',0,v_ingresos-v_descuentos,'ACT');
  UPDATE public.pagos SET estado_pag='CER',id_asiento=v_asiento WHERE id_pago=p_id_pago;
END;
$$;

CREATE OR REPLACE PROCEDURE public.sp_mayorizar_asiento(p_id_asiento character varying)
LANGUAGE plpgsql
AS $$
DECLARE
  v_debe numeric(15,5);
  v_haber numeric(15,5);
  v_fecha timestamp without time zone;
BEGIN
  SELECT asi_fechahora,COALESCE(SUM(cxa_debe),0),COALESCE(SUM(cxa_haber),0)
    INTO v_fecha,v_debe,v_haber
    FROM public.asientos a
    LEFT JOIN public.ctaxasi c ON c.id_asiento=a.id_asiento
   WHERE a.id_asiento=p_id_asiento GROUP BY a.id_asiento,a.asi_fechahora;
  IF NOT FOUND THEN RAISE EXCEPTION 'Asiento no encontrado'; END IF;
  IF v_debe<>v_haber OR v_debe<=0 THEN
    UPDATE public.asientos SET estado_asi='ERR' WHERE id_asiento=p_id_asiento;
    RAISE EXCEPTION 'El asiento no está cuadrado';
  END IF;
  INSERT INTO public.saldos_cuenta(id_cuenta,sal_anio,sal_mes,sal_debe,sal_haber)
  SELECT c.id_cuenta,EXTRACT(YEAR FROM v_fecha)::integer,EXTRACT(MONTH FROM v_fecha)::integer,
         SUM(c.cxa_debe),SUM(c.cxa_haber)
    FROM public.ctaxasi c WHERE c.id_asiento=p_id_asiento GROUP BY c.id_cuenta
  ON CONFLICT (id_cuenta,sal_anio,sal_mes) DO UPDATE
    SET sal_debe=saldos_cuenta.sal_debe+EXCLUDED.sal_debe,
        sal_haber=saldos_cuenta.sal_haber+EXCLUDED.sal_haber;
  UPDATE public.asientos
     SET estado_asi='MAY',asi_total_debe=v_debe,asi_total_haber=v_haber
   WHERE id_asiento=p_id_asiento;
END;
$$;

COMMIT;
