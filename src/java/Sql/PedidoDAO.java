package Sql;

import Modelos.Pedido;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;

public class PedidoDAO {

    private final Conexion conexion;
    private final DataSource dataSource;

    public PedidoDAO() {
        this.conexion = new Conexion();
        this.dataSource = conexion.getDataSource();
    }

    public List<Pedido> obtenerTodos() {
        return obtenerTodosPorPlanta(null);
    }

    public List<Pedido> obtenerTodosPorPlanta(Integer plantaId) {
        List<Pedido> lista = new ArrayList<>();
        String sql = (plantaId != null && plantaId > 0)
                ? "SELECT id, cliente, fecha, cantidad, estado, planta FROM pedidos WHERE planta = ?"
                : "SELECT id, cliente, fecha, cantidad, estado, planta FROM pedidos";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            if (plantaId != null && plantaId > 0) {
                stmt.setInt(1, plantaId);
            }
            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    Pedido p = new Pedido();
                    p.setId(rs.getInt("id"));
                    p.setCliente(rs.getString("cliente"));
                    p.setFecha(rs.getDate("fecha"));
                    p.setCantidad(rs.getDouble("cantidad"));
                    p.setEstado(rs.getString("estado"));
                    Object planta = rs.getObject("planta");
                    p.setPlantaId(planta == null ? null : rs.getInt("planta"));
                    lista.add(p);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista;
    }
    
    /**
     * Agrega un nuevo pedido a la base de datos
     */
    public boolean insertar(Pedido p) {
        return insertar(p, null);
    }

    public boolean insertar(Pedido p, Integer plantaId) {
        String sql = "INSERT INTO pedidos (cliente, fecha, cantidad, estado, planta) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, p.getCliente());
            stmt.setDate(2, new java.sql.Date(p.getFecha().getTime()));
            stmt.setDouble(3, p.getCantidad());
            stmt.setString(4, p.getEstado()); // Por defecto suele ser PENDIENTE
            if (plantaId != null && plantaId > 0) {
                stmt.setInt(5, plantaId);
            } else {
                stmt.setNull(5, Types.INTEGER);
            }

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Actualiza la cantidad y el estado de un pedido existente
     */
    public boolean actualizarEstado(Pedido p) {
        return actualizarEstado(p, null);
    }

    public boolean actualizarEstado(Pedido p, Integer plantaId) {
        String sql = (plantaId != null && plantaId > 0)
                ? "UPDATE pedidos SET cantidad = ?, estado = ? WHERE id = ? AND planta = ?"
                : "UPDATE pedidos SET cantidad = ?, estado = ? WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDouble(1, p.getCantidad());
            stmt.setString(2, p.getEstado());
            stmt.setInt(3, p.getId());
            if (plantaId != null && plantaId > 0) {
                stmt.setInt(4, plantaId);
            }

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Elimina un pedido por su ID
     */
    public boolean eliminar(int id) {
        return eliminar(id, null);
    }

    public boolean eliminar(int id, Integer plantaId) {
        String sql = (plantaId != null && plantaId > 0)
                ? "DELETE FROM pedidos WHERE id = ? AND planta = ?"
                : "DELETE FROM pedidos WHERE id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            if (plantaId != null && plantaId > 0) {
                stmt.setInt(2, plantaId);
            }

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Pedido obtenerPorIdEnPlanta(int id, Integer plantaId) {
        String sql = (plantaId != null && plantaId > 0)
                ? "SELECT id, cliente, fecha, cantidad, estado, planta FROM pedidos WHERE id = ? AND planta = ?"
                : "SELECT id, cliente, fecha, cantidad, estado, planta FROM pedidos WHERE id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            if (plantaId != null && plantaId > 0) {
                stmt.setInt(2, plantaId);
            }
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Pedido p = new Pedido();
                    p.setId(rs.getInt("id"));
                    p.setCliente(rs.getString("cliente"));
                    p.setFecha(rs.getDate("fecha"));
                    p.setCantidad(rs.getDouble("cantidad"));
                    p.setEstado(rs.getString("estado"));
                    Object planta = rs.getObject("planta");
                    p.setPlantaId(planta == null ? null : rs.getInt("planta"));
                    return p;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}
