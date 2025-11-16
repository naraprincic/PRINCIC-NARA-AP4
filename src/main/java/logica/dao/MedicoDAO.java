package logica.dao;

import logica.db.DBConnection;
import logica.modelo.Especialidad;
import logica.modelo.Medico;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MedicoDAO {

    public static List<Medico> listarPorEspecialidad(int idEspecialidad) throws SQLException {
        String sql = """
        SELECT
            u.id        AS id_usuario,
            u.nombre    AS nombre,
            u.apellido  AS apellido,
            m.matricula AS matricula,
            (
              SELECT GROUP_CONCAT(DISTINCT e2.nombre ORDER BY e2.nombre SEPARATOR ', ')
              FROM medico_especialidad me2
              JOIN especialidades e2 ON e2.id = me2.id_especialidad
              WHERE me2.id_medico = m.id_usuario
            ) AS especialidades
        FROM medicos m
        JOIN usuarios u ON u.id = m.id_usuario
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
                    out.add(new Medico(
                            rs.getLong("id_usuario"),
                            rs.getString("nombre"),
                            rs.getString("apellido"),
                            rs.getString("matricula"),
                            rs.getString("especialidades")
                    ));
                }
            }
        }
        return out;
    }

    public static List<Medico> buscar(String textoLibre, String especialidadLike) throws SQLException {
        StringBuilder sql = new StringBuilder("""
        SELECT
            u.id        AS id_usuario,
            u.nombre    AS nombre,
            u.apellido  AS apellido,
            m.matricula AS matricula,
            GROUP_CONCAT(DISTINCT e.nombre ORDER BY e.nombre SEPARATOR ', ') AS especialidades
        FROM medicos m
        JOIN usuarios u               ON u.id = m.id_usuario
        LEFT JOIN medico_especialidad me ON me.id_medico = m.id_usuario
        LEFT JOIN especialidades e        ON e.id = me.id_especialidad
        WHERE 1=1
        """);

        List<Object> params = new ArrayList<>();

        if (textoLibre != null && !textoLibre.isBlank()) {
            sql.append("""
            AND (
                 UPPER(u.nombre)    LIKE UPPER(?)
              OR UPPER(u.apellido)  LIKE UPPER(?)
              OR UPPER(m.matricula) LIKE UPPER(?)
            )
            """);
            String like = "%" + textoLibre.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }

        if (especialidadLike != null && !especialidadLike.isBlank()) {
            sql.append(" AND UPPER(e.nombre) LIKE UPPER(?) ");
            params.add("%" + especialidadLike.trim() + "%");
        }

        sql.append("""
        GROUP BY u.id, u.nombre, u.apellido, m.matricula
        ORDER BY u.apellido, u.nombre
        """);

        List<Medico> out = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(new Medico(
                            rs.getLong("id_usuario"),
                            rs.getString("nombre"),
                            rs.getString("apellido"),
                            rs.getString("matricula"),
                            rs.getString("especialidades")
                    ));
                }
            }
        }
        return out;
    }

    public static List<Especialidad> listarEspecialidadesDeMedico(long idMedico) throws SQLException {
        String sql = """
            SELECT e.id, e.nombre
            FROM medico_especialidad me
            JOIN especialidades e ON e.id = me.id_especialidad
            WHERE me.id_medico = ?
            ORDER BY e.nombre
        """;

        List<Especialidad> out = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, idMedico);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(new Especialidad(
                            rs.getInt("id"),
                            rs.getString("nombre")
                    ));
                }
            }
        }
        return out;
    }

    public static void agregarEspecialidadAMedico(long idMedico, int idEspecialidad) throws SQLException {
        String sql = "INSERT INTO medico_especialidad (id_medico, id_especialidad) VALUES (?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, idMedico);
            ps.setInt(2, idEspecialidad);
            ps.executeUpdate();
        }
    }

    public static void quitarEspecialidadDeMedico(long idMedico, int idEspecialidad) throws SQLException {
        String sql = "DELETE FROM medico_especialidad WHERE id_medico = ? AND id_especialidad = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, idMedico);
            ps.setInt(2, idEspecialidad);
            ps.executeUpdate();
        }
    }
}
