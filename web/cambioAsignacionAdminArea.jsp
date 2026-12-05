<%@page import="java.sql.*"%>
<%@page import="com.controlasistencia.util.Conexion"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>

<%
    if(session.getAttribute("usuario") == null){
        response.sendRedirect("login.jsp");
        return;
    }

    String nombreSedeActual = "Sede no asignada";
    String nombreAreaActual = "Área no asignada";
    String nombreTurnoActual = "Turno no asignado";
    String horarioActual = "";

    Object idSesionObj = session.getAttribute("idEmpleado");

    if(idSesionObj == null){
        idSesionObj = session.getAttribute("id_usuario");
    }

    int idEmpleadoSesion = 0;

    try{
        if(idSesionObj != null){
            idEmpleadoSesion = Integer.parseInt(idSesionObj.toString());

            try(Connection con = Conexion.conectar()){

                String sql =
                    "SELECT s.nombre AS sede, a.nombre AS area, t.nombre AS turno, " +
                    "TIME_FORMAT(t.hora_inicio, '%h:%i %p') AS hora_inicio, " +
                    "TIME_FORMAT(t.hora_fin, '%h:%i %p') AS hora_fin, " +
                    "t.duracion_horas " +
                    "FROM empleados e " +
                    "LEFT JOIN sedes s ON e.id_sede = s.id " +
                    "LEFT JOIN areas a ON e.id_area = a.id " +
                    "LEFT JOIN turnos t ON e.id_turno = t.id " +
                    "WHERE e.id = ?";

                PreparedStatement ps = con.prepareStatement(sql);
                ps.setInt(1, idEmpleadoSesion);

                ResultSet rs = ps.executeQuery();

                if(rs.next()){
                    if(rs.getString("sede") != null){
                        nombreSedeActual = rs.getString("sede");
                    }

                    if(rs.getString("area") != null){
                        nombreAreaActual = rs.getString("area");
                    }

                    if(rs.getString("turno") != null){
                        nombreTurnoActual = rs.getString("turno");
                    }

                    if(rs.getString("hora_inicio") != null && rs.getString("hora_fin") != null){
                        horarioActual = rs.getString("hora_inicio") + " a " +
                                        rs.getString("hora_fin") + " - " +
                                        rs.getInt("duracion_horas") + " horas";
                    }
                }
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
<title>Cambio de Asignación AdminArea</title>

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

.card{
    background:#2f455c;
    padding:30px;
    border-radius:18px;
    width:430px;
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
    margin-bottom:8px;
    letter-spacing:1px;
}

.sede-actual{
    color:#00c6ff;
    font-size:15px;
    font-weight:bold;
    margin-bottom:16px;
}

h2{
    margin:10px 0 20px 0;
    font-size:23px;
}

.info-actual{
    background:rgba(0,0,0,0.25);
    padding:14px;
    border-radius:12px;
    margin-bottom:18px;
    text-align:left;
    font-size:14px;
    line-height:1.6;
}

.info-actual span{
    color:#00c6ff;
    font-weight:bold;
}

.campo{
    text-align:left;
    margin-bottom:10px;
}

.campo label{
    display:block;
    margin-bottom:6px;
    font-weight:bold;
    color:#dce6f2;
    font-size:14px;
}

select, textarea{
    width:100%;
    padding:12px;
    margin:0 0 10px 0;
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
    transition:0.3s;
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
    font-weight:bold;
}

.error{
    background:#e74c3c;
    padding:10px;
    border-radius:8px;
    margin-bottom:10px;
    font-weight:bold;
}

.aviso{
    font-size:12px;
    color:#dce6f2;
    margin-top:-4px;
    margin-bottom:12px;
    line-height:1.4;
}
</style>

</head>

<body>

<jsp:include page="header.jsp"/>

<div class="contenedor-principal">
<div class="card">

    <img src="img/Logo.png" class="logo" alt="Logo">

    <div class="titulo-sistema">ADMINISTRACIÓN RRHH</div>

    <div class="sede-actual">
        Sede actual: <%= nombreSedeActual %>
    </div>

    <h2>Cambio de Asignación</h2>

    <%
        String ok = request.getParameter("ok");
        String error = request.getParameter("error");

        if(ok != null){
    %>
        <div class="success">✔ Solicitud enviada correctamente a RRHH</div>
    <%
        }

        if(error != null){
    %>
        <div class="error">❌ Ocurrió un error al guardar la solicitud</div>
    <%
        }
    %>

    <div class="info-actual">
        <div><span>Área actual:</span> <%= nombreAreaActual %></div>
        <div><span>Turno actual:</span> <%= nombreTurnoActual %></div>
        <div><span>Horario actual:</span> <%= horarioActual.isEmpty() ? "No definido" : horarioActual %></div>
    </div>

    <form action="CambioAsignacionAdminAreaServlet" method="post">

        <div class="campo">
            <label for="id_sede_nueva">Nueva sede</label>
            <select id="id_sede_nueva" name="id_sede_nueva" required>
                <option value="">Seleccione nueva sede</option>

                <%
                    try(Connection con = Conexion.conectar()){
                        String sqlSedes = "SELECT id, nombre FROM sedes WHERE estado = 1 ORDER BY nombre ASC";
                        PreparedStatement psSedes = con.prepareStatement(sqlSedes);
                        ResultSet rsSedes = psSedes.executeQuery();

                        while(rsSedes.next()){
                %>
                            <option value="<%= rsSedes.getInt("id") %>">
                                <%= rsSedes.getString("nombre") %>
                            </option>
                <%
                        }
                    }catch(Exception e){
                %>
                        <option value="">Error al cargar sedes</option>
                <%
                        e.printStackTrace();
                    }
                %>
            </select>
        </div>

        <div class="campo">
            <label for="id_area_nueva">Nueva área</label>
            <select id="id_area_nueva" name="id_area_nueva" required>
                <option value="">Seleccione nueva área</option>

                <%
                    try(Connection con = Conexion.conectar()){
                        String sqlAreas = "SELECT id, nombre FROM areas ORDER BY nombre ASC";
                        PreparedStatement psAreas = con.prepareStatement(sqlAreas);
                        ResultSet rsAreas = psAreas.executeQuery();

                        while(rsAreas.next()){
                %>
                            <option value="<%= rsAreas.getInt("id") %>">
                                <%= rsAreas.getString("nombre") %>
                            </option>
                <%
                        }
                    }catch(Exception e){
                %>
                        <option value="">Error al cargar áreas</option>
                <%
                        e.printStackTrace();
                    }
                %>
            </select>
        </div>

        <div class="campo">
            <label for="turno_nuevo">Nuevo turno</label>
            <select id="turno_nuevo" name="turno_nuevo" required>
                <option value="">Seleccione nuevo turno</option>

                <%
                    try(Connection con = Conexion.conectar()){
                        String sqlTurnos =
                            "SELECT id, nombre, " +
                            "TIME_FORMAT(hora_inicio, '%h:%i %p') AS hora_inicio, " +
                            "TIME_FORMAT(hora_fin, '%h:%i %p') AS hora_fin, " +
                            "duracion_horas " +
                            "FROM turnos " +
                            "ORDER BY id ASC";

                        PreparedStatement psTurnos = con.prepareStatement(sqlTurnos);
                        ResultSet rsTurnos = psTurnos.executeQuery();

                        while(rsTurnos.next()){
                            String textoTurno = rsTurnos.getString("nombre");

                            if(rsTurnos.getString("hora_inicio") != null && rsTurnos.getString("hora_fin") != null){
                                textoTurno += " - " +
                                              rsTurnos.getString("hora_inicio") +
                                              " a " +
                                              rsTurnos.getString("hora_fin") +
                                              " - " +
                                              rsTurnos.getInt("duracion_horas") +
                                              " horas";
                            }
                %>
                            <option value="<%= rsTurnos.getInt("id") %>">
                                <%= textoTurno %>
                            </option>
                <%
                        }
                    }catch(Exception e){
                %>
                        <option value="">Error al cargar turnos</option>
                <%
                        e.printStackTrace();
                    }
                %>
            </select>
        </div>

        <div class="campo">
            <label for="motivo">Motivo de la solicitud</label>
            <textarea id="motivo" name="motivo" placeholder="Explique por qué solicita el cambio de sede, área o turno" required></textarea>
            <div class="aviso">
                Esta solicitud será enviada directamente a RRHH.  
                RRHH solo podrá aprobarla si usted ya no tiene empleados asignados a su sede, área y turno actual.
            </div>
        </div>

        <button type="submit">Enviar solicitud</button>

    </form>

    <a href="menuAdminArea.jsp" class="regresar">Regresar</a>

</div>
</div>

</body>
</html>