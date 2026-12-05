<%@page import="java.sql.*"%>
<%@page import="com.controlasistencia.util.Conexion"%>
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

<title>Gestiones del Empleado</title>

<style>

body{
    font-family: Arial, Helvetica, sans-serif;
    margin:0;
    min-height:100vh;
    background: linear-gradient(135deg, #0b1f3a, #1c3d5a);
    color:white;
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
    box-shadow:0 6px 18px rgba(0,0,0,0.25);
}

.header span{
    color:#00c6ff;
}

.contenedor-principal{
    min-height:100vh;
    display:flex;
    justify-content:center;
    align-items:center;
    padding:40px 20px;
    box-sizing:border-box;
}

.card{
    background:#2f455c;
    padding:30px;
    border-radius:15px;
    width:420px;
    text-align:center;
    color:white;
    box-shadow:0 0 25px rgba(0,0,0,0.4);
}

.logo{
    width:90px;
    margin-bottom:10px;
}

.titulo-sistema{
    font-size:18px;
    font-weight:bold;
    margin-bottom:20px;
    letter-spacing:1px;
}

h2{
    margin-bottom:20px;
}

.campo{
    text-align:left;
    margin-bottom:8px;
}

.campo label{
    display:block;
    margin-bottom:6px;
    font-weight:bold;
    color:#dce6f2;
    font-size:14px;
}

select,
input,
textarea{
    width:100%;
    padding:12px;
    margin:0 0 12px 0;
    border-radius:10px;
    border:none;
    outline:none;
    font-size:14px;
    box-sizing:border-box;
}

textarea{
    min-height:100px;
    resize:none;
    background:#cfd6dd;
    color:#6c757d;
    cursor:not-allowed;
}

textarea.activo{
    background:#ffffff !important;
    color:#000000 !important;
    cursor:text !important;
}

input[type="date"]{
    background:#ffffff;
    box-shadow: inset 0 0 8px rgba(0,0,0,0.2);
    cursor:pointer;
}

button{
    width:100%;
    padding:12px;
    border:none;
    border-radius:10px;
    background: linear-gradient(90deg, #00c6ff, #0072ff);
    color:white;
    font-weight:bold;
    cursor:pointer;
    transition:0.3s;
    margin-top:8px;
}

button:hover{
    transform:scale(1.05);
}

.regresar{
    display:block;
    width:100%;
    margin-top:10px;
    padding:12px;
    border-radius:10px;
    border:2px solid #00c6ff;
    color:#00c6ff;
    text-decoration:none;
    box-sizing:border-box;
    font-weight:bold;
    text-align:center;
}

.regresar:hover{
    background:#00c6ff;
    color:white;
}

.success{
    background:#2ecc71;
    padding:10px;
    border-radius:8px;
    margin-bottom:10px;
}

.error{
    background:#e74c3c;
    padding:10px;
    border-radius:8px;
    margin-bottom:10px;
}

.aviso{
    font-size:12px;
    color:#dce6f2;
    margin-top:-6px;
    margin-bottom:12px;
}

</style>

<script>

function actualizarHora(){

    const ahora = new Date();

    const fecha = ahora.toLocaleDateString('es-ES', {
        weekday:'long',
        year:'numeric',
        month:'long',
        day:'numeric'
    });

    const hora = ahora.toLocaleTimeString('es-ES', {
        hour:'2-digit',
        minute:'2-digit',
        second:'2-digit',
        hour12:true
    });

    document.getElementById("fechaHora").innerHTML =
        "<span>Fecha:</span> " + fecha +
        " | <span>Hora:</span> " + hora;
}

function controlarFormulario(){

    const tipo =
        document.getElementById("tipoGestion").value;

    const motivo =
        document.getElementById("motivo");

    if(
        tipo == "7" ||
        tipo == "8" ||
        tipo == "9" ||
        tipo == "10"
    ){

        motivo.disabled = false;
        motivo.readOnly = false;
        motivo.required = true;

        motivo.classList.add("activo");

        motivo.placeholder =
            "Ingrese el motivo de la solicitud";

    }else{

        motivo.disabled = true;
        motivo.readOnly = true;
        motivo.required = false;
        motivo.value = "";

        motivo.classList.remove("activo");

        motivo.placeholder =
            "Solo se habilita para Otros, Traslados o Ascenso";
    }
}

function validarFechas(){

    const inicio =
        document.getElementById("fecha_inicio").value;

    const fin =
        document.getElementById("fecha_fin").value;

    if(inicio !== "" && fin !== ""){

        if(fin < inicio){

            alert(
                "La fecha fin no puede ser menor que la fecha inicio"
            );

            document.getElementById(
                "fecha_fin"
            ).value = "";
        }
    }
}

window.onload = function(){

    actualizarHora();

    setInterval(actualizarHora, 1000);

    controlarFormulario();

    const hoy =
        new Date().toISOString().split('T')[0];

    document.getElementById(
        "fecha_inicio"
    ).min = hoy;

    document.getElementById(
        "fecha_fin"
    ).min = hoy;

    document.getElementById(
        "fecha_inicio"
    ).addEventListener(
        "change",
        validarFechas
    );

    document.getElementById(
        "fecha_fin"
    ).addEventListener(
        "change",
        validarFechas
    );
}

</script>

</head>

<body>

<div class="header" id="fechaHora"></div>

<div class="contenedor-principal">

<div class="card">

<img src="img/Logo.png"
     class="logo"
     alt="Logo">

<div class="titulo-sistema">
ADMINISTRACIÓN RRHH
</div>

<h2>
Gestiones del Empleado
</h2>

<%

String ok = request.getParameter("ok");
String error = request.getParameter("error");

if(ok != null){
%>

<div class="success">
✔ Gestión creada con éxito
</div>

<%
}

if(error != null){
%>

<div class="error">
❌ Ocurrió un error al guardar la gestión
</div>

<%
}
%>

<form action="GestionEmpleadoServlet"
      method="post">

<div class="campo">

<label for="tipoGestion">
Tipo de gestión
</label>

<select id="tipoGestion"
        name="tipoGestion"
        required
        onchange="controlarFormulario();">

<option value="">
Seleccione una gestión
</option>

<option value="1">Vacaciones</option>
<option value="2">Permiso personal</option>
<option value="3">IGSS</option>
<option value="4">Licencia</option>
<option value="5">Suspensión</option>
<option value="7">Otros</option>
<option value="8">Traslado de sede</option>
<option value="9">Traslado de área</option>
<option value="10">Solicitud de ascenso</option>

</select>

</div>

<div class="campo">

<label for="fecha_inicio">
Fecha de inicio
</label>

<input type="date"
       id="fecha_inicio"
       name="fecha_inicio"
       required>

</div>

<div class="campo">

<label for="fecha_fin">
Fecha de fin
</label>

<input type="date"
       id="fecha_fin"
       name="fecha_fin"
       required>

</div>

<div class="campo">

<label for="admin_asignado">
Admin Área encargado
</label>

<select id="admin_asignado"
        name="admin_asignado"
        required>

<option value="">
Seleccione un administrador
</option>

<%

Connection conAdmin = null;
PreparedStatement psAdmin = null;
ResultSet rsAdmin = null;

try{

    conAdmin = Conexion.conectar();

    psAdmin = conAdmin.prepareStatement(

        "SELECT e.id, e.nombre_completo " +
        "FROM empleados e " +
        "INNER JOIN roles r ON e.id_rol = r.id " +
        "WHERE REPLACE(LOWER(r.nombre),' ','') = 'adminarea' " +
        "AND e.id_estado = 1 " +
        "AND e.id_sede = (SELECT id_sede FROM empleados WHERE usuario = ?) " +
        "AND e.id_area = (SELECT id_area FROM empleados WHERE usuario = ?) " +
        "AND e.id_turno = (SELECT id_turno FROM empleados WHERE usuario = ?) " +
        "ORDER BY e.nombre_completo ASC"
    );

    String usuario =
        session.getAttribute("usuario").toString();

    psAdmin.setString(1, usuario);
    psAdmin.setString(2, usuario);
    psAdmin.setString(3, usuario);

    rsAdmin = psAdmin.executeQuery();

    while(rsAdmin.next()){
%>

<option value="<%=rsAdmin.getInt("id")%>">
<%=rsAdmin.getString("nombre_completo")%>
</option>

<%
    }

}catch(Exception e){
%>

<option value="">
Error al cargar administradores
</option>

<%
}finally{

    try{
        if(rsAdmin != null) rsAdmin.close();
    }catch(Exception e){}

    try{
        if(psAdmin != null) psAdmin.close();
    }catch(Exception e){}

    try{
        if(conAdmin != null) conAdmin.close();
    }catch(Exception e){}
}
%>

</select>

</div>

<div class="campo">

<label for="motivo">
Motivo de la solicitud
</label>

<textarea id="motivo"
          name="motivo"
          placeholder="Solo se habilita para Otros, Traslados o Ascenso"
          disabled></textarea>

<div class="aviso">

Para vacaciones, licencia,
suspensión, IGSS o permiso personal
no se escribe texto adicional.

Para traslados o ascenso
sí debe escribir una justificación.

</div>

</div>

<button type="submit">
Guardar
</button>

</form>

<a href="menuEmpleado.jsp"
   class="regresar">

Regresar

</a>

</div>

</div>

</body>
</html>