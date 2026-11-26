package Sql;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class LaboratorioAprobacionDAO {

    private final Conexion conexion = new Conexion();

    public boolean guardarAprobacion(int notaVentaId, int formulaId, BigDecimal slump, BigDecimal slumpMin, BigDecimal slumpMax,
                                     String estado, String observaciones, int usuarioId) {
        String selectSql = "SELECT id FROM laboratorio_aprobaciones WHERE nota_venta_id = ?";
        String insertSql = "INSERT INTO laboratorio_aprobaciones (nota_venta_id, formula_id, slump, slump_min, slump_max, estado, observaciones, aprobado_por, fecha_aprobacion) VALUES (?, ?, ?, ?, ?, ?, ?, ?, NOW())";
        String updateSql = "UPDATE laboratorio_aprobaciones SET formula_id=?, slump=?, slump_min=?, slump_max=?, estado=?, observaciones=?, aprobado_por=?, fecha_aprobacion=NOW() WHERE nota_venta_id=?";

        try (Connection con = conexion.getDataSource().getConnection()) {
            Integer id = null;
            try (PreparedStatement ps = con.prepareStatement(selectSql)) {
                ps.setInt(1, notaVentaId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        id = rs.getInt("id");
                    }
                }
            }

            if (id == null) {
                try (PreparedStatement ps = con.prepareStatement(insertSql)) {
                    ps.setInt(1, notaVentaId);
                    ps.setInt(2, formulaId);
                    ps.setBigDecimal(3, slump);
                    ps.setBigDecimal(4, slumpMin);
                    ps.setBigDecimal(5, slumpMax);
                    ps.setString(6, estado);
                    ps.setString(7, observaciones);
                    ps.setInt(8, usuarioId);
                    return ps.executeUpdate() > 0;
                }
            }

            try (PreparedStatement ps = con.prepareStatement(updateSql)) {
                ps.setInt(1, formulaId);
                ps.setBigDecimal(2, slump);
                ps.setBigDecimal(3, slumpMin);
                ps.setBigDecimal(4, slumpMax);
                ps.setString(5, estado);
                ps.setString(6, observaciones);
                ps.setInt(7, usuarioId);
                ps.setInt(8, notaVentaId);
                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.err.println("Error en guardarAprobacion laboratorio: " + e.getMessage());
            return false;
        }
    }

    public boolean estaAprobada(int notaVentaId) {
        String sql = "SELECT 1 FROM laboratorio_aprobaciones WHERE nota_venta_id = ? AND estado = 'APROBADO' LIMIT 1";
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, notaVentaId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.err.println("Error en estaAprobada laboratorio: " + e.getMessage());
            return false;
        }
    }

    public Map<String, Object> obtenerPorNota(int notaVentaId) {
        String sql = "SELECT * FROM laboratorio_aprobaciones WHERE nota_venta_id = ? LIMIT 1";
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, notaVentaId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("id", rs.getInt("id"));
                    row.put("notaVentaId", rs.getInt("nota_venta_id"));
                    row.put("formulaId", rs.getInt("formula_id"));
                    row.put("slump", rs.getBigDecimal("slump"));
                    row.put("slumpMin", rs.getBigDecimal("slump_min"));
                    row.put("slumpMax", rs.getBigDecimal("slump_max"));
                    row.put("estado", rs.getString("estado"));
                    row.put("observaciones", rs.getString("observaciones"));
                    row.put("aprobadoPor", rs.getInt("aprobado_por"));
                    row.put("fechaAprobacion", rs.getTimestamp("fecha_aprobacion"));
                    return row;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error en obtenerPorNota laboratorio: " + e.getMessage());
        }
        return null;
    }
}
