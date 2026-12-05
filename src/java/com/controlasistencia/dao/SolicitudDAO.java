package com.controlasistencia.dao;

import com.controlasistencia.util.Conexion;
import com.controlasistencia.modelo.Solicitud;
import java.sql.*;
import java.util.*;

public class SolicitudDAO {

    public List<Solicitud> listar() {

        List<Solicitud> lista = new ArrayList<>();

        String sql =
            "SELECT s.id, e.usuario, e.nombre_completo, IFNULL(e.id_turno, 0) AS id_turno_empleado, " +
            "ts.nombre AS tipo, es.nombre AS estado, " +
            "CONCAT_WS(' | ', " +
            "NULLIF(s.motivo, ''), " +
            "CASE WHEN s.id_sede_nueva IS NOT NULL THEN CONCAT('Nueva sede: ', IFNULL(sn.nombre, 'N/A')) END, " +
            "CASE WHEN s.id_area_nueva IS NOT NULL THEN CONCAT('Nueva área: ', IFNULL(an.nombre, 'N/A')) END, " +
            "CASE WHEN s.turno_nuevo IS NOT NULL THEN CONCAT('Nuevo turno: ', IFNULL(tn.nombre, 'N/A')) END, " +
            "CASE WHEN s.puesto_solicitado IS NOT NULL AND s.puesto_solicitado <> '' THEN CONCAT('Puesto solicitado: ', s.puesto_solicitado) END " +
            ") AS motivo, " +
            "s.fecha_inicio, s.fecha_fin, s.admin_asignado " +
            "FROM solicitudes s " +
            "LEFT JOIN empleados e ON s.id_empleado = e.id " +
            "LEFT JOIN tipo_solicitud ts ON s.id_tipo = ts.id " +
            "LEFT JOIN estados es ON s.id_estado = es.id " +
            "LEFT JOIN sedes sn ON s.id_sede_nueva = sn.id " +
            "LEFT JOIN areas an ON s.id_area_nueva = an.id " +
            "LEFT JOIN turnos tn ON s.turno_nuevo = tn.id " +
            "ORDER BY s.id DESC";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Solicitud s = cargarSolicitud(rs);
                lista.add(s);
            }

        } catch (Exception e) {
            System.out.println("Error al listar solicitudes");
            e.printStackTrace();
        }

        return lista;
    }

    public List<Solicitud> listarCambioTurnoAdminArea(int idJefe) {

        List<Solicitud> lista = new ArrayList<>();

        String sql =
            "SELECT s.id, e.usuario, e.nombre_completo, IFNULL(e.id_turno, 0) AS id_turno_empleado, " +
            "ts.nombre AS tipo, es.nombre AS estado, " +
            "CONCAT_WS(' | ', NULLIF(s.motivo, '')) AS motivo, " +
            "s.fecha_inicio, s.fecha_fin, s.admin_asignado " +
            "FROM solicitudes s " +
            "INNER JOIN empleados e ON s.id_empleado = e.id " +
            "INNER JOIN empleados jefe ON jefe.id = ? " +
            "LEFT JOIN tipo_solicitud ts ON s.id_tipo = ts.id " +
            "LEFT JOIN estados es ON s.id_estado = es.id " +
            "WHERE LOWER(ts.nombre) LIKE '%cambio%' " +
            "AND LOWER(ts.nombre) LIKE '%turno%' " +
            "AND s.id_estado = 3 " +
            "AND e.id_sede = jefe.id_sede " +
            "AND e.id_area = jefe.id_area " +
            "AND e.id_turno = jefe.id_turno " +
            "AND e.id <> jefe.id " +
            "ORDER BY s.id DESC";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idJefe);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Solicitud s = cargarSolicitud(rs);
                    lista.add(s);
                }
            }

        } catch (Exception e) {
            System.out.println("Error al listar solicitudes de cambio de turno por jefe");
            e.printStackTrace();
        }

        return lista;
    }

    public List<Solicitud> listarLicenciasAdminArea(int idJefe) {

        List<Solicitud> lista = new ArrayList<>();

        String sql =
            "SELECT s.id, e.usuario, e.nombre_completo, IFNULL(e.id_turno, 0) AS id_turno_empleado, " +
            "ts.nombre AS tipo, es.nombre AS estado, " +
            "CONCAT_WS(' | ', " +
            "NULLIF(s.motivo, ''), " +
            "CASE WHEN s.id_sede_nueva IS NOT NULL THEN CONCAT('Nueva sede: ', IFNULL(sn.nombre, 'N/A')) END, " +
            "CASE WHEN s.id_area_nueva IS NOT NULL THEN CONCAT('Nueva área: ', IFNULL(an.nombre, 'N/A')) END " +
            ") AS motivo, " +
            "s.fecha_inicio, s.fecha_fin, s.admin_asignado " +
            "FROM solicitudes s " +
            "INNER JOIN empleados e ON s.id_empleado = e.id " +
            "INNER JOIN empleados jefe ON jefe.id = ? " +
            "LEFT JOIN tipo_solicitud ts ON s.id_tipo = ts.id " +
            "LEFT JOIN estados es ON s.id_estado = es.id " +
            "LEFT JOIN sedes sn ON s.id_sede_nueva = sn.id " +
            "LEFT JOIN areas an ON s.id_area_nueva = an.id " +
            "WHERE s.id_estado = 3 " +
            "AND e.id_sede = jefe.id_sede " +
            "AND e.id_area = jefe.id_area " +
            "AND e.id_turno = jefe.id_turno " +
            "AND e.id <> jefe.id " +
            "AND (LOWER(ts.nombre) LIKE '%licencia%' " +
            "OR LOWER(ts.nombre) LIKE '%vacacion%' " +
            "OR LOWER(ts.nombre) LIKE '%permiso%' " +
            "OR LOWER(ts.nombre) LIKE '%igss%' " +
            "OR LOWER(ts.nombre) LIKE '%suspension%' " +
            "OR LOWER(ts.nombre) LIKE '%otros%' " +
            "OR LOWER(ts.nombre) LIKE '%traslado%') " +
            "ORDER BY s.id DESC";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idJefe);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Solicitud s = cargarSolicitud(rs);
                    lista.add(s);
                }
            }

        } catch (Exception e) {
            System.out.println("Error al listar solicitudes de licencias, vacaciones y traslados por jefe");
            e.printStackTrace();
        }

        return lista;
    }

    public List<Solicitud> listarSolicitudesRRHH() {

        List<Solicitud> lista = new ArrayList<>();

        String sql =
            "SELECT s.id, e.usuario, e.nombre_completo, IFNULL(e.id_turno, 0) AS id_turno_empleado, " +
            "ts.nombre AS tipo, es.nombre AS estado, " +
            "CONCAT_WS(' | ', " +
            "NULLIF(s.motivo, ''), " +
            "CASE WHEN s.id_sede_nueva IS NOT NULL THEN CONCAT('Nueva sede: ', IFNULL(sn.nombre, 'N/A')) END, " +
            "CASE WHEN s.id_area_nueva IS NOT NULL THEN CONCAT('Nueva área: ', IFNULL(an.nombre, 'N/A')) END, " +
            "CASE WHEN s.turno_nuevo IS NOT NULL THEN CONCAT('Nuevo turno: ', IFNULL(tn.nombre, 'N/A')) END, " +
            "CASE WHEN s.puesto_solicitado IS NOT NULL AND s.puesto_solicitado <> '' THEN CONCAT('Puesto solicitado: ', s.puesto_solicitado) END " +
            ") AS motivo, " +
            "s.fecha_inicio, s.fecha_fin, s.admin_asignado " +
            "FROM solicitudes s " +
            "LEFT JOIN empleados e ON s.id_empleado = e.id " +
            "LEFT JOIN tipo_solicitud ts ON s.id_tipo = ts.id " +
            "LEFT JOIN estados es ON s.id_estado = es.id " +
            "LEFT JOIN sedes sn ON s.id_sede_nueva = sn.id " +
            "LEFT JOIN areas an ON s.id_area_nueva = an.id " +
            "LEFT JOIN turnos tn ON s.turno_nuevo = tn.id " +
            "WHERE s.id_estado = 6 " +
            "ORDER BY s.id DESC";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Solicitud s = cargarSolicitud(rs);
                lista.add(s);
            }

        } catch (Exception e) {
            System.out.println("Error al listar solicitudes RRHH");
            e.printStackTrace();
        }

        return lista;
    }

    public List<Solicitud> listarSolicitudesRRHHPorTurno(int idTurno) {

        List<Solicitud> lista = new ArrayList<>();

        String sql =
            "SELECT s.id, e.usuario, e.nombre_completo, IFNULL(e.id_turno, 0) AS id_turno_empleado, " +
            "ts.nombre AS tipo, es.nombre AS estado, " +
            "CONCAT_WS(' | ', " +
            "NULLIF(s.motivo, ''), " +
            "CASE WHEN s.id_sede_nueva IS NOT NULL THEN CONCAT('Nueva sede: ', IFNULL(sn.nombre, 'N/A')) END, " +
            "CASE WHEN s.id_area_nueva IS NOT NULL THEN CONCAT('Nueva área: ', IFNULL(an.nombre, 'N/A')) END, " +
            "CASE WHEN s.turno_nuevo IS NOT NULL THEN CONCAT('Nuevo turno: ', IFNULL(tn.nombre, 'N/A')) END, " +
            "CASE WHEN s.puesto_solicitado IS NOT NULL AND s.puesto_solicitado <> '' THEN CONCAT('Puesto solicitado: ', s.puesto_solicitado) END " +
            ") AS motivo, " +
            "s.fecha_inicio, s.fecha_fin, s.admin_asignado " +
            "FROM solicitudes s " +
            "INNER JOIN empleados e ON s.id_empleado = e.id " +
            "LEFT JOIN tipo_solicitud ts ON s.id_tipo = ts.id " +
            "LEFT JOIN estados es ON s.id_estado = es.id " +
            "LEFT JOIN sedes sn ON s.id_sede_nueva = sn.id " +
            "LEFT JOIN areas an ON s.id_area_nueva = an.id " +
            "LEFT JOIN turnos tn ON s.turno_nuevo = tn.id " +
            "WHERE s.id_estado = 6 " +
            "AND e.id_turno = ? " +
            "ORDER BY s.id DESC";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idTurno);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Solicitud s = cargarSolicitud(rs);
                    lista.add(s);
                }
            }

        } catch (Exception e) {
            System.out.println("Error al listar solicitudes RRHH por turno");
            e.printStackTrace();
        }

        return lista;
    }

    public boolean solicitudPerteneceATurno(int idSolicitud, int idTurno) {

        String sql =
            "SELECT s.id " +
            "FROM solicitudes s " +
            "INNER JOIN empleados e ON s.id_empleado = e.id " +
            "WHERE s.id = ? " +
            "AND s.id_estado = 6 " +
            "AND e.id_turno = ?";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idSolicitud);
            ps.setInt(2, idTurno);

            ResultSet rs = ps.executeQuery();
            boolean existe = rs.next();

rs.close();

return existe;

        } catch (Exception e) {
            System.out.println("Error al validar solicitud por turno de RRHH");
            e.printStackTrace();
            return false;
        }
    }

    public boolean solicitudPerteneceAJefe(int idSolicitud, int idJefe) {

        String sql =
            "SELECT s.id " +
            "FROM solicitudes s " +
            "INNER JOIN empleados e ON s.id_empleado = e.id " +
            "INNER JOIN empleados jefe ON jefe.id = ? " +
            "WHERE s.id = ? " +
            "AND e.id_sede = jefe.id_sede " +
            "AND e.id_area = jefe.id_area " +
            "AND e.id_turno = jefe.id_turno " +
            "AND e.id <> jefe.id";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idJefe);
            ps.setInt(2, idSolicitud);

            ResultSet rs = ps.executeQuery();
            boolean existe = rs.next();

rs.close();

return existe;

        } catch (Exception e) {
            System.out.println("Error al validar permisos del jefe");
            e.printStackTrace();
            return false;
        }
    }

    private boolean existeEstado(Connection con, int idEstado) {
        String sql = "SELECT id FROM estados WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idEstado);
            ResultSet rs = ps.executeQuery();
            boolean existe = rs.next();

rs.close();

return existe;

        } catch (Exception e) {
            return false;
        }
    }

    private boolean jefeTieneEmpleadosACargo(Connection con, int idJefe, int idSede, int idArea, int idTurno) throws SQLException {

        String sql =
            "SELECT COUNT(*) AS total " +
            "FROM empleados " +
            "WHERE id_sede = ? " +
            "AND id_area = ? " +
            "AND id_turno = ? " +
            "AND id_estado = 1 " +
            "AND id <> ? " +
            "AND id_rol <> 2";

        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, idSede);
        ps.setInt(2, idArea);
        ps.setInt(3, idTurno);
        ps.setInt(4, idJefe);

        ResultSet rs = ps.executeQuery();

        boolean existe = false;

if (rs.next()) {
    existe = rs.getInt("total") > 0;
}

rs.close();
ps.close();

return existe;

    }

    private boolean existeJefeEnDestino(Connection con, int idJefe, int idSedeNueva, int idAreaNueva, int idTurnoNuevo) throws SQLException {

        String sql =
            "SELECT COUNT(*) AS total " +
            "FROM empleados " +
            "WHERE id_rol = 2 " +
            "AND id_estado = 1 " +
            "AND id_sede = ? " +
            "AND id_area = ? " +
            "AND id_turno = ? " +
            "AND id <> ?";

        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, idSedeNueva);
        ps.setInt(2, idAreaNueva);
        ps.setInt(3, idTurnoNuevo);
        ps.setInt(4, idJefe);

        ResultSet rs = ps.executeQuery();

        boolean existe = false;

if (rs.next()) {
    existe = rs.getInt("total") > 0;
}

rs.close();
ps.close();

return existe;

    }

    public boolean cambiarEstado(int idSolicitud, int idEstado, int idUsuario) {

        try (Connection con = Conexion.conectar()) {

            con.setAutoCommit(false);

            try {

                if (!existeEstado(con, idEstado)) {
                    System.out.println("Estado no válido");
                    con.rollback();
                    return false;
                }


                int idEmpleado = 0;
                int idTipoSolicitud = 0;
                int idRolEmpleado = 0;

                Integer turnoNuevo = null;
                Integer sedeNueva = null;
                Integer areaNueva = null;

                int sedeActual = 0;
                int areaActual = 0;
                int turnoActual = 0;

                String puestoSolicitado = "";
                String fechaSolicitud = "";
                String estadoAnterior = "";
                String estadoNuevo = "";
                String tipoSolicitud = "";
                String nombreEmpleado = "";

                String sqlDatos =
                    "SELECT s.id_empleado, s.id_tipo, s.turno_nuevo, s.fecha_inicio, " +
                    "s.id_sede_nueva, s.id_area_nueva, s.puesto_solicitado, " +
                    "es.nombre AS estado_anterior, ts.nombre AS tipo_solicitud, " +
                    "e.nombre_completo, e.id_rol, e.id_sede AS sede_actual, e.id_area AS area_actual, e.id_turno AS turno_actual " +
                    "FROM solicitudes s " +
                    "LEFT JOIN estados es ON s.id_estado = es.id " +
                    "LEFT JOIN tipo_solicitud ts ON s.id_tipo = ts.id " +
                    "LEFT JOIN empleados e ON s.id_empleado = e.id " +
                    "WHERE s.id = ?";

                PreparedStatement ps1 = con.prepareStatement(sqlDatos);
                ps1.setInt(1, idSolicitud);
                ResultSet rs1 = ps1.executeQuery();

                if (rs1.next()) {
                    idEmpleado = rs1.getInt("id_empleado");
                    idTipoSolicitud = rs1.getInt("id_tipo");
                    idRolEmpleado = rs1.getInt("id_rol");

                    Object turnoObj = rs1.getObject("turno_nuevo");
                    if (turnoObj != null) {
                        turnoNuevo = ((Number) turnoObj).intValue();
                    }

                    Object sedeObj = rs1.getObject("id_sede_nueva");
                    if (sedeObj != null) {
                        sedeNueva = ((Number) sedeObj).intValue();
                    }

                    Object areaObj = rs1.getObject("id_area_nueva");
                    if (areaObj != null) {
                        areaNueva = ((Number) areaObj).intValue();
                    }

                    sedeActual = rs1.getInt("sede_actual");
                    areaActual = rs1.getInt("area_actual");
                    turnoActual = rs1.getInt("turno_actual");

                    puestoSolicitado = rs1.getString("puesto_solicitado");
                    if (puestoSolicitado == null) {
                        puestoSolicitado = "";
                    }

                    fechaSolicitud = rs1.getString("fecha_inicio");
                    estadoAnterior = rs1.getString("estado_anterior");

if (estadoAnterior == null) {
    estadoAnterior = "";
}

tipoSolicitud = rs1.getString("tipo_solicitud");

if (tipoSolicitud == null) {
    tipoSolicitud = "";
}

nombreEmpleado = rs1.getString("nombre_completo");

if (nombreEmpleado == null) {
    nombreEmpleado = "";
}
                } else {
                    System.out.println("No se encontró la solicitud");
                    con.rollback();
                    return false;
                }
                rs1.close();
                ps1.close();
                String sqlEstadoNuevo = "SELECT nombre FROM estados WHERE id = ?";
                PreparedStatement psEstado = con.prepareStatement(sqlEstadoNuevo);
                psEstado.setInt(1, idEstado);
                ResultSet rsEstado = psEstado.executeQuery();

                if (rsEstado.next()) {
                    estadoNuevo = rsEstado.getString("nombre");
                }
                rsEstado.close();
                psEstado.close();
                if (idEstado == 4 && idTipoSolicitud == 11) {

                    if (idRolEmpleado != 2) {
                        System.out.println("La solicitud tipo 11 solo aplica para AdminArea");
                        con.rollback();
                        return false;
                    }

                    if (sedeNueva == null || areaNueva == null || turnoNuevo == null) {
                        System.out.println("Faltan datos nuevos para cambio de asignación AdminArea");
                        con.rollback();
                        return false;
                    }

                    if (jefeTieneEmpleadosACargo(con, idEmpleado, sedeActual, areaActual, turnoActual)) {
                        System.out.println("No se puede aprobar. Este AdminArea todavía tiene empleados asignados.");
                        con.rollback();
                        return false;
                    }

                    if (existeJefeEnDestino(con, idEmpleado, sedeNueva, areaNueva, turnoNuevo)) {
                        System.out.println("No se puede aprobar. Ya existe un jefe en la sede, área y turno destino.");
                        con.rollback();
                        return false;
                    }
                }

                String sqlUpdate =
    "UPDATE solicitudes " +
    "SET id_estado = ? " +
    "WHERE id = ? " +
    "AND id_estado IN (3,6)";
                PreparedStatement ps2 = con.prepareStatement(sqlUpdate);
                ps2.setInt(1, idEstado);
                ps2.setInt(2, idSolicitud);

                int filas = ps2.executeUpdate();
                ps2.close();
                if (filas <= 0) {
                    con.rollback();
                    return false;
                }

                if (idEstado == 4) {

                    if (idTipoSolicitud == 6 && turnoNuevo != null) {

                        String sqlAsignacion =
                            "UPDATE asignacion_turnos " +
                            "SET id_turno = ? " +
                            "WHERE id_empleado = ? " +
                            "AND ? BETWEEN fecha_inicio AND fecha_fin";

                        PreparedStatement psAsignacion = con.prepareStatement(sqlAsignacion);
                        psAsignacion.setInt(1, turnoNuevo);
                        psAsignacion.setInt(2, idEmpleado);
                        psAsignacion.setString(3, fechaSolicitud);

                        int filasAsignacion = psAsignacion.executeUpdate();
                        psAsignacion.close();
                        if (filasAsignacion <= 0) {
                            System.out.println("No se actualizó asignacion_turnos, se actualizará empleados");
                        }

                        String sqlEmpleado =
                            "UPDATE empleados SET id_turno = ?, fecha_modificacion = NOW() WHERE id = ?";

                        PreparedStatement psEmpleado = con.prepareStatement(sqlEmpleado);
                        psEmpleado.setInt(1, turnoNuevo);
                        psEmpleado.setInt(2, idEmpleado);
                        psEmpleado.executeUpdate();
                        psEmpleado.close();
                    }

                    if (idTipoSolicitud == 8 && sedeNueva != null) {

                        String sqlEmpleado =
                            "UPDATE empleados SET id_sede = ?, fecha_modificacion = NOW() WHERE id = ?";

                        PreparedStatement psEmpleado = con.prepareStatement(sqlEmpleado);
                        psEmpleado.setInt(1, sedeNueva);
                        psEmpleado.setInt(2, idEmpleado);
                        psEmpleado.executeUpdate();
                        psEmpleado.close();
                    }

                    if (idTipoSolicitud == 9 && areaNueva != null) {

                        String sqlEmpleado =
                            "UPDATE empleados SET id_area = ?, fecha_modificacion = NOW() WHERE id = ?";

                        PreparedStatement psEmpleado = con.prepareStatement(sqlEmpleado);
                        psEmpleado.setInt(1, areaNueva);
                        psEmpleado.setInt(2, idEmpleado);
                        psEmpleado.executeUpdate();
                        psEmpleado.close();
                    }

                    if (idTipoSolicitud == 10) {
                        System.out.println("Ascenso aprobado. RRHH debe asignar el nuevo rol/puesto desde Gestión de Roles.");
                    }

                    if (idTipoSolicitud == 11 && sedeNueva != null && areaNueva != null && turnoNuevo != null) {

                        String sqlEmpleado =
                            "UPDATE empleados " +
                            "SET id_sede = ?, id_area = ?, id_turno = ?, fecha_modificacion = NOW() " +
                            "WHERE id = ? AND id_rol = 2";

                        PreparedStatement psEmpleado = con.prepareStatement(sqlEmpleado);
                        psEmpleado.setInt(1, sedeNueva);
                        psEmpleado.setInt(2, areaNueva);
                        psEmpleado.setInt(3, turnoNuevo);
                        psEmpleado.setInt(4, idEmpleado);

                        int filasEmpleado = psEmpleado.executeUpdate();
                        psEmpleado.close();
                        if (filasEmpleado <= 0) {
                            System.out.println("No se actualizó la asignación del AdminArea");
                            con.rollback();
                            return false;
                        }
                    }
                }

                String accionTexto = "ACTUALIZAR SOLICITUD";

                if (idEstado == 4 || idEstado == 6) {
                    accionTexto = "APROBAR SOLICITUD";
                } else if (idEstado == 5) {
                    accionTexto = "RECHAZAR SOLICITUD";
                }

                String descripcionBitacora =
                        accionTexto + " | ID Solicitud: " + idSolicitud +
                        " | Tipo: " + tipoSolicitud +
                        " | Empleado: " + nombreEmpleado;

                if (idTipoSolicitud == 8 && sedeNueva != null) {
                    descripcionBitacora += " | Traslado de sede aprobado/revisado. Nueva sede ID: " + sedeNueva;
                }

                if (idTipoSolicitud == 9 && areaNueva != null) {
                    descripcionBitacora += " | Traslado de área aprobado/revisado. Nueva área ID: " + areaNueva;
                }

                if (idTipoSolicitud == 10 && !puestoSolicitado.isEmpty()) {
                    descripcionBitacora += " | Ascenso solicitado: " + puestoSolicitado;
                }

                if (idTipoSolicitud == 11 && sedeNueva != null && areaNueva != null && turnoNuevo != null) {
                    descripcionBitacora += " | Cambio asignación AdminArea. "
                            + "Anterior: sede " + sedeActual
                            + ", área " + areaActual
                            + ", turno " + turnoActual
                            + " | Nueva: sede " + sedeNueva
                            + ", área " + areaNueva
                            + ", turno " + turnoNuevo;
                }

                String sqlBitacora =
                    "INSERT INTO bitacora " +
                    "(id_empleado, accion, descripcion, fecha, valor_anterior, valor_nuevo, id_usuario) " +
                    "VALUES (?, ?, ?, NOW(), ?, ?, ?)";

                PreparedStatement ps3 = con.prepareStatement(sqlBitacora);
                ps3.setInt(1, idEmpleado);
                ps3.setString(2, accionTexto);
                ps3.setString(3, descripcionBitacora);
                ps3.setString(4, estadoAnterior);
                ps3.setString(5, estadoNuevo);
                ps3.setInt(6, idUsuario);

                ps3.executeUpdate();
                ps3.close();
                con.commit();
                return true;

            } catch (Exception e) {
                con.rollback();
                System.out.println("Error al cambiar estado, se hizo rollback");
                e.printStackTrace();
                return false;

            } finally {
                con.setAutoCommit(true);
            }

        } catch (Exception e) {
            System.out.println("Error al cambiar estado");
            e.printStackTrace();
        }

        return false;
    }

    public boolean suspenderEmpleadoPorSolicitud(int idSolicitud) {

        String sql =
            "UPDATE empleados e " +
            "INNER JOIN solicitudes s ON e.id = s.id_empleado " +
            "SET e.id_estado = 2, " +
            "e.suspendido_auto = 1, " +
            "e.fecha_reactivacion_auto = s.fecha_fin, " +
            "e.fecha_modificacion = NOW() " +
            "WHERE s.id = ? " +
            "AND s.id_estado = 4 " +
            "AND s.id_tipo IN (1, 2, 3, 4, 5, 7) " +
            "AND s.fecha_fin IS NOT NULL";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idSolicitud);

            int filas = ps.executeUpdate();

            if (filas > 0) {
                System.out.println("Empleado suspendido automáticamente por solicitud ID: " + idSolicitud);
                return true;
            } else {
                System.out.println("La solicitud no aplica para suspensión automática o no tiene fecha fin.");
                return false;
            }

        } catch (Exception e) {
            System.out.println("Error al suspender automáticamente al empleado por solicitud");
            e.printStackTrace();
            return false;
        }
    }

    public String obtenerCorreoPorSolicitud(int idSolicitud) {
        String correo = "";

        String sql =
            "SELECT e.correo " +
            "FROM solicitudes s " +
            "INNER JOIN empleados e ON s.id_empleado = e.id " +
            "WHERE s.id = ?";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idSolicitud);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                correo = rs.getString("correo");
            }
            rs.close();
        } catch (Exception e) {
            System.out.println("Error al obtener correo por solicitud");
            e.printStackTrace();
        }

        return correo;
    }

    public String obtenerNombreEmpleadoPorSolicitud(int idSolicitud) {
        String nombre = "";

        String sql =
            "SELECT e.nombre_completo " +
            "FROM solicitudes s " +
            "INNER JOIN empleados e ON s.id_empleado = e.id " +
            "WHERE s.id = ?";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idSolicitud);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                nombre = rs.getString("nombre_completo");
            }
            rs.close();
        } catch (Exception e) {
            System.out.println("Error al obtener nombre del empleado por solicitud");
            e.printStackTrace();
        }

        return nombre;
    }

    public String obtenerTipoSolicitud(int idSolicitud) {
        String tipo = "";

        String sql =
            "SELECT ts.nombre " +
            "FROM solicitudes s " +
            "INNER JOIN tipo_solicitud ts ON s.id_tipo = ts.id " +
            "WHERE s.id = ?";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idSolicitud);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                tipo = rs.getString("nombre");
            }
            rs.close();
        } catch (Exception e) {
            System.out.println("Error al obtener tipo de solicitud");
            e.printStackTrace();
        }

        return tipo;
    }

    public boolean esAdminAsignado(int idSolicitud, int idAdmin) {

        String sql =
            "SELECT id " +
            "FROM solicitudes " +
            "WHERE id = ? " +
            "AND admin_asignado = ?";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idSolicitud);
            ps.setInt(2, idAdmin);

            ResultSet rs = ps.executeQuery();

            boolean existe = rs.next();

rs.close();

return existe;

        } catch (Exception e) {

            System.out.println("Error al validar admin asignado");
            e.printStackTrace();

            return false;
        }
    }

 
    public List<Solicitud> listarPermisosAprobadosAdminArea(int idAdminArea, String fechaInicio, String fechaFin) {

    List<Solicitud> lista = new ArrayList<>();

    String sql =
        "SELECT s.id, e.usuario, e.nombre_completo, IFNULL(e.id_turno, 0) AS id_turno_empleado, " +
        "ts.nombre AS tipo, es.nombre AS estado, " +
        "CONCAT_WS(' | ', NULLIF(s.motivo, '')) AS motivo, " +
        "s.fecha_inicio, s.fecha_fin, s.admin_asignado " +
        "FROM solicitudes s " +
        "INNER JOIN empleados e ON s.id_empleado = e.id " +
        "LEFT JOIN tipo_solicitud ts ON s.id_tipo = ts.id " +
        "LEFT JOIN estados es ON s.id_estado = es.id " +
        "WHERE s.admin_asignado = ? " +
        "AND s.id_estado IN (4, 6) " +
        "ORDER BY s.fecha_inicio DESC";

    try (Connection con = Conexion.conectar();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, idAdminArea);

        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            Solicitud s = cargarSolicitud(rs);
            lista.add(s);
        }

        rs.close();

    } catch (Exception e) {
        System.out.println("Error al listar permisos aprobados por AdminArea");
        e.printStackTrace();
    }

    return lista;
}
    
    
    private Solicitud cargarSolicitud(ResultSet rs) throws SQLException {

        Solicitud s = new Solicitud();

        s.setId(rs.getInt("id"));
        s.setUsuario(rs.getString("usuario"));
        s.setNombre(rs.getString("nombre_completo"));
        s.setTipo(rs.getString("tipo"));
        s.setDescripcion(rs.getString("motivo"));
        s.setEstado(rs.getString("estado"));
        s.setFechaInicio(rs.getString("fecha_inicio"));
        s.setFechaFin(rs.getString("fecha_fin"));
        s.setIdTurnoEmpleado(rs.getInt("id_turno_empleado"));
        s.setAdminAsignado(rs.getInt("admin_asignado"));

        return s;
    }

}

