<%@page contentType="text/html" pageEncoding="UTF-8"%>

<%
    response.setHeader(
        "Cache-Control",
        "no-cache, no-store, must-revalidate"
    );

    response.setHeader(
        "Pragma",
        "no-cache"
    );

    response.setDateHeader(
        "Expires",
        0
    );
%>

<!DOCTYPE html>
<html lang="es">

<head>

<meta charset="UTF-8">

<meta name="viewport"
      content="width=device-width, initial-scale=1.0">

<title>
    Login - Administración RRHH
</title>

<style>

body{
    font-family: Arial, Helvetica, sans-serif;
    margin:0;
    min-height:100vh;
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
}

/* LOGO */

.logo-header{
    display:block;
    margin:10px auto;
    width:90px;
}

/* CONTENEDOR */

.container{
    width:360px;
    max-width:90%;
    margin:auto;
    padding:35px;
    border-radius:15px;
    background: rgba(255,255,255,0.12);
    box-shadow:0 8px 32px rgba(0,0,0,0.4);
    text-align:center;
    color:white;
}

/* INPUTS */

.input-group{
    margin-bottom:20px;
}

.input-group input{
    width:100%;
    padding:12px;
    border:none;
    border-radius:8px;
    outline:none;
    font-size:14px;
    box-sizing:border-box;
}

/* PASSWORD */

.password-wrapper{
    position:relative;
}

.password-wrapper input{
    padding-right:45px;
}

.toggle-password{
    position:absolute;
    right:12px;
    top:50%;
    transform:translateY(-50%);
    background:none;
    border:none;
    cursor:pointer;
    font-size:18px;
    color:#333;
    width:auto;
    padding:0;
}

/* BOTÓN */

button[type="submit"]{
    width:100%;
    padding:12px;
    background: linear-gradient(to right, #00c6ff, #0072ff);
    color:white;
    border:none;
    border-radius:8px;
    font-size:16px;
    cursor:pointer;
    transition:0.3s;
}

button[type="submit"]:hover{
    transform:scale(1.05);
}

/* MENSAJES */

.mensaje{
    margin-top:15px;
    padding:12px;
    border-radius:8px;
    font-weight:bold;
    text-align:center;
    background: rgba(255,255,255,0.15);
    color:#ffd166;
    line-height:1.5;
}

/* RESPONSIVE */

@media(max-width:480px){

    .container{
        width:90%;
        padding:25px;
    }

    .header{
        font-size:20px;
    }
}

</style>

<script>

function togglePassword(){

    var input =
        document.getElementById("password");

    var icono =
        document.getElementById("iconoPassword");

    if(input.type === "password"){

        input.type = "text";
        icono.innerHTML = "🙈";

    }else{

        input.type = "password";
        icono.innerHTML = "👁";
    }
}

</script>

</head>

<body>

<%@ include file="header.jsp" %>

<div class="header">

    ADMINISTRACIÓN RRHH

    <img src="img/Logo.png"
         class="logo-header">

</div>

<div class="container">

    <h2>
        Bienvenido
    </h2>

    <form action="LoginServlet"
          method="POST"
          autocomplete="off">

        <div class="input-group">

            <input type="text"
                   name="usuario"
                   placeholder="👤 Usuario"
                   maxlength="50"
                   required>

        </div>

        <div class="input-group password-wrapper">

            <input type="password"
                   id="password"
                   name="password"
                   placeholder="🔒 Contraseña"
                   maxlength="50"
                   required>

            <button type="button"
                    class="toggle-password"
                    onclick="togglePassword()">

                <span id="iconoPassword">
                    👁
                </span>

            </button>

        </div>

        <button type="submit">

            Ingresar

        </button>

    </form>

    <%

        String mensaje =
            (String)
            request.getAttribute("mensaje");

        if(mensaje != null
                && !mensaje.trim().isEmpty()){
    %>

        <div class="mensaje">

            <%= mensaje %>

        </div>

    <%
        }
    %>

</div>

</body>
</html>