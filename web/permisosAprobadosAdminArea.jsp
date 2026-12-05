<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="com.controlasistencia.modelo.Solicitud"%>

<!DOCTYPE html>

<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Solicitudes Gestionadas</title>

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
        align-items:flex-start;
        padding:90px 20px 40px 20px;
        box-sizing:border-box;
    }

    .contenedor{
        width:92%;
        max-width:1150px;
        background: rgba(255,255,255,0.12);
        padding:35px;
        border-radius:20px;
        box-shadow: 0 8px 20px rgba(0,0,0,0.3);
        text-align:center;
    }

    .logo{
        width:90px;
        margin-bottom:10px;
        background:white;
        padding:6px;
    }

    .titulo-sistema{
        font-size:18px;
        font-weight:bold;
        margin-bottom:8px;
        letter-spacing:1px;
    }

    h1{
        margin:15px 0 25px 0;
        font-size:26px;
    }

    table{
        width:100%;
        border-collapse:collapse;
        background:white;
        color:#222;
        border-radius:12px;
        overflow:hidden;
    }

    th{
        background:#0b1f3a;
        color:white;
        padding:12px;
        font-size:15px;
    }

    td{
        padding:11px;
        border-bottom:1px solid #ddd;
        text-align:center;
        font-size:14px;
    }

    tr:hover{
        background:#f1f5f9;
    }

    .estado{
        color:#28a745;
        font-weight:bold;
    }

    .sin-datos{
        color:#d35400;
        font-weight:bold;
        padding:18px;
    }

    .btn-regresar{
        display:inline-block;
        margin-top:25px;
        padding:13px 30px;
        border-radius:10px;
        background: linear-gradient(90deg, #f39c12, #d35400);
        color:white;
        text-decoration:none;
        font-size:17px;
        font-weight:bold;
        transition:0.3s;
    }

    .btn-regresar:hover{
        transform:scale(1.04);
    }
</style>
```

</head>

<body>

<jsp:include page="header.jsp"/>

<div class="contenedor-principal">
    <div class="contenedor">

    <img src="img/Logo.png" alt="Logo" class="logo">

    <div class="titulo-sistema">ADMINISTRACIÓN RRHH</div>

    <h1>Solicitudes Gestionadas por Administrador de Área</h1>

    <table>
        <thead>
            <tr>
                <th>ID</th>
                <th>Empleado</th>
                <th>Tipo</th>
                <th>Descripción</th>
                <th>Fecha Inicio</th>
                <th>Fecha Fin</th>
                <th>Estado</th>
            </tr>
        </thead>

        <tbody>

        <%
            List<Solicitud> lista =
                    (List<Solicitud>) request.getAttribute("listaPermisos");

            if (lista != null && !lista.isEmpty()) {

                for (Solicitud s : lista) {
        %>

            <tr>
                <td><%= s.getId() %></td>
                <td><%= s.getNombre() %></td>
                <td><%= s.getTipo() %></td>
                <td><%= s.getDescripcion() %></td>
                <td><%= s.getFechaInicio() %></td>
                <td><%= s.getFechaFin() %></td>
                <td class="estado"><%= s.getEstado() %></td>
            </tr>

        <%
                }

            } else {
        %>

            <tr>
                <td colspan="7" class="sin-datos">
                    No existen solicitudes gestionadas.
                </td>
            </tr>

        <%
            }
        %>

        </tbody>
    </table>

    <a class="btn-regresar" href="menuAdminArea.jsp">
        Regresar
    </a>

</div>

</div>

</body>
</html>
