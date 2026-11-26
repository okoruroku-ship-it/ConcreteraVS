-- Migracion 2026-02-23
-- Modulos: Bitacora de mantenimiento + Carga de diesel + soporte unidades operativas
-- Ejecutar en la BD de produccion (MySQL/MariaDB)

-- 1) Extensiones de unidades moviles (ollas/vehiculos)
ALTER TABLE unidades_moviles
  ADD COLUMN IF NOT EXISTS nombre_unidad VARCHAR(120) NULL AFTER tipo,
  ADD COLUMN IF NOT EXISTS numero_serie VARCHAR(120) NULL AFTER placas,
  ADD COLUMN IF NOT EXISTS anio INT NULL AFTER numero_serie,
  ADD COLUMN IF NOT EXISTS responsable_unidad VARCHAR(150) NULL AFTER anio,
  ADD COLUMN IF NOT EXISTS ubicacion_actual VARCHAR(180) NULL AFTER responsable_unidad;

-- 2) Bitacora operativa de mantenimiento
CREATE TABLE IF NOT EXISTS mantenimiento_bitacora (
  id INT AUTO_INCREMENT PRIMARY KEY,
  unidad_id INT NOT NULL,
  planta_id INT NULL,
  fecha_mantenimiento DATE NOT NULL,
  descripcion_reparacion TEXT NOT NULL,
  piezas_reemplazadas TEXT NULL,
  gestiona_nombre VARCHAR(150) NULL,
  gestiona_firma VARCHAR(255) NULL,
  mecanico_nombre VARCHAR(150) NULL,
  mecanico_firma VARCHAR(255) NULL,
  revisa_nombre VARCHAR(150) NULL,
  revisa_firma VARCHAR(255) NULL,
  creado_por INT NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_mant_bit_unidad (unidad_id),
  INDEX idx_mant_bit_planta (planta_id),
  INDEX idx_mant_bit_fecha (fecha_mantenimiento),
  CONSTRAINT fk_mant_bit_unidad FOREIGN KEY (unidad_id) REFERENCES unidades_moviles(id) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT fk_mant_bit_planta FOREIGN KEY (planta_id) REFERENCES concreteras(id) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT fk_mant_bit_usuario FOREIGN KEY (creado_por) REFERENCES usuarios(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

-- 3) Cargas de diesel por unidad
CREATE TABLE IF NOT EXISTS diesel_cargas (
  id INT AUTO_INCREMENT PRIMARY KEY,
  unidad_id INT NULL,
  placa VARCHAR(30) NOT NULL,
  conductor VARCHAR(150) NOT NULL,
  kilometraje DECIMAL(12,2) NULL DEFAULT 0,
  vehiculo VARCHAR(150) NULL,
  litros DECIMAL(12,3) NOT NULL,
  importe DECIMAL(12,2) NULL DEFAULT 0,
  comision DECIMAL(12,2) NULL DEFAULT 0,
  vendedor VARCHAR(150) NULL,
  planta_id INT NULL,
  creado_por INT NULL,
  fecha_carga DATETIME NOT NULL,
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_diesel_planta (planta_id),
  INDEX idx_diesel_unidad (unidad_id),
  INDEX idx_diesel_fecha (fecha_carga),
  CONSTRAINT fk_diesel_unidad FOREIGN KEY (unidad_id) REFERENCES unidades_moviles(id) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT fk_diesel_planta FOREIGN KEY (planta_id) REFERENCES concreteras(id) ON DELETE SET NULL ON UPDATE CASCADE,
  CONSTRAINT fk_diesel_usuario FOREIGN KEY (creado_por) REFERENCES usuarios(id) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

-- 4) Asegurar existencia de agregado DIESEL (opcional, no sobrescribe si ya existe)
INSERT INTO inventario_agregados (material_tipo, nombre_especifico, cantidad, precio_unitario, unidad_medida, planta_id)
SELECT 'DIESEL', 'DIESEL', 0, 0, 'L', c.id
FROM concreteras c
WHERE NOT EXISTS (
  SELECT 1
  FROM inventario_agregados ia
  WHERE ia.planta_id = c.id
    AND (UPPER(ia.material_tipo) = 'DIESEL' OR UPPER(ia.nombre_especifico) = 'DIESEL')
);
