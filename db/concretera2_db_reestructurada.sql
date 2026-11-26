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
END;

DROP TRIGGER IF EXISTS bu_notas_ventas_sync_cliente;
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
END;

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
  ADD COLUMN IF NOT EXISTS origen_cotizacion VARCHAR(20) NULL DEFAULT 'formula',
  ADD COLUMN IF NOT EXISTS volumen_m3 DECIMAL(10,3) NULL,
  ADD COLUMN IF NOT EXISTS ubicacion_suministro VARCHAR(255) NULL,
  ADD COLUMN IF NOT EXISTS fecha_suministro DATE NULL,
  ADD COLUMN IF NOT EXISTS fecha_programada_surtir DATETIME NULL,
  ADD COLUMN IF NOT EXISTS clausulas_pago TEXT NULL,
  ADD COLUMN IF NOT EXISTS clausulas_suministro TEXT NULL;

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
