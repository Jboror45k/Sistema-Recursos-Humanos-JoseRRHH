package com.controlasistencia.servlet;

import com.controlasistencia.dao.SolicitudDAO;
import com.controlasistencia.modelo.Solicitud;
import com.controlasistencia.util.Correo;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/SolicitudServlet")
public class SolicitudServlet extends HttpServlet {

    private final SolicitudDAO dao = new SolicitudDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String tipo = request.getParameter("tipo");

        try {

            HttpSession session = request.getSession(false);

            if (session == null || session.getAttribute("id_usuario") == null) {
                response.sendRedirect("login.jsp");
                return;
            }

            int idUsuario = Integer.parseInt(
                    session.getAttribute("id_usuario").toString()
            );

            if ("cambioTurnoAdminArea".equals(tipo)) {

                List<Solicitud> lista =
                        dao.listarCambioTurnoAdminArea(idUsuario);

                request.setAttribute(
                        "solicitudesCambioTurno",
                        lista
                );

                request.getRequestDispatcher(
                        "solicitudesCambioTurnoAdminArea.jsp"
                ).forward(request, response);

                return;
            }

            if ("licenciasAdminArea".equals(tipo)) {

                List<Solicitud> lista =
                        dao.listarLicenciasAdminArea(idUsuario);

                request.setAttribute(
                        "solicitudesLicencias",
                        lista
                );

                request.getRequestDispatcher(
                        "solicitudesLicenciasAdminArea.jsp"
                ).forward(request, response);

                return;
            }

            if ("rrhh".equals(tipo)) {

                List<Solicitud> lista =
                        dao.listarSolicitudesRRHH();

                request.setAttribute(
                        "solicitudes",
                        lista
                );

                request.getRequestDispatcher(
                        "solicitudes.jsp"
                ).forward(request, response);

                return;
            }

            List<Solicitud> lista = dao.listar();

            request.setAttribute(
                    "solicitudes",
                    lista
            );

            request.getRequestDispatcher(
                    "solicitudes.jsp"
            ).forward(request, response);

        } catch (Exception e) {

            e.printStackTrace();

            response.sendRedirect(
                    "menuAdminArea.jsp"
            );
        }
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        String modulo = request.getParameter("modulo");

        try {

            HttpSession session =
                    request.getSession(false);

            if (session == null ||
                    session.getAttribute("id_usuario") == null) {

                response.sendRedirect("login.jsp");
                return;
            }

            int idUsuario = Integer.parseInt(
                    session.getAttribute("id_usuario").toString()
            );

            String accion =
                    request.getParameter("accion");

            String accionGeneral =
                    request.getParameter("accionGeneral");

            if ("guardar".equals(accionGeneral)) {

                redirigirSegunModulo(
                        response,
                        modulo,
                        "msg=nohaycambios"
                );

                return;
            }

            if (accion == null ||
                    accion.trim().isEmpty()) {

                redirigirSegunModulo(
                        response,
                        modulo,
                        "error=accion"
                );

                return;
            }

            String[] partes = accion.split("_");

            if (partes.length != 2) {

                redirigirSegunModulo(
                        response,
                        modulo,
                        "error=formato"
                );

                return;
            }

            String accionReal = partes[0];

            int idSolicitud =
                    Integer.parseInt(partes[1]);

            int idEstado = 0;

            // ==================================================
            // CAMBIO TURNO ADMIN AREA
            // ==================================================

            if ("cambioTurnoAdminArea".equals(modulo)) {

                if (!dao.solicitudPerteneceAJefe(
                        idSolicitud,
                        idUsuario
                )) {

                    redirigirSegunModulo(
                            response,
                            modulo,
                            "error=permiso"
                    );

                    return;
                }

                boolean esAsignado =
                        dao.esAdminAsignado(
                                idSolicitud,
                                idUsuario
                        );

                /*
                    SOLO el admin asignado
                    puede gestionar
                 */
                if (!esAsignado) {

                    redirigirSegunModulo(
                            response,
                            modulo,
                            "error=permiso"
                    );

                    return;
                }

                if ("aprobar".equals(accionReal)) {

                    idEstado = 6;

                } else if ("rechazar".equals(accionReal)) {

                    idEstado = 5;

                } else {

                    redirigirSegunModulo(
                            response,
                            modulo,
                            "error=accion"
                    );

                    return;
                }

            }

            // ==================================================
            // LICENCIAS ADMIN AREA
            // ==================================================

            else if ("licenciasAdminArea".equals(modulo)) {

                if (!dao.solicitudPerteneceAJefe(
                        idSolicitud,
                        idUsuario
                )) {

                    redirigirSegunModulo(
                            response,
                            modulo,
                            "error=permiso"
                    );

                    return;
                }

                boolean esAsignado =
                        dao.esAdminAsignado(
                                idSolicitud,
                                idUsuario
                        );

                /*
                    SOLO el admin asignado
                    puede gestionar
                 */
                if (!esAsignado) {

                    redirigirSegunModulo(
                            response,
                            modulo,
                            "error=permiso"
                    );

                    return;
                }

                if ("aprobar".equals(accionReal)) {

                    idEstado = 6;

                } else if ("rechazar".equals(accionReal)) {

                    idEstado = 5;

                } else {

                    redirigirSegunModulo(
                            response,
                            modulo,
                            "error=accion"
                    );

                    return;
                }
            }

            // ==================================================
            // RRHH
            // ==================================================

            else if ("rrhh".equals(modulo)) {

                if ("aprobar".equals(accionReal)) {

                    idEstado = 4;

                } else if ("rechazar".equals(accionReal)) {

                    idEstado = 5;

                } else {

                    redirigirSegunModulo(
                            response,
                            modulo,
                            "error=accion"
                    );

                    return;
                }
            }

            // ==================================================
            // CU1
            // ==================================================

            else if ("cu1".equals(modulo)) {

                if ("aprobar".equals(accionReal)) {

                    idEstado = 4;

                } else if ("rechazar".equals(accionReal)) {

                    idEstado = 5;

                } else {

                    redirigirSegunModulo(
                            response,
                            modulo,
                            "error=accion"
                    );

                    return;
                }
            }

            // ==================================================
            // MODULO INVALIDO
            // ==================================================

            else {

                redirigirSegunModulo(
                        response,
                        modulo,
                        "error=modulo"
                );

                return;
            }

            // ==================================================
            // CAMBIAR ESTADO
            // ==================================================

            boolean ok =
                    dao.cambiarEstado(
                            idSolicitud,
                            idEstado,
                            idUsuario
                    );

            if (ok) {

                /*
                    Cuando RRHH aprueba finalmente,
                    se suspende automáticamente
                    si el tipo aplica
                 */
                if ("rrhh".equals(modulo)
                        && "aprobar".equals(accionReal)) {

                    dao.suspenderEmpleadoPorSolicitud(
                            idSolicitud
                    );
                }

                enviarCorreoSegunAccion(
                        idSolicitud,
                        modulo,
                        accionReal
                );

                if ("aprobar".equals(accionReal)) {

                    redirigirSegunModulo(
                            response,
                            modulo,
                            "ok=aprobado"
                    );

                } else {

                    redirigirSegunModulo(
                            response,
                            modulo,
                            "ok=rechazado"
                    );
                }

            } else {

                redirigirSegunModulo(
                        response,
                        modulo,
                        "error=gestionada"
                );
            }

        } catch (NumberFormatException e) {

            redirigirSegunModulo(
                    response,
                    modulo,
                    "error=formato"
            );

        } catch (Exception e) {

            e.printStackTrace();

            redirigirSegunModulo(
                    response,
                    modulo,
                    "error=sistema"
            );
        }
    }

    private void enviarCorreoSegunAccion(
            int idSolicitud,
            String modulo,
            String accionReal
    ) {

        try {

            String correo =
                    dao.obtenerCorreoPorSolicitud(
                            idSolicitud
                    );

            String nombre =
                    dao.obtenerNombreEmpleadoPorSolicitud(
                            idSolicitud
                    );

            String tipoSolicitud =
                    dao.obtenerTipoSolicitud(
                            idSolicitud
                    );

            if (correo == null ||
                    correo.trim().isEmpty()) {

                return;
            }

            String asunto = "";
            String html = "";

            if ("cambioTurnoAdminArea".equals(modulo)) {

                if ("aprobar".equals(accionReal)) {

                    asunto = "Solicitud enviada a RRHH";

                    html =
                            "<h3>Hola, " + nombre + "</h3>"
                            + "<p>Tu solicitud de <b>cambio de turno</b> fue revisada por el Administrador de Área y ahora está <b>pendiente de RRHH</b>.</p>"
                            + "<p>Revisa el sistema para más detalles.</p>";

                } else if ("rechazar".equals(accionReal)) {

                    asunto =
                            "Solicitud de cambio de turno rechazada";

                    html =
                            "<h3>Hola, " + nombre + "</h3>"
                            + "<p>Tu solicitud de <b>cambio de turno</b> ha sido <b>rechazada</b> por el Administrador de Área.</p>"
                            + "<p>Revisa el sistema para más detalles.</p>";
                }
            }

            if ("licenciasAdminArea".equals(modulo)) {

                if ("aprobar".equals(accionReal)) {

                    asunto = "Solicitud enviada a RRHH";

                    html =
                            "<h3>Hola, " + nombre + "</h3>"
                            + "<p>Tu solicitud de <b>" + tipoSolicitud + "</b> fue revisada por el Administrador de Área y ahora está <b>pendiente de RRHH</b>.</p>"
                            + "<p>Revisa el sistema para más detalles.</p>";

                } else if ("rechazar".equals(accionReal)) {

                    asunto = "Solicitud rechazada";

                    html =
                            "<h3>Hola, " + nombre + "</h3>"
                            + "<p>Tu solicitud de <b>" + tipoSolicitud + "</b> ha sido <b>rechazada</b> por el Administrador de Área.</p>"
                            + "<p>Revisa el sistema para más detalles.</p>";
                }
            }

            if ("rrhh".equals(modulo)) {

                if ("aprobar".equals(accionReal)) {

                    asunto =
                            "Solicitud aprobada por RRHH";

                    html =
                            "<h3>Hola, " + nombre + "</h3>"
                            + "<p>Tu solicitud de <b>" + tipoSolicitud + "</b> ha sido <b>aprobada por RRHH</b>.</p>"
                            + "<p>Si corresponde a vacaciones, permiso, IGSS, licencia, suspensión u otros, tu usuario quedará temporalmente inactivo durante el periodo aprobado.</p>"
                            + "<p>Revisa el sistema para más detalles.</p>";

                } else if ("rechazar".equals(accionReal)) {

                    asunto =
                            "Solicitud rechazada por RRHH";

                    html =
                            "<h3>Hola, " + nombre + "</h3>"
                            + "<p>Tu solicitud de <b>" + tipoSolicitud + "</b> ha sido <b>rechazada por RRHH</b>.</p>"
                            + "<p>Revisa el sistema para más detalles.</p>";
                }
            }

            if ("cu1".equals(modulo)) {

                if ("aprobar".equals(accionReal)) {

                    asunto = "Solicitud aprobada";

                    html =
                            "<h3>Hola, " + nombre + "</h3>"
                            + "<p>Tu solicitud de <b>" + tipoSolicitud + "</b> ha sido <b>aprobada</b>.</p>"
                            + "<p>Revisa el sistema para más detalles.</p>";

                } else if ("rechazar".equals(accionReal)) {

                    asunto = "Solicitud rechazada";

                    html =
                            "<h3>Hola, " + nombre + "</h3>"
                            + "<p>Tu solicitud de <b>" + tipoSolicitud + "</b> ha sido <b>rechazada</b>.</p>"
                            + "<p>Revisa el sistema para más detalles.</p>";
                }
            }

            if (!asunto.isEmpty()
                    && !html.isEmpty()) {

                Correo.enviar(
                        correo,
                        asunto,
                        html
                );
            }

        } catch (Exception e) {

            System.out.println(
                    "Error al enviar correo desde SolicitudServlet"
            );

            e.printStackTrace();
        }
    }

    private void redirigirSegunModulo(
            HttpServletResponse response,
            String modulo,
            String parametro
    ) throws IOException {

        if ("cambioTurnoAdminArea".equals(modulo)) {

            response.sendRedirect(
                    "SolicitudServlet?tipo=cambioTurnoAdminArea&"
                    + parametro
            );

            return;
        }

        if ("licenciasAdminArea".equals(modulo)) {

            response.sendRedirect(
                    "SolicitudServlet?tipo=licenciasAdminArea&"
                    + parametro
            );

            return;
        }

        if ("rrhh".equals(modulo)) {

            response.sendRedirect(
                    "SolicitudServlet?tipo=rrhh&"
                    + parametro
            );

            return;
        }

        if ("cu1".equals(modulo)) {

            response.sendRedirect(
                    "SolicitudServlet?" + parametro
            );

            return;
        }

        response.sendRedirect(
                "SolicitudServlet?" + parametro
        );
    }
}