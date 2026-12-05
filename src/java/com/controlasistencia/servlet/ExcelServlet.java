package com.controlasistencia.servlet;

import com.controlasistencia.util.Conexion;
import java.io.IOException;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/ExcelServlet")
public class ExcelServlet extends HttpServlet {

protected void doGet(HttpServletRequest request, HttpServletResponse response)
throws ServletException, IOException {

String usuario = (String) request.getSession().getAttribute("usuario");

// 🔥 Validar sesión
if(usuario == null){
    response.sendRedirect("login.jsp");
    return;
}

response.setContentType("application/vnd.ms-excel");
response.setHeader("Content-Disposition", "attachment; filename=Historial_" + usuario + ".xls");

try {

    StringBuilder html = new StringBuilder();

    html.append("<html>");
    html.append("<head>");
    html.append("<meta charset='UTF-8'>");

    // 🎨 ESTILOS PRO
    html.append("<style>");
    html.append("table {border-collapse: collapse; width: 100%; font-family: Arial;}");
    html.append("th {background-color: #1c3d5a; color: white; padding: 10px;}");
    html.append("td {padding: 8px; text-align: center;}");
    html.append("tr:nth-child(even) {background-color: #f2f2f2;}");
    html.append("h2 {text-align: center; color: #1c3d5a;}");
    html.append("</style>");

    html.append("</head>");
    html.append("<body>");

    html.append("<h2>Historial de Marcaje - RRHH</h2>");

    html.append("<table border='1'>");
    html.append("<tr>");
    html.append("<th>Usuario</th>");
    html.append("<th>Fecha</th>");
    html.append("<th>Entrada</th>");
    html.append("<th>Descanso 1</th>");
    html.append("<th>Descanso 2</th>");
    html.append("<th>Salida</th>");
    html.append("</tr>");

    try(Connection con = Conexion.conectar()){

        int idEmpleado = 0;

        PreparedStatement psUser = con.prepareStatement(
            "SELECT id FROM empleados WHERE usuario=?"
        );
        psUser.setString(1, usuario);
        ResultSet rsUser = psUser.executeQuery();

        if(rsUser.next()){
            idEmpleado = rsUser.getInt("id");
        }

        PreparedStatement ps = con.prepareStatement(
            "SELECT * FROM marcaje WHERE id_empleado=? ORDER BY fecha DESC"
        );
        ps.setInt(1, idEmpleado);

        ResultSet rs = ps.executeQuery();

        while(rs.next()){
            html.append("<tr>");
            html.append("<td>").append(usuario).append("</td>");
            html.append("<td>").append(rs.getString("fecha")).append("</td>");
            html.append("<td>").append(rs.getString("hora_entrada")).append("</td>");
            html.append("<td>").append(rs.getString("descanso1")).append("</td>");
            html.append("<td>").append(rs.getString("descanso2")).append("</td>");
            html.append("<td>").append(rs.getString("hora_salida")).append("</td>");
            html.append("</tr>");
        }

    }

    html.append("</table>");
    html.append("</body>");
    html.append("</html>");

    response.getWriter().write(html.toString());

} catch(Exception e){
    e.printStackTrace();
    response.getWriter().println("Error al generar Excel");
}

}
}