package com.controlasistencia.dao;

import com.controlasistencia.util.Conexion;
import com.controlasistencia.modelo.Turno;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TurnoDAO {

    public List<Turno> listarTurnos(){
        List<Turno> lista = new ArrayList<>();

        try {
            Connection con = Conexion.conectar();
            String sql = "SELECT id_turno, nombre FROM turnos";

            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while(rs.next()){
                Turno t = new Turno();
                t.setId(rs.getInt("id_turno"));
                t.setNombre(rs.getString("nombre"));
                lista.add(t);
            }

        } catch(Exception e){
            e.printStackTrace();
        }

        return lista;
    }
}