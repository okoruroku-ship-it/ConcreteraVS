# Roadmap 24 Funciones ERP Concretera

## Fase 0
- Gobierno de datos, RBAC granular, auditoria inmutable, DRP/backups.

## Fase 1
- Ventas y comercial: planeacion/despacho, motor de precios, CRM, portal cliente.
- Produccion: cronograma dinamico.
- Laboratorio: aprobacion slump.
- Logistica: POD y devoluciones.

## Fase 2
- Produccion: costeo real m3.
- Laboratorio: trazabilidad y alertas no conformidad.
- Compras: flujo completo requisicion-cotizacion-OC-recepcion-CxP.
- Finanzas: CxC/CxP/bancos/conciliacion/polizas.
- Fiscal: CFDI 4.0.

## Fase 3
- Mantenimiento/flota: CMMS + combustible/llantas/refacciones.
- RH: nomina y asistencias.
- Compras: evaluacion de proveedores.

## Fase 4
- BI + IA: DWH, KPIs ejecutivos, observabilidad, offline, predicciones demanda/stock/fallas.

## Endpoints base agregados
- GET `/api/erp/fases`
- GET `/api/erp/sesion/{nombre}`
- GET `/api/erp/bi/kpis`
- GET `/api/erp/ia/predicciones/demanda?dias=7`
- GET `/api/erp/ia/predicciones/stock`
- GET `/api/erp/ia/predicciones/fallas-flota`

## SQL migracion
- `db/migracion_erp_24_funciones_20260218.sql`