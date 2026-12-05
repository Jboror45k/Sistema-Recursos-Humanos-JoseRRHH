package com.controlasistencia.modelo;

public class Empleado {

    private String dpi;
    private String nombre;
    private String usuario;
    private String correo;
    private String password;

    private int idRol;
    private int idTurno;
    private int idEstado;
    private int idArea;
    private int idSede;

    // CAMPOS PARA MOSTRAR EN TABLAS
    private String rol;
    private String area;
    private String turno;
    private String estado;
    private String sede;

    // ===== GETTERS Y SETTERS =====

    public String getDpi() { 
        return dpi; 
    }

    public void setDpi(String dpi) { 
        this.dpi = dpi; 
    }

    public String getNombre() { 
        return nombre; 
    }

    public void setNombre(String nombre) { 
        this.nombre = nombre; 
    }

    public String getUsuario() { 
        return usuario; 
    }

    public void setUsuario(String usuario) { 
        this.usuario = usuario; 
    }

    public String getCorreo() { 
        return correo; 
    }

    public void setCorreo(String correo) { 
        this.correo = correo; 
    }

    public String getPassword() { 
        return password; 
    }

    public void setPassword(String password) { 
        this.password = password; 
    }

    public int getIdRol() { 
        return idRol; 
    }

    public void setIdRol(int idRol) { 
        this.idRol = idRol; 
    }

    public int getIdTurno() { 
        return idTurno; 
    }

    public void setIdTurno(int idTurno) { 
        this.idTurno = idTurno; 
    }

    public int getIdEstado() { 
        return idEstado; 
    }

    public void setIdEstado(int idEstado) { 
        this.idEstado = idEstado; 
    }

    public int getIdArea() { 
        return idArea; 
    }

    public void setIdArea(int idArea) { 
        this.idArea = idArea; 
    }

    public int getIdSede() { 
        return idSede; 
    }

    public void setIdSede(int idSede) { 
        this.idSede = idSede; 
    }

    public String getRol() { 
        return rol; 
    }

    public void setRol(String rol) { 
        this.rol = rol; 
    }

    public String getArea() { 
        return area; 
    }

    public void setArea(String area) { 
        this.area = area; 
    }

    public String getTurno() { 
        return turno; 
    }

    public void setTurno(String turno) { 
        this.turno = turno; 
    }

    public String getEstado() { 
        return estado; 
    }

    public void setEstado(String estado) { 
        this.estado = estado; 
    }

    public String getSede() { 
        return sede; 
    }

    public void setSede(String sede) { 
        this.sede = sede; 
    }
}