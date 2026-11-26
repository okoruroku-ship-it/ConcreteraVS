package Sql;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NotaSuministroDAO {

    private final Conexion conexion = new Conexion();

    public boolean registrarEntrada(int plantaId,
                                    String materialTipo,
                                    String nombreEspecifico,
                                    BigDecimal cantidad,
                                    BigDecimal precioUnitario,
                                    String unidadMedida,
                                    String firmaProveedor,
                                    String firmaGerente,
                                    int proveedorId,
                                    int gerenteId,
                                    String observaciones) {
        return registrarEntradaConId(
                plantaId,
                materialTipo,
                nombreEspecifico,
                cantidad,
                precioUnitario,
                unidadMedida,
                firmaProveedor,
                firmaGerente,
                proveedorId,
                gerenteId,
                observaciones,
                null
        ) > 0;
    }

    public int registrarEntradaConId(int plantaId,
                                     String materialTipo,
                                     String nombreEspecifico,
                                     BigDecimal cantidad,
                                     BigDecimal precioUnitario,
                                     String unidadMedida,
                                     String firmaProveedor,
                                     String firmaGerente,
                                     int proveedorId,
                                     int gerenteId,
                                     String observaciones) {
        return registrarEntradaConId(
                plantaId,
                materialTipo,
                nombreEspecifico,
                cantidad,
                precioUnitario,
                unidadMedida,
                firmaProveedor,
                firmaGerente,
                proveedorId,
                gerenteId,
                observaciones,
                null
        );
    }

    public int registrarEntradaConId(int plantaId,
                                     String materialTipo,
                                     String nombreEspecifico,
                                     BigDecimal cantidad,
                                     BigDecimal precioUnitario,
                                     String unidadMedida,
                                     String firmaProveedor,
                                     String firmaGerente,
                                     int proveedorId,
                                     int gerenteId,
                                     String observaciones,
                                     Timestamp fechaRegistroOverride) {

        String upsertInventario = "INSERT INTO inventario_agregados (material_tipo, nombre_especifico, cantidad, precio_unitario, unidad_medida, planta_id) "
                + "VALUES (?, ?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE cantidad = cantidad + VALUES(cantidad), precio_unitario = VALUES(precio_unitario), unidad_medida = VALUES(unidad_medida), ultima_actualizacion = CURRENT_TIMESTAMP";

        String insertNota = "INSERT INTO notas_suministro (planta_id, proveedor_id, gerente_id, material_tipo, nombre_especifico, cantidad, unidad_medida, precio_unitario, firma_proveedor, firma_gerente, observaciones, fecha_registro) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = conexion.getDataSource().getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement psInv = con.prepareStatement(upsertInventario);
                 PreparedStatement psNota = con.prepareStatement(insertNota, PreparedStatement.RETURN_GENERATED_KEYS)) {

                psInv.setString(1, materialTipo);
                psInv.setString(2, nombreEspecifico);
                psInv.setBigDecimal(3, cantidad);
                psInv.setBigDecimal(4, precioUnitario);
                psInv.setString(5, unidadMedida);
                psInv.setInt(6, plantaId);
                psInv.executeUpdate();

                psNota.setInt(1, plantaId);
                if (proveedorId > 0) {
                    psNota.setInt(2, proveedorId);
                } else {
                    psNota.setNull(2, java.sql.Types.INTEGER);
                }
                psNota.setInt(3, gerenteId);
                psNota.setString(4, materialTipo);
                psNota.setString(5, nombreEspecifico);
                psNota.setBigDecimal(6, cantidad);
                psNota.setString(7, unidadMedida);
                psNota.setBigDecimal(8, precioUnitario);
                psNota.setString(9, firmaProveedor);
                psNota.setString(10, firmaGerente);
                psNota.setString(11, observaciones);
                psNota.setTimestamp(12, fechaRegistroOverride != null ? fechaRegistroOverride : new Timestamp(System.currentTimeMillis()));
                psNota.executeUpdate();
                int notaId = -1;
                try (ResultSet rs = psNota.getGeneratedKeys()) {
                    if (rs.next()) {
                        notaId = rs.getInt(1);
                    }
                }

                con.commit();
                return notaId;
            } catch (SQLException e) {
                con.rollback();
                System.err.println("Error en registrarEntrada nota suministro: " + e.getMessage());
                return -1;
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.err.println("Error de conexion en registrarEntrada nota suministro: " + e.getMessage());
            return -1;
        }
    }

    public List<Map<String, Object>> listarPorPlanta(int plantaId) {
        List<Map<String, Object>> out = new ArrayList<>();
        String sql = "SELECT n.id, n.planta_id, n.proveedor_id, IFNULL(p.nombre, 'N/A') AS proveedor_nombre, "
                + "n.gerente_id, n.material_tipo, n.nombre_especifico, n.cantidad, n.unidad_medida, "
                + "n.precio_unitario, n.firma_proveedor, n.firma_gerente, n.observaciones, n.fecha_registro "
                + "FROM notas_suministro n "
                + "LEFT JOIN proveedores p ON p.id = n.proveedor_id "
                + "WHERE (? <= 0 OR n.planta_id = ?) "
                + "ORDER BY n.fecha_registro DESC";
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, plantaId);
            ps.setInt(2, plantaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("id", rs.getInt("id"));
                    row.put("plantaId", rs.getInt("planta_id"));
                    row.put("proveedorId", rs.getObject("proveedor_id"));
                    row.put("proveedorNombre", rs.getString("proveedor_nombre"));
                    row.put("gerenteId", rs.getInt("gerente_id"));
                    row.put("materialTipo", rs.getString("material_tipo"));
                    row.put("nombreEspecifico", rs.getString("nombre_especifico"));
                    row.put("cantidad", rs.getBigDecimal("cantidad"));
                    row.put("unidadMedida", rs.getString("unidad_medida"));
                    row.put("precioUnitario", rs.getBigDecimal("precio_unitario"));
                    row.put("firmaProveedor", rs.getString("firma_proveedor"));
                    row.put("firmaGerente", rs.getString("firma_gerente"));
                    row.put("observaciones", rs.getString("observaciones"));
                    row.put("fechaRegistro", rs.getTimestamp("fecha_registro"));
                    out.add(row);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error listarPorPlanta notas_suministro: " + e.getMessage());
        }
        return out;
    }

    public Map<String, Object> obtenerPorId(int notaId, int plantaId) {
        String sql = "SELECT n.id, n.planta_id, n.proveedor_id, IFNULL(p.nombre, 'N/A') AS proveedor_nombre, "
                + "n.gerente_id, n.material_tipo, n.nombre_especifico, n.cantidad, n.unidad_medida, "
                + "n.precio_unitario, n.firma_proveedor, n.firma_gerente, n.observaciones, n.fecha_registro "
                + "FROM notas_suministro n "
                + "LEFT JOIN proveedores p ON p.id = n.proveedor_id "
                + "WHERE n.id = ? AND (? <= 0 OR n.planta_id = ?) LIMIT 1";
        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, notaId);
            ps.setInt(2, plantaId);
            ps.setInt(3, plantaId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("id", rs.getInt("id"));
                    row.put("plantaId", rs.getInt("planta_id"));
                    row.put("proveedorId", rs.getObject("proveedor_id"));
                    row.put("proveedorNombre", rs.getString("proveedor_nombre"));
                    row.put("gerenteId", rs.getInt("gerente_id"));
                    row.put("materialTipo", rs.getString("material_tipo"));
                    row.put("nombreEspecifico", rs.getString("nombre_especifico"));
                    row.put("cantidad", rs.getBigDecimal("cantidad"));
                    row.put("unidadMedida", rs.getString("unidad_medida"));
                    row.put("precioUnitario", rs.getBigDecimal("precio_unitario"));
                    row.put("firmaProveedor", rs.getString("firma_proveedor"));
                    row.put("firmaGerente", rs.getString("firma_gerente"));
                    row.put("observaciones", rs.getString("observaciones"));
                    row.put("fechaRegistro", rs.getTimestamp("fecha_registro"));
                    return row;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error obtenerPorId notas_suministro: " + e.getMessage());
        }
        return null;
    }

    public Map<String, Object> eliminarConReversaInventario(int notaId, int plantaId) {
        Map<String, Object> out = new HashMap<>();
        out.put("success", false);
        out.put("message", "No se pudo eliminar la entrada");

        String selNota = "SELECT id, planta_id, material_tipo, nombre_especifico, cantidad "
                + "FROM notas_suministro WHERE id = ? FOR UPDATE";
        String selInv = "SELECT id, cantidad FROM inventario_agregados "
                + "WHERE planta_id = ? AND material_tipo = ? AND nombre_especifico = ? LIMIT 1 FOR UPDATE";
        String updInv = "UPDATE inventario_agregados SET cantidad = cantidad - ?, ultima_actualizacion = CURRENT_TIMESTAMP "
                + "WHERE id = ?";
        String delNota = "DELETE FROM notas_suministro WHERE id = ?";

        try (Connection con = conexion.getDataSource().getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement psNota = con.prepareStatement(selNota)) {
                psNota.setInt(1, notaId);
                try (ResultSet rsNota = psNota.executeQuery()) {
                    if (!rsNota.next()) {
                        con.rollback();
                        out.put("message", "La entrada no existe");
                        return out;
                    }

                    int plantaNota = rsNota.getInt("planta_id");
                    String materialTipo = rsNota.getString("material_tipo");
                    String nombreEspecifico = rsNota.getString("nombre_especifico");
                    BigDecimal cantidadNota = rsNota.getBigDecimal("cantidad");
                    if (cantidadNota == null) cantidadNota = BigDecimal.ZERO;

                    if (plantaId > 0 && plantaNota > 0 && plantaNota != plantaId) {
                        con.rollback();
                        out.put("message", "La entrada no pertenece a tu planta");
                        return out;
                    }

                    int inventarioId;
                    try (PreparedStatement psInv = con.prepareStatement(selInv)) {
                        psInv.setInt(1, plantaNota);
                        psInv.setString(2, materialTipo);
                        psInv.setString(3, nombreEspecifico);
                        try (ResultSet rsInv = psInv.executeQuery()) {
                            if (!rsInv.next()) {
                                con.rollback();
                                out.put("message", "No se encontro inventario para revertir el agregado");
                                return out;
                            }
                            inventarioId = rsInv.getInt("id");
                        }
                    }

                    try (PreparedStatement psUpd = con.prepareStatement(updInv)) {
                        psUpd.setBigDecimal(1, cantidadNota);
                        psUpd.setInt(2, inventarioId);
                        if (psUpd.executeUpdate() <= 0) {
                            con.rollback();
                            out.put("message", "No se pudo revertir inventario");
                            return out;
                        }
                    }

                    try (PreparedStatement psDel = con.prepareStatement(delNota)) {
                        psDel.setInt(1, notaId);
                        if (psDel.executeUpdate() <= 0) {
                            con.rollback();
                            out.put("message", "No se pudo eliminar la nota de suministro");
                            return out;
                        }
                    }

                    con.commit();
                    out.put("success", true);
                    out.put("message", "Entrada eliminada y agregado revertido en inventario");
                    out.put("notaId", notaId);
                    out.put("inventarioAgregadoId", inventarioId);
                    out.put("cantidadRevertida", cantidadNota);
                    return out;
                }
            } catch (SQLException ex) {
                con.rollback();
                out.put("message", "Error al eliminar entrada: " + ex.getMessage());
                return out;
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            out.put("message", "Error de conexion: " + ex.getMessage());
            return out;
        }
    }
}
