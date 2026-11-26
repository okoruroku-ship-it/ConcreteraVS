package Sql;

import Modelos.Users;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsersDAO {

    private final Conexion conexion;

    public UsersDAO() {
        this.conexion = new Conexion();
    }

    public List<Users> obtenerTodos() {
        List<Users> lista = new ArrayList<>();
        String sql = "SELECT id, username, password, nombre_completo, correo, rol, planta_id, last_login, activo FROM usuarios";

        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Users u = new Users();
                u.setId(rs.getInt("id"));
                u.setUsername(rs.getString("username"));
                u.setPassword(rs.getString("password"));
                u.setNombre(rs.getString("nombre_completo"));
                u.setCorreo(rs.getString("correo"));
                u.setRol(rs.getString("rol"));
                Object planta = rs.getObject("planta_id");
                u.setPlantaId(planta == null ? null : rs.getInt("planta_id"));
                Timestamp ts = rs.getTimestamp("last_login");
                if (ts != null) {
                    u.setUltimoLogin(new java.util.Date(ts.getTime()));
                }
                u.setActivo(rs.getBoolean("activo"));
                lista.add(u);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista;
    }

    public Users obtenerPorId(int id) {
        Users usuario = null;
        String sql = "SELECT id, username, password, nombre_completo, correo, rol, planta_id, last_login, activo FROM usuarios WHERE id = ?";

        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    usuario = new Users();
                    usuario.setId(rs.getInt("id"));
                    usuario.setUsername(rs.getString("username"));
                    usuario.setPassword(rs.getString("password"));
                    usuario.setNombre(rs.getString("nombre_completo"));
                    usuario.setCorreo(rs.getString("correo"));
                    usuario.setRol(rs.getString("rol"));
                    Object planta = rs.getObject("planta_id");
                    usuario.setPlantaId(planta == null ? null : rs.getInt("planta_id"));
                    Timestamp ts = rs.getTimestamp("last_login");
                    if (ts != null) {
                        usuario.setUltimoLogin(new java.util.Date(ts.getTime()));
                    }
                    usuario.setActivo(rs.getBoolean("activo"));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return usuario;
    }

    public boolean agregar(Users usuario) {
        String sql = "INSERT INTO usuarios (username, password, nombre_completo, correo, rol, planta_id, last_login, activo) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, usuario.getUsername());
            ps.setString(2, usuario.getPassword());
            ps.setString(3, usuario.getNombre());
            ps.setString(4, usuario.getCorreo());
            ps.setString(5, usuario.getRol());
            if (usuario.getPlantaId() != null && usuario.getPlantaId() > 0) {
                ps.setInt(6, usuario.getPlantaId());
            } else {
                ps.setNull(6, Types.INTEGER);
            }
            if (usuario.getUltimoLogin() != null) {
                ps.setTimestamp(7, new Timestamp(usuario.getUltimoLogin().getTime()));
            } else {
                ps.setTimestamp(7, null);
            }
            ps.setBoolean(8, usuario.isActivo());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean actualizar(Users usuario) {
        String sql = "UPDATE usuarios SET username = ?, password = ?, nombre_completo = ?, correo = ?, rol = ?, planta_id = ?, last_login = ?, activo = ? WHERE id = ?";
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, usuario.getUsername());
            ps.setString(2, usuario.getPassword());
            ps.setString(3, usuario.getNombre());
            ps.setString(4, usuario.getCorreo());
            ps.setString(5, usuario.getRol());
            if (usuario.getPlantaId() != null && usuario.getPlantaId() > 0) {
                ps.setInt(6, usuario.getPlantaId());
            } else {
                ps.setNull(6, Types.INTEGER);
            }
            if (usuario.getUltimoLogin() != null) {
                ps.setTimestamp(7, new Timestamp(usuario.getUltimoLogin().getTime()));
            } else {
                ps.setTimestamp(7, null);
            }
            ps.setBoolean(8, usuario.isActivo());
            ps.setInt(9, usuario.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean eliminar(int id) {
        String sql = "DELETE FROM usuarios WHERE id = ?";
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean cambiarContrasena(int id, String nuevaPassword) {
        String sql = "UPDATE usuarios SET password = ? WHERE id = ?";
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nuevaPassword);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
