<%@page import="java.util.List"%>
<%@page import="com.controlasistencia.modelo.Empleado"%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>

<%
if(session.getAttribute("usuario") == null){
    response.sendRedirect("login.jsp");
    return;
}

/*
    IMPORTANTE:
    Esta pantalla ya NO consulta directo a la base de datos.
    Ahora usa la lista que manda ConsultarUsuarioServlet.
*/
List<Empleado> listaUsuarios =
        (List<Empleado>) request.getAttribute("listaUsuarios");

if(listaUsuarios == null){
    response.sendRedirect("ConsultarUsuarioServlet");
    return;
}
%>

<!DOCTYPE html>
<html>

<head>

<title>
    Consultar Usuarios
</title>

<style>

body{

    font-family: Arial;

    background: linear-gradient(135deg, #0b1f3a, #1c3d5a);

    color:white;

    display:flex;

    flex-direction:column;

    align-items:center;

    margin:0;

    min-height:100vh;
}

.container{

    margin-top:40px;

    background:#2f4a63;

    padding:30px;

    border-radius:15px;

    width:90%;

    box-sizing:border-box;
}

/* BUSCADOR */

.buscador{

    width:60%;

    padding:12px;

    border-radius:25px;

    border:none;

    outline:none;

    margin-bottom:20px;
}

/* TABLA */

table{

    width:100%;

    border-collapse:collapse;
}

th,td{

    padding:12px;

    text-align:center;
}

th{

    background:#007bff;
}

tr:nth-child(even){

    background:#3d5c78;
}

/* BADGES */

.badge{

    padding:6px 14px;

    border-radius:20px;

    font-weight:bold;
}

.badge-activo{

    background:#28a745;

    color:white;
}

.badge-inactivo{

    background:#dc3545;

    color:white;
}

/* BOTONES */

.btn{

    padding:8px 14px;

    border:none;

    border-radius:8px;

    cursor:pointer;

    font-weight:bold;
}

/* CAMBIAR */

.cambiar{

    background:#17a2b8;

    color:white;

    transition:0.3s;
}

.cambiar:hover{

    background:#138496;

    transform:scale(1.08);
}

/* REGRESAR */

.regresar{

    background:#28a745;

    color:white;

    font-size:15px;

    padding:10px 20px;

    transition:0.3s;
}

.regresar:hover{

    background:#218838;

    transform:scale(1.08);
}

/* MODAL */

.modal{

    display:none;

    position:fixed;

    width:100%;

    height:100%;

    background:rgba(0,0,0,0.7);

    justify-content:center;

    align-items:center;
}

.modal-content{

    background:#2f4a63;

    padding:25px;

    border-radius:15px;

    text-align:center;

    width:320px;
}

.modal-content select{

    width:80%;

    padding:8px;

    border-radius:8px;

    border:none;
}

/* MENSAJE */

.mensaje{

    position:fixed;

    top:20px;

    left:20px;

    background:#28a745;

    padding:12px 20px;

    border-radius:10px;

    font-weight:bold;

    box-shadow:0 5px 15px rgba(0,0,0,0.3);

    display:none;

    z-index:9999;
}

.sin-datos{

    padding:20px;

    font-weight:bold;

    color:#fff;
}

</style>

<script>

// BUSCADOR

function filtrar(){

    let input =
            document.getElementById("buscar")
            .value
            .toLowerCase();

    let filas =
            document.querySelectorAll("tbody tr");

    filas.forEach(fila => {

        let textoFila =
                fila.innerText.toLowerCase();

        let dpi =
                fila.getAttribute("data-dpi");

        if(dpi === null){

            dpi = "";
        }

        dpi = dpi.toLowerCase();

        fila.style.display =

                (textoFila.includes(input)
                || dpi.includes(input))

                ? ""

                : "none";
    });
}

// MODAL

function abrirModal(dpi, estado){

    document.getElementById("modal")
            .style.display = "flex";

    document.getElementById("dpi")
            .value = dpi;

    document.getElementById("estado")
            .value = estado;

    validarMotivo();
}

function cerrarModal(){

    document.getElementById("modal")
            .style.display = "none";
}

// MOTIVO

function validarMotivo(){

    let estado =
            document.getElementById("estado").value;

    document.getElementById("divMotivo")
            .style.display =

            (estado === "Inactivo")

            ? "block"

            : "none";
}

// CAMBIAR ESTADO

function cambiarEstado(){

    let dpi =
            document.getElementById("dpi").value;

    let estado =
            document.getElementById("estado").value;

    let motivo =
            document.getElementById("motivo").value;

    cerrarModal();

    fetch("/Login1/InactivarUsuarioServlet",{

        method:"POST",

        headers:{
            "Content-Type":"application/x-www-form-urlencoded"
        },

        body:

            "dpi="
            + encodeURIComponent(dpi)

            + "&estado="
            + encodeURIComponent(estado)

            + "&motivo="
            + encodeURIComponent(motivo)
    })

    .then(r=>r.text())

    .then(d=>{

        if(d==="OK"){

            mostrarMensaje(
                    "📧 Correo enviado con éxito"
            );

            setTimeout(
                    ()=>location.reload(),
                    1500
            );

        }else{

            mostrarMensaje(
                    "❌ Error al actualizar"
            );
        }
    });
}

// MENSAJE

function mostrarMensaje(t){

    let m =
            document.getElementById("mensaje");

    m.innerText = t;

    m.style.display = "block";

    setTimeout(
            ()=>m.style.display="none",
            3000
    );
}

</script>

</head>

<body>

<!-- HEADER DINÁMICO -->
<jsp:include page="header.jsp"/>

<div id="mensaje"
     class="mensaje"></div>

<div class="container">

<h2>
    📋 Lista de Usuarios
</h2>

<input type="text"
       id="buscar"
       class="buscador"
       placeholder="🔍 Buscar por DPI, usuario, sede, área o turno..."
       onkeyup="filtrar()">

<table>

<thead>

<tr>

<th>Usuario</th>
<th>Sede</th>
<th>Área</th>
<th>Turno</th>
<th>Estado</th>
<th>Acción</th>

</tr>

</thead>

<tbody>

<%

if(listaUsuarios != null
        && !listaUsuarios.isEmpty()){

    for(Empleado emp : listaUsuarios){

        String dpi =
                emp.getDpi() != null
                ? emp.getDpi()
                : "";

        String usuario =
                emp.getUsuario() != null
                ? emp.getUsuario()
                : "";

        String sede =
                emp.getSede() != null
                ? emp.getSede()
                : "Sin sede";

        String area =
                emp.getArea() != null
                ? emp.getArea()
                : "Sin área";

        String turno =
                emp.getTurno() != null
                ? emp.getTurno()
                : "Sin turno";

        String est =
                emp.getEstado() != null
                ? emp.getEstado()
                : "Sin estado";
%>

<tr data-dpi="<%=dpi%>">

<td>
    <%=usuario%>
</td>

<td>
    <%=sede%>
</td>

<td>
    <%=area%>
</td>

<td>
    <%=turno%>
</td>

<td>

<span class="badge
<%= "Activo".equals(est)
? "badge-activo"
: "badge-inactivo" %>">

<%=est%>

</span>

</td>

<td>

<button class="btn cambiar"
onclick="abrirModal('<%=dpi%>','<%=est%>')">

⚙ Cambiar

</button>

</td>

</tr>

<%
    }

}else{
%>

<tr>

<td colspan="6"
    class="sin-datos">

No hay usuarios para mostrar en este turno.

</td>

</tr>

<%
}
%>

</tbody>

</table>

<div style="margin-top:25px; text-align:center;">

    <a href="usuarios.jsp">

        <button class="btn regresar">

            ⬅ Regresar

        </button>

    </a>

</div>

</div>

<!-- MODAL -->

<div class="modal"
     id="modal">

<div class="modal-content">

<h3>
    ⚙️ Cambiar Estado
</h3>

<input type="hidden"
       id="dpi">

<label>
    Estado:
</label>

<br>

<select id="estado"
        onchange="validarMotivo()">

<option>
    Activo
</option>

<option>
    Inactivo
</option>

</select>

<br><br>

<div id="divMotivo"
     style="display:none;">

<label>
    Motivo:
</label>

<br>

<select id="motivo">

<option>
    Permiso Personal
</option>

<option>
    Vacaciones
</option>

<option>
    Citas al IGSS
</option>

<option>
    Licencia de cumpleaños
</option>

<option>
    Suspensión Laboral
</option>

<option>
    Otros
</option>

</select>

</div>

<br>

<button class="btn btn-aceptar"
        onclick="cambiarEstado()">

Aceptar

</button>

<button class="btn btn-cancelar"
        onclick="cerrarModal()">

Cancelar

</button>

</div>

</div>

</body>
</html>