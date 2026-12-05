<%@page import="java.sql.*"%>
<%@page import="com.controlasistencia.util.Conexion"%>
<%@page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>

<%
    if(session.getAttribute("usuario") == null){
        response.sendRedirect("login.jsp");
        return;
    }

    int idTurnoSesion = 0;

    try{
        Object turnoSesion = session.getAttribute("idTurno");

        if(turnoSesion != null){
            idTurnoSesion = Integer.parseInt(turnoSesion.toString());
        }

    }catch(Exception e){
        idTurnoSesion = 0;
    }

    if(idTurnoSesion <= 0){
        response.sendRedirect("login.jsp");
        return;
    }
%>

<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Gestión de Roles</title>

<style>

body{
    font-family: Arial;
    margin:0;
    height:100vh;
    background: linear-gradient(135deg, #0b1f3a, #1c3d5a);
    display:flex;
    flex-direction:column;
    color:white;
}

.container{
    width:400px;
    margin:auto;
    padding:35px;
    border-radius:20px;
    background: rgba(255,255,255,0.08);
    backdrop-filter: blur(10px);
    box-shadow:0 15px 35px rgba(0,0,0,0.5);
    text-align:center;
    animation: fadeIn 0.8s ease;
}

h2{
    margin-bottom:20px;
}

select{
    width:100%;
    padding:12px;
    margin:12px 0;
    border-radius:10px;
    border:none;
    font-size:14px;
}

button{
    width:100%;
    padding:14px;
    margin:10px 0;
    border:none;
    border-radius:12px;
    cursor:pointer;
    color:white;
    font-weight:bold;
    transition:0.3s;
}

button:hover{
    transform:scale(1.05);
}

.asignar{
    background: linear-gradient(to right, #00c6ff, #0072ff);
}

.eliminar{
    background: linear-gradient(to right, #ff5f6d, #e74c3c);
}

.regresar{
    background: linear-gradient(to right, #36d1dc, #5b86e5);
}

.mensaje{
    margin-top:15px;
    padding:12px;
    border-radius:10px;
    font-weight:bold;
    animation: fadeIn 0.5s ease;
}

.success{
    background:#2ecc71;
    color:white;
}

.error{
    background:#e74c3c;
    color:white;
}

@keyframes fadeIn{
    from{
        opacity:0;
        transform:translateY(-10px);
    }
    to{
        opacity:1;
        transform:translateY(0);
    }
}

</style>

<script>

setTimeout(()=>{
    let msg = document.getElementById("mensaje");

    if(msg){
        msg.style.display = "none";
    }
},3000);

function normalizarTexto(texto){

    if(texto === null || texto === undefined){
        return "";
    }

    return texto
        .toLowerCase()
        .normalize("NFD")
        .replace(/[\u0300-\u036f]/g, "")
        .replace(/\s/g, "")
        .replace(/_/g, "")
        .replace(/-/g, "");
}

function validarAsignacionRol(){

    let usuarioSelect =
        document.getElementById("idEmpleado");

    let rolSelect =
        document.getElementById("idRol");

    if(usuarioSelect.value === "" || rolSelect.value === ""){
        return true;
    }

    let opcionUsuario =
        usuarioSelect.options[usuarioSelect.selectedIndex];

    let opcionRol =
        rolSelect.options[rolSelect.selectedIndex];

    let rolTexto =
        normalizarTexto(opcionRol.text);

    let yaExisteAdminArea =
        opcionUsuario.getAttribute("data-existe-adminarea");

    let esAdminArea =
        rolTexto === "adminarea" ||
        rolTexto === "administradorarea" ||
        rolTexto.includes("adminarea");

    if(esAdminArea && yaExisteAdminArea === "1"){

        return confirm(
            "Ya existe un AdminÁrea asignado para esta misma sede, área y turno.\n\n" +
            "Si asigna otro AdminÁrea, ambos podrán gestionar empleados y solicitudes de esa misma ubicación.\n\n" +
            "¿Está seguro de asignar otro AdminÁrea?"
        );
    }

    return true;
}

</script>

</head>

<body>

<%@ include file="header.jsp" %>

<div class="container">

<h2>👤 Asignar Rol a Usuario</h2>

<form action="RolServlet" method="post">

<select name="idEmpleado" id="idEmpleado" required>

<option value="">Seleccione Usuario</option>

<%

Connection con = null;
PreparedStatement ps = null;
ResultSet rs = null;

try{

    con = Conexion.conectar();

    ps = con.prepareStatement(
        "SELECT e.id, e.usuario, " +
        "CASE WHEN ( " +
        "   SELECT COUNT(*) " +
        "   FROM empleados j " +
        "   WHERE j.id_rol = 2 " +
        "   AND j.id_estado = 1 " +
        "   AND j.id_sede = e.id_sede " +
        "   AND j.id_area = e.id_area " +
        "   AND j.id_turno = e.id_turno " +
        "   AND j.id <> e.id " +
        ") > 0 THEN 1 ELSE 0 END AS existe_adminarea " +
        "FROM empleados e " +
        "WHERE (e.id_rol <> 1 OR e.id_rol IS NULL) " +
        "AND e.id_turno = ? " +
        "ORDER BY e.usuario ASC"
    );

    ps.setInt(1, idTurnoSesion);

    rs = ps.executeQuery();

    while(rs.next()){
%>

<option value="<%=rs.getInt("id")%>"
        data-existe-adminarea="<%=rs.getInt("existe_adminarea")%>">

    <%=rs.getString("usuario")
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")%>

</option>

<%
    }

}catch(Exception e){
%>

<option value="">Error al cargar usuarios</option>

<%
}
%>

</select>

<select name="idRol" id="idRol" required>

<option value="">Seleccione Rol</option>

<%

PreparedStatement ps2 = null;
ResultSet rs2 = null;

try{

    if(con == null){
        con = Conexion.conectar();
    }

    ps2 = con.prepareStatement(
        "SELECT id, nombre FROM roles WHERE id <> 1 ORDER BY nombre ASC"
    );

    rs2 = ps2.executeQuery();

    while(rs2.next()){
%>

<option value="<%=rs2.getInt("id")%>">

    <%=rs2.getString("nombre")
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")%>

</option>

<%
    }

}catch(Exception e){
%>

<option value="">Error al cargar roles</option>

<%
}finally{

    try{
        if(rs2 != null) rs2.close();
    }catch(Exception e){}

    try{
        if(ps2 != null) ps2.close();
    }catch(Exception e){}

    try{
        if(rs != null) rs.close();
    }catch(Exception e){}

    try{
        if(ps != null) ps.close();
    }catch(Exception e){}

    try{
        if(con != null) con.close();
    }catch(Exception e){}
}
%>

</select>

<button class="asignar"
        name="accion"
        value="asignar"
        onclick="return validarAsignacionRol();">

✔ Asignar Rol

</button>

<button class="eliminar"
        name="accion"
        value="eliminar">

🗑 Eliminar Rol

</button>

</form>

<form action="Mantenimiento_Gestion.jsp">

<button class="regresar">

⬅ Regresar

</button>

</form>

<%

String msg = request.getParameter("msg");

if(msg != null){

    String tipo = "success";

    if(msg.toLowerCase().contains("error")){
        tipo = "error";
    }

    msg = msg.replace("&", "&amp;")
             .replace("<", "&lt;")
             .replace(">", "&gt;");
%>

<div id="mensaje" class="mensaje <%=tipo%>">

    <%=msg%>

</div>

<%
}
%>

</div>

</body>
</html>