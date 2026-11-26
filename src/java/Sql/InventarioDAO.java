package Sql;

import Modelos.Inventario;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InventarioDAO {

    private static final Conexion conexion = new Conexion();

    // Listar todos los inventarios
    public List<Inventario> listar() {
        List<Inventario> lista = new ArrayList<>();
        String sql = "SELECT * FROM inventario";

        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Inventario inv = new Inventario();
                inv.setId(rs.getInt("id"));
                inv.setProducto(rs.getString("nombre"));
                inv.setCantidad(rs.getInt("cantidad"));
                inv.setPrecio(rs.getDouble("precio"));
                inv.setDescripcion(rs.getString("descripcion"));
                inv.setUbicacion(rs.getString("ubicacion"));
                inv.setFechaActualizacion(rs.getTimestamp("fechaActualizacion"));
                try {
                    inv.setPlanta(rs.getInt("planta"));
                } catch (SQLException ignore) {
                    inv.setPlanta(0);
                }
                lista.add(inv);
            }

        } catch (SQLException e) {
            System.err.println("Error en listar InventarioDAO: " + e.getMessage());
        }
        return lista;
    }

// InventarioDAO.java
    public List<Inventario> listarPorPlanta(int plantaId) {
        List<Inventario> lista = new ArrayList<>();

        String sql = "SELECT * FROM inventario WHERE planta = ? ORDER BY nombre ASC";

        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, plantaId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Inventario inv = new Inventario();
                    inv.setId(rs.getInt("id"));
                    inv.setProducto(rs.getString("nombre"));
                    inv.setCantidad(rs.getInt("cantidad"));
                    inv.setPrecio(rs.getDouble("precio"));
                    inv.setDescripcion(rs.getString("descripcion"));
                    inv.setUbicacion(rs.getString("ubicacion"));
                    inv.setFechaActualizacion(rs.getTimestamp("fechaActualizacion"));
                    inv.setPlanta(rs.getInt("planta"));
                    lista.add(inv);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error listarPorPlanta: " + e.getMessage());
        }

        return lista;
    }

    public List<Inventario> listarPorPlantaDelGerente(int gerenteId) {
        List<Inventario> lista = new ArrayList<>();

        String sql = "SELECT i.* "
                + "FROM inventario i "
                + "JOIN usuarios u ON u.id = ? "
                + "AND i.planta = u.planta_id "
                + "ORDER BY i.nombre ASC";

        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, gerenteId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Inventario inv = new Inventario();
                    inv.setId(rs.getInt("id"));
                    inv.setProducto(rs.getString("nombre"));
                    inv.setCantidad(rs.getInt("cantidad"));
                    inv.setPrecio(rs.getDouble("precio"));
                    inv.setDescripcion(rs.getString("descripcion"));
                    inv.setUbicacion(rs.getString("ubicacion"));
                    inv.setFechaActualizacion(rs.getTimestamp("fechaActualizacion"));
                    inv.setPlanta(rs.getInt("planta"));
                    lista.add(inv);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista;
    }

    public boolean insertar(Inventario inv) throws SQLException { // Agregamos throws SQLException
        String sql = "INSERT INTO inventario (nombre, descripcion, cantidad, precio, ubicacion, planta) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, inv.getProducto());
            ps.setString(2, inv.getDescripcion());
            ps.setInt(3, inv.getCantidad());
            ps.setDouble(4, inv.getPrecio());
            ps.setString(5, inv.getUbicacion());
            ps.setInt(6, inv.getPlanta());

            return ps.executeUpdate() > 0;
        }
        // Quitamos el try-catch interno para que el Controller atrape el error real
    }

    // Obtener inventario por ID
    public Inventario obtenerPorId(int id) {
        String sql = "SELECT * FROM inventario WHERE id = ?";

        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Inventario inv = new Inventario();
                    inv.setId(rs.getInt("id"));
                    inv.setProducto(rs.getString("nombre"));
                    inv.setCantidad(rs.getInt("cantidad"));
                    inv.setPrecio(rs.getDouble("precio"));
                    inv.setDescripcion(rs.getString("descripcion"));
                    inv.setUbicacion(rs.getString("ubicacion"));
                    inv.setFechaActualizacion(rs.getTimestamp("fechaActualizacion"));
                    try {
                        inv.setPlanta(rs.getInt("planta"));
                    } catch (SQLException ignore) {
                        inv.setPlanta(0);
                    }
                    return inv;
                }
            }

        } catch (SQLException e) {
            System.err.println("Error en obtenerPorId InventarioDAO: " + e.getMessage());
        }
        return null;
    }

    public Inventario obtenerPorIdEnPlanta(int id, Integer plantaId) {
        if (plantaId == null || plantaId.intValue() <= 0) {
            return obtenerPorId(id);
        }
        String sql = "SELECT * FROM inventario WHERE id = ? AND planta = ?";

        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.setInt(2, plantaId.intValue());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Inventario inv = new Inventario();
                    inv.setId(rs.getInt("id"));
                    inv.setProducto(rs.getString("nombre"));
                    inv.setCantidad(rs.getInt("cantidad"));
                    inv.setPrecio(rs.getDouble("precio"));
                    inv.setDescripcion(rs.getString("descripcion"));
                    inv.setUbicacion(rs.getString("ubicacion"));
                    inv.setFechaActualizacion(rs.getTimestamp("fechaActualizacion"));
                    inv.setPlanta(rs.getInt("planta"));
                    return inv;
                }
            }

        } catch (SQLException e) {
            System.err.println("Error en obtenerPorIdEnPlanta InventarioDAO: " + e.getMessage());
        }
        return null;
    }

    // Actualizar inventario
    public boolean actualizar(Inventario inv) {
        String sql = "UPDATE inventario SET nombre=?, cantidad=?, precio=?, descripcion=?, ubicacion=? WHERE id=?";

        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, inv.getProducto());
            ps.setInt(2, inv.getCantidad());
            ps.setDouble(3, inv.getPrecio());
            ps.setString(4, inv.getDescripcion());
            ps.setString(5, inv.getUbicacion());
            ps.setInt(6, inv.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error en actualizar InventarioDAO: " + e.getMessage());
            return false;
        }
    }

    public boolean actualizarEnPlanta(Inventario inv, Integer plantaId) {
        if (plantaId == null || plantaId.intValue() <= 0) {
            return actualizar(inv);
        }
        String sql = "UPDATE inventario SET nombre=?, cantidad=?, precio=?, descripcion=?, ubicacion=?, planta=? WHERE id=? AND planta=?";

        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, inv.getProducto());
            ps.setInt(2, inv.getCantidad());
            ps.setDouble(3, inv.getPrecio());
            ps.setString(4, inv.getDescripcion());
            ps.setString(5, inv.getUbicacion());
            ps.setInt(6, plantaId.intValue());
            ps.setInt(7, inv.getId());
            ps.setInt(8, plantaId.intValue());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error en actualizarEnPlanta InventarioDAO: " + e.getMessage());
            return false;
        }
    }

    // Aumentar stock en planta
    public boolean agregarStock(int plantaId, int materialId, int cantidad, String tipo) throws SQLException {
        String selectSql = "SELECT cantidad FROM inventario WHERE material_id = ? AND ubicacion = ?";
        String updateSql = "UPDATE inventario SET cantidad = cantidad + ? WHERE material_id = ? AND ubicacion = ?";
        String insertSql = "INSERT INTO inventario (nombre, cantidad, precio, descripcion, ubicacion, material_id) VALUES (?, ?, 0, '', ?, ?)";

        try (Connection con = conexion.getDataSource().getConnection()) {
            try (PreparedStatement psSelect = con.prepareStatement(selectSql)) {
                psSelect.setInt(1, materialId);
                psSelect.setString(2, "Planta_" + plantaId);

                try (ResultSet rs = psSelect.executeQuery()) {
                    if (rs.next()) {
                        try (PreparedStatement psUpdate = con.prepareStatement(updateSql)) {
                            psUpdate.setInt(1, cantidad);
                            psUpdate.setInt(2, materialId);
                            psUpdate.setString(3, "Planta_" + plantaId);
                            return psUpdate.executeUpdate() > 0;
                        }
                    } else {
                        try (PreparedStatement psInsert = con.prepareStatement(insertSql)) {
                            psInsert.setString(1, "Material " + materialId); // Ajusta si tienes nombre real
                            psInsert.setInt(2, cantidad);
                            psInsert.setString(3, "Planta_" + plantaId);
                            psInsert.setInt(4, materialId);
                            return psInsert.executeUpdate() > 0;
                        }
                    }
                }
            }
        }
    }

    // En InventarioDAO.java
    public static boolean reducirStock(int plantaId, int materialId, double cantidad) {
        String selectSql = "SELECT id, cantidad FROM inventario WHERE material_id = ? AND ubicacion = ?";
        String updateSql = "UPDATE inventario SET cantidad = ?, fechaActualizacion = CURRENT_TIMESTAMP WHERE id = ?";

        try (Connection con = conexion.getDataSource().getConnection()) {
            try (PreparedStatement psSelect = con.prepareStatement(selectSql)) {
                psSelect.setInt(1, materialId);
                psSelect.setString(2, "Planta_" + plantaId);

                try (ResultSet rs = psSelect.executeQuery()) {
                    if (rs.next()) {
                        int inventarioId = rs.getInt("id");
                        double cantidadActual = rs.getDouble("cantidad"); // Cambiado a double

                        double nuevaCantidad = cantidadActual - cantidad;
                        if (nuevaCantidad < 0) {
                            System.err.println("No hay suficiente stock para reducir");
                            return false;
                        }

                        try (PreparedStatement psUpdate = con.prepareStatement(updateSql)) {
                            psUpdate.setDouble(1, nuevaCantidad); // Cambiado a setDouble
                            psUpdate.setInt(2, inventarioId);
                            return psUpdate.executeUpdate() > 0;
                        }
                    } else {
                        System.err.println("No se encontró inventario para materialId " + materialId + " en plantaId " + plantaId);
                        return false;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error en reducirStock InventarioDAO: " + e.getMessage());
            return false;
        }
    }

    // Actualizar cantidad directamente
    public boolean actualizarCantidad(int inventarioId, int nuevaCantidad) {
        String sql = "UPDATE inventario SET cantidad = ?, fechaActualizacion = CURRENT_TIMESTAMP WHERE id = ?";

        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, nuevaCantidad);
            ps.setInt(2, inventarioId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error en actualizarCantidad InventarioDAO: " + e.getMessage());
            return false;
        }
    }

    public List<Inventario> obtenerInventarioDisponible() throws SQLException {
        List<Inventario> lista = new ArrayList<>();
        String sql = "SELECT * FROM inventario WHERE cantidad > 0 ORDER BY nombre";

        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Inventario inv = new Inventario();
                inv.setId(rs.getInt("id"));
                inv.setProducto(rs.getString("nombre"));
                inv.setCantidad(rs.getInt("cantidad"));
                inv.setPrecio(rs.getDouble("precio"));
                inv.setDescripcion(rs.getString("descripcion"));
                inv.setUbicacion(rs.getString("ubicacion"));
                lista.add(inv);
            }
        }
        return lista;
    }

    public boolean reducirOEliminar(int id, int cantidadARestar) {
        // 1. Obtenemos el estado actual del producto
        Inventario actual = obtenerPorId(id);
        if (actual == null) {
            return false;
        }

        if (actual.getCantidad() <= cantidadARestar) {
            // Si lo que restamos es igual o más de lo que hay, borramos el registro
            return eliminar(id);
        } else {
            // Si queda stock, actualizamos la cantidad
            String sql = "UPDATE inventario SET cantidad = cantidad - ? WHERE id = ?";
            try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, cantidadARestar);
                ps.setInt(2, id);
                return ps.executeUpdate() > 0;
            } catch (SQLException e) {
                e.printStackTrace();
                return false;
            }
        }
    }

    public boolean reducirOEliminarEnPlanta(int id, int cantidadARestar, Integer plantaId) {
        Inventario actual = obtenerPorIdEnPlanta(id, plantaId);
        if (actual == null) {
            return false;
        }

        if (actual.getCantidad() <= cantidadARestar) {
            return eliminarEnPlanta(id, plantaId);
        }

        String sql = "UPDATE inventario SET cantidad = cantidad - ? WHERE id = ? AND planta = ?";
        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, cantidadARestar);
            ps.setInt(2, id);
            ps.setInt(3, plantaId != null ? plantaId.intValue() : actual.getPlanta());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean reducirStock(int inventarioId, int cantidad) throws SQLException {
        String sql = "UPDATE inventario SET cantidad = cantidad - ? WHERE id = ? AND cantidad >= ?";

        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, cantidad);
            ps.setInt(2, inventarioId);
            ps.setInt(3, cantidad);

            return ps.executeUpdate() > 0;
        }
    }

    // Eliminar el registro por completo
public boolean eliminar(int id) {
    String sql = "DELETE FROM inventario WHERE id = ?";
    try (Connection con = conexion.getDataSource().getConnection(); 
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setInt(1, id);
        return ps.executeUpdate() > 0;
    } catch (SQLException e) {
        System.err.println("Error en eliminar: " + e.getMessage());
        return false;
    }
}

public boolean eliminarEnPlanta(int id, Integer plantaId) {
    if (plantaId == null || plantaId.intValue() <= 0) {
        return eliminar(id);
    }
    String sql = "DELETE FROM inventario WHERE id = ? AND planta = ?";
    try (Connection con = conexion.getDataSource().getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setInt(1, id);
        ps.setInt(2, plantaId.intValue());
        return ps.executeUpdate() > 0;
    } catch (SQLException e) {
        System.err.println("Error en eliminarEnPlanta: " + e.getMessage());
        return false;
    }
}

// Reducir la cantidad de un registro existente
public boolean reducirCantidad(int id, int cantidadARestar) {
    String sql = "UPDATE inventario SET cantidad = cantidad - ? WHERE id = ? AND cantidad >= ?";
    try (Connection con = conexion.getDataSource().getConnection(); 
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setInt(1, cantidadARestar);
        ps.setInt(2, id);
        ps.setInt(3, cantidadARestar);
        return ps.executeUpdate() > 0;
    } catch (SQLException e) {
        System.err.println("Error en reducirCantidad: " + e.getMessage());
        return false;
    }
}

    public static List<Inventario> obtenerTodos() {
        InventarioDAO dao = new InventarioDAO();
        return dao.listar();  // <--- aquí sí se hace la consulta SQL
    }

}
