package com.controlasistencia.modelo;

import java.io.Serializable;

public class Solicitud implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;
    private String usuario;
    private String nombre;
    private String tipo;
    private String descripcion;
    private String estado;
    private String fechaInicio;
    private String fechaFin;

    // Turno del empleado que creó la solicitud
    private int idTurnoEmpleado;

    // Admin área asignado
    private int adminAsignado;

    public Solicitud() {
    }

    // Constructor básico
    public Solicitud(
            int id,
            String usuario,
            String nombre,
            String tipo,
            String descripcion,
            String estado,
            String fechaInicio,
            String fechaFin
    ) {

        this.id = id;
        this.usuario = usuario;
        this.nombre = nombre;
        this.tipo = tipo;
        this.descripcion = descripcion;
        this.estado = estado;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
    }

    // Constructor con turno
    public Solicitud(
            int id,
            String usuario,
            String nombre,
            String tipo,
            String descripcion,
            String estado,
            String fechaInicio,
            String fechaFin,
            int idTurnoEmpleado
    ) {

        this.id = id;
        this.usuario = usuario;
        this.nombre = nombre;
        this.tipo = tipo;
        this.descripcion = descripcion;
        this.estado = estado;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.idTurnoEmpleado = idTurnoEmpleado;
    }

    // Constructor completo
    public Solicitud(
            int id,
            String usuario,
            String nombre,
            String tipo,
            String descripcion,
            String estado,
            String fechaInicio,
            String fechaFin,
            int idTurnoEmpleado,
            int adminAsignado
    ) {

        this.id = id;
        this.usuario = usuario;
        this.nombre = nombre;
        this.tipo = tipo;
        this.descripcion = descripcion;
        this.estado = estado;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.idTurnoEmpleado = idTurnoEmpleado;
        this.adminAsignado = adminAsignado;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(String fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public String getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(String fechaFin) {
        this.fechaFin = fechaFin;
    }

    public int getIdTurnoEmpleado() {
        return idTurnoEmpleado;
    }

    public void setIdTurnoEmpleado(int idTurnoEmpleado) {
        this.idTurnoEmpleado = idTurnoEmpleado;
    }

    public int getAdminAsignado() {
        return adminAsignado;
    }

    public void setAdminAsignado(int adminAsignado) {
        this.adminAsignado = adminAsignado;
    }
}