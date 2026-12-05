package com.controlasistencia.servlet;

import com.controlasistencia.util.Conexion;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;
import java.time.LocalDate;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/GestionEmpleadoServlet")
public class GestionEmpleadoServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        try {

            HttpSession session = request.getSession(false);

            if (session == null || session.getAttribute("idEmpleado") == null) {

                response.sendRedirect("login.jsp");
                return;
            }

            int idEmpleado = (int) session.getAttribute("idEmpleado");

            String tipoGestionStr = request.getParameter("tipoGestion");
            String fechaInicio = request.getParameter("fecha_inicio");
            String fechaFin = request.getParameter("fecha_fin");
            String motivo = request.getParameter("motivo");

            String sedeNuevaStr = request.getParameter("id_sede_nueva");
            String areaNuevaStr = request.getParameter("id_area_nueva");
            String puestoSolicitado = request.getParameter("puesto_solicitado");

            String adminAsignadoStr = request.getParameter("admin_asignado");

            // ==============================
            // VALIDAR CAMPOS OBLIGATORIOS
            // ==============================

            if (tipoGestionStr == null || tipoGestionStr.trim().isEmpty()
                    || fechaInicio == null || fechaInicio.trim().isEmpty()
                    || fechaFin == null || fechaFin.trim().isEmpty()
                    || adminAsignadoStr == null || adminAsignadoStr.trim().isEmpty()) {

                response.sendRedirect("gestionesEmpleado.jsp?error=1");
                return;
            }

            int idTipo;
            int adminAsignado;

            try {

                idTipo = Integer.parseInt(tipoGestionStr.trim());
                adminAsignado = Integer.parseInt(adminAsignadoStr.trim());

            } catch (NumberFormatException e) {

                response.sendRedirect("gestionesEmpleado.jsp?error=1");
                return;
            }

            // ==============================
            // VALIDAR FECHAS
            // ==============================

            LocalDate hoy = LocalDate.now();

            LocalDate fechaInicioDate = LocalDate.parse(fechaInicio);
            LocalDate fechaFinDate = LocalDate.parse(fechaFin);

            // NO FECHAS PASADAS
            if (fechaInicioDate.isBefore(hoy)) {

                response.sendRedirect("gestionesEmpleado.jsp?error=1");
                return;
            }

            // FECHA FIN NO MENOR
            if (fechaFinDate.isBefore(fechaInicioDate)) {

                response.sendRedirect("gestionesEmpleado.jsp?error=1");
                return;
            }

            Integer idSedeNueva = null;
            Integer idAreaNueva = null;

            // ==============================
            // LIMPIAR DATOS
            // ==============================

            if (motivo == null) {
                motivo = "";
            }

            motivo = motivo.trim();

            if (motivo.length() > 500) {

                response.sendRedirect("gestionesEmpleado.jsp?error=1");
                return;
            }

            if (puestoSolicitado == null) {
                puestoSolicitado = "";
            }

            puestoSolicitado = puestoSolicitado.trim();

            // ==============================
            // VALIDACIONES POR TIPO
            // ==============================

            // Otros
            if (idTipo == 7) {

                if (motivo.isEmpty()) {

                    response.sendRedirect("gestionesEmpleado.jsp?error=1");
                    return;
                }
            }

            // Traslado de sede
            if (idTipo == 8) {

                if (sedeNuevaStr == null
                        || sedeNuevaStr.trim().isEmpty()
                        || motivo.isEmpty()) {

                    response.sendRedirect("gestionesEmpleado.jsp?error=1");
                    return;
                }

                try {

                    idSedeNueva = Integer.parseInt(sedeNuevaStr.trim());

                } catch (NumberFormatException e) {

                    response.sendRedirect("gestionesEmpleado.jsp?error=1");
                    return;
                }
            }

            // Traslado de área
            if (idTipo == 9) {

                if (areaNuevaStr == null
                        || areaNuevaStr.trim().isEmpty()
                        || motivo.isEmpty()) {

                    response.sendRedirect("gestionesEmpleado.jsp?error=1");
                    return;
                }

                try {

                    idAreaNueva = Integer.parseInt(areaNuevaStr.trim());

                } catch (NumberFormatException e) {

                    response.sendRedirect("gestionesEmpleado.jsp?error=1");
                    return;
                }
            }

            // Solicitud de ascenso
            if (idTipo == 10) {

                if (puestoSolicitado.isEmpty()
                        || motivo.isEmpty()) {

                    response.sendRedirect("gestionesEmpleado.jsp?error=1");
                    return;
                }
            }

            // Gestiones normales sin motivo
            if (idTipo >= 1 && idTipo <= 5) {

                motivo = "";
            }

            /*
                Estados:
                3 = Pendiente AdminArea
                6 = Pendiente RRHH
             */

            int idEstado;

            if (idTipo == 10) {

                idEstado = 6;

            } else {

                idEstado = 3;
            }

            // ==============================
            // CONEXIÓN
            // ==============================

            try (Connection con = Conexion.conectar()) {

                // ==============================
                // VALIDAR ADMIN
                // ==============================

                String sqlValidarAdmin =
                        "SELECT e.id "
                        + "FROM empleados e "
                        + "INNER JOIN roles r ON e.id_rol = r.id "
                        + "WHERE e.id = ? "
                        + "AND e.id_estado = 1 "
                        + "AND REPLACE(LOWER(r.nombre),' ','') = 'adminarea'";

                PreparedStatement psValidarAdmin =
                        con.prepareStatement(sqlValidarAdmin);

                psValidarAdmin.setInt(1, adminAsignado);

                ResultSet rsAdmin = psValidarAdmin.executeQuery();

                if (!rsAdmin.next()) {

                    rsAdmin.close();
                    psValidarAdmin.close();

                    response.sendRedirect("gestionesEmpleado.jsp?error=1");
                    return;
                }

                rsAdmin.close();
                psValidarAdmin.close();

                // ==============================
                // VALIDAR DUPLICADOS MISMA FECHA
                // ==============================

                String sqlDuplicado =

                        "SELECT COUNT(*) "
                        + "FROM solicitudes "
                        + "WHERE id_empleado = ? "
                        + "AND ( "
                        + "(fecha_inicio <= ? AND fecha_fin >= ?) "
                        + "OR "
                        + "(fecha_inicio <= ? AND fecha_fin >= ?) "
                        + ") "
                        + "AND id_estado IN (3,4,6)";

                PreparedStatement psDuplicado =
                        con.prepareStatement(sqlDuplicado);

                psDuplicado.setInt(
                        1,
                        idEmpleado
                );

                psDuplicado.setString(
                        2,
                        fechaInicio
                );

                psDuplicado.setString(
                        3,
                        fechaInicio
                );

                psDuplicado.setString(
                        4,
                        fechaFin
                );

                psDuplicado.setString(
                        5,
                        fechaFin
                );

                ResultSet rsDuplicado =
                        psDuplicado.executeQuery();

                if (rsDuplicado.next()
                        && rsDuplicado.getInt(1) > 0) {

                    rsDuplicado.close();
                    psDuplicado.close();

                    response.sendRedirect(
                            "gestionesEmpleado.jsp?error=duplicado"
                    );

                    return;
                }

                rsDuplicado.close();
                psDuplicado.close();

                // ==============================
                // INSERTAR SOLICITUD
                // ==============================

                String sql =
                        "INSERT INTO solicitudes "
                        + "(id_empleado, id_tipo, fecha_inicio, fecha_fin, motivo, id_estado, "
                        + "id_sede_nueva, id_area_nueva, puesto_solicitado, admin_asignado) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

                PreparedStatement ps = con.prepareStatement(sql);

                ps.setInt(1, idEmpleado);
                ps.setInt(2, idTipo);
                ps.setString(3, fechaInicio);
                ps.setString(4, fechaFin);
                ps.setString(5, motivo);
                ps.setInt(6, idEstado);

                if (idSedeNueva != null) {

                    ps.setInt(7, idSedeNueva);

                } else {

                    ps.setNull(7, Types.INTEGER);
                }

                if (idAreaNueva != null) {

                    ps.setInt(8, idAreaNueva);

                } else {

                    ps.setNull(8, Types.INTEGER);
                }

                if (!puestoSolicitado.isEmpty()) {

                    ps.setString(9, puestoSolicitado);

                } else {

                    ps.setNull(9, Types.VARCHAR);
                }

                ps.setInt(10, adminAsignado);

                int filas = ps.executeUpdate();

                ps.close();

                // ==============================
                // BITÁCORA
                // ==============================

                if (filas > 0) {

                    String nombreTipo = obtenerNombreTipoGestion(idTipo);

                    String descripcionBitacora =
                            "Empleado creó solicitud de "
                            + nombreTipo
                            + " desde "
                            + fechaInicio
                            + " hasta "
                            + fechaFin
                            + " | Admin asignado ID: "
                            + adminAsignado;

                    if (!motivo.isEmpty()) {

                        descripcionBitacora +=
                                " | Motivo: " + motivo;
                    }

                    if (idSedeNueva != null) {

                        descripcionBitacora +=
                                " | Nueva sede ID: " + idSedeNueva;
                    }

                    if (idAreaNueva != null) {

                        descripcionBitacora +=
                                " | Nueva área ID: " + idAreaNueva;
                    }

                    if (!puestoSolicitado.isEmpty()) {

                        descripcionBitacora +=
                                " | Puesto solicitado: "
                                + puestoSolicitado;
                    }

                    String sqlBitacora =
                            "INSERT INTO bitacora "
                            + "(id_usuario, accion, descripcion, fecha) "
                            + "VALUES (?, ?, ?, NOW())";

                    PreparedStatement psBitacora =
                            con.prepareStatement(sqlBitacora);

                    psBitacora.setInt(1, idEmpleado);
                    psBitacora.setString(2, "CREAR GESTION");
                    psBitacora.setString(3, descripcionBitacora);

                    psBitacora.executeUpdate();

                    psBitacora.close();

                    response.sendRedirect(
                            "gestionesEmpleado.jsp?ok=1"
                    );

                } else {

                    response.sendRedirect(
                            "gestionesEmpleado.jsp?error=1"
                    );
                }
            }

        } catch (Exception e) {

            e.printStackTrace();

            response.sendRedirect(
                    "gestionesEmpleado.jsp?error=1"
            );
        }
    }

    private String obtenerNombreTipoGestion(int idTipo) {

        switch (idTipo) {

            case 1:
                return "Vacaciones";

            case 2:
                return "Permiso personal";

            case 3:
                return "IGSS";

            case 4:
                return "Licencia";

            case 5:
                return "Suspensión";

            case 7:
                return "Otros";

            case 8:
                return "Traslado de sede";

            case 9:
                return "Traslado de área";

            case 10:
                return "Solicitud de ascenso";

            default:
                return "Gestión";
        }
    }
}