<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.*" %>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Historial de Marcaje</title>

<style>
body{
    font-family: Arial;
    background: linear-gradient(135deg, #0b1f3a, #1c3d5a);
    color: white;
    margin: 0;
}

/* CONTENEDOR CENTRAL */
.container{
    display:flex;
    flex-direction:column;
    align-items:center;
    margin-top:40px;
}

/* TABLA */
table{
    width: 80%;
    border-collapse: collapse;
    background: #2f455c;
    border-radius: 10px;
    overflow: hidden;
}

th{
    background: #00c6ff;
    color: black;
    padding: 12px;
}

td{
    padding: 10px;
    text-align: center;
    border-bottom: 1px solid #ccc;
}

/* BOTONES */
.botones{
    margin-top:20px;
}

.btn{
    display:block;
    width:250px;
    margin:10px auto;
    padding:12px;
    border-radius:10px;
    text-decoration:none;
    color:white;
    font-weight:bold;
    text-align:center;
}

.excel{ background:#27ae60; }
.pdf{ background:#e74c3c; }
.correo{ background:#8e44ad; }
.volver{ background:#34495e; }

/* ESTADOS */
.tarde{
    color:red;
    font-weight:bold;
}

.atiempo{
    color:#00ff99;
    font-weight:bold;
}

.mensaje{
    margin-top: 15px;
    padding: 10px;
    border-radius: 8px;
    background: rgba(255,255,255,0.08);
    color: #ffffff;
    font-weight: bold;
    text-align: center;
}
</style>

</head>

<body>

<%@ include file="header.jsp" %>

<div class="container">

<h2>📋 Historial de Marcaje</h2>

<%
    List<Map<String,String>> historial = (List<Map<String,String>>) request.getAttribute("historial");
    String mensaje = (String) request.getAttribute("mensaje");
%>

<% if (mensaje != null) { %>
    <div class="mensaje"><%= mensaje %></div>
<% } %>

<table>
<thead>
<tr>
    <th>Usuario</th>
    <th>Fecha</th>
    <th>Entrada</th>
    <th>Descanso 1</th>
    <th>Descanso 2</th>
    <th>Salida</th>
    <th>Estado Entrada</th>
</tr>
</thead>

<tbody>
<%
    if (historial != null && !historial.isEmpty()) {
        for (Map<String,String> fila : historial) {
            String estado = fila.get("estado_entrada");

            if (estado == null || estado.trim().isEmpty()) {
                estado = "A tiempo";
            }
%>
<tr>
    <td><%= fila.get("usuario") %></td>
    <td><%= fila.get("fecha") %></td>
    <td><%= fila.get("entrada") %></td>
    <td><%= fila.get("descanso1") %></td>
    <td><%= fila.get("descanso2") %></td>
    <td><%= fila.get("salida") %></td>
    <td>
        <% if ("Tarde".equalsIgnoreCase(estado)) { %>
            <span class="tarde">Tarde</span>
        <% } else { %>
            <span class="atiempo">A tiempo</span>
        <% } %>
    </td>
</tr>
<%
        }
    } else {
%>
<tr>
    <td colspan="7">No hay historial de marcaje para mostrar.</td>
</tr>
<%
    }
%>
</tbody>
</table>

<div class="botones">
    <a href="ExcelServlet" class="btn excel">📊 Descargar Excel</a>
    <a href="PdfServlet" class="btn pdf">📄 Descargar PDF</a>
    <a href="CorreoServlet" class="btn correo">📧 Enviar por correo</a>
    <a href="menuEmpleado.jsp" class="btn volver">⬅ Volver</a>
</div>

</div>

</body>
</html>