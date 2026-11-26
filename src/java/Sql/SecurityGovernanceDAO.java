package Sql;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SecurityGovernanceDAO {

    private final Conexion conexion = new Conexion();

    public boolean tienePermiso(int usuarioId, String rol, String modulo, String accion, Integer plantaId) {
        String sqlUser = "SELECT permitido FROM rbac_permisos_usuario WHERE usuario_id = ? AND modulo = ? AND accion = ? AND (planta_id IS NULL OR planta_id = ?) LIMIT 1";
        String sqlRol = "SELECT permitido FROM rbac_permisos_rol WHERE rol = ? AND modulo = ? AND accion = ? AND (planta_id IS NULL OR planta_id = ?) LIMIT 1";
        try (Connection con = conexion.getDataSource().getConnection()) {
            Boolean perUser = queryPermitido(con, sqlUser, usuarioId, modulo, accion, plantaId);
            if (perUser != null) return perUser.booleanValue();
            Boolean perRol = queryPermitido(con, sqlRol, rol, modulo, accion, plantaId);
            return perRol != null && perRol.booleanValue();
        } catch (SQLException e) {
            System.err.println("Error tienePermiso: " + e.getMessage());
            return false;
        }
    }

    public boolean intentarRegistrarIdempotencia(String scope, String idempotencyKey, Integer usuarioId, String payloadHash) {
        String sql = "INSERT INTO idempotencia_operaciones (scope, idempotency_key, usuario_id, payload_hash, estado) VALUES (?, ?, ?, ?, 'PROCESADA')";
        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, scope);
            ps.setString(2, idempotencyKey);
            if (usuarioId != null) ps.setInt(3, usuarioId); else ps.setNull(3, java.sql.Types.INTEGER);
            ps.setString(4, payloadHash);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean registrarAuditoriaDetalle(String modulo, String accion, String entidad, String entidadId,
                                             String beforePayload, String afterPayload, String requestId, String sessionId, String hashEvento) {
        String sql = "INSERT INTO auditoria_eventos_detalle (modulo, accion, entidad, entidad_id, before_payload, after_payload, request_id, session_id, hash_evento) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, modulo);
            ps.setString(2, accion);
            ps.setString(3, entidad);
            ps.setString(4, entidadId);
            ps.setString(5, beforePayload);
            ps.setString(6, afterPayload);
            ps.setString(7, requestId);
            ps.setString(8, sessionId);
            ps.setString(9, hashEvento);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error registrarAuditoriaDetalle: " + e.getMessage());
            return false;
        }
    }

    public List<Map<String, Object>> listarPermisosRol() {
        String sql = "SELECT id, rol, modulo, accion, planta_id, permitido, fecha_registro FROM rbac_permisos_rol ORDER BY rol, modulo, accion";
        return queryRows(sql);
    }

    public List<Map<String, Object>> listarPermisosUsuario() {
        String sql = "SELECT p.id, p.usuario_id, u.username, u.nombre, p.modulo, p.accion, p.planta_id, p.permitido, p.fecha_registro "
                + "FROM rbac_permisos_usuario p JOIN usuarios u ON u.id = p.usuario_id ORDER BY u.username, p.modulo, p.accion";
        return queryRows(sql);
    }

    public boolean guardarPermisoRol(String rol, String modulo, String accion, Integer plantaId, boolean permitido) {
        String sql = "INSERT INTO rbac_permisos_rol (rol, modulo, accion, planta_id, permitido) VALUES (?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE permitido = VALUES(permitido)";
        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, rol);
            ps.setString(2, modulo);
            ps.setString(3, accion);
            if (plantaId != null) ps.setInt(4, plantaId); else ps.setNull(4, java.sql.Types.INTEGER);
            ps.setInt(5, permitido ? 1 : 0);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error guardarPermisoRol: " + e.getMessage());
            return false;
        }
    }

    public boolean guardarPermisoUsuario(int usuarioId, String modulo, String accion, Integer plantaId, boolean permitido) {
        String sql = "INSERT INTO rbac_permisos_usuario (usuario_id, modulo, accion, planta_id, permitido) VALUES (?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE permitido = VALUES(permitido)";
        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            ps.setString(2, modulo);
            ps.setString(3, accion);
            if (plantaId != null) ps.setInt(4, plantaId); else ps.setNull(4, java.sql.Types.INTEGER);
            ps.setInt(5, permitido ? 1 : 0);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error guardarPermisoUsuario: " + e.getMessage());
            return false;
        }
    }

    public List<Map<String, Object>> listarUsuariosBasico() {
        return queryRows("SELECT id, username, nombre, rol, planta_id FROM usuarios ORDER BY username");
    }

    public List<Map<String, Object>> listarRoles() {
        return queryRows("SELECT DISTINCT UPPER(rol) AS rol FROM usuarios WHERE rol IS NOT NULL AND rol <> '' ORDER BY rol");
    }

    private Boolean queryPermitido(Connection con, String sql, Object p1, Object p2, Object p3, Object p4) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            bind(ps, 1, p1);
            bind(ps, 2, p2);
            bind(ps, 3, p3);
            bind(ps, 4, p4);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("permitido") == 1;
                }
            }
        }
        return null;
    }

    private void bind(PreparedStatement ps, int idx, Object v) throws SQLException {
        if (v == null) ps.setNull(idx, java.sql.Types.INTEGER);
        else if (v instanceof Integer) ps.setInt(idx, ((Integer) v).intValue());
        else ps.setString(idx, String.valueOf(v));
    }

    private List<Map<String, Object>> queryRows(String sql, Object... params) {
        List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                Object p = params[i];
                if (p == null) {
                    ps.setObject(i + 1, null);
                } else if (p instanceof Integer) {
                    ps.setInt(i + 1, ((Integer) p).intValue());
                } else {
                    ps.setString(i + 1, String.valueOf(p));
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
                int cols = rs.getMetaData().getColumnCount();
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<String, Object>();
                    for (int i = 1; i <= cols; i++) {
                        row.put(rs.getMetaData().getColumnLabel(i), rs.getObject(i));
                    }
                    out.add(row);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error queryRows SecurityGovernanceDAO: " + e.getMessage());
        }
        return out;
    }
}
