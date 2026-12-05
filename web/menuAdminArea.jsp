<%@page import="java.sql.*"%>
<%@page import="com.controlasistencia.util.Conexion"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>

<%
    if(session.getAttribute("usuario") == null){
        response.sendRedirect("login.jsp");
        return;
    }

    String nombreSede = "Sede no asignada";

    try{
        Object idSesionObj = session.getAttribute("idEmpleado");

        if(idSesionObj == null){
            idSesionObj = session.getAttribute("id_usuario");
        }

        if(idSesionObj != null){

            int idEmpleadoSesion = Integer.parseInt(idSesionObj.toString());

            try(Connection con = Conexion.conectar()){

                String sql =
                    "SELECT s.nombre AS sede " +
                    "FROM empleados e " +
                    "LEFT JOIN sedes s ON e.id_sede = s.id " +
                    "WHERE e.id = ?";

                PreparedStatement ps = con.prepareStatement(sql);
                ps.setInt(1, idEmpleadoSesion);

                ResultSet rs = ps.executeQuery();

                if(rs.next() && rs.getString("sede") != null){
                    nombreSede = rs.getString("sede");
                }

                rs.close();
                ps.close();
            }
        }

    }catch(Exception e){
        e.printStackTrace();
    }
%>

<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Menú Admin Área</title>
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
            width:420px;
            background: rgba(255,255,255,0.12);
            padding:35px;
            border-radius:20px;
            box-shadow: 0 8px 20px rgba(0,0,0,0.3);
            text-align:center;
        }

        .logo{
            width:90px;
            margin-bottom:10px;
        }

        .titulo-sistema{
            font-size:18px;
            font-weight:bold;
            margin-bottom:8px;
            letter-spacing:1px;
        }

        .sede-actual{
            color:#00c6ff;
            font-size:15px;
            font-weight:bold;
            margin-bottom:20px;
        }

        h1{
            margin:10px 0 30px 0;
            font-size:24px;
        }

        .btn{
            display:block;
            width:100%;
            padding:14px;
            margin:15px 0;
            border:none;
            border-radius:10px;
            text-decoration:none;
            color:white;
            font-size:18px;
            font-weight:bold;
            cursor:pointer;
            box-sizing:border-box;
            transition:0.3s;
        }

        .btn:hover{
            transform:scale(1.03);
        }

        .azul{
            background:#0d6efd;
        }

        .celeste{
            background:#17a2b8;
        }

        .morado{
            background: linear-gradient(90deg, #8e44ad, #6c3483);
        }

        .naranja{
            background: linear-gradient(90deg, #f39c12, #d35400);
        }

        .verde{
            background:#28a745;
        }
    </style>
</head>
<body>

    <jsp:include page="header.jsp"/>

    <div class="contenedor-principal">
        <div class="contenedor">

            <img src="img/Logo.png" alt="Logo" class="logo">

            <div class="titulo-sistema">ADMINISTRACIÓN RRHH</div>

            <div class="sede-actual">
                Sede: <%= nombreSede %>
            </div>

            <h1>Menú Administrador de Área</h1>

            <a class="btn azul" href="AsignacionTurnoServlet">
                Asignación de Turnos
            </a>

            <a class="btn celeste" href="gestionSolicitudesAdminArea.jsp">
                Gestión de Solicitudes
            </a>

            <a class="btn morado" href="cambioAsignacionAdminArea.jsp">
                Solicitar Cambio de Asignación
            </a>

            <a class="btn naranja" href="permisos_aprobados_admin_area">
                Permisos Aprobados
            </a>

            <a class="btn verde" href="LoginServlet?accion=logout">
                Cerrar Sesión
            </a>

        </div>
    </div>

</body>
</html>