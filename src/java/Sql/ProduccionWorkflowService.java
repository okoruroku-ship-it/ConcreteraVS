package Sql;

import Modelos.SurtidoResultado;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ProduccionWorkflowService {

    private final Conexion conexion = new Conexion();
    private final CronogramaProduccionDAO cronogramaDAO = new CronogramaProduccionDAO();

    public SurtidoResultado surtirPedido(int notaVentaId, int formulaId, BigDecimal volumenM3, int plantaId, int usuarioId,
                                         String destino, String observaciones) {
        SurtidoResultado out = new SurtidoResultado();

        if (volumenM3 == null || volumenM3.compareTo(BigDecimal.ZERO) <= 0) {
            out.setSuccess(false);
            out.setMessage("El volumen a surtir debe ser mayor a cero");
            return out;
        }

        try (Connection con = conexion.getDataSource().getConnection()) {
            con.setAutoCommit(false);
            try {
                Integer clienteId = validarNotaVenta(con, notaVentaId, plantaId);
                if (clienteId == null) {
                    con.rollback();
                    out.setSuccess(false);
                    out.setMessage("La nota de venta no existe o no pertenece a la planta");
                    return out;
                }

                VolumenNota volumenNota = obtenerVolumenNota(con, notaVentaId);
                if (volumenNota.programado.compareTo(BigDecimal.ZERO) <= 0) {
                    con.rollback();
                    out.setSuccess(false);
                    out.setMessage("La nota no tiene volumen programado (m3). Actualiza la venta antes de surtir.");
                    return out;
                }
                if (volumenNota.faltante.compareTo(BigDecimal.ZERO) <= 0) {
                    con.rollback();
                    out.setSuccess(false);
                    out.setMessage("La nota ya no tiene m3 pendientes por surtir.");
                    return out;
                }
                if (volumenM3.compareTo(volumenNota.faltante) > 0) {
                    con.rollback();
                    out.setSuccess(false);
                    out.setMessage("No puedes surtir " + volumenM3.toPlainString()
                            + " m3. Faltan por surtir " + volumenNota.faltante.toPlainString() + " m3.");
                    return out;
                }

                FormulaData formula = cargarFormula(con, formulaId);
                if (formula == null) {
                    con.rollback();
                    out.setSuccess(false);
                    out.setMessage("La formula seleccionada no existe");
                    return out;
                }

                Map<String, BigDecimal> requerimientos = calcularRequerimientos(formula, volumenM3);
                for (Map.Entry<String, BigDecimal> req : requerimientos.entrySet()) {
                    if (req.getValue().compareTo(BigDecimal.ZERO) > 0) {
                        boolean ok = descontarMaterialAtomico(con, plantaId, req.getKey(), req.getValue(), notaVentaId, formulaId, usuarioId);
                        if (!ok) {
                            con.rollback();
                            out.setSuccess(false);
                            out.setMessage("Stock insuficiente para material " + req.getKey());
                            return out;
                        }
                    }
                }

                String folio = "REM-ATN-" + notaVentaId + "-" + System.currentTimeMillis();
                int remisionId = crearRemision(con, folio, notaVentaId, clienteId, formula.nombreFormula, volumenM3, usuarioId, destino, observaciones);

                VolumenNota despues = obtenerVolumenNota(con, notaVentaId);
                boolean surtidoCompleto = despues.faltante.compareTo(BigDecimal.ZERO) <= 0;

                actualizarNotaTrasSurtido(con, notaVentaId, formulaId, surtidoCompleto);
                cronogramaDAO.actualizarEstadoPorNota(notaVentaId, surtidoCompleto ? "SURTIDO" : "PARCIAL");

                con.commit();

                out.setSuccess(true);
                out.setMessage("Pedido surtido correctamente");
                out.setRemisionId(remisionId);
                out.setFolioRemision(folio);
                out.setVolumenProgramadoM3(despues.programado.doubleValue());
                out.setVolumenSurtidoM3(despues.surtido.doubleValue());
                out.setVolumenFaltanteM3(despues.faltante.doubleValue());
                out.setEstadoAgenda(surtidoCompleto ? "SURTIDO" : "PARCIAL");
                return out;
            } catch (SQLException ex) {
                con.rollback();
                out.setSuccess(false);
                out.setMessage("Error de surtido: " + ex.getMessage());
                return out;
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            out.setSuccess(false);
            out.setMessage("No se pudo iniciar transaccion: " + ex.getMessage());
            return out;
        }
    }

    private VolumenNota obtenerVolumenNota(Connection con, int notaVentaId) throws SQLException {
        String sql = "SELECT IFNULL(nv.volumen_m3, 0) AS programado_m3, "
                + "IFNULL((SELECT SUM(IFNULL(r.cantidad,0)) FROM remisiones r WHERE r.nota_venta_id = nv.id), 0) AS surtido_m3 "
                + "FROM notas_ventas nv WHERE nv.id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, notaVentaId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return new VolumenNota(BigDecimal.ZERO, BigDecimal.ZERO);
                }
                BigDecimal programado = valor(rs.getBigDecimal("programado_m3")).setScale(3, RoundingMode.HALF_UP);
                BigDecimal surtido = valor(rs.getBigDecimal("surtido_m3")).setScale(3, RoundingMode.HALF_UP);
                return new VolumenNota(programado, surtido);
            }
        }
    }

    private Integer validarNotaVenta(Connection con, int notaVentaId, int plantaId) throws SQLException {
        String sql = "SELECT cliente, planta_id FROM notas_ventas WHERE id = ? FOR UPDATE";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, notaVentaId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                int plantaNota = rs.getInt("planta_id");
                if (plantaId > 0 && plantaNota > 0 && plantaNota != plantaId) {
                    return null;
                }
                return rs.getInt("cliente");
            }
        }
    }

    private boolean validarAprobacionLaboratorio(Connection con, int notaVentaId) throws SQLException {
        String sql = "SELECT 1 FROM laboratorio_aprobaciones WHERE nota_venta_id = ? AND estado = 'APROBADO' LIMIT 1";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, notaVentaId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private FormulaData cargarFormula(Connection con, int formulaId) throws SQLException {
        String sql = "SELECT * FROM formulas WHERE id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, formulaId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                FormulaData f = new FormulaData();
                f.id = rs.getInt("id");
                f.nombreFormula = rs.getString("nombre_formula");
                f.arena = valor(rs.getBigDecimal("arena"));
                f.grava = valor(rs.getBigDecimal("grava"));
                f.cemento = valor(rs.getBigDecimal("cemento"));
                f.agua = valor(rs.getBigDecimal("agua"));
                f.aditivo1 = valor(rs.getBigDecimal("aditivo1"));
                f.aditivo2 = valor(rs.getBigDecimal("aditivo2"));
                f.aditivo3 = valor(rs.getBigDecimal("aditivo3"));
                f.diesel = getCol(rs, "diesel");
                f.d46 = getCol(rs, "d46");
                f.b19 = getCol(rs, "b19");
                f.grava34 = getCol(rs, "grava_3_4");
                f.grava38 = getCol(rs, "grava_3_8");
                return f;
            }
        }
    }

    private BigDecimal valor(BigDecimal n) {
        return n == null ? BigDecimal.ZERO : n;
    }

    private Map<String, BigDecimal> calcularRequerimientos(FormulaData f, BigDecimal volumenM3) {
        Map<String, BigDecimal> req = new LinkedHashMap<String, BigDecimal>();
        req.put("ARENA", f.arena.multiply(volumenM3));
        req.put("GRAVA", f.grava.multiply(volumenM3));
        req.put("CEMENTO", f.cemento.multiply(volumenM3));
        req.put("AGUA", f.agua.multiply(volumenM3));
        req.put("ADITIVO1", f.aditivo1.multiply(volumenM3));
        req.put("ADITIVO2", f.aditivo2.multiply(volumenM3));
        req.put("ADITIVO3", f.aditivo3.multiply(volumenM3));
        req.put("DIESEL", f.diesel.multiply(volumenM3));
        req.put("D46", f.d46.multiply(volumenM3));
        req.put("B19", f.b19.multiply(volumenM3));
        req.put("GRAVA_3_4", f.grava34.multiply(volumenM3));
        req.put("GRAVA_3_8", f.grava38.multiply(volumenM3));
        return req;
    }

    private boolean descontarMaterialAtomico(Connection con, int plantaId, String materialTipo, BigDecimal requerido,
                                             int notaVentaId, int formulaId, int usuarioId) throws SQLException {
        String selectSql = "SELECT id, cantidad FROM inventario_agregados WHERE planta_id = ? AND UPPER(material_tipo) IN (%s) ORDER BY cantidad DESC FOR UPDATE";
        String updateSql = "UPDATE inventario_agregados SET cantidad = cantidad - ?, ultima_actualizacion = CURRENT_TIMESTAMP WHERE id = ?";
        String insertMovSql = "INSERT INTO movimientos_inventario_agregados (inventario_agregado_id, nota_venta_id, formula_id, tipo_movimiento, cantidad, usuario_id, observaciones) VALUES (?, ?, ?, 'SALIDA_PRODUCCION', ?, ?, ?)";

        List<RowStock> lotes = new ArrayList<RowStock>();
        List<String> aliases = aliasesMaterial(materialTipo);
        String placeholders = String.join(",", java.util.Collections.nCopies(aliases.size(), "?"));
        try (PreparedStatement ps = con.prepareStatement(String.format(selectSql, placeholders))) {
            ps.setInt(1, plantaId);
            for (int idx = 0; idx < aliases.size(); idx++) {
                ps.setString(idx + 2, aliases.get(idx).toUpperCase());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    RowStock row = new RowStock();
                    row.id = rs.getInt("id");
                    row.cantidad = rs.getBigDecimal("cantidad");
                    lotes.add(row);
                }
            }
        }

        BigDecimal disponible = BigDecimal.ZERO;
        for (RowStock row : lotes) {
            disponible = disponible.add(valor(row.cantidad));
        }
        if (disponible.compareTo(requerido) < 0) {
            return false;
        }

        BigDecimal restante = requerido;
        for (RowStock row : lotes) {
            if (restante.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }
            BigDecimal stock = valor(row.cantidad);
            BigDecimal descuento = stock.min(restante).setScale(3, RoundingMode.HALF_UP);
            if (descuento.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            try (PreparedStatement up = con.prepareStatement(updateSql)) {
                up.setBigDecimal(1, descuento);
                up.setInt(2, row.id);
                up.executeUpdate();
            }

            try (PreparedStatement mov = con.prepareStatement(insertMovSql)) {
                mov.setInt(1, row.id);
                mov.setInt(2, notaVentaId);
                mov.setInt(3, formulaId);
                mov.setBigDecimal(4, descuento);
                mov.setInt(5, usuarioId);
                mov.setString(6, "Surtido por formula - " + materialTipo);
                mov.executeUpdate();
            }

            restante = restante.subtract(descuento);
        }

        return restante.compareTo(BigDecimal.ZERO) <= 0;
    }

    private List<String> aliasesMaterial(String materialTipo) {
        String key = materialTipo == null ? "" : materialTipo.toUpperCase();
        List<String> a = new ArrayList<String>();
        if ("GRAVA_3_4".equals(key)) {
            a.add("GRAVA_3_4");
            a.add("GRAVA 3/4");
            a.add("GRAVA3/4");
            return a;
        }
        if ("GRAVA_3_8".equals(key)) {
            a.add("GRAVA_3_8");
            a.add("GRAVA 3/8");
            a.add("GRAVA3/8");
            return a;
        }
        a.add(key);
        return a;
    }

    private BigDecimal getCol(ResultSet rs, String col) throws SQLException {
        try {
            rs.findColumn(col);
            return valor(rs.getBigDecimal(col));
        } catch (SQLException ex) {
            return BigDecimal.ZERO;
        }
    }

    private int crearRemision(Connection con, String folio, int notaVentaId, int clienteId, String nombreFormula,
                              BigDecimal volumenM3, int usuarioId, String destino, String observaciones) throws SQLException {
        String sql = "INSERT INTO remisiones (folio, nota_venta_id, cliente_id, transportista, frente, num_contrato, destino, tipo_contratacion, observaciones, producto, cantidad, usuario_registro, fecha_entrega) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, folio);
            ps.setInt(2, notaVentaId);
            ps.setInt(3, clienteId);
            ps.setString(4, "Por asignar");
            ps.setString(5, "Por asignar");
            ps.setString(6, "NA");
            ps.setString(7, destino == null ? "Sin destino" : destino);
            ps.setString(8, "Atencion");
            ps.setString(9, observaciones == null ? "Remision generada automaticamente por surtido" : observaciones);
            ps.setString(10, "Concreto " + nombreFormula);
            ps.setBigDecimal(11, volumenM3.setScale(3, RoundingMode.HALF_UP));
            ps.setInt(12, usuarioId);
            ps.setTimestamp(13, Timestamp.valueOf(LocalDateTime.now()));
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return -1;
    }

    private void actualizarNotaTrasSurtido(Connection con, int notaVentaId, int formulaId, boolean surtidoCompleto) throws SQLException {
        String estatus = surtidoCompleto ? "Suministrada" : "En produccion";
        String estadoVenta = surtidoCompleto ? "Suministrada" : "En produccion";
        String sql = "UPDATE notas_ventas SET estatus = ?, formula_id = ?, estado_venta = ? WHERE id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, estatus);
            ps.setInt(2, formulaId);
            ps.setString(3, estadoVenta);
            ps.setInt(4, notaVentaId);
            ps.executeUpdate();
        }
    }

    private static class RowStock {
        int id;
        BigDecimal cantidad;
    }

    private static class FormulaData {
        int id;
        String nombreFormula;
        BigDecimal arena;
        BigDecimal grava;
        BigDecimal cemento;
        BigDecimal agua;
        BigDecimal aditivo1;
        BigDecimal aditivo2;
        BigDecimal aditivo3;
        BigDecimal diesel;
        BigDecimal d46;
        BigDecimal b19;
        BigDecimal grava34;
        BigDecimal grava38;
    }

    private static class VolumenNota {
        BigDecimal programado;
        BigDecimal surtido;
        BigDecimal faltante;

        VolumenNota(BigDecimal programado, BigDecimal surtido) {
            this.programado = programado == null ? BigDecimal.ZERO : programado;
            this.surtido = surtido == null ? BigDecimal.ZERO : surtido;
            this.faltante = this.programado.subtract(this.surtido);
            if (this.faltante.compareTo(BigDecimal.ZERO) < 0) {
                this.faltante = BigDecimal.ZERO;
            }
            this.faltante = this.faltante.setScale(3, RoundingMode.HALF_UP);
        }
    }
}
