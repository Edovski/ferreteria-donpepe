package pe.utp.ferreteria.controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import pe.utp.ferreteria.config.ConexionBD;
import pe.utp.ferreteria.factory.DAOFactory;

/**
 * Servlet TEMPORAL de la Fase 1: comprueba que la conexión a MySQL funciona.
 * Usa JDBC directamente (algo que la arquitectura prohíbe en un Servlet), por eso se BORRA en la Fase 2.
 */
@WebServlet("/prueba-conexion")
public class PruebaConexionServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter salida = response.getWriter();

        String sql = "SELECT COUNT(*) FROM producto";
        try (Connection cn = ConexionBD.getInstancia().getConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            salida.println("<h1>Conexión OK — " + rs.getInt(1) + " productos</h1>");
            salida.println("<p>DAOFactory trabaja con: " + DAOFactory.getTipoBD() + "</p>");
        } catch (SQLException | IllegalStateException e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            salida.println("<h1>Error de conexión</h1><p>" + e.getMessage() + "</p>");
        }
    }
}
