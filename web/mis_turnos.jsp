<%@page contentType="text/html" pageEncoding="UTF-8"%>

<%
    if(session.getAttribute("usuario") == null){
        response.sendRedirect("login.jsp");
        return;
    }
%>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Mis Turnos</title>

<style>

body{
    font-family: Arial;
    background: linear-gradient(135deg, #0b1f3a, #1c3d5a);
    color:white;
    margin:0;
    display:flex;
    flex-direction:column;
    align-items:center;
    justify-content:center;
    height:100vh;
}

/* 🔥 HEADER */
.header{
    position:absolute;
    top:20px;
    right:30px;
    background:#2c3e50;
    padding:12px 25px;
    border-radius:25px;
    font-size:17px;
    font-weight:bold;
}

.header span{
    color:#00c6ff;
}

/* 🔥 CONTENEDOR */
.container{
    background:#2c3e50;
    padding:30px;
    border-radius:15px;
    width:600px;
    text-align:center;
    box-shadow:0 10px 25px rgba(0,0,0,0.4);
}

/* 🔥 TABLA */
table{
    width:100%;
    border-collapse:collapse;
    margin-top:20px;
}

th{
    background:#00c6ff;
    padding:12px;
}

td{
    padding:10px;
    background:#34495e;
}

/* 🔥 MENSAJE */
.mensaje{
    margin-top:20px;
    color:#2ecc71;
    font-weight:bold;
}

/* 🔥 BOTÓN */
button{
    margin-top:20px;
    padding:12px 25px;
    border:none;
    border-radius:10px;
    background:#3498db;
    color:white;
    cursor:pointer;
    font-weight:bold;
}

button:hover{
    transform:scale(1.05);
}

</style>

<script>
function actualizarHora(){
    const ahora = new Date();

    const fecha = ahora.toLocaleDateString('es-ES', {
        weekday: 'long',
        year: 'numeric',
        month: 'long',
        day: 'numeric'
    });

    const hora = ahora.toLocaleTimeString('es-ES', {
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit',
        hour12: true
    });

    document.getElementById("fechaHora").innerHTML =
        "<span>Fecha:</span> " + fecha +
        " | <span>Hora:</span> " + hora;
}

window.onload = function(){
    actualizarHora();
    setInterval(actualizarHora, 1000);
}
</script>

</head>

<body>

<div class="header" id="fechaHora"></div>

<div class="container">

<h2>📋 Mis Turnos</h2>

<table>
    <tr>
        <th>Turno</th>
        <th>Fecha Inicio</th>
        <th>Fecha Fin</th>
    </tr>

<%
    java.util.List lista = (java.util.List) request.getAttribute("turnos");

    if(lista != null && !lista.isEmpty()){
        for(Object obj : lista){
            Object[] fila = (Object[]) obj;
%>
    <tr>
        <td><%= fila[0] %></td>
        <td><%= fila[1] %></td>
        <td><%= fila[2] %></td>
    </tr>
<%
        }
    }
%>

</table>

<% if(request.getAttribute("mensaje") != null){ %>
    <div class="mensaje">
        <%= request.getAttribute("mensaje") %>
    </div>
<% } %>

<form action="menuEmpleado.jsp">
    <button>← Volver</button>
</form>

</div>

</body>
</html>