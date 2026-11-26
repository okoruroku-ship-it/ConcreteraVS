-- Expansion ERP Concretera: 24 funciones por fases
-- Fecha: 2026-02-18

CREATE TABLE IF NOT EXISTS empresas (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre_legal VARCHAR(180) NOT NULL,
  rfc VARCHAR(20) NULL,
  estatus VARCHAR(30) NOT NULL DEFAULT 'ACTIVA',
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

ALTER TABLE concreteras
  ADD COLUMN IF NOT EXISTS empresa_id INT NULL,
  ADD CONSTRAINT fk_concretera_empresa FOREIGN KEY (empresa_id) REFERENCES empresas(id) ON DELETE SET NULL ON UPDATE CASCADE;

CREATE TABLE IF NOT EXISTS contratos_comerciales (
  id INT AUTO_INCREMENT PRIMARY KEY,
  cliente_id INT NOT NULL,
  planta_id INT NULL,
  precio_base_m3 DECIMAL(12,2) NOT NULL,
  ajuste_distancia DECIMAL(12,2) NOT NULL DEFAULT 0,
  ajuste_horario DECIMAL(12,2) NOT NULL DEFAULT 0,
  vigencia_inicio DATE NOT NULL,
  vigencia_fin DATE NULL,
  estatus VARCHAR(30) NOT NULL DEFAULT 'ACTIVO',
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_cc_cliente FOREIGN KEY (cliente_id) REFERENCES clientes(id) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_cc_planta FOREIGN KEY (planta_id) REFERENCES concreteras(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS crm_prospectos (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre_obra VARCHAR(180) NOT NULL,
  cliente_potencial VARCHAR(180) NOT NULL,
  etapa VARCHAR(50) NOT NULL,
  probabilidad DECIMAL(5,2) NOT NULL DEFAULT 0,
  monto_estimado DECIMAL(14,2) NOT NULL DEFAULT 0,
  vendedor_id INT NULL,
  planta_id INT NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_crm_vendedor FOREIGN KEY (vendedor_id) REFERENCES usuarios(id) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT fk_crm_planta FOREIGN KEY (planta_id) REFERENCES concreteras(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS crm_actividades (
  id INT AUTO_INCREMENT PRIMARY KEY,
  prospecto_id INT NOT NULL,
  tipo VARCHAR(60) NOT NULL,
  descripcion TEXT NULL,
  fecha_actividad DATETIME NOT NULL,
  usuario_id INT NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_crma_prospecto FOREIGN KEY (prospecto_id) REFERENCES crm_prospectos(id) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_crma_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS despacho_programacion (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nota_venta_id INT NOT NULL,
  remision_id INT NULL,
  unidad_id INT NULL,
  chofer_id INT NULL,
  ruta VARCHAR(255) NULL,
  ventana_inicio DATETIME NULL,
  ventana_fin DATETIME NULL,
  estado VARCHAR(40) NOT NULL DEFAULT 'PROGRAMADO',
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_dp_nota FOREIGN KEY (nota_venta_id) REFERENCES notas_ventas(id) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_dp_remision FOREIGN KEY (remision_id) REFERENCES remisiones(id) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT fk_dp_unidad FOREIGN KEY (unidad_id) REFERENCES unidades_moviles(id) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT fk_dp_chofer FOREIGN KEY (chofer_id) REFERENCES personal(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS pod_evidencias (
  id INT AUTO_INCREMENT PRIMARY KEY,
  remision_id INT NOT NULL,
  firma_cliente TEXT NULL,
  latitud DECIMAL(11,8) NULL,
  longitud DECIMAL(11,8) NULL,
  foto_url VARCHAR(500) NULL,
  sello_tiempo DATETIME NOT NULL,
  observaciones TEXT NULL,
  CONSTRAINT fk_pod_remision FOREIGN KEY (remision_id) REFERENCES remisiones(id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS devoluciones_concreto (
  id INT AUTO_INCREMENT PRIMARY KEY,
  remision_id INT NOT NULL,
  nota_venta_id INT NOT NULL,
  volumen_devuelto DECIMAL(12,3) NOT NULL,
  causa VARCHAR(120) NOT NULL,
  costo_estimado DECIMAL(12,2) NOT NULL DEFAULT 0,
  registrado_por INT NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_dev_remision FOREIGN KEY (remision_id) REFERENCES remisiones(id) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_dev_nota FOREIGN KEY (nota_venta_id) REFERENCES notas_ventas(id) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_dev_usuario FOREIGN KEY (registrado_por) REFERENCES usuarios(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS requisiciones_compra (
  id INT AUTO_INCREMENT PRIMARY KEY,
  planta_id INT NOT NULL,
  material_id INT NULL,
  cantidad DECIMAL(14,3) NOT NULL,
  prioridad VARCHAR(30) NOT NULL DEFAULT 'MEDIA',
  estado VARCHAR(30) NOT NULL DEFAULT 'SOLICITADA',
  solicitante_id INT NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_req_planta FOREIGN KEY (planta_id) REFERENCES concreteras(id) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_req_material FOREIGN KEY (material_id) REFERENCES materiales(id) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT fk_req_usuario FOREIGN KEY (solicitante_id) REFERENCES usuarios(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS cotizaciones_compra (
  id INT AUTO_INCREMENT PRIMARY KEY,
  requisicion_id INT NOT NULL,
  proveedor_id INT NOT NULL,
  precio_unitario DECIMAL(12,3) NOT NULL,
  tiempo_entrega_dias INT NOT NULL DEFAULT 0,
  estatus VARCHAR(30) NOT NULL DEFAULT 'RECIBIDA',
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_cot_req FOREIGN KEY (requisicion_id) REFERENCES requisiciones_compra(id) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_cot_prov FOREIGN KEY (proveedor_id) REFERENCES proveedores(id) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS cuentas_por_pagar (
  id INT AUTO_INCREMENT PRIMARY KEY,
  proveedor_id INT NOT NULL,
  referencia_tipo VARCHAR(50) NOT NULL,
  referencia_id INT NULL,
  monto_total DECIMAL(14,2) NOT NULL,
  monto_pagado DECIMAL(14,2) NOT NULL DEFAULT 0,
  fecha_vencimiento DATE NULL,
  estado VARCHAR(30) NOT NULL DEFAULT 'PENDIENTE',
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_cpp_proveedor FOREIGN KEY (proveedor_id) REFERENCES proveedores(id) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS bancos_movimientos (
  id INT AUTO_INCREMENT PRIMARY KEY,
  cuenta_banco VARCHAR(80) NOT NULL,
  tipo_movimiento VARCHAR(20) NOT NULL,
  monto DECIMAL(14,2) NOT NULL,
  referencia VARCHAR(120) NULL,
  conciliado TINYINT(1) NOT NULL DEFAULT 0,
  fecha_movimiento DATETIME NOT NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS presupuestos_planta (
  id INT AUTO_INCREMENT PRIMARY KEY,
  planta_id INT NOT NULL,
  periodo VARCHAR(7) NOT NULL,
  presupuesto_ventas DECIMAL(14,2) NOT NULL DEFAULT 0,
  presupuesto_costos DECIMAL(14,2) NOT NULL DEFAULT 0,
  presupuesto_mantenimiento DECIMAL(14,2) NOT NULL DEFAULT 0,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uq_presupuesto_planta_periodo (planta_id, periodo),
  CONSTRAINT fk_pres_planta FOREIGN KEY (planta_id) REFERENCES concreteras(id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS cfdi_eventos (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nota_venta_id INT NOT NULL,
  tipo_evento VARCHAR(40) NOT NULL,
  uuid VARCHAR(80) NULL,
  estatus VARCHAR(40) NOT NULL,
  mensaje TEXT NULL,
  fecha_evento DATETIME NOT NULL,
  CONSTRAINT fk_cfdi_nota FOREIGN KEY (nota_venta_id) REFERENCES notas_ventas(id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS mantenimientos_preventivos (
  id INT AUTO_INCREMENT PRIMARY KEY,
  unidad_id INT NOT NULL,
  km_programado DECIMAL(12,2) NULL,
  horas_programadas DECIMAL(12,2) NULL,
  fecha_programada DATE NULL,
  estatus VARCHAR(30) NOT NULL DEFAULT 'PROGRAMADO',
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_mp_unidad FOREIGN KEY (unidad_id) REFERENCES unidades_moviles(id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS combustible_cargas (
  id INT AUTO_INCREMENT PRIMARY KEY,
  unidad_id INT NOT NULL,
  litros DECIMAL(12,3) NOT NULL,
  costo_total DECIMAL(12,2) NOT NULL,
  kilometraje DECIMAL(12,2) NULL,
  fecha_carga DATETIME NOT NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_cc_unidad FOREIGN KEY (unidad_id) REFERENCES unidades_moviles(id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS rrhh_asistencias (
  id INT AUTO_INCREMENT PRIMARY KEY,
  personal_id INT NOT NULL,
  fecha DATE NOT NULL,
  hora_entrada TIME NULL,
  hora_salida TIME NULL,
  incidencia VARCHAR(80) NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uq_asistencia_personal_fecha (personal_id, fecha),
  CONSTRAINT fk_rha_personal FOREIGN KEY (personal_id) REFERENCES personal(id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS rrhh_nomina (
  id INT AUTO_INCREMENT PRIMARY KEY,
  personal_id INT NOT NULL,
  periodo_inicio DATE NOT NULL,
  periodo_fin DATE NOT NULL,
  sueldo_base DECIMAL(12,2) NOT NULL,
  bonos DECIMAL(12,2) NOT NULL DEFAULT 0,
  deducciones DECIMAL(12,2) NOT NULL DEFAULT 0,
  neto DECIMAL(12,2) NOT NULL,
  estatus VARCHAR(30) NOT NULL DEFAULT 'CALCULADA',
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_rhn_personal FOREIGN KEY (personal_id) REFERENCES personal(id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS auditoria_eventos_inmutable (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  usuario_id INT NULL,
  modulo VARCHAR(80) NOT NULL,
  accion VARCHAR(80) NOT NULL,
  entidad VARCHAR(80) NULL,
  entidad_id VARCHAR(80) NULL,
  payload JSON NULL,
  fecha_evento TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  hash_evento CHAR(64) NULL,
  CONSTRAINT fk_aei_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS backups_registro (
  id INT AUTO_INCREMENT PRIMARY KEY,
  tipo_backup VARCHAR(40) NOT NULL,
  ubicacion VARCHAR(400) NOT NULL,
  checksum VARCHAR(128) NULL,
  resultado VARCHAR(30) NOT NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS dw_fact_ventas (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  fecha DATE NOT NULL,
  planta_id INT NULL,
  cliente_id INT NULL,
  nota_venta_id INT NULL,
  total DECIMAL(14,2) NOT NULL,
  estado_venta VARCHAR(60) NULL,
  fecha_carga TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS dw_fact_produccion (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  fecha DATE NOT NULL,
  planta_id INT NULL,
  nota_venta_id INT NULL,
  formula_id INT NULL,
  volumen_m3 DECIMAL(12,3) NOT NULL,
  costo_estimado DECIMAL(14,2) NOT NULL DEFAULT 0,
  fecha_carga TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS kpi_snapshots (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  planta_id INT NULL,
  kpi_key VARCHAR(80) NOT NULL,
  kpi_valor DECIMAL(14,4) NOT NULL,
  fecha_snapshot DATETIME NOT NULL,
  fuente VARCHAR(80) NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS ia_modelos (
  id INT AUTO_INCREMENT PRIMARY KEY,
  tipo_modelo VARCHAR(80) NOT NULL,
  version_modelo VARCHAR(40) NOT NULL,
  metadatos JSON NULL,
  activo TINYINT(1) NOT NULL DEFAULT 1,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS ia_predicciones (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  modelo_id INT NULL,
  planta_id INT NULL,
  tipo_prediccion VARCHAR(80) NOT NULL,
  fecha_objetivo DATE NOT NULL,
  valor_predicho DECIMAL(14,4) NOT NULL,
  confianza DECIMAL(5,2) NULL,
  detalle JSON NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_iap_modelo FOREIGN KEY (modelo_id) REFERENCES ia_modelos(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE OR REPLACE VIEW vw_kpi_ejecutivo_planta AS
SELECT
  n.planta_id,
  DATE_FORMAT(n.fecha, '%Y-%m') AS periodo,
  COUNT(*) AS total_notas,
  IFNULL(SUM(n.total),0) AS ventas_total,
  IFNULL(AVG(n.total),0) AS ticket_promedio,
  SUM(CASE WHEN LOWER(IFNULL(n.estatus,'')) = 'suministrada' THEN 1 ELSE 0 END) AS notas_suministradas
FROM notas_ventas n
GROUP BY n.planta_id, DATE_FORMAT(n.fecha, '%Y-%m');