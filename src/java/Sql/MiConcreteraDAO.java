package Sql;

import Modelos.Concreteras;
import Modelos.Inventario;
import Modelos.NotaVenta;
import Modelos.Pedido;
import Modelos.UnidadMovil;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class MiConcreteraDAO {

    private final Conexion conexion = new Conexion();

    public Concreteras getConcretera(int plantaId) {
        if (plantaId <= 0) return null;
        try (Connection con = conexion.getDataSource().getConnection()) {
            if (!tablaExiste(con, "concreteras")) return null;
            boolean cRfc = columnaExiste(con, "concreteras", "rfc");
            String sql = "SELECT id, nombre, "
                    + (cRfc ? "IFNULL(rfc,'')" : "''") + " AS rfc, "
                    + "IFNULL(direccion,'') AS direccion, IFNULL(telefono,'') AS telefono, "
                    + "IFNULL(correo,'') AS correo, IFNULL(produccion_diaria,0) AS produccion_diaria, "
                    + "IFNULL(num_trabajadores,0) AS num_trabajadores, IFNULL(num_camiones,0) AS num_camiones, "
                    + "IFNULL(hora_apertura,'') AS hora_apertura, IFNULL(hora_cierre,'') AS hora_cierre, "
                    + "IFNULL(responsable,'') AS responsable, IFNULL(telefono_responsable,'') AS telefono_responsable "
                    + "FROM concreteras WHERE id = ?";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, plantaId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) return null;
                    Concreteras c = new Concreteras();
                    c.setId(rs.getInt("id"));
                    c.setNombre(rs.getString("nombre"));
                    c.setRfc(rs.getString("rfc"));
                    c.setDireccion(rs.getString("direccion"));
                    c.setTelefono(rs.getString("telefono"));
                    c.setCorreo(rs.getString("correo"));
                    c.setProduccionDiaria(rs.getDouble("produccion_diaria"));
                    c.setNumTrabajadores(rs.getInt("num_trabajadores"));
                    c.setNumCamiones(rs.getInt("num_camiones"));
                    c.setHoraApertura(rs.getString("hora_apertura"));
                    c.setHoraCierre(rs.getString("hora_cierre"));
                    c.setResponsable(rs.getString("responsable"));
                    c.setTelefonoResponsable(rs.getString("telefono_responsable"));
                    return c;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public double getProduccionTotal(int plantaId) {
        if (plantaId <= 0) return 0;
        String sql = "SELECT IFNULL(SUM(r.cantidad),0) AS total "
                + "FROM remisiones r "
                + "JOIN notas_ventas nv ON r.nota_venta_id = nv.id "
                + "WHERE nv.planta_id = ? AND LOWER(IFNULL(nv.estatus,'')) = 'suministrada'";
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, plantaId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble("total") : 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    public List<NotaVenta> getVentasRecientes(int plantaId) {
        List<NotaVenta> out = new ArrayList<>();
        if (plantaId <= 0) return out;
        String sql = "SELECT n.id, n.total, n.fecha, IFNULL(n.estado_venta,'') AS estado_venta, "
                + "IFNULL(n.estatus,'') AS estatus, IFNULL(n.tipo_pago,'') AS tipo_pago, "
                + "IFNULL(c.nombre,'') AS nombreCliente "
                + "FROM notas_ventas n "
                + "LEFT JOIN clientes c ON c.id = n.cliente "
                + "WHERE n.planta_id = ? "
                + "ORDER BY IFNULL(n.fecha_registro, n.fecha) DESC, n.id DESC "
                + "LIMIT 10";
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, plantaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(mapNotaVenta(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return out;
    }

    public List<NotaVenta> getPedidosPendientes(int plantaId) {
        List<NotaVenta> out = new ArrayList<>();
        if (plantaId <= 0) return out;
        String sql = "SELECT n.id, n.total, n.fecha, IFNULL(n.estado_venta,'') AS estado_venta, "
                + "IFNULL(n.estatus,'') AS estatus, IFNULL(n.tipo_pago,'') AS tipo_pago, "
                + "IFNULL(c.nombre,'') AS nombreCliente "
                + "FROM notas_ventas n "
                + "LEFT JOIN clientes c ON c.id = n.cliente "
                + "WHERE n.planta_id = ? "
                + "AND LOWER(IFNULL(n.estado_venta,'')) NOT IN ('finalizada','completada','cancelada') "
                + "ORDER BY IFNULL(n.fecha_registro, n.fecha) DESC, n.id DESC "
                + "LIMIT 10";
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, plantaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(mapNotaVenta(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return out;
    }

    public List<Inventario> getInventarioCritico(int plantaId, double threshold) {
        List<Inventario> out = new ArrayList<>();
        if (plantaId <= 0) return out;
        try (Connection con = conexion.getDataSource().getConnection()) {
            if (tablaExiste(con, "inventario_agregados")) {
                String sql = "SELECT id, CONCAT(IFNULL(material_tipo,''), ' ', IFNULL(nombre_especifico,'')) AS producto, "
                        + "IFNULL(cantidad,0) AS cantidad, IFNULL(precio_unitario,0) AS precio, "
                        + "IFNULL(unidad_medida,'') AS ubicacion, IFNULL(planta_id,0) AS planta "
                        + "FROM inventario_agregados "
                        + "WHERE planta_id = ? AND cantidad <= ? "
                        + "ORDER BY cantidad ASC, id DESC LIMIT 20";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, plantaId);
                    ps.setDouble(2, threshold);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) out.add(mapInventarioAgregado(rs));
                    }
                }
                return out;
            }

            if (tablaExiste(con, "inventario")) {
                String sql = "SELECT id, IFNULL(nombre,'') AS producto, IFNULL(cantidad,0) AS cantidad, "
                        + "IFNULL(precio,0) AS precio, IFNULL(ubicacion,'') AS ubicacion, IFNULL(planta,0) AS planta "
                        + "FROM inventario WHERE planta = ? AND cantidad <= ? "
                        + "ORDER BY cantidad ASC, id DESC LIMIT 20";
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, plantaId);
                    ps.setDouble(2, threshold);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) out.add(mapInventario(rs));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return out;
    }

    public List<UnidadMovil> getUnidades(int plantaId) {
        List<UnidadMovil> out = new ArrayList<>();
        if (plantaId <= 0) return out;
        try (Connection con = conexion.getDataSource().getConnection()) {
            if (!tablaExiste(con, "unidades_moviles")) return out;
            boolean cModelo = columnaExiste(con, "unidades_moviles", "modelo");
            boolean cMotor = columnaExiste(con, "unidades_moviles", "motor");
            boolean cConsumoDiesel = columnaExiste(con, "unidades_moviles", "consumo_diesel");
            boolean cConsumoGasolina = columnaExiste(con, "unidades_moviles", "consumo_gasolina");
            String sql = "SELECT id, IFNULL(tipo,'') AS tipo, IFNULL(marca,'') AS marca, "
                    + (cModelo ? "IFNULL(modelo,'')" : "''") + " AS modelo, "
                    + "IFNULL(placas,'') AS placas, "
                    + (cMotor ? "IFNULL(motor,'')" : "''") + " AS motor, "
                    + "IFNULL(kilometraje,0) AS kilometraje, "
                    + (cConsumoDiesel ? "IFNULL(consumo_diesel,0)" : "0") + " AS consumo_diesel, "
                    + (cConsumoGasolina ? "IFNULL(consumo_gasolina,0)" : "0") + " AS consumo_gasolina, "
                    + "IFNULL(planta,0) AS planta "
                    + "FROM unidades_moviles WHERE planta = ? ORDER BY id DESC";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, plantaId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        UnidadMovil u = new UnidadMovil();
                        u.setId(rs.getInt("id"));
                        u.setTipo(rs.getString("tipo"));
                        u.setMarca(rs.getString("marca"));
                        u.setModelo(rs.getString("modelo"));
                        u.setPlacas(rs.getString("placas"));
                        u.setMotor(rs.getString("motor"));
                        u.setKilometraje(rs.getDouble("kilometraje"));
                        u.setConsumoDiesel(rs.getDouble("consumo_diesel"));
                        u.setConsumoGasolina(rs.getDouble("consumo_gasolina"));
                        u.setPlanta(rs.getInt("planta"));
                        out.add(u);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return out;
    }

    public List<Pedido> getPedidos(int plantaId) {
        List<Pedido> out = new ArrayList<>();
        if (plantaId <= 0) return out;
        String sql = "SELECT p.id, IFNULL(c.nombre,'') AS cliente_nombre, IFNULL(o.nombre,'') AS obra_nombre, "
                + "IFNULL(pr.nombre,'') AS producto_nombre, IFNULL(p.cantidad,0) AS cantidad, p.fecha, IFNULL(p.estado,'') AS estado "
                + "FROM pedidos p "
                + "LEFT JOIN clientes c ON c.id = p.cliente "
                + "LEFT JOIN obras o ON o.id = p.obra "
                + "LEFT JOIN productos pr ON pr.id = p.producto "
                + "WHERE p.planta = ? ORDER BY p.fecha ASC";
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, plantaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Pedido p = new Pedido();
                    p.setId(rs.getInt("id"));
                    p.setCliente(rs.getString("cliente_nombre"));
                    p.setObra(rs.getString("obra_nombre"));
                    p.setProducto(rs.getString("producto_nombre"));
                    p.setCantidad(rs.getDouble("cantidad"));
                    p.setFecha(rs.getDate("fecha"));
                    p.setEstado(rs.getString("estado"));
                    out.add(p);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return out;
    }

    private NotaVenta mapNotaVenta(ResultSet rs) throws SQLException {
        NotaVenta n = new NotaVenta();
        n.setId(rs.getInt("id"));
        n.setTotal(rs.getDouble("total"));
        n.setFecha(rs.getDate("fecha"));
        n.setEstadoVenta(rs.getString("estado_venta"));
        n.setEstatus(rs.getString("estatus"));
        n.setTipoPago(rs.getString("tipo_pago"));
        n.setNombreCliente(rs.getString("nombreCliente"));
        return n;
    }

    private Inventario mapInventario(ResultSet rs) throws SQLException {
        Inventario inv = new Inventario();
        inv.setId(rs.getInt("id"));
        inv.setProducto(rs.getString("producto"));
        inv.setCantidad(rs.getInt("cantidad"));
        inv.setPrecio(rs.getDouble("precio"));
        inv.setUbicacion(rs.getString("ubicacion"));
        inv.setPlanta(rs.getInt("planta"));
        return inv;
    }

    private Inventario mapInventarioAgregado(ResultSet rs) throws SQLException {
        Inventario inv = new Inventario();
        inv.setId(rs.getInt("id"));
        inv.setProducto(rs.getString("producto"));
        inv.setCantidad((int) Math.round(rs.getDouble("cantidad")));
        inv.setPrecio(rs.getDouble("precio"));
        inv.setUbicacion(rs.getString("ubicacion"));
        inv.setPlanta(rs.getInt("planta"));
        return inv;
    }

    private boolean tablaExiste(Connection con, String tabla) throws SQLException {
        DatabaseMetaData meta = con.getMetaData();
        try (ResultSet rs = meta.getTables(null, null, tabla, null)) {
            if (rs.next()) return true;
        }
        try (ResultSet rs = meta.getTables(null, null, tabla.toUpperCase(), null)) {
            if (rs.next()) return true;
        }
        try (ResultSet rs = meta.getTables(null, null, tabla.toLowerCase(), null)) {
            return rs.next();
        }
    }

    private boolean columnaExiste(Connection con, String tabla, String columna) throws SQLException {
        DatabaseMetaData meta = con.getMetaData();
        try (ResultSet rs = meta.getColumns(null, null, tabla, columna)) {
            if (rs.next()) return true;
        }
        try (ResultSet rs = meta.getColumns(null, null, tabla.toUpperCase(), columna)) {
            if (rs.next()) return true;
        }
        try (ResultSet rs = meta.getColumns(null, null, tabla.toLowerCase(), columna)) {
            return rs.next();
        }
    }
}
