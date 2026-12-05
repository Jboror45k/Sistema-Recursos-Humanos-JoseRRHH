<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Gestión de Solicitudes - Admin Área</title>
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
            margin-bottom:20px;
            letter-spacing:1px;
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

            <h1>Gestión de Solicitudes</h1>

            <a class="btn azul" href="SolicitudServlet?tipo=cambioTurnoAdminArea">Solicitudes Cambio de Turno</a>

            <a class="btn celeste" href="SolicitudServlet?tipo=licenciasAdminArea">Solicitudes Licencias y Vacaciones</a>

            <a class="btn verde" href="menuAdminArea.jsp">Regresar</a>

        </div>
    </div>

</body>
</html>