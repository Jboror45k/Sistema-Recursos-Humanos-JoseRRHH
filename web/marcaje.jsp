<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ page session="true" %>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Marcaje de Empleado</title>

<style>
body{
    font-family: Arial;
    background: linear-gradient(135deg, #0b1f3a, #1c3d5a);
    color:white;
    display:flex;
    flex-direction:column;
    align-items:center;
    justify-content:center;
    height:100vh;
    margin:0;
}

.header{
    position:absolute;
    top:20px;
    right:30px;
    background:#2c3e50;
    padding:12px 25px;
    border-radius:25px;
    font-size:17px;
    font-weight:bold;
    color:#ecf0f1;
}

.header span{
    color:#00c6ff;
}

.logo img{
    width:80px;
}

.container{
    background:#2c3e50;
    padding:30px;
    border-radius:15px;
    width:350px;
    text-align:center;
    box-shadow:0 10px 25px rgba(0,0,0,0.3);
}

.bienvenida-box{
    background: linear-gradient(135deg, #34495e, #2c3e50);
    border-radius:12px;
    padding:15px;
    margin:15px 0;
}

.bienvenida-titulo{
    font-size:14px;
    color:#00c6ff;
}

.bienvenida-nombre{
    font-size:18px;
    font-weight:bold;
}

button{
    width:100%;
    padding:12px;
    margin:8px 0;
    border:none;
    border-radius:8px;
    font-size:15px;
    cursor:pointer;
    color:white;
}

.entrada{ background:#00c6ff; }
.descanso1{ background:#f39c12; }
.descanso2{ background:#e67e22; }
.salida{ background:#e74c3c; }
.historial{ background:linear-gradient(135deg,#3498db,#2980b9); }
.regresar{ background:#95a5a6; }

.mensaje{
    margin-top:15px;
    padding:12px;
    border-radius:8px;
    background:rgba(255,255,255,0.08);
    color:#ffffff;
    font-weight:bold;
    text-align:center;
    min-height:20px;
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

<div class="logo">
    <img src="img/Logo.png">
</div>

<h2>Marcaje</h2>

<div class="bienvenida-box">
    <div class="bienvenida-titulo">👤 Bienvenido</div>
    <div class="bienvenida-nombre">
        <%= session.getAttribute("nombreCompleto") != null 
            ? session.getAttribute("nombreCompleto") 
            : session.getAttribute("usuario") %>
    </div>
</div>

<form action="MarcajeServlet" method="post">

    <button type="submit" class="entrada" name="accion" value="entrada">
        Marcar Entrada
    </button>

    <button type="submit" class="descanso1" name="accion" value="descanso1">
        Descanso 1
    </button>

    <button type="submit" class="descanso2" name="accion" value="descanso2">
        Descanso 2
    </button>

    <button type="submit" class="salida" name="accion" value="salida">
        Marcar Salida
    </button>

</form>

<form action="HistorialServlet" method="get">
    <button type="submit" class="historial">
        📋 Ver Historial de Marcaje
    </button>
</form>

<form action="menuEmpleado.jsp" method="get">
    <button type="submit" class="regresar">
        ⬅ Regresar
    </button>
</form>

<div class="mensaje">
    <%= request.getAttribute("mensaje") != null ? request.getAttribute("mensaje") : "" %>
</div>

</div>

</body>
</html>