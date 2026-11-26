package Sql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CronogramaProduccionDAO {

    private final Conexion conexion = new Conexion();

    public boolean asegurarRegistroVenta(int notaVentaId, Integer plantaId) {
        String existeSql = "SELECT id FROM agenda_pedidos WHERE nota_venta_id = ? LIMIT 1";
        String insertSql = "INSERT INTO agenda_pedidos (pedido_id, nota_venta_id, planta_id, fecha_programada, estado) VALUES (NULL, ?, ?, NOW(), 'PROGRAMADO')";

        try (Connection con = conexion.getDataSource().getConnection()) {
            try (PreparedStatement existe = con.prepareStatement(existeSql)) {
                existe.setInt(1, notaVentaId);
                try (ResultSet rs = existe.executeQuery()) {
                    if (rs.next()) {
                        return true;
                    }
                }
            }

            try (PreparedStatement ins = con.prepareStatement(insertSql)) {
                ins.setInt(1, notaVentaId);
                if (plantaId != null && plantaId > 0) {
                    ins.setInt(2, plantaId);
                } else {
                    ins.setNull(2, java.sql.Types.INTEGER);
                }
                return ins.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error en asegurarRegistroVenta: " + e.getMessage());
            return false;
        }
    }

    public boolean asegurarRegistroVenta(int notaVentaId, Integer plantaId, java.sql.Timestamp fechaProgramada) {
        String existeSql = "SELECT id FROM agenda_pedidos WHERE nota_venta_id = ? LIMIT 1";
        String insertSql = "INSERT INTO agenda_pedidos (pedido_id, nota_venta_id, planta_id, fecha_programada, estado) VALUES (NULL, ?, ?, ?, 'PROGRAMADO')";
        String updateSql = "UPDATE agenda_pedidos SET planta_id = ?, fecha_programada = ? WHERE nota_venta_id = ?";

        java.sql.Timestamp fechaObjetivo = fechaProgramada != null ? fechaProgramada : new java.sql.Timestamp(System.currentTimeMillis());
        try (Connection con = conexion.getDataSource().getConnection()) {
            Integer agendaId = null;
            try (PreparedStatement existe = con.prepareStatement(existeSql)) {
                existe.setInt(1, notaVentaId);
                try (ResultSet rs = existe.executeQuery()) {
                    if (rs.next()) {
                        agendaId = rs.getInt("id");
                    }
                }
            }

            if (agendaId != null) {
                try (PreparedStatement upd = con.prepareStatement(updateSql)) {
                    if (plantaId != null && plantaId > 0) {
                        upd.setInt(1, plantaId);
                    } else {
                        upd.setNull(1, java.sql.Types.INTEGER);
                    }
                    upd.setTimestamp(2, fechaObjetivo);
                    upd.setInt(3, notaVentaId);
                    return upd.executeUpdate() > 0;
                }
            }

            try (PreparedStatement ins = con.prepareStatement(insertSql)) {
                ins.setInt(1, notaVentaId);
                if (plantaId != null && plantaId > 0) {
                    ins.setInt(2, plantaId);
                } else {
                    ins.setNull(2, java.sql.Types.INTEGER);
                }
                ins.setTimestamp(3, fechaObjetivo);
                return ins.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error en asegurarRegistroVenta(fecha): " + e.getMessage());
            return false;
        }
    }

    public boolean actualizarEstadoPorNota(int notaVentaId, String estado) {
        String sql = "UPDATE agenda_pedidos SET estado = ? WHERE nota_venta_id = ?";
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, estado);
            ps.setInt(2, notaVentaId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error en actualizarEstadoPorNota: " + e.getMessage());
            return false;
        }
    }

    public List<Map<String, Object>> listarPorPlanta(int plantaId) {
        List<Map<String, Object>> out = new ArrayList<>();
        String sql = "SELECT a.id, a.nota_venta_id, a.planta_id, a.fecha_programada, a.estado, a.fecha_registro, "
                + "n.total, n.formula_id, n.volumen_m3, IFNULL(c.nombre, 'Cliente no encontrado') AS cliente_nombre, "
                + "IFNULL(rm.volumen_surtido_m3, 0) AS volumen_surtido_m3, "
                + "GREATEST(IFNULL(n.volumen_m3, 0) - IFNULL(rm.volumen_surtido_m3, 0), 0) AS volumen_faltante_m3 "
                + "FROM agenda_pedidos a "
                + "LEFT JOIN notas_ventas n ON n.id = a.nota_venta_id "
                + "LEFT JOIN clientes c ON c.id = n.cliente "
                + "LEFT JOIN (SELECT nota_venta_id, SUM(IFNULL(cantidad,0)) AS volumen_surtido_m3 "
                + "           FROM remisiones "
                + "           GROUP BY nota_venta_id) rm ON rm.nota_venta_id = a.nota_venta_id "
                + "WHERE (? <= 0 OR a.planta_id = ?) "
                + "ORDER BY a.fecha_programada DESC";

        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, plantaId);
            ps.setInt(2, plantaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("id", rs.getInt("id"));
                    row.put("notaVentaId", rs.getInt("nota_venta_id"));
                    row.put("plantaId", rs.getInt("planta_id"));
                    row.put("fechaProgramada", rs.getTimestamp("fecha_programada"));
                    row.put("estado", rs.getString("estado"));
                    row.put("fechaRegistro", rs.getTimestamp("fecha_registro"));
                    row.put("total", rs.getBigDecimal("total"));
                    row.put("formulaId", rs.getObject("formula_id"));
                    row.put("clienteNombre", rs.getString("cliente_nombre"));
                    row.put("volumenM3", rs.getBigDecimal("volumen_m3"));
                    row.put("volumenProgramadoM3", rs.getBigDecimal("volumen_m3"));
                    row.put("volumenSurtidoM3", rs.getBigDecimal("volumen_surtido_m3"));
                    row.put("volumenFaltanteM3", rs.getBigDecimal("volumen_faltante_m3"));
                    out.add(row);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error en listarPorPlanta cronograma: " + e.getMessage());
        }

        return out;
    }
}
