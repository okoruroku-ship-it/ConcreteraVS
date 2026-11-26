package Sql;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;

import Modelos.Agregado;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AgregadoDAO {
    private final Conexion conexion = new Conexion();

    public List<Agregado> obtenerTodos() {
        List<Agregado> lista = new ArrayList<>();
        String sql = "SELECT * FROM inventario_agregados ORDER BY planta_id ASC, ultima_actualizacion DESC";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = conexion.getDataSource().getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                Agregado a = new Agregado();
                a.setId(rs.getInt("id"));
                a.setMaterialTipo(rs.getString("material_tipo"));
                a.setNombreEspecifico(rs.getString("nombre_especifico"));
                a.setCantidad(rs.getBigDecimal("cantidad"));
                a.setPrecioUnitario(rs.getBigDecimal("precio_unitario"));
                a.setUnidadMedida(rs.getString("unidad_medida"));
                a.setPlantaId(rs.getInt("planta_id"));
                lista.add(a);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            conexion.closeAll(conn, ps, rs);
        }
        return lista;
    }

    public List<Agregado> obtenerPorPlanta(int plantaId) {
        List<Agregado> lista = new ArrayList<>();
        String sql = "SELECT * FROM inventario_agregados WHERE planta_id = ? ORDER BY ultima_actualizacion DESC";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = conexion.getDataSource().getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, plantaId);
            rs = ps.executeQuery();
            while (rs.next()) {
                Agregado a = new Agregado();
                a.setId(rs.getInt("id"));
                a.setMaterialTipo(rs.getString("material_tipo"));
                a.setNombreEspecifico(rs.getString("nombre_especifico"));
                a.setCantidad(rs.getBigDecimal("cantidad"));
                a.setPrecioUnitario(rs.getBigDecimal("precio_unitario"));
                a.setUnidadMedida(rs.getString("unidad_medida"));
                a.setPlantaId(rs.getInt("planta_id"));
                // El precio total se calcula en el objeto o viene de DB
                lista.add(a);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            conexion.closeAll(conn, ps, rs);
        }
        return lista;
    }

    public boolean insertar(Agregado a) {
        String sql = "INSERT INTO inventario_agregados (material_tipo, nombre_especifico, cantidad, precio_unitario, unidad_medida, planta_id) VALUES (?,?,?,?,?,?)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = conexion.getDataSource().getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, a.getMaterialTipo());
            ps.setString(2, a.getNombreEspecifico());
            ps.setBigDecimal(3, a.getCantidad());
            ps.setBigDecimal(4, a.getPrecioUnitario());
            ps.setString(5, a.getUnidadMedida());
            ps.setInt(6, a.getPlantaId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            conexion.closeAll(conn, ps, null);
        }
    }

    public boolean restarCantidad(int id, BigDecimal cantidadARestar, int plantaId) {
        // Validamos plantaId por seguridad para que un gerente no reste de otra planta vía URL
        String sql = "UPDATE inventario_agregados SET cantidad = cantidad - ? WHERE id = ? AND planta_id = ? AND cantidad >= ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = conexion.getDataSource().getConnection();
            ps = conn.prepareStatement(sql);
            ps.setBigDecimal(1, cantidadARestar);
            ps.setInt(2, id);
            ps.setInt(3, plantaId);
            ps.setBigDecimal(4, cantidadARestar);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            conexion.closeAll(conn, ps, null);
        }
    }

    public boolean eliminar(int id, int plantaId) {
        String sql = "DELETE FROM inventario_agregados WHERE id = ? AND planta_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = conexion.getDataSource().getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            ps.setInt(2, plantaId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            conexion.closeAll(conn, ps, null);
        }
    }

    public boolean actualizar(Agregado a, int plantaId) {
        String sql = "UPDATE inventario_agregados "
                + "SET material_tipo = ?, nombre_especifico = ?, cantidad = ?, precio_unitario = ?, unidad_medida = ?, ultima_actualizacion = CURRENT_TIMESTAMP "
                + "WHERE id = ? AND planta_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = conexion.getDataSource().getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, a.getMaterialTipo());
            ps.setString(2, a.getNombreEspecifico());
            ps.setBigDecimal(3, a.getCantidad());
            ps.setBigDecimal(4, a.getPrecioUnitario());
            ps.setString(5, a.getUnidadMedida());
            ps.setInt(6, a.getId());
            ps.setInt(7, plantaId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            conexion.closeAll(conn, ps, null);
        }
    }

    public List<Agregado> obtenerStockBajo(int plantaId) {
        List<Agregado> lista = new ArrayList<>();
        String sql = "SELECT * FROM inventario_agregados WHERE planta_id = ? AND cantidad <= IFNULL(punto_reorden, 0) ORDER BY cantidad ASC";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = conexion.getDataSource().getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, plantaId);
            rs = ps.executeQuery();
            while (rs.next()) {
                Agregado a = new Agregado();
                a.setId(rs.getInt("id"));
                a.setMaterialTipo(rs.getString("material_tipo"));
                a.setNombreEspecifico(rs.getString("nombre_especifico"));
                a.setCantidad(rs.getBigDecimal("cantidad"));
                a.setPrecioUnitario(rs.getBigDecimal("precio_unitario"));
                a.setUnidadMedida(rs.getString("unidad_medida"));
                a.setPlantaId(rs.getInt("planta_id"));
                lista.add(a);
            }
        } catch (SQLException e) {
            System.err.println("Error en obtenerStockBajo: " + e.getMessage());
        } finally {
            conexion.closeAll(conn, ps, rs);
        }
        return lista;
    }
}
