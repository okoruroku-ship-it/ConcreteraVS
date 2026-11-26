package Sql;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PrecioFormulaConfigDAO {

    private final Conexion conexion;

    public static class EvidenciaPdf {
        public final String seccion;
        public final String conceptoClave;
        public final String conceptoNombre;
        public final String fuenteReciboNomina;
        public final String nombreArchivo;
        public final String mimeType;
        public final byte[] archivoPdf;
        public final Integer tamanoBytes;

        public EvidenciaPdf(String seccion,
                            String conceptoClave,
                            String conceptoNombre,
                            String fuenteReciboNomina,
                            String nombreArchivo,
                            String mimeType,
                            byte[] archivoPdf,
                            Integer tamanoBytes) {
            this.seccion = seccion;
            this.conceptoClave = conceptoClave;
            this.conceptoNombre = conceptoNombre;
            this.fuenteReciboNomina = fuenteReciboNomina;
            this.nombreArchivo = nombreArchivo;
            this.mimeType = mimeType;
            this.archivoPdf = archivoPdf;
            this.tamanoBytes = tamanoBytes;
        }
    }

    public PrecioFormulaConfigDAO() {
        this.conexion = new Conexion();
    }

    public boolean tablaExiste() {
        String sql = "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES "
                + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'precios_formula_config'";
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException ex) {
            System.err.println("[WARN PrecioFormulaConfigDAO.tablaExiste] " + ex.getMessage());
        }
        return false;
    }

    public boolean historialCapturaDisponible() {
        if (!tablaExiste()) {
            return false;
        }
        String sql = "SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS "
                + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'precios_formula_config' "
                + "AND COLUMN_NAME IN ("
                + "'volumen_operacion_base_m3',"
                + "'total_gastos_operacion_mensuales',"
                + "'detalle_operacion_json',"
                + "'volumen_flete_entregado_m3',"
                + "'total_gastos_flete_mensuales',"
                + "'detalle_flete_json',"
                + "'detalle_margenes_json')";
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1) >= 7;
            }
        } catch (SQLException ex) {
            System.err.println("[WARN PrecioFormulaConfigDAO.historialCapturaDisponible] " + ex.getMessage());
        }
        return false;
    }

    public boolean evidenciaPdfDisponible() {
        if (!tablaExiste()) {
            return false;
        }
        String sqlTable = "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES "
                + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'precios_formula_config_evidencia_pdf'";
        String sqlCols = "SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS "
                + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'precios_formula_config_evidencia_pdf' "
                + "AND COLUMN_NAME IN ("
                + "'configuracion_id',"
                + "'tipo_seccion',"
                + "'concepto_clave',"
                + "'concepto_nombre',"
                + "'fuente_recibo_nomina',"
                + "'nombre_archivo',"
                + "'mime_type',"
                + "'archivo_pdf')";
        try (Connection con = conexion.getDataSource().getConnection()) {
            int tabla = 0;
            int columnas = 0;
            try (PreparedStatement ps = con.prepareStatement(sqlTable);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    tabla = rs.getInt(1);
                }
            }
            if (tabla <= 0) {
                return false;
            }
            try (PreparedStatement ps = con.prepareStatement(sqlCols);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    columnas = rs.getInt(1);
                }
            }
            return columnas >= 8;
        } catch (SQLException ex) {
            System.err.println("[WARN PrecioFormulaConfigDAO.evidenciaPdfDisponible] " + ex.getMessage());
            return false;
        }
    }

    public Map<String, Object> obtenerDefaults() {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", null);
        row.put("plantaId", null);
        row.put("plantaNombre", "");
        row.put("cementera", "CRUZ AZUL");
        row.put("costoOperacionM3", new BigDecimal("142.25"));
        row.put("costoFleteM3", new BigDecimal("144.00"));
        row.put("margenPiso", new BigDecimal("0.12"));
        row.put("margenComercial", new BigDecimal("0.18"));
        row.put("margenLista", new BigDecimal("0.22"));
        row.put("volumenOperacionBaseM3", null);
        row.put("totalGastosOperacionMensuales", null);
        row.put("detalleOperacion", "");
        row.put("volumenFleteEntregadoM3", null);
        row.put("totalGastosFleteMensuales", null);
        row.put("detalleFlete", "");
        row.put("detalleMargenes", "");
        row.put("observaciones", "");
        row.put("vigenciaDesde", null);
        row.put("vigenciaHasta", null);
        row.put("estado", "DEFAULT");
        row.put("capturadoPor", null);
        row.put("aprobadoPor", null);
        row.put("comentarioRevision", "");
        row.put("fechaCaptura", null);
        row.put("fechaAprobacion", null);
        return row;
    }

    public Map<String, Object> obtenerConfiguracionActiva(Integer plantaId) {
        if (!tablaExiste()) {
            return obtenerDefaults();
        }

        Map<String, Object> row = null;
        if (plantaId != null && plantaId.intValue() > 0) {
            row = buscarAprobadaPorPlanta(plantaId);
            if (row == null) {
                row = buscarAprobadaGlobal();
            }
        } else {
            row = buscarAprobadaGlobal();
            if (row == null) {
                row = buscarAprobadaCualquiera();
            }
        }
        return row != null ? row : obtenerDefaults();
    }

    public List<Map<String, Object>> listarPendientes(Integer plantaId) {
        if (!tablaExiste()) {
            return new ArrayList<>();
        }
        StringBuilder sql = new StringBuilder(baseSelect())
                .append(" WHERE cfg.estado = 'PENDIENTE'");
        List<Object> params = new ArrayList<>();
        if (plantaId != null && plantaId.intValue() > 0) {
            sql.append(" AND cfg.planta_id = ?");
            params.add(plantaId);
        }
        sql.append(" ORDER BY cfg.fecha_captura DESC, cfg.id DESC");
        return queryRows(sql.toString(), params);
    }

    public List<Map<String, Object>> listarAprobadasResumen(Integer plantaId) {
        if (!tablaExiste()) {
            return new ArrayList<>();
        }
        StringBuilder sql = new StringBuilder(baseSelect())
                .append(" WHERE cfg.estado = 'APROBADO'");
        List<Object> params = new ArrayList<>();
        if (plantaId != null && plantaId.intValue() > 0) {
            sql.append(" AND cfg.planta_id = ?");
            params.add(plantaId);
        }
        sql.append(" ORDER BY IFNULL(cfg.planta_id, 0) ASC, cfg.fecha_aprobacion DESC, cfg.id DESC");

        List<Map<String, Object>> rows = queryRows(sql.toString(), params);
        Map<String, Map<String, Object>> unicos = new LinkedHashMap<>();
        for (Map<String, Object> row : rows) {
            Object planta = row.get("plantaId");
            String key = planta == null ? "GLOBAL" : String.valueOf(planta);
            if (!unicos.containsKey(key)) {
                unicos.put(key, row);
            }
        }
        return new ArrayList<>(unicos.values());
    }

    public List<Map<String, Object>> listarHistorial(Integer plantaId) {
        if (!tablaExiste()) {
            return new ArrayList<>();
        }
        StringBuilder sql = new StringBuilder(baseSelect()).append(" WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (plantaId != null && plantaId.intValue() > 0) {
            sql.append(" AND cfg.planta_id = ?");
            params.add(plantaId);
        }
        sql.append(" ORDER BY cfg.fecha_captura DESC, cfg.id DESC");
        return queryRows(sql.toString(), params);
    }

    public List<Map<String, Object>> listarEvidencias(int configuracionId) {
        List<Map<String, Object>> rows = new ArrayList<>();
        if (!evidenciaPdfDisponible()) {
            return rows;
        }
        String sql = "SELECT id, configuracion_id, tipo_seccion, concepto_clave, concepto_nombre, "
                + "fuente_recibo_nomina, nombre_archivo, mime_type, tamano_bytes, capturado_por, fecha_captura "
                + "FROM precios_formula_config_evidencia_pdf "
                + "WHERE configuracion_id = ? "
                + "ORDER BY tipo_seccion ASC, concepto_clave ASC, id ASC";
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, configuracionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("id", rs.getInt("id"));
                    row.put("configuracionId", rs.getInt("configuracion_id"));
                    row.put("tipoSeccion", rs.getString("tipo_seccion"));
                    row.put("conceptoClave", rs.getString("concepto_clave"));
                    row.put("conceptoNombre", rs.getString("concepto_nombre"));
                    row.put("fuenteReciboNomina", rs.getString("fuente_recibo_nomina"));
                    row.put("nombreArchivo", rs.getString("nombre_archivo"));
                    row.put("mimeType", rs.getString("mime_type"));
                    row.put("tamanoBytes", valueInteger(rs, "tamano_bytes"));
                    row.put("capturadoPor", valueInteger(rs, "capturado_por"));
                    row.put("fechaCaptura", rs.getTimestamp("fecha_captura"));
                    rows.add(row);
                }
            }
        } catch (SQLException ex) {
            System.err.println("[WARN PrecioFormulaConfigDAO.listarEvidencias] " + ex.getMessage());
        }
        return rows;
    }

    public Map<String, Object> obtenerEvidenciaPdf(int configuracionId, int evidenciaId) {
        if (!evidenciaPdfDisponible()) {
            return null;
        }
        String sql = "SELECT id, configuracion_id, tipo_seccion, concepto_clave, concepto_nombre, "
                + "fuente_recibo_nomina, nombre_archivo, mime_type, archivo_pdf, tamano_bytes, capturado_por, fecha_captura "
                + "FROM precios_formula_config_evidencia_pdf "
                + "WHERE configuracion_id = ? AND id = ? "
                + "LIMIT 1";
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, configuracionId);
            ps.setInt(2, evidenciaId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("id", rs.getInt("id"));
                row.put("configuracionId", rs.getInt("configuracion_id"));
                row.put("tipoSeccion", rs.getString("tipo_seccion"));
                row.put("conceptoClave", rs.getString("concepto_clave"));
                row.put("conceptoNombre", rs.getString("concepto_nombre"));
                row.put("fuenteReciboNomina", rs.getString("fuente_recibo_nomina"));
                row.put("nombreArchivo", rs.getString("nombre_archivo"));
                row.put("mimeType", rs.getString("mime_type"));
                row.put("archivoPdf", rs.getBytes("archivo_pdf"));
                row.put("tamanoBytes", valueInteger(rs, "tamano_bytes"));
                row.put("capturadoPor", valueInteger(rs, "capturado_por"));
                row.put("fechaCaptura", rs.getTimestamp("fecha_captura"));
                return row;
            }
        } catch (SQLException ex) {
            System.err.println("[WARN PrecioFormulaConfigDAO.obtenerEvidenciaPdf] " + ex.getMessage());
            return null;
        }
    }

    public Map<String, Object> crearPendiente(Integer plantaId,
                                              BigDecimal costoOperacionM3,
                                              BigDecimal costoFleteM3,
                                              BigDecimal margenPiso,
                                              BigDecimal margenComercial,
                                              BigDecimal margenLista,
                                              BigDecimal volumenOperacionBaseM3,
                                              BigDecimal totalGastosOperacionMensuales,
                                              String detalleOperacionJson,
                                              BigDecimal volumenFleteEntregadoM3,
                                              BigDecimal totalGastosFleteMensuales,
                                              String detalleFleteJson,
                                              String detalleMargenesJson,
                                              String observaciones,
                                              Date vigenciaDesde,
                                              Date vigenciaHasta,
                                              Integer capturadoPor,
                                              List<EvidenciaPdf> evidenciasPdf) throws SQLException {
        if (!tablaExiste()) {
            return null;
        }
        boolean historialDisponible = historialCapturaDisponible();
        String sql;
        if (historialDisponible) {
            sql = "INSERT INTO precios_formula_config (planta_id, cementera, costo_operacion_m3, costo_flete_m3, "
                    + "margen_piso, margen_comercial, margen_lista, volumen_operacion_base_m3, total_gastos_operacion_mensuales, "
                    + "detalle_operacion_json, volumen_flete_entregado_m3, total_gastos_flete_mensuales, detalle_flete_json, "
                    + "detalle_margenes_json, observaciones, vigencia_desde, vigencia_hasta, estado, capturado_por) "
                    + "VALUES (?, 'CRUZ AZUL', ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'PENDIENTE', ?)";
        } else {
            sql = "INSERT INTO precios_formula_config (planta_id, cementera, costo_operacion_m3, costo_flete_m3, "
                    + "margen_piso, margen_comercial, margen_lista, observaciones, vigencia_desde, vigencia_hasta, estado, capturado_por) "
                    + "VALUES (?, 'CRUZ AZUL', ?, ?, ?, ?, ?, ?, ?, ?, 'PENDIENTE', ?)";
        }

        boolean evidenciaDisponible = evidenciaPdfDisponible();
        if (evidenciasPdf != null && !evidenciasPdf.isEmpty() && !evidenciaDisponible) {
            throw new SQLException("Falta aplicar la migracion de evidencia PDF para guardar soportes.");
        }

        Integer newId = null;
        try (Connection con = conexion.getDataSource().getConnection()) {
            con.setAutoCommit(false);
            try {
                try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    int idx = 1;
                    if (plantaId != null && plantaId.intValue() > 0) {
                        ps.setInt(idx++, plantaId.intValue());
                    } else {
                        ps.setNull(idx++, java.sql.Types.INTEGER);
                    }
                    ps.setBigDecimal(idx++, nz(costoOperacionM3, "142.25"));
                    ps.setBigDecimal(idx++, nz(costoFleteM3, "144.00"));
                    ps.setBigDecimal(idx++, nz(margenPiso, "0.12"));
                    ps.setBigDecimal(idx++, nz(margenComercial, "0.18"));
                    ps.setBigDecimal(idx++, nz(margenLista, "0.22"));
                    if (historialDisponible) {
                        setBigDecimalNullable(ps, idx++, volumenOperacionBaseM3);
                        setBigDecimalNullable(ps, idx++, totalGastosOperacionMensuales);
                        ps.setString(idx++, cleanJson(detalleOperacionJson));
                        setBigDecimalNullable(ps, idx++, volumenFleteEntregadoM3);
                        setBigDecimalNullable(ps, idx++, totalGastosFleteMensuales);
                        ps.setString(idx++, cleanJson(detalleFleteJson));
                        ps.setString(idx++, cleanJson(detalleMargenesJson));
                    }
                    ps.setString(idx++, observaciones == null ? "" : observaciones.trim());
                    if (vigenciaDesde != null) {
                        ps.setDate(idx++, vigenciaDesde);
                    } else {
                        ps.setNull(idx++, java.sql.Types.DATE);
                    }
                    if (vigenciaHasta != null) {
                        ps.setDate(idx++, vigenciaHasta);
                    } else {
                        ps.setNull(idx++, java.sql.Types.DATE);
                    }
                    if (capturadoPor != null && capturadoPor.intValue() > 0) {
                        ps.setInt(idx, capturadoPor.intValue());
                    } else {
                        ps.setNull(idx, java.sql.Types.INTEGER);
                    }
                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) {
                            newId = rs.getInt(1);
                        }
                    }
                }

                if (newId != null && evidenciaDisponible && evidenciasPdf != null && !evidenciasPdf.isEmpty()) {
                    insertarEvidenciasPdf(con, newId.intValue(), capturadoPor, evidenciasPdf);
                }
                con.commit();
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
        return newId != null ? obtenerPorId(newId.intValue()) : null;
    }

    public boolean aprobar(int id, Integer aprobadoPor, String comentario) throws SQLException {
        return actualizarEstadoConRevision(id, "APROBADO", aprobadoPor, comentario);
    }

    public boolean rechazar(int id, Integer aprobadoPor, String comentario) throws SQLException {
        return actualizarEstadoSimple(id, "RECHAZADO", aprobadoPor, comentario);
    }

    public Map<String, Object> obtenerPorId(int id) {
        if (!tablaExiste()) {
            return null;
        }
        String sql = baseSelect() + " WHERE cfg.id = ?";
        List<Object> params = new ArrayList<>();
        params.add(id);
        List<Map<String, Object>> rows = queryRows(sql, params);
        return rows.isEmpty() ? null : rows.get(0);
    }

    private boolean actualizarEstadoConRevision(int id, String nuevoEstado, Integer aprobadoPor, String comentario) throws SQLException {
        if (!tablaExiste()) {
            return false;
        }
        Integer plantaId = null;
        String sqlLookup = "SELECT planta_id FROM precios_formula_config WHERE id = ?";
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sqlLookup)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int planta = rs.getInt("planta_id");
                    plantaId = rs.wasNull() ? null : Integer.valueOf(planta);
                } else {
                    return false;
                }
            }
        }

        try (Connection con = conexion.getDataSource().getConnection()) {
            con.setAutoCommit(false);
            try {
                if ("APROBADO".equalsIgnoreCase(nuevoEstado)) {
                    String sqlReplace;
                    if (plantaId != null && plantaId.intValue() > 0) {
                        sqlReplace = "UPDATE precios_formula_config SET estado = 'REEMPLAZADA' "
                                + "WHERE estado = 'APROBADO' AND planta_id = ?";
                    } else {
                        sqlReplace = "UPDATE precios_formula_config SET estado = 'REEMPLAZADA' "
                                + "WHERE estado = 'APROBADO' AND planta_id IS NULL";
                    }
                    try (PreparedStatement ps = con.prepareStatement(sqlReplace)) {
                        if (plantaId != null && plantaId.intValue() > 0) {
                            ps.setInt(1, plantaId.intValue());
                        }
                        ps.executeUpdate();
                    }
                }

                String sqlUpdate = "UPDATE precios_formula_config SET estado = ?, aprobado_por = ?, "
                        + "fecha_aprobacion = CURRENT_TIMESTAMP, comentario_revision = ? WHERE id = ?";
                try (PreparedStatement ps = con.prepareStatement(sqlUpdate)) {
                    ps.setString(1, nuevoEstado);
                    if (aprobadoPor != null && aprobadoPor.intValue() > 0) {
                        ps.setInt(2, aprobadoPor.intValue());
                    } else {
                        ps.setNull(2, java.sql.Types.INTEGER);
                    }
                    ps.setString(3, comentario == null ? "" : comentario.trim());
                    ps.setInt(4, id);
                    int updated = ps.executeUpdate();
                    if (updated <= 0) {
                        con.rollback();
                        return false;
                    }
                }

                con.commit();
                return true;
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    private boolean actualizarEstadoSimple(int id, String nuevoEstado, Integer aprobadoPor, String comentario) throws SQLException {
        if (!tablaExiste()) {
            return false;
        }
        String sql = "UPDATE precios_formula_config SET estado = ?, aprobado_por = ?, "
                + "fecha_aprobacion = CURRENT_TIMESTAMP, comentario_revision = ? WHERE id = ?";
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado);
            if (aprobadoPor != null && aprobadoPor.intValue() > 0) {
                ps.setInt(2, aprobadoPor.intValue());
            } else {
                ps.setNull(2, java.sql.Types.INTEGER);
            }
            ps.setString(3, comentario == null ? "" : comentario.trim());
            ps.setInt(4, id);
            return ps.executeUpdate() > 0;
        }
    }

    private Map<String, Object> buscarAprobadaPorPlanta(Integer plantaId) {
        String sql = baseSelect()
                + " WHERE cfg.estado = 'APROBADO' AND cfg.planta_id = ? "
                + "ORDER BY cfg.fecha_aprobacion DESC, cfg.id DESC LIMIT 1";
        List<Object> params = new ArrayList<>();
        params.add(plantaId);
        List<Map<String, Object>> rows = queryRows(sql, params);
        return rows.isEmpty() ? null : rows.get(0);
    }

    private Map<String, Object> buscarAprobadaGlobal() {
        String sql = baseSelect()
                + " WHERE cfg.estado = 'APROBADO' AND cfg.planta_id IS NULL "
                + "ORDER BY cfg.fecha_aprobacion DESC, cfg.id DESC LIMIT 1";
        List<Map<String, Object>> rows = queryRows(sql, new ArrayList<>());
        return rows.isEmpty() ? null : rows.get(0);
    }

    private Map<String, Object> buscarAprobadaCualquiera() {
        String sql = baseSelect()
                + " WHERE cfg.estado = 'APROBADO' "
                + "ORDER BY cfg.fecha_aprobacion DESC, cfg.id DESC LIMIT 1";
        List<Map<String, Object>> rows = queryRows(sql, new ArrayList<>());
        return rows.isEmpty() ? null : rows.get(0);
    }

    private String baseSelect() {
        boolean historialDisponible = historialCapturaDisponible();
        return "SELECT cfg.id, cfg.planta_id, IFNULL(c.nombre, '') AS planta_nombre, cfg.cementera, "
                + "cfg.costo_operacion_m3, cfg.costo_flete_m3, cfg.margen_piso, cfg.margen_comercial, cfg.margen_lista, "
                + (historialDisponible
                ? "cfg.volumen_operacion_base_m3, cfg.total_gastos_operacion_mensuales, IFNULL(cfg.detalle_operacion_json, '') AS detalle_operacion_json, "
                + "cfg.volumen_flete_entregado_m3, cfg.total_gastos_flete_mensuales, IFNULL(cfg.detalle_flete_json, '') AS detalle_flete_json, "
                + "IFNULL(cfg.detalle_margenes_json, '') AS detalle_margenes_json, "
                : "NULL AS volumen_operacion_base_m3, NULL AS total_gastos_operacion_mensuales, '' AS detalle_operacion_json, "
                + "NULL AS volumen_flete_entregado_m3, NULL AS total_gastos_flete_mensuales, '' AS detalle_flete_json, "
                + "'' AS detalle_margenes_json, ")
                + "IFNULL(cfg.observaciones, '') AS observaciones, cfg.vigencia_desde, cfg.vigencia_hasta, cfg.estado, "
                + "cfg.capturado_por, cfg.aprobado_por, IFNULL(cfg.comentario_revision, '') AS comentario_revision, "
                + "cfg.fecha_captura, cfg.fecha_aprobacion "
                + "FROM precios_formula_config cfg "
                + "LEFT JOIN concreteras c ON c.id = cfg.planta_id";
    }

    private List<Map<String, Object>> queryRows(String sql, List<Object> params) {
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) {
                Object p = params.get(i);
                if (p == null) {
                    ps.setNull(i + 1, java.sql.Types.INTEGER);
                } else if (p instanceof Integer) {
                    ps.setInt(i + 1, ((Integer) p).intValue());
                } else {
                    ps.setObject(i + 1, p);
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(mapRow(rs));
                }
            }
        } catch (SQLException ex) {
            System.err.println("[WARN PrecioFormulaConfigDAO.queryRows] " + ex.getMessage());
        }
        return rows;
    }

    private Map<String, Object> mapRow(ResultSet rs) throws SQLException {
        Map<String, Object> row = new LinkedHashMap<>();
        int planta = rs.getInt("planta_id");
        Integer plantaId = rs.wasNull() ? null : Integer.valueOf(planta);
        row.put("id", rs.getInt("id"));
        row.put("plantaId", plantaId);
        row.put("plantaNombre", rs.getString("planta_nombre"));
        row.put("cementera", rs.getString("cementera"));
        row.put("costoOperacionM3", rs.getBigDecimal("costo_operacion_m3"));
        row.put("costoFleteM3", rs.getBigDecimal("costo_flete_m3"));
        row.put("margenPiso", rs.getBigDecimal("margen_piso"));
        row.put("margenComercial", rs.getBigDecimal("margen_comercial"));
        row.put("margenLista", rs.getBigDecimal("margen_lista"));
        row.put("volumenOperacionBaseM3", rs.getBigDecimal("volumen_operacion_base_m3"));
        row.put("totalGastosOperacionMensuales", rs.getBigDecimal("total_gastos_operacion_mensuales"));
        row.put("detalleOperacion", rs.getString("detalle_operacion_json"));
        row.put("volumenFleteEntregadoM3", rs.getBigDecimal("volumen_flete_entregado_m3"));
        row.put("totalGastosFleteMensuales", rs.getBigDecimal("total_gastos_flete_mensuales"));
        row.put("detalleFlete", rs.getString("detalle_flete_json"));
        row.put("detalleMargenes", rs.getString("detalle_margenes_json"));
        row.put("observaciones", rs.getString("observaciones"));
        row.put("vigenciaDesde", rs.getDate("vigencia_desde"));
        row.put("vigenciaHasta", rs.getDate("vigencia_hasta"));
        row.put("estado", rs.getString("estado"));
        row.put("capturadoPor", valueInteger(rs, "capturado_por"));
        row.put("aprobadoPor", valueInteger(rs, "aprobado_por"));
        row.put("comentarioRevision", rs.getString("comentario_revision"));
        row.put("fechaCaptura", rs.getTimestamp("fecha_captura"));
        row.put("fechaAprobacion", rs.getTimestamp("fecha_aprobacion"));
        return row;
    }

    private void insertarEvidenciasPdf(Connection con,
                                       int configuracionId,
                                       Integer capturadoPor,
                                       List<EvidenciaPdf> evidencias) throws SQLException {
        if (evidencias == null || evidencias.isEmpty()) {
            return;
        }
        String sql = "INSERT INTO precios_formula_config_evidencia_pdf ("
                + "configuracion_id, tipo_seccion, concepto_clave, concepto_nombre, "
                + "fuente_recibo_nomina, nombre_archivo, mime_type, archivo_pdf, tamano_bytes, capturado_por"
                + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (EvidenciaPdf ev : evidencias) {
                if (ev == null || ev.archivoPdf == null || ev.archivoPdf.length <= 0) {
                    continue;
                }
                int idx = 1;
                ps.setInt(idx++, configuracionId);
                ps.setString(idx++, safeTxt(ev.seccion, 24));
                ps.setString(idx++, safeTxt(ev.conceptoClave, 120));
                ps.setString(idx++, safeTxt(ev.conceptoNombre, 255));
                ps.setString(idx++, safeTxt(ev.fuenteReciboNomina, 255));
                ps.setString(idx++, safeTxt(ev.nombreArchivo, 255));
                ps.setString(idx++, safeTxt(ev.mimeType, 120));
                ps.setBytes(idx++, ev.archivoPdf);
                if (ev.tamanoBytes != null && ev.tamanoBytes.intValue() > 0) {
                    ps.setInt(idx++, ev.tamanoBytes.intValue());
                } else {
                    ps.setInt(idx++, ev.archivoPdf.length);
                }
                if (capturadoPor != null && capturadoPor.intValue() > 0) {
                    ps.setInt(idx, capturadoPor.intValue());
                } else {
                    ps.setNull(idx, java.sql.Types.INTEGER);
                }
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private Integer valueInteger(ResultSet rs, String col) throws SQLException {
        int val = rs.getInt(col);
        return rs.wasNull() ? null : Integer.valueOf(val);
    }

    private BigDecimal nz(BigDecimal value, String def) {
        return value != null ? value : new BigDecimal(def);
    }

    private void setBigDecimalNullable(PreparedStatement ps, int index, BigDecimal value) throws SQLException {
        if (value != null) {
            ps.setBigDecimal(index, value);
        } else {
            ps.setNull(index, java.sql.Types.DECIMAL);
        }
    }

    private String cleanJson(String raw) {
        if (raw == null) {
            return "";
        }
        String txt = raw.trim();
        return txt.isEmpty() ? "" : txt;
    }

    private String safeTxt(String value, int maxLen) {
        String txt = value == null ? "" : value.trim();
        if (txt.length() > maxLen) {
            return txt.substring(0, maxLen);
        }
        return txt;
    }
}
