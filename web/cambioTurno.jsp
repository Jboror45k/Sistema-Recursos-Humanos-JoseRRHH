<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.sql.*"%>
<%@page import="com.controlasistencia.util.Conexion"%>

<%
    if(session.getAttribute("usuario") == null){
        response.sendRedirect("login.jsp");
        return;
    }

    Integer idEmpleadoSesion =
            (Integer) session.getAttribute("idEmpleado");
%>

<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<title>Cambios de Turno</title>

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

select, input, textarea{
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
    color:white;
    font-weight:bold;
    cursor:pointer;
    transition:0.3s;
    margin-top:8px;
    font-size:14px;
}

button:hover{
    transform:scale(1.05);
}

.btn-guardar{
    background: linear-gradient(90deg, #00c6ff, #0072ff);
}

.btn-limpiar{
    background:#f39c12;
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

<div class="contenedor-principal">

    <div class="card">

        <img src="img/Logo.png"
             class="logo"
             alt="Logo">

        <div class="titulo-sistema">

            ADMINISTRACIÓN RRHH

        </div>

        <h2>
            Cambios de Turno
        </h2>

        <%

            String ok =
                    request.getParameter("ok");

            String error =
                    request.getParameter("error");

            if(ok != null){
        %>

            <div class="success">

                ✔ Cambio de turno solicitado con éxito

            </div>

        <%
            }

            if("fechas".equals(error)){
        %>

            <div class="error">

                ❌ La fecha inicial no puede ser mayor que la fecha nueva

            </div>

        <%
            } else if("fechaPasada".equals(error)){
        %>

            <div class="error">

                ❌ No puede seleccionar fechas pasadas

            </div>

        <%
            } else if("mismoTurno".equals(error)){
        %>

            <div class="error">

                ❌ El nuevo turno debe ser diferente al turno actual

            </div>

        <%
            } else if("duplicado".equals(error)){
        %>

            <div class="error">

                ❌ Ya existe una solicitud igual para esa fecha y turno

            </div>

        <%
            } else if(error != null){
        %>

            <div class="error">

                ❌ Ocurrió un error al guardar la solicitud

            </div>

        <%
            }
        %>

        <form action="CambioTurnoEmpleadoServlet"
              method="post">

            <div class="campo">

                <label for="fecha_inicial">

                    Fecha del turno que tiene

                </label>

                <input type="date"
                       id="fecha_inicial"
                       name="fecha_inicial"
                       min="<%= java.time.LocalDate.now() %>"
                       required>

            </div>

            <div class="campo">

                <label for="turno_inicial">

                    Turno que tiene

                </label>

                <select id="turno_inicial"
                        name="turno_inicial"
                        required>

                    <option value="">
                        Seleccione turno inicial
                    </option>

                    <option value="1">
                        Matutino
                    </option>

                    <option value="2">
                        Vespertino
                    </option>

                    <option value="3">
                        Nocturno
                    </option>

                </select>

            </div>

            <div class="campo">

                <label for="fecha_nueva">

                    Fecha del cambio de turno

                </label>

                <input type="date"
                       id="fecha_nueva"
                       name="fecha_nueva"
                       min="<%= java.time.LocalDate.now() %>"
                       required>

            </div>

            <div class="campo">

                <label for="turno_nuevo">

                    Turno nuevo

                </label>

                <select id="turno_nuevo"
                        name="turno_nuevo"
                        required>

                    <option value="">
                        Seleccione turno nuevo
                    </option>

                    <option value="1">
                        Matutino
                    </option>

                    <option value="2">
                        Vespertino
                    </option>

                    <option value="3">
                        Nocturno
                    </option>

                </select>

            </div>

            <!-- ADMIN AREA -->

            <div class="campo">

                <label for="admin_asignado">

                    AdminÁrea asignado

                </label>

                <select id="admin_asignado"
                        name="admin_asignado"
                        required>

                    <option value="">
                        Seleccione AdminÁrea
                    </option>

                    <%

                        try(Connection con =
                                Conexion.conectar()){

                            String sql =
                                    "SELECT admin.id, admin.nombre_completo "
                                    + "FROM empleados emp "
                                    + "INNER JOIN empleados admin "
                                    + "ON emp.id_sede = admin.id_sede "
                                    + "AND emp.id_area = admin.id_area "
                                    + "AND emp.id_turno = admin.id_turno "
                                    + "WHERE emp.id = ? "
                                    + "AND admin.id_rol = 2 "
                                    + "AND admin.id_estado = 1";

                            PreparedStatement ps =
                                    con.prepareStatement(sql);

                            ps.setInt(1, idEmpleadoSesion);

                            ResultSet rs =
                                    ps.executeQuery();

                            while(rs.next()){
                    %>

                        <option value="<%= rs.getInt("id") %>">

                            <%= rs.getString("nombre_completo") %>

                        </option>

                    <%
                            }

                            rs.close();
                            ps.close();

                        } catch(Exception e){

                            e.printStackTrace();
                        }
                    %>

                </select>

            </div>

            <div class="campo">

                <label for="justificacion">

                    Justificación del cambio de turno

                </label>

                <textarea id="justificacion"
                          name="justificacion"
                          placeholder="Ingrese la justificación del cambio de turno"
                          required></textarea>

            </div>

            <button type="submit"
                    class="btn-guardar">

                Guardar

            </button>

            <button type="reset"
                    class="btn-limpiar">

                Limpiar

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