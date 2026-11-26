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
