package Sql;

import Modelos.Produccion;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProduccionDAO {

    Conexion conexion = new Conexion();

    public List<Produccion> listar() {
        List<Produccion> lista = new ArrayList<>();
        String sql = "SELECT * FROM produccion";

        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Produccion p = new Produccion();
                p.setId(rs.getInt("id"));
                p.setConcretera(rs.getString("concretera"));
                p.setCantidadProducida(rs.getInt("cantidad_producida"));
                p.setFecha(rs.getString("fecha"));
                lista.add(p);
            }

        } catch (SQLException e) {
            System.err.println("Error en listar ProduccionDAO: " + e.getMessage());
        }

        return lista;
    }
}
