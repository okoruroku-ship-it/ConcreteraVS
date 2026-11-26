package Sql;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ERPModulesDAO {

    private final Conexion conexion = new Conexion();

    public boolean programarDespacho(int notaVentaId, Integer remisionId, Integer unidadId, Integer choferId,
                                     String ruta, Timestamp ventanaInicio, Timestamp ventanaFin) {
        String sql = "INSERT INTO despacho_programacion (nota_venta_id, remision_id, unidad_id, chofer_id, ruta, ventana_inicio, ventana_fin, estado) VALUES (?, ?, ?, ?, ?, ?, ?, 'PROGRAMADO')";
        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, notaVentaId);
            if (remisionId != null) ps.setInt(2, remisionId); else ps.setNull(2, java.sql.Types.INTEGER);
            if (unidadId != null) ps.setInt(3, unidadId); else ps.setNull(3, java.sql.Types.INTEGER);
            if (choferId != null) ps.setInt(4, choferId); else ps.setNull(4, java.sql.Types.INTEGER);
            ps.setString(5, ruta);
            ps.setTimestamp(6, ventanaInicio);
            ps.setTimestamp(7, ventanaFin);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error programarDespacho: " + e.getMessage());
            return false;
        }
    }

    public List<Map<String, Object>> listarDespachos(Integer plantaId) {
        String sql = "SELECT d.id, d.nota_venta_id, d.remision_id, d.unidad_id, d.chofer_id, d.ruta, d.ventana_inicio, d.ventana_fin, d.estado, d.fecha_registro, "
                + "IFNULL(c.nombre, '') AS cliente_nombre, IFNULL(u.placas, '') AS unidad_placas "
                + "FROM despacho_programacion d "
                + "LEFT JOIN notas_ventas n ON n.id = d.nota_venta_id "
                + "LEFT JOIN clientes c ON c.id = n.cliente "
                + "LEFT JOIN unidades_moviles u ON u.id = d.unidad_id "
                + "WHERE (? IS NULL OR ? <= 0 OR n.planta_id = ?) "
                + "ORDER BY d.fecha_registro DESC";
        return queryRows(sql, plantaId, plantaId, plantaId);
    }

    public boolean guardarContrato(Integer id, int clienteId, Integer plantaId, BigDecimal precioBaseM3,
                                   BigDecimal ajusteDistancia, BigDecimal ajusteHorario,
                                   java.sql.Date inicio, java.sql.Date fin, String estatus) {
        String insert = "INSERT INTO contratos_comerciales (cliente_id, planta_id, precio_base_m3, ajuste_distancia, ajuste_horario, vigencia_inicio, vigencia_fin, estatus) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        String update = "UPDATE contratos_comerciales SET cliente_id=?, planta_id=?, precio_base_m3=?, ajuste_distancia=?, ajuste_horario=?, vigencia_inicio=?, vigencia_fin=?, estatus=? WHERE id=?";
        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(id == null ? insert : update)) {
            ps.setInt(1, clienteId);
            if (plantaId != null) ps.setInt(2, plantaId); else ps.setNull(2, java.sql.Types.INTEGER);
            ps.setBigDecimal(3, precioBaseM3);
            ps.setBigDecimal(4, ajusteDistancia);
            ps.setBigDecimal(5, ajusteHorario);
            ps.setDate(6, inicio);
            ps.setDate(7, fin);
            ps.setString(8, estatus);
            if (id != null) ps.setInt(9, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error guardarContrato: " + e.getMessage());
            return false;
        }
    }

    public BigDecimal calcularPrecioContrato(int clienteId, int plantaId, BigDecimal m3, BigDecimal factorDistancia, BigDecimal factorHorario) {
        String sql = "SELECT precio_base_m3, ajuste_distancia, ajuste_horario FROM contratos_comerciales WHERE cliente_id = ? AND (planta_id IS NULL OR planta_id = ?) AND estatus = 'ACTIVO' ORDER BY planta_id DESC, id DESC LIMIT 1";
        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, clienteId);
            ps.setInt(2, plantaId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    BigDecimal base = rs.getBigDecimal("precio_base_m3");
                    BigDecimal ad = rs.getBigDecimal("ajuste_distancia");
                    BigDecimal ah = rs.getBigDecimal("ajuste_horario");
                    BigDecimal precioM3 = base.add(ad.multiply(factorDistancia)).add(ah.multiply(factorHorario));
                    return precioM3.multiply(m3).setScale(2, java.math.RoundingMode.HALF_UP);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error calcularPrecioContrato: " + e.getMessage());
        }
        return BigDecimal.ZERO;
    }

    public int crearProspecto(String nombreObra, String clientePotencial, String etapa, BigDecimal probabilidad,
                              BigDecimal montoEstimado, Integer vendedorId, Integer plantaId) {
        String sql = "INSERT INTO crm_prospectos (nombre_obra, cliente_potencial, etapa, probabilidad, monto_estimado, vendedor_id, planta_id) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nombreObra);
            ps.setString(2, clientePotencial);
            ps.setString(3, etapa);
            ps.setBigDecimal(4, probabilidad);
            ps.setBigDecimal(5, montoEstimado);
            if (vendedorId != null) ps.setInt(6, vendedorId); else ps.setNull(6, java.sql.Types.INTEGER);
            if (plantaId != null) ps.setInt(7, plantaId); else ps.setNull(7, java.sql.Types.INTEGER);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error crearProspecto: " + e.getMessage());
        }
        return -1;
    }

    public boolean registrarActividadCRM(int prospectoId, String tipo, String descripcion, Timestamp fechaActividad, Integer usuarioId) {
        String sql = "INSERT INTO crm_actividades (prospecto_id, tipo, descripcion, fecha_actividad, usuario_id) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, prospectoId);
            ps.setString(2, tipo);
            ps.setString(3, descripcion);
            ps.setTimestamp(4, fechaActividad);
            if (usuarioId != null) ps.setInt(5, usuarioId); else ps.setNull(5, java.sql.Types.INTEGER);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error registrarActividadCRM: " + e.getMessage());
            return false;
        }
    }

    public Map<String, Object> forecastCRM(Integer plantaId) {
        Map<String, Object> out = new HashMap<String, Object>();
        String sql = "SELECT IFNULL(SUM(monto_estimado),0) AS monto_total, IFNULL(SUM(monto_estimado * (probabilidad/100)),0) AS monto_ponderado, COUNT(*) AS prospectos FROM crm_prospectos WHERE (? IS NULL OR planta_id = ?)";
        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            if (plantaId != null) {
                ps.setInt(1, plantaId);
                ps.setInt(2, plantaId);
            } else {
                ps.setNull(1, java.sql.Types.INTEGER);
                ps.setNull(2, java.sql.Types.INTEGER);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    out.put("montoTotal", rs.getBigDecimal("monto_total"));
                    out.put("montoPonderado", rs.getBigDecimal("monto_ponderado"));
                    out.put("prospectos", rs.getInt("prospectos"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error forecastCRM: " + e.getMessage());
        }
        return out;
    }

    public Map<String, Object> portalCliente(int clienteId) {
        Map<String, Object> out = new HashMap<String, Object>();
        out.put("cliente", queryRows("SELECT id, nombre, telefono, correo, direccion FROM clientes WHERE id = ?", clienteId));
        out.put("ventas", queryRows("SELECT id, fecha, total, estado_venta, tipo_pago, estatus FROM notas_ventas WHERE cliente = ? ORDER BY fecha DESC", clienteId));
        out.put("pagos", queryRows("SELECT p.id, p.nota_venta_id, p.monto, p.metodo_pago, p.referencia, p.fecha_registro FROM pagos p JOIN notas_ventas n ON n.id = p.nota_venta_id WHERE n.cliente = ? ORDER BY p.fecha_registro DESC", clienteId));
        out.put("pedidos", queryRows("SELECT * FROM pedidos WHERE cliente = ? ORDER BY fecha DESC", clienteId));
        out.put("remisiones", queryRows("SELECT * FROM remisiones WHERE cliente_id = ? ORDER BY fecha_entrega DESC", clienteId));
        out.put("facturas", queryRows("SELECT * FROM cfdi_eventos c JOIN notas_ventas n ON n.id = c.nota_venta_id WHERE n.cliente = ? ORDER BY c.fecha_evento DESC", clienteId));
        out.put("saldo", scalarDecimalOne("SELECT IFNULL(SUM(n.total - IFNULL((SELECT SUM(p.monto) FROM pagos p WHERE p.nota_venta_id = n.id),0)),0) FROM notas_ventas n WHERE n.cliente = ?", clienteId));
        return out;
    }

    public boolean reprogramarCronograma(int agendaId, Timestamp fechaProgramada, String estado) {
        String sql = "UPDATE agenda_pedidos SET fecha_programada = ?, estado = ? WHERE id = ?";
        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setTimestamp(1, fechaProgramada);
            ps.setString(2, estado);
            ps.setInt(3, agendaId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error reprogramarCronograma: " + e.getMessage());
            return false;
        }
    }

    public List<Map<String, Object>> listarCronograma(Integer plantaId) {
        String sql = "SELECT a.id, a.nota_venta_id, a.planta_id, a.fecha_programada, a.estado, a.fecha_registro, "
                + "n.formula_id, n.total, IFNULL(c.nombre, '') AS cliente_nombre "
                + "FROM agenda_pedidos a "
                + "LEFT JOIN notas_ventas n ON n.id = a.nota_venta_id "
                + "LEFT JOIN clientes c ON c.id = n.cliente "
                + "WHERE (? IS NULL OR ? <= 0 OR a.planta_id = ?) "
                + "ORDER BY a.fecha_programada DESC";
        return queryRows(sql, plantaId, plantaId, plantaId);
    }

    public Map<String, Object> costeoRealM3(int plantaId, Integer notaVentaId, BigDecimal volumenM3, BigDecimal costoFijo, BigDecimal costoVariable) {
        Map<String, Object> out = new HashMap<String, Object>();
        BigDecimal consumo = scalarDecimalOne("SELECT IFNULL(SUM(cantidad),0) FROM movimientos_inventario_agregados WHERE tipo_movimiento = 'SALIDA_PRODUCCION' AND (? IS NULL OR nota_venta_id = ?)", notaVentaId);
        BigDecimal costoTotal = consumo.multiply(costoVariable).add(costoFijo);
        BigDecimal costoM3 = volumenM3.compareTo(BigDecimal.ZERO) > 0 ? costoTotal.divide(volumenM3, 4, java.math.RoundingMode.HALF_UP) : BigDecimal.ZERO;
        out.put("consumo", consumo);
        out.put("costoTotal", costoTotal);
        out.put("costoM3", costoM3);
        out.put("plantaId", plantaId);
        out.put("notaVentaId", notaVentaId);
        return out;
    }

    public Map<String, Object> simulacionWhatIf(BigDecimal precioVentaM3, BigDecimal costoActualM3, BigDecimal deltaCostoPct,
                                                 BigDecimal deltaPrecioPct, BigDecimal volumenM3) {
        Map<String, Object> out = new HashMap<String, Object>();
        BigDecimal nuevoCostoM3 = costoActualM3.multiply(BigDecimal.ONE.add(deltaCostoPct.divide(new BigDecimal("100"), 6, java.math.RoundingMode.HALF_UP)));
        BigDecimal nuevoPrecioM3 = precioVentaM3.multiply(BigDecimal.ONE.add(deltaPrecioPct.divide(new BigDecimal("100"), 6, java.math.RoundingMode.HALF_UP)));
        BigDecimal margenActual = precioVentaM3.subtract(costoActualM3).multiply(volumenM3);
        BigDecimal margenSimulado = nuevoPrecioM3.subtract(nuevoCostoM3).multiply(volumenM3);
        out.put("margenActual", margenActual.setScale(2, java.math.RoundingMode.HALF_UP));
        out.put("margenSimulado", margenSimulado.setScale(2, java.math.RoundingMode.HALF_UP));
        out.put("deltaMargen", margenSimulado.subtract(margenActual).setScale(2, java.math.RoundingMode.HALF_UP));
        return out;
    }

    public boolean registrarMuestra(int notaVentaId, Integer agendaId, Integer remisionId, Integer formulaId, String codigoMuestra,
                                    String consistencia, BigDecimal altura, String resistencias, Timestamp fechaToma,
                                    int edadObjetivo, BigDecimal resistenciaObjetivo, BigDecimal revenimiento, BigDecimal temperatura,
                                    String fotoUrl, Integer usuarioId) {
        String sql = "INSERT INTO laboratorio_muestras (nota_venta_id, agenda_id, remision_id, formula_id, codigo_muestra, consistencia, altura, resistencias, fecha_toma, edad_objetivo_dias, resistencia_objetivo, revenimiento, temperatura, foto_url, usuario_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, notaVentaId);
            if (agendaId != null) ps.setInt(2, agendaId); else ps.setNull(2, java.sql.Types.INTEGER);
            if (remisionId != null) ps.setInt(3, remisionId); else ps.setNull(3, java.sql.Types.INTEGER);
            if (formulaId != null) ps.setInt(4, formulaId); else ps.setNull(4, java.sql.Types.INTEGER);
            ps.setString(5, codigoMuestra);
            ps.setString(6, consistencia);
            if (altura != null) ps.setBigDecimal(7, altura); else ps.setNull(7, java.sql.Types.DECIMAL);
            ps.setString(8, resistencias);
            ps.setTimestamp(9, fechaToma);
            ps.setInt(10, edadObjetivo);
            ps.setBigDecimal(11, resistenciaObjetivo);
            if (revenimiento != null) ps.setBigDecimal(12, revenimiento); else ps.setNull(12, java.sql.Types.DECIMAL);
            if (temperatura != null) ps.setBigDecimal(13, temperatura); else ps.setNull(13, java.sql.Types.DECIMAL);
            ps.setString(14, fotoUrl);
            if (usuarioId != null) ps.setInt(15, usuarioId); else ps.setNull(15, java.sql.Types.INTEGER);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error registrarMuestra: " + e.getMessage());
            return false;
        }
    }

    public List<Map<String, Object>> listarMuestras(Integer plantaId) {
        String sql = "SELECT m.id, m.nota_venta_id, m.agenda_id, m.remision_id, m.formula_id, m.codigo_muestra, m.consistencia, m.altura, m.resistencias, m.fecha_toma, m.edad_objetivo_dias, "
                + "m.resistencia_objetivo, m.revenimiento, m.temperatura, m.foto_url, m.resultado_resistencia, m.estado, m.fecha_registro, "
                + "a.estado AS agenda_estado, "
                + "IFNULL(c.nombre, '') AS cliente_nombre, IFNULL(f.nombre_formula, '') AS formula_nombre "
                + "FROM laboratorio_muestras m "
                + "LEFT JOIN notas_ventas n ON n.id = m.nota_venta_id "
                + "LEFT JOIN agenda_pedidos a ON a.id = m.agenda_id "
                + "LEFT JOIN clientes c ON c.id = n.cliente "
                + "LEFT JOIN formulas f ON f.id = m.formula_id "
                + "WHERE (? IS NULL OR ? <= 0 OR n.planta_id = ?) "
                + "ORDER BY m.fecha_registro DESC";
        return queryRows(sql, plantaId, plantaId, plantaId);
    }

    public boolean registrarNoConformidad(Integer muestraId, Integer formulaId, Integer notaVentaId, String tipo,
                                          String severidad, String descripcion, String accionCorrectiva, boolean bloquearFormula) {
        String sql = "INSERT INTO laboratorio_no_conformidades (muestra_id, formula_id, nota_venta_id, tipo, severidad, descripcion, accion_correctiva, estado) VALUES (?, ?, ?, ?, ?, ?, ?, 'ABIERTA')";
        try (Connection con = conexion.getDataSource().getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                if (muestraId != null) ps.setInt(1, muestraId); else ps.setNull(1, java.sql.Types.INTEGER);
                if (formulaId != null) ps.setInt(2, formulaId); else ps.setNull(2, java.sql.Types.INTEGER);
                if (notaVentaId != null) ps.setInt(3, notaVentaId); else ps.setNull(3, java.sql.Types.INTEGER);
                ps.setString(4, tipo);
                ps.setString(5, severidad);
                ps.setString(6, descripcion);
                ps.setString(7, accionCorrectiva);
                ps.executeUpdate();
            }

            if (bloquearFormula && formulaId != null) {
                try (PreparedStatement ps = con.prepareStatement("UPDATE formulas SET bloqueada = 1, motivo_bloqueo = ? WHERE id = ?")) {
                    ps.setString(1, "No conformidad: " + tipo);
                    ps.setInt(2, formulaId);
                    ps.executeUpdate();
                }
            }

            con.commit();
            return true;
        } catch (SQLException e) {
            System.err.println("Error registrarNoConformidad: " + e.getMessage());
            return false;
        }
    }

    public List<Map<String, Object>> listarNoConformidades(Integer plantaId) {
        String sql = "SELECT nc.id, nc.muestra_id, nc.formula_id, nc.nota_venta_id, nc.tipo, nc.severidad, nc.descripcion, nc.accion_correctiva, nc.estado, nc.fecha_registro, "
                + "IFNULL(m.codigo_muestra, '') AS codigo_muestra, IFNULL(f.nombre_formula, '') AS formula_nombre "
                + "FROM laboratorio_no_conformidades nc "
                + "LEFT JOIN laboratorio_muestras m ON m.id = nc.muestra_id "
                + "LEFT JOIN formulas f ON f.id = nc.formula_id "
                + "LEFT JOIN notas_ventas n ON n.id = COALESCE(nc.nota_venta_id, m.nota_venta_id) "
                + "WHERE (? IS NULL OR ? <= 0 OR n.planta_id = ?) "
                + "ORDER BY nc.fecha_registro DESC";
        return queryRows(sql, plantaId, plantaId, plantaId);
    }

    public boolean registrarPOD(int remisionId, String firmaCliente, BigDecimal lat, BigDecimal lon, String fotoUrl,
                                Timestamp selloTiempo, String observaciones) {
        String sql = "INSERT INTO pod_evidencias (remision_id, firma_cliente, latitud, longitud, foto_url, sello_tiempo, observaciones) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, remisionId);
            ps.setString(2, firmaCliente);
            ps.setBigDecimal(3, lat);
            ps.setBigDecimal(4, lon);
            ps.setString(5, fotoUrl);
            ps.setTimestamp(6, selloTiempo);
            ps.setString(7, observaciones);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error registrarPOD: " + e.getMessage());
            return false;
        }
    }

    public List<Map<String, Object>> listarPOD(Integer plantaId) {
        String sql = "SELECT p.id, p.remision_id, p.firma_cliente, p.latitud, p.longitud, p.foto_url, p.sello_tiempo, p.observaciones, "
                + "r.folio AS folio_remision, r.nota_venta_id "
                + "FROM pod_evidencias p "
                + "JOIN remisiones r ON r.id = p.remision_id "
                + "JOIN notas_ventas n ON n.id = r.nota_venta_id "
                + "WHERE (? IS NULL OR ? <= 0 OR n.planta_id = ?) "
                + "ORDER BY p.sello_tiempo DESC";
        return queryRows(sql, plantaId, plantaId, plantaId);
    }

    public boolean registrarDevolucion(int remisionId, int notaVentaId, BigDecimal volumenDevuelto, String causa,
                                       BigDecimal costoEstimado, Integer usuarioId) {
        String sql = "INSERT INTO devoluciones_concreto (remision_id, nota_venta_id, volumen_devuelto, causa, costo_estimado, registrado_por) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, remisionId);
            ps.setInt(2, notaVentaId);
            ps.setBigDecimal(3, volumenDevuelto);
            ps.setString(4, causa);
            ps.setBigDecimal(5, costoEstimado);
            if (usuarioId != null) ps.setInt(6, usuarioId); else ps.setNull(6, java.sql.Types.INTEGER);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error registrarDevolucion: " + e.getMessage());
            return false;
        }
    }

    public List<Map<String, Object>> listarDevoluciones(Integer plantaId) {
        String sql = "SELECT d.id, d.remision_id, d.nota_venta_id, d.volumen_devuelto, d.causa, d.costo_estimado, d.registrado_por, d.fecha_registro, "
                + "r.folio AS folio_remision "
                + "FROM devoluciones_concreto d "
                + "LEFT JOIN remisiones r ON r.id = d.remision_id "
                + "LEFT JOIN notas_ventas n ON n.id = d.nota_venta_id "
                + "WHERE (? IS NULL OR ? <= 0 OR n.planta_id = ?) "
                + "ORDER BY d.fecha_registro DESC";
        return queryRows(sql, plantaId, plantaId, plantaId);
    }

    public boolean registrarTelemetria(int unidadId, BigDecimal lat, BigDecimal lon, BigDecimal velocidad,
                                       boolean motorEncendido, String evento, Timestamp fechaEvento) {
        String sql = "INSERT INTO telemetria_unidades (unidad_id, latitud, longitud, velocidad, motor_encendido, evento, fecha_evento) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, unidadId);
            ps.setBigDecimal(2, lat);
            ps.setBigDecimal(3, lon);
            ps.setBigDecimal(4, velocidad);
            ps.setInt(5, motorEncendido ? 1 : 0);
            ps.setString(6, evento);
            ps.setTimestamp(7, fechaEvento);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error registrarTelemetria: " + e.getMessage());
            return false;
        }
    }

    public List<Map<String, Object>> listarTelemetria(Integer plantaId, int limit) {
        String sql = "SELECT t.id, t.unidad_id, t.latitud, t.longitud, t.velocidad, t.motor_encendido, t.evento, t.fecha_evento, "
                + "IFNULL(u.placas, '') AS unidad_placas "
                + "FROM telemetria_unidades t "
                + "JOIN unidades_moviles u ON u.id = t.unidad_id "
                + "WHERE (? IS NULL OR ? <= 0 OR u.planta = ?) "
                + "ORDER BY t.fecha_evento DESC "
                + "LIMIT ?";
        return queryRows(sql, plantaId, plantaId, plantaId, limit <= 0 ? 100 : limit);
    }

    public Map<String, Object> catalogosOperacion(Integer plantaId) {
        Map<String, Object> out = new HashMap<String, Object>();
        out.put("notas", queryRows(
                "SELECT id, cliente, formula_id, total, fecha, estado_venta, estatus FROM notas_ventas WHERE (? IS NULL OR ? <= 0 OR planta_id = ?) ORDER BY id DESC LIMIT 300",
                plantaId, plantaId, plantaId
        ));
        out.put("formulas", queryRows(
                "SELECT id, nombre_formula, bloqueada FROM formulas WHERE (? IS NULL OR ? <= 0 OR planta_id = ?) ORDER BY nombre_formula ASC",
                plantaId, plantaId, plantaId
        ));
        out.put("remisiones", queryRows(
                "SELECT r.id, r.folio, r.nota_venta_id FROM remisiones r JOIN notas_ventas n ON n.id = r.nota_venta_id WHERE (? IS NULL OR ? <= 0 OR n.planta_id = ?) ORDER BY r.id DESC LIMIT 300",
                plantaId, plantaId, plantaId
        ));
        out.put("unidades", queryRows(
                "SELECT id, placas, tipo, marca, modelo FROM unidades_moviles WHERE (? IS NULL OR ? <= 0 OR planta = ?) ORDER BY id DESC LIMIT 300",
                plantaId, plantaId, plantaId
        ));
        out.put("choferes", queryRows(
                "SELECT id, nombre_completo FROM personal WHERE LOWER(puesto) LIKE '%chofer%' AND (? IS NULL OR ? <= 0 OR planta = ?) ORDER BY nombre_completo ASC LIMIT 300",
                plantaId, plantaId, plantaId
        ));
        out.put("muestras", queryRows(
                "SELECT id, codigo_muestra, nota_venta_id, agenda_id, formula_id FROM laboratorio_muestras ORDER BY id DESC LIMIT 300"
        ));
        out.put("agendas", queryRows(
                "SELECT id, nota_venta_id, estado, fecha_programada FROM agenda_pedidos WHERE (? IS NULL OR ? <= 0 OR planta_id = ?) ORDER BY id DESC LIMIT 300",
                plantaId, plantaId, plantaId
        ));
        out.put("agregados", queryRows(
                "SELECT id, material_tipo, nombre_especifico, cantidad, unidad_medida FROM inventario_agregados WHERE (? IS NULL OR ? <= 0 OR planta_id = ?) ORDER BY material_tipo, nombre_especifico",
                plantaId, plantaId, plantaId
        ));
        return out;
    }

    public int crearRequisicion(int plantaId, Integer materialId, BigDecimal cantidad, String prioridad, Integer solicitanteId) {
        String sql = "INSERT INTO requisiciones_compra (planta_id, material_id, cantidad, prioridad, solicitante_id) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, plantaId);
            if (materialId != null) ps.setInt(2, materialId); else ps.setNull(2, java.sql.Types.INTEGER);
            ps.setBigDecimal(3, cantidad);
            ps.setString(4, prioridad);
            if (solicitanteId != null) ps.setInt(5, solicitanteId); else ps.setNull(5, java.sql.Types.INTEGER);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error crearRequisicion: " + e.getMessage());
        }
        return -1;
    }

    public int crearCotizacion(int requisicionId, int proveedorId, BigDecimal precioUnitario, int tiempoEntregaDias) {
        String sql = "INSERT INTO cotizaciones_compra (requisicion_id, proveedor_id, precio_unitario, tiempo_entrega_dias) VALUES (?, ?, ?, ?)";
        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, requisicionId);
            ps.setInt(2, proveedorId);
            ps.setBigDecimal(3, precioUnitario);
            ps.setInt(4, tiempoEntregaDias);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error crearCotizacion: " + e.getMessage());
        }
        return -1;
    }

    public int crearOrdenCompraDesdeCotizacion(int requisicionId, Integer cotizacionId, int plantaId, Timestamp fechaOrden) {
        String carga = "SELECT r.id, r.cantidad, COALESCE(c.proveedor_id, 0) AS proveedor_id, COALESCE(c.precio_unitario, 0) AS precio "
                + "FROM requisiciones_compra r LEFT JOIN cotizaciones_compra c ON c.id = ? WHERE r.id = ?";
        String ins = "INSERT INTO ordenes_compra_ext (requisicion_id, cotizacion_id, proveedor_id, planta_id, total, estado, fecha_orden) VALUES (?, ?, ?, ?, ?, 'GENERADA', ?)";
        try (Connection con = conexion.getDataSource().getConnection()) {
            int proveedorId = 0;
            BigDecimal cantidad = BigDecimal.ZERO;
            BigDecimal precio = BigDecimal.ZERO;
            try (PreparedStatement ps = con.prepareStatement(carga)) {
                if (cotizacionId != null) ps.setInt(1, cotizacionId); else ps.setNull(1, java.sql.Types.INTEGER);
                ps.setInt(2, requisicionId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) return -1;
                    proveedorId = rs.getInt("proveedor_id");
                    cantidad = rs.getBigDecimal("cantidad");
                    precio = rs.getBigDecimal("precio");
                }
            }
            if (proveedorId <= 0) return -1;
            BigDecimal total = (cantidad == null ? BigDecimal.ZERO : cantidad).multiply(precio == null ? BigDecimal.ZERO : precio);
            try (PreparedStatement ps = con.prepareStatement(ins, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, requisicionId);
                if (cotizacionId != null) ps.setInt(2, cotizacionId); else ps.setNull(2, java.sql.Types.INTEGER);
                ps.setInt(3, proveedorId);
                ps.setInt(4, plantaId);
                ps.setBigDecimal(5, total.setScale(2, java.math.RoundingMode.HALF_UP));
                ps.setTimestamp(6, fechaOrden);
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error crearOrdenCompraDesdeCotizacion: " + e.getMessage());
        }
        return -1;
    }

    public boolean recibirOrdenCompraYGenerarCxp(int ordenCompraId, Timestamp fechaRecepcion, java.sql.Date fechaVencimiento) {
        String carga = "SELECT id, proveedor_id, total FROM ordenes_compra_ext WHERE id = ?";
        String upd = "UPDATE ordenes_compra_ext SET estado = 'RECEPCIONADA', fecha_recepcion = ? WHERE id = ?";
        String cxp = "INSERT INTO cuentas_por_pagar (proveedor_id, referencia_tipo, referencia_id, monto_total, monto_pagado, fecha_vencimiento, estado) VALUES (?, 'OC_EXT', ?, ?, 0, ?, 'PENDIENTE')";
        try (Connection con = conexion.getDataSource().getConnection()) {
            con.setAutoCommit(false);
            try {
                int proveedorId = 0;
                BigDecimal total = BigDecimal.ZERO;
                try (PreparedStatement ps = con.prepareStatement(carga)) {
                    ps.setInt(1, ordenCompraId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }
                        proveedorId = rs.getInt("proveedor_id");
                        total = rs.getBigDecimal("total");
                    }
                }
                try (PreparedStatement ps = con.prepareStatement(upd)) {
                    ps.setTimestamp(1, fechaRecepcion);
                    ps.setInt(2, ordenCompraId);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = con.prepareStatement(cxp)) {
                    ps.setInt(1, proveedorId);
                    ps.setInt(2, ordenCompraId);
                    ps.setBigDecimal(3, total == null ? BigDecimal.ZERO : total);
                    ps.setDate(4, fechaVencimiento);
                    ps.executeUpdate();
                }
                con.commit();
                return true;
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.err.println("Error recibirOrdenCompraYGenerarCxp: " + e.getMessage());
            return false;
        }
    }

    public boolean pagarCuentaPorPagarYPoliza(int cuentaPorPagarId, BigDecimal monto, String cuentaBanco, String referencia, Timestamp fechaPago) {
        String carga = "SELECT proveedor_id, monto_total, monto_pagado FROM cuentas_por_pagar WHERE id = ? FOR UPDATE";
        String upd = "UPDATE cuentas_por_pagar SET monto_pagado = monto_pagado + ?, estado = CASE WHEN monto_pagado + ? >= monto_total THEN 'PAGADO' ELSE 'PENDIENTE' END WHERE id = ?";
        String movBanco = "INSERT INTO bancos_movimientos (cuenta_banco, tipo_movimiento, monto, referencia, conciliado, fecha_movimiento) VALUES (?, 'EGRESO', ?, ?, 0, ?)";
        String poliza = "INSERT INTO polizas_contables (tipo_poliza, referencia_tipo, referencia_id, cargo, abono, cuenta_contable, descripcion, conciliado, fecha_poliza) VALUES ('EGRESO', 'CXP', ?, ?, ?, '201-01', ?, 0, ?)";
        try (Connection con = conexion.getDataSource().getConnection()) {
            con.setAutoCommit(false);
            try {
                BigDecimal total = BigDecimal.ZERO;
                BigDecimal pagado = BigDecimal.ZERO;
                try (PreparedStatement ps = con.prepareStatement(carga)) {
                    ps.setInt(1, cuentaPorPagarId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }
                        total = rs.getBigDecimal("monto_total");
                        pagado = rs.getBigDecimal("monto_pagado");
                    }
                }
                BigDecimal disponible = (total == null ? BigDecimal.ZERO : total).subtract(pagado == null ? BigDecimal.ZERO : pagado);
                if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0 || monto.compareTo(disponible) > 0) {
                    con.rollback();
                    return false;
                }
                try (PreparedStatement ps = con.prepareStatement(upd)) {
                    ps.setBigDecimal(1, monto);
                    ps.setBigDecimal(2, monto);
                    ps.setInt(3, cuentaPorPagarId);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = con.prepareStatement(movBanco)) {
                    ps.setString(1, cuentaBanco);
                    ps.setBigDecimal(2, monto);
                    ps.setString(3, referencia);
                    ps.setTimestamp(4, fechaPago);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = con.prepareStatement(poliza)) {
                    ps.setInt(1, cuentaPorPagarId);
                    ps.setBigDecimal(2, monto);
                    ps.setBigDecimal(3, monto);
                    ps.setString(4, "Pago CxP ref " + cuentaPorPagarId);
                    ps.setTimestamp(5, fechaPago);
                    ps.executeUpdate();
                }
                con.commit();
                return true;
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.err.println("Error pagarCuentaPorPagarYPoliza: " + e.getMessage());
            return false;
        }
    }

    public boolean conciliarMovimientoBanco(int movimientoId) {
        String sql = "UPDATE bancos_movimientos SET conciliado = 1 WHERE id = ?";
        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, movimientoId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error conciliarMovimientoBanco: " + e.getMessage());
            return false;
        }
    }

    public Map<String, Object> flujoComprasFinanzas(Integer plantaId) {
        Map<String, Object> out = new HashMap<String, Object>();
        out.put("requisiciones", queryRows(
                "SELECT r.id, r.planta_id, r.material_id, r.cantidad, r.prioridad, r.estado, r.fecha_registro, IFNULL(m.nombre, '') AS material_nombre "
                        + "FROM requisiciones_compra r LEFT JOIN materiales m ON m.id = r.material_id "
                        + "WHERE (? IS NULL OR ? <= 0 OR r.planta_id = ?) ORDER BY r.id DESC",
                plantaId, plantaId, plantaId
        ));
        out.put("cotizaciones", queryRows(
                "SELECT c.id, c.requisicion_id, c.proveedor_id, c.precio_unitario, c.tiempo_entrega_dias, c.estatus, c.fecha_registro, IFNULL(p.nombre,'') AS proveedor_nombre "
                        + "FROM cotizaciones_compra c LEFT JOIN proveedores p ON p.id = c.proveedor_id ORDER BY c.id DESC"
        ));
        out.put("ordenesCompra", queryRows(
                "SELECT o.id, o.requisicion_id, o.cotizacion_id, o.proveedor_id, o.planta_id, o.total, o.estado, o.fecha_orden, o.fecha_recepcion, IFNULL(p.nombre,'') AS proveedor_nombre "
                        + "FROM ordenes_compra_ext o LEFT JOIN proveedores p ON p.id = o.proveedor_id "
                        + "WHERE (? IS NULL OR ? <= 0 OR o.planta_id = ?) ORDER BY o.id DESC",
                plantaId, plantaId, plantaId
        ));
        out.put("cxp", queryRows(
                "SELECT c.id, c.proveedor_id, c.referencia_tipo, c.referencia_id, c.monto_total, c.monto_pagado, (c.monto_total - c.monto_pagado) AS saldo, c.fecha_vencimiento, c.estado, c.fecha_registro, IFNULL(p.nombre,'') AS proveedor_nombre "
                        + "FROM cuentas_por_pagar c LEFT JOIN proveedores p ON p.id = c.proveedor_id ORDER BY c.id DESC"
        ));
        out.put("bancos", queryRows(
                "SELECT id, cuenta_banco, tipo_movimiento, monto, referencia, conciliado, fecha_movimiento FROM bancos_movimientos ORDER BY id DESC"
        ));
        out.put("polizas", queryRows(
                "SELECT id, tipo_poliza, referencia_tipo, referencia_id, cargo, abono, cuenta_contable, descripcion, conciliado, fecha_poliza FROM polizas_contables ORDER BY id DESC"
        ));
        return out;
    }

    public Map<String, Object> presupuestosVsReal(Integer plantaId, String periodo) {
        Map<String, Object> out = new HashMap<String, Object>();
        List<Map<String, Object>> pre = queryRows(
                "SELECT id, planta_id, periodo, presupuesto_ventas, presupuesto_costos, presupuesto_mantenimiento "
                        + "FROM presupuestos_planta WHERE (? IS NULL OR ? <= 0 OR planta_id = ?) AND (? IS NULL OR periodo = ?) ORDER BY id DESC",
                plantaId, plantaId, plantaId, periodo, periodo
        );
        BigDecimal ventasReal = scalarDecimalOne(
                "SELECT IFNULL(SUM(total),0) FROM notas_ventas WHERE (? IS NULL OR ? <= 0 OR planta_id = ?) AND DATE_FORMAT(fecha, '%Y-%m') = ?",
                plantaId, plantaId, plantaId, periodo
        );
        BigDecimal costosMat = scalarDecimalOne(
                "SELECT IFNULL(SUM(cantidad * IFNULL(a.precio_unitario,0)),0) FROM movimientos_inventario_agregados m "
                        + "LEFT JOIN inventario_agregados a ON a.id = m.inventario_agregado_id "
                        + "WHERE m.tipo_movimiento = 'SALIDA_PRODUCCION' AND DATE_FORMAT(m.fecha_registro, '%Y-%m') = ?",
                periodo
        );
        BigDecimal mantReal = scalarDecimalOne(
                "SELECT IFNULL(SUM(presupuesto),0) FROM mantenimientos WHERE DATE_FORMAT(fechaSolicitud, '%Y-%m') = ?",
                periodo
        );
        out.put("presupuestos", pre);
        out.put("realVentas", ventasReal);
        out.put("realCostos", costosMat);
        out.put("realMantenimiento", mantReal);
        return out;
    }

    public List<Map<String, Object>> listarContratos(Integer plantaId) {
        String sql = "SELECT c.id, c.cliente_id, c.planta_id, c.precio_base_m3, c.ajuste_distancia, c.ajuste_horario, c.vigencia_inicio, c.vigencia_fin, c.estatus, "
                + "IFNULL(cl.nombre, '') AS cliente_nombre "
                + "FROM contratos_comerciales c LEFT JOIN clientes cl ON cl.id = c.cliente_id "
                + "WHERE (? IS NULL OR ? <= 0 OR c.planta_id IS NULL OR c.planta_id = ?) ORDER BY c.id DESC";
        return queryRows(sql, plantaId, plantaId, plantaId);
    }

    public List<Map<String, Object>> listarProspectos(Integer plantaId) {
        String sql = "SELECT p.id, p.nombre_obra, p.cliente_potencial, p.etapa, p.probabilidad, p.monto_estimado, p.vendedor_id, p.planta_id, p.fecha_registro "
                + "FROM crm_prospectos p WHERE (? IS NULL OR ? <= 0 OR p.planta_id = ?) ORDER BY p.id DESC";
        return queryRows(sql, plantaId, plantaId, plantaId);
    }

    public List<Map<String, Object>> listarActividadesCRM(Integer prospectoId) {
        String sql = "SELECT a.id, a.prospecto_id, a.tipo, a.descripcion, a.fecha_actividad, a.usuario_id FROM crm_actividades a "
                + "WHERE (? IS NULL OR ? <= 0 OR a.prospecto_id = ?) ORDER BY a.fecha_actividad DESC";
        return queryRows(sql, prospectoId, prospectoId, prospectoId);
    }

    public List<Map<String, Object>> listarMantenimientosPreventivos(Integer plantaId) {
        String sql = "SELECT mp.id, mp.unidad_id, mp.km_programado, mp.horas_programadas, mp.fecha_programada, mp.estatus, u.placas "
                + "FROM mantenimientos_preventivos mp JOIN unidades_moviles u ON u.id = mp.unidad_id "
                + "WHERE (? IS NULL OR ? <= 0 OR u.planta = ?) ORDER BY mp.id DESC";
        return queryRows(sql, plantaId, plantaId, plantaId);
    }

    public boolean registrarCombustible(int unidadId, BigDecimal litros, BigDecimal costoTotal, BigDecimal kilometraje, Timestamp fechaCarga) {
        String sql = "INSERT INTO combustible_cargas (unidad_id, litros, costo_total, kilometraje, fecha_carga) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, unidadId);
            ps.setBigDecimal(2, litros);
            ps.setBigDecimal(3, costoTotal);
            ps.setBigDecimal(4, kilometraje);
            ps.setTimestamp(5, fechaCarga);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error registrarCombustible: " + e.getMessage());
            return false;
        }
    }

    public boolean registrarLlanta(int unidadId, String posicion, String marca, String serie, BigDecimal kmInstalacion) {
        String sql = "INSERT INTO llantas_unidades (unidad_id, posicion, marca, serie, km_instalacion, estatus) VALUES (?, ?, ?, ?, ?, 'ACTIVA')";
        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, unidadId);
            ps.setString(2, posicion);
            ps.setString(3, marca);
            ps.setString(4, serie);
            ps.setBigDecimal(5, kmInstalacion);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error registrarLlanta: " + e.getMessage());
            return false;
        }
    }

    public boolean registrarRefaccion(Integer unidadId, String refaccion, String tipoMovimiento, BigDecimal cantidad, BigDecimal costoTotal, Integer ordenMantenimientoId, Timestamp fechaMovimiento) {
        String sql = "INSERT INTO refacciones_movimientos (unidad_id, refaccion, tipo_movimiento, cantidad, costo_total, orden_mantenimiento_id, fecha_movimiento) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            if (unidadId != null) ps.setInt(1, unidadId); else ps.setNull(1, java.sql.Types.INTEGER);
            ps.setString(2, refaccion);
            ps.setString(3, tipoMovimiento);
            ps.setBigDecimal(4, cantidad);
            ps.setBigDecimal(5, costoTotal);
            if (ordenMantenimientoId != null) ps.setInt(6, ordenMantenimientoId); else ps.setNull(6, java.sql.Types.INTEGER);
            ps.setTimestamp(7, fechaMovimiento);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error registrarRefaccion: " + e.getMessage());
            return false;
        }
    }

    public Map<String, Object> resumenFlota(Integer plantaId) {
        Map<String, Object> out = new HashMap<String, Object>();
        out.put("preventivos", listarMantenimientosPreventivos(plantaId));
        out.put("combustible", queryRows(
                "SELECT c.id, c.unidad_id, u.placas, c.litros, c.costo_total, c.kilometraje, c.fecha_carga FROM combustible_cargas c "
                        + "JOIN unidades_moviles u ON u.id = c.unidad_id "
                        + "WHERE (? IS NULL OR ? <= 0 OR u.planta = ?) ORDER BY c.id DESC",
                plantaId, plantaId, plantaId
        ));
        out.put("llantas", queryRows(
                "SELECT l.id, l.unidad_id, u.placas, l.posicion, l.marca, l.serie, l.km_instalacion, l.km_retiro, l.estatus FROM llantas_unidades l "
                        + "JOIN unidades_moviles u ON u.id = l.unidad_id "
                        + "WHERE (? IS NULL OR ? <= 0 OR u.planta = ?) ORDER BY l.id DESC",
                plantaId, plantaId, plantaId
        ));
        out.put("refacciones", queryRows(
                "SELECT r.id, r.unidad_id, u.placas, r.refaccion, r.tipo_movimiento, r.cantidad, r.costo_total, r.fecha_movimiento FROM refacciones_movimientos r "
                        + "LEFT JOIN unidades_moviles u ON u.id = r.unidad_id "
                        + "WHERE (? IS NULL OR ? <= 0 OR u.planta = ? OR u.planta IS NULL) ORDER BY r.id DESC",
                plantaId, plantaId, plantaId
        ));
        return out;
    }

    public boolean guardarNomina(int personalId, java.sql.Date periodoInicio, java.sql.Date periodoFin, BigDecimal sueldoBase, BigDecimal bonos, BigDecimal deducciones) {
        String sql = "INSERT INTO rrhh_nomina (personal_id, periodo_inicio, periodo_fin, sueldo_base, bonos, deducciones, neto, estatus) VALUES (?, ?, ?, ?, ?, ?, ?, 'CALCULADA')";
        BigDecimal neto = (sueldoBase == null ? BigDecimal.ZERO : sueldoBase)
                .add(bonos == null ? BigDecimal.ZERO : bonos)
                .subtract(deducciones == null ? BigDecimal.ZERO : deducciones);
        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, personalId);
            ps.setDate(2, periodoInicio);
            ps.setDate(3, periodoFin);
            ps.setBigDecimal(4, sueldoBase);
            ps.setBigDecimal(5, bonos);
            ps.setBigDecimal(6, deducciones);
            ps.setBigDecimal(7, neto);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error guardarNomina: " + e.getMessage());
            return false;
        }
    }

    public Map<String, Object> resumenRH(Integer plantaId) {
        Map<String, Object> out = new HashMap<String, Object>();
        out.put("asistencias", queryRows(
                "SELECT a.id, a.personal_id, p.nombre_completo, p.puesto, a.fecha, a.hora_entrada, a.hora_salida, a.incidencia "
                        + "FROM rrhh_asistencias a JOIN personal p ON p.id = a.personal_id "
                        + "WHERE (? IS NULL OR ? <= 0 OR p.planta = ?) ORDER BY a.id DESC",
                plantaId, plantaId, plantaId
        ));
        out.put("nomina", queryRows(
                "SELECT n.id, n.personal_id, p.nombre_completo, n.periodo_inicio, n.periodo_fin, n.sueldo_base, n.bonos, n.deducciones, n.neto, n.estatus "
                        + "FROM rrhh_nomina n JOIN personal p ON p.id = n.personal_id "
                        + "WHERE (? IS NULL OR ? <= 0 OR p.planta = ?) ORDER BY n.id DESC",
                plantaId, plantaId, plantaId
        ));
        return out;
    }

    public boolean evaluarProveedor(int proveedorId, Integer plantaId, BigDecimal precioScore, BigDecimal calidadScore,
                                    BigDecimal cumplimientoScore, String observaciones, java.sql.Date fechaEval) {
        String sql = "INSERT INTO evaluacion_proveedores (proveedor_id, planta_id, precio_score, calidad_score, cumplimiento_score, observaciones, fecha_evaluacion) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, proveedorId);
            if (plantaId != null) ps.setInt(2, plantaId); else ps.setNull(2, java.sql.Types.INTEGER);
            ps.setBigDecimal(3, precioScore);
            ps.setBigDecimal(4, calidadScore);
            ps.setBigDecimal(5, cumplimientoScore);
            ps.setString(6, observaciones);
            ps.setDate(7, fechaEval);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error evaluarProveedor: " + e.getMessage());
            return false;
        }
    }

    public boolean registrarMovimientoBanco(String cuentaBanco, String tipo, BigDecimal monto, String referencia, boolean conciliado, Timestamp fechaMov) {
        String sql = "INSERT INTO bancos_movimientos (cuenta_banco, tipo_movimiento, monto, referencia, conciliado, fecha_movimiento) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cuentaBanco);
            ps.setString(2, tipo);
            ps.setBigDecimal(3, monto);
            ps.setString(4, referencia);
            ps.setInt(5, conciliado ? 1 : 0);
            ps.setTimestamp(6, fechaMov);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error registrarMovimientoBanco: " + e.getMessage());
            return false;
        }
    }

    public boolean guardarPresupuestoPlanta(int plantaId, String periodo, BigDecimal ventas, BigDecimal costos, BigDecimal mantenimiento) {
        String sql = "INSERT INTO presupuestos_planta (planta_id, periodo, presupuesto_ventas, presupuesto_costos, presupuesto_mantenimiento) VALUES (?, ?, ?, ?, ?) ON DUPLICATE KEY UPDATE presupuesto_ventas = VALUES(presupuesto_ventas), presupuesto_costos = VALUES(presupuesto_costos), presupuesto_mantenimiento = VALUES(presupuesto_mantenimiento)";
        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, plantaId);
            ps.setString(2, periodo);
            ps.setBigDecimal(3, ventas);
            ps.setBigDecimal(4, costos);
            ps.setBigDecimal(5, mantenimiento);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error guardarPresupuestoPlanta: " + e.getMessage());
            return false;
        }
    }

    public boolean registrarCFDIEvento(int notaVentaId, String tipoEvento, String uuid, String estatus, String mensaje, Timestamp fechaEvento) {
        String sql = "INSERT INTO cfdi_eventos (nota_venta_id, tipo_evento, uuid, estatus, mensaje, fecha_evento) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, notaVentaId);
            ps.setString(2, tipoEvento);
            ps.setString(3, uuid);
            ps.setString(4, estatus);
            ps.setString(5, mensaje);
            ps.setTimestamp(6, fechaEvento);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error registrarCFDIEvento: " + e.getMessage());
            return false;
        }
    }

    public boolean programarMantenimientoPreventivo(int unidadId, BigDecimal kmProgramado, BigDecimal horasProgramadas, java.sql.Date fechaProgramada) {
        String sql = "INSERT INTO mantenimientos_preventivos (unidad_id, km_programado, horas_programadas, fecha_programada) VALUES (?, ?, ?, ?)";
        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, unidadId);
            ps.setBigDecimal(2, kmProgramado);
            ps.setBigDecimal(3, horasProgramadas);
            ps.setDate(4, fechaProgramada);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error programarMantenimientoPreventivo: " + e.getMessage());
            return false;
        }
    }

    public boolean registrarAsistencia(int personalId, java.sql.Date fecha, java.sql.Time entrada, java.sql.Time salida, String incidencia) {
        String sql = "INSERT INTO rrhh_asistencias (personal_id, fecha, hora_entrada, hora_salida, incidencia) VALUES (?, ?, ?, ?, ?) ON DUPLICATE KEY UPDATE hora_entrada = VALUES(hora_entrada), hora_salida = VALUES(hora_salida), incidencia = VALUES(incidencia)";
        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, personalId);
            ps.setDate(2, fecha);
            ps.setTime(3, entrada);
            ps.setTime(4, salida);
            ps.setString(5, incidencia);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error registrarAsistencia: " + e.getMessage());
            return false;
        }
    }

    public boolean registrarAuditoria(Integer usuarioId, String modulo, String accion, String entidad, String entidadId, String payloadJson, String hashEvento) {
        String sql = "INSERT INTO auditoria_eventos_inmutable (usuario_id, modulo, accion, entidad, entidad_id, payload, hash_evento) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            if (usuarioId != null) ps.setInt(1, usuarioId); else ps.setNull(1, java.sql.Types.INTEGER);
            ps.setString(2, modulo);
            ps.setString(3, accion);
            ps.setString(4, entidad);
            ps.setString(5, entidadId);
            ps.setString(6, payloadJson);
            ps.setString(7, hashEvento);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error registrarAuditoria: " + e.getMessage());
            return false;
        }
    }

    public boolean snapshotKPI(Integer plantaId, String kpiKey, BigDecimal valor, Timestamp fechaSnapshot, String fuente) {
        String sql = "INSERT INTO kpi_snapshots (planta_id, kpi_key, kpi_valor, fecha_snapshot, fuente) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            if (plantaId != null) ps.setInt(1, plantaId); else ps.setNull(1, java.sql.Types.INTEGER);
            ps.setString(2, kpiKey);
            ps.setBigDecimal(3, valor);
            ps.setTimestamp(4, fechaSnapshot);
            ps.setString(5, fuente);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error snapshotKPI: " + e.getMessage());
            return false;
        }
    }

    public boolean registrarPrediccionIA(Integer modeloId, Integer plantaId, String tipoPrediccion, java.sql.Date fechaObjetivo,
                                         BigDecimal valor, BigDecimal confianza, String detalleJson) {
        String sql = "INSERT INTO ia_predicciones (modelo_id, planta_id, tipo_prediccion, fecha_objetivo, valor_predicho, confianza, detalle) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            if (modeloId != null) ps.setInt(1, modeloId); else ps.setNull(1, java.sql.Types.INTEGER);
            if (plantaId != null) ps.setInt(2, plantaId); else ps.setNull(2, java.sql.Types.INTEGER);
            ps.setString(3, tipoPrediccion);
            ps.setDate(4, fechaObjetivo);
            ps.setBigDecimal(5, valor);
            ps.setBigDecimal(6, confianza);
            ps.setString(7, detalleJson);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error registrarPrediccionIA: " + e.getMessage());
            return false;
        }
    }

    private List<Map<String, Object>> queryRows(String sql, Object... params) {
        List<Map<String, Object>> out = new ArrayList<Map<String, Object>>();
        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                int cols = rs.getMetaData().getColumnCount();
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<String, Object>();
                    for (int i = 1; i <= cols; i++) {
                        row.put(rs.getMetaData().getColumnLabel(i), rs.getObject(i));
                    }
                    out.add(row);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error queryRows: " + e.getMessage());
        }
        return out;
    }

    private BigDecimal scalarDecimalOne(String sql, Object... params) {
        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    BigDecimal v = rs.getBigDecimal(1);
                    return v != null ? v : BigDecimal.ZERO;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error scalarDecimalOne: " + e.getMessage());
        }
        return BigDecimal.ZERO;
    }

    private void bind(PreparedStatement ps, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            Object p = params[i];
            int idx = i + 1;
            if (p == null) {
                ps.setObject(idx, null);
            } else if (p instanceof Integer) {
                ps.setInt(idx, (Integer) p);
            } else if (p instanceof BigDecimal) {
                ps.setBigDecimal(idx, (BigDecimal) p);
            } else if (p instanceof Timestamp) {
                ps.setTimestamp(idx, (Timestamp) p);
            } else if (p instanceof java.sql.Date) {
                ps.setDate(idx, (java.sql.Date) p);
            } else if (p instanceof java.sql.Time) {
                ps.setTime(idx, (java.sql.Time) p);
            } else if (p instanceof Boolean) {
                ps.setBoolean(idx, (Boolean) p);
            } else {
                ps.setString(idx, String.valueOf(p));
            }
        }
    }
}
