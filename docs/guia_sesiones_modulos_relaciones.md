# Guia de sesiones, modulos y relaciones (ConcreteraUX)

Fecha de verificacion: 2026-02-19  
Base: `http://localhost:8080/ConcreteraUX`

## 1) Como funciona la sesion y el ruteo

- Login: `POST /autenticar` valida usuario y password.
- Se crea sesion HTTP y se guarda `usuario` en `session`.
- Redireccion inicial por rol (AuthController):
  - `ADMIN` -> `/app?m=admin_clientes`
  - `VENTA` -> `/app?m=venta_clientes`
  - `LABORATORIO` -> `/app?m=laboratorio_formulas`
  - `CONTADURIA` / `ADMINISTRACION` -> `/app?m=contaduria_concreteras`
  - `COMPRADOR` -> `/app?m=comprador_ordenes`
  - `GERENTE_PRODUCCION` / `GERENTE` -> `/app?m=gerente_dosificacion`
- `GET /app?m=...` carga contenedor SPA (`session_container.jsp`) y, segun modulo, abre ruta real embebida (`resolverRutaModulo`).
- Sidebar por rol: `web/WEB-INF/jsp/common/sidebar.jsp`.

## 2) Modulos por sesion (rol)

- `ADMIN`
  - Ventas: dashboard, pedidos, clientes, notas, reportes.
  - Inventario: inventarios, inventario MP.
  - Operacion: produccion, flota/mantenimiento, logistica.
  - Configuracion: usuarios, concreteras, RH, BI/IA, RBAC, admin/conta, expedientes, facturacion.
- `VENTA`
  - Clientes, cotizaciones/notas de venta, pagos, ventas, facturacion.
- `CONTADURIA` / `ADMINISTRACION`
  - Finanzas: notas de venta, facturacion.
  - Operacion: concreteras, inventarios, agregados, personal, mantenimientos, consumo.
  - Configuracion: admin/conta+, expedientes.
- `COMPRADOR`
  - Compras: ordenes, recepcion, flujo requisicion-OC.
  - Inventario: inventario, consumo, inventario MP.
  - Operacion: logistica despacho.
- `LABORATORIO`
  - Calidad: aprobacion slump, muestras, formulas.
  - Inventario: inventario MP.
- `GERENTE_PRODUCCION` / `GERENTE`
  - Operacion: cronograma, entradas de suministro, dosificacion, mi concretera.
  - Inventario y personal: inventario.

## 3) Relaciones de negocio clave (como se conecta todo)

1. Venta -> Cronograma
- Al crear nota de venta (`POST /api/venta/notas`) se registra agenda en `agenda_pedidos`.
- Gerencia visualiza esa agenda en cronograma (`/api/gerente/cronograma`).

2. Laboratorio -> Produccion
- Para surtir pedido, la nota debe tener aprobacion `APROBADO` en `laboratorio_aprobaciones`.
- Sin ese estado, el surtido se bloquea.

3. Formula -> Consumo de agregados (descuento)
- `POST /api/gerente/produccion/surtir` ejecuta transaccion:
  - Calcula requerimientos por formula * m3.
  - Descuenta `inventario_agregados`.
  - Registra movimientos `movimientos_inventario_agregados` con `tipo_movimiento='SALIDA_PRODUCCION'`.
  - Genera remision (`remisiones`), actualiza nota (`notas_ventas`) y cronograma a `SURTIDO`.

4. Entradas de suministro -> Inventario (suma)
- `POST /api/gerente/inventario/entrada`:
  - Inserta nota en `notas_suministro`.
  - Hace upsert a `inventario_agregados` sumando `cantidad` (`cantidad = cantidad + VALUES(cantidad)`).

5. Aislamiento por planta
- Los listados y procesos usan `planta_id` de la sesion para no mezclar operaciones entre plantas.

## 4) Evidencia de pruebas ejecutadas hoy

1. Prueba integral por API + BD: `docs/reporte_integral_modulos_20260219_090634.json`
- Resultado: `5/5 PASS`.
- Casos validados:
  - Comprador ordenes create/delete.
  - Laboratorio formulas CRUD.
  - Venta -> cronograma.
  - Aislamiento por planta en venta.
  - Surtido descuenta agregados y crea movimientos.

2. Evidencia puntual de ejemplo solicitado (entrada suma inventario)
- `POST /api/gerente/inventario/entrada` devolvio `{"success":true,"ids":[4]}`.
- Registro creado en `notas_suministro`: `id=4`, material `ARENA`, cantidad `1.250`.
- Inventario `ARENA` planta 1 observado en BD despues de entrada:
  - Filas: `id=1 (5015.000)` y `id=9 (1.250)`.
  - Suma total: `5016.250`.

## 5) Archivos clave para mantenimiento

- Sesiones y ruteo: `src/java/Controladores/AuthController.java`
- Sidebar por rol: `web/WEB-INF/jsp/common/sidebar.jsp`
- Surtido/consumo por formula: `src/java/Sql/ProduccionWorkflowService.java`
- Entradas de suministro: `src/java/Sql/NotaSuministroDAO.java`
- Reporte integral de pruebas: `docs/reporte_integral_modulos.ps1`
