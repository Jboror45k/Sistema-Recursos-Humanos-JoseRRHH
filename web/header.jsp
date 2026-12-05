<%@page import="java.sql.*"%>
<%@page import="com.controlasistencia.util.Conexion"%>

<style>

/* ========================================= */
/* HEADER GENERAL */
/* ========================================= */

.barra-tiempo{

    width: 100%;

    display: flex;

    justify-content: space-between;

    align-items: center;

    padding: 15px 25px;

    box-sizing: border-box;

    flex-wrap: wrap;

    gap: 10px;
}

/* ========================================= */
/* CONTENEDORES */
/* ========================================= */

.info-tiempo,
.info-usuario{

    background: rgba(255,255,255,0.15);

    padding: 12px 20px;

    border-radius: 20px;

    font-weight: bold;

    font-size: 15px;

    box-shadow: 0px 4px 15px rgba(0,0,0,0.5);

    letter-spacing: 1px;

    backdrop-filter: blur(8px);

    color: white;
}

/* ========================================= */
/* TEXTO */
/* ========================================= */

.info-tiempo span,
.info-usuario span{

    margin: 0 4px;
}

/* ========================================= */
/* ETIQUETAS */
/* ========================================= */

.label{

    color: #00c6ff;

    font-weight: bold;
}

/* ========================================= */
/* RESPONSIVE */
/* ========================================= */

@media(max-width: 768px){

    .barra-tiempo{

        flex-direction: column;

        align-items: center;

        text-align: center;
    }

    .info-tiempo,
    .info-usuario{

        width: 100%;
    }
}

</style>

<%

    boolean usuarioLogueado =

            session != null

            &&

            session.getAttribute("idEmpleado") != null;

    String nombreCompleto = "";
    String sede = "";
    String turno = "";

    if(usuarioLogueado){

        try(Connection con =
                Conexion.conectar()){

            String sql =

                    "SELECT "
                    + "e.nombre_completo, "
                    + "s.nombre AS sede, "
                    + "t.nombre AS turno "
                    + "FROM empleados e "
                    + "LEFT JOIN sedes s "
                    + "ON e.id_sede = s.id "
                    + "LEFT JOIN turnos t "
                    + "ON e.id_turno = t.id "
                    + "WHERE e.id = ?";

            PreparedStatement ps =
                    con.prepareStatement(sql);

            ps.setInt(
                    1,
                    (Integer) session.getAttribute("idEmpleado")
            );

            ResultSet rs =
                    ps.executeQuery();

            if(rs.next()){

                nombreCompleto =
                        rs.getString("nombre_completo");

                sede =
                        rs.getString("sede");

                turno =
                        rs.getString("turno");
            }

            rs.close();
            ps.close();

        }catch(Exception e){

            e.printStackTrace();
        }
    }
%>

<!-- ========================================= -->
<!-- HEADER -->
<!-- ========================================= -->

<div class="barra-tiempo">

    <!-- ========================================= -->
    <!-- USUARIO -->
    <!-- ========================================= -->

    <%

        if(usuarioLogueado){
    %>

        <div class="info-usuario">

            <span class="label">

                Usuario:

            </span>

            <span>

                <%= nombreCompleto %>

            </span>

            |

            <span class="label">

                Sede:

            </span>

            <span>

                <%= sede %>

            </span>

            |

            <span class="label">

                Turno:

            </span>

            <span>

                <%= turno %>

            </span>

        </div>

    <%
        }
    %>

    <!-- ========================================= -->
    <!-- FECHA Y HORA -->
    <!-- ========================================= -->

    <div class="info-tiempo">

        <span class="label">

            Fecha:

        </span>

        <span id="fecha"></span>

        |

        <span class="label">

            Hora:

        </span>

        <span id="hora"></span>

    </div>

</div>

<script>

function actualizarFechaHora() {

    const ahora = new Date();

    const dias = [
        "domingo",
        "lunes",
        "martes",
        "miércoles",
        "jueves",
        "viernes",
        "sábado"
    ];

    const meses = [
        "enero",
        "febrero",
        "marzo",
        "abril",
        "mayo",
        "junio",
        "julio",
        "agosto",
        "septiembre",
        "octubre",
        "noviembre",
        "diciembre"
    ];

    let diaSemana =
            dias[ahora.getDay()];

    let dia =
            ahora.getDate();

    let mes =
            meses[ahora.getMonth()];

    let anio =
            ahora.getFullYear();

    let fechaTexto =

            diaSemana
            + ", "
            + dia
            + " de "
            + mes
            + " de "
            + anio;

    document.getElementById(
            "fecha"
    ).innerHTML = fechaTexto;

    let horas =
            ahora.getHours();

    let minutos =
            ahora.getMinutes()
            .toString()
            .padStart(2, '0');

    let segundos =
            ahora.getSeconds()
            .toString()
            .padStart(2, '0');

    let periodo =
            horas >= 12
            ? "p. m."
            : "a. m.";

    let horas12 =
            horas % 12 || 12;

    document.getElementById(
            "hora"
    ).innerHTML =

            horas12
            .toString()
            .padStart(2, '0')

            + ":"

            + minutos

            + ":"

            + segundos

            + " "

            + periodo;
}

setInterval(
        actualizarFechaHora,
        1000
);

actualizarFechaHora();

</script>