package Sql;

import Modelos.Mantenimiento;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MantenimientosDAO {

    private Conexion conexion;

    public MantenimientosDAO() {
        this.conexion = new Conexion();
    }

    // Generar folio único
    private String generarFolio() {
        long timestamp = System.currentTimeMillis();
        return "MT-" + timestamp;
    }

    // Insertar nueva solicitud de mantenimiento
    public void insertarSolicitud(Mantenimiento m) throws SQLException {
        String sql = "INSERT INTO mantenimientos(folio, tipoCamion, descripcionProblema, responsableGerente, fechaSolicitud, estado) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = conexion.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, generarFolio());
            ps.setString(2, m.getTipoCamion());
            ps.setString(3, m.getDescripcionProblema());
            ps.setString(4, m.getResponsableGerente());
            ps.setDate(5, new java.sql.Date(m.getFechaSolicitud().getTime()));
            ps.setString(6, "PENDIENTE");

            ps.executeUpdate();
        }
    }

    // Listar solicitudes pendientes
    public List<Mantenimiento> listarSolicitudesPendientes() throws SQLException {
        List<Mantenimiento> lista = new ArrayList<>();
        String sql = "SELECT * FROM mantenimientos WHERE estado='PENDIENTE' ORDER BY fechaSolicitud DESC";
        try (Connection conn = conexion.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Mantenimiento m = new Mantenimiento();
                m.setId(rs.getInt("id"));
                m.setFolio(rs.getString("folio"));
                m.setTipoCamion(rs.getString("tipoCamion"));
                m.setDescripcionProblema(rs.getString("descripcionProblema"));
                m.setResponsableGerente(rs.getString("responsableGerente"));
                m.setFechaSolicitud(rs.getDate("fechaSolicitud"));
                m.setEstado(rs.getString("estado"));
                m.setPresupuesto(rs.getDouble("presupuesto"));
                lista.add(m);
            }
        }
        return lista;
    }

    // Aprobar solicitud y asignar presupuesto
    public boolean aprobarSolicitud(int id, double presupuesto) throws SQLException {
        String sql = "UPDATE mantenimientos SET estado='APROBADO', presupuesto=? WHERE id=?";
        try (Connection conn = conexion.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, presupuesto);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }
    public List<Mantenimiento> obtenerTodos() throws SQLException {
    List<Mantenimiento> lista = new ArrayList<>();
    String sql = "SELECT * FROM mantenimientos ORDER BY fechaSolicitud DESC";

    try (Connection con = conexion.getDataSource().getConnection();
         PreparedStatement ps = con.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {
            Mantenimiento m = new Mantenimiento();
            m.setId(rs.getInt("id"));
            m.setFolio(rs.getString("folio"));
            m.setTipoCamion(rs.getString("tipoCamion"));
            m.setFechaSolicitud(rs.getDate("fechaSolicitud"));
            m.setEstado(rs.getString("estado"));
            m.setPresupuesto(rs.getDouble("presupuesto"));
            m.setDescripcionProblema(rs.getString("descripcionProblema"));
            m.setResponsableGerente(rs.getString("responsableGerente"));
            lista.add(m);
        }
    }
    return lista;
}

    public Mantenimiento obtenerPorId(int id) throws SQLException {
        String sql = "SELECT * FROM mantenimientos WHERE id = ? LIMIT 1";
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Mantenimiento m = new Mantenimiento();
                    m.setId(rs.getInt("id"));
                    m.setFolio(rs.getString("folio"));
                    m.setTipoCamion(rs.getString("tipoCamion"));
                    m.setDescripcionProblema(rs.getString("descripcionProblema"));
                    m.setResponsableGerente(rs.getString("responsableGerente"));
                    m.setFechaSolicitud(rs.getDate("fechaSolicitud"));
                    m.setEstado(rs.getString("estado"));
                    m.setPresupuesto(rs.getDouble("presupuesto"));
                    return m;
                }
            }
        }
        return null;
    }
    // Rechazar solicitud
    public boolean rechazarSolicitud(int id) throws SQLException {
        String sql = "UPDATE mantenimientos SET estado='RECHAZADO' WHERE id=?";
        try (Connection conn = conexion.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
