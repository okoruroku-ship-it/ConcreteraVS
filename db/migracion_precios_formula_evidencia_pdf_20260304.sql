-- Evidencia PDF por concepto para configuraciones de precios de formulas
-- Compatible con MySQL 5.7+/8 y ejecucion repetible

SET @db_name = DATABASE();

CREATE TABLE IF NOT EXISTS precios_formula_config_evidencia_pdf (
  id INT NOT NULL AUTO_INCREMENT,
  configuracion_id INT NOT NULL,
  tipo_seccion VARCHAR(24) NOT NULL,
  concepto_clave VARCHAR(120) NOT NULL,
  concepto_nombre VARCHAR(255) NOT NULL,
  fuente_recibo_nomina VARCHAR(255) NOT NULL DEFAULT '',
  nombre_archivo VARCHAR(255) NOT NULL,
  mime_type VARCHAR(120) NOT NULL DEFAULT 'application/pdf',
  archivo_pdf LONGBLOB NOT NULL,
  tamano_bytes INT NULL,
  capturado_por INT NULL,
  fecha_captura TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_cfg (configuracion_id),
  KEY idx_seccion (tipo_seccion),
  KEY idx_fecha (fecha_captura),
  CONSTRAINT fk_pfce_cfg
    FOREIGN KEY (configuracion_id)
    REFERENCES precios_formula_config (id)
    ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

