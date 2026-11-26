-- Planta 1 consistente con una sola config global
-- Objetivo:
-- 1) Mantener una sola carga global para planta 1
-- 2) Hacer que las formulas produzcan un MP coherente con esa misma carga
-- 3) Reproducir los precios finales de marzo para las formulas cargadas en planta 1
--
-- Supuesto matematico:
-- - Margen comercial: 20%
-- - Carga global planta 1: 511.93 = operacion 367.93 + flete 144.00
--
-- Nota importante:
-- - Con una sola config global SI se puede dejar consistente planta 1.
-- - Lo que NO se puede conservar exacto al mismo tiempo es el MP de marzo de C300NB2018
--   y R3507DD2014, porque la imagen de marzo mezcla dos cargas distintas.
-- - Este SQL prioriza consistencia interna:
--     MP calculado por formula -> Costo concreto -> Precio final
--   todo dentro de una sola config global para planta 1.
--
-- Fuente base usada:
-- - FORMULAS SASVK MERIDA 230226.xlsx
-- - Tabla_Maestra_CruzAzul_MAX_LLENA_CON_UTILIDAD.xlsx
--
-- Precision real considerada:
-- - formulas: DECIMAL(12,3)
-- - inventario_agregados.precio_unitario: DECIMAL(12,5)

START TRANSACTION;

-- 1) Configuracion global activa de planta 1
UPDATE precios_formula_config
SET costo_operacion_m3 = 367.9300,
    costo_flete_m3 = 144.0000,
    margen_piso = 0.120000,
    margen_comercial = 0.200000,
    margen_lista = 0.220000
WHERE planta_id = 1
  AND estado = 'APROBADO';

-- 2) Precios unitarios coherentes con la base documental
--    Se dejan B19 y D46 en ml para no romper el consumo de inventario/produccion.
UPDATE inventario_agregados
SET precio_unitario = CASE
        WHEN UPPER(material_tipo) = 'ARENA' THEN 0.26351
        WHEN UPPER(material_tipo) = 'CEMENTO' THEN 4.00000
        WHEN UPPER(material_tipo) = 'GRAVA_3_4' THEN 0.33033
        WHEN UPPER(material_tipo) = 'GRAVA_3_8' THEN 0.33319
        WHEN UPPER(material_tipo) = 'B19' THEN 0.02540
        WHEN UPPER(material_tipo) = 'D46' THEN 0.06175
        WHEN UPPER(material_tipo) = 'AGUA' THEN 0.01000
        ELSE precio_unitario
    END,
    unidad_medida = CASE
        WHEN UPPER(material_tipo) IN ('ARENA', 'CEMENTO', 'GRAVA_3_4', 'GRAVA_3_8') THEN 'kg'
        WHEN UPPER(material_tipo) = 'AGUA' THEN 'L'
        WHEN UPPER(material_tipo) IN ('B19', 'D46') THEN 'ml'
        ELSE unidad_medida
    END
WHERE planta_id = 1
  AND UPPER(material_tipo) IN ('ARENA', 'CEMENTO', 'GRAVA_3_4', 'GRAVA_3_8', 'B19', 'D46', 'AGUA');

-- 3) Crear AGUA si aun no existe en planta 1.
--    Se inserta con cantidad 0 para no inventar stock.
--    Si vas a producir con estas formulas, carga despues el stock real de agua.
INSERT INTO inventario_agregados
    (material_tipo, nombre_especifico, cantidad, precio_unitario, unidad_medida, planta_id)
SELECT 'AGUA', 'Agua', 0.000, 0.01000, 'L', 1
WHERE NOT EXISTS (
    SELECT 1
    FROM inventario_agregados
    WHERE planta_id = 1
      AND UPPER(material_tipo) = 'AGUA'
);

-- 4) Formulas de planta 1 ajustadas para cerrar:
--      MP calculado + 511.93 = costo concreto
--      costo concreto x 1.20 = precio comercial s/IVA
--      precio comercial x 1.16 = precio con IVA
--
--    C150NB2018 -> MP 1461.11 / Costo concreto 1973.04 / Comercial c/IVA 2746.47
UPDATE formulas
SET arena = 991.841,
    grava = 0.000,
    cemento = 223.321,
    agua = 207.785,
    aditivo1 = 0.000,
    aditivo2 = 0.000,
    aditivo3 = 0.000,
    diesel = 0.000,
    d46 = 1116.603,
    b19 = 669.962,
    grava_3_4 = 661.227,
    grava_3_8 = 0.000
WHERE planta_id = 1
  AND nombre_formula = 'C150NB2018';

--    C200NB2018 -> MP 1675.85 / Costo concreto 2187.78 / Comercial c/IVA 3045.39
UPDATE formulas
SET arena = 1066.299,
    grava = 0.000,
    cemento = 264.037,
    agua = 226.016,
    aditivo1 = 0.000,
    aditivo2 = 0.000,
    aditivo3 = 0.000,
    diesel = 0.000,
    d46 = 1320.186,
    b19 = 792.111,
    grava_3_4 = 710.866,
    grava_3_8 = 0.000
WHERE planta_id = 1
  AND nombre_formula = 'C200NB2018';

--    C250NB2018 -> MP 1833.60 / Costo concreto 2345.53 / Comercial c/IVA 3264.98
--    Nota: la tabla de marzo trae una inconsistencia de 1 centavo entre s/IVA y c/IVA.
UPDATE formulas
SET arena = 1086.581,
    grava = 0.000,
    cemento = 297.765,
    agua = 230.632,
    aditivo1 = 0.000,
    aditivo2 = 0.000,
    aditivo3 = 0.000,
    diesel = 0.000,
    d46 = 1488.823,
    b19 = 893.294,
    grava_3_4 = 724.387,
    grava_3_8 = 0.000
WHERE planta_id = 1
  AND nombre_formula = 'C250NB2018';

--    C300NB2018 -> MP consistente con una sola carga global:
--                  MP 1830.88 / Costo concreto 2342.81 / Comercial c/IVA 3261.19
UPDATE formulas
SET arena = 1012.502,
    grava = 0.000,
    cemento = 305.345,
    agua = 217.813,
    aditivo1 = 0.000,
    aditivo2 = 0.000,
    aditivo3 = 0.000,
    diesel = 0.000,
    d46 = 1526.726,
    b19 = 916.036,
    grava_3_4 = 675.001,
    grava_3_8 = 0.000
WHERE planta_id = 1
  AND nombre_formula = 'C300NB2018';

--    R3507DD2014 tratado con la base documental de R450 pero consistente con una sola carga global:
--    MP 2281.35 / Costo concreto 2793.28 / Comercial c/IVA 3888.25
--    Nota: la imagen original de R450/R350 tambien trae un desfase de 1 centavo.
UPDATE formulas
SET arena = 1024.345,
    grava = 0.000,
    cemento = 367.057,
    agua = 93.898,
    aditivo1 = 0.000,
    aditivo2 = 0.000,
    aditivo3 = 0.000,
    diesel = 0.000,
    d46 = 5548.537,
    b19 = 0.000,
    grava_3_4 = 604.364,
    grava_3_8 = 0.000
WHERE planta_id = 1
  AND nombre_formula = 'R3507DD2014';

COMMIT;

-- Validacion manual sugerida despues de aplicar:
-- 1) C150NB2018 -> MP ~1461.11, Costo ~1973.04, Comercial c/IVA ~2746.47
-- 2) C200NB2018 -> MP ~1675.85, Costo ~2187.78, Comercial c/IVA ~3045.39
-- 3) C250NB2018 -> MP ~1833.60, Costo ~2345.53, Comercial c/IVA ~3264.98
-- 4) C300NB2018 -> MP ~1830.88, Costo ~2342.81, Comercial c/IVA ~3261.19
-- 5) R3507DD2014 -> MP ~2281.35, Costo ~2793.28, Comercial c/IVA ~3888.25
