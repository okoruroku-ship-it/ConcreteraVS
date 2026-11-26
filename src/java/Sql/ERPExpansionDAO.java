package Sql;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ERPExpansionDAO {

    private final Conexion conexion = new Conexion();

    public Map<String, Object> obtenerKpisOperativos(int plantaId) {
        Map<String, Object> out = new HashMap<String, Object>();
        String ventaReal = filtroVentaReal("n");

        out.put("ventasMes", scalarDecimal(
                "SELECT IFNULL(SUM(n.total),0) "
                + "FROM notas_ventas n "
                + "WHERE (? <= 0 OR n.planta_id = ?) "
                + "AND DATE_FORMAT(n.fecha, '%Y-%m') = DATE_FORMAT(CURDATE(), '%Y-%m') "
                + "AND " + ventaReal,
                plantaId, plantaId
        ));
        out.put("remisionesMes", scalarInt(
                "SELECT COUNT(*) "
                + "FROM remisiones r "
                + "INNER JOIN notas_ventas n ON n.id = r.nota_venta_id "
                + "WHERE (? <= 0 OR n.planta_id = ?) "
                + "AND DATE_FORMAT(r.fecha_entrega, '%Y-%m') = DATE_FORMAT(CURDATE(), '%Y-%m') "
                + "AND " + ventaReal,
                plantaId, plantaId
        ));
        out.put("kpiOTIF", calcularOTIF(plantaId));
        out.put("inventarioBajo", scalarInt(
                "SELECT COUNT(*) FROM inventario_agregados "
                + "WHERE (? <= 0 OR planta_id = ?) AND cantidad <= IFNULL(punto_reorden,0)",
                plantaId, plantaId
        ));
        out.put("mantenimientosPendientes", scalarInt(
                "SELECT COUNT(*) "
                + "FROM mantenimientos_preventivos mp "
                + "INNER JOIN unidades_moviles u ON u.id = mp.unidad_id "
                + "WHERE (? <= 0 OR u.planta = ?) "
                + "AND UPPER(IFNULL(mp.estatus,'')) NOT IN ('COMPLETADO','CERRADO','REALIZADO')",
                plantaId, plantaId
        ));
        out.put("cxCPendiente", scalarDecimal(
                "SELECT IFNULL(SUM(CASE WHEN saldo > 0 THEN saldo ELSE 0 END),0) "
                + "FROM ("
                + "  SELECT (n.total - IFNULL((SELECT SUM(p.monto) FROM pagos p WHERE p.nota_venta_id = n.id),0)) AS saldo "
                + "  FROM notas_ventas n "
                + "  WHERE (? <= 0 OR n.planta_id = ?) AND " + ventaReal
                + ") t",
                plantaId, plantaId
        ));
        out.put("timestamp", new java.util.Date());
        return out;
    }

    public Map<String, Object> predecirDemanda(int plantaId, int diasFuturo) {
        Map<String, Object> out = new HashMap<String, Object>();
        List<Map<String, Object>> historial = new ArrayList<Map<String, Object>>();
        List<BigDecimal> serie = new ArrayList<BigDecimal>();
        Map<LocalDate, BigDecimal> mapaHistorial = new LinkedHashMap<LocalDate, BigDecimal>();
        boolean usaVolumen = tablaTieneColumna("notas_ventas", "volumen_m3");
        String expresion = usaVolumen ? "IFNULL(n.volumen_m3,0)" : "1";
        String ventaReal = filtroVentaReal("n");
        String sql = "SELECT DATE(n.fecha) AS dia, IFNULL(SUM(" + expresion + "),0) AS total_dia "
                + "FROM notas_ventas n "
                + "WHERE (? <= 0 OR n.planta_id = ?) "
                + "AND n.fecha >= DATE_SUB(CURDATE(), INTERVAL 29 DAY) "
                + "AND " + ventaReal + " "
                + "GROUP BY DATE(n.fecha) ORDER BY dia";

        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, plantaId);
            ps.setInt(2, plantaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LocalDate dia = rs.getDate("dia").toLocalDate();
                    mapaHistorial.put(dia, safe(rs.getBigDecimal("total_dia")));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error en predecirDemanda: " + e.getMessage());
        }

        LocalDate inicio = LocalDate.now().minusDays(29);
        LocalDate hoy = LocalDate.now();
        for (LocalDate d = inicio; !d.isAfter(hoy); d = d.plusDays(1)) {
            BigDecimal valor = safe(mapaHistorial.get(d));
            serie.add(valor);
            Map<String, Object> row = new LinkedHashMap<String, Object>();
            row.put("fecha", d.toString());
            row.put("valor", valor);
            historial.add(row);
        }

        BigDecimal promedio = BigDecimal.ZERO;
        if (!serie.isEmpty()) {
            for (BigDecimal p : serie) {
                promedio = promedio.add(safe(p));
            }
            promedio = promedio.divide(new BigDecimal(serie.size()), 2, RoundingMode.HALF_UP);
        }

        List<Map<String, Object>> pronostico = new ArrayList<Map<String, Object>>();
        for (int i = 1; i <= Math.max(1, diasFuturo); i++) {
            Map<String, Object> d = new LinkedHashMap<String, Object>();
            d.put("fecha", hoy.plusDays(i).toString());
            d.put("valor", promedio);
            pronostico.add(d);
        }

        out.put("metodo", "promedio_movil_30d");
        out.put("baseDias", 30);
        out.put("metrica", usaVolumen ? "m3" : "notas");
        out.put("promedio", promedio);
        out.put("historial", historial);
        out.put("pronostico", pronostico);
        return out;
    }

    public List<Map<String, Object>> riesgoStock(int plantaId) {
        List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
        String sql = "SELECT id, material_tipo, nombre_especifico, cantidad, punto_reorden, unidad_medida, planta_id, "
                + "CASE WHEN cantidad <= IFNULL(punto_reorden,0) THEN 'ALTO' "
                + "WHEN cantidad <= IFNULL(punto_reorden,0) * 1.2 THEN 'MEDIO' ELSE 'BAJO' END AS riesgo "
                + "FROM inventario_agregados WHERE (? <= 0 OR planta_id = ?) ORDER BY riesgo DESC, cantidad ASC";
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, plantaId);
            ps.setInt(2, plantaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<String, Object>();
                    row.put("id", rs.getInt("id"));
                    row.put("materialTipo", rs.getString("material_tipo"));
                    row.put("nombreEspecifico", rs.getString("nombre_especifico"));
                    row.put("cantidad", rs.getBigDecimal("cantidad"));
                    row.put("puntoReorden", rs.getBigDecimal("punto_reorden"));
                    row.put("unidadMedida", rs.getString("unidad_medida"));
                    row.put("plantaId", rs.getInt("planta_id"));
                    row.put("riesgo", rs.getString("riesgo"));
                    out.add(row);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error en riesgoStock: " + e.getMessage());
        }
        return out;
    }

    public List<Map<String, Object>> prediccionFallasFlota(int plantaId) {
        List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
        String sql = "SELECT COALESCE(NULLIF(TRIM(u.tipo),''), 'Sin tipo') AS tipoCamion, "
                + "COUNT(DISTINCT u.id) AS unidades, "
                + "COUNT(DISTINCT mp.id) AS preventivos, "
                + "COUNT(DISTINCT r.id) AS refacciones, "
                + "IFNULL(AVG(r.costo_total),0) AS costo_promedio "
                + "FROM unidades_moviles u "
                + "LEFT JOIN mantenimientos_preventivos mp ON mp.unidad_id = u.id "
                + "AND UPPER(IFNULL(mp.estatus,'')) NOT IN ('COMPLETADO','CERRADO','REALIZADO') "
                + "LEFT JOIN refacciones_movimientos r ON r.unidad_id = u.id "
                + "AND r.fecha_movimiento >= DATE_SUB(CURDATE(), INTERVAL 12 MONTH) "
                + "WHERE (? <= 0 OR u.planta = ?) "
                + "GROUP BY COALESCE(NULLIF(TRIM(u.tipo),''), 'Sin tipo') "
                + "ORDER BY (COUNT(DISTINCT mp.id) + COUNT(DISTINCT r.id)) DESC, tipoCamion";

        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, plantaId);
            ps.setInt(2, plantaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int preventivos = rs.getInt("preventivos");
                    int refacciones = rs.getInt("refacciones");
                    int incidentes = preventivos + refacciones;
                    Map<String, Object> row = new HashMap<String, Object>();
                    row.put("tipoCamion", rs.getString("tipoCamion"));
                    row.put("unidades", rs.getInt("unidades"));
                    row.put("preventivosPendientes", preventivos);
                    row.put("movimientosRefacciones", refacciones);
                    row.put("incidentesHistoricos", incidentes);
                    row.put("costoPromedio", safe(rs.getBigDecimal("costo_promedio")));
                    row.put("riesgoFalla", incidentes >= 8 ? "ALTO" : (incidentes >= 4 ? "MEDIO" : "BAJO"));
                    out.add(row);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error en prediccionFallasFlota: " + e.getMessage());
        }
        return out;
    }

    private BigDecimal scalarDecimal(String sql, Object... params) {
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            bindParams(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    BigDecimal v = rs.getBigDecimal(1);
                    return v != null ? v : BigDecimal.ZERO;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error scalarDecimal: " + e.getMessage());
        }
        return BigDecimal.ZERO;
    }

    private int scalarInt(String sql, Object... params) {
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            bindParams(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error scalarInt: " + e.getMessage());
        }
        return 0;
    }

    private void bindParams(PreparedStatement ps, Object... params) throws SQLException {
        if (params == null) {
            return;
        }
        for (int i = 0; i < params.length; i++) {
            Object value = params[i];
            int idx = i + 1;
            if (value == null) {
                ps.setObject(idx, null);
            } else if (value instanceof Integer) {
                ps.setInt(idx, ((Integer) value).intValue());
            } else if (value instanceof BigDecimal) {
                ps.setBigDecimal(idx, (BigDecimal) value);
            } else {
                ps.setObject(idx, value);
            }
        }
    }

    private BigDecimal calcularOTIF(int plantaId) {
        String sql = "SELECT "
                + "SUM(CASE WHEN LOWER(IFNULL(n.estatus,'')) = 'suministrada' "
                + "OR LOWER(IFNULL(n.estado_venta,'')) LIKE '%surtid%' "
                + "OR LOWER(IFNULL(n.estado_venta,'')) LIKE '%facturad%' "
                + "THEN 1 ELSE 0 END) AS entregadas, "
                + "COUNT(*) AS total "
                + "FROM notas_ventas n "
                + "WHERE (? <= 0 OR n.planta_id = ?) "
                + "AND DATE_FORMAT(n.fecha, '%Y-%m') = DATE_FORMAT(CURDATE(), '%Y-%m') "
                + "AND " + filtroVentaReal("n");
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, plantaId);
            ps.setInt(2, plantaId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    BigDecimal entregadas = new BigDecimal(rs.getInt("entregadas"));
                    BigDecimal total = new BigDecimal(rs.getInt("total"));
                    if (total.compareTo(BigDecimal.ZERO) == 0) {
                        return BigDecimal.ZERO;
                    }
                    return entregadas.multiply(new BigDecimal("100")).divide(total, 2, RoundingMode.HALF_UP);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error calcularOTIF: " + e.getMessage());
        }
        return BigDecimal.ZERO;
    }

    private BigDecimal safe(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private boolean tablaTieneColumna(String tabla, String columna) {
        String sql = "SELECT COUNT(*) "
                + "FROM information_schema.columns "
                + "WHERE table_schema = DATABASE() AND table_name = ? AND column_name = ?";
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tabla);
            ps.setString(2, columna);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error tablaTieneColumna: " + e.getMessage());
        }
        return false;
    }

    private String filtroVentaReal(String alias) {
        String ref = (alias == null || alias.trim().isEmpty()) ? "" : alias.trim() + ".";
        return "LOWER(IFNULL(" + ref + "estatus,'')) NOT LIKE 'cotiz%' "
                + "AND LOWER(IFNULL(" + ref + "estatus,'')) NOT LIKE 'cancel%' "
                + "AND LOWER(IFNULL(" + ref + "estatus,'')) NOT LIKE 'rechaz%' "
                + "AND LOWER(IFNULL(" + ref + "estado_venta,'')) NOT LIKE '%pendiente para venta%' "
                + "AND LOWER(IFNULL(" + ref + "estado_venta,'')) NOT LIKE 'cotiz%' "
                + "AND LOWER(IFNULL(" + ref + "estado_venta,'')) NOT LIKE 'cancel%' "
                + "AND LOWER(IFNULL(" + ref + "estado_venta,'')) NOT LIKE 'rechaz%'";
    }
}
