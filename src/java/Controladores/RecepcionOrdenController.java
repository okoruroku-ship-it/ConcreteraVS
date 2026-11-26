package Controladores;

import Modelos.OrdenCompra;
import Sql.InventarioDAO;
import Sql.OrdenCompraDAO;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

@Controller
@RequestMapping("/comprador/recepcion")
public class RecepcionOrdenController {

    private final OrdenCompraDAO ordenCompraDAO = new OrdenCompraDAO();
    private final InventarioDAO inventarioDAO = new InventarioDAO();

    // Listar órdenes en estado PAGADA o PENDIENTE DE RECIBO para gestionar recepción
    @GetMapping("/ordenes")
    public String listarOrdenesRecepcion(Model model, HttpSession session) throws SQLException {
        if (!validarSesionYRol(session, "COMPRADOR")) {
            return "redirect:/";
        }
        List<String> estados = Arrays.asList("PAGADA", "PENDIENTE DE RECIBO");
        List<OrdenCompra> ordenesRecepcion = ordenCompraDAO.listarPorEstados(estados);
        model.addAttribute("ordenesRecepcion", ordenesRecepcion);
        return "comprador/recepcion_ordenes";
    }

    // Cambiar estado de PAGADA a PENDIENTE DE RECIBO
    @PostMapping("/marcarPendiente")
    public String marcarPendienteRecibo(@RequestParam("id") int id, HttpSession session) throws SQLException {
        if (!validarSesionYRol(session, "COMPRADOR")) {
            return "redirect:/";
        }
        ordenCompraDAO.actualizarEstado(id, "PENDIENTE DE RECIBO");
        return "redirect:/comprador/recepcion/ordenes";
    }

    // Registrar recibo (actualiza inventario y cambia estado a RECIBIDO)
    @PostMapping("/registrarRecibo")
    public String registrarRecibo(@RequestParam("id") int id,
                                  @RequestParam("plantaId") int plantaId,
                                  HttpSession session) throws SQLException {
        if (!validarSesionYRol(session, "COMPRADOR")) {
            return "redirect:/";
        }
        OrdenCompra orden = ordenCompraDAO.obtenerPorId(id);
        if (orden != null && "PENDIENTE DE RECIBO".equalsIgnoreCase(orden.getEstado())) {
            ordenCompraDAO.actualizarEstado(id, "RECIBIDO");

            String tipo = determinarTipoMaterial(orden.getMaterialId());

            // Aquí llama a tu método que suma stock (debes implementarlo)
            inventarioDAO.agregarStock(plantaId, orden.getMaterialId(), orden.getCantidad(), tipo);
        }
        return "redirect:/comprador/recepcion/ordenes";
    }

    private boolean validarSesionYRol(HttpSession session, String rol) {
        Modelos.Usuario usuario = (Modelos.Usuario) session.getAttribute("usuario");
        return usuario != null && usuario.getRol().equalsIgnoreCase(rol);
    }

    private String determinarTipoMaterial(int materialId) {
        List<Integer> directos = Arrays.asList(1, 2, 3, 4, 5, 6);
        return directos.contains(materialId) ? "DIRECTO" : "INDIRECTO";
    }
}
