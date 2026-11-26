/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package Sql;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import Modelos.Frente;

/**
 *
 * @author USUARIO
 */
public class FrentesDAO {
    private Conexion conexion;

    public FrentesDAO() {
        conexion = new Conexion();
    }

    public List<Frente> obtenerTodos() throws SQLException {
        List<Frente> frentes = new ArrayList<>();
        String sql = "SELECT id, nombre FROM frentes";

        try (Connection con = conexion.getDataSource().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Frente frente = new Frente();
                frente.setId(rs.getInt("id"));
                frente.setNombre(rs.getString("nombre"));
                frentes.add(frente);
            }
        }

        return frentes;
    }
}
