package com.controlasistencia.servlet;

import com.controlasistencia.util.Correo;
import com.controlasistencia.util.Conexion;
import java.io.IOException;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/CorreoServlet")
public class CorreoServlet extends HttpServlet {

protected void doGet(HttpServletRequest request, HttpServletResponse response)
throws ServletException, IOException {

String usuario = (String) request.getSession().getAttribute("usuario");

try(Connection con = Conexion.conectar()){

    // 🔥 OBTENER DATOS DEL EMPLEADO
    String correo = "";
    String nombre = "";
    int idEmpleado = 0;

    PreparedStatement psUser = con.prepareStatement(
        "SELECT id, correo, nombre_completo FROM empleados WHERE usuario=?"
    );
    psUser.setString(1, usuario);
    ResultSet rsUser = psUser.executeQuery();

    if(rsUser.next()){
        idEmpleado = rsUser.getInt("id");
        correo = rsUser.getString("correo");
        nombre = rsUser.getString("nombre_completo");
    }

    // 🔥 OBTENER MARCAJE DEL DÍA
    String fecha = "";
    String entrada="-", d1="-", d2="-", salida="-";

    PreparedStatement ps = con.prepareStatement(
        "SELECT * FROM marcaje WHERE id_empleado=? ORDER BY fecha DESC LIMIT 1"
    );
    ps.setInt(1, idEmpleado);
    ResultSet rs = ps.executeQuery();

    if(rs.next()){
        fecha = rs.getString("fecha");
        entrada = rs.getString("hora_entrada");
        d1 = rs.getString("descanso1");
        d2 = rs.getString("descanso2");
        salida = rs.getString("hora_salida");
    }

    // 🔥 HTML PROFESIONAL
    String html =
    "<div style='font-family:Arial;'>"

    + "<p style='font-size:16px;'>Estimado/a <b>" + nombre + "</b>,</p>"

    + "<p>"
    + "Reciba un cordial saludo por parte del <b>Departamento de Recursos Humanos</b>."
    + "</p>"

    + "<p>"
    + "A continuación, se detalla su registro de marcaje correspondiente al día <b>" + fecha + "</b>:"
    + "</p>"

    + "<table style='width:100%;border-collapse:collapse;margin-top:15px;'>"

    + "<tr style='background:#1c3d5a;color:white;'>"
    + "<th style='padding:10px;'>Fecha</th>"
    + "<th>Entrada</th>"
    + "<th>Descanso 1</th>"
    + "<th>Descanso 2</th>"
    + "<th>Salida</th>"
    + "</tr>"

    + "<tr style='text-align:center;background:#ecf0f1;'>"
    + "<td style='padding:10px;'>" + fecha + "</td>"
    + "<td>" + entrada + "</td>"
    + "<td>" + d1 + "</td>"
    + "<td>" + d2 + "</td>"
    + "<td>" + salida + "</td>"
    + "</tr>"

    + "</table>"

    + "<p style='margin-top:20px;'>"
    + "Este registro forma parte del control interno de asistencia y cumplimiento de jornada laboral."
    + "</p>"

    + "<p>"
    + "Si identifica alguna inconsistencia, le recomendamos comunicarse con el área de Recursos Humanos."
    + "</p>"

    + "<br>"

    + "<p>Atentamente,<br>"
    + "<b>Departamento de Recursos Humanos</b><br>"
    + "Sistema de Gestión RRHH</p>"

    + "</div>";

    Correo.enviar(correo, "📊 Historial de Marcaje", html);

    response.sendRedirect("HistorialServlet?ok=1");

}catch(Exception e){
    e.printStackTrace();
}

}
}