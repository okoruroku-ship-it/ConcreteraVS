-- Complemento ERP 24 funciones
-- Fecha: 2026-02-18

ALTER TABLE formulas
  ADD COLUMN IF NOT EXISTS bloqueada TINYINT(1) NOT NULL DEFAULT 0,
  ADD COLUMN IF NOT EXISTS motivo_bloqueo VARCHAR(255) NULL;

CREATE TABLE IF NOT EXISTS laboratorio_muestras (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nota_venta_id INT NOT NULL,
  remision_id INT NULL,
  formula_id INT NULL,
  codigo_muestra VARCHAR(80) NOT NULL,
  fecha_toma DATETIME NOT NULL,
  edad_objetivo_dias INT NOT NULL DEFAULT 28,
  resistencia_objetivo DECIMAL(12,2) NULL,
  resultado_resistencia DECIMAL(12,2) NULL,
  estado VARCHAR(30) NOT NULL DEFAULT 'REGISTRADA',
  usuario_id INT NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uq_muestra_codigo (codigo_muestra),
  CONSTRAINT fk_lm_nota FOREIGN KEY (nota_venta_id) REFERENCES notas_ventas(id) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_lm_remision FOREIGN KEY (remision_id) REFERENCES remisiones(id) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT fk_lm_formula FOREIGN KEY (formula_id) REFERENCES formulas(id) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT fk_lm_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS laboratorio_no_conformidades (
  id INT AUTO_INCREMENT PRIMARY KEY,
  muestra_id INT NULL,
  formula_id INT NULL,
  nota_venta_id INT NULL,
  tipo VARCHAR(60) NOT NULL,
  severidad VARCHAR(20) NOT NULL DEFAULT 'MEDIA',
  descripcion TEXT NOT NULL,
  accion_correctiva TEXT NULL,
  estado VARCHAR(30) NOT NULL DEFAULT 'ABIERTA',
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_lnc_muestra FOREIGN KEY (muestra_id) REFERENCES laboratorio_muestras(id) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT fk_lnc_formula FOREIGN KEY (formula_id) REFERENCES formulas(id) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT fk_lnc_nota FOREIGN KEY (nota_venta_id) REFERENCES notas_ventas(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS telemetria_unidades (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  unidad_id INT NOT NULL,
  latitud DECIMAL(11,8) NOT NULL,
  longitud DECIMAL(11,8) NOT NULL,
  velocidad DECIMAL(10,2) NULL,
  motor_encendido TINYINT(1) NOT NULL DEFAULT 1,
  evento VARCHAR(60) NULL,
  fecha_evento DATETIME NOT NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_tu_unidad FOREIGN KEY (unidad_id) REFERENCES unidades_moviles(id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS ordenes_compra_ext (
  id INT AUTO_INCREMENT PRIMARY KEY,
  requisicion_id INT NOT NULL,
  cotizacion_id INT NULL,
  proveedor_id INT NOT NULL,
  planta_id INT NOT NULL,
  total DECIMAL(14,2) NOT NULL,
  estado VARCHAR(30) NOT NULL DEFAULT 'GENERADA',
  fecha_orden DATETIME NOT NULL,
  fecha_recepcion DATETIME NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_oce_req FOREIGN KEY (requisicion_id) REFERENCES requisiciones_compra(id) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_oce_cot FOREIGN KEY (cotizacion_id) REFERENCES cotizaciones_compra(id) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT fk_oce_prov FOREIGN KEY (proveedor_id) REFERENCES proveedores(id) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_oce_planta FOREIGN KEY (planta_id) REFERENCES concreteras(id) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS evaluacion_proveedores (
  id INT AUTO_INCREMENT PRIMARY KEY,
  proveedor_id INT NOT NULL,
  planta_id INT NULL,
  precio_score DECIMAL(5,2) NOT NULL,
  calidad_score DECIMAL(5,2) NOT NULL,
  cumplimiento_score DECIMAL(5,2) NOT NULL,
  score_global DECIMAL(5,2) GENERATED ALWAYS AS ((precio_score + calidad_score + cumplimiento_score)/3) STORED,
  observaciones TEXT NULL,
  fecha_evaluacion DATE NOT NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_ep_prov FOREIGN KEY (proveedor_id) REFERENCES proveedores(id) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_ep_planta FOREIGN KEY (planta_id) REFERENCES concreteras(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS polizas_contables (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  tipo_poliza VARCHAR(30) NOT NULL,
  referencia_tipo VARCHAR(50) NULL,
  referencia_id INT NULL,
  cargo DECIMAL(14,2) NOT NULL DEFAULT 0,
  abono DECIMAL(14,2) NOT NULL DEFAULT 0,
  cuenta_contable VARCHAR(60) NOT NULL,
  descripcion VARCHAR(255) NULL,
  conciliado TINYINT(1) NOT NULL DEFAULT 0,
  fecha_poliza DATETIME NOT NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS llantas_unidades (
  id INT AUTO_INCREMENT PRIMARY KEY,
  unidad_id INT NOT NULL,
  posicion VARCHAR(20) NOT NULL,
  marca VARCHAR(80) NULL,
  serie VARCHAR(100) NULL,
  km_instalacion DECIMAL(12,2) NULL,
  km_retiro DECIMAL(12,2) NULL,
  estatus VARCHAR(30) NOT NULL DEFAULT 'ACTIVA',
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_lu_unidad FOREIGN KEY (unidad_id) REFERENCES unidades_moviles(id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS refacciones_movimientos (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  unidad_id INT NULL,
  refaccion VARCHAR(120) NOT NULL,
  tipo_movimiento VARCHAR(20) NOT NULL,
  cantidad DECIMAL(12,3) NOT NULL,
  costo_total DECIMAL(14,2) NOT NULL DEFAULT 0,
  orden_mantenimiento_id INT NULL,
  fecha_movimiento DATETIME NOT NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_rm_unidad FOREIGN KEY (unidad_id) REFERENCES unidades_moviles(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS rrhh_turnos (
  id INT AUTO_INCREMENT PRIMARY KEY,
  personal_id INT NOT NULL,
  fecha DATE NOT NULL,
  turno VARCHAR(20) NOT NULL,
  horas_programadas DECIMAL(5,2) NOT NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uq_turno_personal_fecha (personal_id, fecha),
  CONSTRAINT fk_rt_personal FOREIGN KEY (personal_id) REFERENCES personal(id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS rrhh_incidencias (
  id INT AUTO_INCREMENT PRIMARY KEY,
  personal_id INT NOT NULL,
  tipo VARCHAR(40) NOT NULL,
  impacto_nomina DECIMAL(12,2) NOT NULL DEFAULT 0,
  descripcion TEXT NULL,
  fecha_incidencia DATE NOT NULL,
  estatus VARCHAR(20) NOT NULL DEFAULT 'ACTIVA',
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_ri_personal FOREIGN KEY (personal_id) REFERENCES personal(id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS operacion_offline_queue (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  modulo VARCHAR(60) NOT NULL,
  entidad VARCHAR(60) NOT NULL,
  payload JSON NOT NULL,
  estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fecha_sync DATETIME NULL
) ENGINE=InnoDB;