-- Componentes extendidos de formulas para concretera
-- Fecha: 2026-02-19

ALTER TABLE formulas
  ADD COLUMN IF NOT EXISTS diesel DECIMAL(12,3) NOT NULL DEFAULT 0,
  ADD COLUMN IF NOT EXISTS d46 DECIMAL(12,3) NOT NULL DEFAULT 0,
  ADD COLUMN IF NOT EXISTS b19 DECIMAL(12,3) NOT NULL DEFAULT 0,
  ADD COLUMN IF NOT EXISTS grava_3_4 DECIMAL(12,3) NOT NULL DEFAULT 0,
  ADD COLUMN IF NOT EXISTS grava_3_8 DECIMAL(12,3) NOT NULL DEFAULT 0,
  ADD COLUMN IF NOT EXISTS planta_id INT NULL;

-- Backfill de planta desde el usuario creador (si existe)
UPDATE formulas f
JOIN usuarios u ON u.id = f.usuario_id
SET f.planta_id = u.planta_id
WHERE f.planta_id IS NULL;

SET @idx_exists := (
  SELECT COUNT(*)
  FROM information_schema.statistics
  WHERE table_schema = DATABASE()
    AND table_name = 'formulas'
    AND index_name = 'idx_formula_planta'
);
SET @sql_idx := IF(@idx_exists = 0,
  'ALTER TABLE formulas ADD INDEX idx_formula_planta (planta_id)',
  'SELECT 1');
PREPARE stmt_idx FROM @sql_idx;
EXECUTE stmt_idx;
DEALLOCATE PREPARE stmt_idx;

SET @uq_exists := (
  SELECT COUNT(*)
  FROM information_schema.statistics
  WHERE table_schema = DATABASE()
    AND table_name = 'formulas'
    AND index_name = 'uq_formula_planta_nombre'
);
SET @sql_uq := IF(@uq_exists = 0,
  'ALTER TABLE formulas ADD UNIQUE KEY uq_formula_planta_nombre (planta_id, nombre_formula)',
  'SELECT 1');
PREPARE stmt_uq FROM @sql_uq;
EXECUTE stmt_uq;
DEALLOCATE PREPARE stmt_uq;

SET @fk_exists := (
  SELECT COUNT(*)
  FROM information_schema.table_constraints
  WHERE table_schema = DATABASE()
    AND table_name = 'formulas'
    AND constraint_name = 'fk_formula_planta'
    AND constraint_type = 'FOREIGN KEY'
);
SET @sql_fk := IF(@fk_exists = 0,
  'ALTER TABLE formulas ADD CONSTRAINT fk_formula_planta FOREIGN KEY (planta_id) REFERENCES concreteras(id) ON DELETE SET NULL ON UPDATE CASCADE',
  'SELECT 1');
PREPARE stmt_fk FROM @sql_fk;
EXECUTE stmt_fk;
DEALLOCATE PREPARE stmt_fk;
