package logica.dao;

import logica.db.DBConnection;
import logica.modelo.Medico;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MedicoDAO {
    public static List<Medico> listarPorEspecialidad(int idEspecialidad) throws SQLException {
        String sql = """
            SELECT u.id            AS id_usuario,
                   u.nombre        AS nombre,
                   u.apellido      AS apellido,
                   m.matricula     AS matricula
            FROM medicos m
            JOIN usuarios u          ON u.id = m.id_usuario
            JOIN medico_especialidad me ON me.id_medico = m.id_usuario
            WHERE me.id_especialidad = ?
            ORDER BY u.apellido, u.nombre
        """;

        List<Medico> out = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idEspecialidad);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long   idUsuario = rs.getLong("id_usuario");
                    String nombre    = rs.getString("nombre");
                    String apellido  = rs.getString("apellido");
                    String matricula = rs.getString("matricula");
                    out.add(new Medico(idUsuario, nombre, apellido, matricula));
                }
            }
        }
        return out;
    }
}