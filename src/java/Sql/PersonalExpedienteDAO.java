package Sql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PersonalExpedienteDAO {

    private final Conexion conexion = new Conexion();

    public PersonalExpedienteDAO() {
        asegurarTabla();
    }

    private void asegurarTabla() {
        String sql = "CREATE TABLE IF NOT EXISTS personal_documentos ("
                + "id INT AUTO_INCREMENT PRIMARY KEY,"
                + "personal_id INT NOT NULL,"
                + "planta_id INT NULL,"
                + "nombre_archivo VARCHAR(255) NOT NULL,"
                + "tipo_documento VARCHAR(120) NULL,"
                + "mime_type VARCHAR(120) NULL,"
                + "archivo LONGBLOB NOT NULL,"
                + "creado_por_usuario_id INT NULL,"
                + "fecha_registro TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                + "INDEX idx_pd_personal (personal_id),"
                + "INDEX idx_pd_planta (planta_id)"
                + ")";
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.execute();
        } catch (Exception ex) {
            System.err.println("No se pudo asegurar tabla personal_documentos: " + ex.getMessage());
        }
    }

    public boolean personalPertenecePlanta(int personalId, Integer plantaId) {
        String sql = "SELECT COUNT(*) ok FROM personal WHERE id = ? AND (? IS NULL OR ? <= 0 OR planta = ?)";
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, personalId);
            if (plantaId == null) {
                ps.setNull(2, Types.INTEGER);
                ps.setNull(3, Types.INTEGER);
                ps.setNull(4, Types.INTEGER);
            } else {
                ps.setInt(2, plantaId);
                ps.setInt(3, plantaId);
                ps.setInt(4, plantaId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("ok") > 0;
            }
        } catch (Exception ex) {
            System.err.println("Error personalPertenecePlanta: " + ex.getMessage());
        }
        return false;
    }

    public int contarDocumentosPorPersonal(int personalId, Integer plantaId) {
        String sql = "SELECT COUNT(*) total FROM personal_documentos WHERE personal_id = ? AND (? IS NULL OR ? <= 0 OR planta_id = ?)";
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, personalId);
            if (plantaId == null) {
                ps.setNull(2, Types.INTEGER);
                ps.setNull(3, Types.INTEGER);
                ps.setNull(4, Types.INTEGER);
            } else {
                ps.setInt(2, plantaId);
                ps.setInt(3, plantaId);
                ps.setInt(4, plantaId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("total");
            }
        } catch (Exception ex) {
            System.err.println("Error contarDocumentosPorPersonal: " + ex.getMessage());
        }
        return 0;
    }

    public List<Map<String, Object>> listarDocumentos(int personalId, Integer plantaId) {
        List<Map<String, Object>> out = new ArrayList<>();
        String sql = "SELECT id, personal_id, planta_id, nombre_archivo, tipo_documento, mime_type, creado_por_usuario_id, fecha_registro, OCTET_LENGTH(archivo) tam_bytes "
                + "FROM personal_documentos "
                + "WHERE personal_id = ? AND (? IS NULL OR ? <= 0 OR planta_id = ?) "
                + "ORDER BY fecha_registro DESC, id DESC";
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, personalId);
            if (plantaId == null) {
                ps.setNull(2, Types.INTEGER);
                ps.setNull(3, Types.INTEGER);
                ps.setNull(4, Types.INTEGER);
            } else {
                ps.setInt(2, plantaId);
                ps.setInt(3, plantaId);
                ps.setInt(4, plantaId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("id", rs.getInt("id"));
                    row.put("personalId", rs.getInt("personal_id"));
                    row.put("plantaId", rs.getObject("planta_id"));
                    row.put("nombreArchivo", rs.getString("nombre_archivo"));
                    row.put("tipoDocumento", rs.getString("tipo_documento"));
                    row.put("mimeType", rs.getString("mime_type"));
                    row.put("creadoPorUsuarioId", rs.getObject("creado_por_usuario_id"));
                    row.put("fechaRegistro", rs.getTimestamp("fecha_registro"));
                    row.put("tamBytes", rs.getLong("tam_bytes"));
                    out.add(row);
                }
            }
        } catch (Exception ex) {
            System.err.println("Error listarDocumentos: " + ex.getMessage());
        }
        return out;
    }

    public int insertarDocumento(int personalId, Integer plantaId, String nombreArchivo, String tipoDocumento,
                                 String mimeType, byte[] archivo, Integer usuarioId) throws Exception {
        String sql = "INSERT INTO personal_documentos (personal_id, planta_id, nombre_archivo, tipo_documento, mime_type, archivo, creado_por_usuario_id, fecha_registro) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, personalId);
            if (plantaId == null || plantaId <= 0) ps.setNull(2, Types.INTEGER); else ps.setInt(2, plantaId);
            ps.setString(3, nombreArchivo);
            ps.setString(4, tipoDocumento);
            ps.setString(5, mimeType);
            ps.setBytes(6, archivo);
            if (usuarioId == null || usuarioId <= 0) ps.setNull(7, Types.INTEGER); else ps.setInt(7, usuarioId);
            ps.setTimestamp(8, new Timestamp(System.currentTimeMillis()));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return 0;
    }

    public Map<String, Object> obtenerDocumentoParaDescarga(int documentoId, Integer plantaId) {
        String sql = "SELECT id, personal_id, planta_id, nombre_archivo, mime_type, archivo "
                + "FROM personal_documentos WHERE id = ? AND (? IS NULL OR ? <= 0 OR planta_id = ?)";
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, documentoId);
            if (plantaId == null) {
                ps.setNull(2, Types.INTEGER);
                ps.setNull(3, Types.INTEGER);
                ps.setNull(4, Types.INTEGER);
            } else {
                ps.setInt(2, plantaId);
                ps.setInt(3, plantaId);
                ps.setInt(4, plantaId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("id", rs.getInt("id"));
                    row.put("personalId", rs.getInt("personal_id"));
                    row.put("plantaId", rs.getObject("planta_id"));
                    row.put("nombreArchivo", rs.getString("nombre_archivo"));
                    row.put("mimeType", rs.getString("mime_type"));
                    row.put("archivo", rs.getBytes("archivo"));
                    return row;
                }
            }
        } catch (Exception ex) {
            System.err.println("Error obtenerDocumentoParaDescarga: " + ex.getMessage());
        }
        return null;
    }

    public int eliminarDocumento(int documentoId, Integer plantaId) throws Exception {
        String sql = "DELETE FROM personal_documentos WHERE id = ? AND (? IS NULL OR ? <= 0 OR planta_id = ?)";
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, documentoId);
            if (plantaId == null) {
                ps.setNull(2, Types.INTEGER);
                ps.setNull(3, Types.INTEGER);
                ps.setNull(4, Types.INTEGER);
            } else {
                ps.setInt(2, plantaId);
                ps.setInt(3, plantaId);
                ps.setInt(4, plantaId);
            }
            return ps.executeUpdate();
        }
    }
}
