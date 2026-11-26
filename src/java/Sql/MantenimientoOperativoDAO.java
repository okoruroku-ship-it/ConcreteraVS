package Sql;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MantenimientoOperativoDAO {

    private final Conexion conexion = new Conexion();

    public List<Map<String, Object>> listarUnidades(Integer plantaId) throws SQLException {
        List<Map<String, Object>> out = new ArrayList<>();
        try (Connection con = conexion.getDataSource().getConnection()) {
            if (!tablaExiste(con, "unidades_moviles")) {
                return out;
            }
            boolean cNombreUnidad = columnaExiste(con, "unidades_moviles", "nombre_unidad");
            boolean cNumeroSerie = columnaExiste(con, "unidades_moviles", "numero_serie");
            boolean cAnio = columnaExiste(con, "unidades_moviles", "anio");
            boolean cResponsable = columnaExiste(con, "unidades_moviles", "responsable_unidad");
            boolean cUbicacion = columnaExiste(con, "unidades_moviles", "ubicacion_actual");
            boolean cModelo = columnaExiste(con, "unidades_moviles", "modelo");
            boolean cMotor = columnaExiste(con, "unidades_moviles", "motor");
            boolean cConsumoDiesel = columnaExiste(con, "unidades_moviles", "consumo_diesel");
            boolean cFechaRegistro = columnaExiste(con, "unidades_moviles", "fecha_registro");

            String sql = "SELECT id, IFNULL(tipo,'') AS tipo, "
                    + (cNombreUnidad ? "IFNULL(nombre_unidad,'')" : "IFNULL(tipo,'')") + " AS nombre_unidad, "
                    + "IFNULL(placas,'') AS placas, IFNULL(marca,'') AS marca, "
                    + (cNumeroSerie ? "IFNULL(numero_serie,'')" : "''") + " AS numero_serie, "
                    + (cAnio ? "anio" : "NULL") + " AS anio, "
                    + (cResponsable ? "IFNULL(responsable_unidad,'')" : "''") + " AS responsable_unidad, "
                    + (cUbicacion ? "IFNULL(ubicacion_actual,'')" : "''") + " AS ubicacion_actual, "
                    + (cModelo ? "IFNULL(modelo,'')" : "''") + " AS modelo, "
                    + (cMotor ? "IFNULL(motor,'')" : "''") + " AS motor, "
                    + "IFNULL(kilometraje,0) AS kilometraje, "
                    + (cConsumoDiesel ? "IFNULL(consumo_diesel,0)" : "0") + " AS consumo_diesel, "
                    + "IFNULL(planta,0) AS planta, "
                    + (cFechaRegistro ? "fecha_registro" : "CURRENT_TIMESTAMP") + " AS fecha_registro "
                    + "FROM unidades_moviles "
                    + "WHERE (? IS NULL OR ? <= 0 OR planta = ?) "
                    + "ORDER BY id DESC";

            try (PreparedStatement ps = con.prepareStatement(sql)) {
            if (plantaId == null) {
                ps.setNull(1, Types.INTEGER);
                ps.setNull(2, Types.INTEGER);
                ps.setNull(3, Types.INTEGER);
            } else {
                ps.setInt(1, plantaId);
                ps.setInt(2, plantaId);
                ps.setInt(3, plantaId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("id", rs.getInt("id"));
                    row.put("tipo", rs.getString("tipo"));
                    row.put("unidad", rs.getString("nombre_unidad"));
                    row.put("placas", rs.getString("placas"));
                    row.put("marca", rs.getString("marca"));
                    row.put("numeroSerie", rs.getString("numero_serie"));
                    row.put("anio", rs.getObject("anio"));
                    row.put("responsableUnidad", rs.getString("responsable_unidad"));
                    row.put("ubicacionActual", rs.getString("ubicacion_actual"));
                    row.put("modelo", rs.getString("modelo"));
                    row.put("motor", rs.getString("motor"));
                    row.put("kilometraje", rs.getBigDecimal("kilometraje"));
                    row.put("consumoDiesel", rs.getBigDecimal("consumo_diesel"));
                    row.put("plantaId", rs.getInt("planta"));
                    row.put("fechaRegistro", rs.getTimestamp("fecha_registro"));
                    out.add(row);
                }
            }
            }
        }
        return out;
    }

    public int guardarUnidad(Map<String, Object> p, Integer plantaIdDefault) throws SQLException {
        Integer id = toIntN(p.get("id"));
        Integer planta = toIntN(p.get("plantaId"));
        if ((planta == null || planta <= 0) && plantaIdDefault != null && plantaIdDefault > 0) {
            planta = plantaIdDefault;
        }
        String tipo = toStr(p.get("tipo"));
        String unidad = toStr(p.get("unidad"));
        String placas = toStr(p.get("placas"));
        String marca = toStr(p.get("marca"));
        String numeroSerie = toStr(p.get("numeroSerie"));
        Integer anio = toIntN(p.get("anio"));
        String responsable = toStr(p.get("responsableUnidad"));
        String ubicacion = toStr(p.get("ubicacionActual"));
        BigDecimal kilometraje = toBd(p.get("kilometraje"));
        if (kilometraje == null) kilometraje = BigDecimal.ZERO;
        if (tipo == null || tipo.trim().isEmpty()) tipo = "OLLA";
        if (unidad == null || unidad.trim().isEmpty()) unidad = "Unidad";

        try (Connection con = conexion.getDataSource().getConnection()) {
            if (!tablaExiste(con, "unidades_moviles")) {
                throw new SQLException("La tabla unidades_moviles no existe");
            }
            boolean cNombreUnidad = columnaExiste(con, "unidades_moviles", "nombre_unidad");
            boolean cNumeroSerie = columnaExiste(con, "unidades_moviles", "numero_serie");
            boolean cAnio = columnaExiste(con, "unidades_moviles", "anio");
            boolean cResponsable = columnaExiste(con, "unidades_moviles", "responsable_unidad");
            boolean cUbicacion = columnaExiste(con, "unidades_moviles", "ubicacion_actual");
            boolean cMarca = columnaExiste(con, "unidades_moviles", "marca");
            boolean cPlacas = columnaExiste(con, "unidades_moviles", "placas");
            boolean cKilometraje = columnaExiste(con, "unidades_moviles", "kilometraje");
            boolean cPlanta = columnaExiste(con, "unidades_moviles", "planta");

            Map<String, Object> values = new LinkedHashMap<>();
            values.put("tipo", tipo);
            if (cNombreUnidad) values.put("nombre_unidad", unidad);
            if (cMarca) values.put("marca", marca);
            if (cPlacas) values.put("placas", placas);
            if (cNumeroSerie) values.put("numero_serie", numeroSerie);
            if (cAnio) values.put("anio", anio);
            if (cResponsable) values.put("responsable_unidad", responsable);
            if (cUbicacion) values.put("ubicacion_actual", ubicacion);
            if (cKilometraje) values.put("kilometraje", kilometraje);
            if (cPlanta) values.put("planta", planta);

            if (id == null || id <= 0) {
                StringBuilder cols = new StringBuilder();
                StringBuilder vals = new StringBuilder();
                int pos = 0;
                for (String col : values.keySet()) {
                    if (pos++ > 0) {
                        cols.append(", ");
                        vals.append(", ");
                    }
                    cols.append(col);
                    vals.append("?");
                }
                String sql = "INSERT INTO unidades_moviles (" + cols + ") VALUES (" + vals + ")";
                try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    int idx = 1;
                    for (Object value : values.values()) {
                        setPreparedValue(ps, idx++, value);
                    }
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) return rs.getInt(1);
                    }
                }
                return -1;
            }

            StringBuilder set = new StringBuilder();
            int pos = 0;
            for (String col : values.keySet()) {
                if (pos++ > 0) set.append(", ");
                set.append(col).append("=?");
            }
            String sql = "UPDATE unidades_moviles SET " + set + " WHERE id=?";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                int idx = 1;
                for (Object value : values.values()) {
                    setPreparedValue(ps, idx++, value);
                }
                ps.setInt(idx, id);
                ps.executeUpdate();
                return id;
            }
        }
    }

    public List<Map<String, Object>> listarBitacora(Integer plantaId, Integer unidadId) throws SQLException {
        List<Map<String, Object>> out = new ArrayList<>();
        try (Connection con = conexion.getDataSource().getConnection()) {
            if (!tablaExiste(con, "mantenimiento_bitacora")) {
                return out;
            }
            String unidadExpr = columnaExiste(con, "unidades_moviles", "nombre_unidad")
                    ? "IFNULL(u.nombre_unidad,'')"
                    : "IFNULL(u.tipo,'')";
            String sql = "SELECT b.id, b.unidad_id, " + unidadExpr + " AS unidad, IFNULL(u.placas,'') AS placas, "
                    + "b.planta_id, b.fecha_mantenimiento, IFNULL(b.descripcion_reparacion,'') AS descripcion_reparacion, "
                    + "IFNULL(b.piezas_reemplazadas,'') AS piezas_reemplazadas, IFNULL(b.gestiona_nombre,'') AS gestiona_nombre, "
                    + "IFNULL(b.gestiona_firma,'') AS gestiona_firma, IFNULL(b.mecanico_nombre,'') AS mecanico_nombre, "
                    + "IFNULL(b.mecanico_firma,'') AS mecanico_firma, IFNULL(b.revisa_nombre,'') AS revisa_nombre, "
                    + "IFNULL(b.revisa_firma,'') AS revisa_firma, b.creado_por, b.fecha_registro "
                    + "FROM mantenimiento_bitacora b "
                    + "LEFT JOIN unidades_moviles u ON u.id = b.unidad_id "
                    + "WHERE (? IS NULL OR ? <= 0 OR b.planta_id = ?) "
                    + "AND (? IS NULL OR ? <= 0 OR b.unidad_id = ?) "
                    + "ORDER BY b.id DESC";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
            if (plantaId == null) {
                ps.setNull(1, Types.INTEGER);
                ps.setNull(2, Types.INTEGER);
                ps.setNull(3, Types.INTEGER);
            } else {
                ps.setInt(1, plantaId);
                ps.setInt(2, plantaId);
                ps.setInt(3, plantaId);
            }
            if (unidadId == null) {
                ps.setNull(4, Types.INTEGER);
                ps.setNull(5, Types.INTEGER);
                ps.setNull(6, Types.INTEGER);
            } else {
                ps.setInt(4, unidadId);
                ps.setInt(5, unidadId);
                ps.setInt(6, unidadId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("id", rs.getInt("id"));
                    row.put("unidadId", rs.getInt("unidad_id"));
                    row.put("unidad", rs.getString("unidad"));
                    row.put("placas", rs.getString("placas"));
                    row.put("plantaId", rs.getObject("planta_id"));
                    row.put("fecha", rs.getDate("fecha_mantenimiento"));
                    row.put("descripcionReparacion", rs.getString("descripcion_reparacion"));
                    row.put("piezasReemplazadas", rs.getString("piezas_reemplazadas"));
                    row.put("gestionaNombre", rs.getString("gestiona_nombre"));
                    row.put("gestionaFirma", rs.getString("gestiona_firma"));
                    row.put("mecanicoNombre", rs.getString("mecanico_nombre"));
                    row.put("mecanicoFirma", rs.getString("mecanico_firma"));
                    row.put("revisaNombre", rs.getString("revisa_nombre"));
                    row.put("revisaFirma", rs.getString("revisa_firma"));
                    row.put("creadoPor", rs.getObject("creado_por"));
                    row.put("fechaRegistro", rs.getTimestamp("fecha_registro"));
                    out.add(row);
                }
            }
            }
        }
        return out;
    }

    public Map<String, Object> obtenerBitacoraPorId(int id) throws SQLException {
        List<Map<String, Object>> rows = listarBitacora(null, null);
        for (Map<String, Object> row : rows) {
            Object rowId = row.get("id");
            if (rowId != null && Integer.parseInt(String.valueOf(rowId)) == id) {
                return row;
            }
        }
        return null;
    }

    public int guardarBitacora(Map<String, Object> p, int plantaIdDefault, int usuarioId) throws SQLException {
        Integer unidadId = toIntN(p.get("unidadId"));
        if (unidadId == null || unidadId <= 0) {
            throw new SQLException("Unidad requerida");
        }
        Integer plantaId = toIntN(p.get("plantaId"));
        if ((plantaId == null || plantaId <= 0) && plantaIdDefault > 0) {
            plantaId = plantaIdDefault;
        }
        String fecha = toStr(p.get("fecha"));
        if (fecha == null || fecha.trim().isEmpty()) {
            throw new SQLException("Fecha requerida");
        }
        String sql = "INSERT INTO mantenimiento_bitacora "
                + "(unidad_id, planta_id, fecha_mantenimiento, descripcion_reparacion, piezas_reemplazadas, "
                + "gestiona_nombre, gestiona_firma, mecanico_nombre, mecanico_firma, revisa_nombre, revisa_firma, creado_por) "
                + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection con = conexion.getDataSource().getConnection()) {
            if (!tablaExiste(con, "mantenimiento_bitacora")) {
                throw new SQLException("La bitacora de mantenimiento no esta disponible en esta base");
            }
            try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, unidadId);
            if (plantaId == null) ps.setNull(2, Types.INTEGER); else ps.setInt(2, plantaId);
            ps.setDate(3, java.sql.Date.valueOf(fecha));
            ps.setString(4, toStr(p.get("descripcionReparacion")));
            ps.setString(5, toStr(p.get("piezasReemplazadas")));
            ps.setString(6, toStr(p.get("gestionaNombre")));
            ps.setString(7, toStr(p.get("gestionaFirma")));
            ps.setString(8, toStr(p.get("mecanicoNombre")));
            ps.setString(9, toStr(p.get("mecanicoFirma")));
            ps.setString(10, toStr(p.get("revisaNombre")));
            ps.setString(11, toStr(p.get("revisaFirma")));
            if (usuarioId > 0) ps.setInt(12, usuarioId); else ps.setNull(12, Types.INTEGER);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
            }
        }
        return -1;
    }

    public List<Map<String, Object>> listarCargasDiesel(Integer plantaId) throws SQLException {
        List<Map<String, Object>> out = new ArrayList<>();
        try (Connection con = conexion.getDataSource().getConnection()) {
            if (!tablaExiste(con, "diesel_cargas")) {
                return out;
            }
            String unidadExpr = columnaExiste(con, "unidades_moviles", "nombre_unidad")
                    ? "IFNULL(u.nombre_unidad,'')"
                    : "IFNULL(u.tipo,'')";
            String sql = "SELECT d.id, d.unidad_id, " + unidadExpr + " AS unidad, IFNULL(d.placa,'') AS placa, "
                    + "IFNULL(d.conductor,'') AS conductor, IFNULL(d.kilometraje,0) AS kilometraje, IFNULL(d.vehiculo,'') AS vehiculo, "
                    + "IFNULL(d.litros,0) AS litros, IFNULL(d.importe,0) AS importe, IFNULL(d.comision,0) AS comision, "
                    + "IFNULL(d.vendedor,'') AS vendedor, d.planta_id, d.creado_por, d.fecha_carga, d.fecha_registro "
                    + "FROM diesel_cargas d "
                    + "LEFT JOIN unidades_moviles u ON u.id = d.unidad_id "
                    + "WHERE (? IS NULL OR ? <= 0 OR d.planta_id = ?) "
                    + "ORDER BY d.id DESC";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
            if (plantaId == null) {
                ps.setNull(1, Types.INTEGER);
                ps.setNull(2, Types.INTEGER);
                ps.setNull(3, Types.INTEGER);
            } else {
                ps.setInt(1, plantaId);
                ps.setInt(2, plantaId);
                ps.setInt(3, plantaId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("id", rs.getInt("id"));
                    row.put("unidadId", rs.getObject("unidad_id"));
                    row.put("unidad", rs.getString("unidad"));
                    row.put("placa", rs.getString("placa"));
                    row.put("conductor", rs.getString("conductor"));
                    row.put("kilometraje", rs.getBigDecimal("kilometraje"));
                    row.put("vehiculo", rs.getString("vehiculo"));
                    row.put("litros", rs.getBigDecimal("litros"));
                    row.put("importe", rs.getBigDecimal("importe"));
                    row.put("comision", rs.getBigDecimal("comision"));
                    row.put("vendedor", rs.getString("vendedor"));
                    row.put("plantaId", rs.getObject("planta_id"));
                    row.put("creadoPor", rs.getObject("creado_por"));
                    row.put("fechaCarga", rs.getTimestamp("fecha_carga"));
                    row.put("fechaRegistro", rs.getTimestamp("fecha_registro"));
                    out.add(row);
                }
            }
            }
        }
        return out;
    }

    public Map<String, Object> obtenerCargaDieselPorId(int id) throws SQLException {
        try (Connection con = conexion.getDataSource().getConnection()) {
            if (!tablaExiste(con, "diesel_cargas")) {
                return null;
            }
            String unidadExpr = columnaExiste(con, "unidades_moviles", "nombre_unidad")
                    ? "IFNULL(u.nombre_unidad,'')"
                    : "IFNULL(u.tipo,'')";
            String sql = "SELECT d.id, d.unidad_id, " + unidadExpr + " AS unidad, IFNULL(d.placa,'') AS placa, "
                    + "IFNULL(d.conductor,'') AS conductor, IFNULL(d.kilometraje,0) AS kilometraje, IFNULL(d.vehiculo,'') AS vehiculo, "
                    + "IFNULL(d.litros,0) AS litros, IFNULL(d.importe,0) AS importe, IFNULL(d.comision,0) AS comision, "
                    + "IFNULL(d.vendedor,'') AS vendedor, d.planta_id, d.creado_por, d.fecha_carga, d.fecha_registro "
                    + "FROM diesel_cargas d LEFT JOIN unidades_moviles u ON u.id = d.unidad_id WHERE d.id = ? LIMIT 1";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("id", rs.getInt("id"));
                    row.put("unidadId", rs.getObject("unidad_id"));
                    row.put("unidad", rs.getString("unidad"));
                    row.put("placa", rs.getString("placa"));
                    row.put("conductor", rs.getString("conductor"));
                    row.put("kilometraje", rs.getBigDecimal("kilometraje"));
                    row.put("vehiculo", rs.getString("vehiculo"));
                    row.put("litros", rs.getBigDecimal("litros"));
                    row.put("importe", rs.getBigDecimal("importe"));
                    row.put("comision", rs.getBigDecimal("comision"));
                    row.put("vendedor", rs.getString("vendedor"));
                    row.put("plantaId", rs.getObject("planta_id"));
                    row.put("creadoPor", rs.getObject("creado_por"));
                    row.put("fechaCarga", rs.getTimestamp("fecha_carga"));
                    row.put("fechaRegistro", rs.getTimestamp("fecha_registro"));
                    return row;
                }
            }
            }
        }
        return null;
    }

    public int registrarCargaDiesel(Map<String, Object> p, int plantaSesion, int usuarioId) throws SQLException {
        Integer plantaId = toIntN(p.get("plantaId"));
        if ((plantaId == null || plantaId <= 0) && plantaSesion > 0) {
            plantaId = plantaSesion;
        }
        if (plantaId == null || plantaId <= 0) {
            throw new SQLException("Planta requerida");
        }
        BigDecimal litros = toBd(p.get("litros"));
        if (litros == null || litros.compareTo(BigDecimal.ZERO) <= 0) {
            throw new SQLException("Litros invalidos");
        }

        Integer unidadId = toIntN(p.get("unidadId"));
        String placa = toStr(p.get("placa"));
        String conductor = toStr(p.get("conductor"));
        BigDecimal kilometraje = toBd(p.get("kilometraje"));
        if (kilometraje == null) kilometraje = BigDecimal.ZERO;
        String vehiculo = toStr(p.get("vehiculo"));
        BigDecimal importe = toBd(p.get("importe"));
        if (importe == null) importe = BigDecimal.ZERO;
        BigDecimal comision = toBd(p.get("comision"));
        if (comision == null) comision = BigDecimal.ZERO;
        String vendedor = toStr(p.get("vendedor"));
        Timestamp fechaCarga = toTimestamp(p.get("fechaCarga"));
        if (fechaCarga == null) fechaCarga = new Timestamp(System.currentTimeMillis());

        String selInv = "SELECT id, cantidad FROM inventario_agregados "
                + "WHERE planta_id = ? AND (UPPER(material_tipo)='DIESEL' OR UPPER(nombre_especifico)='DIESEL') "
                + "ORDER BY id ASC LIMIT 1 FOR UPDATE";
        String updInv = "UPDATE inventario_agregados SET cantidad = cantidad - ?, ultima_actualizacion = CURRENT_TIMESTAMP WHERE id = ?";
        String insCarga = "INSERT INTO diesel_cargas "
                + "(unidad_id, placa, conductor, kilometraje, vehiculo, litros, importe, comision, vendedor, planta_id, creado_por, fecha_carga) "
                + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";
        String insMov = "INSERT INTO movimientos_inventario_agregados "
                + "(inventario_agregado_id, nota_venta_id, formula_id, remision_id, tipo_movimiento, cantidad, usuario_id, observaciones) "
                + "VALUES (?, NULL, NULL, NULL, 'AJUSTE', ?, ?, ?)";

        try (Connection con = conexion.getDataSource().getConnection()) {
            con.setAutoCommit(false);
            try {
                Integer invId = null;
                BigDecimal stockActual = BigDecimal.ZERO;
                try (PreparedStatement ps = con.prepareStatement(selInv)) {
                    ps.setInt(1, plantaId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            invId = rs.getInt("id");
                            stockActual = rs.getBigDecimal("cantidad");
                            if (stockActual == null) stockActual = BigDecimal.ZERO;
                        }
                    }
                }
                if (invId == null) {
                    throw new SQLException("No existe agregado DIESEL en inventario para la planta");
                }
                if (stockActual.compareTo(litros) < 0) {
                    throw new SQLException("Stock insuficiente de DIESEL. Disponible: " + stockActual.toPlainString());
                }

                try (PreparedStatement ps = con.prepareStatement(updInv)) {
                    ps.setBigDecimal(1, litros);
                    ps.setInt(2, invId);
                    ps.executeUpdate();
                }

                int idGenerado = -1;
                try (PreparedStatement ps = con.prepareStatement(insCarga, Statement.RETURN_GENERATED_KEYS)) {
                    if (unidadId == null) ps.setNull(1, Types.INTEGER); else ps.setInt(1, unidadId);
                    ps.setString(2, placa);
                    ps.setString(3, conductor);
                    ps.setBigDecimal(4, kilometraje);
                    ps.setString(5, vehiculo);
                    ps.setBigDecimal(6, litros);
                    ps.setBigDecimal(7, importe);
                    ps.setBigDecimal(8, comision);
                    ps.setString(9, vendedor);
                    ps.setInt(10, plantaId);
                    if (usuarioId > 0) ps.setInt(11, usuarioId); else ps.setNull(11, Types.INTEGER);
                    ps.setTimestamp(12, fechaCarga);
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) idGenerado = rs.getInt(1);
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(insMov)) {
                    ps.setInt(1, invId);
                    ps.setBigDecimal(2, litros);
                    if (usuarioId > 0) ps.setInt(3, usuarioId); else ps.setNull(3, Types.INTEGER);
                    ps.setString(4, "Carga diesel unidad " + (placa == null ? "" : placa));
                    ps.executeUpdate();
                } catch (SQLException ignore) {
                    // La tabla puede no existir en instalaciones antiguas.
                }

                con.commit();
                return idGenerado;
            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    private static String toStr(Object o) {
        if (o == null) return null;
        String s = String.valueOf(o).trim();
        return s.isEmpty() ? null : s;
    }

    private boolean tablaExiste(Connection con, String tabla) throws SQLException {
        String sql = "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tabla);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private boolean columnaExiste(Connection con, String tabla, String columna) throws SQLException {
        String sql = "SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = ? AND column_name = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tabla);
            ps.setString(2, columna);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private void setPreparedValue(PreparedStatement ps, int index, Object value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.NULL);
        } else if (value instanceof Integer) {
            ps.setInt(index, ((Integer) value).intValue());
        } else if (value instanceof BigDecimal) {
            ps.setBigDecimal(index, (BigDecimal) value);
        } else if (value instanceof java.sql.Date) {
            ps.setDate(index, (java.sql.Date) value);
        } else if (value instanceof Timestamp) {
            ps.setTimestamp(index, (Timestamp) value);
        } else {
            ps.setString(index, String.valueOf(value));
        }
    }

    private static Integer toIntN(Object o) {
        if (o == null) return null;
        try {
            String s = String.valueOf(o).trim();
            if (s.isEmpty()) return null;
            return Integer.parseInt(s);
        } catch (Exception e) {
            return null;
        }
    }

    private static BigDecimal toBd(Object o) {
        if (o == null) return null;
        try {
            String s = String.valueOf(o).trim();
            if (s.isEmpty()) return null;
            return new BigDecimal(s);
        } catch (Exception e) {
            return null;
        }
    }

    private static Timestamp toTimestamp(Object o) {
        if (o == null) return null;
        try {
            String s = String.valueOf(o).trim();
            if (s.isEmpty()) return null;
            String n = s.replace("T", " ");
            if (n.length() == 16) n += ":00";
            return Timestamp.valueOf(n);
        } catch (Exception e) {
            return null;
        }
    }
}
