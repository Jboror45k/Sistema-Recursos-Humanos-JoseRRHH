package com.controlasistencia.servlet;

import com.controlasistencia.util.Conexion;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/LoginServlet")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String usuario =
                request.getParameter("usuario");

        String password =
                request.getParameter("password");

        // ==================================================
        // VALIDAR CAMPOS
        // ==================================================

        if (usuario == null
                || usuario.trim().isEmpty()
                || password == null
                || password.trim().isEmpty()) {

            request.setAttribute(
                    "mensaje",
                    "❌ Debe ingresar usuario y contraseña."
            );

            request.getRequestDispatcher(
                    "login.jsp"
            ).forward(request, response);

            return;
        }

        usuario = usuario.trim();
        password = password.trim();

        try (Connection con = Conexion.conectar()) {

            // ==================================================
            // SUSPENDER AUTOMÁTICAMENTE
            // ==================================================

            suspenderEmpleadosAutomaticamente(con);

            // ==================================================
            // REACTIVAR AUTOMÁTICAMENTE
            // ==================================================

            reactivarEmpleadosAutomaticamente(con);

            // ==================================================
            // ACTUALIZAR TURNOS AUTOMÁTICAMENTE
            // ==================================================

            actualizarTurnosAutomaticamente(con);

            // ==================================================
            // LOGIN
            // ==================================================

            String sql =
                    "SELECT id, nombre_completo, id_rol, id_turno "
                    + "FROM empleados "
                    + "WHERE usuario=? "
                    + "AND password=? "
                    + "AND id_estado=1 "
                    + "AND id_rol IS NOT NULL";

            PreparedStatement ps =
                    con.prepareStatement(sql);

            ps.setString(1, usuario);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                int idUsuario =
                        rs.getInt("id");

                int idRol =
                        rs.getInt("id_rol");

                int idTurno =
                        rs.getInt("id_turno");

                String nombre =
                        rs.getString("nombre_completo");

                HttpSession session =
                        request.getSession(false);

                if (session != null) {
                    session.invalidate();
                }

                session =
                        request.getSession(true);

                session.setAttribute(
                        "usuario",
                        usuario
                );

                session.setAttribute(
                        "nombre",
                        nombre
                );

                session.setAttribute(
                        "nombreCompleto",
                        nombre
                );

                session.setAttribute(
                        "id_usuario",
                        idUsuario
                );

                session.setAttribute(
                        "idEmpleado",
                        idUsuario
                );

                session.setAttribute(
                        "idRol",
                        idRol
                );

                session.setAttribute(
                        "idTurno",
                        idTurno
                );

                // ==================================================
                // REDIRECCIONES
                // ==================================================

                switch (idRol) {

                    case 1:

                        response.sendRedirect(
                                "Mantenimiento_Gestion.jsp"
                        );

                        break;

                    case 2:

                        response.sendRedirect(
                                "menuAdminArea.jsp"
                        );

                        break;

                    case 3:

                        response.sendRedirect(
                                "menuEmpleado.jsp"
                        );

                        break;

                    default:

                        request.setAttribute(
                                "mensaje",
                                "❌ El rol asignado no es válido."
                        );

                        request.getRequestDispatcher(
                                "login.jsp"
                        ).forward(request, response);

                        break;
                }

            } else {

                request.setAttribute(
                        "mensaje",
                        "❌ Credenciales incorrectas o usuario suspendido."
                );

                request.getRequestDispatcher(
                        "login.jsp"
                ).forward(request, response);
            }

            rs.close();
            ps.close();

        } catch (Exception e) {

            e.printStackTrace();

            request.setAttribute(
                    "mensaje",
                    "❌ Ocurrió un error al iniciar sesión."
            );

            request.getRequestDispatcher(
                    "login.jsp"
            ).forward(request, response);
        }
    }

    // ==================================================
    // SUSPENSIÓN AUTOMÁTICA
    // ==================================================

    private void suspenderEmpleadosAutomaticamente(Connection con) {

        /*
            SOLO suspende:
            - Vacaciones
            - IGSS
            - Suspensión
            - Permiso

            NO suspende:
            - Cambio de turno
        */

        String sql =
                "UPDATE empleados e "
                + "INNER JOIN solicitudes s "
                + "ON e.id = s.id_empleado "

                + "SET "
                + "e.id_estado = 2, "
                + "e.suspendido_auto = 1, "
                + "e.fecha_reactivacion_auto = s.fecha_fin, "
                + "e.fecha_modificacion = NOW() "

                + "WHERE s.id_estado = 4 "

                + "AND s.id_tipo IN (1,2,3,4) "

                + "AND CURDATE() >= s.fecha_inicio "
                + "AND CURDATE() <= s.fecha_fin "

                + "AND e.id_estado != 2";

        try (PreparedStatement ps =
                con.prepareStatement(sql)) {

            int filas =
                    ps.executeUpdate();

            if (filas > 0) {

                System.out.println(
                        "Empleados suspendidos automáticamente: "
                        + filas
                );
            }

        } catch (Exception e) {

            System.out.println(
                    "Error al suspender empleados automáticamente"
            );

            e.printStackTrace();
        }
    }

    // ==================================================
    // REACTIVACIÓN AUTOMÁTICA
    // ==================================================

    private void reactivarEmpleadosAutomaticamente(Connection con) {

        String sql =
                "UPDATE empleados "
                + "SET id_estado = 1, "
                + "suspendido_auto = 0, "
                + "fecha_reactivacion_auto = NULL, "
                + "fecha_modificacion = NOW() "
                + "WHERE suspendido_auto = 1 "
                + "AND fecha_reactivacion_auto < CURDATE()";

        try (PreparedStatement ps =
                con.prepareStatement(sql)) {

            int filas =
                    ps.executeUpdate();

            if (filas > 0) {

                System.out.println(
                        "Empleados reactivados automáticamente: "
                        + filas
                );
            }

        } catch (Exception e) {

            System.out.println(
                    "Error al reactivar empleados automáticamente"
            );

            e.printStackTrace();
        }
    }

    // ==================================================
    // ACTUALIZAR TURNOS AUTOMÁTICAMENTE
    // ==================================================

    private void actualizarTurnosAutomaticamente(Connection con) {

        /*
            SOLO cambios de turno:
            id_tipo = 6
        */

        String sql =
                "UPDATE empleados e "
                + "INNER JOIN solicitudes s "
                + "ON e.id = s.id_empleado "

                + "SET "
                + "e.id_turno = s.turno_nuevo, "
                + "e.fecha_modificacion = NOW() "

                + "WHERE s.id_estado = 4 "

                + "AND s.id_tipo = 6 "

                + "AND CURDATE() >= s.fecha_inicio "

                + "AND e.id_turno != s.turno_nuevo";

        try (PreparedStatement ps =
                con.prepareStatement(sql)) {

            int filas =
                    ps.executeUpdate();

            if (filas > 0) {

                System.out.println(
                        "Turnos actualizados automáticamente: "
                        + filas
                );
            }

        } catch (Exception e) {

            System.out.println(
                    "Error al actualizar turnos automáticamente"
            );

            e.printStackTrace();
        }
    }

    // ==================================================
    // LOGOUT
    // ==================================================

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        String accion =
                request.getParameter("accion");

        if ("logout".equals(accion)) {

            HttpSession session =
                    request.getSession(false);

            if (session != null) {
                session.invalidate();
            }

            response.sendRedirect("login.jsp");
        }
    }
}