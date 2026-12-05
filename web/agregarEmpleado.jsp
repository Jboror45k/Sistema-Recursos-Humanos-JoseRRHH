<%@page contentType="text/html" pageEncoding="UTF-8"%>

<%
    if(session.getAttribute("usuario") == null){
        response.sendRedirect("login.jsp");
        return;
    }
%>

<!DOCTYPE html>
<html lang="es">
<head>

<meta charset="UTF-8">
<title>Agregar Empleado</title>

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
}

.logo-header{
    display:block;
    margin:10px auto 0 auto;
    width:90px;
}

.container{
    width:420px;
    margin:auto;
    padding:30px;
    border-radius:15px;
    background: rgba(255,255,255,0.12);
    box-shadow:0 8px 32px rgba(0,0,0,0.4);
    text-align:center;
    color:white;
}

input, select{
    width:100%;
    padding:10px;
    margin:8px 0;
    border:none;
    border-radius:8px;
    outline:none;
    box-sizing:border-box;
}

button{
    width:100%;
    padding:12px;
    margin-top:10px;
    border:none;
    border-radius:8px;
    cursor:pointer;
    font-size:15px;
    background: linear-gradient(to right, #00c6ff, #0072ff);
    color:white;
}

.regresar{
    background: linear-gradient(to right, #28a745, #1e7e34);
}

.error{
    margin-top:10px;
    color:#ffb3b3;
    font-weight:bold;
    background: rgba(255,0,0,0.15);
    padding:10px;
    border-radius:8px;
}

</style>

<script>
function soloNumeros(e){
    if(!/[0-9]/.test(e.key)){
        e.preventDefault();
        mostrarError("Solo números en DPI");
    }
}

function limpiarDpi(input){
    input.value = input.value.replace(/\D/g, "");

    if(input.value.length > 13){
        input.value = input.value.substring(0, 13);
    }

    limpiarError();
}

function soloLetras(e){
    if(!/[a-zA-ZáéíóúÁÉÍÓÚñÑ\s]/.test(e.key)){
        e.preventDefault();
        mostrarError("Solo letras en nombre");
    }
}

function mostrarError(msg){
    let div = document.getElementById("error");
    div.innerText = msg;
    div.style.display = "block";
}

function limpiarError(){
    document.getElementById("error").style.display = "none";
}

function validarFormulario(){
    let dpi = document.getElementById("dpi").value.trim();

    if(dpi.length === 0){
        mostrarError("Debe ingresar el DPI");
        return false;
    }

    if(!/^[0-9]+$/.test(dpi)){
        mostrarError("El DPI solo debe contener números");
        return false;
    }

    if(dpi.length < 13){
        mostrarError("DPI incompleto. Debe ingresar exactamente 13 dígitos");
        return false;
    }

    if(dpi.length > 13){
        mostrarError("El DPI no puede tener más de 13 dígitos");
        return false;
    }

    return true;
}

function cargarMensajes(){
    const params = new URLSearchParams(window.location.search);
    const error = params.get("error");

    if(error === "1"){
        mostrarError("Error al registrar");
    }else if(error === "2"){
        mostrarError("El usuario ya existe");
    }else if(error === "usuario"){
        mostrarError("El usuario ya está registrado");
    }else if(error === "dpi"){
        mostrarError("El DPI ya está registrado");
    }else if(error === "correo"){
        mostrarError("El correo ya está registrado");
    }else if(error === "sede"){
        mostrarError("Debe seleccionar una sede");
    }else if(error === "dpi_incompleto"){
        mostrarError("DPI incompleto. Debe ingresar exactamente 13 dígitos");
    }
}
</script>

</head>

<body onload="cargarMensajes()">

<%@ include file="header.jsp" %>

<div class="header">
    ADMINISTRACIÓN RRHH
    <img src="img/Logo.png" class="logo-header">
</div>

<div class="container">

<h3>Agregar Empleado</h3>

<form action="EmpleadoServlet" method="POST" onsubmit="return validarFormulario()">

<input type="text" 
       id="dpi"
       name="dpi" 
       placeholder="No. DPI (*)" 
       maxlength="13"
       minlength="13"
       pattern="[0-9]{13}"
       title="El DPI debe tener exactamente 13 dígitos"
       onkeypress="soloNumeros(event)"
       oninput="limpiarDpi(this)"
       onclick="limpiarError()" 
       required>

<input type="text" 
       name="nombre" 
       placeholder="Nombre (*)" 
       onkeypress="soloLetras(event)" 
       onclick="limpiarError()" 
       required>

<input type="text" 
       name="usuario" 
       placeholder="Usuario (*)" 
       onclick="limpiarError()" 
       required>

<input type="email" 
       name="correo" 
       placeholder="Correo" 
       onclick="limpiarError()">

<input type="password" 
       name="password" 
       placeholder="Contraseña" 
       onclick="limpiarError()" 
       required>

<select name="id_sede" required onclick="limpiarError()">
    <option value="">Seleccione Sede</option>
    <option value="1">1. Sede Centro Histórico</option>
    <option value="2">2. Sede Oakland</option>
    <option value="3">3. Sede Roosevelt</option>
    <option value="4">4. Sede Atanasio Tzul</option>
    <option value="5">5. Sede Bosques de San Nicolás</option>
</select>

<select name="id_area" required onclick="limpiarError()">
    <option value="">Seleccione Área</option>
    <option value="1">1. Contabilidad</option>
    <option value="2">2. IT</option>
    <option value="3">3. Marketing</option>
    <option value="4">4. Mantenimiento</option>
</select>

<select name="id_turno" required onclick="limpiarError()">
    <option value="">Seleccione Turno</option>
    <option value="1">1. Matutino</option>
    <option value="2">2. Vespertino</option>
    <option value="3">3. Nocturno</option>
</select>

<select name="id_estado" required onclick="limpiarError()">
    <option value="">Seleccione Estado</option>
    <option value="1">1. Activo</option>
    <option value="2">2. Inactivo</option>
</select>

<button type="submit">Registrar</button>

<button type="button" class="regresar" onclick="location.href='usuarios.jsp'">
Regresar
</button>

</form>

<div id="error" class="error" style="display:none;"></div>

</div>

</body>
</html>