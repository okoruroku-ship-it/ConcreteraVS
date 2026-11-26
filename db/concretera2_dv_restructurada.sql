-- ============================================================
-- CONCRETERA ERP MASTER SQL (BD + REESTRUCTURA + MIGRACIONES)
-- Archivo consolidado para levantar el sistema completo.
-- Generado: 2026-02-18
-- ============================================================



-- ================= BEGIN: concretera2_db_reestructurada.sql =================

-- Reestructura compatible con DAOs actuales (MySQL 8+)
-- Objetivo: mantener funciones existentes sin cambiar lógica de aplicación

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

CREATE DATABASE IF NOT EXISTS concretera2_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE concretera2_db;

CREATE TABLE IF NOT EXISTS concreteras (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(150) NOT NULL UNIQUE,
  direccion VARCHAR(255) NULL,
  telefono VARCHAR(20) NULL,
  correo VARCHAR(150) NULL,
  produccion_diaria DOUBLE DEFAULT 0,
  num_trabajadores INT DEFAULT 0,
  num_camiones INT DEFAULT 0,
  hora_apertura VARCHAR(20) NULL,
  hora_cierre VARCHAR(20) NULL,
  responsable VARCHAR(150) NULL,
  telefono_responsable VARCHAR(20) NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS usuarios (
  id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) NOT NULL UNIQUE,
  password VARCHAR(100) NOT NULL,
  nombre_completo VARCHAR(120) NOT NULL,
  correo VARCHAR(150) NULL,
  rol ENUM('ADMIN','LABORATORIO','VENTA','CONTADURIA','ADMINISTRACION','GERENTE','COMPRADOR') NOT NULL,
  planta_id INT NULL,
  last_login DATETIME NULL,
  activo TINYINT(1) DEFAULT 1,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_usuario_planta (planta_id),
  CONSTRAINT fk_usuarios_planta FOREIGN KEY (planta_id) REFERENCES concreteras(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(100) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  email VARCHAR(150) NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS clientes (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(150) NOT NULL,
  direccion VARCHAR(255) NULL,
  telefono VARCHAR(20) NULL,
  correo VARCHAR(150) NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_cliente_nombre (nombre)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS materiales (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(120) NOT NULL,
  tipo VARCHAR(80) NULL,
  unidad_medida VARCHAR(30) NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_material_nombre (nombre)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS inventario (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(150) NOT NULL,
  descripcion TEXT NULL,
  cantidad DECIMAL(14,3) NOT NULL DEFAULT 0,
  precio DECIMAL(12,2) DEFAULT 0,
  ubicacion VARCHAR(150) NULL,
  planta INT NULL,
  material_id INT NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fechaActualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_inventario_planta (planta),
  INDEX idx_inventario_material (material_id),
  INDEX idx_inventario_ubicacion (ubicacion),
  CONSTRAINT fk_inventario_planta FOREIGN KEY (planta) REFERENCES concreteras(id) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT fk_inventario_material FOREIGN KEY (material_id) REFERENCES materiales(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS consumo_inventario (
  id INT AUTO_INCREMENT PRIMARY KEY,
  planta_id INT NOT NULL,
  material_id INT NOT NULL,
  cantidad DECIMAL(14,3) NOT NULL,
  motivo VARCHAR(255) NULL,
  fecha_consumo DATETIME NOT NULL,
  registrado_por VARCHAR(120) NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_consumo_planta (planta_id),
  INDEX idx_consumo_material (material_id),
  INDEX idx_consumo_fecha (fecha_consumo),
  CONSTRAINT fk_consumo_planta FOREIGN KEY (planta_id) REFERENCES concreteras(id) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_consumo_material FOREIGN KEY (material_id) REFERENCES materiales(id) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS inventario_agregados (
  id INT AUTO_INCREMENT PRIMARY KEY,
  material_tipo VARCHAR(80) NOT NULL,
  nombre_especifico VARCHAR(120) NOT NULL,
  cantidad DECIMAL(14,3) NOT NULL DEFAULT 0,
  precio_unitario DECIMAL(12,2) DEFAULT 0,
  unidad_medida VARCHAR(30) NULL,
  planta_id INT NOT NULL,
  ultima_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_agregado_planta (planta_id),
  CONSTRAINT fk_agregado_planta FOREIGN KEY (planta_id) REFERENCES concreteras(id) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS formulas (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre_formula VARCHAR(120) NOT NULL,
  arena DECIMAL(12,3) DEFAULT 0,
  grava DECIMAL(12,3) DEFAULT 0,
  cemento DECIMAL(12,3) DEFAULT 0,
  agua DECIMAL(12,3) DEFAULT 0,
  aditivo1 DECIMAL(12,3) DEFAULT 0,
  aditivo2 DECIMAL(12,3) DEFAULT 0,
  aditivo3 DECIMAL(12,3) DEFAULT 0,
  diesel DECIMAL(12,3) DEFAULT 0,
  d46 DECIMAL(12,3) DEFAULT 0,
  b19 DECIMAL(12,3) DEFAULT 0,
  grava_3_4 DECIMAL(12,3) DEFAULT 0,
  grava_3_8 DECIMAL(12,3) DEFAULT 0,
  precio DECIMAL(12,2) DEFAULT 0,
  usuario_id INT NOT NULL,
  planta_id INT NULL,
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_formula_usuario (usuario_id),
  INDEX idx_formula_planta (planta_id),
  UNIQUE KEY uq_formula_planta_nombre (planta_id, nombre_formula),
  CONSTRAINT fk_formula_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_formula_planta FOREIGN KEY (planta_id) REFERENCES concreteras(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS mantenimientos (
  id INT AUTO_INCREMENT PRIMARY KEY,
  folio VARCHAR(50) NOT NULL UNIQUE,
  tipoCamion VARCHAR(100) NULL,
  descripcionProblema TEXT NULL,
  responsableGerente VARCHAR(150) NULL,
  fechaSolicitud DATETIME NULL,
  estado VARCHAR(40) NOT NULL DEFAULT 'PENDIENTE',
  presupuesto DECIMAL(12,2) NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_mantenimiento_estado (estado),
  INDEX idx_mantenimiento_fecha (fechaSolicitud)
) ENGINE=InnoDB;

CREATE OR REPLACE VIEW mantenimiento AS
SELECT id, folio, tipoCamion AS tipoEquipo, NULL AS equipo, fechaSolicitud AS fechaMantenimiento,
       NULL AS responsableMantenimiento, responsableGerente AS responsableOrden,
       NULL AS planta, descripcionProblema AS comentarios, estado,
       fechaSolicitud AS fechaCreacion, NULL AS fechaActualizacion,
       NULL AS tipoMantenimiento, NULL AS prioridad,
       NULL AS observacionesPostMantenimiento, NULL AS kilometraje,
       fecha_registro
FROM mantenimientos;

CREATE TABLE IF NOT EXISTS proveedores (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(150) NOT NULL,
  contacto VARCHAR(150) NULL,
  telefono VARCHAR(20) NULL,
  correo VARCHAR(150) NULL,
  direccion VARCHAR(255) NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_proveedor_nombre (nombre)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS orden_compra (
  id INT AUTO_INCREMENT PRIMARY KEY,
  proveedor_id INT NOT NULL,
  material_id INT NOT NULL,
  cantidad DECIMAL(12,3) NOT NULL,
  fecha_orden DATE NOT NULL,
  estado VARCHAR(40) NOT NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_orden_estado (estado),
  CONSTRAINT fk_orden_proveedor FOREIGN KEY (proveedor_id) REFERENCES proveedores(id) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_orden_material FOREIGN KEY (material_id) REFERENCES materiales(id) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS obras (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(150) NOT NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS productos (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(150) NOT NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS notas_ventas (
  id INT AUTO_INCREMENT PRIMARY KEY,
  id_for INT NULL,
  cliente INT NULL,
  cliente_id INT NULL,
  fecha DATE NOT NULL,
  tipo_pago VARCHAR(40) NOT NULL DEFAULT 'Contado',
  dias_credito INT NULL,
  total DECIMAL(12,2) NOT NULL DEFAULT 0,
  estatus VARCHAR(60) NOT NULL DEFAULT 'Cotización',
  estado_venta VARCHAR(80) NOT NULL DEFAULT 'Pendiente para venta',
  autorizada_por_vendedor TINYINT(1) DEFAULT 0,
  aceptada_por_gerente TINYINT(1) DEFAULT 0,
  fecha_autorizacion_vendedor DATETIME NULL,
  fecha_aceptacion_gerente DATETIME NULL,
  porcentaje_pagado DECIMAL(5,2) DEFAULT 0,
  dias_restantes_credito INT NULL,
  dias_restantes INT NULL,
  planta_id INT NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_notaventa_cliente (cliente),
  INDEX idx_notaventa_clienteid (cliente_id),
  INDEX idx_notaventa_estado (estado_venta),
  INDEX idx_notaventa_planta (planta_id),
  CONSTRAINT fk_notaventa_cliente FOREIGN KEY (cliente) REFERENCES clientes(id) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT fk_notaventa_clienteid FOREIGN KEY (cliente_id) REFERENCES clientes(id) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT fk_notaventa_planta FOREIGN KEY (planta_id) REFERENCES concreteras(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

DROP TRIGGER IF EXISTS bi_notas_ventas_sync_cliente;
DELIMITER $$
CREATE TRIGGER bi_notas_ventas_sync_cliente
BEFORE INSERT ON notas_ventas
FOR EACH ROW
BEGIN
  IF NEW.cliente IS NULL AND NEW.cliente_id IS NOT NULL THEN
    SET NEW.cliente = NEW.cliente_id;
  END IF;
  IF NEW.cliente_id IS NULL AND NEW.cliente IS NOT NULL THEN
    SET NEW.cliente_id = NEW.cliente;
  END IF;
END$$
DELIMITER ;

DROP TRIGGER IF EXISTS bu_notas_ventas_sync_cliente;
DELIMITER $$
CREATE TRIGGER bu_notas_ventas_sync_cliente
BEFORE UPDATE ON notas_ventas
FOR EACH ROW
BEGIN
  IF NEW.cliente IS NULL AND NEW.cliente_id IS NOT NULL THEN
    SET NEW.cliente = NEW.cliente_id;
  END IF;
  IF NEW.cliente_id IS NULL AND NEW.cliente IS NOT NULL THEN
    SET NEW.cliente_id = NEW.cliente;
  END IF;
END$$
DELIMITER ;

CREATE TABLE IF NOT EXISTS nota_venta_detalle (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nota_venta_id INT NOT NULL,
  producto_id INT NULL,
  cantidad DECIMAL(12,3) NOT NULL,
  precio_unitario DECIMAL(12,2) NOT NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_nvd_nota (nota_venta_id),
  CONSTRAINT fk_nvd_nota FOREIGN KEY (nota_venta_id) REFERENCES notas_ventas(id) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_nvd_producto FOREIGN KEY (producto_id) REFERENCES productos(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS pagos (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nota_venta_id INT NOT NULL,
  monto DECIMAL(12,2) NOT NULL,
  metodo_pago VARCHAR(50) NOT NULL,
  referencia VARCHAR(100) NULL,
  notas TEXT NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_pago_nota (nota_venta_id),
  CONSTRAINT fk_pago_nota FOREIGN KEY (nota_venta_id) REFERENCES notas_ventas(id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS pedidos (
  id INT AUTO_INCREMENT PRIMARY KEY,
  cliente INT NULL,
  fecha DATE NOT NULL,
  cantidad DECIMAL(12,3) NOT NULL,
  estado VARCHAR(50) NULL,
  obra INT NULL,
  producto INT NULL,
  planta INT NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_pedido_cliente (cliente),
  INDEX idx_pedido_planta (planta),
  CONSTRAINT fk_pedido_cliente FOREIGN KEY (cliente) REFERENCES clientes(id) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT fk_pedido_obra FOREIGN KEY (obra) REFERENCES obras(id) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT fk_pedido_producto FOREIGN KEY (producto) REFERENCES productos(id) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT fk_pedido_planta FOREIGN KEY (planta) REFERENCES concreteras(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS pruebas_calidad (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nota_venta_id INT NOT NULL,
  fecha_colado DATE NOT NULL,
  resistencia_objetivo DECIMAL(10,2) NOT NULL,
  revenimiento DECIMAL(10,2) NULL,
  temperatura DECIMAL(10,2) NULL,
  r7 DECIMAL(10,2) NULL,
  r14 DECIMAL(10,2) NULL,
  r28 DECIMAL(10,2) NULL,
  usuario_id INT NOT NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_prueba_usuario (usuario_id),
  CONSTRAINT fk_prueba_nota FOREIGN KEY (nota_venta_id) REFERENCES notas_ventas(id) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_prueba_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS frentes (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(120) NOT NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS transportistas (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(120) NOT NULL,
  telefono VARCHAR(20) NULL,
  placas VARCHAR(20) NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS remisiones (
  id INT AUTO_INCREMENT PRIMARY KEY,
  folio VARCHAR(80) NOT NULL UNIQUE,
  nota_venta_id INT NULL,
  cliente_id INT NULL,
  transportista VARCHAR(120) NULL,
  frente VARCHAR(120) NULL,
  num_contrato VARCHAR(80) NULL,
  destino VARCHAR(255) NULL,
  tipo_contratacion VARCHAR(80) NULL,
  observaciones TEXT NULL,
  producto VARCHAR(150) NULL,
  cantidad DECIMAL(12,3) DEFAULT 0,
  usuario_registro INT NULL,
  fecha_entrega DATETIME NULL,
  conductor VARCHAR(120) NULL,
  total DECIMAL(12,2) DEFAULT 0,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_remision_nota (nota_venta_id),
  INDEX idx_remision_cliente (cliente_id),
  CONSTRAINT fk_remision_nota FOREIGN KEY (nota_venta_id) REFERENCES notas_ventas(id) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT fk_remision_cliente FOREIGN KEY (cliente_id) REFERENCES clientes(id) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT fk_remision_usuario FOREIGN KEY (usuario_registro) REFERENCES usuarios(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS remisiones_detalle (
  id INT AUTO_INCREMENT PRIMARY KEY,
  remision_id INT NOT NULL,
  producto_id INT NULL,
  cantidad DECIMAL(12,3) NOT NULL,
  precio_unitario DECIMAL(12,2) NOT NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_rd_remision FOREIGN KEY (remision_id) REFERENCES remisiones(id) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_rd_producto FOREIGN KEY (producto_id) REFERENCES productos(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS personal (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre_completo VARCHAR(150) NOT NULL,
  puesto VARCHAR(120) NULL,
  telefono VARCHAR(20) NULL,
  seguro_social VARCHAR(40) NULL,
  planta INT NULL,
  estado VARCHAR(30) NULL,
  edad INT NULL,
  rfc VARCHAR(20) NULL,
  curp VARCHAR(30) NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_personal_planta (planta),
  CONSTRAINT fk_personal_planta FOREIGN KEY (planta) REFERENCES concreteras(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS unidades_moviles (
  id INT AUTO_INCREMENT PRIMARY KEY,
  tipo VARCHAR(60) NOT NULL,
  marca VARCHAR(80) NULL,
  modelo VARCHAR(80) NULL,
  placas VARCHAR(20) NULL,
  motor VARCHAR(50) NULL,
  kilometraje DECIMAL(12,2) DEFAULT 0,
  consumo_diesel DECIMAL(12,3) DEFAULT 0,
  consumo_gasolina DECIMAL(12,3) DEFAULT 0,
  planta INT NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_unidad_planta (planta),
  CONSTRAINT fk_unidad_planta FOREIGN KEY (planta) REFERENCES concreteras(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS responsables (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(150) NOT NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS produccion (
  id INT AUTO_INCREMENT PRIMARY KEY,
  concretera VARCHAR(150) NULL,
  cantidad_producida DECIMAL(12,3) DEFAULT 0,
  fecha DATE NULL,
  id_concretera INT NULL,
  id_responsable INT NULL,
  cantidad_diaria DECIMAL(12,3) DEFAULT 0,
  cantidad_semanal DECIMAL(12,3) DEFAULT 0,
  cantidad_mensual DECIMAL(12,3) DEFAULT 0,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_produccion_concretera (id_concretera),
  INDEX idx_produccion_responsable (id_responsable),
  CONSTRAINT fk_prod_concretera FOREIGN KEY (id_concretera) REFERENCES concreteras(id) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT fk_prod_responsable FOREIGN KEY (id_responsable) REFERENCES responsables(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS reportes (
  id INT AUTO_INCREMENT PRIMARY KEY,
  tipo VARCHAR(80) NULL,
  nombre VARCHAR(150) NULL,
  fecha_generacion DATETIME DEFAULT CURRENT_TIMESTAMP,
  parametros TEXT NULL,
  id_usuario INT NULL,
  titulo VARCHAR(150) NULL,
  descripcion TEXT NULL,
  fecha_creacion DATETIME DEFAULT CURRENT_TIMESTAMP,
  usuario_id INT NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_reporte_tipo (tipo),
  INDEX idx_reporte_usuario (id_usuario),
  CONSTRAINT fk_reporte_id_usuario FOREIGN KEY (id_usuario) REFERENCES usuarios(id) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT fk_reporte_usuario_id FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

ALTER TABLE personal
  ADD COLUMN IF NOT EXISTS fecha_ingreso DATE NULL,
  ADD COLUMN IF NOT EXISTS fecha_alta_imss DATE NULL;

ALTER TABLE notas_ventas
  ADD COLUMN IF NOT EXISTS remision_folio VARCHAR(80) NULL,
  ADD COLUMN IF NOT EXISTS fc_requerido TINYINT(1) NOT NULL DEFAULT 0;

ALTER TABLE notas_ventas
  ADD COLUMN IF NOT EXISTS origen_cotizacion VARCHAR(20) NULL DEFAULT 'formula' AFTER formula_id,
  ADD COLUMN IF NOT EXISTS volumen_m3 DECIMAL(10,3) NULL AFTER origen_cotizacion,
  ADD COLUMN IF NOT EXISTS ubicacion_suministro VARCHAR(255) NULL AFTER volumen_m3,
  ADD COLUMN IF NOT EXISTS fecha_suministro DATE NULL AFTER ubicacion_suministro,
  ADD COLUMN IF NOT EXISTS fecha_programada_surtir DATETIME NULL AFTER fecha_suministro,
  ADD COLUMN IF NOT EXISTS clausulas_pago TEXT NULL AFTER fecha_programada_surtir,
  ADD COLUMN IF NOT EXISTS clausulas_suministro TEXT NULL AFTER clausulas_pago;

CREATE TABLE IF NOT EXISTS inventario_materia_prima (
  id INT AUTO_INCREMENT PRIMARY KEY,
  planta_id INT NOT NULL,
  material_id INT NULL,
  tipo_control ENUM('UNIDAD_MIXTA','UNIDAD_VOLUMEN') NOT NULL,
  categoria VARCHAR(80) NOT NULL,
  unidad_medida VARCHAR(30) NOT NULL,
  descripcion_quimica TEXT NULL,
  cantidad_actual DECIMAL(14,3) NOT NULL DEFAULT 0,
  costo_unitario DECIMAL(12,2) NOT NULL DEFAULT 0,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_invmp_planta (planta_id),
  CONSTRAINT fk_invmp_planta FOREIGN KEY (planta_id) REFERENCES concreteras(id) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_invmp_material FOREIGN KEY (material_id) REFERENCES materiales(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS laboratorio_material_ficha (
  id INT AUTO_INCREMENT PRIMARY KEY,
  material_id INT NOT NULL,
  ph DECIMAL(6,3) NULL,
  densidad DECIMAL(10,4) NULL,
  humedad DECIMAL(6,3) NULL,
  pureza DECIMAL(6,3) NULL,
  observaciones TEXT NULL,
  usuario_id INT NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_labmat_material (material_id),
  CONSTRAINT fk_labmat_material FOREIGN KEY (material_id) REFERENCES materiales(id) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_labmat_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS surtidos_inventario (
  id INT AUTO_INCREMENT PRIMARY KEY,
  planta_id INT NOT NULL,
  material_id INT NOT NULL,
  cantidad DECIMAL(14,3) NOT NULL,
  unidad_medida VARCHAR(30) NOT NULL,
  tipo_movimiento ENUM('SURTIDO','AJUSTE') NOT NULL DEFAULT 'SURTIDO',
  usuario_dosificador INT NULL,
  referencia VARCHAR(100) NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_surtido_planta (planta_id),
  CONSTRAINT fk_surtido_planta FOREIGN KEY (planta_id) REFERENCES concreteras(id) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_surtido_material FOREIGN KEY (material_id) REFERENCES materiales(id) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_surtido_usuario FOREIGN KEY (usuario_dosificador) REFERENCES usuarios(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS tickets_bascula (
  id INT AUTO_INCREMENT PRIMARY KEY,
  folio_ticket VARCHAR(80) NOT NULL UNIQUE,
  tipo_movimiento ENUM('ENTRADA','SALIDA') NOT NULL,
  remision_id INT NULL,
  nota_venta_id INT NULL,
  peso_bruto DECIMAL(12,3) NULL,
  peso_tara DECIMAL(12,3) NULL,
  peso_neto DECIMAL(12,3) NULL,
  observaciones TEXT NULL,
  registrado_por INT NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_ticket_remision FOREIGN KEY (remision_id) REFERENCES remisiones(id) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT fk_ticket_nota FOREIGN KEY (nota_venta_id) REFERENCES notas_ventas(id) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT fk_ticket_usuario FOREIGN KEY (registrado_por) REFERENCES usuarios(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS agenda_pedidos (
  id INT AUTO_INCREMENT PRIMARY KEY,
  pedido_id INT NULL,
  nota_venta_id INT NULL,
  planta_id INT NULL,
  fecha_programada DATETIME NOT NULL,
  estado VARCHAR(40) NOT NULL DEFAULT 'PROGRAMADO',
  solo_lectura_vendedor TINYINT(1) NOT NULL DEFAULT 1,
  solo_lectura_dosificador TINYINT(1) NOT NULL DEFAULT 1,
  editable_logistica TINYINT(1) NOT NULL DEFAULT 1,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_agenda_pedido FOREIGN KEY (pedido_id) REFERENCES pedidos(id) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT fk_agenda_nota FOREIGN KEY (nota_venta_id) REFERENCES notas_ventas(id) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT fk_agenda_planta FOREIGN KEY (planta_id) REFERENCES concreteras(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS servicios_adicionales (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nota_venta_id INT NULL,
  cliente_id INT NULL,
  descripcion VARCHAR(255) NOT NULL,
  costo DECIMAL(12,2) NOT NULL DEFAULT 0,
  estado VARCHAR(40) NOT NULL DEFAULT 'PENDIENTE',
  fecha_servicio DATETIME NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_servicio_nota FOREIGN KEY (nota_venta_id) REFERENCES notas_ventas(id) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT fk_servicio_cliente FOREIGN KEY (cliente_id) REFERENCES clientes(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS cronograma_entregas (
  id INT AUTO_INCREMENT PRIMARY KEY,
  remision_id INT NULL,
  planta_id INT NULL,
  hora_salida DATETIME NULL,
  hora_llegada DATETIME NULL,
  hora_entrega DATETIME NULL,
  estado VARCHAR(40) NOT NULL DEFAULT 'EN_RUTA',
  notas TEXT NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_crono_remision FOREIGN KEY (remision_id) REFERENCES remisiones(id) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT fk_crono_planta FOREIGN KEY (planta_id) REFERENCES concreteras(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS facturacion_remision (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nota_venta_id INT NOT NULL,
  remision_id INT NOT NULL,
  numero_factura VARCHAR(80) NULL,
  fc_validado TINYINT(1) NOT NULL DEFAULT 0,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uq_fact_nota_rem (nota_venta_id, remision_id),
  CONSTRAINT fk_factrem_nota FOREIGN KEY (nota_venta_id) REFERENCES notas_ventas(id) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_factrem_remision FOREIGN KEY (remision_id) REFERENCES remisiones(id) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE OR REPLACE VIEW vw_concentrado_pagos AS
SELECT
  n.id AS nota_venta_id,
  n.cliente,
  c.nombre AS cliente_nombre,
  n.planta_id,
  n.total,
  IFNULL((SELECT SUM(p.monto) FROM pagos p WHERE p.nota_venta_id = n.id), 0) AS total_pagado,
  (n.total - IFNULL((SELECT SUM(p.monto) FROM pagos p WHERE p.nota_venta_id = n.id), 0)) AS adeudo
FROM notas_ventas n
LEFT JOIN clientes c ON c.id = n.cliente;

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

SET FOREIGN_KEY_CHECKS = 1;

-- ================= END: concretera2_db_reestructurada.sql =================



-- ================= BEGIN: migracion_operacion_relacional_20260218.sql =================

-- Migracion operativa relacional - 2026-02-18
-- Ejecutar en MySQL 8.x

ALTER TABLE formulas
    ADD COLUMN IF NOT EXISTS cemento DECIMAL(10,3) NOT NULL DEFAULT 0 AFTER grava;

ALTER TABLE notas_ventas
    ADD COLUMN IF NOT EXISTS formula_id INT NULL AFTER planta_id;

ALTER TABLE notas_ventas
    ADD CONSTRAINT fk_notaventa_formula
    FOREIGN KEY (formula_id) REFERENCES formulas(id)
    ON DELETE SET NULL ON UPDATE CASCADE;

ALTER TABLE inventario_agregados
    ADD COLUMN IF NOT EXISTS punto_reorden DECIMAL(14,3) NOT NULL DEFAULT 0 AFTER unidad_medida;

ALTER TABLE inventario_agregados
    ADD UNIQUE KEY uq_agregado_planta_tipo_nombre (planta_id, material_tipo, nombre_especifico);

CREATE TABLE IF NOT EXISTS laboratorio_aprobaciones (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nota_venta_id INT NOT NULL,
    formula_id INT NOT NULL,
    slump DECIMAL(10,3) NOT NULL,
    slump_min DECIMAL(10,3) NOT NULL,
    slump_max DECIMAL(10,3) NOT NULL,
    estado ENUM('APROBADO','RECHAZADO') NOT NULL,
    observaciones TEXT NULL,
    aprobado_por INT NOT NULL,
    fecha_aprobacion DATETIME NOT NULL,
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_lab_aprob_nota (nota_venta_id),
    INDEX idx_lab_aprob_estado (estado),
    CONSTRAINT fk_lab_aprob_nota FOREIGN KEY (nota_venta_id) REFERENCES notas_ventas(id) ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_lab_aprob_formula FOREIGN KEY (formula_id) REFERENCES formulas(id) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_lab_aprob_usuario FOREIGN KEY (aprobado_por) REFERENCES usuarios(id) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS movimientos_inventario_agregados (
    id INT AUTO_INCREMENT PRIMARY KEY,
    inventario_agregado_id INT NOT NULL,
    nota_venta_id INT NULL,
    formula_id INT NULL,
    remision_id INT NULL,
    tipo_movimiento ENUM('SALIDA_PRODUCCION','ENTRADA_SUMINISTRO','AJUSTE') NOT NULL,
    cantidad DECIMAL(14,3) NOT NULL,
    usuario_id INT NOT NULL,
    observaciones VARCHAR(255) NULL,
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_movagg_nota (nota_venta_id),
    INDEX idx_movagg_remision (remision_id),
    INDEX idx_movagg_tipo (tipo_movimiento),
    CONSTRAINT fk_movagg_inv FOREIGN KEY (inventario_agregado_id) REFERENCES inventario_agregados(id) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_movagg_nota FOREIGN KEY (nota_venta_id) REFERENCES notas_ventas(id) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT fk_movagg_formula FOREIGN KEY (formula_id) REFERENCES formulas(id) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT fk_movagg_remision FOREIGN KEY (remision_id) REFERENCES remisiones(id) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT fk_movagg_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS notas_suministro (
    id INT AUTO_INCREMENT PRIMARY KEY,
    planta_id INT NOT NULL,
    proveedor_id INT NULL,
    gerente_id INT NOT NULL,
    material_tipo VARCHAR(80) NOT NULL,
    nombre_especifico VARCHAR(150) NOT NULL,
    cantidad DECIMAL(14,3) NOT NULL,
    unidad_medida VARCHAR(30) NOT NULL,
    precio_unitario DECIMAL(12,3) NOT NULL,
    firma_proveedor TEXT NOT NULL,
    firma_gerente TEXT NOT NULL,
    observaciones TEXT NULL,
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_notasum_planta (planta_id),
    CONSTRAINT fk_notasum_planta FOREIGN KEY (planta_id) REFERENCES concreteras(id) ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_notasum_proveedor FOREIGN KEY (proveedor_id) REFERENCES proveedores(id) ON DELETE SET NULL ON UPDATE CASCADE,
    CONSTRAINT fk_notasum_gerente FOREIGN KEY (gerente_id) REFERENCES usuarios(id) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

-- ================= END: migracion_operacion_relacional_20260218.sql =================



-- ================= BEGIN: migracion_erp_24_funciones_20260218.sql =================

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

-- ================= END: migracion_erp_24_funciones_20260218.sql =================



-- ================= BEGIN: migracion_erp_24_funciones_complemento_20260218.sql =================

-- Complemento ERP 24 funciones
-- Fecha: 2026-02-18

ALTER TABLE formulas
  ADD COLUMN IF NOT EXISTS diesel DECIMAL(12,3) NOT NULL DEFAULT 0,
  ADD COLUMN IF NOT EXISTS d46 DECIMAL(12,3) NOT NULL DEFAULT 0,
  ADD COLUMN IF NOT EXISTS b19 DECIMAL(12,3) NOT NULL DEFAULT 0,
  ADD COLUMN IF NOT EXISTS grava_3_4 DECIMAL(12,3) NOT NULL DEFAULT 0,
  ADD COLUMN IF NOT EXISTS grava_3_8 DECIMAL(12,3) NOT NULL DEFAULT 0,
  ADD COLUMN IF NOT EXISTS planta_id INT NULL,
  ADD COLUMN IF NOT EXISTS bloqueada TINYINT(1) NOT NULL DEFAULT 0,
  ADD COLUMN IF NOT EXISTS motivo_bloqueo VARCHAR(255) NULL;

UPDATE formulas f
JOIN usuarios u ON u.id = f.usuario_id
SET f.planta_id = u.planta_id
WHERE f.planta_id IS NULL;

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

-- ================= END: migracion_erp_24_funciones_complemento_20260218.sql =================



-- ================= BEGIN: migracion_gobierno_rbac_integridad_20260218.sql =================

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

-- ================= END: migracion_gobierno_rbac_integridad_20260218.sql =================



-- ================= BEGIN: migracion_rbac_seed_20260218.sql =================

-- Semillas RBAC iniciales para no bloquear operacion
-- Fecha: 2026-02-18

INSERT INTO rbac_permisos_rol (rol, modulo, accion, planta_id, permitido)
VALUES
  ('ADMIN', 'OPERACION', 'READ', NULL, 1),
  ('ADMIN', 'VENTAS_LOGISTICA', 'READ', NULL, 1),
  ('ADMIN', 'VENTAS_LOGISTICA', 'WRITE', NULL, 1),
  ('ADMIN', 'VENTAS_CONTRATOS', 'READ', NULL, 1),
  ('ADMIN', 'VENTAS_CONTRATOS', 'WRITE', NULL, 1),
  ('ADMIN', 'CRM', 'READ', NULL, 1),
  ('ADMIN', 'CRM', 'WRITE', NULL, 1),
  ('ADMIN', 'PORTAL_CLIENTE', 'READ', NULL, 1),
  ('ADMIN', 'PRODUCCION', 'READ', NULL, 1),
  ('ADMIN', 'PRODUCCION', 'WRITE', NULL, 1),
  ('ADMIN', 'PRODUCCION', 'WHATIF', NULL, 1),
  ('ADMIN', 'LABORATORIO', 'READ', NULL, 1),
  ('ADMIN', 'LABORATORIO', 'WRITE', NULL, 1),
  ('ADMIN', 'LOGISTICA', 'READ', NULL, 1),
  ('ADMIN', 'COMPRAS', 'READ', NULL, 1),
  ('ADMIN', 'COMPRAS', 'WRITE', NULL, 1),
  ('ADMIN', 'COMPRAS', 'RECEPCION_OC', NULL, 1),
  ('ADMIN', 'FINANZAS', 'READ', NULL, 1),
  ('ADMIN', 'FINANZAS', 'WRITE', NULL, 1),
  ('ADMIN', 'FINANZAS', 'PAGAR_CXP', NULL, 1),
  ('ADMIN', 'FISCAL', 'WRITE', NULL, 1),
  ('ADMIN', 'MANTENIMIENTO', 'READ', NULL, 1),
  ('ADMIN', 'MANTENIMIENTO', 'WRITE', NULL, 1),
  ('ADMIN', 'RH', 'READ', NULL, 1),
  ('ADMIN', 'RH', 'WRITE', NULL, 1),
  ('ADMIN', 'BI', 'WRITE', NULL, 1),
  ('ADMIN', 'BI', 'IA_WRITE', NULL, 1),
  ('ADMIN', 'GOBIERNO', 'ADMIN', NULL, 1),
  ('ADMIN', 'GOBIERNO', 'RBAC_ADMIN', NULL, 1),

  ('VENTA', 'VENTAS_LOGISTICA', 'READ', NULL, 1),
  ('VENTA', 'VENTAS_LOGISTICA', 'WRITE', NULL, 1),
  ('VENTA', 'VENTAS_CONTRATOS', 'READ', NULL, 1),
  ('VENTA', 'VENTAS_CONTRATOS', 'WRITE', NULL, 1),
  ('VENTA', 'CRM', 'READ', NULL, 1),
  ('VENTA', 'CRM', 'WRITE', NULL, 1),
  ('VENTA', 'PORTAL_CLIENTE', 'READ', NULL, 1),
  ('VENTA', 'FISCAL', 'WRITE', NULL, 1),
  ('VENTA', 'PRODUCCION', 'WHATIF', NULL, 1),

  ('GERENTE_PRODUCCION', 'VENTAS_LOGISTICA', 'READ', NULL, 1),
  ('GERENTE_PRODUCCION', 'VENTAS_LOGISTICA', 'WRITE', NULL, 1),
  ('GERENTE_PRODUCCION', 'VENTAS_CONTRATOS', 'READ', NULL, 1),
  ('GERENTE_PRODUCCION', 'CRM', 'READ', NULL, 1),
  ('GERENTE_PRODUCCION', 'PORTAL_CLIENTE', 'READ', NULL, 1),
  ('GERENTE_PRODUCCION', 'PRODUCCION', 'READ', NULL, 1),
  ('GERENTE_PRODUCCION', 'PRODUCCION', 'WRITE', NULL, 1),
  ('GERENTE_PRODUCCION', 'PRODUCCION', 'WHATIF', NULL, 1),
  ('GERENTE_PRODUCCION', 'LABORATORIO', 'READ', NULL, 1),
  ('GERENTE', 'LABORATORIO', 'READ', NULL, 1),
  ('VENTA', 'LABORATORIO', 'READ', NULL, 1),
  ('GERENTE_PRODUCCION', 'OPERACION', 'READ', NULL, 1),
  ('GERENTE', 'OPERACION', 'READ', NULL, 1),
  ('VENTA', 'LOGISTICA', 'READ', NULL, 1),
  ('GERENTE_PRODUCCION', 'LOGISTICA', 'READ', NULL, 1),
  ('GERENTE', 'LOGISTICA', 'READ', NULL, 1),
  ('GERENTE_PRODUCCION', 'MANTENIMIENTO', 'READ', NULL, 1),
  ('GERENTE_PRODUCCION', 'MANTENIMIENTO', 'WRITE', NULL, 1),
  ('GERENTE_PRODUCCION', 'RH', 'READ', NULL, 1),
  ('GERENTE_PRODUCCION', 'BI', 'WRITE', NULL, 1),

  ('GERENTE', 'VENTAS_LOGISTICA', 'READ', NULL, 1),
  ('GERENTE', 'VENTAS_LOGISTICA', 'WRITE', NULL, 1),
  ('GERENTE', 'VENTAS_CONTRATOS', 'READ', NULL, 1),
  ('GERENTE', 'CRM', 'READ', NULL, 1),
  ('GERENTE', 'PORTAL_CLIENTE', 'READ', NULL, 1),
  ('GERENTE', 'PRODUCCION', 'READ', NULL, 1),
  ('GERENTE', 'PRODUCCION', 'WRITE', NULL, 1),
  ('GERENTE', 'PRODUCCION', 'WHATIF', NULL, 1),
  ('GERENTE', 'LABORATORIO', 'READ', NULL, 1),
  ('GERENTE', 'MANTENIMIENTO', 'READ', NULL, 1),
  ('GERENTE', 'MANTENIMIENTO', 'WRITE', NULL, 1),
  ('GERENTE', 'RH', 'READ', NULL, 1),
  ('GERENTE', 'BI', 'WRITE', NULL, 1),

  ('LABORATORIO', 'LABORATORIO', 'READ', NULL, 1),
  ('LABORATORIO', 'LABORATORIO', 'WRITE', NULL, 1),
  ('LABORATORIO', 'OPERACION', 'READ', NULL, 1),

  ('COMPRADOR', 'COMPRAS', 'READ', NULL, 1),
  ('COMPRADOR', 'COMPRAS', 'WRITE', NULL, 1),
  ('COMPRADOR', 'COMPRAS', 'RECEPCION_OC', NULL, 1),
  ('COMPRADOR', 'VENTAS_LOGISTICA', 'READ', NULL, 1),
  ('COMPRADOR', 'LOGISTICA', 'READ', NULL, 1),
  ('COMPRADOR', 'OPERACION', 'READ', NULL, 1),

  ('CONTADURIA', 'FINANZAS', 'READ', NULL, 1),
  ('CONTADURIA', 'FINANZAS', 'WRITE', NULL, 1),
  ('CONTADURIA', 'FINANZAS', 'PAGAR_CXP', NULL, 1),
  ('CONTADURIA', 'COMPRAS', 'READ', NULL, 1),
  ('CONTADURIA', 'PORTAL_CLIENTE', 'READ', NULL, 1),
  ('CONTADURIA', 'LOGISTICA', 'READ', NULL, 1),
  ('CONTADURIA', 'FISCAL', 'WRITE', NULL, 1),
  ('CONTADURIA', 'RH', 'READ', NULL, 1),
  ('CONTADURIA', 'RH', 'WRITE', NULL, 1),
  ('CONTADURIA', 'BI', 'WRITE', NULL, 1),
  ('CONTADURIA', 'OPERACION', 'READ', NULL, 1),

  ('ADMINISTRACION', 'FINANZAS', 'READ', NULL, 1),
  ('ADMINISTRACION', 'FINANZAS', 'WRITE', NULL, 1),
  ('ADMINISTRACION', 'FINANZAS', 'PAGAR_CXP', NULL, 1),
  ('ADMINISTRACION', 'COMPRAS', 'READ', NULL, 1),
  ('ADMINISTRACION', 'PORTAL_CLIENTE', 'READ', NULL, 1),
  ('ADMINISTRACION', 'LOGISTICA', 'READ', NULL, 1),
  ('ADMINISTRACION', 'FISCAL', 'WRITE', NULL, 1),
  ('ADMINISTRACION', 'RH', 'READ', NULL, 1),
  ('ADMINISTRACION', 'RH', 'WRITE', NULL, 1),
  ('ADMINISTRACION', 'BI', 'WRITE', NULL, 1),
  ('ADMINISTRACION', 'OPERACION', 'READ', NULL, 1)
ON DUPLICATE KEY UPDATE permitido = VALUES(permitido);

-- ================= END: migracion_rbac_seed_20260218.sql =================



-- ================= BEGIN: compat_roles_gerente_produccion =================
USE concretera2_db;

-- Compatibilidad de roles usados por la app
ALTER TABLE usuarios
  MODIFY COLUMN rol ENUM('ADMIN','LABORATORIO','VENTA','CONTADURIA','ADMINISTRACION','GERENTE','GERENTE_PRODUCCION','COMPRADOR') NOT NULL;
-- ================= END: compat_roles_gerente_produccion =================

