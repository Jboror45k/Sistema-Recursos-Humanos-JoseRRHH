package com.controlasistencia.dao;

import com.controlasistencia.util.Conexion;
import java.sql.*;

public class AsignacionTurnoDAO {

    // ===========================
    // VALIDAR EXISTENCIA
    // ===========================
    private boolean existeRegistro(Connection con, String tabla, int id) {
        String sql = "SELECT id FROM " + tabla + " WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next();

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ===========================
    // VALIDAR FECHAS
    // ===========================
    private boolean fechasValidas(String inicio, String fin) {
        return inicio != null && fin != null && inicio.compareTo(fin) <= 0;
    }

    // ===========================
    // OBTENER NOMBRE DEL TURNO
    // ===========================
    private String obtenerNombreTurno(Connection con, int idTurno) {
        String nombre = "";

        String sql = "SELECT nombre FROM turnos WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idTurno);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                nombre = rs.getString("nombre");
            }

        } catch (Exception e) {
            System.out.println("⚠ Error al obtener nombre del turno");
            e.printStackTrace();
        }

        return nombre;
    }

    // ===========================
    // OBTENER TURNO ACTUAL DEL EMPLEADO
    // ===========================
    private int obtenerTurnoActualEmpleado(Connection con, int idEmpleado) {
        int idTurnoActual = 0;

        String sql = "SELECT id_turno FROM empleados WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idEmpleado);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                idTurnoActual = rs.getInt("id_turno");
            }

        } catch (Exception e) {
            System.out.println("⚠ Error al obtener turno actual del empleado");
            e.printStackTrace();
        }

        return idTurnoActual;
    }

    // ===========================
    // OBTENER USUARIO ADMIN
    // ===========================
    private String obtenerUsuario(Connection con, int idUsuario) {
        String usuario = "ID " + idUsuario;

        String sql = "SELECT usuario FROM empleados WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                usuario = rs.getString("usuario");
            }

        } catch (Exception e) {
            System.out.println("⚠ Error al obtener usuario administrador");
            e.printStackTrace();
        }

        return usuario;
    }

    // ===========================
    // MÉTODO PRINCIPAL
    // ===========================
    public boolean asignarTurno(int idEmpleado, int idTurno, String inicio, String fin, int idUsuario) {

        boolean res = false;

        try (Connection con = Conexion.conectar()) {

            con.setAutoCommit(false);

            try {

                // ===========================
                // VALIDAR EXISTENCIA
                // ===========================
                if (!existeRegistro(con, "empleados", idEmpleado)) {
                    System.out.println("❌ Empleado no existe");
                    con.rollback();
                    return false;
                }

                if (!existeRegistro(con, "turnos", idTurno)) {
                    System.out.println("❌ Turno no existe");
                    con.rollback();
                    return false;
                }

                // ===========================
                // VALIDAR FECHAS
                // ===========================
                if (!fechasValidas(inicio, fin)) {
                    System.out.println("❌ Fechas inválidas");
                    con.rollback();
                    return false;
                }

                // ===========================
                // VALIDAR SOLAPAMIENTO
                // ===========================
                String validar =
                        "SELECT COUNT(*) AS total " +
                        "FROM asignacion_turnos " +
                        "WHERE id_empleado = ? " +
                        "AND (fecha_inicio <= ? AND fecha_fin >= ?)";

                try (PreparedStatement ps = con.prepareStatement(validar)) {
                    ps.setInt(1, idEmpleado);
                    ps.setString(2, fin);
                    ps.setString(3, inicio);

                    ResultSet rs = ps.executeQuery();

                    if (rs.next() && rs.getInt("total") > 0) {
                        System.out.println("❌ Ya tiene turno en ese rango");
                        con.rollback();
                        return false;
                    }
                }

                int idTurnoAnterior = obtenerTurnoActualEmpleado(con, idEmpleado);
                String nombreTurnoAnterior = obtenerNombreTurno(con, idTurnoAnterior);
                String nombreTurnoNuevo = obtenerNombreTurno(con, idTurno);
                String usuarioAdmin = obtenerUsuario(con, idUsuario);

                // ===========================
                // INSERTAR ASIGNACIÓN DE TURNO
                // ===========================
                String insert =
                        "INSERT INTO asignacion_turnos " +
                        "(id_empleado, id_turno, fecha_inicio, fecha_fin) " +
                        "VALUES (?, ?, ?, ?)";

                try (PreparedStatement ps = con.prepareStatement(insert)) {
                    ps.setInt(1, idEmpleado);
                    ps.setInt(2, idTurno);
                    ps.setString(3, inicio);
                    ps.setString(4, fin);

                    int filas = ps.executeUpdate();

                    if (filas <= 0) {
                        System.out.println("❌ No se insertó la asignación de turno");
                        con.rollback();
                        return false;
                    }
                }

                // ===========================
                // ACTUALIZAR TURNO ACTUAL DEL EMPLEADO
                // ===========================
                String actualizarEmpleado =
                        "UPDATE empleados " +
                        "SET id_turno = ?, usuario_modifica = ?, fecha_modificacion = NOW() " +
                        "WHERE id = ?";

                try (PreparedStatement ps = con.prepareStatement(actualizarEmpleado)) {
                    ps.setInt(1, idTurno);
                    ps.setString(2, usuarioAdmin);
                    ps.setInt(3, idEmpleado);

                    int filasEmpleado = ps.executeUpdate();

                    if (filasEmpleado <= 0) {
                        System.out.println("❌ No se actualizó el turno del empleado");
                        con.rollback();
                        return false;
                    }
                }

                // ===========================
                // BITÁCORA
                // ===========================
                String bitacora =
                        "INSERT INTO bitacora " +
                        "(id_usuario, accion, descripcion, fecha, valor_anterior, valor_nuevo, id_empleado) " +
                        "VALUES (?, ?, ?, NOW(), ?, ?, ?)";

                try (PreparedStatement ps = con.prepareStatement(bitacora)) {
                    ps.setInt(1, idUsuario);
                    ps.setString(2, "ASIGNACION TURNO");
                    ps.setString(3,
                            "Se asignó turno al empleado ID " + idEmpleado +
                            " desde " + inicio +
                            " hasta " + fin);
                    ps.setString(4, nombreTurnoAnterior);
                    ps.setString(5, nombreTurnoNuevo);
                    ps.setInt(6, idEmpleado);

                    ps.executeUpdate();
                }

                con.commit();
                res = true;

            } catch (Exception e) {
                con.rollback();
                System.out.println("❌ Error al asignar turno, se hizo rollback");
                e.printStackTrace();
                res = false;
            } finally {
                con.setAutoCommit(true);
            }

        } catch (Exception e) {
            System.out.println("❌ Error de conexión al asignar turno");
            e.printStackTrace();
        }

        return res;
    }
}