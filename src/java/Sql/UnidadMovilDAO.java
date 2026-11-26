package Sql;

import Modelos.UnidadMovil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UnidadMovilDAO {
    private final Conexion conexion = new Conexion();

    public List<UnidadMovil> listarPorPlantaId(int plantaId) {
        List<UnidadMovil> lista = new ArrayList<>();
        String sql = "SELECT u.* FROM unidades_moviles u WHERE u.planta = ? ORDER BY u.tipo ASC";

        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, plantaId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    UnidadMovil unidad = new UnidadMovil();
                    unidad.setId(rs.getInt("id"));
                    unidad.setTipo(rs.getString("tipo"));
                    unidad.setMarca(rs.getString("marca"));
                    unidad.setModelo(rs.getString("modelo"));
                    unidad.setPlacas(rs.getString("placas"));
                    unidad.setMotor(rs.getString("motor"));
                    unidad.setKilometraje(rs.getDouble("kilometraje"));
                    unidad.setConsumoDiesel(rs.getDouble("consumo_diesel"));
                    unidad.setConsumoGasolina(rs.getDouble("consumo_gasolina"));
                    unidad.setPlanta(rs.getInt("planta"));
                    unidad.setFechaRegistro(rs.getTimestamp("fecha_registro"));
                    unidad.setFechaActualizacion(rs.getTimestamp("fecha_actualizacion"));
                    lista.add(unidad);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista;
    }

    // Compatibilidad: recibe id de gerente y resuelve su planta
    public List<UnidadMovil> listarPorPlanta(int gerenteId) {
        int plantaId = 0;
        String sql = "SELECT planta_id FROM usuarios WHERE id = ? LIMIT 1";
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, gerenteId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    plantaId = rs.getInt("planta_id");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        if (plantaId <= 0) {
            return new ArrayList<>();
        }
        return listarPorPlantaId(plantaId);
    }

    // Insertar nueva unidad
    public boolean insertar(UnidadMovil unidad) {
        String sql = "INSERT INTO unidades_moviles (tipo, marca, modelo, placas, motor, kilometraje, consumo_diesel, consumo_gasolina, planta) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, unidad.getTipo());
            ps.setString(2, unidad.getMarca());
            ps.setString(3, unidad.getModelo());
            ps.setString(4, unidad.getPlacas());
            ps.setString(5, unidad.getMotor());
            ps.setDouble(6, unidad.getKilometraje());
            ps.setDouble(7, unidad.getConsumoDiesel());
            ps.setDouble(8, unidad.getConsumoGasolina());
            ps.setInt(9, unidad.getPlanta());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
