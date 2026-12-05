package com.controlasistencia.servlet;

import com.controlasistencia.util.Correo;
import com.controlasistencia.util.Conexion;
import java.io.IOException;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/InactivarUsuarioServlet")
public class InactivarUsuarioServlet extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
    throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/plain");

        String dpi = request.getParameter("dpi");
        String estado = request.getParameter("estado");
        String motivo = request.getParameter("motivo");

        try(Connection con = Conexion.conectar()){

            String usuario = "";
            String correo = "";
            String nombre = "";
            String estadoAnterior = "";
            int idEmpleado = 0;

            // 🔍 OBTENER DATOS DEL USUARIO
            PreparedStatement ps0 = con.prepareStatement(
                "SELECT e.id, e.usuario, e.correo, e.nombre_completo, es.nombre AS estado " +
                "FROM empleados e " +
                "JOIN estados es ON e.id_estado = es.id " +
                "WHERE e.dpi=?"
            );
            ps0.setString(1, dpi);
            ResultSet rs = ps0.executeQuery();

            if(rs.next()){
                idEmpleado = rs.getInt("id");
                usuario = rs.getString("usuario");
                correo = rs.getString("correo");
                nombre = rs.getString("nombre_completo");
                estadoAnterior = rs.getString("estado");
            }

            // VALIDACIÓN
            if(estadoAnterior.equalsIgnoreCase(estado)){
                response.getWriter().write("SIN_CAMBIOS");
                return;
            }

            // 🔥 ACTUALIZAR ESTADO
            PreparedStatement ps;

            if("Inactivo".equalsIgnoreCase(estado)){
                ps = con.prepareStatement("UPDATE empleados SET id_estado=2 WHERE dpi=?");
            } else {
                ps = con.prepareStatement("UPDATE empleados SET id_estado=1 WHERE dpi=?");
            }

            ps.setString(1, dpi);
            int filas = ps.executeUpdate();

            if(filas == 0){
                response.getWriter().write("ERROR");
                return;
            }

            // 🔥 BITÁCORA CON VALORES
            PreparedStatement psBit = con.prepareStatement(
                "INSERT INTO bitacora(id_empleado, accion, descripcion, fecha, valor_anterior, valor_nuevo) VALUES (?,?,?,?,?,?)"
            );

            psBit.setInt(1, idEmpleado);
            psBit.setString(2, "CAMBIO ESTADO");
            psBit.setString(3, "Usuario " + usuario + " cambió estado");
            psBit.setTimestamp(4, new Timestamp(System.currentTimeMillis()));
            psBit.setString(5, estadoAnterior);
            psBit.setString(6, estado);

            psBit.executeUpdate();

            // 🔥 CORREO PROFESIONAL
            if(correo != null && !correo.isEmpty()){

                String asunto = estado.equals("Inactivo") ?
                        "Usuario Inactivado" : "Usuario Activado";

                String html =
                "<html>"
                + "<body style='margin:0;font-family:Arial;background:#f4f6f8;'>"

                + "<div style='max-width:600px;margin:auto;background:white;border-radius:12px;overflow:hidden;'>"

                + "<div style='background:#1c3d5a;color:white;text-align:center;padding:25px;'>"
                + "<img src='https://i.imgur.com/9p0YJWl.png' width='70'><br>"
                + "<h2>Administración RRHH</h2>"
                + "</div>"

                + "<div style='padding:25px;color:#333;'>"

                + "<p style='font-size:16px;'>Estimado/a <b>" + nombre + "</b>,</p>"

                + "<p>Reciba un cordial saludo de parte del <b>Departamento de Recursos Humanos</b>.</p>"

                + "<p>Por medio del presente mensaje, le informamos que su usuario ha sido <b>"
                + (estado.equals("Inactivo") ? "inactivado" : "reactivado")
                + "</b> correctamente.</p>"

                + "<p>Este cambio forma parte de los procesos administrativos internos para el control de accesos.</p>"

                + (estado.equals("Inactivo") ?
                "<p><b>Motivo:</b> " + motivo + "</p>" : "")

                + "<p>Si necesita información adicional, comuníquese con administración.</p>"

                + "<p style='margin-top:20px;'>Atentamente,<br><b>Departamento de Recursos Humanos</b></p>"

                + "</div>"
                + "</div>"
                + "</body>"
                + "</html>";

                Correo.enviar(correo, asunto, html);
            }

            response.getWriter().write("OK");

        }catch(Exception e){
            e.printStackTrace();
            response.getWriter().write("ERROR");
        }
    }
}