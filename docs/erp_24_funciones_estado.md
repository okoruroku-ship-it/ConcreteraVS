# Estado de Implementacion - 24 Funciones ERP

## Cobertura por funcion
1. Ventas/Despacho avanzado: `POST /api/erp/modulos/ventas/despacho`
2. Motor de precios/contratos: `POST /api/erp/modulos/ventas/contratos`, `GET /api/erp/modulos/ventas/precio`
3. CRM prospectos/forecast: `POST /api/erp/modulos/crm/prospectos`, `POST /api/erp/modulos/crm/actividades`, `GET /api/erp/modulos/crm/forecast`
4. Portal cliente: `GET /api/erp/modulos/portal/cliente/{clienteId}`
5. Cronograma dinamico: `POST /api/erp/modulos/produccion/reprogramar`
6. Costeo real m3: `POST /api/erp/modulos/produccion/costeo-real`
7. What-if margenes: `POST /api/erp/modulos/produccion/what-if`
8. Slump antes de surtir: `POST /api/laboratorio/aprobaciones` (AuthController)
9. Trazabilidad muestra-lote-remision: `POST /api/erp/modulos/laboratorio/muestras`
10. No conformidad y bloqueo formula: `POST /api/erp/modulos/laboratorio/no-conformidad`
11. POD digital: `POST /api/erp/modulos/logistica/pod`
12. Devoluciones concreto: `POST /api/erp/modulos/logistica/devoluciones`
13. GPS/telemetria: `POST /api/erp/modulos/logistica/telemetria`
14. Flujo requisicion->cotizacion->OC->recepcion->CxP: `POST /api/erp/modulos/compras/requisiciones`, `POST /api/erp/modulos/compras/cotizaciones` + tablas `ordenes_compra_ext`, `cuentas_por_pagar`
15. Alertas stock/reorden: `GET /api/comprador/alertas/stock-bajo` (AuthController)
16. Evaluacion proveedores: `POST /api/erp/modulos/compras/proveedores/evaluacion`
17. CxC/CxP/bancos/polizas/conciliacion: `POST /api/erp/modulos/finanzas/bancos/movimientos` + tablas `cuentas_por_pagar`, `polizas_contables`
18. Presupuestos y resultado: `POST /api/erp/modulos/finanzas/presupuestos`
19. CFDI 4.0 eventos: `POST /api/erp/modulos/fiscal/cfdi/eventos`
20. CMMS preventivo/correctivo: `POST /api/erp/modulos/mantenimiento/preventivo` + APIs mantenimiento en AuthController
21. Combustible/llantas/refacciones/disponibilidad: tablas `combustible_cargas`, `llantas_unidades`, `refacciones_movimientos`
22. Nomina/asistencias/turnos/incidencias: `POST /api/erp/modulos/rh/asistencias` + tablas `rrhh_nomina`, `rrhh_turnos`, `rrhh_incidencias`
23. Gobierno datos/RBAC/auditoria/DRP: `POST /api/erp/modulos/admin/auditoria`, tabla `backups_registro`
24. DW + KPIs + observabilidad + offline + IA: `GET /api/erp/bi/kpis`, `GET /api/erp/ia/predicciones/*`, `POST /api/erp/modulos/bi/kpi-snapshot`, `POST /api/erp/modulos/ia/predicciones`, tabla `operacion_offline_queue`

## Migraciones
- `db/migracion_erp_24_funciones_20260218.sql`
- `db/migracion_erp_24_funciones_complemento_20260218.sql`
- `db/migracion_operacion_relacional_20260218.sql`

## Controladores nuevos
- `src/java/Controladores/ERPExpansionController.java`
- `src/java/Controladores/ERPModulesController.java`

## DAOs nuevos
- `src/java/Sql/ERPExpansionDAO.java`
- `src/java/Sql/ERPModulesDAO.java`
- `src/java/Sql/ProduccionWorkflowService.java`
- `src/java/Sql/CronogramaProduccionDAO.java`
- `src/java/Sql/LaboratorioAprobacionDAO.java`
- `src/java/Sql/NotaSuministroDAO.java`