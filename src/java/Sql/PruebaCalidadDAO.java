package Sql;

import Modelos.PruebaCalidad;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class PruebaCalidadDAO {

    Conexion conexion = new Conexion();

    /**
     * Listar pruebas por usuario (Laboratorista)
     */
    public List<PruebaCalidad> listarPorUsuario(int usuarioId) {
        List<PruebaCalidad> lista = new ArrayList<>();
        String sql = "SELECT * FROM pruebas_calidad WHERE usuario_id = ? ORDER BY fecha_colado DESC";

        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearPrueba(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error en listar Pruebas: " + e.getMessage());
        }
        return lista;
    }

    public List<PruebaCalidad> listarPorUsuarioYPlanta(int usuarioId, Integer plantaId) {
        List<PruebaCalidad> lista = new ArrayList<>();
        String sql = "SELECT pc.* "
                + "FROM pruebas_calidad pc "
                + "JOIN notas_ventas nv ON nv.id = pc.nota_venta_id "
                + "WHERE pc.usuario_id = ? "
                + "AND (? IS NULL OR nv.planta_id = ?) "
                + "ORDER BY pc.fecha_colado DESC";

        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, usuarioId);
            if (plantaId != null && plantaId > 0) {
                ps.setInt(2, plantaId);
                ps.setInt(3, plantaId);
            } else {
                ps.setNull(2, Types.INTEGER);
                ps.setNull(3, Types.INTEGER);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearPrueba(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error en listarPorUsuarioYPlanta Pruebas: " + e.getMessage());
        }
        return lista;
    }

    /**
     * Insertar nueva prueba de campo
     */
    public boolean insertar(PruebaCalidad p) {
        String sql = "INSERT INTO pruebas_calidad "
                + "(nota_venta_id, fecha_colado, resistencia_objetivo, revenimiento, temperatura, usuario_id) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, p.getNotaVentaId());
            ps.setDate(2, new Date(p.getFechaColado().getTime()));
            ps.setInt(3, p.getResistenciaObjetivo());
            ps.setDouble(4, p.getRevenimiento());
            ps.setDouble(5, p.getTemperatura());
            ps.setInt(6, p.getUsuarioId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Actualizar resultados de rupturas (Prensa hidráulica)
     */
    public boolean actualizar(PruebaCalidad p) {
        String sql = "UPDATE pruebas_calidad SET nota_venta_id=?, fecha_colado=?, resistencia_objetivo=?, "
                + "revenimiento=?, temperatura=?, r7=?, r14=?, r28=? WHERE id=?";

        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, p.getNotaVentaId());
            ps.setDate(2, new Date(p.getFechaColado().getTime()));
            ps.setInt(3, p.getResistenciaObjetivo());
            ps.setDouble(4, p.getRevenimiento());
            ps.setDouble(5, p.getTemperatura());
            ps.setDouble(6, p.getR7());
            ps.setDouble(7, p.getR14());
            ps.setDouble(8, p.getR28());
            ps.setInt(9, p.getId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean eliminar(int id) {
        String sql = "DELETE FROM pruebas_calidad WHERE id = ?";
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public PruebaCalidad obtenerPorIdEnPlanta(int id, Integer usuarioId, Integer plantaId) {
        String sql = "SELECT pc.* "
                + "FROM pruebas_calidad pc "
                + "JOIN notas_ventas nv ON nv.id = pc.nota_venta_id "
                + "WHERE pc.id = ? "
                + "AND (? IS NULL OR pc.usuario_id = ?) "
                + "AND (? IS NULL OR nv.planta_id = ?)";
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);

            if (usuarioId != null && usuarioId > 0) {
                ps.setInt(2, usuarioId);
                ps.setInt(3, usuarioId);
            } else {
                ps.setNull(2, Types.INTEGER);
                ps.setNull(3, Types.INTEGER);
            }

            if (plantaId != null && plantaId > 0) {
                ps.setInt(4, plantaId);
                ps.setInt(5, plantaId);
            } else {
                ps.setNull(4, Types.INTEGER);
                ps.setNull(5, Types.INTEGER);
            }

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearPrueba(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error en obtenerPorIdEnPlanta PruebaCalidadDAO: " + e.getMessage());
        }
        return null;
    }

    public boolean eliminarEnPlanta(int id, Integer usuarioId, Integer plantaId) {
        String sql = "DELETE pc "
                + "FROM pruebas_calidad pc "
                + "JOIN notas_ventas nv ON nv.id = pc.nota_venta_id "
                + "WHERE pc.id = ? "
                + "AND (? IS NULL OR pc.usuario_id = ?) "
                + "AND (? IS NULL OR nv.planta_id = ?)";
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);

            if (usuarioId != null && usuarioId > 0) {
                ps.setInt(2, usuarioId);
                ps.setInt(3, usuarioId);
            } else {
                ps.setNull(2, Types.INTEGER);
                ps.setNull(3, Types.INTEGER);
            }

            if (plantaId != null && plantaId > 0) {
                ps.setInt(4, plantaId);
                ps.setInt(5, plantaId);
            } else {
                ps.setNull(4, Types.INTEGER);
                ps.setNull(5, Types.INTEGER);
            }

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error en eliminarEnPlanta PruebaCalidadDAO: " + e.getMessage());
            return false;
        }
    }

    private PruebaCalidad mapearPrueba(ResultSet rs) throws SQLException {
        PruebaCalidad p = new PruebaCalidad();
        p.setId(rs.getInt("id"));
        p.setNotaVentaId(rs.getInt("nota_venta_id"));
        p.setFechaColado(rs.getDate("fecha_colado"));
        p.setResistenciaObjetivo(rs.getInt("resistencia_objetivo"));
        p.setRevenimiento(rs.getDouble("revenimiento"));
        p.setTemperatura(rs.getDouble("temperatura"));
        p.setR7(rs.getDouble("r7"));
        p.setR14(rs.getDouble("r14"));
        p.setR28(rs.getDouble("r28"));
        p.setUsuarioId(rs.getInt("usuario_id"));
        return p;
    }
}
