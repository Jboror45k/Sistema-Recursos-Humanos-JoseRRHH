<%@page contentType="text/html" pageEncoding="UTF-8"%>

<%
    if(session.getAttribute("usuario") == null){
        response.sendRedirect("login.jsp");
        return;
    }

    String ok = request.getParameter("ok");
    String correo = request.getParameter("correo");
%>

<!DOCTYPE html>
<html lang="es">
<head>

<meta charset="UTF-8">
<title>Mantenimiento de Usuarios</title>

<style>

body{
    font-family: Arial, Helvetica, sans-serif;
    margin:0;
    height:100vh;
    background: linear-gradient(135deg, #0b1f3a, #1c3d5a);
    display:flex;
    flex-direction:column;
}

.header{
    color:white;
    text-align:center;
    padding:20px;
    font-size:24px;
    font-weight:bold;
    letter-spacing:1px;
}

.logo-header{
    display:block;
    margin:10px auto 0 auto;
    width:90px;
}

.container{
    width:380px;
    margin:auto;
    padding:35px;
    border-radius:15px;
    background: rgba(255,255,255,0.12);
    box-shadow:0 8px 32px rgba(0,0,0,0.4);
    text-align:center;
    color:white;
    animation:fadeIn 0.8s ease-in-out;
}

@keyframes fadeIn{
    from{
        opacity:0;
        transform:translateY(20px);
    }
    to{
        opacity:1;
        transform:translateY(0);
    }
}

.container h3{
    margin-bottom:25px;
    font-size:20px;
}

button{
    width:100%;
    padding:12px;
    margin:12px 0;
    font-size:15px;
    border:none;
    border-radius:10px;
    cursor:pointer;
    background: linear-gradient(to right, #00c6ff, #0072ff);
    color:white;
    transition:0.3s;
}

button:hover{
    transform:scale(1.04);
    box-shadow:0 0 12px rgba(0,198,255,0.5);
}

.regresar{
    background: linear-gradient(to right, #28a745, #1e7e34);
}

.regresar:hover{
    box-shadow:0 0 12px rgba(40,167,69,0.5);
}

.mensaje-ok{
    background: rgba(40,167,69,0.2);
    color:#a8ffb0;
    padding:10px;
    border-radius:8px;
    margin-bottom:10px;
    font-weight:bold;
}

.mensaje-correo{
    background: rgba(0,123,255,0.2);
    color:#9fd3ff;
    padding:10px;
    border-radius:8px;
    margin-bottom:10px;
    font-weight:bold;
}

.mensaje-error{
    background: rgba(255,0,0,0.2);
    color:#ffaaaa;
    padding:10px;
    border-radius:8px;
    margin-bottom:15px;
    font-weight:bold;
}

</style>

</head>

<body>

<%@ include file="header.jsp" %>

<div class="main-content">

<div class="header">
    ADMINISTRACIÓN RRHH
    <img src="img/Logo.png" class="logo-header">
</div>

<div class="container">

<%
if("1".equals(ok)){
%>
    <div class="mensaje-ok">
        ✔ Usuario registrado correctamente
    </div>
<%
}

if("1".equals(correo)){
%>
    <div class="mensaje-correo">
        📧 Correo enviado correctamente
    </div>
<%
}else if("0".equals(correo)){
%>
    <div class="mensaje-error">
        ❌ Error al enviar correo
    </div>
<%
}
%>

<h3>Mantenimiento de Usuarios</h3>

<button onclick="location.href='agregarEmpleado.jsp'">
Agregar Empleado
</button>

<!-- CORREGIDO:
     Antes entraba directo a consultarUsuario.jsp.
     Ahora pasa por el servlet para aplicar el filtro por turno del AdminRRHH.
-->
<button onclick="location.href='ConsultarUsuarioServlet'">
Consultar Usuario
</button>

<button onclick="location.href='SolicitudServlet?tipo=rrhh'">
Solicitudes
</button>

<button class="regresar" onclick="location.href='Mantenimiento_Gestion.jsp'">
Regresar
</button>

</div>

</div>

</body>
</html>