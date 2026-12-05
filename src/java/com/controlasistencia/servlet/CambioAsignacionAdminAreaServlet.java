package com.controlasistencia.servlet;

import com.controlasistencia.util.Conexion;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/CambioAsignacionAdminAreaServlet")
public class CambioAsignacionAdminAreaServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        try {
            HttpSession session = request.getSession(false);

            if (session == null || session.getAttribute("usuario") == null) {
                response.sendRedirect("login.jsp");
                return;
            }

            Object idSesionObj = session.getAttribute("idEmpleado");

            if (idSesionObj == null) {
                idSesionObj = session.getAttribute("id_usuario");
            }

            if (idSesionObj == null) {
                response.sendRedirect("login.jsp");
                return;
            }

            int idAdminArea = Integer.parseInt(idSesionObj.toString());

            Object rolObj = session.getAttribute("idRol");

            if (rolObj == null || Integer.parseInt(rolObj.toString()) != 2) {
                response.sendRedirect("login.jsp");
                return;
            }

            String sedeNuevaStr = request.getParameter("id_sede_nueva");
            String areaNuevaStr = request.getParameter("id_area_nueva");
            String turnoNuevoStr = request.getParameter("turno_nuevo");
            String motivo = request.getParameter("motivo");

            if (sedeNuevaStr == null || sedeNuevaStr.trim().isEmpty()
                    || areaNuevaStr == null || areaNuevaStr.trim().isEmpty()
                    || turnoNuevoStr == null || turnoNuevoStr.trim().isEmpty()
                    || motivo == null || motivo.trim().isEmpty()) {

                response.sendRedirect("cambioAsignacionAdminArea.jsp?error=1");
                return;
            }

            int idSedeNueva = Integer.parseInt(sedeNuevaStr.trim());
            int idAreaNueva = Integer.parseInt(areaNuevaStr.trim());
            int idTurnoNuevo = Integer.parseInt(turnoNuevoStr.trim());
            motivo = motivo.trim();

            try (Connection con = Conexion.conectar()) {

                // Validar que el AdminArea exista y obtener su asignación actual
                String sqlActual =
                        "SELECT id_sede, id_area, id_turno " +
                        "FROM empleados " +
                        "WHERE id = ? AND id_rol = 2 AND id_estado = 1";

                PreparedStatement psActual = con.prepareStatement(sqlActual);
                psActual.setInt(1, idAdminArea);

                ResultSet rsActual = psActual.executeQuery();

                if (!rsActual.next()) {
                    response.sendRedirect("cambioAsignacionAdminArea.jsp?error=1");
                    return;
                }

                int idSedeActual = rsActual.getInt("id_sede");
                int idAreaActual = rsActual.getInt("id_area");
                int idTurnoActual = rsActual.getInt("id_turno");

                // Validar que no solicite exactamente lo mismo
                if (idSedeActual == idSedeNueva
                        && idAreaActual == idAreaNueva
                        && idTurnoActual == idTurnoNuevo) {

                    response.sendRedirect("cambioAsignacionAdminArea.jsp?error=1");
                    return;
                }

                // Validar que no exista otra solicitud pendiente igual para este AdminArea
                String sqlPendiente =
                        "SELECT id FROM solicitudes " +
                        "WHERE id_empleado = ? " +
                        "AND id_tipo = 11 " +
                        "AND id_estado = 6";

                PreparedStatement psPendiente = con.prepareStatement(sqlPendiente);
                psPendiente.setInt(1, idAdminArea);

                ResultSet rsPendiente = psPendiente.executeQuery();

                if (rsPendiente.next()) {
                    response.sendRedirect("cambioAsignacionAdminArea.jsp?error=1");
                    return;
                }

                // Guardar solicitud directa a RRHH
                String sqlInsert =
                        "INSERT INTO solicitudes " +
                        "(id_empleado, id_tipo, fecha_inicio, fecha_fin, motivo, id_estado, id_sede_nueva, id_area_nueva, turno_nuevo) " +
                        "VALUES (?, 11, CURDATE(), CURDATE(), ?, 6, ?, ?, ?)";

                PreparedStatement ps = con.prepareStatement(sqlInsert);
                ps.setInt(1, idAdminArea);
                ps.setString(2, motivo);
                ps.setInt(3, idSedeNueva);
                ps.setInt(4, idAreaNueva);
                ps.setInt(5, idTurnoNuevo);

                int filas = ps.executeUpdate();

                if (filas > 0) {

                    String descripcion =
                            "AdminArea solicitó cambio de asignación. "
                            + "Actual: sede " + idSedeActual
                            + ", área " + idAreaActual
                            + ", turno " + idTurnoActual
                            + " | Nuevo: sede " + idSedeNueva
                            + ", área " + idAreaNueva
                            + ", turno " + idTurnoNuevo
                            + " | Motivo: " + motivo;

                    String sqlBitacora =
                            "INSERT INTO bitacora " +
                            "(id_usuario, id_empleado, accion, descripcion, fecha, valor_anterior, valor_nuevo) " +
                            "VALUES (?, ?, ?, ?, NOW(), ?, ?)";

                    PreparedStatement psBitacora = con.prepareStatement(sqlBitacora);
                    psBitacora.setInt(1, idAdminArea);
                    psBitacora.setInt(2, idAdminArea);
                    psBitacora.setString(3, "SOLICITUD CAMBIO ASIGNACION");
                    psBitacora.setString(4, descripcion);
                    psBitacora.setString(5, "Sede " + idSedeActual + " | Área " + idAreaActual + " | Turno " + idTurnoActual);
                    psBitacora.setString(6, "Sede " + idSedeNueva + " | Área " + idAreaNueva + " | Turno " + idTurnoNuevo);

                    psBitacora.executeUpdate();

                    response.sendRedirect("cambioAsignacionAdminArea.jsp?ok=1");

                } else {
                    response.sendRedirect("cambioAsignacionAdminArea.jsp?error=1");
                }
            }

        } catch (NumberFormatException e) {
            e.printStackTrace();
            response.sendRedirect("cambioAsignacionAdminArea.jsp?error=1");

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("cambioAsignacionAdminArea.jsp?error=1");
        }
    }
}