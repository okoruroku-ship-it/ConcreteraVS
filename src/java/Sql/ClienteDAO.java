package Sql;

import Modelos.Cliente;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {
    private final Conexion conexion = new Conexion();

    private Cliente mapCliente(ResultSet rs) throws SQLException {
        Cliente c = new Cliente();
        c.setId(rs.getInt("id"));
        c.setNombre(rs.getString("nombre"));
        c.setTelefono(rs.getString("telefono"));
        c.setCorreo(rs.getString("correo"));
        c.setDireccion(rs.getString("direccion"));
        Object planta = rs.getObject("planta_id");
        c.setPlantaId(planta == null ? null : rs.getInt("planta_id"));
        return c;
    }

    public void insertar(Cliente cliente) {
        insertar(cliente, null);
    }

    public void insertar(Cliente cliente, Integer plantaId) {
        insertarCliente(cliente, plantaId);
    }

    public void actualizar(Cliente cliente) {
        actualizar(cliente, null);
    }

    public void actualizar(Cliente cliente, Integer plantaId) {
        actualizarCliente(cliente, plantaId);
    }

    public List<Cliente> obtenerTodos() {
        return obtenerTodosPorPlanta(null);
    }

    public List<Cliente> obtenerTodosPorPlanta(Integer plantaId) {
        List<Cliente> clientes = new ArrayList<>();
        String sql = (plantaId != null && plantaId > 0)
                ? "SELECT * FROM clientes WHERE planta_id = ? ORDER BY nombre ASC"
                : "SELECT * FROM clientes ORDER BY nombre ASC";

        try (Connection conn = conexion.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (plantaId != null && plantaId > 0) {
                ps.setInt(1, plantaId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    clientes.add(mapCliente(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return clientes;
    }

    public boolean insertarCliente(Cliente cliente) {
        return insertarCliente(cliente, null);
    }

    public boolean insertarCliente(Cliente cliente, Integer plantaId) {
        Connection conn = null;
        PreparedStatement ps = null;
        String sql = "INSERT INTO clientes (nombre, telefono, correo, direccion, planta_id) VALUES (?, ?, ?, ?, ?)";
        boolean exito = false;

        try {
            conn = conexion.getDataSource().getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getTelefono());
            ps.setString(3, cliente.getCorreo());
            ps.setString(4, cliente.getDireccion());
            if (plantaId != null && plantaId > 0) {
                ps.setInt(5, plantaId);
            } else {
                ps.setNull(5, Types.INTEGER);
            }

            int filas = ps.executeUpdate();
            exito = filas > 0;
        } catch (SQLException e) {
            System.err.println("Error al insertar cliente: " + e.getMessage());
        } finally {
            conexion.closeAll(conn, ps, null);
        }
        return exito;
    }

    public boolean actualizarCliente(Cliente cliente) {
        return actualizarCliente(cliente, null);
    }

    public boolean actualizarCliente(Cliente cliente, Integer plantaId) {
        Connection conn = null;
        PreparedStatement ps = null;
        String sql = (plantaId != null && plantaId > 0)
                ? "UPDATE clientes SET nombre = ?, telefono = ?, correo = ?, direccion = ? WHERE id = ? AND planta_id = ?"
                : "UPDATE clientes SET nombre = ?, telefono = ?, correo = ?, direccion = ? WHERE id = ?";
        boolean exito = false;

        try {
            conn = conexion.getDataSource().getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getTelefono());
            ps.setString(3, cliente.getCorreo());
            ps.setString(4, cliente.getDireccion());
            ps.setInt(5, cliente.getId());
            if (plantaId != null && plantaId > 0) {
                ps.setInt(6, plantaId);
            }

            int filas = ps.executeUpdate();
            exito = filas > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar cliente: " + e.getMessage());
        } finally {
            conexion.closeAll(conn, ps, null);
        }
        return exito;
    }

    public Cliente obtenerPorId(int id) {
        return obtenerPorIdEnPlanta(id, null);
    }

    public Cliente obtenerPorIdEnPlanta(int id, Integer plantaId) {
        String sql = (plantaId != null && plantaId > 0)
                ? "SELECT * FROM clientes WHERE id = ? AND planta_id = ?"
                : "SELECT * FROM clientes WHERE id = ?";

        try (Connection conn = conexion.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            if (plantaId != null && plantaId > 0) {
                ps.setInt(2, plantaId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapCliente(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean eliminarCliente(int id) {
        return eliminarCliente(id, null);
    }

    public boolean eliminarCliente(int id, Integer plantaId) {
        Connection conn = null;
        PreparedStatement ps = null;
        String sql = (plantaId != null && plantaId > 0)
                ? "DELETE FROM clientes WHERE id = ? AND planta_id = ?"
                : "DELETE FROM clientes WHERE id = ?";
        boolean exito = false;

        try {
            conn = conexion.getDataSource().getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            if (plantaId != null && plantaId > 0) {
                ps.setInt(2, plantaId);
            }

            int filas = ps.executeUpdate();
            exito = filas > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar cliente: " + e.getMessage());
        } finally {
            conexion.closeAll(conn, ps, null);
        }
        return exito;
    }
}
