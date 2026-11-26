-- Configuracion de costos y margenes para formulas de venta
-- Flujo: Contaduria captura -> Admin aprueba -> Venta consume version aprobada

CREATE TABLE IF NOT EXISTS precios_formula_config (
    id INT NOT NULL AUTO_INCREMENT,
    planta_id INT NULL,
    cementera VARCHAR(50) NOT NULL DEFAULT 'CRUZ AZUL',
    costo_operacion_m3 DECIMAL(12,4) NOT NULL DEFAULT 142.2500,
    costo_flete_m3 DECIMAL(12,4) NOT NULL DEFAULT 144.0000,
    margen_piso DECIMAL(12,6) NOT NULL DEFAULT 0.120000,
    margen_comercial DECIMAL(12,6) NOT NULL DEFAULT 0.180000,
    margen_lista DECIMAL(12,6) NOT NULL DEFAULT 0.220000,
    observaciones VARCHAR(500) NULL,
    vigencia_desde DATE NULL,
    vigencia_hasta DATE NULL,
    estado ENUM('PENDIENTE', 'APROBADO', 'RECHAZADO', 'REEMPLAZADA') NOT NULL DEFAULT 'PENDIENTE',
    capturado_por INT NULL,
    aprobado_por INT NULL,
    comentario_revision VARCHAR(500) NULL,
    fecha_captura TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_aprobacion TIMESTAMP NULL DEFAULT NULL,
    PRIMARY KEY (id),
    INDEX idx_precios_formula_estado_planta (estado, planta_id),
    INDEX idx_precios_formula_planta_fecha (planta_id, fecha_captura)
);
