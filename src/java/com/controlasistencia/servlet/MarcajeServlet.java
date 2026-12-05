package com.controlasistencia.servlet;

import com.controlasistencia.util.Conexion;
import java.io.IOException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Time;
import java.text.SimpleDateFormat;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/MarcajeServlet")
public class MarcajeServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String accion = request.getParameter("accion");

        if (accion == null) {
            enviar(request, response, "❌ Acción no recibida");
            return;
        }

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("usuario") == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        int idEmpleado = (int) session.getAttribute("idEmpleado");
        String usuario = (String) session.getAttribute("usuario");

        try (Connection con = Conexion.conectar()) {

            PreparedStatement psFecha = con.prepareStatement("SELECT CURDATE(), CURTIME()");
            ResultSet rsFecha = psFecha.executeQuery();

            Date fecha = null;
            Time hora = null;

            if (rsFecha.next()) {
                fecha = rsFecha.getDate(1);
                hora = rsFecha.getTime(2);
            }

            Registro r = obtenerRegistro(con, idEmpleado, fecha);

            boolean existe = r.existe;
            Time d1 = r.descanso1;
            Time d2 = r.descanso2;
            Time salida = r.salida;

            // ==========================
            // ENTRADA
            // ==========================
            if ("entrada".equalsIgnoreCase(accion)) {

                if (existe) {
                    enviar(request, response, "⚠ Ya marcaste la entrada hoy.");
                    return;
                }

                HorarioTurno horario = obtenerHorarioTurno(con, idEmpleado);

                if (horario.horaInicio == null) {
                    horario.horaInicio = Time.valueOf("08:00:00");
                    horario.nombreTurno = "Matutino";
                }

                String estado = hora.after(horario.horaInicio) ? "Tarde" : "A tiempo";

                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO marcaje (id_empleado, fecha, hora_entrada, estado_entrada) VALUES (?, ?, ?, ?)"
                );

                ps.setInt(1, idEmpleado);
                ps.setDate(2, fecha);
                ps.setTime(3, hora);
                ps.setString(4, estado);
                ps.executeUpdate();

                insertarBitacora(con, usuario,
                        "Entrada " + estado + " | Turno: " + horario.nombreTurno
                        + " | Hora esperada: " + formatearHora(horario.horaInicio)
                        + " | Hora marcada: " + formatearHora(hora),
                        idEmpleado);

                if ("Tarde".equals(estado)) {
                    enviar(request, response,
                            "⚠ Marcaje de entrada realizado: entrada tarde. "
                            + "Turno: " + horario.nombreTurno
                            + " | Hora esperada: " + formatearHora(horario.horaInicio)
                            + " | Hora marcada: " + formatearHora(hora));
                } else {
                    enviar(request, response,
                            "✅ Marcaje de entrada realizado con éxito. "
                            + "Turno: " + horario.nombreTurno
                            + " | Hora esperada: " + formatearHora(horario.horaInicio)
                            + " | Hora marcada: " + formatearHora(hora));
                }
                return;
            }

            // ==========================
            // DESCANSO 1
            // ==========================
            if ("descanso1".equalsIgnoreCase(accion)) {

                if (!existe) {
                    enviar(request, response, "❌ Debe marcar la entrada antes de registrar el 1er descanso.");
                    return;
                }

                if (d1 != null) {
                    enviar(request, response, "⚠ Ya registraste el 1er descanso.");
                    return;
                }

                PreparedStatement ps = con.prepareStatement(
                        "UPDATE marcaje SET descanso1=? WHERE id_empleado=? AND fecha=?"
                );

                ps.setTime(1, hora);
                ps.setInt(2, idEmpleado);
                ps.setDate(3, fecha);
                ps.executeUpdate();

                insertarBitacora(con, usuario, "Descanso 1", idEmpleado);

                enviar(request, response, "✅ Marcaje del descanso 1 realizado con éxito.");
                return;
            }

            // ==========================
            // DESCANSO 2
            // ==========================
            if ("descanso2".equalsIgnoreCase(accion)) {

                if (!existe) {
                    enviar(request, response, "❌ Debe marcar la entrada antes de registrar el 2do descanso.");
                    return;
                }

                if (d1 == null) {
                    enviar(request, response, "❌ Debe marcar el 1er descanso antes de registrar el 2do descanso.");
                    return;
                }

                if (d2 != null) {
                    enviar(request, response, "⚠ Ya registraste el 2do descanso.");
                    return;
                }

                PreparedStatement ps = con.prepareStatement(
                        "UPDATE marcaje SET descanso2=? WHERE id_empleado=? AND fecha=?"
                );

                ps.setTime(1, hora);
                ps.setInt(2, idEmpleado);
                ps.setDate(3, fecha);
                ps.executeUpdate();

                insertarBitacora(con, usuario, "Descanso 2", idEmpleado);

                enviar(request, response, "✅ Marcaje del descanso 2 realizado con éxito.");
                return;
            }

            // ==========================
            // SALIDA
            // ==========================
            if ("salida".equalsIgnoreCase(accion)) {

                if (!existe) {
                    enviar(request, response, "❌ Debe marcar la entrada antes de registrar la salida.");
                    return;
                }

                if (d1 == null) {
                    enviar(request, response, "❌ Debe marcar el 1er descanso antes de registrar la salida.");
                    return;
                }

                if (d2 == null) {
                    enviar(request, response, "❌ Debe marcar el 2do descanso antes de registrar la salida.");
                    return;
                }

                if (salida != null) {
                    enviar(request, response, "⚠ Ya registraste la salida.");
                    return;
                }

                PreparedStatement ps = con.prepareStatement(
                        "UPDATE marcaje SET hora_salida=? WHERE id_empleado=? AND fecha=?"
                );

                ps.setTime(1, hora);
                ps.setInt(2, idEmpleado);
                ps.setDate(3, fecha);
                ps.executeUpdate();

                insertarBitacora(con, usuario, "Salida", idEmpleado);

                enviar(request, response, "✅ Marcaje de salida realizado con éxito.");
                return;
            }

            enviar(request, response, "❌ Acción no válida.");

        } catch (Exception e) {
            e.printStackTrace();
            enviar(request, response, "❌ ERROR: " + e.getMessage());
        }
    }

    private static class Registro {
        boolean existe;
        Time descanso1;
        Time descanso2;
        Time salida;
    }

    private static class HorarioTurno {
        String nombreTurno;
        Time horaInicio;
        Time horaFin;
        int duracionHoras;
    }

    private Registro obtenerRegistro(Connection con, int idEmpleado, Date fecha) throws Exception {

        Registro r = new Registro();

        PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM marcaje WHERE id_empleado=? AND fecha=?"
        );

        ps.setInt(1, idEmpleado);
        ps.setDate(2, fecha);

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            r.existe = true;
            r.descanso1 = rs.getTime("descanso1");
            r.descanso2 = rs.getTime("descanso2");
            r.salida = rs.getTime("hora_salida");
        }

        return r;
    }

    private HorarioTurno obtenerHorarioTurno(Connection con, int idEmpleado) throws Exception {

        HorarioTurno h = new HorarioTurno();

        String sql =
                "SELECT t.nombre, t.hora_inicio, t.hora_fin, t.duracion_horas " +
                "FROM empleados e " +
                "INNER JOIN turnos t ON e.id_turno = t.id " +
                "WHERE e.id = ?";

        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, idEmpleado);

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            h.nombreTurno = rs.getString("nombre");
            h.horaInicio = rs.getTime("hora_inicio");
            h.horaFin = rs.getTime("hora_fin");
            h.duracionHoras = rs.getInt("duracion_horas");
        }

        return h;
    }

    private String formatearHora(Time hora) {

        if (hora == null) {
            return "No definida";
        }

        SimpleDateFormat formato = new SimpleDateFormat("hh:mm a");
        return formato.format(hora);
    }

    private void enviar(HttpServletRequest request, HttpServletResponse response, String mensaje)
            throws ServletException, IOException {

        request.setAttribute("mensaje", mensaje);
        request.getRequestDispatcher("marcaje.jsp").forward(request, response);
    }

    private void insertarBitacora(Connection con, String usuario, String accion, int idEmpleado) throws Exception {

        PreparedStatement ps = con.prepareStatement(
                "INSERT INTO bitacora (id_empleado, accion, descripcion, fecha, valor_anterior, valor_nuevo, id_usuario) VALUES (?, ?, ?, NOW(), ?, ?, ?)"
        );

        ps.setInt(1, idEmpleado);
        ps.setString(2, "MARCAJE");
        ps.setString(3, "Usuario " + usuario + " realizó: " + accion);
        ps.setString(4, "-");
        ps.setString(5, accion);
        ps.setInt(6, idEmpleado);

        ps.executeUpdate();
    }
}