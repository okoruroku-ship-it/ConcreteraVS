package Sql;

import Modelos.Formula;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class FormulasDAO {

    private final Conexion conexion;

    public FormulasDAO() {
        this.conexion = new Conexion();
    }

    public boolean insertar(Formula formula) {
        boolean cCemento = tablaTieneColumna("formulas", "cemento");
        boolean cDiesel = tablaTieneColumna("formulas", "diesel");
        boolean cD46 = tablaTieneColumna("formulas", "d46");
        boolean cB19 = tablaTieneColumna("formulas", "b19");
        boolean cG34 = tablaTieneColumna("formulas", "grava_3_4");
        boolean cG38 = tablaTieneColumna("formulas", "grava_3_8");
        boolean cPlanta = tablaTieneColumna("formulas", "planta_id");

        StringBuilder cols = new StringBuilder("nombre_formula, arena, grava");
        StringBuilder vals = new StringBuilder("?, ?, ?");
        if (cCemento) { cols.append(", cemento"); vals.append(", ?"); }
        cols.append(", agua, aditivo1, aditivo2, aditivo3");
        vals.append(", ?, ?, ?, ?");
        if (cDiesel) { cols.append(", diesel"); vals.append(", ?"); }
        if (cD46) { cols.append(", d46"); vals.append(", ?"); }
        if (cB19) { cols.append(", b19"); vals.append(", ?"); }
        if (cG34) { cols.append(", grava_3_4"); vals.append(", ?"); }
        if (cG38) { cols.append(", grava_3_8"); vals.append(", ?"); }
        cols.append(", precio, usuario_id");
        vals.append(", ?, ?");
        if (cPlanta) { cols.append(", planta_id"); vals.append(", ?"); }

        String sql = "INSERT INTO formulas (" + cols + ") VALUES (" + vals + ")";
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            int i = 1;
            ps.setString(i++, formula.getNombreFormula());
            ps.setBigDecimal(i++, nz(formula.getArena()));
            ps.setBigDecimal(i++, nz(formula.getGrava()));
            if (cCemento) ps.setBigDecimal(i++, nz(formula.getCemento()));
            ps.setBigDecimal(i++, nz(formula.getAgua()));
            ps.setBigDecimal(i++, nz(formula.getAditivo1()));
            ps.setBigDecimal(i++, nz(formula.getAditivo2()));
            ps.setBigDecimal(i++, nz(formula.getAditivo3()));
            if (cDiesel) ps.setBigDecimal(i++, nz(formula.getDiesel()));
            if (cD46) ps.setBigDecimal(i++, nz(formula.getD46()));
            if (cB19) ps.setBigDecimal(i++, nz(formula.getB19()));
            if (cG34) ps.setBigDecimal(i++, nz(formula.getGrava34()));
            if (cG38) ps.setBigDecimal(i++, nz(formula.getGrava38()));
            ps.setBigDecimal(i++, nz(formula.getPrecio()));
            ps.setInt(i++, formula.getUsuarioId());
            if (cPlanta) {
                if (formula.getPlantaId() != null && formula.getPlantaId() > 0) {
                    ps.setInt(i, formula.getPlantaId());
                } else {
                    ps.setNull(i, java.sql.Types.INTEGER);
                }
            }
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[ERROR insertar formula] " + e.getMessage());
            return false;
        }
    }

    public List<Formula> listarPorUsuario(int usuarioId) {
        List<Formula> lista = new ArrayList<>();
        String sql = "SELECT * FROM formulas WHERE usuario_id = ? ORDER BY id DESC";
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapFormula(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("[ERROR listar formulas por usuario] " + e.getMessage());
        }
        return lista;
    }

    public List<Formula> listarPorUsuarioYPlanta(int usuarioId, Integer plantaId) {
        List<Formula> lista = new ArrayList<>();
        boolean cPlanta = tablaTieneColumna("formulas", "planta_id");
        String sql = cPlanta
                ? "SELECT * FROM formulas WHERE usuario_id = ? AND (? IS NULL OR ? <= 0 OR planta_id = ?) ORDER BY id DESC"
                : "SELECT * FROM formulas WHERE usuario_id = ? ORDER BY id DESC";
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            if (cPlanta) {
                ps.setObject(2, plantaId);
                ps.setObject(3, plantaId);
                ps.setObject(4, plantaId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapFormula(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("[ERROR listar formulas por usuario/planta] " + e.getMessage());
        }
        return lista;
    }

    public boolean actualizar(Formula formula) {
        boolean cCemento = tablaTieneColumna("formulas", "cemento");
        boolean cDiesel = tablaTieneColumna("formulas", "diesel");
        boolean cD46 = tablaTieneColumna("formulas", "d46");
        boolean cB19 = tablaTieneColumna("formulas", "b19");
        boolean cG34 = tablaTieneColumna("formulas", "grava_3_4");
        boolean cG38 = tablaTieneColumna("formulas", "grava_3_8");
        boolean cPlanta = tablaTieneColumna("formulas", "planta_id");

        StringBuilder sql = new StringBuilder("UPDATE formulas SET nombre_formula=?, arena=?, grava=?");
        if (cCemento) sql.append(", cemento=?");
        sql.append(", agua=?, aditivo1=?, aditivo2=?, aditivo3=?");
        if (cDiesel) sql.append(", diesel=?");
        if (cD46) sql.append(", d46=?");
        if (cB19) sql.append(", b19=?");
        if (cG34) sql.append(", grava_3_4=?");
        if (cG38) sql.append(", grava_3_8=?");
        if (cPlanta) sql.append(", planta_id=?");
        sql.append(", precio=? WHERE id=? AND usuario_id=?");

        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            int i = 1;
            ps.setString(i++, formula.getNombreFormula());
            ps.setBigDecimal(i++, nz(formula.getArena()));
            ps.setBigDecimal(i++, nz(formula.getGrava()));
            if (cCemento) ps.setBigDecimal(i++, nz(formula.getCemento()));
            ps.setBigDecimal(i++, nz(formula.getAgua()));
            ps.setBigDecimal(i++, nz(formula.getAditivo1()));
            ps.setBigDecimal(i++, nz(formula.getAditivo2()));
            ps.setBigDecimal(i++, nz(formula.getAditivo3()));
            if (cDiesel) ps.setBigDecimal(i++, nz(formula.getDiesel()));
            if (cD46) ps.setBigDecimal(i++, nz(formula.getD46()));
            if (cB19) ps.setBigDecimal(i++, nz(formula.getB19()));
            if (cG34) ps.setBigDecimal(i++, nz(formula.getGrava34()));
            if (cG38) ps.setBigDecimal(i++, nz(formula.getGrava38()));
            if (cPlanta) {
                if (formula.getPlantaId() != null && formula.getPlantaId() > 0) {
                    ps.setInt(i++, formula.getPlantaId());
                } else {
                    ps.setNull(i++, java.sql.Types.INTEGER);
                }
            }
            ps.setBigDecimal(i++, nz(formula.getPrecio()));
            ps.setInt(i++, formula.getId());
            ps.setInt(i, formula.getUsuarioId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[ERROR actualizar formula] " + e.getMessage());
            return false;
        }
    }

    public List<Formula> listar() {
        List<Formula> lista = new ArrayList<>();
        String sql = "SELECT * FROM formulas ORDER BY id DESC";
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapFormula(rs));
            }
        } catch (SQLException e) {
            System.err.println("[ERROR listar formulas] " + e.getMessage());
        }
        return lista;
    }

    public List<Formula> listarPorPlanta(Integer plantaId) {
        List<Formula> lista = new ArrayList<>();
        boolean cPlanta = tablaTieneColumna("formulas", "planta_id");
        String sql = cPlanta
                ? "SELECT * FROM formulas WHERE (? IS NULL OR ? <= 0 OR planta_id = ?) ORDER BY id DESC"
                : "SELECT * FROM formulas ORDER BY id DESC";
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (cPlanta) {
                ps.setObject(1, plantaId);
                ps.setObject(2, plantaId);
                ps.setObject(3, plantaId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapFormula(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("[ERROR listar formulas por planta] " + e.getMessage());
        }
        return lista;
    }

    public boolean eliminar(int id, int usuarioId) {
        String sql = "DELETE FROM formulas WHERE id = ? AND usuario_id = ?";
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, usuarioId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[ERROR eliminar formula] " + e.getMessage());
            return false;
        }
    }

    private Formula mapFormula(ResultSet rs) throws SQLException {
        Formula f = new Formula();
        f.setId(rs.getInt("id"));
        f.setNombreFormula(rs.getString("nombre_formula"));
        f.setArena(rs.getBigDecimal("arena"));
        f.setGrava(rs.getBigDecimal("grava"));
        f.setCemento(hasColumn(rs, "cemento") ? rs.getBigDecimal("cemento") : BigDecimal.ZERO);
        f.setAgua(rs.getBigDecimal("agua"));
        f.setAditivo1(rs.getBigDecimal("aditivo1"));
        f.setAditivo2(rs.getBigDecimal("aditivo2"));
        f.setAditivo3(rs.getBigDecimal("aditivo3"));
        f.setDiesel(hasColumn(rs, "diesel") ? rs.getBigDecimal("diesel") : BigDecimal.ZERO);
        f.setD46(hasColumn(rs, "d46") ? rs.getBigDecimal("d46") : BigDecimal.ZERO);
        f.setB19(hasColumn(rs, "b19") ? rs.getBigDecimal("b19") : BigDecimal.ZERO);
        f.setGrava34(hasColumn(rs, "grava_3_4") ? rs.getBigDecimal("grava_3_4") : BigDecimal.ZERO);
        f.setGrava38(hasColumn(rs, "grava_3_8") ? rs.getBigDecimal("grava_3_8") : BigDecimal.ZERO);
        f.setPrecio(rs.getBigDecimal("precio"));
        f.setUsuarioId(rs.getInt("usuario_id"));
        f.setPlantaId(hasColumn(rs, "planta_id") ? (Integer) rs.getObject("planta_id") : null);
        if (hasColumn(rs, "fecha_creacion")) f.setFechaCreacion(rs.getTimestamp("fecha_creacion"));
        if (hasColumn(rs, "fecha_actualizacion")) f.setFechaActualizacion(rs.getTimestamp("fecha_actualizacion"));
        return f;
    }

    private boolean hasColumn(ResultSet rs, String columnName) throws SQLException {
        ResultSetMetaData md = rs.getMetaData();
        for (int i = 1; i <= md.getColumnCount(); i++) {
            if (columnName.equalsIgnoreCase(md.getColumnName(i))) {
                return true;
            }
        }
        return false;
    }

    private boolean tablaTieneColumna(String tabla, String columna) {
        String sql = "SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? AND COLUMN_NAME = ?";
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tabla);
            ps.setString(2, columna);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("[WARN tablaTieneColumna] " + e.getMessage());
        }
        return false;
    }

    private BigDecimal nz(BigDecimal n) {
        return n == null ? BigDecimal.ZERO : n;
    }
}
