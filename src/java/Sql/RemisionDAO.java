package Sql;

import Modelos.Cliente;
import Modelos.Remision;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RemisionDAO {

    private Conexion conexion;

    public RemisionDAO() {
        this.conexion = new Conexion();
    }

    public int insertarRemision(String folio, int notaVentaId, int clienteId, int transportista,
        int frente, String numContrato, String destino, String tipoContratacion, 
        String observaciones, String producto, double cantidad, int usuarioRegistro) throws SQLException {

    String sql = "INSERT INTO remisiones (folio, nota_venta_id, cliente_id, transportista, frente, "
            + "num_contrato, destino, tipo_contratacion, observaciones, producto, cantidad, usuario_registro, fecha_entrega) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    try (Connection conn = conexion.getDataSource().getConnection(); 
         PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

        ps.setString(1, folio);
        ps.setInt(2, notaVentaId);
        ps.setInt(3, clienteId);
        ps.setInt(4, transportista);
        ps.setInt(5, frente);
        ps.setString(6, numContrato);
        ps.setString(7, destino);
        ps.setString(8, tipoContratacion);
        ps.setString(9, observaciones);
        ps.setString(10, producto);
        ps.setDouble(11, cantidad);
        ps.setInt(12, usuarioRegistro);
        ps.setDate(13, new java.sql.Date(System.currentTimeMillis())); // Fecha actual

        int rowsAffected = ps.executeUpdate();

        if (rowsAffected > 0) {
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return -1;
    }
}

    public List<Remision> listar() {
        List<Remision> lista = new ArrayList<>();
        String sql = "SELECT r.*, c.nombre AS cliente_nombre FROM remisiones r "
                + "JOIN clientes c ON r.cliente_id = c.id "
                + "ORDER BY r.fecha_entrega DESC";

        try (Connection con = conexion.getDataSource().getConnection(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Remision r = new Remision();
                r.setId(rs.getInt("id"));
                r.setNumeroRemision(rs.getString("folio"));
                r.setFechaRemision(rs.getTimestamp("fecha_entrega"));

                Cliente cliente = new Cliente();
                cliente.setId(rs.getInt("cliente_id"));
                cliente.setNombre(rs.getString("cliente_nombre"));
                r.setCliente(cliente);

                r.setConductor(rs.getString("conductor")); // Asegúrate de que esta columna exista
                r.setTotal(rs.getDouble("total"));         // Total puedes calcularlo o traerlo directamente

                lista.add(r);
            }
        } catch (SQLException e) {
            System.err.println("Error en listar remisiones: " + e.getMessage());
        }

        return lista;
    }

   public Remision obtenerPorId(int id) {
    String sql = "SELECT r.id, r.folio, r.nota_venta_id, r.cliente_id, r.transportista, "
               + "r.frente, r.num_contrato, r.destino, r.tipo_contratacion, "
               + "r.observaciones, r.usuario_registro, r.fecha_entrega, "
               + "r.producto, r.cantidad, "
               + "c.nombre AS cliente_nombre FROM remisiones r "
               + "LEFT JOIN clientes c ON r.cliente_id = c.id "
               + "WHERE r.id = ?";
    
    System.out.println("=== DEBUG OBTENER REMISION POR ID ===");
    System.out.println("ID buscado: " + id);
    System.out.println("SQL: " + sql);
    
    try (Connection conn = conexion.getDataSource().getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        
        ps.setInt(1, id);
        
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                Remision remision = new Remision();
                
                // Mapeo de campos básicos
                remision.setId(rs.getInt("id"));
                remision.setFolio(rs.getString("folio"));
                remision.setNotaVentaId(rs.getInt("nota_venta_id"));
                remision.setClienteId(rs.getInt("cliente_id"));
                remision.setTransportista(rs.getString("transportista"));
                remision.setFrente(rs.getString("frente"));
                remision.setNumContrato(rs.getString("num_contrato"));
                remision.setDestino(rs.getString("destino"));
                remision.setTipoContratacion(rs.getString("tipo_contratacion"));
                remision.setObservaciones(rs.getString("observaciones"));
                remision.setUsuarioRegistro(rs.getInt("usuario_registro"));
                remision.setFechaEntrega(rs.getTimestamp("fecha_entrega"));
                
                // NUEVOS CAMPOS - Producto y Cantidad con debug
                String producto = rs.getString("producto");
                double cantidad = rs.getDouble("cantidad");
                
                System.out.println("Producto desde BD: '" + producto + "'");
                System.out.println("Cantidad desde BD: " + cantidad);
                
                remision.setProducto(producto);
                remision.setCantidad(cantidad);
                
                // Si necesitas el objeto Cliente completo
                if (rs.getString("cliente_nombre") != null) {
                    Cliente cliente = new Cliente();
                    cliente.setId(rs.getInt("cliente_id"));
                    cliente.setNombre(rs.getString("cliente_nombre"));
                    remision.setCliente(cliente);
                }
                
                System.out.println("Remision creada - Producto: '" + remision.getProducto() + "', Cantidad: " + remision.getCantidad());
                System.out.println("=====================================");
                
                return remision;
            } else {
                System.out.println("No se encontró remisión con ID: " + id);
            }
        }
    } catch (SQLException e) {
        System.err.println("Error al obtener remisión por ID: " + e.getMessage());
        e.printStackTrace();
    }
    return null;
}
    public List<Remision> obtenerTodos() {
        List<Remision> lista = new ArrayList<>();

        String sql = "SELECT * FROM remisiones ORDER BY id DESC";

        try (Connection conn = conexion.getDataSource().getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Remision remision = new Remision();
                remision.setId(rs.getInt("id"));
                remision.setFolio(rs.getString("folio"));
                remision.setNotaVentaId(rs.getInt("nota_venta_id"));
                remision.setClienteId(rs.getInt("cliente_id"));
                remision.setTransportista(rs.getString("transportista"));
                remision.setFrente(rs.getString("frente"));
                remision.setNumContrato(rs.getString("num_contrato"));
                remision.setDestino(rs.getString("destino"));
                remision.setTipoContratacion(rs.getString("tipo_contratacion"));
                remision.setObservaciones(rs.getString("observaciones"));
                remision.setUsuarioRegistro(rs.getInt("usuario_registro"));
                remision.setFechaEntrega(rs.getTimestamp("fecha_entrega"));
                // Agrega más setters si tu clase Remision tiene más campos

                lista.add(remision);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return lista;
    }

    public void guardar(Remision remision) throws SQLException {
        String sql = "INSERT INTO remisiones (folio, nota_venta_id, cliente_id, transportista, frente, "
                + "num_contrato, destino, tipo_contratacion, observaciones, usuario_registro, fecha_entrega) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW())";

        try (Connection conn = conexion.getDataSource().getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, remision.getFolio());
            ps.setInt(2, remision.getNotaVentaId());
            ps.setInt(3, remision.getClienteId());
            ps.setString(4, remision.getTransportista());
            ps.setString(5, remision.getFrente());
            ps.setString(6, remision.getNumContrato());
            ps.setString(7, remision.getDestino());
            ps.setString(8, remision.getTipoContratacion());
            ps.setString(9, remision.getObservaciones());
            ps.setInt(10, remision.getUsuarioRegistro());

            ps.executeUpdate();
        }
    }

}
