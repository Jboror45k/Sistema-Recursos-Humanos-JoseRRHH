package com.controlasistencia.dao;

import com.controlasistencia.util.Conexion;
import com.controlasistencia.modelo.Empleado;
import java.sql.*;
import java.util.*;

public class EmpleadoDAO {

    // ===========================
    // VALIDACIONES GENERALES
    // ===========================

    private boolean existeRegistro(String tabla, int id) {

        String sql =
                "SELECT id FROM "
                + tabla
                + " WHERE id = ?";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            ResultSet rs =
                    ps.executeQuery();

            return rs.next();

        } catch (Exception e) {

            e.printStackTrace();
            return false;
        }
    }

    // ===========================
    // REGISTRAR EMPLEADO
    // ===========================

    public boolean registrar(Empleado emp) {

        /*
            IMPORTANTE:
            Ahora el rol puede venir NULL.

            Solo validar si realmente existe rol.
        */
        if (emp.getIdRol() > 0) {

            if (!existeRegistro("roles", emp.getIdRol())) {

                System.out.println("❌ Rol no existe");
                return false;
            }
        }

        if (!existeRegistro("sedes", emp.getIdSede())) {

            System.out.println("❌ Sede no existe");
            return false;
        }

        if (!existeRegistro("areas", emp.getIdArea())) {

            System.out.println("❌ Área no existe");
            return false;
        }

        if (!existeRegistro("turnos", emp.getIdTurno())) {

            System.out.println("❌ Turno no existe");
            return false;
        }

        if (!existeRegistro("estados", emp.getIdEstado())) {

            System.out.println("❌ Estado no existe");
            return false;
        }

        if (existeUsuario(emp.getUsuario())) {

            System.out.println("❌ Usuario ya existe");
            return false;
        }

        if (existeDpi(emp.getDpi())) {

            System.out.println("❌ DPI ya existe");
            return false;
        }

        if (existeCorreo(emp.getCorreo())) {

            System.out.println("❌ Correo ya existe");
            return false;
        }

        String sql =
                "INSERT INTO empleados "
                + "(dpi, nombre_completo, usuario, password, correo, id_rol, id_turno, id_estado, id_area, id_sede) "
                + "VALUES (?,?,?,?,?,?,?,?,?,?)";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, emp.getDpi());

            ps.setString(2, emp.getNombre());

            ps.setString(3, emp.getUsuario());

            ps.setString(4, emp.getPassword());

            ps.setString(5, emp.getCorreo());

            /*
                SI NO TIENE ROL:
                guardar NULL.
            */
            if (emp.getIdRol() > 0) {

                ps.setInt(6, emp.getIdRol());

            } else {

                ps.setNull(6, Types.INTEGER);
            }

            ps.setInt(7, emp.getIdTurno());

            ps.setInt(8, emp.getIdEstado());

            ps.setInt(9, emp.getIdArea());

            ps.setInt(10, emp.getIdSede());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {

            System.out.println("❌ Error al registrar empleado");

            e.printStackTrace();

            return false;
        }
    }

    // ===========================
    // VALIDAR USUARIO DUPLICADO
    // ===========================

    public boolean existeUsuario(String usuario) {

        String sql =
                "SELECT 1 FROM empleados WHERE usuario = ?";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, usuario);

            ResultSet rs =
                    ps.executeQuery();

            return rs.next();

        } catch (Exception e) {

            e.printStackTrace();
            return false;
        }
    }

    // ===========================
    // VALIDAR DPI DUPLICADO
    // ===========================

    public boolean existeDpi(String dpi) {

        String sql =
                "SELECT 1 FROM empleados WHERE dpi = ?";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, dpi);

            ResultSet rs =
                    ps.executeQuery();

            return rs.next();

        } catch (Exception e) {

            e.printStackTrace();
            return false;
        }
    }

    // ===========================
    // VALIDAR CORREO DUPLICADO
    // ===========================

    public boolean existeCorreo(String correo) {

        if (correo == null
                || correo.trim().isEmpty()) {

            return false;
        }

        String sql =
                "SELECT 1 FROM empleados WHERE correo = ?";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, correo.trim());

            ResultSet rs =
                    ps.executeQuery();

            return rs.next();

        } catch (Exception e) {

            e.printStackTrace();
            return false;
        }
    }

    // ===========================
    // LISTAR COMPLETO GENERAL
    // ===========================

    public List<Empleado> listarCompleto() {

        List<Empleado> lista =
                new ArrayList<>();

        String sql =
                "SELECT e.dpi, e.usuario, "
                + "r.nombre AS rol, "
                + "s.nombre AS sede, "
                + "a.nombre AS area, "
                + "t.nombre AS turno, "
                + "es.nombre AS estado "
                + "FROM empleados e "
                + "LEFT JOIN roles r ON e.id_rol = r.id "
                + "LEFT JOIN sedes s ON e.id_sede = s.id "
                + "LEFT JOIN areas a ON e.id_area = a.id "
                + "LEFT JOIN turnos t ON e.id_turno = t.id "
                + "LEFT JOIN estados es ON e.id_estado = es.id "
                + "ORDER BY e.id DESC";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Empleado emp =
                        new Empleado();

                emp.setDpi(rs.getString("dpi"));

                emp.setUsuario(rs.getString("usuario"));

                emp.setRol(rs.getString("rol"));

                emp.setSede(rs.getString("sede"));

                emp.setArea(rs.getString("area"));

                emp.setTurno(rs.getString("turno"));

                emp.setEstado(rs.getString("estado"));

                lista.add(emp);
            }

        } catch (Exception e) {

            System.out.println(
                    "❌ Error al listar empleados"
            );

            e.printStackTrace();
        }

        return lista;
    }

    // ===========================
    // LISTAR COMPLETO POR TURNO
    // ===========================

    public List<Empleado> listarCompletoPorTurno(int idTurno) {

        List<Empleado> lista =
                new ArrayList<>();

        String sql =
                "SELECT e.dpi, e.usuario, "
                + "r.nombre AS rol, "
                + "s.nombre AS sede, "
                + "a.nombre AS area, "
                + "t.nombre AS turno, "
                + "es.nombre AS estado "
                + "FROM empleados e "
                + "LEFT JOIN roles r ON e.id_rol = r.id "
                + "LEFT JOIN sedes s ON e.id_sede = s.id "
                + "LEFT JOIN areas a ON e.id_area = a.id "
                + "LEFT JOIN turnos t ON e.id_turno = t.id "
                + "LEFT JOIN estados es ON e.id_estado = es.id "
                + "WHERE e.id_turno = ? "
                + "AND e.id_rol <> 1 "
                + "ORDER BY e.id DESC";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idTurno);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Empleado emp =
                            new Empleado();

                    emp.setDpi(rs.getString("dpi"));

                    emp.setUsuario(rs.getString("usuario"));

                    emp.setRol(rs.getString("rol"));

                    emp.setSede(rs.getString("sede"));

                    emp.setArea(rs.getString("area"));

                    emp.setTurno(rs.getString("turno"));

                    emp.setEstado(rs.getString("estado"));

                    lista.add(emp);
                }
            }

        } catch (Exception e) {

            System.out.println(
                    "❌ Error al listar empleados por turno"
            );

            e.printStackTrace();
        }

        return lista;
    }
}