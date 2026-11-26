ALTER TABLE concreteras
    ADD COLUMN rfc VARCHAR(20) NULL AFTER nombre;

-- Ejemplos de carga
-- UPDATE concreteras SET rfc = 'AAA010101AAA' WHERE id = 1;
-- UPDATE concreteras SET rfc = 'BBB010101BBB' WHERE id = 2;
