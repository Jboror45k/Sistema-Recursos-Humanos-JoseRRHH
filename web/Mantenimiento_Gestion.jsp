<%@page contentType="text/html" pageEncoding="UTF-8"%>

<%
    // Validación de sesión
    if(session.getAttribute("usuario") == null){
        response.sendRedirect("login.jsp");
    }
%>

<!DOCTYPE html>
<html lang="es">
<head>

<meta charset="UTF-8">
<title>Menú Principal - RRHH</title>

<style>

body{
    font-family: Arial, Helvetica, sans-serif;
    margin:0;
    height:100vh;
    background: linear-gradient(135deg, #0b1f3a, #1c3d5a);
    display:flex;
    flex-direction:column;
}

/* HEADER */

.header{
    color:white;
    text-align:center;
    padding:20px;
    font-size:24px;
    font-weight:bold;
    letter-spacing:1px;
}

/* LOGO */
.logo-header{
    display:block;
    margin:10px auto 0 auto;
    width:90px;
}

/* CONTENEDOR */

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

/* animación */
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

/* titulo */
.container h2{
    margin-bottom:25px;
}

/* botones */

button{
    width:100%;
    padding:14px;
    margin:12px 0;
    font-size:16px;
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

/* botón salir */

.salir{
    background: linear-gradient(to right, #ff7e5f, #e53935);
}

.salir:hover{
    box-shadow:0 0 12px rgba(255,87,87,0.5);
}

</style>

</head>

<body>

<%@ include file="header.jsp" %>

<div class="main-content">

<!-- HEADER -->
<div class="header">
    ADMINISTRACIÓN RRHH
    <img src="img/Logo.png" class="logo-header">
</div>

<!-- MENÚ -->
<div class="container">

<h2>Menú Principal</h2>

<button onclick="location.href='usuarios.jsp'">
Mantenimiento de Usuario
</button>

<!-- 🔥 AQUÍ ESTÁ LA CORRECCIÓN -->
<button onclick="location.href='gestionRoles.jsp'">
Gestión de Roles
</button>

<button class="salir" onclick="location.href='LoginServlet?accion=logout'">
Cerrar Sesión
</button>

</div>

</div>

</body>
</html>