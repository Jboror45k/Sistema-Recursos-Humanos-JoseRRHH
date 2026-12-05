package com.controlasistencia.servlet;

import com.controlasistencia.util.Conexion;
import com.controlasistencia.dao.AsignacionTurnoDAO;
import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/AsignacionTurnoServlet")
public class AsignacionTurnoServlet extends HttpServlet {

    // ===========================
    // GET
    // ===========================
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null
                || session.getAttribute("idRol") == null
                || session.getAttribute("id_usuario") == null) {

            response.sendRedirect("login.jsp");
            return;
        }

        int rol =
                (int) session.getAttribute("idRol");

        int idUsuario =
                (int) session.getAttribute("id_usuario");

        // SOLO ADMIN AREA
        if (rol != 2) {

            response.sendRedirect("login.jsp");
            return;
        }

        try (Connection con = Conexion.conectar()) {

            List<Object[]> empleados =
                    new ArrayList<>();

            String sqlEmpleados =
                    "SELECT e.id, e.nombre_completo "
                    + "FROM empleados e "
                    + "INNER JOIN empleados jefe ON jefe.id = ? "
                    + "WHERE e.id_sede = jefe.id_sede "
                    + "AND e.id_area = jefe.id_area "
                    + "AND e.id_turno = jefe.id_turno "
                    + "AND e.id_estado = 1 "

                    // SOLO EMPLEADOS
                    + "AND e.id_rol = 3 "

                    + "AND e.id <> jefe.id "
                    + "ORDER BY e.nombre_completo ASC";

            PreparedStatement ps1 =
                    con.prepareStatement(sqlEmpleados);

            ps1.setInt(1, idUsuario);

            ResultSet rs1 =
                    ps1.executeQuery();

            while (rs1.next()) {

                empleados.add(new Object[]{
                    rs1.getInt("id"),
                    rs1.getString("nombre_completo")
                });
            }

            List<Object[]> turnos =
                    new ArrayList<>();

            String sqlTurnos =
                    "SELECT id, nombre, "
                    + "TIME_FORMAT(hora_inicio, '%h:%i %p') AS hora_inicio, "
                    + "TIME_FORMAT(hora_fin, '%h:%i %p') AS hora_fin, "
                    + "duracion_horas "
                    + "FROM turnos "
                    + "ORDER BY id ASC";

            PreparedStatement ps2 =
                    con.prepareStatement(sqlTurnos);

            ResultSet rs2 =
                    ps2.executeQuery();

            while (rs2.next()) {

                turnos.add(new Object[]{
                    rs2.getInt("id"),
                    rs2.getString("nombre"),
                    rs2.getString("hora_inicio"),
                    rs2.getString("hora_fin"),
                    rs2.getInt("duracion_horas")
                });
            }

            request.setAttribute(
                    "empleados",
                    empleados
            );

            request.setAttribute(
                    "turnos",
                    turnos
            );

            request.getRequestDispatcher(
                    "asignacion_turnos.jsp"
            ).forward(request, response);

        } catch (Exception e) {

            e.printStackTrace();

            response.sendRedirect(
                    "login.jsp?error=datos"
            );
        }
    }

    // ===========================
    // POST
    // ===========================
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {

            HttpSession session =
                    request.getSession(false);

            if (session == null
                    || session.getAttribute("id_usuario") == null
                    || session.getAttribute("idRol") == null) {

                response.sendRedirect("login.jsp");
                return;
            }

            int idUsuario =
                    (int) session.getAttribute("id_usuario");

            int rol =
                    (int) session.getAttribute("idRol");

            // SOLO ADMIN AREA
            if (rol != 2) {

                response.sendRedirect("login.jsp");
                return;
            }

            String empStr =
                    request.getParameter("empleado");

            String turnoStr =
                    request.getParameter("turno");

            String fechaInicio =
                    request.getParameter("fecha_inicio");

            String fechaFin =
                    request.getParameter("fecha_fin");

            // ===========================
            // VALIDAR CAMPOS VACÍOS
            // ===========================

            if (empStr == null
                    || turnoStr == null
                    || fechaInicio == null
                    || fechaFin == null
                    || empStr.isEmpty()
                    || turnoStr.isEmpty()
                    || fechaInicio.isEmpty()
                    || fechaFin.isEmpty()) {

                response.sendRedirect(
                        "AsignacionTurnoServlet?error=campos"
                );

                return;
            }

            int idEmpleado =
                    Integer.parseInt(empStr);

            int idTurno =
                    Integer.parseInt(turnoStr);

            // ==========================================
            // VALIDAR FECHAS PASADAS
            // ==========================================

            java.time.LocalDate hoy =
                    java.time.LocalDate.now();

            java.time.LocalDate inicio =
                    java.time.LocalDate.parse(fechaInicio);

            java.time.LocalDate fin =
                    java.time.LocalDate.parse(fechaFin);

            if (inicio.isBefore(hoy)
                    || fin.isBefore(hoy)) {

                response.sendRedirect(
                        "AsignacionTurnoServlet?error=fecha_pasada"
                );

                return;
            }

            // ==========================================
            // VALIDAR FECHA INICIO Y FIN
            // ==========================================

            if (fechaInicio.compareTo(fechaFin) > 0) {

                response.sendRedirect(
                        "AsignacionTurnoServlet?error=fechas"
                );

                return;
            }

            // ==========================================
            // VALIDAR TURNOS
            // ==========================================

            if (idTurno != 1
                    && idTurno != 2
                    && idTurno != 3) {

                response.sendRedirect(
                        "AsignacionTurnoServlet?error=turno"
                );

                return;
            }

            // ==========================================
            // VALIDAR EMPLEADO DEL JEFE
            // ==========================================

            if (!empleadoPerteneceAJefe(
                    idEmpleado,
                    idUsuario)) {

                response.sendRedirect(
                        "AsignacionTurnoServlet?error=permiso"
                );

                return;
            }

            AsignacionTurnoDAO dao =
                    new AsignacionTurnoDAO();

            boolean ok =
                    dao.asignarTurno(
                            idEmpleado,
                            idTurno,
                            fechaInicio,
                            fechaFin,
                            idUsuario
                    );

            if (ok) {

                response.sendRedirect(
                        "AsignacionTurnoServlet?ok=1"
                );

            } else {

                response.sendRedirect(
                        "AsignacionTurnoServlet?error=ocupado"
                );
            }

        } catch (NumberFormatException e) {

            response.sendRedirect(
                    "AsignacionTurnoServlet?error=formato"
            );

        } catch (Exception e) {

            e.printStackTrace();

            response.sendRedirect(
                    "AsignacionTurnoServlet?error=sistema"
            );
        }
    }

    // ===========================
    // VALIDAR EMPLEADO DEL JEFE
    // ===========================
    private boolean empleadoPerteneceAJefe(
            int idEmpleado,
            int idJefe) {

        String sql =
                "SELECT e.id "
                + "FROM empleados e "
                + "INNER JOIN empleados jefe ON jefe.id = ? "
                + "WHERE e.id = ? "
                + "AND e.id_sede = jefe.id_sede "
                + "AND e.id_area = jefe.id_area "
                + "AND e.id_turno = jefe.id_turno "
                + "AND e.id_estado = 1 "
                + "AND e.id_rol = 3 "
                + "AND e.id <> jefe.id";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idJefe);

            ps.setInt(2, idEmpleado);

            ResultSet rs =
                    ps.executeQuery();

            return rs.next();

        } catch (Exception e) {

            System.out.println(
                    "❌ Error al validar empleado del jefe"
            );

            e.printStackTrace();

            return false;
        }
    }
}