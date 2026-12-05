<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="com.controlasistencia.modelo.Solicitud"%>

<!DOCTYPE html>
<html lang="es">

<head>

    <meta charset="UTF-8">

    <title>
        Solicitudes Cambio de Turno - Admin Área
    </title>

    <style>

        body{
            font-family: Arial, Helvetica, sans-serif;
            margin:0;
            min-height:100vh;
            background: linear-gradient(135deg, #0b1f3a, #1c3d5a);
            color:white;
        }

        .contenedor-principal{
            min-height:100vh;
            display:flex;
            justify-content:center;
            align-items:center;
            padding:40px 20px;
            box-sizing:border-box;
        }

        .contenedor{
            width:1200px;
            max-width:100%;
            background: rgba(255,255,255,0.12);
            padding:35px;
            border-radius:20px;
            box-shadow:0 8px 20px rgba(0,0,0,0.3);
        }

        .encabezado{
            text-align:center;
            margin-bottom:25px;
        }

        .logo{
            width:90px;
            margin-bottom:10px;
        }

        .titulo-sistema{
            font-size:18px;
            font-weight:bold;
            letter-spacing:1px;
            margin-bottom:10px;
        }

        h1{
            text-align:center;
            margin:10px 0 30px 0;
            font-size:22px;
        }

        .tabla{
            width:100%;
            border-collapse:collapse;
            overflow:hidden;
            border-radius:12px;
            background: rgba(255,255,255,0.04);
        }

        .tabla thead{
            background:#0d6efd;
        }

        .tabla th{
            padding:14px 10px;
            text-align:center;
            font-size:15px;
        }

        .tabla td{
            padding:14px 10px;
            text-align:center;
            border-bottom:1px solid rgba(255,255,255,0.10);
            color:white;
            font-size:14px;
            vertical-align:middle;
        }

        .tabla tr:hover{
            background: rgba(255,255,255,0.05);
        }

        .sin-datos{
            text-align:center;
            padding:18px;
            color:#d9e6f2;
        }

        .acciones{
            display:flex;
            justify-content:center;
            gap:8px;
            flex-wrap:wrap;
        }

        .btn-accion{
            border:none;
            border-radius:8px;
            padding:8px 14px;
            color:white;
            font-weight:bold;
            cursor:pointer;
            text-decoration:none;
            transition:0.2s;
        }

        .btn-accion:hover{
            transform:scale(1.03);
        }

        .aprobar{
            background:#28a745;
        }

        .rechazar{
            background:#dc3545;
        }

        .bloqueado{
            background:#6c757d !important;
            cursor:not-allowed !important;
            opacity:0.6;
        }

        .botones-finales{
            margin-top:25px;
            display:flex;
            justify-content:center;
            gap:15px;
            flex-wrap:wrap;
        }

        .btn{
            display:inline-block;
            min-width:180px;
            padding:13px 18px;
            border:none;
            border-radius:10px;
            text-decoration:none;
            color:white;
            font-size:17px;
            font-weight:bold;
            cursor:pointer;
            text-align:center;
            transition:0.3s;
        }

        .btn:hover{
            transform:scale(1.03);
        }

        .azul{
            background:#0d6efd;
        }

        .verde{
            background:#28a745;
        }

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

        .estado-admin{
            font-size:12px;
            margin-top:6px;
            font-weight:bold;
        }

        .asignado{
            color:#00ff99;
        }

        .bloqueada{
            color:#ffb3b3;
        }

    </style>

</head>

<body>

    <jsp:include page="header.jsp"/>

    <div class="contenedor-principal">

        <div class="contenedor">

            <div class="encabezado">

                <img src="img/Logo.png"
                     alt="Logo"
                     class="logo">

                <div class="titulo-sistema">

                    ADMINISTRACIÓN RRHH

                </div>

            </div>

            <h1>
                Solicitudes Cambio de Turno
            </h1>

            <%

                String ok =
                        request.getParameter("ok");

                String error =
                        request.getParameter("error");

                String msg =
                        request.getParameter("msg");

                if("aprobado".equals(ok)){
            %>

                <div class="mensaje ok">

                    ✔ Solicitud aprobada por AdminÁrea y enviada a RRHH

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

                    ❌ Esta solicitud está asignada a otro AdminÁrea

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

            <form action="SolicitudServlet"
                  method="post">

                <input type="hidden"
                       name="modulo"
                       value="cambioTurnoAdminArea">

                <table class="tabla">

                    <thead>

                        <tr>

                            <th>ID</th>
                            <th>Usuario</th>
                            <th>Nombre</th>
                            <th>Tipo</th>
                            <th>Fecha Inicial</th>
                            <th>Fecha Nueva</th>
                            <th>Justificación</th>
                            <th>Estado</th>
                            <th>Opciones</th>

                        </tr>

                    </thead>

                    <tbody>

                        <%

                            List<Solicitud> solicitudes =
                                (List<Solicitud>)
                                request.getAttribute(
                                    "solicitudesCambioTurno"
                                );

                            Integer idEmpleadoSesion =
                                (Integer)
                                session.getAttribute(
                                    "idEmpleado"
                                );

                            if(solicitudes != null
                                    && !solicitudes.isEmpty()){

                                for(Solicitud s : solicitudes){

                                    boolean esAsignado =

                                        idEmpleadoSesion != null

                                        &&

                                        s.getAdminAsignado()
                                        == idEmpleadoSesion;

                        %>

                        <tr>

                            <td>
                                <%= s.getId() %>
                            </td>

                            <td>
                                <%= s.getUsuario() %>
                            </td>

                            <td>
                                <%= s.getNombre() %>
                            </td>

                            <td>
                                <%= s.getTipo() %>
                            </td>

                            <td>
                                <%= s.getFechaInicio() %>
                            </td>

                            <td>
                                <%= s.getFechaFin() %>
                            </td>

                            <td>
                                <%= s.getDescripcion() %>
                            </td>

                            <td>
                                <%= s.getEstado() %>
                            </td>

                            <td>

                                <div class="acciones">

                                    <%

                                        if(esAsignado){
                                    %>

                                        <button
                                            type="submit"
                                            name="accion"
                                            value="aprobar_<%= s.getId() %>"
                                            class="btn-accion aprobar">

                                            Aprobar

                                        </button>

                                        <button
                                            type="submit"
                                            name="accion"
                                            value="rechazar_<%= s.getId() %>"
                                            class="btn-accion rechazar">

                                            Rechazar

                                        </button>

                                    <%
                                        } else {
                                    %>

                                        <button
                                            type="button"
                                            class="btn-accion aprobar bloqueado"
                                            disabled>

                                            Aprobar

                                        </button>

                                        <button
                                            type="button"
                                            class="btn-accion rechazar bloqueado"
                                            disabled>

                                            Rechazar

                                        </button>

                                    <%
                                        }
                                    %>

                                </div>

                                <div class="estado-admin">

                                    <%

                                        if(esAsignado){
                                    %>

                                        <span class="asignado">

                                            ✔ Solicitud asignada a usted

                                        </span>

                                    <%
                                        } else {
                                    %>

                                        <span class="bloqueada">

                                            🔒 Asignada a otro AdminÁrea

                                        </span>

                                    <%
                                        }
                                    %>

                                </div>

                            </td>

                        </tr>

                        <%
                                }

                            } else {
                        %>

                        <tr>

                            <td colspan="9"
                                class="sin-datos">

                                No hay solicitudes de cambio de turno registradas.

                            </td>

                        </tr>

                        <%
                            }
                        %>

                    </tbody>

                </table>

                <div class="botones-finales">

                    <button
                        type="submit"
                        name="accionGeneral"
                        value="guardar"
                        class="btn azul">

                        Guardar

                    </button>

                    <a href="gestionSolicitudesAdminArea.jsp"
                       class="btn verde">

                        Regresar

                    </a>

                </div>

            </form>

        </div>

    </div>

</body>

</html>