-- Amplia precision de margenes para capturar precios exactos con IVA
-- Ejemplo: margen comercial 29.186460% => 0.29186460

ALTER TABLE precios_formula_config
    MODIFY COLUMN margen_piso DECIMAL(12,6) NOT NULL DEFAULT 0.120000,
    MODIFY COLUMN margen_comercial DECIMAL(12,6) NOT NULL DEFAULT 0.180000,
    MODIFY COLUMN margen_lista DECIMAL(12,6) NOT NULL DEFAULT 0.220000;
