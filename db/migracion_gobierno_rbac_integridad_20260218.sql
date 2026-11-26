-- Gobierno de datos, RBAC, idempotencia y trazabilidad extendida
-- Fecha: 2026-02-18

CREATE TABLE IF NOT EXISTS rbac_permisos_rol (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  rol VARCHAR(60) NOT NULL,
  modulo VARCHAR(80) NOT NULL,
  accion VARCHAR(40) NOT NULL,
  planta_id INT NULL,
  permitido TINYINT(1) NOT NULL DEFAULT 1,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uq_rbac_rol_mod_acc_planta (rol, modulo, accion, planta_id),
  CONSTRAINT fk_rbac_rol_planta FOREIGN KEY (planta_id) REFERENCES concreteras(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS rbac_permisos_usuario (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  usuario_id INT NOT NULL,
  modulo VARCHAR(80) NOT NULL,
  accion VARCHAR(40) NOT NULL,
  planta_id INT NULL,
  permitido TINYINT(1) NOT NULL DEFAULT 1,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uq_rbac_user_mod_acc_planta (usuario_id, modulo, accion, planta_id),
  CONSTRAINT fk_rbac_user_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_rbac_user_planta FOREIGN KEY (planta_id) REFERENCES concreteras(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS idempotencia_operaciones (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  scope VARCHAR(100) NOT NULL,
  idempotency_key VARCHAR(120) NOT NULL,
  usuario_id INT NULL,
  payload_hash VARCHAR(128) NOT NULL,
  estado VARCHAR(20) NOT NULL DEFAULT 'PROCESADA',
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uq_idempotencia_scope_key (scope, idempotency_key),
  CONSTRAINT fk_idempotencia_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS aprobaciones_flujo (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  modulo VARCHAR(60) NOT NULL,
  entidad VARCHAR(80) NOT NULL,
  entidad_id VARCHAR(64) NOT NULL,
  etapa INT NOT NULL DEFAULT 1,
  estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
  aprobado_por INT NULL,
  comentario VARCHAR(255) NULL,
  fecha_aprobacion DATETIME NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_aprob_flujo_entidad (modulo, entidad, entidad_id),
  CONSTRAINT fk_aprob_usuario FOREIGN KEY (aprobado_por) REFERENCES usuarios(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS cierres_contables_periodo (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  planta_id INT NOT NULL,
  periodo VARCHAR(7) NOT NULL,
  estado VARCHAR(20) NOT NULL DEFAULT 'ABIERTO',
  cerrado_por INT NULL,
  fecha_cierre DATETIME NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uq_cierre_planta_periodo (planta_id, periodo),
  CONSTRAINT fk_cierre_planta FOREIGN KEY (planta_id) REFERENCES concreteras(id) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_cierre_usuario FOREIGN KEY (cerrado_por) REFERENCES usuarios(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS auditoria_eventos_detalle (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  auditoria_evento_id BIGINT NULL,
  modulo VARCHAR(80) NOT NULL,
  accion VARCHAR(80) NOT NULL,
  entidad VARCHAR(80) NOT NULL,
  entidad_id VARCHAR(64) NULL,
  before_payload LONGTEXT NULL,
  after_payload LONGTEXT NULL,
  request_id VARCHAR(80) NULL,
  session_id VARCHAR(80) NULL,
  hash_evento VARCHAR(128) NOT NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_audit_det_modulo (modulo, accion),
  INDEX idx_audit_det_entidad (entidad, entidad_id)
) ENGINE=InnoDB;
