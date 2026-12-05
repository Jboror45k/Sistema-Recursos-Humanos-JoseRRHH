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
            }
        }

    }catch(Exception e){
        e.printStackTrace();
    }
%>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Menú Empleado</title>

<style>

body{
    font-family: Arial;
    background: linear-gradient(135deg, #0b1f3a, #1c3d5a);
    color:white;
    display:flex;
    flex-direction:column;
    align-items:center;
    justify-content:center;
    height:100vh;
    margin:0;
}

/* HEADER FECHA */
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
}

.header span{
    color:#00c6ff;
}

/* LOGO */
.logo img{
    width:80px;
}

/* CONTENEDOR */
.container{
    background:#2c3e50;
    padding:30px;
    border-radius:15px;
    width:350px;
    text-align:center;
    box-shadow:0 10px 25px rgba(0,0,0,0.3);
}

/* SEDE */
.sede-actual{
    color:#00c6ff;
    font-size:15px;
    font-weight:bold;
    margin-top:-8px;
    margin-bottom:15px;
}

/* BIENVENIDA */
.bienvenido{
    margin: 15px 0;
    font-weight:bold;
    color:#00c6ff;
}

.bienvenido span{
    display:block;
    color:white;
    font-size:18px;
    margin-top:5px;
}

/* BOTONES */
button{
    width:100%;
    padding:14px;
    margin:10px 0;
    border:none;
    border-radius:10px;
    font-size:15px;
    cursor:pointer;
    color:white;
    font-weight:bold;
    transition:0.3s;
}

button:hover{
    transform:scale(1.05);
}

/* COLORES */
.marcaje{ background:#00c6ff; }
.misTurnos{ background: linear-gradient(90deg, #8e44ad, #6c3483); }
.gestion{ background:#3498db; }
.turno{ background:#f39c12; }
.logout{ background:#e74c3c; }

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

<div class="container">

<div class="logo">
    <img src="img/Logo.png">
</div>

<h2>Menú Empleado</h2>

<div class="sede-actual">
    Sede: <%= nombreSede %>
</div>

<div class="bienvenido">
    Bienvenido
    <span><%= session.getAttribute("nombre") %></span>
</div>

<form action="marcaje.jsp">
    <button class="marcaje">🕒 Marcaje</button>
</form>

<form action="MisTurnosServlet">
    <button class="misTurnos">📋 Mis Turnos</button>
</form>

<form action="gestionesEmpleado.jsp">
    <button class="gestion">👥 Gestiones del Empleado</button>
</form>

<form action="cambioTurno.jsp">
    <button class="turno">🔄 Cambios de Turno</button>
</form>

<form action="LoginServlet" method="get">
    <button class="logout" name="accion" value="logout">Cerrar Sesión</button>
</form>

</div>

</body>
</html>