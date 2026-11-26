-- Ajuste de trigger para que solo ventas reales se agenden a produccion
-- Fecha: 2026-02-20

DROP TRIGGER IF EXISTS ai_nota_venta_agenda;
DELIMITER $$
CREATE TRIGGER ai_nota_venta_agenda
AFTER INSERT ON notas_ventas
FOR EACH ROW
BEGIN
  IF LOWER(IFNULL(NEW.estado_venta, '')) = 'venta finalizada y pagada'
     OR LOWER(IFNULL(NEW.estatus, '')) = 'suministrada' THEN
    INSERT INTO agenda_pedidos (pedido_id, nota_venta_id, planta_id, fecha_programada, estado)
    VALUES (NULL, NEW.id, NEW.planta_id, IFNULL(NEW.fecha_programada_surtir, NOW()), 'PROGRAMADO');
  END IF;
END$$
DELIMITER ;

