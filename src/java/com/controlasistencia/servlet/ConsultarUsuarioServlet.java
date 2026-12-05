package com.controlasistencia.servlet;

import com.controlasistencia.modelo.Empleado;
import com.controlasistencia.dao.EmpleadoDAO;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/ConsultarUsuarioServlet")
public class ConsultarUsuarioServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {

            HttpSession session = request.getSession(false);

            if (session == null || session.getAttribute("usuario") == null) {
                response.sendRedirect("login.jsp");
                return;
            }

            Integer idTurno = obtenerEnteroSesion(session, "idTurno");

            if (idTurno == null || idTurno <= 0) {
                response.sendRedirect("login.jsp");
                return;
            }

            EmpleadoDAO dao = new EmpleadoDAO();

            /*
                AdminRRHH por turno:
                Solo se muestran usuarios del mismo turno del AdminRRHH logueado.
                Los AdminRRHH no aparecen porque se manejan manualmente desde MySQL/phpMyAdmin.
            */
            List<Empleado> lista = dao.listarCompletoPorTurno(idTurno);

            request.setAttribute("listaUsuarios", lista);

            request.getRequestDispatcher("consultarUsuario.jsp")
                   .forward(request, response);

        } catch (Exception e) {
            e.printStackTrace();

            request.setAttribute("error", "Error al cargar usuarios: " + e.getMessage());
            request.getRequestDispatcher("consultarUsuario.jsp")
                   .forward(request, response);
        }
    }

    private Integer obtenerEnteroSesion(HttpSession session, String nombre) {
        try {
            Object valor = session.getAttribute(nombre);

            if (valor == null) {
                return null;
            }

            return Integer.parseInt(valor.toString());

        } catch (Exception e) {
            return null;
        }
    }
}