package com.controlasistencia.servlet;

import com.controlasistencia.dao.SolicitudDAO;
import com.controlasistencia.modelo.Solicitud;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/permisos_aprobados_admin_area")
public class PermisosAprobadosAdminAreaServlet extends HttpServlet {

    SolicitudDAO dao = new SolicitudDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("idEmpleado") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        int idAdminArea = Integer.parseInt(session.getAttribute("idEmpleado").toString());

        String fechaInicio = request.getParameter("fechaInicio");
        String fechaFin = request.getParameter("fechaFin");

        List<Solicitud> lista = dao.listarPermisosAprobadosAdminArea(
                idAdminArea,
                fechaInicio,
                fechaFin
        );

        request.setAttribute("listaPermisos", lista);
        request.setAttribute("fechaInicio", fechaInicio);
        request.setAttribute("fechaFin", fechaFin);

        request.getRequestDispatcher("permisosAprobadosAdminArea.jsp").forward(request, response);
    }
}