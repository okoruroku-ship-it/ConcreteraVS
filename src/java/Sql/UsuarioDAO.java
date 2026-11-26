/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package Sql;

import Modelos.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UsuarioDAO {
        private final Conexion conexion;
    
    public UsuarioDAO() {
        this.conexion = new Conexion();
    }
    
  public Usuario autenticar(String username, String password) {
    String sql = "SELECT id, username, password, rol, nombre_completo, activo, last_login, planta_id " +
                 "FROM usuarios " +
                 "WHERE username = ? AND password = ? AND activo = 1";
    Connection conn = null;
    PreparedStatement pstmt = null;
    ResultSet rs = null;

    try {
        conn = conexion.getDataSource().getConnection();
        pstmt = conn.prepareStatement(sql);
        pstmt.setString(1, username);
        pstmt.setString(2, password);

        rs = pstmt.executeQuery();

        if (rs.next()) {
            Usuario usuario = new Usuario();
            usuario.setId(rs.getInt("id"));
            usuario.setUsername(rs.getString("username"));
            usuario.setPassword(rs.getString("password"));
            usuario.setRol(rs.getString("rol"));
            usuario.setNombreCompleto(rs.getString("nombre_completo"));
            usuario.setActivo(rs.getInt("activo") == 1);
            usuario.setLastLogin(rs.getTimestamp("last_login"));

            // 👇 Asegúrate de que tu modelo Usuario tenga este campo y sus getters/setters
            usuario.setPlantaId(rs.getInt("planta_id"));

            // Actualizar last_login con la fecha actual
            actualizarLastLogin(usuario.getId());

            return usuario;
        }
    } catch (SQLException e) {
        System.err.println("Error en autenticación: " + e.getMessage());
    } finally {
        conexion.closeAll(conn, pstmt, rs);
    }
    return null;
}


private void actualizarLastLogin(int id) {
    String sqlUpdate = "UPDATE usuarios SET last_login = NOW() WHERE id = ?";
    try (Connection conn = conexion.getDataSource().getConnection();
         PreparedStatement ps = conn.prepareStatement(sqlUpdate)) {

        ps.setInt(1, id);
        ps.executeUpdate();

    } catch (SQLException e) {
        System.err.println("Error actualizando last_login: " + e.getMessage());
    }
}

    
    // Método adicional para verificar si el usuario existe
    public boolean existeUsuario(String username) {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE username = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = conexion.getDataSource().getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error al verificar usuario: " + e.getMessage());
        } finally {
            conexion.closeAll(conn, pstmt, rs);
        }
        return false;
    }
}