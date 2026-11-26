package Sql;

import Modelos.Personal;
import Sql.Conexion;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PersonalDAO {

    Conexion conexion = new Conexion();

    /**
     * Listar todo el personal
     */
    public List<Personal> listar() {
        List<Personal> lista = new ArrayList<>();
        String sql = "SELECT * FROM personal ORDER BY nombre_completo ASC";

        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearPersonal(rs));
            }

        } catch (SQLException e) {
            System.err.println("Error en listar PersonalDAO: " + e.getMessage());
            e.printStackTrace();
        }
        return lista;
    }

    /**
     * Listar personal filtrado por planta
     */
    public List<Personal> listarPorPlanta(String planta) {
        List<Personal> lista = new ArrayList<>();
        String sql = "SELECT * FROM personal WHERE planta = ? OR CAST(planta AS CHAR) = ? ORDER BY nombre_completo ASC";

        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, planta);
            ps.setString(2, planta);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearPersonal(rs));
                }
            }

        } catch (SQLException e) {
            System.err.println("Error en listarPorPlanta PersonalDAO: " + e.getMessage());
            e.printStackTrace();
        }
        return lista;
    }

    public List<Personal> obtenerPorPlanta(int plantaId) {
        List<Personal> lista = new ArrayList<>();
        String sql = "SELECT * FROM personal WHERE planta = ? OR CAST(planta AS CHAR) = ? ORDER BY nombre_completo ASC";

        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, plantaId);
            ps.setString(2, String.valueOf(plantaId));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearPersonal(rs));
                }
            }

        } catch (SQLException e) {
            System.err.println("Error en obtenerPorPlanta(int) PersonalDAO: " + e.getMessage());
            e.printStackTrace();
        }
        return lista;
    }

    /**
     * Listar personal filtrado por ID de planta (nuevo método)
     */
public List<Personal> listarPorPlantaDelGerente(int gerenteId) {
    List<Personal> lista = new ArrayList<>();
    String sql = "SELECT p.* " +
                 "FROM personal p " +
                 "JOIN usuarios u ON u.id = ? " +
                 "WHERE p.planta = u.planta_id " +
                 "ORDER BY p.nombre_completo ASC";

        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, gerenteId);

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearPersonal(rs));
            }
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return lista;
}







   public boolean insertar(Personal p) {
    String sql = "INSERT INTO personal (nombre_completo, puesto, telefono, seguro_social, planta, estado, edad, rfc, curp) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
    try (Connection con = conexion.getDataSource().getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setString(1, p.getNombreCompleto());
        ps.setString(2, p.getPuesto());
        ps.setString(3, p.getTelefono());
        ps.setString(4, p.getSeguroSocial());
        Integer plantaId = parsePlantaId(p.getPlanta());
        if (plantaId != null && plantaId > 0) ps.setInt(5, plantaId); else ps.setNull(5, Types.INTEGER);
        ps.setString(6, p.getEstado());
        ps.setInt(7, p.getEdad());
        ps.setString(8, p.getRfc());
        ps.setString(9, p.getCurp());
        return ps.executeUpdate() > 0;
    } catch (SQLException e) { e.printStackTrace(); return false; }
}

public boolean actualizar(Personal p) {
    String sql = "UPDATE personal SET nombre_completo=?, puesto=?, telefono=?, seguro_social=?, planta=?, estado=?, edad=?, rfc=?, curp=? WHERE id=?";
    try (Connection con = conexion.getDataSource().getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setString(1, p.getNombreCompleto());
        ps.setString(2, p.getPuesto());
        ps.setString(3, p.getTelefono());
        ps.setString(4, p.getSeguroSocial());
        Integer plantaId = parsePlantaId(p.getPlanta());
        if (plantaId != null && plantaId > 0) ps.setInt(5, plantaId); else ps.setNull(5, Types.INTEGER);
        ps.setString(6, p.getEstado());
        ps.setInt(7, p.getEdad());
        ps.setString(8, p.getRfc());
        ps.setString(9, p.getCurp());
        ps.setInt(10, p.getId());
        return ps.executeUpdate() > 0;
    } catch (SQLException e) { e.printStackTrace(); return false; }
}

public boolean actualizarEnPlanta(Personal p, Integer plantaId) {
    if (plantaId == null || plantaId.intValue() <= 0) {
        return actualizar(p);
    }
    String sql = "UPDATE personal SET nombre_completo=?, puesto=?, telefono=?, seguro_social=?, planta=?, estado=?, edad=?, rfc=?, curp=? "
            + "WHERE id=? AND (planta = ? OR CAST(planta AS CHAR) = ?)";
    try (Connection con = conexion.getDataSource().getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setString(1, p.getNombreCompleto());
        ps.setString(2, p.getPuesto());
        ps.setString(3, p.getTelefono());
        ps.setString(4, p.getSeguroSocial());
        Integer plantaRegistro = parsePlantaId(p.getPlanta());
        if (plantaRegistro != null && plantaRegistro > 0) {
            ps.setInt(5, plantaRegistro);
        } else {
            ps.setNull(5, Types.INTEGER);
        }
        ps.setString(6, p.getEstado());
        ps.setInt(7, p.getEdad());
        ps.setString(8, p.getRfc());
        ps.setString(9, p.getCurp());
        ps.setInt(10, p.getId());
        ps.setInt(11, plantaId.intValue());
        ps.setString(12, String.valueOf(plantaId.intValue()));
        return ps.executeUpdate() > 0;
    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}

   public boolean eliminar(int id) {
    String sql = "DELETE FROM personal WHERE id = ?";
    System.out.println("DAO -> Intentando eliminar personal con ID: " + id);
    
    try (Connection con = conexion.getDataSource().getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {
        
        ps.setInt(1, id);
        int filasAfectadas = ps.executeUpdate();
        
        System.out.println("DAO -> Filas eliminadas: " + filasAfectadas);
        return filasAfectadas > 0;
        
    } catch (SQLException e) {
        System.err.println("Error SQL al eliminar: " + e.getMessage());
        e.printStackTrace();
        return false;
    }
}

   public boolean eliminarEnPlanta(int id, Integer plantaId) {
    if (plantaId == null || plantaId.intValue() <= 0) {
        return eliminar(id);
    }
    String sql = "DELETE FROM personal WHERE id = ? AND (planta = ? OR CAST(planta AS CHAR) = ?)";
    try (Connection con = conexion.getDataSource().getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setInt(1, id);
        ps.setInt(2, plantaId.intValue());
        ps.setString(3, String.valueOf(plantaId.intValue()));
        return ps.executeUpdate() > 0;
    } catch (SQLException e) {
        System.err.println("Error SQL al eliminar en planta: " + e.getMessage());
        e.printStackTrace();
        return false;
    }
}

    /**
     * Obtener personal por ID
     */
    public Personal obtenerPorId(int id) {
        String sql = "SELECT * FROM personal WHERE id=?";

        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearPersonal(rs);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error en obtenerPorId PersonalDAO: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public Personal obtenerPorIdEnPlanta(int id, Integer plantaId) {
        if (plantaId == null || plantaId.intValue() <= 0) {
            return obtenerPorId(id);
        }
        String sql = "SELECT * FROM personal WHERE id=? AND (planta = ? OR CAST(planta AS CHAR) = ?)";

        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.setInt(2, plantaId.intValue());
            ps.setString(3, String.valueOf(plantaId.intValue()));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearPersonal(rs);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error en obtenerPorIdEnPlanta PersonalDAO: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Obtener personal por planta
     */
    public List<Personal> obtenerPorPlanta(String planta) {
        try {
            int plantaId = Integer.parseInt(planta);
            return obtenerPorPlanta(plantaId);
        } catch (Exception ex) {
            return new ArrayList<>();
        }
    }

    /**
     * Mapear ResultSet a objeto Personal
     */
    private Personal mapearPersonal(ResultSet rs) throws SQLException {
        Personal p = new Personal();
        p.setId(getIntSafe(rs, "id", 0));
        p.setNombreCompleto(getStringSafe(rs, "nombre_completo"));
        p.setPuesto(getStringSafe(rs, "puesto"));
        p.setTelefono(getStringSafe(rs, "telefono"));
        p.setSeguroSocial(getStringSafe(rs, "seguro_social"));
        p.setPlanta(getStringSafe(rs, "planta"));
        p.setEstado(getStringSafe(rs, "estado"));
        p.setEdad(getIntSafe(rs, "edad", 0));
        p.setRfc(getStringSafe(rs, "rfc"));
        p.setCurp(getStringSafe(rs, "curp"));
        p.setCorreo(getStringSafe(rs, "correo"));
        p.setFechaIngreso(getDateSafe(rs, "fecha_ingreso"));
        p.setFechaRegistro(getTimestampSafe(rs, "fecha_registro"));
        p.setActivo(getBooleanSafe(rs, "activo", true));
        return p;
    }

    private boolean hasColumn(ResultSet rs, String column) throws SQLException {
        ResultSetMetaData md = rs.getMetaData();
        int cc = md.getColumnCount();
        for (int i = 1; i <= cc; i++) {
            if (column.equalsIgnoreCase(md.getColumnLabel(i)) || column.equalsIgnoreCase(md.getColumnName(i))) {
                return true;
            }
        }
        return false;
    }

    private String getStringSafe(ResultSet rs, String column) throws SQLException {
        if (!hasColumn(rs, column)) return null;
        return rs.getString(column);
    }

    private int getIntSafe(ResultSet rs, String column, int def) throws SQLException {
        if (!hasColumn(rs, column)) return def;
        int v = rs.getInt(column);
        return rs.wasNull() ? def : v;
    }

    private boolean getBooleanSafe(ResultSet rs, String column, boolean def) throws SQLException {
        if (!hasColumn(rs, column)) return def;
        boolean v = rs.getBoolean(column);
        return rs.wasNull() ? def : v;
    }

    private java.sql.Date getDateSafe(ResultSet rs, String column) throws SQLException {
        if (!hasColumn(rs, column)) return null;
        return rs.getDate(column);
    }

    private java.sql.Timestamp getTimestampSafe(ResultSet rs, String column) throws SQLException {
        if (!hasColumn(rs, column)) return null;
        return rs.getTimestamp(column);
    }

    private Integer parsePlantaId(String planta) {
        if (planta == null) return null;
        String s = planta.trim();
        if (s.isEmpty()) return null;
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
