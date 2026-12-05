<%@page import="java.util.List"%>
<%@page import="com.controlasistencia.modelo.Solicitud"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>

<%
    if(session.getAttribute("usuario") == null){
        response.sendRedirect("login.jsp");
        return;
    }

    int idTurnoAdminRRHH = 0;

    try{

        Object turnoSesion =
                session.getAttribute("idTurno");

        if(turnoSesion != null){

            idTurnoAdminRRHH =
                    Integer.parseInt(
                            turnoSesion.toString()
                    );
        }

    }catch(Exception e){

        idTurnoAdminRRHH = 0;
    }
%>

<!DOCTYPE html>
<html lang="es">

<head>

<meta charset="UTF-8">
<title>Solicitudes RRHH</title>

<style>

body{
    font-family: Arial, Helvetica, sans-serif;
    margin:0;
    min-height:100vh;
    background: linear-gradient(135deg, #0b1f3a, #1c3d5a);
    display:flex;
    flex-direction:column;
    color:white;
}

/* HEADER */

.header{
    color:white;
    text-align:center;
    padding:20px;
    font-size:24px;
    font-weight:bold;
}

.logo-header{
    display:block;
    margin:10px auto;
    width:90px;
}

/* CONTENEDOR */

.container{
    width:80%;
    max-width:1000px;
    margin:auto;
    padding:25px;
    border-radius:15px;
    background: rgba(255,255,255,0.12);
    box-shadow:0 8px 32px rgba(0,0,0,0.4);
    color:white;
}

/* MENSAJES */

.mensaje{
    text-align:center;
    padding:14px;
    border-radius:10px;
    margin-bottom:18px;
    font-weight:bold;
    font-size:15px;
}

.ok{
    background:#28a745;
    color:white;
}

.info{
    background:#f39c12;
    color:white;
}

.error{
    background:#dc3545;
    color:white;
}

/* TABLA */

table{
    width:100%;
    border-collapse:collapse;
    margin-top:20px;
    background:white;
    color:black;
    border-radius:10px;
    overflow:hidden;
}

th{
    background:#0072ff;
    color:white;
    padding:12px;
}

td{
    padding:12px;
    text-align:center;
}

tr:nth-child(even){
    background:#f2f2f2;
}

/* BOTONES */

button{
    padding:7px 12px;
    border:none;
    border-radius:6px;
    cursor:pointer;
    color:white;
    margin:2px;
    font-weight:bold;
    transition:0.2s;
}

button:hover{
    transform:scale(1.03);
}

.aprobar{
    background:#28a745;
}

.rechazar{
    background:#dc3545;
}

.regresar{
    width:220px;
    padding:12px;
    margin-top:20px;
    border:none;
    border-radius:10px;
    background: linear-gradient(to right, #28a745, #1e7e34);
    color:white;
    cursor:pointer;
    font-size:15px;
    font-weight:bold;
}

.regresar:hover{
    box-shadow:0 0 12px rgba(40,167,69,0.5);
}

.sin-datos{
    color:black;
    font-weight:bold;
}

.aviso-turno{
    color:#dc3545;
    font-weight:bold;
    font-size:12px;
    display:block;
    margin-top:4px;
}

</style>

<script>

function confirmarAutorizacionRRHH(accion){

    return confirm(

        "Esta solicitud pertenece a otro turno.\n\n" +

        "Antes de " + accion +
        " esta solicitud, confirme si fue autorizado por el AdminRRHH correspondiente.\n\n" +

        "¿Fue autorizado para gestionar esta solicitud?"
    );
}

</script>

</head>

<body>

<%@ include file="header.jsp" %>

<div class="main-content">

    <div class="header">

        ADMINISTRACIÓN RRHH

        <img src="img/Logo.png"
             class="logo-header">

    </div>

    <div class="container">

        <h2>
            Lista de Solicitudes Pendientes de RRHH
        </h2>

        <%

            String ok =
                    request.getParameter("ok");

            String error =
                    request.getParameter("error");

            String msg =
                    request.getParameter("msg");

            // ==================================================
            // MENSAJES OK
            // ==================================================

            if("aprobado".equals(ok)){
        %>

            <div class="mensaje ok">
                ✔ Solicitud aprobada correctamente
            </div>

        <%
            }
        %>

        <%
            if("rechazado".equals(ok)){
        %>

            <div class="mensaje ok">
                ✔ Solicitud rechazada correctamente
            </div>

        <%
            }
        %>

        <%
            if("nohaycambios".equals(msg)){
        %>

            <div class="mensaje info">
                ⚠ No hay cambios para guardar
            </div>

        <%
            }
        %>

        <%
            // ==================================================
            // MENSAJES ERROR
            // ==================================================

            if("gestionada".equals(error)){
        %>

            <div class="mensaje info">
                ⚠ La solicitud ya fue gestionada por otro administrador
            </div>

        <%
            }
        %>

        <%
            if("permiso".equals(error)){
        %>

            <div class="mensaje error">
                ❌ No tiene permisos para gestionar esta solicitud
            </div>

        <%
            }
        %>

        <%
            if("accion".equals(error)){
        %>

            <div class="mensaje error">
                ❌ Acción inválida
            </div>

        <%
            }
        %>

        <%
            if("formato".equals(error)){
        %>

            <div class="mensaje error">
                ❌ Error de formato en la solicitud
            </div>

        <%
            }
        %>

        <%
            if("dao".equals(error)){
        %>

            <div class="mensaje error">
                ❌ Error interno al procesar la solicitud
            </div>

        <%
            }
        %>

        <%
            if("sistema".equals(error)){
        %>

            <div class="mensaje error">
                ❌ Error general del sistema
            </div>

        <%
            }
        %>

        <table>

            <tr>
                <th>ID</th>
                <th>Usuario</th>
                <th>Descripción</th>
                <th>Estado</th>
                <th>Acciones</th>
            </tr>

            <%

                List<Solicitud> lista =
                        (List<Solicitud>)
                        request.getAttribute("solicitudes");

                if(lista != null &&
                        !lista.isEmpty()){

                    for(Solicitud s : lista){

                        int idTurnoEmpleado =
                                s.getIdTurnoEmpleado();

                        boolean esOtroTurno = false;

                        if(idTurnoAdminRRHH > 0
                                && idTurnoEmpleado > 0
                                && idTurnoAdminRRHH != idTurnoEmpleado){

                            esOtroTurno = true;
                        }

                        String confirmarAprobar = "";
                        String confirmarRechazar = "";

                        if(esOtroTurno){

                            confirmarAprobar =
                                "onclick=\"return confirmarAutorizacionRRHH('aprobar');\"";

                            confirmarRechazar =
                                "onclick=\"return confirmarAutorizacionRRHH('rechazar');\"";
                        }

            %>

            <tr>

                <td>
                    <%= s.getId() %>
                </td>

                <td>
                    <%= s.getUsuario() %>
                </td>

                <td>
                    <%= s.getDescripcion() %>
                </td>

                <td>
                    <%= s.getEstado() %>
                </td>

                <td>

                    <form action="SolicitudServlet"
                          method="post">

                        <input type="hidden"
                               name="modulo"
                               value="rrhh">

                        <button class="aprobar"
                                name="accion"
                                value="aprobar_<%= s.getId() %>"
                                <%= confirmarAprobar %>>

                            Aprobar

                        </button>

                        <button class="rechazar"
                                name="accion"
                                value="rechazar_<%= s.getId() %>"
                                <%= confirmarRechazar %>>

                            Rechazar

                        </button>

                        <%

                            if(esOtroTurno){
                        %>

                            <span class="aviso-turno">
                                Solicitud de otro turno
                            </span>

                        <%
                            }
                        %>

                    </form>

                </td>

            </tr>

            <%
                    }

                } else {
            %>

            <tr>

                <td colspan="5"
                    class="sin-datos">

                    No hay solicitudes pendientes para RRHH.

                </td>

            </tr>

            <%
                }
            %>

        </table>

        <center>

            <button class="regresar"
                    onclick="location.href='usuarios.jsp'">

                Regresar

            </button>

        </center>

    </div>

</div>

</body>
</html>