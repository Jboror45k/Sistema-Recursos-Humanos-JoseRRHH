package com.controlasistencia.servlet;

import com.controlasistencia.util.Conexion;
import com.controlasistencia.modelo.Empleado;
import com.controlasistencia.dao.EmpleadoDAO;
import java.io.IOException;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/EmpleadoServlet")
public class EmpleadoServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        try {

            String dpi = request.getParameter("dpi");
            String nombre = request.getParameter("nombre");
            String usuario = request.getParameter("usuario");
            String correo = request.getParameter("correo");
            String password = request.getParameter("password");

            String sedeStr = request.getParameter("id_sede");
            String areaStr = request.getParameter("id_area");
            String turnoStr = request.getParameter("id_turno");
            String estadoStr = request.getParameter("id_estado");

            // EVITAR NULL Y QUITAR ESPACIOS
            dpi = dpi != null ? dpi.trim() : "";
            nombre = nombre != null ? nombre.trim() : "";
            usuario = usuario != null ? usuario.trim() : "";
            correo = correo != null ? correo.trim() : "";
            password = password != null ? password.trim() : "";

            sedeStr = sedeStr != null ? sedeStr.trim() : "";
            areaStr = areaStr != null ? areaStr.trim() : "";
            turnoStr = turnoStr != null ? turnoStr.trim() : "";
            estadoStr = estadoStr != null ? estadoStr.trim() : "";

            // VALIDAR CAMPOS VACÍOS
            if (dpi.isEmpty()
                    || nombre.isEmpty()
                    || usuario.isEmpty()
                    || correo.isEmpty()
                    || password.isEmpty()
                    || sedeStr.isEmpty()
                    || areaStr.isEmpty()
                    || turnoStr.isEmpty()
                    || estadoStr.isEmpty()) {

                response.sendRedirect("agregarEmpleado.jsp?error=campos");
                return;
            }

            // VALIDAR QUE EL DPI SOLO TENGA NÚMEROS
            if (!dpi.matches("[0-9]+")) {

                response.sendRedirect("agregarEmpleado.jsp?error=dpi_incompleto");
                return;
            }

            // VALIDAR DPI EXACTAMENTE DE 13 DÍGITOS
            if (dpi.length() != 13) {

                response.sendRedirect("agregarEmpleado.jsp?error=dpi_incompleto");
                return;
            }

            int idSede = Integer.parseInt(sedeStr);
            int idArea = Integer.parseInt(areaStr);
            int idTurno = Integer.parseInt(turnoStr);
            int idEstado = Integer.parseInt(estadoStr);

            /*
                IMPORTANTE:
                El usuario se crea SIN ROL.

                RRHH debe asignar el rol después
                desde gestión de roles.
            */
            Integer idRol = null;

            EmpleadoDAO dao = new EmpleadoDAO();

            if (dao.existeUsuario(usuario)) {

                response.sendRedirect("agregarEmpleado.jsp?error=usuario");
                return;
            }

            if (dao.existeDpi(dpi)) {

                response.sendRedirect("agregarEmpleado.jsp?error=dpi");
                return;
            }

            if (dao.existeCorreo(correo)) {

                response.sendRedirect("agregarEmpleado.jsp?error=correo");
                return;
            }

            Empleado emp = new Empleado();

            emp.setDpi(dpi);
            emp.setNombre(nombre);
            emp.setUsuario(usuario);
            emp.setCorreo(correo);
            emp.setPassword(password);

            /*
                SOLO asignar rol si existe.
                Si es NULL, el usuario no podrá ingresar
                hasta que RRHH le asigne uno.
            */
            if (idRol != null) {
                emp.setIdRol(idRol);
            }

            emp.setIdSede(idSede);
            emp.setIdArea(idArea);
            emp.setIdTurno(idTurno);
            emp.setIdEstado(idEstado);

            boolean resultado = dao.registrar(emp);

            if (resultado) {

                try (Connection con = Conexion.conectar()) {

                    String sqlBitacora =
                            "INSERT INTO bitacora "
                            + "(id_usuario, accion, descripcion, fecha) "
                            + "VALUES (?,?,?,NOW())";

                    PreparedStatement ps =
                            con.prepareStatement(sqlBitacora);

                    Integer idUsuario =
                            (Integer) request.getSession()
                                    .getAttribute("id_usuario");

                    if (idUsuario == null) {
                        idUsuario = 0;
                    }

                    ps.setInt(1, idUsuario);

                    ps.setString(
                            2,
                            "INSERT"
                    );

                    ps.setString(
                            3,
                            "Registro de empleado SIN ROL asignado: "
                            + usuario
                            + " | DPI: " + dpi
                            + " | Sede ID: " + idSede
                            + " | Área ID: " + idArea
                            + " | Turno ID: " + idTurno
                    );

                    ps.executeUpdate();

                } catch (Exception e) {

                    System.out.println(
                            "⚠ Error en bitácora, no afecta el sistema"
                    );

                    e.printStackTrace();
                }

                response.sendRedirect("usuarios.jsp?ok=1");

            } else {

                response.sendRedirect("agregarEmpleado.jsp?error=dao");
            }

        } catch (NumberFormatException e) {

            System.out.println(
                    "❌ Error en números (sede/area/turno/estado)"
            );

            response.sendRedirect("agregarEmpleado.jsp?error=formato");

        } catch (Exception e) {

            e.printStackTrace();

            response.sendRedirect("agregarEmpleado.jsp?error=general");
        }
    }
}