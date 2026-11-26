package Sql;

import Modelos.Concreteras;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ConcreterasDAO {

    private Conexion conexion;

    public ConcreterasDAO() {
        this.conexion = new Conexion();
    }

    public List<Concreteras> listarConcreteras() throws SQLException {
        List<Concreteras> lista = new ArrayList<>();
        try (Connection conn = conexion.getDataSource().getConnection()) {
            boolean cRfc = tieneColumna(conn, "concreteras", "rfc");
            String sql = "SELECT id, nombre, "
                    + (cRfc ? "rfc" : "''") + " AS rfc, "
                    + "direccion, telefono, correo, produccion_diaria, num_trabajadores, num_camiones, "
                    + "hora_apertura, hora_cierre, responsable, telefono_responsable "
                    + "FROM concreteras";
            try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Concreteras c = new Concreteras();
                    c.setId(rs.getInt("id"));
                    c.setNombre(rs.getString("nombre"));
                    c.setRfc(rs.getString("rfc"));
                    c.setDireccion(rs.getString("direccion"));
                    c.setTelefono(rs.getString("telefono"));
                    c.setCorreo(rs.getString("correo"));
                    c.setProduccionDiaria(rs.getDouble("produccion_diaria"));
                    c.setNumTrabajadores(rs.getInt("num_trabajadores"));
                    c.setNumCamiones(rs.getInt("num_camiones"));
                    c.setHoraApertura(rs.getString("hora_apertura"));
                    c.setHoraCierre(rs.getString("hora_cierre"));
                    c.setResponsable(rs.getString("responsable"));
                    c.setTelefonoResponsable(rs.getString("telefono_responsable"));
                    lista.add(c);
                }
            }
        }
        return lista;
    }

   public boolean insertarConcretera(Concreteras concretera) throws SQLException {
        try (Connection conn = conexion.getDataSource().getConnection()) {
            boolean cRfc = tieneColumna(conn, "concreteras", "rfc");
            List<String> cols = new ArrayList<>();
            cols.add("nombre");
            if (cRfc) cols.add("rfc");
            cols.add("direccion");
            cols.add("telefono");
            cols.add("correo");
            cols.add("produccion_diaria");
            cols.add("num_trabajadores");
            cols.add("num_camiones");
            cols.add("hora_apertura");
            cols.add("hora_cierre");
            cols.add("responsable");
            cols.add("telefono_responsable");
            StringBuilder sql = new StringBuilder("INSERT INTO concreteras(");
            for (int i = 0; i < cols.size(); i++) {
                if (i > 0) sql.append(", ");
                sql.append(cols.get(i));
            }
            sql.append(") VALUES (");
            for (int i = 0; i < cols.size(); i++) {
                if (i > 0) sql.append(", ");
                sql.append("?");
            }
            sql.append(")");
            try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
                int i = 1;
                ps.setString(i++, concretera.getNombre());
                if (cRfc) ps.setString(i++, concretera.getRfc());
                ps.setString(i++, concretera.getDireccion());
                ps.setString(i++, concretera.getTelefono());
                ps.setString(i++, concretera.getCorreo());
                ps.setDouble(i++, concretera.getProduccionDiaria());
                ps.setInt(i++, concretera.getNumTrabajadores());
                ps.setInt(i++, concretera.getNumCamiones());
                ps.setString(i++, concretera.getHoraApertura());
                ps.setString(i++, concretera.getHoraCierre());
                ps.setString(i++, concretera.getResponsable());
                ps.setString(i++, concretera.getTelefonoResponsable());
                return ps.executeUpdate() > 0;
            }
        }
    }

    public boolean actualizarConcretera(Concreteras concretera) throws SQLException {
        try (Connection conn = conexion.getDataSource().getConnection()) {
            boolean cRfc = tieneColumna(conn, "concreteras", "rfc");
            List<String> sets = new ArrayList<>();
            sets.add("nombre=?");
            if (cRfc) sets.add("rfc=?");
            sets.add("direccion=?");
            sets.add("telefono=?");
            sets.add("correo=?");
            sets.add("produccion_diaria=?");
            sets.add("num_trabajadores=?");
            sets.add("num_camiones=?");
            sets.add("hora_apertura=?");
            sets.add("hora_cierre=?");
            sets.add("responsable=?");
            sets.add("telefono_responsable=?");
            StringBuilder sql = new StringBuilder("UPDATE concreteras SET ");
            for (int i = 0; i < sets.size(); i++) {
                if (i > 0) sql.append(", ");
                sql.append(sets.get(i));
            }
            sql.append(" WHERE id=?");
            try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
                int i = 1;
                ps.setString(i++, concretera.getNombre());
                if (cRfc) ps.setString(i++, concretera.getRfc());
                ps.setString(i++, concretera.getDireccion());
                ps.setString(i++, concretera.getTelefono());
                ps.setString(i++, concretera.getCorreo());
                ps.setDouble(i++, concretera.getProduccionDiaria());
                ps.setInt(i++, concretera.getNumTrabajadores());
                ps.setInt(i++, concretera.getNumCamiones());
                ps.setString(i++, concretera.getHoraApertura());
                ps.setString(i++, concretera.getHoraCierre());
                ps.setString(i++, concretera.getResponsable());
                ps.setString(i++, concretera.getTelefonoResponsable());
                ps.setInt(i++, concretera.getId());
                return ps.executeUpdate() > 0;
            }
        }
    }

    public boolean eliminarConcretera(int id) throws SQLException {
        String sql = "DELETE FROM concreteras WHERE id=?";
        try (Connection conn = conexion.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
    public Concreteras obtenerPorId(int id) throws SQLException {
        Concreteras concretera = null;

        try (Connection conn = conexion.getDataSource().getConnection()) {
            boolean cRfc = tieneColumna(conn, "concreteras", "rfc");
            String sql = "SELECT id, nombre, "
                    + (cRfc ? "rfc" : "''") + " AS rfc, "
                    + "direccion, telefono, correo, produccion_diaria, num_trabajadores, num_camiones, "
                    + "hora_apertura, hora_cierre, responsable, telefono_responsable "
                    + "FROM concreteras WHERE id=?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        concretera = new Concreteras();
                        concretera.setId(rs.getInt("id"));
                        concretera.setNombre(rs.getString("nombre"));
                        concretera.setRfc(rs.getString("rfc"));
                        concretera.setDireccion(rs.getString("direccion"));
                        concretera.setTelefono(rs.getString("telefono"));
                        concretera.setCorreo(rs.getString("correo"));
                        concretera.setProduccionDiaria(rs.getDouble("produccion_diaria"));
                        concretera.setNumTrabajadores(rs.getInt("num_trabajadores"));
                        concretera.setNumCamiones(rs.getInt("num_camiones"));
                        concretera.setHoraApertura(rs.getString("hora_apertura"));
                        concretera.setHoraCierre(rs.getString("hora_cierre"));
                        concretera.setResponsable(rs.getString("responsable"));
                        concretera.setTelefonoResponsable(rs.getString("telefono_responsable"));
                    }
                }
            }
        }

        return concretera;
    }
public List<Concreteras> obtenerTodas() throws SQLException {
    List<Concreteras> lista = new ArrayList<>();

    try (Connection conn = conexion.getDataSource().getConnection()) {
        boolean cRfc = tieneColumna(conn, "concreteras", "rfc");
        String sql = "SELECT id, nombre, "
                + (cRfc ? "rfc" : "''") + " AS rfc, "
                + "direccion, telefono, correo, produccion_diaria, num_trabajadores, num_camiones, "
                + "hora_apertura, hora_cierre, responsable, telefono_responsable "
                + "FROM concreteras";

        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Concreteras c = new Concreteras();
                c.setId(rs.getInt("id"));
                c.setNombre(rs.getString("nombre"));
                c.setRfc(rs.getString("rfc"));
                c.setDireccion(rs.getString("direccion"));
                c.setTelefono(rs.getString("telefono"));
                c.setCorreo(rs.getString("correo"));
                c.setProduccionDiaria(rs.getDouble("produccion_diaria"));
                c.setNumTrabajadores(rs.getInt("num_trabajadores"));
                c.setNumCamiones(rs.getInt("num_camiones"));
                c.setHoraApertura(rs.getString("hora_apertura"));
                c.setHoraCierre(rs.getString("hora_cierre"));
                c.setResponsable(rs.getString("responsable"));
                c.setTelefonoResponsable(rs.getString("telefono_responsable"));

                lista.add(c);
            }
        }
    }
    return lista;
}

private boolean tieneColumna(Connection conn, String tabla, String columna) throws SQLException {
    String sql = "SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = ? AND column_name = ?";
    try (PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setString(1, tabla);
        ps.setString(2, columna);
        try (ResultSet rs = ps.executeQuery()) {
            return rs.next() && rs.getInt(1) > 0;
        }
    }
}

   
}
 
