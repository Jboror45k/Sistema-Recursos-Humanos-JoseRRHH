<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.*" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Asignación de Turnos</title>

<style>

body{
    font-family: Arial;
    margin:0;
    height:100vh;
    background: linear-gradient(135deg, #0b1f3a, #1c3d5a);
}

/* CONTENEDOR */
.container{
    display:flex;
    justify-content:center;
    align-items:center;
    height:100vh;
}

/* CARD */
.card{
    background:#2f455c;
    padding:30px;
    border-radius:15px;
    width:390px;
    text-align:center;
    color:white;
    box-shadow:0 0 25px rgba(0,0,0,0.4);
}

/* LOGO */
.logo{
    width:90px;
    margin-bottom:10px;
}

/* GRUPOS */
.form-group{
    text-align:left;
    margin-bottom:12px;
}

.form-group label{
    display:block;
    margin-bottom:6px;
    font-size:14px;
    font-weight:bold;
    color:#dce6f2;
}

/* INPUTS */
select,
input{
    width:100%;
    padding:12px;
    margin:0;
    border-radius:10px;
    border:none;
    outline:none;
    font-size:14px;
    box-sizing:border-box;
}

/* FECHA */
input[type="date"]{
    background:#ffffff;
    box-shadow: inset 0 0 8px rgba(0,0,0,0.2);
    cursor:pointer;
}

/* BOTÓN */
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

/* BOTÓN REGRESAR */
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
}

.regresar:hover{
    background:#00c6ff;
    color:white;
}

/* MENSAJES */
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

/* AVISO */
.aviso-turno{
    font-size:12px;
    color:#dce6f2;
    margin-top:6px;
    margin-bottom:8px;
}

</style>

</head>

<body>

<jsp:include page="header.jsp"/>

<div class="container">
<div class="card">

<img src="img/Logo.png" class="logo">

<h2>Asignar Turno</h2>

<%
String ok = request.getParameter("ok");

if(ok != null){
%>

<div class="success">
    ✔ Turno asignado con éxito
</div>

<%
}
%>

<%
String error = request.getParameter("error");

if("ocupado".equals(error)){
%>

<div class="error">
    ❌ El empleado ya tiene un turno asignado en esas fechas
</div>

<%
} else if("campos".equals(error)){
%>

<div class="error">
    ❌ Debe completar todos los campos
</div>

<%
} else if("fechas".equals(error)){
%>

<div class="error">
    ❌ La fecha inicio no puede ser mayor que la fecha fin
</div>

<%
} else if("fecha_pasada".equals(error)){
%>

<div class="error">
    ❌ No se pueden asignar fechas pasadas
</div>

<%
} else if("turno".equals(error)){
%>

<div class="error">
    ❌ Turno no válido
</div>

<%
} else if("permiso".equals(error)){
%>

<div class="error">
    ❌ No tiene permiso para asignar turno a este empleado
</div>

<%
} else if("formato".equals(error)){
%>

<div class="error">
    ❌ Formato inválido
</div>

<%
} else if("sistema".equals(error)){
%>

<div class="error">
    ❌ Error del sistema
</div>

<%
}
%>

<form action="AsignacionTurnoServlet" method="post">

<div class="form-group">

    <label>Empleado</label>

    <select name="empleado" required>

        <option value="">
            Seleccione empleado
        </option>

        <%
        List<Object[]> empleados =
                (List<Object[]>) request.getAttribute("empleados");

        if(empleados != null){

            for(Object[] e : empleados){
        %>

        <option value="<%= e[0] %>">
            <%= e[1] %>
        </option>

        <%
            }
        }
        %>

    </select>
</div>

<div class="form-group">

    <label>Turno</label>

    <select name="turno" required>

        <option value="">
            Seleccione turno
        </option>

        <%
        List<Object[]> turnos =
                (List<Object[]>) request.getAttribute("turnos");

        if(turnos != null){

            for(Object[] t : turnos){

                String textoTurno =
                        String.valueOf(t[1]);

                if(t.length >= 5){

                    textoTurno =
                            String.valueOf(t[1])
                            + " - "
                            + String.valueOf(t[2])
                            + " a "
                            + String.valueOf(t[3])
                            + " - "
                            + String.valueOf(t[4])
                            + " horas";
                }
        %>

        <option value="<%= t[0] %>">
            <%= textoTurno %>
        </option>

        <%
            }
        }
        %>

    </select>

    <div class="aviso-turno">
        Cada turno muestra su horario y duración correspondiente.
    </div>
</div>

<div class="form-group">

    <label>Fecha Inicio</label>

    <input
        type="date"
        name="fecha_inicio"
        min="<%= java.time.LocalDate.now() %>"
        required>

</div>

<div class="form-group">

    <label>Fecha Fin</label>

    <input
        type="date"
        name="fecha_fin"
        min="<%= java.time.LocalDate.now() %>"
        required>

</div>

<button type="submit">
    Guardar
</button>

</form>

<a href="menuAdminArea.jsp" class="regresar">
    Regresar
</a>

</div>
</div>

</body>
</html>