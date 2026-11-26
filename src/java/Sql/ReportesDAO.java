package Sql;

import Modelos.Reporte;
import Sql.Conexion;
import java.sql.*;
import java.util.*;
import java.util.Date;

public class ReportesDAO {

    private final Conexion conexion;

    public ReportesDAO() {
        this.conexion = new Conexion();
    }

    // âœ… Obtener lista de tablas en la base de datos
    public List<String> obtenerTablas() {
        List<String> tablas = new ArrayList<>();
        String sql = "SHOW TABLES";

        try (Connection conn = conexion.getDataSource().getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql); ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                tablas.add(rs.getString(1));
            }

        } catch (SQLException ex) {
            System.err.println("Error al obtener tablas de la base de datos: " + ex.getMessage());
        }

        return tablas;
    }
    // Obtener datos genÃ©ricos de cualquier tabla vÃ¡lida sin filtros (puedes ampliar filtros despuÃ©s)

    public List<Map<String, Object>> obtenerDatosTabla(String tabla) {
        List<Map<String, Object>> lista = new ArrayList<>();

        // Validar tabla para evitar SQL Injection (usa las tablas vÃ¡lidas que ya tienes)
        if (!esTablaValida(tabla)) {
            System.err.println("Tabla no vÃ¡lida: " + tabla);
            return lista;
        }

        String sql = "SELECT * FROM " + tabla;

        try (Connection conn = conexion.getDataSource().getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql); ResultSet rs = pstmt.executeQuery()) {

            ResultSetMetaData md = rs.getMetaData();
            int columnas = md.getColumnCount();

            while (rs.next()) {
                Map<String, Object> fila = new LinkedHashMap<>();
                for (int i = 1; i <= columnas; i++) {
                    fila.put(md.getColumnLabel(i), rs.getObject(i));
                }
                lista.add(fila);
            }

        } catch (SQLException ex) {
            System.err.println("Error al obtener datos de la tabla: " + ex.getMessage());
        }

        return lista;
    }

    // Obtener datos filtrados por rango de fecha en tabla arbitraria (con validaciÃ³n)
    public List<Map<String, Object>> obtenerDatosPorFecha(String tabla, Timestamp fechaInicio, Timestamp fechaFin) {
        List<Map<String, Object>> lista = new ArrayList<>();

        // Validar tabla para evitar SQL Injection
        if (!esTablaValida(tabla)) {
            System.err.println("Tabla no vÃ¡lida: " + tabla);
            return lista;
        }

        String sql = "SELECT * FROM " + tabla + " WHERE fecha_registro BETWEEN ? AND ?";

        try (Connection conn = conexion.getDataSource().getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setTimestamp(1, fechaInicio);
            pstmt.setTimestamp(2, fechaFin);

            try (ResultSet rs = pstmt.executeQuery()) {
                ResultSetMetaData md = rs.getMetaData();
                int columnas = md.getColumnCount();

                while (rs.next()) {
                    Map<String, Object> fila = new HashMap<>();
                    for (int i = 1; i <= columnas; i++) {
                        fila.put(md.getColumnName(i), rs.getObject(i));
                    }
                    lista.add(fila);
                }
            }

        } catch (SQLException ex) {
            System.err.println("Error al obtener datos por fecha: " + ex.getMessage());
        }

        return lista;
    }

    // Obtener reportes filtrados por tipo, fechas y usuario
    public List<Reporte> obtenerReporteFiltrado(String tipo, Date fechaInicio, Date fechaFin, Integer idUsuario) {
        List<Reporte> reportes = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM reportes WHERE 1=1");
        List<Object> parametros = new ArrayList<>();

        if (tipo != null && !tipo.isEmpty()) {
            sql.append(" AND tipo = ?");
            parametros.add(tipo);
        }
        if (fechaInicio != null && fechaFin != null) {
            sql.append(" AND fecha_generacion BETWEEN ? AND ?");
            parametros.add(new Timestamp(fechaInicio.getTime()));
            parametros.add(new Timestamp(fechaFin.getTime()));
        }
        if (idUsuario != null) {
            sql.append(" AND id_usuario = ?");
            parametros.add(idUsuario);
        }

        sql.append(" ORDER BY fecha_generacion DESC");

        try (Connection conn = conexion.getDataSource().getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {

            for (int i = 0; i < parametros.size(); i++) {
                Object param = parametros.get(i);
                if (param instanceof String) {
                    pstmt.setString(i + 1, (String) param);
                } else if (param instanceof Timestamp) {
                    pstmt.setTimestamp(i + 1, (Timestamp) param);
                } else if (param instanceof Integer) {
                    pstmt.setInt(i + 1, (Integer) param);
                }
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Reporte reporte = new Reporte();
                    reporte.setId(rs.getInt("id"));
                    reporte.setTipo(rs.getString("tipo"));
                    reporte.setNombre(rs.getString("nombre"));
                    reporte.setFechaGeneracion(new Date(rs.getTimestamp("fecha_generacion").getTime()));
                    reporte.setParametros(rs.getString("parametros"));
                    reporte.setIdUsuario(rs.getInt("id_usuario"));

                    reportes.add(reporte);
                }
            }

        } catch (SQLException ex) {
            System.err.println("Error al obtener reportes filtrados: " + ex.getMessage());
        }

        return reportes;
    }

    // Guardar reporte generado
    public boolean guardarReporte(Reporte reporte) {
        String sql = "INSERT INTO reportes (tipo, nombre, fecha_generacion, parametros, id_usuario) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = conexion.getDataSource().getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, reporte.getTipo());
            pstmt.setString(2, reporte.getNombre());
            pstmt.setTimestamp(3, new Timestamp(reporte.getFechaGeneracion().getTime()));
            pstmt.setString(4, reporte.getParametros());
            pstmt.setInt(5, reporte.getIdUsuario());

            int rows = pstmt.executeUpdate();
            return rows > 0;

        } catch (SQLException ex) {
            System.err.println("Error al guardar reporte: " + ex.getMessage());
            return false;
        }
    }

    // Obtener reportes por tipo
    public List<Reporte> obtenerReportesPorTipo(String tipo) {
        List<Reporte> reportes = new ArrayList<>();
        String sql = "SELECT * FROM reportes WHERE tipo = ? ORDER BY fecha_generacion DESC";

        try (Connection conn = conexion.getDataSource().getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, tipo);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Reporte reporte = new Reporte();
                    reporte.setId(rs.getInt("id"));
                    reporte.setTipo(rs.getString("tipo"));
                    reporte.setNombre(rs.getString("nombre"));
                    reporte.setFechaGeneracion(new Date(rs.getTimestamp("fecha_generacion").getTime()));
                    reporte.setParametros(rs.getString("parametros"));
                    reporte.setIdUsuario(rs.getInt("id_usuario"));

                    reportes.add(reporte);
                }
            }

        } catch (SQLException ex) {
            System.err.println("Error al obtener reportes por tipo: " + ex.getMessage());
        }

        return reportes;
    }

    // Obtener reportes por usuario
    public List<Reporte> obtenerReportesPorUsuario(int idUsuario) {
        List<Reporte> reportes = new ArrayList<>();
        String sql = "SELECT * FROM reportes WHERE id_usuario = ? ORDER BY fecha_generacion DESC";

        try (Connection conn = conexion.getDataSource().getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, idUsuario);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Reporte reporte = new Reporte();
                    reporte.setId(rs.getInt("id"));
                    reporte.setTipo(rs.getString("tipo"));
                    reporte.setNombre(rs.getString("nombre"));
                    reporte.setFechaGeneracion(new Date(rs.getTimestamp("fecha_generacion").getTime()));
                    reporte.setParametros(rs.getString("parametros"));
                    reporte.setIdUsuario(rs.getInt("id_usuario"));

                    reportes.add(reporte);
                }
            }

        } catch (SQLException ex) {
            System.err.println("Error al obtener reportes por usuario: " + ex.getMessage());
        }

        return reportes;
    }

    // Generar reporte de producciÃ³n con filtros dinÃ¡micos
    public List<Map<String, Object>> generarReporteProduccion(List<Integer> concreteras, List<Integer> responsables,
            Date fechaInicio, Date fechaFin) {
        List<Map<String, Object>> resultados = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT c.nombre AS concretera, r.nombre AS responsable, "
                + "SUM(p.cantidad_diaria) AS total_diario, "
                + "SUM(p.cantidad_semanal) AS total_semanal, "
                + "SUM(p.cantidad_mensual) AS total_mensual "
                + "FROM produccion p "
                + "JOIN concreteras c ON p.id_concretera = c.id "
                + "JOIN responsables r ON p.id_responsable = r.id "
                + "WHERE 1=1"
        );

        // Filtros IN (concreteras y responsables)
        if (concreteras != null && !concreteras.isEmpty()) {
            sql.append(" AND p.id_concretera IN (").append(joinIds(concreteras)).append(")");
        }
        if (responsables != null && !responsables.isEmpty()) {
            sql.append(" AND p.id_responsable IN (").append(joinIds(responsables)).append(")");
        }
        if (fechaInicio != null && fechaFin != null) {
            sql.append(" AND p.fecha BETWEEN ? AND ?");
        }

        sql.append(" GROUP BY c.nombre, r.nombre");

        try (Connection conn = conexion.getDataSource().getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {

            int paramIndex = 1;
            if (fechaInicio != null && fechaFin != null) {
                pstmt.setDate(paramIndex++, new java.sql.Date(fechaInicio.getTime()));
                pstmt.setDate(paramIndex++, new java.sql.Date(fechaFin.getTime()));
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> fila = new HashMap<>();
                    fila.put("concretera", rs.getString("concretera"));
                    fila.put("responsable", rs.getString("responsable"));
                    fila.put("total_diario", rs.getDouble("total_diario"));
                    fila.put("total_semanal", rs.getDouble("total_semanal"));
                    fila.put("total_mensual", rs.getDouble("total_mensual"));

                    resultados.add(fila);
                }
            }

        } catch (SQLException ex) {
            System.err.println("Error al generar reporte de producciÃ³n: " + ex.getMessage());
        }

        return resultados;
    }
    private boolean esTablaValida(String tabla) {
        if (tabla == null) {
            return false;
        }
        String t = tabla.trim();
        if (t.isEmpty()) {
            return false;
        }
        if (!t.matches("^[A-Za-z0-9_]+$")) {
            return false;
        }
        String sql = "SHOW TABLES LIKE ?";
        try (Connection conn = conexion.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, t);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException ex) {
            System.err.println("Error validando tabla: " + ex.getMessage());
            return false;
        }
    }

    // MÃ©todo auxiliar para convertir lista de IDs a string separados por comas (para IN)
    private String joinIds(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (Integer id : ids) {
            if (sb.length() > 0) {
                sb.append(",");
            }
            sb.append(id);
        }
        return sb.toString();
    }
}

