package com.controlasistencia.servlet;

import com.controlasistencia.util.Conexion;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/CambioTurnoEmpleadoServlet")
public class CambioTurnoEmpleadoServlet extends HttpServlet {

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        try {

            HttpSession session =
                    request.getSession(false);

            if (session == null
                    || session.getAttribute("idEmpleado") == null) {

                response.sendRedirect("login.jsp");
                return;
            }

            int idEmpleado =
                    (int) session.getAttribute("idEmpleado");

            String fechaInicial =
                    request.getParameter("fecha_inicial");

            String turnoInicial =
                    request.getParameter("turno_inicial");

            String fechaNueva =
                    request.getParameter("fecha_nueva");

            String turnoNuevo =
                    request.getParameter("turno_nuevo");

            String justificacion =
                    request.getParameter("justificacion");

            String adminAsignado =
                    request.getParameter("admin_asignado");

            // ==================================================
            // VALIDAR CAMPOS VACÍOS
            // ==================================================

            if (fechaInicial == null
                    || fechaInicial.trim().isEmpty()
                    || turnoInicial == null
                    || turnoInicial.trim().isEmpty()
                    || fechaNueva == null
                    || fechaNueva.trim().isEmpty()
                    || turnoNuevo == null
                    || turnoNuevo.trim().isEmpty()
                    || justificacion == null
                    || justificacion.trim().isEmpty()
                    || adminAsignado == null
                    || adminAsignado.trim().isEmpty()) {

                response.sendRedirect(
                        "cambioTurno.jsp?error=1"
                );

                return;
            }

            // ==================================================
            // VALIDAR FECHAS
            // ==================================================

            LocalDate hoy =
                    LocalDate.now();

            LocalDate fechaInicioDate =
                    LocalDate.parse(fechaInicial);

            LocalDate fechaNuevaDate =
                    LocalDate.parse(fechaNueva);

            // NO permitir fechas pasadas

            if (fechaInicioDate.isBefore(hoy)
                    || fechaNuevaDate.isBefore(hoy)) {

                response.sendRedirect(
                        "cambioTurno.jsp?error=fechaPasada"
                );

                return;
            }

            // VALIDAR orden correcto

            if (fechaInicioDate.isAfter(fechaNuevaDate)) {

                response.sendRedirect(
                        "cambioTurno.jsp?error=fechas"
                );

                return;
            }

            // ==================================================
            // DATOS
            // ==================================================

            int idTipo = 6;

            int idEstado = 3;

            int idTurnoInicial =
                    Integer.parseInt(turnoInicial);

            int idTurnoNuevo =
                    Integer.parseInt(turnoNuevo);

            // ==================================================
            // VALIDAR MISMO TURNO
            // ==================================================

            if (idTurnoInicial == idTurnoNuevo) {

                response.sendRedirect(
                        "cambioTurno.jsp?error=mismoTurno"
                );

                return;
            }

            int idAdminAsignado =
                    Integer.parseInt(adminAsignado);

            String motivo =
                    justificacion.trim();

            // ==================================================
            // VALIDAR DUPLICADO
            // ==================================================

            try (Connection con =
                    Conexion.conectar()) {

                String sqlValidar =

                        "SELECT COUNT(*) "
                        + "FROM solicitudes "
                        + "WHERE id_empleado = ? "
                        + "AND fecha_inicio = ? "
                        + "AND turno_nuevo = ? "
                        + "AND id_estado IN (3,4,6)";

                PreparedStatement psValidar =
                        con.prepareStatement(sqlValidar);

                psValidar.setInt(
                        1,
                        idEmpleado
                );

                psValidar.setString(
                        2,
                        fechaNueva
                );

                psValidar.setInt(
                        3,
                        idTurnoNuevo
                );

                ResultSet rs =
                        psValidar.executeQuery();

                if (rs.next() && rs.getInt(1) > 0) {

                    response.sendRedirect(
                            "cambioTurno.jsp?error=duplicado"
                    );

                    return;
                }
            }

            // ==================================================
            // INSERTAR
            // ==================================================

            try (Connection con =
                    Conexion.conectar()) {

                String sql =
                        "INSERT INTO solicitudes "
                        + "(id_empleado, id_tipo, fecha_inicio, fecha_fin, motivo, id_estado, turno_inicial, turno_nuevo, admin_asignado) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

                PreparedStatement ps =
                        con.prepareStatement(sql);

                ps.setInt(1, idEmpleado);
                ps.setInt(2, idTipo);
                ps.setString(3, fechaInicial);
                ps.setString(4, fechaNueva);
                ps.setString(5, motivo);
                ps.setInt(6, idEstado);
                ps.setInt(7, idTurnoInicial);
                ps.setInt(8, idTurnoNuevo);
                ps.setInt(9, idAdminAsignado);

                int filas =
                        ps.executeUpdate();

                if (filas > 0) {

                    String nombreTurnoInicial =
                            obtenerNombreTurno(turnoInicial);

                    String nombreTurnoNuevo =
                            obtenerNombreTurno(turnoNuevo);

                    String descripcionBitacora =
                            "Empleado creó solicitud de cambio de turno "
                            + "desde " + fechaInicial
                            + " (" + nombreTurnoInicial + ") "
                            + "hacia " + fechaNueva
                            + " (" + nombreTurnoNuevo + ") "
                            + "| Justificación: " + motivo
                            + " | Admin asignado ID: " + idAdminAsignado;

                    String sqlBitacora =
                            "INSERT INTO bitacora "
                            + "(id_usuario, accion, descripcion, fecha) "
                            + "VALUES (?, ?, ?, NOW())";

                    PreparedStatement psBitacora =
                            con.prepareStatement(sqlBitacora);

                    psBitacora.setInt(1, idEmpleado);

                    psBitacora.setString(
                            2,
                            "CREAR CAMBIO TURNO"
                    );

                    psBitacora.setString(
                            3,
                            descripcionBitacora
                    );

                    psBitacora.executeUpdate();

                    response.sendRedirect(
                            "cambioTurno.jsp?ok=1"
                    );

                } else {

                    response.sendRedirect(
                            "cambioTurno.jsp?error=1"
                    );
                }
            }

        } catch (NumberFormatException e) {

            e.printStackTrace();

            response.sendRedirect(
                    "cambioTurno.jsp?error=1"
            );

        } catch (Exception e) {

            e.printStackTrace();

            response.sendRedirect(
                    "cambioTurno.jsp?error=1"
            );
        }
    }

    private String obtenerNombreTurno(String idTurno) {

        if ("1".equals(idTurno)) {

            return "Matutino";

        } else if ("2".equals(idTurno)) {

            return "Vespertino";

        } else if ("3".equals(idTurno)) {

            return "Nocturno";
        }

        return "No definido";
    }
}