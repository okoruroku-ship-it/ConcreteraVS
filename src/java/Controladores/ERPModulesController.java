package Controladores;

import Modelos.Usuario;
import Sql.ERPModulesDAO;
import Sql.SecurityGovernanceDAO;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import javax.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping("/api/erp/modulos")
public class ERPModulesController {

    private final ERPModulesDAO dao = new ERPModulesDAO();
    private final SecurityGovernanceDAO governanceDAO = new SecurityGovernanceDAO();

    @PostMapping("/ventas/despacho")
    @ResponseBody
    public ResponseEntity<?> programarDespacho(@RequestBody Map<String, Object> p, HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "VENTAS_LOGISTICA", "WRITE", "VENTA,GERENTE_PRODUCCION,GERENTE,ADMIN")) return unauthorized();
        boolean ok = dao.programarDespacho(
                toInt(p.get("notaVentaId")),
                toIntN(p.get("remisionId")),
                toIntN(p.get("unidadId")),
                toIntN(p.get("choferId")),
                str(p.get("ruta")),
                toTs(p.get("ventanaInicio")),
                toTs(p.get("ventanaFin"))
        );
        if (ok) audit(s, "VENTAS_LOGISTICA", "PROGRAMAR_DESPACHO", "despacho_programacion", null, p);
        return ResponseEntity.ok(Collections.singletonMap("success", ok));
    }

    @GetMapping("/ventas/despacho")
    @ResponseBody
    public ResponseEntity<?> listarDespachos(HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "VENTAS_LOGISTICA", "READ", "VENTA,GERENTE_PRODUCCION,GERENTE,ADMIN,COMPRADOR")) return unauthorized();
        Map<String, Object> out = new HashMap<String, Object>();
        out.put("success", true);
        out.put("despachos", dao.listarDespachos(plantaSesion(s)));
        return ResponseEntity.ok(out);
    }

    @PostMapping("/ventas/contratos")
    @ResponseBody
    public ResponseEntity<?> guardarContrato(@RequestBody Map<String, Object> p, HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "VENTAS_CONTRATOS", "WRITE", "VENTA,ADMIN")) return unauthorized();
        boolean ok = dao.guardarContrato(
                toIntN(p.get("id")),
                toInt(p.get("clienteId")),
                toIntN(p.get("plantaId")),
                toBd(p.get("precioBaseM3")),
                toBd(p.get("ajusteDistancia")),
                toBd(p.get("ajusteHorario")),
                toDate(p.get("vigenciaInicio")),
                toDateN(p.get("vigenciaFin")),
                strDefault(p.get("estatus"), "ACTIVO")
        );
        if (ok) audit(s, "VENTAS_CONTRATOS", "GUARDAR_CONTRATO", "contratos_comerciales", str(toIntN(p.get("id"))), p);
        return ResponseEntity.ok(Collections.singletonMap("success", ok));
    }

    @GetMapping("/ventas/precio")
    @ResponseBody
    public ResponseEntity<?> calcularPrecio(@RequestParam("clienteId") int clienteId,
                                            @RequestParam("plantaId") int plantaId,
                                            @RequestParam("m3") BigDecimal m3,
                                            @RequestParam(value = "factorDistancia", defaultValue = "1") BigDecimal fd,
                                            @RequestParam(value = "factorHorario", defaultValue = "1") BigDecimal fh,
                                            HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "VENTAS_CONTRATOS", "READ", "VENTA,ADMIN,GERENTE_PRODUCCION,GERENTE")) return unauthorized();
        Map<String, Object> out = new HashMap<String, Object>();
        out.put("success", true);
        out.put("totalCalculado", dao.calcularPrecioContrato(clienteId, plantaId, m3, fd, fh));
        return ResponseEntity.ok(out);
    }

    @GetMapping("/ventas/contratos")
    @ResponseBody
    public ResponseEntity<?> listarContratos(HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "VENTAS_CONTRATOS", "READ", "VENTA,ADMIN,GERENTE_PRODUCCION,GERENTE")) return unauthorized();
        Map<String, Object> out = new HashMap<String, Object>();
        out.put("success", true);
        out.put("contratos", dao.listarContratos(plantaSesion(s)));
        return ResponseEntity.ok(out);
    }

    @PostMapping("/crm/prospectos")
    @ResponseBody
    public ResponseEntity<?> crearProspecto(@RequestBody Map<String, Object> p, HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "CRM", "WRITE", "VENTA,ADMIN")) return unauthorized();
        int id = dao.crearProspecto(
                str(p.get("nombreObra")),
                str(p.get("clientePotencial")),
                strDefault(p.get("etapa"), "NUEVO"),
                toBd(p.get("probabilidad")),
                toBd(p.get("montoEstimado")),
                toIntN(p.get("vendedorId")),
                toIntN(p.get("plantaId"))
        );
        Map<String, Object> out = new HashMap<String, Object>();
        out.put("success", id > 0);
        out.put("id", id);
        if (id > 0) audit(s, "CRM", "CREAR_PROSPECTO", "crm_prospectos", String.valueOf(id), p);
        return ResponseEntity.ok(out);
    }

    @GetMapping("/crm/prospectos")
    @ResponseBody
    public ResponseEntity<?> listarProspectos(HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "CRM", "READ", "VENTA,ADMIN,GERENTE_PRODUCCION,GERENTE")) return unauthorized();
        Map<String, Object> out = new HashMap<String, Object>();
        out.put("success", true);
        out.put("prospectos", dao.listarProspectos(plantaSesion(s)));
        return ResponseEntity.ok(out);
    }

    @PostMapping("/crm/actividades")
    @ResponseBody
    public ResponseEntity<?> crearActividadCRM(@RequestBody Map<String, Object> p, HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "CRM", "WRITE", "VENTA,ADMIN")) return unauthorized();
        boolean ok = dao.registrarActividadCRM(
                toInt(p.get("prospectoId")),
                str(p.get("tipo")),
                str(p.get("descripcion")),
                toTs(p.get("fechaActividad")),
                toIntN(p.get("usuarioId"))
        );
        if (ok) audit(s, "CRM", "REGISTRAR_ACTIVIDAD", "crm_actividades", null, p);
        return ResponseEntity.ok(Collections.singletonMap("success", ok));
    }

    @GetMapping("/crm/forecast")
    @ResponseBody
    public ResponseEntity<?> forecastCRM(@RequestParam(value = "plantaId", required = false) Integer plantaId, HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "CRM", "READ", "VENTA,ADMIN,GERENTE_PRODUCCION,GERENTE")) return unauthorized();
        Map<String, Object> out = new HashMap<String, Object>();
        out.put("success", true);
        out.put("forecast", dao.forecastCRM(plantaId));
        return ResponseEntity.ok(out);
    }

    @GetMapping("/crm/actividades")
    @ResponseBody
    public ResponseEntity<?> listarActividades(@RequestParam(value = "prospectoId", required = false) Integer prospectoId, HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "CRM", "READ", "VENTA,ADMIN,GERENTE_PRODUCCION,GERENTE")) return unauthorized();
        Map<String, Object> out = new HashMap<String, Object>();
        out.put("success", true);
        out.put("actividades", dao.listarActividadesCRM(prospectoId));
        return ResponseEntity.ok(out);
    }

    @GetMapping("/portal/cliente/{clienteId}")
    @ResponseBody
    public ResponseEntity<?> portalCliente(@PathVariable("clienteId") int clienteId, HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "PORTAL_CLIENTE", "READ", "VENTA,ADMIN,CONTADURIA,ADMINISTRACION,GERENTE_PRODUCCION,GERENTE")) return unauthorized();
        Map<String, Object> out = new HashMap<String, Object>();
        out.put("success", true);
        out.put("portal", dao.portalCliente(clienteId));
        return ResponseEntity.ok(out);
    }

    @PostMapping("/produccion/reprogramar")
    @ResponseBody
    public ResponseEntity<?> reprogramar(@RequestBody Map<String, Object> p, HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "PRODUCCION", "WRITE", "GERENTE_PRODUCCION,GERENTE,ADMIN,CONTADURIA")) return unauthorized();
        boolean ok = dao.reprogramarCronograma(toInt(p.get("agendaId")), toTs(p.get("fechaProgramada")), strDefault(p.get("estado"), "PROGRAMADO"));
        if (ok) audit(s, "PRODUCCION", "REPROGRAMAR_CRONOGRAMA", "agenda_pedidos", str(p.get("agendaId")), p);
        return ResponseEntity.ok(Collections.singletonMap("success", ok));
    }

    @GetMapping("/produccion/cronograma")
    @ResponseBody
    public ResponseEntity<?> cronograma(HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "PRODUCCION", "READ", "GERENTE_PRODUCCION,GERENTE,ADMIN,CONTADURIA,ADMINISTRACION")) return unauthorized();
        Map<String, Object> out = new HashMap<String, Object>();
        out.put("success", true);
        out.put("cronograma", dao.listarCronograma(plantaSesion(s)));
        return ResponseEntity.ok(out);
    }

    @PostMapping("/produccion/costeo-real")
    @ResponseBody
    public ResponseEntity<?> costeoReal(@RequestBody Map<String, Object> p, HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "PRODUCCION", "READ", "GERENTE_PRODUCCION,GERENTE,ADMIN,CONTADURIA,ADMINISTRACION")) return unauthorized();
        Map<String, Object> out = new HashMap<String, Object>();
        out.put("success", true);
        out.put("costeo", dao.costeoRealM3(
                toInt(p.get("plantaId")),
                toIntN(p.get("notaVentaId")),
                toBd(p.get("volumenM3")),
                toBd(p.get("costoFijo")),
                toBd(p.get("costoVariable"))
        ));
        return ResponseEntity.ok(out);
    }

    @PostMapping("/produccion/what-if")
    @ResponseBody
    public ResponseEntity<?> whatIf(@RequestBody Map<String, Object> p, HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "PRODUCCION", "WHATIF", "GERENTE_PRODUCCION,GERENTE,ADMIN,CONTADURIA,ADMINISTRACION,VENTA")) return unauthorized();
        Map<String, Object> out = new HashMap<String, Object>();
        out.put("success", true);
        out.put("simulacion", dao.simulacionWhatIf(
                toBd(p.get("precioVentaM3")),
                toBd(p.get("costoActualM3")),
                toBd(p.get("deltaCostoPct")),
                toBd(p.get("deltaPrecioPct")),
                toBd(p.get("volumenM3"))
        ));
        return ResponseEntity.ok(out);
    }

    @PostMapping("/laboratorio/muestras")
    @ResponseBody
    public ResponseEntity<?> muestra(@RequestBody Map<String, Object> p, HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "LABORATORIO", "WRITE", "LABORATORIO,ADMIN")) return unauthorized();
        boolean ok = dao.registrarMuestra(
                toInt(p.get("notaVentaId")),
                toIntN(p.get("agendaId")),
                toIntN(p.get("remisionId")),
                toIntN(p.get("formulaId")),
                str(p.get("codigoMuestra")),
                str(p.get("consistencia")),
                toBd(p.get("altura")),
                str(p.get("resistencias")),
                toTs(p.get("fechaToma")),
                toIntDefault(p.get("edadObjetivoDias"), 28),
                toBd(p.get("resistenciaObjetivo")),
                toBd(p.get("revenimiento")),
                toBd(p.get("temperatura")),
                str(p.get("fotoUrl")),
                toIntN(p.get("usuarioId"))
        );
        if (ok) audit(s, "LABORATORIO", "REGISTRAR_MUESTRA", "laboratorio_muestras", null, p);
        return ResponseEntity.ok(Collections.singletonMap("success", ok));
    }

    @GetMapping("/laboratorio/muestras")
    @ResponseBody
    public ResponseEntity<?> listarMuestras(HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "LABORATORIO", "READ", "LABORATORIO,GERENTE_PRODUCCION,GERENTE,ADMIN")) return unauthorized();
        Map<String, Object> out = new HashMap<String, Object>();
        out.put("success", true);
        out.put("muestras", dao.listarMuestras(plantaSesion(s)));
        return ResponseEntity.ok(out);
    }

    @PostMapping("/laboratorio/no-conformidad")
    @ResponseBody
    public ResponseEntity<?> noConformidad(@RequestBody Map<String, Object> p, HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "LABORATORIO", "WRITE", "LABORATORIO,ADMIN")) return unauthorized();
        boolean ok = dao.registrarNoConformidad(
                toIntN(p.get("muestraId")),
                toIntN(p.get("formulaId")),
                toIntN(p.get("notaVentaId")),
                str(p.get("tipo")),
                strDefault(p.get("severidad"), "MEDIA"),
                str(p.get("descripcion")),
                str(p.get("accionCorrectiva")),
                toBool(p.get("bloquearFormula"))
        );
        if (ok) audit(s, "LABORATORIO", "REGISTRAR_NO_CONFORMIDAD", "laboratorio_no_conformidades", null, p);
        return ResponseEntity.ok(Collections.singletonMap("success", ok));
    }

    @GetMapping("/laboratorio/no-conformidad")
    @ResponseBody
    public ResponseEntity<?> listarNoConformidades(HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "LABORATORIO", "READ", "LABORATORIO,GERENTE_PRODUCCION,GERENTE,ADMIN")) return unauthorized();
        Map<String, Object> out = new HashMap<String, Object>();
        out.put("success", true);
        out.put("noConformidades", dao.listarNoConformidades(plantaSesion(s)));
        return ResponseEntity.ok(out);
    }

    @PostMapping("/logistica/pod")
    @ResponseBody
    public ResponseEntity<?> pod(@RequestBody Map<String, Object> p, HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "VENTAS_LOGISTICA", "WRITE", "VENTA,GERENTE_PRODUCCION,GERENTE,ADMIN")) return unauthorized();
        boolean ok = dao.registrarPOD(
                toInt(p.get("remisionId")),
                str(p.get("firmaCliente")),
                toBd(p.get("latitud")),
                toBd(p.get("longitud")),
                str(p.get("fotoUrl")),
                toTs(p.get("selloTiempo")),
                str(p.get("observaciones"))
        );
        if (ok) audit(s, "LOGISTICA", "REGISTRAR_POD", "pod_evidencias", null, p);
        return ResponseEntity.ok(Collections.singletonMap("success", ok));
    }

    @GetMapping("/logistica/pod")
    @ResponseBody
    public ResponseEntity<?> listarPOD(HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "VENTAS_LOGISTICA", "READ", "VENTA,GERENTE_PRODUCCION,GERENTE,ADMIN,COMPRADOR")) return unauthorized();
        Map<String, Object> out = new HashMap<String, Object>();
        out.put("success", true);
        out.put("pod", dao.listarPOD(plantaSesion(s)));
        return ResponseEntity.ok(out);
    }

    @PostMapping("/logistica/devoluciones")
    @ResponseBody
    public ResponseEntity<?> devolucion(@RequestBody Map<String, Object> p, HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "VENTAS_LOGISTICA", "WRITE", "VENTA,GERENTE_PRODUCCION,GERENTE,ADMIN")) return unauthorized();
        boolean ok = dao.registrarDevolucion(
                toInt(p.get("remisionId")),
                toInt(p.get("notaVentaId")),
                toBd(p.get("volumenDevuelto")),
                str(p.get("causa")),
                toBd(p.get("costoEstimado")),
                toIntN(p.get("usuarioId"))
        );
        if (ok) audit(s, "LOGISTICA", "REGISTRAR_DEVOLUCION", "devoluciones_concreto", null, p);
        return ResponseEntity.ok(Collections.singletonMap("success", ok));
    }

    @GetMapping("/logistica/devoluciones")
    @ResponseBody
    public ResponseEntity<?> listarDevoluciones(HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "LOGISTICA", "READ", "VENTA,GERENTE_PRODUCCION,GERENTE,ADMIN,COMPRADOR,CONTADURIA,ADMINISTRACION")) return unauthorized();
        Map<String, Object> out = new HashMap<String, Object>();
        out.put("success", true);
        out.put("devoluciones", dao.listarDevoluciones(plantaSesion(s)));
        return ResponseEntity.ok(out);
    }

    @PostMapping("/logistica/telemetria")
    @ResponseBody
    public ResponseEntity<?> telemetria(@RequestBody Map<String, Object> p, HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "VENTAS_LOGISTICA", "WRITE", "VENTA,GERENTE_PRODUCCION,GERENTE,ADMIN")) return unauthorized();
        boolean ok = dao.registrarTelemetria(
                toInt(p.get("unidadId")),
                toBd(p.get("latitud")),
                toBd(p.get("longitud")),
                toBd(p.get("velocidad")),
                toBool(p.get("motorEncendido")),
                str(p.get("evento")),
                toTs(p.get("fechaEvento"))
        );
        if (ok) audit(s, "LOGISTICA", "REGISTRAR_TELEMETRIA", "telemetria_unidades", null, p);
        return ResponseEntity.ok(Collections.singletonMap("success", ok));
    }

    @GetMapping("/logistica/telemetria")
    @ResponseBody
    public ResponseEntity<?> listarTelemetria(@RequestParam(value = "limit", defaultValue = "100") int limit, HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "VENTAS_LOGISTICA", "READ", "VENTA,GERENTE_PRODUCCION,GERENTE,ADMIN,COMPRADOR")) return unauthorized();
        Map<String, Object> out = new HashMap<String, Object>();
        out.put("success", true);
        out.put("telemetria", dao.listarTelemetria(plantaSesion(s), limit));
        return ResponseEntity.ok(out);
    }

    @GetMapping("/catalogos/operacion")
    @ResponseBody
    public ResponseEntity<?> catalogosOperacion(HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "OPERACION", "READ", "ADMIN,VENTA,GERENTE_PRODUCCION,GERENTE,LABORATORIO,COMPRADOR,CONTADURIA,ADMINISTRACION")) return unauthorized();
        Map<String, Object> out = new HashMap<String, Object>();
        out.put("success", true);
        out.put("catalogos", dao.catalogosOperacion(plantaSesion(s)));
        return ResponseEntity.ok(out);
    }

    @PostMapping("/compras/requisiciones")
    @ResponseBody
    public ResponseEntity<?> requisicion(@RequestBody Map<String, Object> p, HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "COMPRAS", "WRITE", "COMPRADOR,ADMIN")) return unauthorized();
        int id = dao.crearRequisicion(
                toInt(p.get("plantaId")),
                toIntN(p.get("materialId")),
                toBd(p.get("cantidad")),
                strDefault(p.get("prioridad"), "MEDIA"),
                toIntN(p.get("solicitanteId"))
        );
        if (id > 0) audit(s, "COMPRAS", "CREAR_REQUISICION", "requisiciones_compra", String.valueOf(id), p);
        return ResponseEntity.ok(mapId(id));
    }

    @GetMapping("/compras/flujo")
    @ResponseBody
    public ResponseEntity<?> flujoCompras(@RequestParam(value = "periodo", required = false) String periodo,
                                          @RequestParam(value = "plantaId", required = false) Integer plantaIdParam,
                                          HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "COMPRAS", "READ", "COMPRADOR,CONTADURIA,ADMINISTRACION,ADMIN")) return unauthorized();
        Integer planta = plantaFiltro(s, plantaIdParam);
        Map<String, Object> out = new HashMap<String, Object>();
        out.put("success", true);
        out.put("plantaId", planta);
        out.put("flujo", dao.flujoComprasFinanzas(planta));
        if (periodo != null && !periodo.trim().isEmpty()) {
            out.put("presupuestoReal", dao.presupuestosVsReal(planta, periodo));
        }
        return ResponseEntity.ok(out);
    }

    @PostMapping("/compras/cotizaciones")
    @ResponseBody
    public ResponseEntity<?> cotizacion(@RequestBody Map<String, Object> p, HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "COMPRAS", "WRITE", "COMPRADOR,ADMIN")) return unauthorized();
        int id = dao.crearCotizacion(
                toInt(p.get("requisicionId")),
                toInt(p.get("proveedorId")),
                toBd(p.get("precioUnitario")),
                toIntDefault(p.get("tiempoEntregaDias"), 0)
        );
        if (id > 0) audit(s, "COMPRAS", "CREAR_COTIZACION", "cotizaciones_compra", String.valueOf(id), p);
        return ResponseEntity.ok(mapId(id));
    }

    @PostMapping("/compras/ordenes")
    @ResponseBody
    public ResponseEntity<?> ordenCompra(@RequestBody Map<String, Object> p, HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "COMPRAS", "WRITE", "COMPRADOR,ADMIN")) return unauthorized();
        int id = dao.crearOrdenCompraDesdeCotizacion(
                toInt(p.get("requisicionId")),
                toIntN(p.get("cotizacionId")),
                toInt(p.get("plantaId")),
                toTs(p.get("fechaOrden"))
        );
        if (id > 0) audit(s, "COMPRAS", "CREAR_OC", "ordenes_compra_ext", String.valueOf(id), p);
        return ResponseEntity.ok(mapId(id));
    }

    @PostMapping("/compras/ordenes/{id}/recepcion")
    @ResponseBody
    public ResponseEntity<?> recibirOrden(@PathVariable("id") int id, @RequestBody Map<String, Object> p, HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "COMPRAS", "RECEPCION_OC", "COMPRADOR,ADMIN")) return unauthorized();
        if (!checkIdempotency(s, "COMPRAS_ORDEN_RECEPCION", p)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Collections.singletonMap("message", "Operacion duplicada por idempotencia"));
        }
        boolean ok = dao.recibirOrdenCompraYGenerarCxp(
                id,
                toTs(p.get("fechaRecepcion")),
                toDateN(p.get("fechaVencimiento"))
        );
        if (ok) audit(s, "COMPRAS", "RECEPCIONAR_OC", "ordenes_compra_ext", String.valueOf(id), p);
        return ResponseEntity.ok(Collections.singletonMap("success", ok));
    }

    @PostMapping("/compras/proveedores/evaluacion")
    @ResponseBody
    public ResponseEntity<?> evaluarProveedor(@RequestBody Map<String, Object> p, HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "COMPRAS", "WRITE", "COMPRADOR,ADMIN")) return unauthorized();
        boolean ok = dao.evaluarProveedor(
                toInt(p.get("proveedorId")),
                toIntN(p.get("plantaId")),
                toBd(p.get("precioScore")),
                toBd(p.get("calidadScore")),
                toBd(p.get("cumplimientoScore")),
                str(p.get("observaciones")),
                toDate(p.get("fechaEvaluacion"))
        );
        if (ok) audit(s, "COMPRAS", "EVALUAR_PROVEEDOR", "evaluacion_proveedores", null, p);
        return ResponseEntity.ok(Collections.singletonMap("success", ok));
    }

    @PostMapping("/finanzas/bancos/movimientos")
    @ResponseBody
    public ResponseEntity<?> movBanco(@RequestBody Map<String, Object> p, HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "FINANZAS", "WRITE", "CONTADURIA,ADMINISTRACION,ADMIN")) return unauthorized();
        boolean ok = dao.registrarMovimientoBanco(
                str(p.get("cuentaBanco")),
                str(p.get("tipoMovimiento")),
                toBd(p.get("monto")),
                str(p.get("referencia")),
                toBool(p.get("conciliado")),
                toTs(p.get("fechaMovimiento"))
        );
        if (ok) audit(s, "FINANZAS", "REGISTRAR_MOV_BANCO", "bancos_movimientos", null, p);
        return ResponseEntity.ok(Collections.singletonMap("success", ok));
    }

    @PostMapping("/finanzas/cxp/pagar")
    @ResponseBody
    public ResponseEntity<?> pagarCxp(@RequestBody Map<String, Object> p, HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "FINANZAS", "PAGAR_CXP", "CONTADURIA,ADMINISTRACION,ADMIN")) return unauthorized();
        if (!checkIdempotency(s, "FINANZAS_PAGAR_CXP", p)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Collections.singletonMap("message", "Operacion duplicada por idempotencia"));
        }
        boolean ok = dao.pagarCuentaPorPagarYPoliza(
                toInt(p.get("cuentaPorPagarId")),
                toBd(p.get("monto")),
                str(p.get("cuentaBanco")),
                str(p.get("referencia")),
                toTs(p.get("fechaPago"))
        );
        if (ok) audit(s, "FINANZAS", "PAGAR_CXP", "cuentas_por_pagar", str(p.get("cuentaPorPagarId")), p);
        return ResponseEntity.ok(Collections.singletonMap("success", ok));
    }

    @PostMapping("/finanzas/bancos/{id}/conciliar")
    @ResponseBody
    public ResponseEntity<?> conciliarBanco(@PathVariable("id") int id, HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "FINANZAS", "WRITE", "CONTADURIA,ADMINISTRACION,ADMIN")) return unauthorized();
        boolean ok = dao.conciliarMovimientoBanco(id);
        if (ok) audit(s, "FINANZAS", "CONCILIAR_BANCO", "bancos_movimientos", String.valueOf(id), Collections.<String, Object>emptyMap());
        return ResponseEntity.ok(Collections.singletonMap("success", ok));
    }

    @GetMapping("/finanzas/flujo")
    @ResponseBody
    public ResponseEntity<?> flujoFinanzas(@RequestParam(value = "periodo", required = false) String periodo,
                                           @RequestParam(value = "plantaId", required = false) Integer plantaIdParam,
                                           HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "FINANZAS", "READ", "CONTADURIA,ADMINISTRACION,ADMIN")) return unauthorized();
        Integer planta = plantaFiltro(s, plantaIdParam);
        Map<String, Object> out = new HashMap<String, Object>();
        out.put("success", true);
        out.put("plantaId", planta);
        out.put("flujo", dao.flujoComprasFinanzas(planta));
        if (periodo != null && !periodo.trim().isEmpty()) {
            out.put("presupuestoReal", dao.presupuestosVsReal(planta, periodo));
        }
        return ResponseEntity.ok(out);
    }

    @PostMapping("/finanzas/presupuestos")
    @ResponseBody
    public ResponseEntity<?> presupuesto(@RequestBody Map<String, Object> p, HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "FINANZAS", "WRITE", "CONTADURIA,ADMINISTRACION,ADMIN")) return unauthorized();
        boolean ok = dao.guardarPresupuestoPlanta(
                toInt(p.get("plantaId")),
                str(p.get("periodo")),
                toBd(p.get("presupuestoVentas")),
                toBd(p.get("presupuestoCostos")),
                toBd(p.get("presupuestoMantenimiento"))
        );
        if (ok) audit(s, "FINANZAS", "GUARDAR_PRESUPUESTO", "presupuestos_planta", null, p);
        return ResponseEntity.ok(Collections.singletonMap("success", ok));
    }

    @PostMapping("/fiscal/cfdi/eventos")
    @ResponseBody
    public ResponseEntity<?> cfdi(@RequestBody Map<String, Object> p, HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "FISCAL", "WRITE", "VENTA,CONTADURIA,ADMINISTRACION,ADMIN")) return unauthorized();
        boolean ok = dao.registrarCFDIEvento(
                toInt(p.get("notaVentaId")),
                str(p.get("tipoEvento")),
                str(p.get("uuid")),
                strDefault(p.get("estatus"), "PENDIENTE"),
                str(p.get("mensaje")),
                toTs(p.get("fechaEvento"))
        );
        if (ok) audit(s, "FISCAL", "REGISTRAR_CFDI_EVENTO", "cfdi_eventos", null, p);
        return ResponseEntity.ok(Collections.singletonMap("success", ok));
    }

    @PostMapping("/mantenimiento/preventivo")
    @ResponseBody
    public ResponseEntity<?> preventivo(@RequestBody Map<String, Object> p, HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "MANTENIMIENTO", "WRITE", "ADMIN,GERENTE_PRODUCCION,GERENTE")) return unauthorized();
        boolean ok = dao.programarMantenimientoPreventivo(
                toInt(p.get("unidadId")),
                toBd(p.get("kmProgramado")),
                toBd(p.get("horasProgramadas")),
                toDate(p.get("fechaProgramada"))
        );
        if (ok) audit(s, "MANTENIMIENTO", "PROGRAMAR_PREVENTIVO", "mantenimientos_preventivos", null, p);
        return ResponseEntity.ok(Collections.singletonMap("success", ok));
    }

    @GetMapping("/mantenimiento/flota")
    @ResponseBody
    public ResponseEntity<?> flota(@RequestParam(value = "plantaId", required = false) Integer plantaIdParam, HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "MANTENIMIENTO", "READ", "ADMIN,GERENTE_PRODUCCION,GERENTE,CONTADURIA,ADMINISTRACION")) return unauthorized();
        Integer planta = plantaFiltro(s, plantaIdParam);
        Map<String, Object> out = new HashMap<String, Object>();
        out.put("success", true);
        out.put("plantaId", planta);
        out.put("flota", dao.resumenFlota(planta));
        return ResponseEntity.ok(out);
    }

    @PostMapping("/mantenimiento/combustible")
    @ResponseBody
    public ResponseEntity<?> combustible(@RequestBody Map<String, Object> p, HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "MANTENIMIENTO", "WRITE", "ADMIN,GERENTE_PRODUCCION,GERENTE")) return unauthorized();
        boolean ok = dao.registrarCombustible(
                toInt(p.get("unidadId")),
                toBd(p.get("litros")),
                toBd(p.get("costoTotal")),
                toBd(p.get("kilometraje")),
                toTs(p.get("fechaCarga"))
        );
        if (ok) audit(s, "MANTENIMIENTO", "REGISTRAR_COMBUSTIBLE", "combustible_cargas", null, p);
        return ResponseEntity.ok(Collections.singletonMap("success", ok));
    }

    @PostMapping("/mantenimiento/llantas")
    @ResponseBody
    public ResponseEntity<?> llantas(@RequestBody Map<String, Object> p, HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "MANTENIMIENTO", "WRITE", "ADMIN,GERENTE_PRODUCCION,GERENTE")) return unauthorized();
        boolean ok = dao.registrarLlanta(
                toInt(p.get("unidadId")),
                str(p.get("posicion")),
                str(p.get("marca")),
                str(p.get("serie")),
                toBd(p.get("kmInstalacion"))
        );
        if (ok) audit(s, "MANTENIMIENTO", "REGISTRAR_LLANTA", "llantas_unidades", null, p);
        return ResponseEntity.ok(Collections.singletonMap("success", ok));
    }

    @PostMapping("/mantenimiento/refacciones")
    @ResponseBody
    public ResponseEntity<?> refacciones(@RequestBody Map<String, Object> p, HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "MANTENIMIENTO", "WRITE", "ADMIN,GERENTE_PRODUCCION,GERENTE")) return unauthorized();
        boolean ok = dao.registrarRefaccion(
                toIntN(p.get("unidadId")),
                str(p.get("refaccion")),
                str(p.get("tipoMovimiento")),
                toBd(p.get("cantidad")),
                toBd(p.get("costoTotal")),
                toIntN(p.get("ordenMantenimientoId")),
                toTs(p.get("fechaMovimiento"))
        );
        if (ok) audit(s, "MANTENIMIENTO", "REGISTRAR_REFACCION", "refacciones_movimientos", null, p);
        return ResponseEntity.ok(Collections.singletonMap("success", ok));
    }

    @PostMapping("/rh/asistencias")
    @ResponseBody
    public ResponseEntity<?> asistencia(@RequestBody Map<String, Object> p, HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "RH", "READ", "ADMIN,CONTADURIA,ADMINISTRACION,GERENTE_PRODUCCION,GERENTE")) return unauthorized();
        boolean ok = dao.registrarAsistencia(
                toInt(p.get("personalId")),
                toDate(p.get("fecha")),
                toTimeN(p.get("horaEntrada")),
                toTimeN(p.get("horaSalida")),
                str(p.get("incidencia"))
        );
        if (ok) audit(s, "RH", "REGISTRAR_ASISTENCIA", "rrhh_asistencias", null, p);
        return ResponseEntity.ok(Collections.singletonMap("success", ok));
    }

    @PostMapping("/rh/nomina")
    @ResponseBody
    public ResponseEntity<?> nomina(@RequestBody Map<String, Object> p, HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "RH", "WRITE", "ADMIN,CONTADURIA,ADMINISTRACION")) return unauthorized();
        boolean ok = dao.guardarNomina(
                toInt(p.get("personalId")),
                toDate(p.get("periodoInicio")),
                toDate(p.get("periodoFin")),
                toBd(p.get("sueldoBase")),
                toBd(p.get("bonos")),
                toBd(p.get("deducciones"))
        );
        if (ok) audit(s, "RH", "GUARDAR_NOMINA", "rrhh_nomina", null, p);
        return ResponseEntity.ok(Collections.singletonMap("success", ok));
    }

    @GetMapping("/rh/resumen")
    @ResponseBody
    public ResponseEntity<?> rhResumen(@RequestParam(value = "plantaId", required = false) Integer plantaIdParam, HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "RH", "READ", "ADMIN,CONTADURIA,ADMINISTRACION,GERENTE_PRODUCCION,GERENTE")) return unauthorized();
        Integer planta = plantaFiltro(s, plantaIdParam);
        Map<String, Object> out = new HashMap<String, Object>();
        out.put("success", true);
        out.put("plantaId", planta);
        out.put("rh", dao.resumenRH(planta));
        return ResponseEntity.ok(out);
    }

    @PostMapping("/admin/auditoria")
    @ResponseBody
    public ResponseEntity<?> auditoria(@RequestBody Map<String, Object> p, HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "GOBIERNO", "ADMIN", "ADMIN")) return unauthorized();
        Usuario u = (Usuario) s.getAttribute("usuario");
        boolean ok = dao.registrarAuditoria(
                u != null ? u.getId() : null,
                str(p.get("modulo")),
                str(p.get("accion")),
                str(p.get("entidad")),
                str(p.get("entidadId")),
                strDefault(p.get("payload"), "{}"),
                str(p.get("hashEvento"))
        );
        return ResponseEntity.ok(Collections.singletonMap("success", ok));
    }

    @PostMapping("/bi/kpi-snapshot")
    @ResponseBody
    public ResponseEntity<?> snapshot(@RequestBody Map<String, Object> p, HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "BI", "WRITE", "ADMIN,CONTADURIA,ADMINISTRACION,GERENTE_PRODUCCION,GERENTE")) return unauthorized();
        boolean ok = dao.snapshotKPI(
                toIntN(p.get("plantaId")),
                str(p.get("kpiKey")),
                toBd(p.get("kpiValor")),
                toTs(p.get("fechaSnapshot")),
                str(p.get("fuente"))
        );
        return ResponseEntity.ok(Collections.singletonMap("success", ok));
    }

    @PostMapping("/ia/predicciones")
    @ResponseBody
    public ResponseEntity<?> prediccionIA(@RequestBody Map<String, Object> p, HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "BI", "IA_WRITE", "ADMIN")) return unauthorized();
        boolean ok = dao.registrarPrediccionIA(
                toIntN(p.get("modeloId")),
                toIntN(p.get("plantaId")),
                str(p.get("tipoPrediccion")),
                toDate(p.get("fechaObjetivo")),
                toBd(p.get("valorPredicho")),
                toBd(p.get("confianza")),
                strDefault(p.get("detalle"), "{}")
        );
        return ResponseEntity.ok(Collections.singletonMap("success", ok));
    }

    @GetMapping("/admin/rbac")
    @ResponseBody
    public ResponseEntity<?> rbac(HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "GOBIERNO", "RBAC_ADMIN", "ADMIN")) return unauthorized();
        Map<String, Object> out = new HashMap<String, Object>();
        out.put("success", true);
        out.put("roles", governanceDAO.listarRoles());
        out.put("usuarios", governanceDAO.listarUsuariosBasico());
        out.put("permisosRol", governanceDAO.listarPermisosRol());
        out.put("permisosUsuario", governanceDAO.listarPermisosUsuario());
        return ResponseEntity.ok(out);
    }

    @PostMapping("/admin/rbac/rol")
    @ResponseBody
    public ResponseEntity<?> rbacRol(@RequestBody Map<String, Object> p, HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "GOBIERNO", "RBAC_ADMIN", "ADMIN")) return unauthorized();
        boolean ok = governanceDAO.guardarPermisoRol(
                str(p.get("rol")).toUpperCase(),
                str(p.get("modulo")).toUpperCase(),
                str(p.get("accion")).toUpperCase(),
                toIntN(p.get("plantaId")),
                toBool(p.get("permitido"))
        );
        if (ok) audit(s, "GOBIERNO", "RBAC_ROL_UPSERT", "rbac_permisos_rol", null, p);
        return ResponseEntity.ok(Collections.singletonMap("success", ok));
    }

    @PostMapping("/admin/rbac/usuario")
    @ResponseBody
    public ResponseEntity<?> rbacUsuario(@RequestBody Map<String, Object> p, HttpSession s) {
        if (!okSesion(s) || !hasAccess(s, "GOBIERNO", "RBAC_ADMIN", "ADMIN")) return unauthorized();
        boolean ok = governanceDAO.guardarPermisoUsuario(
                toInt(p.get("usuarioId")),
                str(p.get("modulo")).toUpperCase(),
                str(p.get("accion")).toUpperCase(),
                toIntN(p.get("plantaId")),
                toBool(p.get("permitido"))
        );
        if (ok) audit(s, "GOBIERNO", "RBAC_USUARIO_UPSERT", "rbac_permisos_usuario", str(p.get("usuarioId")), p);
        return ResponseEntity.ok(Collections.singletonMap("success", ok));
    }

    private boolean okSesion(HttpSession s) { return s != null && s.getAttribute("usuario") != null; }
    private boolean hasAccess(HttpSession s, String modulo, String accion, String fallbackRolesCsv) {
        if (!okSesion(s)) return false;
        Usuario u = (Usuario) s.getAttribute("usuario");
        if (u != null && u.getRol() != null && "ADMIN".equalsIgnoreCase(u.getRol().trim())) {
            return true;
        }
        boolean byMatrix = false;
        if (u != null) {
            try {
                byMatrix = governanceDAO.tienePermiso(u.getId(), u.getRol(), modulo, accion, u.getPlantaId() > 0 ? u.getPlantaId() : null);
                if (byMatrix) {
                    return true;
                }
            } catch (Exception ignore) {
            }
        }
        if (u == null || u.getRol() == null || fallbackRolesCsv == null || fallbackRolesCsv.trim().isEmpty()) {
            return false;
        }
        String rolUsuario = u.getRol().trim().toUpperCase();
        String[] roles = fallbackRolesCsv.split(",");
        for (String r : roles) {
            if (rolUsuario.equals(r.trim().toUpperCase())) {
                return true;
            }
        }
        return false;
    }
    private ResponseEntity<?> unauthorized() { return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Collections.singletonMap("message", "No autorizado")); }
    private Integer plantaSesion(HttpSession s) {
        Usuario u = (Usuario) s.getAttribute("usuario");
        if (u == null) return null;
        return u.getPlantaId() > 0 ? u.getPlantaId() : null;
    }
    private Integer plantaFiltro(HttpSession s, Integer plantaIdParam) {
        Usuario u = (Usuario) s.getAttribute("usuario");
        if (u == null) return null;
        if (u.getRol() != null && "ADMIN".equalsIgnoreCase(u.getRol().trim())) {
            return (plantaIdParam != null && plantaIdParam > 0) ? plantaIdParam : null;
        }
        return u.getPlantaId() > 0 ? u.getPlantaId() : null;
    }

    private int toInt(Object o) {
        if (o instanceof Number) return ((Number) o).intValue();
        return Integer.parseInt(String.valueOf(o).replace(".0", ""));
    }
    private Integer toIntN(Object o) {
        if (o == null || String.valueOf(o).trim().isEmpty()) return null;
        if (o instanceof Number) return ((Number) o).intValue();
        return Integer.parseInt(String.valueOf(o).replace(".0", ""));
    }
    private int toIntDefault(Object o, int d) {
        if (o == null || String.valueOf(o).trim().isEmpty()) return d;
        if (o instanceof Number) return ((Number) o).intValue();
        return Integer.parseInt(String.valueOf(o).replace(".0", ""));
    }
    private BigDecimal toBd(Object o) { if (o == null || String.valueOf(o).trim().isEmpty()) return BigDecimal.ZERO; return new BigDecimal(String.valueOf(o)); }
    private String str(Object o) { return o == null ? "" : String.valueOf(o); }
    private String strDefault(Object o, String d) { return o == null || String.valueOf(o).trim().isEmpty() ? d : String.valueOf(o); }
    private boolean toBool(Object o) { return o != null && ("true".equalsIgnoreCase(String.valueOf(o)) || "1".equals(String.valueOf(o))); }
    private Timestamp toTs(Object o) { return (o == null || String.valueOf(o).trim().isEmpty()) ? new Timestamp(System.currentTimeMillis()) : Timestamp.valueOf(String.valueOf(o).replace("T", " ")); }
    private java.sql.Date toDate(Object o) { return java.sql.Date.valueOf(String.valueOf(o)); }
    private java.sql.Date toDateN(Object o) { return (o == null || String.valueOf(o).trim().isEmpty()) ? null : java.sql.Date.valueOf(String.valueOf(o)); }
    private java.sql.Time toTimeN(Object o) { return (o == null || String.valueOf(o).trim().isEmpty()) ? null : java.sql.Time.valueOf(String.valueOf(o)); }
    private Map<String, Object> mapId(int id) { Map<String, Object> out = new HashMap<String, Object>(); out.put("success", id > 0); out.put("id", id); return out; }

    private void audit(HttpSession s, String modulo, String accion, String entidad, String entidadId, Map<String, Object> payload) {
        try {
            Usuario u = (Usuario) s.getAttribute("usuario");
            String payloadText = payload != null ? String.valueOf(payload) : "{}";
            String hash = sha256(modulo + "|" + accion + "|" + entidad + "|" + (entidadId == null ? "" : entidadId) + "|" + payloadText + "|" + System.currentTimeMillis());
            dao.registrarAuditoria(u != null ? u.getId() : null, modulo, accion, entidad, entidadId, payloadText, hash);
            governanceDAO.registrarAuditoriaDetalle(modulo, accion, entidad, entidadId, null, payloadText, null, s != null ? s.getId() : null, hash);
        } catch (Exception ignore) {
        }
    }

    private boolean checkIdempotency(HttpSession s, String scope, Map<String, Object> payload) {
        if (payload == null) return true;
        Object keyObj = payload.get("idempotencyKey");
        if (keyObj == null || String.valueOf(keyObj).trim().isEmpty()) return true;
        Usuario u = (Usuario) s.getAttribute("usuario");
        String key = String.valueOf(keyObj).trim();
        String payloadHash = sha256(String.valueOf(payload));
        return governanceDAO.intentarRegistrarIdempotencia(scope, key, u != null ? u.getId() : null, payloadHash);
    }

    private String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return String.valueOf(input.hashCode());
        }
    }
}

