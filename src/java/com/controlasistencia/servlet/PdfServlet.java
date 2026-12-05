package com.controlasistencia.servlet;

import com.controlasistencia.util.Conexion;
import java.io.IOException;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

@WebServlet("/PdfServlet")
public class PdfServlet extends HttpServlet {

protected void doGet(HttpServletRequest request, HttpServletResponse response)
throws ServletException, IOException {

String usuario = (String) request.getSession().getAttribute("usuario");

response.setContentType("application/pdf");
response.setHeader("Content-Disposition", "attachment; filename=Historial_" + usuario + ".pdf");

try {

    Document doc = new Document();
    PdfWriter.getInstance(doc, response.getOutputStream());
    doc.open();

    // 🔵 TITULO
    Font tituloFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD, BaseColor.BLUE);
    Paragraph titulo = new Paragraph("Historial de Marcaje - RRHH", tituloFont);
    titulo.setAlignment(Element.ALIGN_CENTER);
    doc.add(titulo);

    doc.add(new Paragraph(" "));

    // 🔹 SUBTITULO
    doc.add(new Paragraph("Usuario: " + usuario));
    doc.add(new Paragraph(" "));

    // 🔥 TABLA
    PdfPTable tabla = new PdfPTable(6);
    tabla.setWidthPercentage(100);

    String[] columnas = {"Usuario","Fecha","Entrada","Descanso 1","Descanso 2","Salida"};

    // 🎨 HEADER
    for(String col : columnas){
        PdfPCell cell = new PdfPCell(new Phrase(col));
        cell.setBackgroundColor(BaseColor.BLUE);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setPhrase(new Phrase(col, new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, BaseColor.WHITE)));
        tabla.addCell(cell);
    }

    Connection con = Conexion.conectar();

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
        tabla.addCell(usuario);
        tabla.addCell(rs.getString("fecha"));
        tabla.addCell(rs.getString("hora_entrada"));
        tabla.addCell(rs.getString("descanso1"));
        tabla.addCell(rs.getString("descanso2"));
        tabla.addCell(rs.getString("hora_salida"));
    }

    doc.add(tabla);

    doc.close();

} catch(Exception e){
    e.printStackTrace();
}

}
}