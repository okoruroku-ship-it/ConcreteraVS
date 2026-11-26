-- Migracion ventas por formula + cronograma programado - 2026-02-19

ALTER TABLE notas_ventas
    ADD COLUMN IF NOT EXISTS origen_cotizacion VARCHAR(20) NULL DEFAULT 'formula' AFTER formula_id,
    ADD COLUMN IF NOT EXISTS volumen_m3 DECIMAL(10,3) NULL AFTER origen_cotizacion,
    ADD COLUMN IF NOT EXISTS ubicacion_suministro VARCHAR(255) NULL AFTER volumen_m3,
    ADD COLUMN IF NOT EXISTS fecha_suministro DATE NULL AFTER ubicacion_suministro,
    ADD COLUMN IF NOT EXISTS fecha_programada_surtir DATETIME NULL AFTER fecha_suministro,
    ADD COLUMN IF NOT EXISTS clausulas_pago TEXT NULL AFTER fecha_programada_surtir,
    ADD COLUMN IF NOT EXISTS clausulas_suministro TEXT NULL AFTER clausulas_pago;

ALTER TABLE notas_ventas
    ADD INDEX IF NOT EXISTS idx_notaventa_fecha_programada (fecha_programada_surtir);

DROP TRIGGER IF EXISTS ai_nota_venta_agenda;
DELIMITER $$
CREATE TRIGGER ai_nota_venta_agenda
AFTER INSERT ON notas_ventas
FOR EACH ROW
BEGIN
  INSERT INTO agenda_pedidos (pedido_id, nota_venta_id, planta_id, fecha_programada, estado)
  VALUES (
    NULL,
    NEW.id,
    NEW.planta_id,
    IFNULL(NEW.fecha_programada_surtir, NOW()),
    'PROGRAMADO'
  );
END$$
DELIMITER ;
