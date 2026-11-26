package Sql;

import Modelos.Material;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
public class MaterialDAO {

    private Conexion conexion;

    public MaterialDAO() {
        this.conexion = new Conexion();
    }

    public List<Material> listarTodos() throws SQLException {
        List<Material> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, tipo, unidad_medida FROM materiales ORDER BY id DESC";

        try (Connection conn = conexion.getDataSource().getConnection(); 
             PreparedStatement ps = conn.prepareStatement(sql); 
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Material m = new Material();
                m.setId(rs.getInt("id"));
                m.setNombre(rs.getString("nombre"));
                m.setTipo(rs.getString("tipo")); // ✅ Corregido
                m.setUnidadMedida(rs.getString("unidad_medida"));
                lista.add(m);
            }
        }
        return lista;
    }

    public String obtenerNombreMaterialPorId(int id) {
        String sql = "SELECT nombre FROM materiales WHERE id = ?"; // ✅ Corregido: materiales (no material)
        try (Connection con = conexion.getDataSource().getConnection(); 
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("nombre");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error en obtenerNombreMaterialPorId: " + e.getMessage());
        }
        return null;
    }

    public Material obtenerPorId(int id) throws SQLException {
        String sql = "SELECT id, nombre, tipo, unidad_medida FROM materiales WHERE id = ?"; // ✅ Campos corregidos

        try (Connection conn = conexion.getDataSource().getConnection(); 
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Material m = new Material();
                    m.setId(rs.getInt("id"));
                    m.setNombre(rs.getString("nombre"));
                    m.setTipo(rs.getString("tipo")); // ✅ Corregido
                    m.setUnidadMedida(rs.getString("unidad_medida"));
                    return m;
                }
            }
        }
        return null;
    }

    public boolean insertar(Material material) throws SQLException {
        String sql = "INSERT INTO materiales (nombre, tipo, unidad_medida) VALUES (?, ?, ?)"; // ✅ Campos corregidos

        try (Connection conn = conexion.getDataSource().getConnection(); 
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, material.getNombre());
            ps.setString(2, material.getTipo()); // ✅ Corregido
            ps.setString(3, material.getUnidadMedida());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean actualizar(Material material) throws SQLException {
        String sql = "UPDATE materiales SET nombre = ?, tipo = ?, unidad_medida = ? WHERE id = ?"; // ✅ Campos corregidos

        try (Connection conn = conexion.getDataSource().getConnection(); 
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, material.getNombre());
            ps.setString(2, material.getTipo()); // ✅ Corregido
            ps.setString(3, material.getUnidadMedida());
            ps.setInt(4, material.getId());

            return ps.executeUpdate() > 0;
        }
    }

   public List<Material> obtenerTodos() throws SQLException {
    List<Material> lista = new ArrayList<>();
    String sql = "SELECT id, nombre, tipo, unidad_medida FROM materiales";
    
    try (Connection conn = conexion.getDataSource().getConnection();
         PreparedStatement ps = conn.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {
        
        while (rs.next()) {
            Material m = new Material();
            m.setId(rs.getInt("id"));
            m.setNombre(rs.getString("nombre"));
            
            // Manejar tipo (puede ser null)
            String tipo = rs.getString("tipo");
            m.setTipo(tipo != null ? tipo : "No especificado");
            
            // Manejar unidad_medida (puede ser null)  
            String unidadMedida = rs.getString("unidad_medida");
            m.setUnidadMedida(unidadMedida != null ? unidadMedida : "No especificado");
            
            System.out.println("DEBUG - Material: " + m.getNombre() + 
                             " | Tipo: '" + m.getTipo() + "'" +
                             " | Unidad: '" + m.getUnidadMedida() + "'");
            
            lista.add(m);
        }
    }
    return lista;
}
    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM materiales WHERE id = ?";

        try (Connection conn = conexion.getDataSource().getConnection(); 
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // ✅ Método para probar conexión
    public void testConexion() throws SQLException {
        try (Connection conn = conexion.getDataSource().getConnection()) {
            System.out.println("✅ Conexión a BD exitosa");
        }
    }
}