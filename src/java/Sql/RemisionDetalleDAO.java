package sql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import Sql.Conexion;

public class RemisionDetalleDAO {

    private Conexion conexion;

    public RemisionDetalleDAO() {
        this.conexion = new Conexion();
    }

    public void insertarDetalle(int remisionId, int productoId, double cantidad, double precioUnitario) throws SQLException {
        String sql = "INSERT INTO remisiones_detalle (remision_id, producto_id, cantidad, precio_unitario) VALUES (?, ?, ?, ?)";

        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, remisionId);
            ps.setInt(2, productoId);
            ps.setDouble(3, cantidad);
            ps.setDouble(4, precioUnitario);

            ps.executeUpdate();
        }
    }
}
