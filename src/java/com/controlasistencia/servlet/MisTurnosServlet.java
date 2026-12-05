package com.controlasistencia.servlet;

import com.controlasistencia.util.Conexion;
import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/MisTurnosServlet")
public class MisTurnosServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        // 🔐 VALIDAR SESIÓN
        if (session == null || session.getAttribute("idEmpleado") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        int idEmpleado = (int) session.getAttribute("idEmpleado");

        System.out.println("ID EMPLEADO: " + idEmpleado); // 🔍 DEBUG

        List<Object[]> lista = new ArrayList<>();

        try (Connection con = Conexion.conectar()) {

            String sql = "SELECT t.nombre, a.fecha_inicio, a.fecha_fin " +
                         "FROM asignacion_turnos a " +
                         "JOIN turnos t ON a.id_turno = t.id " +
                         "WHERE a.id_empleado = ?";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, idEmpleado);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                lista.add(new Object[]{
                    rs.getString("nombre"),
                    rs.getString("fecha_inicio"),
                    rs.getString("fecha_fin")
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("mensaje", "❌ Error al cargar turnos");
        }

        if (lista.isEmpty()) {
            request.setAttribute("mensaje", "⚠ No tienes turnos asignados");
        }

        request.setAttribute("turnos", lista);
        request.getRequestDispatcher("mis_turnos.jsp").forward(request, response);
    }
}