package Controladores;

import Modelos.Usuario;
import Sql.ERPExpansionDAO;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@RequestMapping("/api/erp")
public class ERPExpansionController {

    private final ERPExpansionDAO erpExpansionDAO = new ERPExpansionDAO();

    @GetMapping("/fases")
    @ResponseBody
    public ResponseEntity<?> fases(@RequestParam(value = "fase", required = false) Integer fase, HttpSession session) {
        if (!validarSesion(session)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(msg("No autorizado"));
        }

        List<Map<String, Object>> sesiones = construirSesiones();
        if (fase != null && fase > 0) {
            List<Map<String, Object>> filtrado = new ArrayList<Map<String, Object>>();
            for (Map<String, Object> s : sesiones) {
                Object f = s.get("fase");
                if (f instanceof Integer && ((Integer) f).intValue() == fase.intValue()) {
                    filtrado.add(s);
                }
            }
            sesiones = filtrado;
        }

        Map<String, Object> out = new HashMap<String, Object>();
        out.put("success", true);
        out.put("sesiones", sesiones);
        out.put("totalFunciones", 24);
        return ResponseEntity.ok(out);
    }

    @GetMapping("/bi/kpis")
    @ResponseBody
    public ResponseEntity<?> kpis(@RequestParam(value = "plantaId", required = false) Integer plantaIdParam, HttpSession session) {
        if (!validarSesion(session)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(msg("No autorizado"));
        }
        int plantaId = plantaFiltro(session, plantaIdParam);
        Map<String, Object> out = new HashMap<String, Object>();
        out.put("success", true);
        out.put("plantaId", plantaId);
        out.put("kpis", erpExpansionDAO.obtenerKpisOperativos(plantaId));
        return ResponseEntity.ok(out);
    }

    @GetMapping("/ia/predicciones/demanda")
    @ResponseBody
    public ResponseEntity<?> predDemanda(@RequestParam(value = "dias", defaultValue = "7") int dias,
                                         @RequestParam(value = "plantaId", required = false) Integer plantaIdParam,
                                         HttpSession session) {
        if (!validarSesion(session)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(msg("No autorizado"));
        }
        int plantaId = plantaFiltro(session, plantaIdParam);
        Map<String, Object> out = new HashMap<String, Object>();
        out.put("success", true);
        out.put("plantaId", plantaId);
        out.put("prediccion", erpExpansionDAO.predecirDemanda(plantaId, dias));
        return ResponseEntity.ok(out);
    }

    @GetMapping("/ia/predicciones/stock")
    @ResponseBody
    public ResponseEntity<?> predStock(@RequestParam(value = "plantaId", required = false) Integer plantaIdParam, HttpSession session) {
        if (!validarSesion(session)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(msg("No autorizado"));
        }
        int plantaId = plantaFiltro(session, plantaIdParam);
        Map<String, Object> out = new HashMap<String, Object>();
        out.put("success", true);
        out.put("plantaId", plantaId);
        out.put("riesgoStock", erpExpansionDAO.riesgoStock(plantaId));
        return ResponseEntity.ok(out);
    }

    @GetMapping("/ia/predicciones/fallas-flota")
    @ResponseBody
    public ResponseEntity<?> predFallas(@RequestParam(value = "plantaId", required = false) Integer plantaIdParam, HttpSession session) {
        if (!validarSesion(session)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(msg("No autorizado"));
        }
        int plantaId = plantaFiltro(session, plantaIdParam);
        Map<String, Object> out = new HashMap<String, Object>();
        out.put("success", true);
        out.put("plantaId", plantaId);
        out.put("prediccionFallas", erpExpansionDAO.prediccionFallasFlota(plantaId));
        return ResponseEntity.ok(out);
    }

    @GetMapping("/sesion/{nombre}")
    @ResponseBody
    public ResponseEntity<?> detalleSesion(@PathVariable("nombre") String nombre, HttpSession session) {
        if (!validarSesion(session)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(msg("No autorizado"));
        }

        for (Map<String, Object> s : construirSesiones()) {
            if (String.valueOf(s.get("sesionKey")).equalsIgnoreCase(nombre)) {
                Map<String, Object> out = new HashMap<String, Object>();
                out.put("success", true);
                out.put("sesion", s);
                return ResponseEntity.ok(out);
            }
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(msg("Sesion no encontrada"));
    }

    private List<Map<String, Object>> construirSesiones() {
        List<Map<String, Object>> sesiones = new ArrayList<Map<String, Object>>();

        sesiones.add(sesion(1, "ventas_comercial", "Ventas y Atencion Comercial", "Planeacion y despacho avanzado", "en_progreso"));
        sesiones.add(sesion(1, "ventas_comercial", "Ventas y Atencion Comercial", "Motor de precios y contratos comerciales", "pendiente"));
        sesiones.add(sesion(1, "ventas_comercial", "Ventas y Atencion Comercial", "CRM de obras/prospectos", "pendiente"));
        sesiones.add(sesion(1, "ventas_comercial", "Ventas y Atencion Comercial", "Portal de cliente/autoservicio", "pendiente"));

        sesiones.add(sesion(1, "produccion", "Produccion", "Cronograma dinamico de produccion", "en_progreso"));
        sesiones.add(sesion(2, "produccion", "Produccion", "Costeo real por m3", "pendiente"));
        sesiones.add(sesion(4, "produccion", "Produccion", "Simulacion what-if de costos", "pendiente"));

        sesiones.add(sesion(1, "laboratorio", "Laboratorio", "Aprobacion de slump obligatoria", "en_progreso"));
        sesiones.add(sesion(2, "laboratorio", "Laboratorio", "Trazabilidad muestra-cilindro-lote-remision-obra", "pendiente"));
        sesiones.add(sesion(2, "laboratorio", "Laboratorio", "Alertas no conformidad y bloqueo", "pendiente"));

        sesiones.add(sesion(1, "logistica_entrega", "Logistica y Entrega", "POD digital con firma geo y foto", "pendiente"));
        sesiones.add(sesion(1, "logistica_entrega", "Logistica y Entrega", "Control de devoluciones", "pendiente"));
        sesiones.add(sesion(4, "logistica_entrega", "Logistica y Entrega", "Integracion GPS/telemetria", "pendiente"));

        sesiones.add(sesion(2, "compras_abastecimiento", "Compras y Abastecimiento", "Requisicion-cotizacion-OC-recepcion-CxP", "pendiente"));
        sesiones.add(sesion(2, "compras_abastecimiento", "Compras y Abastecimiento", "Alertas stock bajo y reorden", "en_progreso"));
        sesiones.add(sesion(3, "compras_abastecimiento", "Compras y Abastecimiento", "Evaluacion de proveedores", "pendiente"));

        sesiones.add(sesion(2, "finanzas_contabilidad", "Finanzas y Contabilidad", "CxC CxP bancos conciliacion y polizas", "pendiente"));
        sesiones.add(sesion(2, "finanzas_contabilidad", "Finanzas y Contabilidad", "Presupuestos por planta y centro de costo", "pendiente"));

        sesiones.add(sesion(2, "fiscal_facturacion", "Fiscal y Facturacion", "CFDI 4.0 y notas de credito", "pendiente"));

        sesiones.add(sesion(3, "mantenimiento_flota", "Mantenimiento y Flota", "CMMS preventivo/correctivo", "en_progreso"));
        sesiones.add(sesion(3, "mantenimiento_flota", "Mantenimiento y Flota", "Combustible llantas refacciones", "pendiente"));

        sesiones.add(sesion(3, "rh_seguridad", "RH y Seguridad Industrial", "Nomina asistencias incidencias NOM", "pendiente"));

        sesiones.add(sesion(0, "administracion_control", "Administracion y Control", "Gobierno de datos RBAC auditoria DRP", "en_progreso"));

        sesiones.add(sesion(4, "tecnologia_bi_ia", "Tecnologia BI e IA", "DataWarehouse KPIs observabilidad offline IA", "en_progreso"));

        return sesiones;
    }

    private Map<String, Object> sesion(int fase, String key, String sesion, String funcion, String estado) {
        Map<String, Object> row = new HashMap<String, Object>();
        row.put("fase", fase);
        row.put("sesionKey", key);
        row.put("sesion", sesion);
        row.put("funcion", funcion);
        row.put("estado", estado);
        return row;
    }

    private boolean validarSesion(HttpSession session) {
        return session != null && session.getAttribute("usuario") != null;
    }

    private int plantaSesion(HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        return usuario != null ? usuario.getPlantaId() : 0;
    }

    private int plantaFiltro(HttpSession session, Integer plantaIdParam) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) {
            return 0;
        }
        boolean admin = usuario.getRol() != null && "ADMIN".equalsIgnoreCase(usuario.getRol());
        if (admin) {
            return plantaIdParam != null && plantaIdParam > 0 ? plantaIdParam : 0;
        }
        return usuario.getPlantaId();
    }

    private Map<String, Object> msg(String m) {
        Map<String, Object> out = new HashMap<String, Object>();
        out.put("success", false);
        out.put("message", m);
        return out;
    }
}
