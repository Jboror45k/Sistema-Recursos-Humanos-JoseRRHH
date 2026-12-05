package com.controlasistencia.servlet;

import com.controlasistencia.util.Conexion;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/HistorialServlet")
public class HistorialServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        // VALIDAR SESIÓN
        if (session == null || session.getAttribute("idEmpleado") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        int idEmpleado = (int) session.getAttribute("idEmpleado");

        List<Map<String, String>> lista = new ArrayList<>();

        try (Connection con = Conexion.conectar()) {

            String sql = "SELECT * FROM marcaje WHERE id_empleado = ? ORDER BY fecha DESC";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, idEmpleado);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                Map<String, String> fila = new HashMap<>();

                fila.put("usuario", session.getAttribute("usuario") != null
                        ? session.getAttribute("usuario").toString()
                        : "-");

                fila.put("fecha", rs.getString("fecha") != null ? rs.getString("fecha") : "-");
                fila.put("entrada", rs.getString("hora_entrada") != null ? rs.getString("hora_entrada") : "-");
                fila.put("descanso1", rs.getString("descanso1") != null ? rs.getString("descanso1") : "-");
                fila.put("descanso2", rs.getString("descanso2") != null ? rs.getString("descanso2") : "-");
                fila.put("salida", rs.getString("hora_salida") != null ? rs.getString("hora_salida") : "-");
                fila.put("estado_entrada", rs.getString("estado_entrada") != null ? rs.getString("estado_entrada") : "A tiempo");

                lista.add(fila);
            }

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("mensaje", "Error al cargar historial");
        }

        request.setAttribute("historial", lista);
        request.getRequestDispatcher("historial.jsp").forward(request, response);
    }
}