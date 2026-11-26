package Sql;

import Modelos.NotaVenta;
import Modelos.Pago;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PagoDAO {

    private final Conexion conexion = new Conexion(); // Usamos la misma clase de conexión

    // Método para registrar un pago con transacción
   // Método corregido para registrar un pago
public boolean registrarPago(Pago pago) {
    String insertPagoSQL = "INSERT INTO pagos (nota_venta_id, monto, metodo_pago, referencia, notas) VALUES (?, ?, ?, ?, ?)";
    
    try (Connection conn = conexion.getDataSource().getConnection()) {
        conn.setAutoCommit(false); // Iniciar transacción

        try (PreparedStatement insertStmt = conn.prepareStatement(insertPagoSQL, Statement.RETURN_GENERATED_KEYS)) {
            
            System.out.println("=== EJECUTANDO INSERT PAGO ===");
            System.out.println("SQL: " + insertPagoSQL);
            System.out.println("Parámetros: " + pago.getNotaVentaId() + ", " + pago.getMonto() + ", " + 
                             pago.getMetodoPago() + ", " + pago.getReferencia() + ", " + pago.getNotas());

            // Insertar el pago
            insertStmt.setInt(1, pago.getNotaVentaId());
            insertStmt.setDouble(2, pago.getMonto());
            insertStmt.setString(3, pago.getMetodoPago());
            insertStmt.setString(4, pago.getReferencia());
            insertStmt.setString(5, pago.getNotas());

            int filasInsertadas = insertStmt.executeUpdate();
            System.out.println("Filas insertadas: " + filasInsertadas);

            if (filasInsertadas == 1) {
                // Obtener el ID generado
                try (ResultSet generatedKeys = insertStmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        pago.setId(generatedKeys.getInt(1));
                        System.out.println("ID generado: " + pago.getId());
                    }
                }
                conn.commit();
                System.out.println("Transacción confirmada exitosamente");
                return true;
            } else {
                conn.rollback();
                System.out.println("Rollback: No se insertaron filas");
                return false;
            }
        } catch (SQLException e) {
            conn.rollback();
            System.err.println("Error SQL en registrarPago: " + e.getMessage());
            System.err.println("SQLState: " + e.getSQLState());
            System.err.println("ErrorCode: " + e.getErrorCode());
            throw e;
        }
    } catch (SQLException e) {
        System.err.println("Error de conexión en registrarPago: " + e.getMessage());
        e.printStackTrace();
        return false;
    }
}

public String actualizarConReporte(NotaVenta nv) {
    String sql = "UPDATE notas_ventas SET total = ? WHERE id = ?";
    
    try (Connection conn = conexion.getDataSource().getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        
        ps.setDouble(1, nv.getTotal());
        ps.setInt(2, nv.getId());
        
        int filasAfectadas = ps.executeUpdate();
        
        if (filasAfectadas > 0) {
            return "OK";
        } else {
            return "No se encontró ninguna fila con el ID " + nv.getId() + ". Verifica que el registro exista en la tabla 'notas_ventas'.";
        }
        
    } catch (SQLException e) {
        // Aquí capturamos el "POR QUÉ" de MySQL
        return "Error de MySQL: " + e.getMessage() + " (Código: " + e.getErrorCode() + ")";
    }
}

public List<Pago> obtenerPagosPorNotaVenta(int notaVentaId) {
        List<Pago> pagos = new ArrayList<>();
        String sql = "SELECT * FROM pagos WHERE nota_venta_id = ? ORDER BY fecha_registro DESC";

        try (Connection conn = conexion.getDataSource().getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, notaVentaId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Pago pago = new Pago();
                    pago.setId(rs.getInt("id"));
                    pago.setNotaVentaId(rs.getInt("nota_venta_id"));
                    pago.setMonto(rs.getDouble("monto"));
                    pago.setMetodoPago(rs.getString("metodo_pago"));
                    pago.setReferencia(rs.getString("referencia"));
                    pago.setNotas(rs.getString("notas"));
                    pago.setFechaRegistro(rs.getTimestamp("fecha_registro"));

                    pagos.add(pago);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener pagos: " + e.getMessage());
        }

        return pagos;
    }

    // Método para obtener un pago por su ID
    public Pago obtenerPagoPorId(int id) {
        String sql = "SELECT * FROM pagos WHERE id = ?";

        try (Connection conn = conexion.getDataSource().getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Pago pago = new Pago();
                    pago.setId(rs.getInt("id"));
                    pago.setNotaVentaId(rs.getInt("nota_venta_id"));
                    pago.setMonto(rs.getDouble("monto"));
                    pago.setMetodoPago(rs.getString("metodo_pago"));
                    pago.setReferencia(rs.getString("referencia"));
                    pago.setNotas(rs.getString("notas"));
                    pago.setFechaRegistro(rs.getTimestamp("fecha_registro"));

                    return pago;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener pago por ID: " + e.getMessage());
        }

        return null;
    }

    // Método para actualizar un pago (solo ciertos campos)
    public boolean actualizarPago(Pago pago) {
        String sql = "UPDATE pagos SET notas = ?, referencia = ? WHERE id = ?";

        try (Connection conn = conexion.getDataSource().getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, pago.getNotas());
            stmt.setString(2, pago.getReferencia());
            stmt.setInt(3, pago.getId());

            int filasActualizadas = stmt.executeUpdate();
            return filasActualizadas > 0;

        } catch (SQLException e) {
            System.err.println("Error al actualizar pago: " + e.getMessage());
            return false;
        }
    }

    // Método para obtener todas las notas de venta con saldo pendiente
    public List<NotaVenta> obtenerNotasConSaldoPendiente() {
        List<NotaVenta> lista = new ArrayList<>();

        String sql = "SELECT n.*, c.nombre AS nombreCliente, "
                + "(n.total - IFNULL((SELECT SUM(monto) FROM pagos WHERE nota_venta_id = n.id), 0)) AS saldoPendiente "
                + "FROM notas_ventas n "
                + "JOIN clientes c ON n.cliente_id = c.id "
                + "WHERE (n.total - IFNULL((SELECT SUM(monto) FROM pagos WHERE nota_venta_id = n.id), 0)) > 0 "
                + "ORDER BY n.fecha DESC";

        try (Connection conn = conexion.getDataSource().getConnection(); PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                NotaVenta nota = new NotaVenta();
                nota.setId(rs.getInt("id"));
                nota.setCliente(rs.getInt("cliente_id"));
                nota.setNombreCliente(rs.getString("nombreCliente"));
                nota.setFecha(rs.getDate("fecha"));
                nota.setTotal(rs.getDouble("total"));
                nota.setEstadoVenta(rs.getString("estado_venta"));

                double totalPagado = rs.getDouble("total") - rs.getDouble("saldoPendiente");
                nota.setTotalPagado(totalPagado);

                lista.add(nota);
            }

        } catch (SQLException e) {
            System.err.println("Error al obtener notas con saldo pendiente: " + e.getMessage());
        }

        return lista;
    }

}
