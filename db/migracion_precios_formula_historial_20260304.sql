-- Evidencia historica de captura guiada para costos y margenes de formulas
-- No reemplaza registros previos; solo agrega metadatos de soporte/auditoria

SET @db_name = DATABASE();

-- volumen_operacion_base_m3
SET @exists_col = (
  SELECT COUNT(*)
  FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = @db_name
    AND TABLE_NAME = 'precios_formula_config'
    AND COLUMN_NAME = 'volumen_operacion_base_m3'
);
SET @sql_stmt = IF(
  @exists_col = 0,
  'ALTER TABLE precios_formula_config ADD COLUMN volumen_operacion_base_m3 DECIMAL(12,3) NULL AFTER costo_flete_m3',
  'SELECT 1'
);
PREPARE stmt FROM @sql_stmt;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- total_gastos_operacion_mensuales
SET @exists_col = (
  SELECT COUNT(*)
  FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = @db_name
    AND TABLE_NAME = 'precios_formula_config'
    AND COLUMN_NAME = 'total_gastos_operacion_mensuales'
);
SET @sql_stmt = IF(
  @exists_col = 0,
  'ALTER TABLE precios_formula_config ADD COLUMN total_gastos_operacion_mensuales DECIMAL(14,2) NULL AFTER volumen_operacion_base_m3',
  'SELECT 1'
);
PREPARE stmt FROM @sql_stmt;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- detalle_operacion_json
SET @exists_col = (
  SELECT COUNT(*)
  FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = @db_name
    AND TABLE_NAME = 'precios_formula_config'
    AND COLUMN_NAME = 'detalle_operacion_json'
);
SET @sql_stmt = IF(
  @exists_col = 0,
  'ALTER TABLE precios_formula_config ADD COLUMN detalle_operacion_json LONGTEXT NULL AFTER total_gastos_operacion_mensuales',
  'SELECT 1'
);
PREPARE stmt FROM @sql_stmt;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- volumen_flete_entregado_m3
SET @exists_col = (
  SELECT COUNT(*)
  FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = @db_name
    AND TABLE_NAME = 'precios_formula_config'
    AND COLUMN_NAME = 'volumen_flete_entregado_m3'
);
SET @sql_stmt = IF(
  @exists_col = 0,
  'ALTER TABLE precios_formula_config ADD COLUMN volumen_flete_entregado_m3 DECIMAL(12,3) NULL AFTER detalle_operacion_json',
  'SELECT 1'
);
PREPARE stmt FROM @sql_stmt;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- total_gastos_flete_mensuales
SET @exists_col = (
  SELECT COUNT(*)
  FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = @db_name
    AND TABLE_NAME = 'precios_formula_config'
    AND COLUMN_NAME = 'total_gastos_flete_mensuales'
);
SET @sql_stmt = IF(
  @exists_col = 0,
  'ALTER TABLE precios_formula_config ADD COLUMN total_gastos_flete_mensuales DECIMAL(14,2) NULL AFTER volumen_flete_entregado_m3',
  'SELECT 1'
);
PREPARE stmt FROM @sql_stmt;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- detalle_flete_json
SET @exists_col = (
  SELECT COUNT(*)
  FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = @db_name
    AND TABLE_NAME = 'precios_formula_config'
    AND COLUMN_NAME = 'detalle_flete_json'
);
SET @sql_stmt = IF(
  @exists_col = 0,
  'ALTER TABLE precios_formula_config ADD COLUMN detalle_flete_json LONGTEXT NULL AFTER total_gastos_flete_mensuales',
  'SELECT 1'
);
PREPARE stmt FROM @sql_stmt;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- detalle_margenes_json
SET @exists_col = (
  SELECT COUNT(*)
  FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = @db_name
    AND TABLE_NAME = 'precios_formula_config'
    AND COLUMN_NAME = 'detalle_margenes_json'
);
SET @sql_stmt = IF(
  @exists_col = 0,
  'ALTER TABLE precios_formula_config ADD COLUMN detalle_margenes_json LONGTEXT NULL AFTER detalle_flete_json',
  'SELECT 1'
);
PREPARE stmt FROM @sql_stmt;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

