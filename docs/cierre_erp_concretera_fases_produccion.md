# Cierre ERP Concretera - Fases de Produccion

## Fase 1 (Implementada en codigo)
- RBAC en base de datos:
  - `rbac_permisos_rol`
  - `rbac_permisos_usuario`
- Idempotencia para operaciones criticas:
  - `idempotencia_operaciones`
  - activa en:
    - recepcion de OC
    - pago de CxP
- Auditoria extendida:
  - `auditoria_eventos_detalle`
  - grabado junto con `auditoria_eventos_inmutable`
- Cierre contable por periodo:
  - `cierres_contables_periodo` (estructura creada)
- Flujo de aprobaciones:
  - `aprobaciones_flujo` (estructura creada)

## Fase 2 (Siguiente)
- Forzar RBAC 100% por endpoint usando matriz BD (sin fallback hardcode).
- Backoffice de seguridad para gestionar permisos por rol/usuario.
- Integrar validacion de `cierres_contables_periodo` en movimientos financieros.
- Validar etapa de aprobacion antes de ejecutar operaciones sensibles.

## Fase 3
- Auditoria con `before/after` real por entidad (snapshots completos).
- Correlacion por `request_id` e integracion con observabilidad.
- Reglas de segregacion de funciones (SoD) por rol.

## Fase 4
- Pruebas automatizadas de autorizacion, idempotencia y auditoria.
- Monitoreo de seguridad:
  - alertas por denegaciones repetidas
  - alertas por uso de claves idempotentes duplicadas

