-- Habilita cronograma dinamico para perfil ADMINISTRACION
-- Fecha: 2026-02-23

INSERT INTO rbac_permisos_rol (rol, modulo, accion, planta_id, permitido)
VALUES ('ADMINISTRACION', 'PRODUCCION', 'READ', NULL, 1)
ON DUPLICATE KEY UPDATE
  permitido = VALUES(permitido),
  fecha_registro = CURRENT_TIMESTAMP;

