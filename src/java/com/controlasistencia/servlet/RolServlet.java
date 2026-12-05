package com.controlasistencia.servlet;

import com.controlasistencia.util.Conexion;
import java.io.IOException;
import java.net.URLEncoder;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.Normalizer;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/RolServlet")
public class RolServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("usuario") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        String admin = (String) session.getAttribute("usuario");
        Integer idTurnoAdmin = obtenerEnteroSesion(session, "idTurno");

        if (idTurnoAdmin == null || idTurnoAdmin <= 0) {
            response.sendRedirect("login.jsp");
            return;
        }

        String accion = request.getParameter("accion");

        try (Connection con = Conexion.conectar()) {

            if ("asignar".equals(accion)) {

                String idEmpleadoStr = request.getParameter("idEmpleado");
                String idRolStr = request.getParameter("idRol");

                if (idEmpleadoStr == null || idEmpleadoStr.isEmpty()
                        || idRolStr == null || idRolStr.isEmpty()) {

                    redirigir(response, "Datos incompletos");
                    return;
                }

                int idEmpleado = Integer.parseInt(idEmpleadoStr);
                int idRol = Integer.parseInt(idRolStr);

                if (empleadoEsAdminRRHH(con, idEmpleado)) {
                    redirigir(response, "Error: El AdminRRHH solo se modifica manualmente desde MySQL/phpMyAdmin");
                    return;
                }

                if (!empleadoPerteneceATurno(con, idEmpleado, idTurnoAdmin)) {
                    redirigir(response, "Error: Solo puede asignar roles a usuarios de su mismo turno");
                    return;
                }

                String nombreRol = obtenerNombreRol(con, idRol);

                if (nombreRol == null) {
                    redirigir(response, "Error: El rol seleccionado no existe");
                    return;
                }

                String rolNormalizado = normalizar(nombreRol);

                boolean esAdminArea =
                        rolNormalizado.equals("adminarea")
                        || rolNormalizado.equals("administradorarea")
                        || rolNormalizado.contains("adminarea");

                boolean esAdminRRHH =
                        idRol == 1
                        || rolNormalizado.equals("adminrrhh")
                        || rolNormalizado.contains("rrhh");

                if (esAdminRRHH) {
                    redirigir(response, "Error: El rol AdminRRHH solo se asigna manualmente desde MySQL/phpMyAdmin");
                    return;
                }

                boolean yaExisteAdminAreaMismaUbicacion = false;

                if (esAdminArea) {

                    UbicacionEmpleado ubicacion = obtenerUbicacionEmpleado(con, idEmpleado);

                    if (ubicacion == null) {
                        redirigir(response, "Error: No se encontró la ubicación del empleado");
                        return;
                    }

                    if (ubicacion.idSede <= 0 || ubicacion.idArea <= 0 || ubicacion.idTurno <= 0) {
                        redirigir(response, "Error: El empleado debe tener sede, área y turno asignado antes de ser jefe");
                        return;
                    }

                    yaExisteAdminAreaMismaUbicacion = existeJefeMismaUbicacion(con, idRol, idEmpleado, ubicacion);
                }

                PreparedStatement ps = con.prepareStatement(
                        "UPDATE empleados SET id_rol=?, usuario_modifica=?, fecha_modificacion=NOW() WHERE id=?"
                );

                ps.setInt(1, idRol);
                ps.setString(2, admin);
                ps.setInt(3, idEmpleado);

                int filas = ps.executeUpdate();

                if (filas > 0) {

                    try {
                        PreparedStatement ps2 = con.prepareStatement(
                                "INSERT INTO bitacora (usuario, accion, descripcion, fecha) VALUES (?,?,?,NOW())"
                        );

                        String descripcion = "Se asignó el rol " + nombreRol
                                + " al empleado ID: " + idEmpleado
                                + " | Turno autorizado ID: " + idTurnoAdmin;

                        if (esAdminArea && yaExisteAdminAreaMismaUbicacion) {
                            descripcion += " | Advertencia: ya existía otro AdminÁrea activo para la misma sede, área y turno";
                        }

                        ps2.setString(1, admin);
                        ps2.setString(2, "CAMBIO ROL");
                        ps2.setString(3, descripcion);

                        ps2.executeUpdate();

                    } catch (Exception e) {
                        System.out.println("Error en bitácora al cambiar rol");
                        e.printStackTrace();
                    }

                    if (esAdminArea && yaExisteAdminAreaMismaUbicacion) {
                        redirigir(response, "Rol asignado correctamente. Advertencia: ya existía otro AdminÁrea en la misma sede, área y turno");
                    } else {
                        redirigir(response, "Rol asignado correctamente");
                    }

                } else {
                    redirigir(response, "Error: No se pudo asignar el rol");
                }

            } else if ("eliminar".equals(accion)) {

                String idEmpleadoStr = request.getParameter("idEmpleado");

                if (idEmpleadoStr == null || idEmpleadoStr.isEmpty()) {
                    redirigir(response, "Seleccione un usuario");
                    return;
                }

                int idEmpleado = Integer.parseInt(idEmpleadoStr);

                if (empleadoEsAdminRRHH(con, idEmpleado)) {
                    redirigir(response, "Error: El rol AdminRRHH solo se modifica manualmente desde MySQL/phpMyAdmin");
                    return;
                }

                if (!empleadoPerteneceATurno(con, idEmpleado, idTurnoAdmin)) {
                    redirigir(response, "Error: Solo puede eliminar roles a usuarios de su mismo turno");
                    return;
                }

                /*
                    CAMBIO IMPORTANTE:
                    Antes se colocaba id_rol=3 y el usuario seguía entrando como Empleado.
                    Ahora se coloca id_rol=NULL para dejarlo sin rol y sin acceso al sistema.
                */
                PreparedStatement ps = con.prepareStatement(
                        "UPDATE empleados SET id_rol=NULL, usuario_modifica=?, fecha_modificacion=NOW() WHERE id=?"
                );

                ps.setString(1, admin);
                ps.setInt(2, idEmpleado);

                int filas = ps.executeUpdate();

                if (filas > 0) {

                    try {
                        PreparedStatement ps2 = con.prepareStatement(
                                "INSERT INTO bitacora (usuario, accion, descripcion, fecha) VALUES (?,?,?,NOW())"
                        );

                        ps2.setString(1, admin);
                        ps2.setString(2, "ELIMINAR ROL");
                        ps2.setString(3, "Se eliminó el rol del empleado ID: " + idEmpleado
                                + " y quedó sin rol asignado, por lo tanto no puede ingresar al sistema"
                                + " | Turno autorizado ID: " + idTurnoAdmin);

                        ps2.executeUpdate();

                    } catch (Exception e) {
                        System.out.println("Error en bitácora al eliminar rol");
                        e.printStackTrace();
                    }

                    redirigir(response, "Rol eliminado correctamente. El usuario quedó sin acceso al sistema");

                } else {
                    redirigir(response, "Error: No se pudo eliminar el rol");
                }

            } else {
                redirigir(response, "Error: Acción no válida");
            }

        } catch (Exception e) {
            e.printStackTrace();
            redirigir(response, "Error en el sistema");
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

    private String obtenerNombreRol(Connection con, int idRol) throws SQLException {

        String sql = "SELECT nombre FROM roles WHERE id=?";

        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, idRol);

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            return rs.getString("nombre");
        }

        return null;
    }

    private UbicacionEmpleado obtenerUbicacionEmpleado(Connection con, int idEmpleado) throws SQLException {

        String sql = "SELECT id_sede, id_area, id_turno FROM empleados WHERE id=?";

        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, idEmpleado);

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            UbicacionEmpleado u = new UbicacionEmpleado();
            u.idSede = rs.getInt("id_sede");
            u.idArea = rs.getInt("id_area");
            u.idTurno = rs.getInt("id_turno");
            return u;
        }

        return null;
    }

    private boolean existeJefeMismaUbicacion(Connection con, int idRol, int idEmpleado, UbicacionEmpleado u) throws SQLException {

        String sql =
                "SELECT COUNT(*) AS total " +
                "FROM empleados " +
                "WHERE id_rol=? " +
                "AND id_sede=? " +
                "AND id_area=? " +
                "AND id_turno=? " +
                "AND id_estado=1 " +
                "AND id<>?";

        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, idRol);
        ps.setInt(2, u.idSede);
        ps.setInt(3, u.idArea);
        ps.setInt(4, u.idTurno);
        ps.setInt(5, idEmpleado);

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            return rs.getInt("total") > 0;
        }

        return false;
    }

    private boolean empleadoEsAdminRRHH(Connection con, int idEmpleado) throws SQLException {

        String sql = "SELECT id_rol FROM empleados WHERE id=?";

        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, idEmpleado);

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            int idRolActual = rs.getInt("id_rol");
            return idRolActual == 1;
        }

        return false;
    }

    private boolean empleadoPerteneceATurno(Connection con, int idEmpleado, int idTurnoAdmin) throws SQLException {

        String sql =
                "SELECT id FROM empleados " +
                "WHERE id = ? " +
                "AND id_turno = ?";

        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, idEmpleado);
        ps.setInt(2, idTurnoAdmin);

        ResultSet rs = ps.executeQuery();

        return rs.next();
    }

    private String normalizar(String texto) {

        if (texto == null) {
            return "";
        }

        String limpio = Normalizer.normalize(texto, Normalizer.Form.NFD);
        limpio = limpio.replaceAll("\\p{M}", "");
        limpio = limpio.toLowerCase();
        limpio = limpio.replace(" ", "");
        limpio = limpio.replace("_", "");
        limpio = limpio.replace("-", "");

        return limpio;
    }

    private void redirigir(HttpServletResponse response, String mensaje) throws IOException {
        response.sendRedirect("gestionRoles.jsp?msg=" + URLEncoder.encode(mensaje, "UTF-8"));
    }

    private static class UbicacionEmpleado {
        int idSede;
        int idArea;
        int idTurno;
    }
}