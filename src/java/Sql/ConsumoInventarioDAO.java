package Sql;

import Modelos.ConsumoInventario;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ConsumoInventarioDAO {

    private Conexion conexion;

    public ConsumoInventarioDAO() {
        this.conexion = new Conexion();
    }

    public List<ConsumoInventario> listarTodos() throws SQLException {
        List<ConsumoInventario> lista = new ArrayList<>();
        String sql = "SELECT ci.*, c.nombre AS nombrePlanta, m.nombre AS nombreMaterial, m.unidad_medida " +
                     "FROM consumo_inventario ci " +
                     "JOIN concreteras c ON ci.planta_id = c.id " +
                     "JOIN materiales m ON ci.material_id = m.id " +
                     "ORDER BY ci.id DESC";

        try (Connection conn = conexion.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ConsumoInventario c = new ConsumoInventario();
                c.setId(rs.getInt("id"));
                c.setPlantaId(rs.getInt("planta_id"));
                c.setMaterialId(rs.getInt("material_id"));
                c.setCantidad(rs.getDouble("cantidad"));
                c.setMotivo(rs.getString("motivo"));
                c.setFechaConsumo(rs.getDate("fecha_consumo").toLocalDate());
                c.setRegistradoPor(rs.getString("registrado_por"));

                c.setNombrePlanta(rs.getString("nombrePlanta"));
                c.setNombreMaterial(rs.getString("nombreMaterial"));
                c.setUnidadMedida(rs.getString("unidad_medida"));

                lista.add(c);
            }
        }
        return lista;
    }

    public boolean insertar(ConsumoInventario consumo) throws SQLException {
        String sql = "INSERT INTO consumo_inventario (planta_id, material_id, cantidad, motivo, fecha_consumo, registrado_por) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = conexion.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, consumo.getPlantaId());
            ps.setInt(2, consumo.getMaterialId());
            ps.setDouble(3, consumo.getCantidad());
            ps.setString(4, consumo.getMotivo());
            ps.setDate(5, Date.valueOf(consumo.getFechaConsumo()));
            ps.setString(6, consumo.getRegistradoPor());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM consumo_inventario WHERE id = ?";

        try (Connection conn = conexion.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
public List<ConsumoInventario> obtenerTodos() throws SQLException {
    List<ConsumoInventario> lista = new ArrayList<>();
    String sql = "SELECT ci.*, c.nombre AS nombrePlanta, m.nombre AS nombreMaterial, m.unidad_medida " +
                 "FROM consumo_inventario ci " +
                 "JOIN concreteras c ON ci.planta_id = c.id " +
                 "JOIN materiales m ON ci.material_id = m.id " +
                 "ORDER BY ci.id DESC";

    try (Connection conn = conexion.getDataSource().getConnection();
         PreparedStatement ps = conn.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {
            ConsumoInventario c = new ConsumoInventario();
            c.setId(rs.getInt("id"));
            c.setPlantaId(rs.getInt("planta_id"));
            c.setMaterialId(rs.getInt("material_id"));
            c.setCantidad(rs.getDouble("cantidad"));
            c.setMotivo(rs.getString("motivo"));
            c.setFechaConsumo(rs.getDate("fecha_consumo").toLocalDate());
            c.setRegistradoPor(rs.getString("registrado_por"));

            c.setNombrePlanta(rs.getString("nombrePlanta"));
            c.setNombreMaterial(rs.getString("nombreMaterial"));
            c.setUnidadMedida(rs.getString("unidad_medida"));

            lista.add(c);
        }
    }
    return lista;
}

public List<ConsumoInventario> obtenerPorPlanta(int plantaId) throws SQLException {
    List<ConsumoInventario> lista = new ArrayList<>();
    String sql = "SELECT ci.*, c.nombre AS nombrePlanta, m.nombre AS nombreMaterial, m.unidad_medida " +
                 "FROM consumo_inventario ci " +
                 "JOIN concreteras c ON ci.planta_id = c.id " +
                 "JOIN materiales m ON ci.material_id = m.id " +
                 "WHERE ci.planta_id = ? " +
                 "ORDER BY ci.id DESC";

    try (Connection conn = conexion.getDataSource().getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setInt(1, plantaId);
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ConsumoInventario c = new ConsumoInventario();
                c.setId(rs.getInt("id"));
                c.setPlantaId(rs.getInt("planta_id"));
                c.setMaterialId(rs.getInt("material_id"));
                c.setCantidad(rs.getDouble("cantidad"));
                c.setMotivo(rs.getString("motivo"));
                c.setFechaConsumo(rs.getDate("fecha_consumo").toLocalDate());
                c.setRegistradoPor(rs.getString("registrado_por"));
                c.setNombrePlanta(rs.getString("nombrePlanta"));
                c.setNombreMaterial(rs.getString("nombreMaterial"));
                c.setUnidadMedida(rs.getString("unidad_medida"));
                lista.add(c);
            }
        }
    }
    return lista;
}
public boolean registrarConsumo(ConsumoInventario consumo) throws SQLException {
    String sql = "INSERT INTO consumo_inventario (planta_id, material_id, cantidad, motivo, fecha_consumo, registrado_por) " +
                 "VALUES (?, ?, ?, ?, ?, ?)";

    try (Connection conn = conexion.getDataSource().getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setInt(1, consumo.getPlantaId());
        ps.setInt(2, consumo.getMaterialId());
        ps.setDouble(3, consumo.getCantidad());
        ps.setString(4, consumo.getMotivo());
        ps.setDate(5, Date.valueOf(consumo.getFechaConsumo()));
        ps.setString(6, consumo.getRegistradoPor());

        return ps.executeUpdate() > 0;
    }
}

public double obtenerConsumoTotalPorMaterial(int materialId, int dias) throws SQLException {
    System.out.println("🔍 Buscando consumo para material ID: " + materialId);
    
    String sql = "SELECT COALESCE(SUM(cantidad), 0) as total_consumo " +
                 "FROM consumo_inventario " +
                 "WHERE material_id = ? AND fecha_consumo >= DATE_SUB(NOW(), INTERVAL ? DAY)";
    
    try (Connection conn = conexion.getDataSource().getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        
        ps.setInt(1, materialId);
        ps.setInt(2, dias);
        
        System.out.println("   SQL: " + ps.toString());
        
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                double resultado = rs.getDouble("total_consumo");
                System.out.println("   ✅ Resultado: " + resultado);
                return resultado;
            }
        }
    }
    System.out.println("   ❌ Sin resultados");
    return 0;
}

public double obtenerConsumoTotalPorMaterialYPlanta(int materialId, int dias, int plantaId) throws SQLException {
    String sql = "SELECT COALESCE(SUM(cantidad), 0) as total_consumo " +
                 "FROM consumo_inventario " +
                 "WHERE material_id = ? AND planta_id = ? " +
                 "AND fecha_consumo >= DATE_SUB(NOW(), INTERVAL ? DAY)";

    try (Connection conn = conexion.getDataSource().getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setInt(1, materialId);
        ps.setInt(2, plantaId);
        ps.setInt(3, dias);
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getDouble("total_consumo");
            }
        }
    }
    return 0;
}
    public ConsumoInventario obtenerPorId(int id) throws SQLException {
        String sql = "SELECT ci.*, c.nombre AS nombrePlanta, m.nombre AS nombreMaterial, m.unidad_medida " +
                     "FROM consumo_inventario ci " +
                     "JOIN concreteras c ON ci.planta_id = c.id " +
                     "JOIN materiales m ON ci.material_id = m.id " +
                     "WHERE ci.id = ?";

        try (Connection conn = conexion.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    ConsumoInventario c = new ConsumoInventario();
                    c.setId(rs.getInt("id"));
                    c.setPlantaId(rs.getInt("planta_id"));
                    c.setMaterialId(rs.getInt("material_id"));
                    c.setCantidad(rs.getDouble("cantidad"));
                    c.setMotivo(rs.getString("motivo"));
                    c.setFechaConsumo(rs.getDate("fecha_consumo").toLocalDate());
                    c.setRegistradoPor(rs.getString("registrado_por"));

                    c.setNombrePlanta(rs.getString("nombrePlanta"));
                    c.setNombreMaterial(rs.getString("nombreMaterial"));
                    c.setUnidadMedida(rs.getString("unidad_medida"));

                    return c;
                }
            }
        }
        return null;
    }
}
