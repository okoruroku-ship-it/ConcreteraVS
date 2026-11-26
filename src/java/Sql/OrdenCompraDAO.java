package Sql;

import Modelos.OrdenCompra;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrdenCompraDAO {

    private Conexion conexion;

    public OrdenCompraDAO() {
        this.conexion = new Conexion();
    }

    // Listar todas las órdenes
    public List<OrdenCompra> listarTodas() throws SQLException {
        List<OrdenCompra> lista = new ArrayList<>();
        String sql = "SELECT * FROM orden_compra ORDER BY id DESC";

        try (Connection conn = conexion.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                OrdenCompra orden = new OrdenCompra();
                orden.setId(rs.getInt("id"));
                orden.setProveedorId(rs.getInt("proveedor_id"));
                orden.setMaterialId(rs.getInt("material_id"));
                orden.setCantidad(rs.getInt("cantidad"));
                orden.setFechaOrden(rs.getDate("fecha_orden"));
                orden.setEstado(rs.getString("estado"));
                lista.add(orden);
            }
        }
        return lista;
    }

    // Obtener por ID
    public OrdenCompra obtenerPorId(int id) throws SQLException {
        String sql = "SELECT * FROM orden_compra WHERE id = ?";

        try (Connection conn = conexion.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    OrdenCompra orden = new OrdenCompra();
                    orden.setId(rs.getInt("id"));
                    orden.setProveedorId(rs.getInt("proveedor_id"));
                    orden.setMaterialId(rs.getInt("material_id"));
                    orden.setCantidad(rs.getInt("cantidad"));
                    orden.setFechaOrden(rs.getDate("fecha_orden"));
                    orden.setEstado(rs.getString("estado"));
                    return orden;
                }
            }
        }
        return null;
    }

    // Insertar nueva orden
    public boolean insertar(OrdenCompra orden) throws SQLException {
        String sql = "INSERT INTO orden_compra (proveedor_id, material_id, cantidad, fecha_orden, estado) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = conexion.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, orden.getProveedorId());
            ps.setInt(2, orden.getMaterialId());
            ps.setInt(3, orden.getCantidad());
            ps.setDate(4, new java.sql.Date(orden.getFechaOrden().getTime()));
            ps.setString(5, orden.getEstado());

            return ps.executeUpdate() > 0;
        }
    }

    // Actualizar orden
    public boolean actualizar(OrdenCompra orden) throws SQLException {
        String sql = "UPDATE orden_compra SET proveedor_id = ?, material_id = ?, cantidad = ?, fecha_orden = ?, estado = ? WHERE id = ?";

        try (Connection conn = conexion.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, orden.getProveedorId());
            ps.setInt(2, orden.getMaterialId());
            ps.setInt(3, orden.getCantidad());
            ps.setDate(4, new java.sql.Date(orden.getFechaOrden().getTime()));
            ps.setString(5, orden.getEstado());
            ps.setInt(6, orden.getId());

            return ps.executeUpdate() > 0;
        }
    }

public List<OrdenCompra> listarPorEstados(List<String> estados) throws SQLException {
    if (estados == null || estados.isEmpty()) return new ArrayList<>();

    StringBuilder sql = new StringBuilder("SELECT * FROM orden_compra WHERE estado IN (");
    for (int i = 0; i < estados.size(); i++) {
        sql.append("?");
        if (i < estados.size() -1) sql.append(",");
    }
    sql.append(") ORDER BY id DESC");

    List<OrdenCompra> lista = new ArrayList<>();

    try (Connection conn = conexion.getDataSource().getConnection();
         PreparedStatement ps = conn.prepareStatement(sql.toString())) {

        for (int i = 0; i < estados.size(); i++) {
            ps.setString(i + 1, estados.get(i));
        }

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                OrdenCompra orden = new OrdenCompra();
                orden.setId(rs.getInt("id"));
                orden.setProveedorId(rs.getInt("proveedor_id"));
                orden.setMaterialId(rs.getInt("material_id"));
                orden.setCantidad(rs.getInt("cantidad"));
                orden.setFechaOrden(rs.getDate("fecha_orden"));
                orden.setEstado(rs.getString("estado"));
                lista.add(orden);
            }
        }
    }
    return lista;
}

public boolean actualizarEstado(int id, String nuevoEstado) throws SQLException {
    String sql = "UPDATE orden_compra SET estado = ? WHERE id = ?";

    try (Connection conn = conexion.getDataSource().getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setString(1, nuevoEstado);
        ps.setInt(2, id);

        return ps.executeUpdate() > 0;
    }
}

    // Eliminar orden
    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM orden_compra WHERE id = ?";

        try (Connection conn = conexion.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
