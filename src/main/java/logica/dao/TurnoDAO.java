package logica.dao;

import logica.db.DBConnection;
import logica.modelo.Slot;
import logica.modelo.Turno;

import java.sql.*;
import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

public class TurnoDAO {

    private static Set<LocalDateTime> cargarOcupados(long idMedico) throws SQLException {
        String sql = "SELECT fecha, hora FROM turnos WHERE id_medico=? AND estado='AGENDADO'";
        Set<LocalDateTime> set = new HashSet<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, idMedico);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date sqlDate = rs.getDate("fecha");
                    Time sqlTime = rs.getTime("hora");
                    if (sqlDate != null && sqlTime != null) {
                        LocalDate d = sqlDate.toLocalDate();
                        LocalTime t = sqlTime.toLocalTime();
                        set.add(LocalDateTime.of(d, t));
                    }
                }
            }
        }
        return set;
    }

    public static List<Slot> slotsDisponibles(long idMedico, int idEspecialidad, int dias) throws SQLException {
        Map<Integer, List<AgendaDAO.AgendaRow>> agenda = AgendaDAO.cargarAgenda(idMedico);
        Set<LocalDateTime> ocupados = cargarOcupados(idMedico);
        LocalDate hoy = LocalDate.now();
        List<Slot> out = new ArrayList<>();

        for (int i = 0; i <= dias; i++) {
            LocalDate fecha = hoy.plusDays(i);
            int dow = fecha.getDayOfWeek().getValue(); // 1..7

            if (!agenda.containsKey(dow)) continue;

            for (AgendaDAO.AgendaRow row : agenda.get(dow)) {
                LocalTime t = row.horaInicio;
                while (!t.isAfter(row.horaFin.minusMinutes(row.intervalo))) {
                    LocalDateTime dt = LocalDateTime.of(fecha, t);

                    // DISPONIBLE: futuro y no ocupado exacto (fecha+hora)
                    if (dt.isAfter(LocalDateTime.now()) && !ocupados.contains(dt)) {
                        out.add(new Slot(fecha, t));
                    }
                    t = t.plusMinutes(row.intervalo);
                }
            }
        }
        out.sort(Comparator.comparing(Slot::getDia).thenComparing(Slot::getHora));
        return out;
    }

    public static void reservar(long idMedico,
                                long idPaciente,
                                int idEspecialidad,
                                LocalDate fecha,
                                LocalTime hora) throws SQLException {

        String sql = "INSERT INTO turnos " +
                "(id_medico, id_paciente, id_especialidad, fecha, hora, estado) " +
                "VALUES (?, ?, ?, ?, ?, 'AGENDADO')";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, idMedico);
            ps.setLong(2, idPaciente);
            ps.setInt(3, idEspecialidad);
            ps.setDate(4, Date.valueOf(fecha));
            ps.setTime(5, Time.valueOf(hora));
            ps.executeUpdate();
        }
    }

    public static List<Turno> listarDePaciente(long idPaciente) throws SQLException {
        String sql = """
            SELECT  t.id                               AS id_turno,
                    t.fecha                            AS fecha,
                    t.hora                             AS hora,
                    e.nombre                           AS especialidad,
                    CONCAT(u.apellido, ', ', u.nombre) AS medico,
                    t.estado                           AS estado
            FROM turnos t
            JOIN especialidades e    ON e.id = t.id_especialidad
            JOIN medicos m           ON m.id_usuario = t.id_medico
            JOIN usuarios u          ON u.id = m.id_usuario
            WHERE t.id_paciente = ?
            ORDER BY t.fecha DESC, t.hora DESC
        """;

        List<Turno> out = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, idPaciente);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date sqlDate = rs.getDate("fecha");
                    Time sqlTime = rs.getTime("hora");

                    LocalDate fecha = (sqlDate != null) ? sqlDate.toLocalDate() : LocalDate.now();
                    LocalTime hora  = (sqlTime != null) ? sqlTime.toLocalTime() : LocalTime.MIDNIGHT;

                    out.add(new Turno(
                            rs.getLong("id_turno"),
                            fecha,
                            hora,
                            rs.getString("especialidad"),
                            rs.getString("medico"),   // nombre del médico
                            rs.getString("estado")
                    ));
                }
            }
        }
        return out;
    }

    public static int cancelar(long idTurno, long idPaciente) throws SQLException {
        String sql = """
            UPDATE turnos
               SET estado = 'CANCELADO'
             WHERE id = ?
               AND id_paciente = ?
               AND (
                    fecha > CURRENT_DATE
                    OR (fecha = CURRENT_DATE AND hora > CURRENT_TIME)
               )
               AND estado = 'AGENDADO'
        """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, idTurno);
            ps.setLong(2, idPaciente);
            return ps.executeUpdate();
        }
    }

    public static List<Turno> listarDeMedico(long idMedico) throws SQLException {
        String sql = """
            SELECT  t.id                                   AS id_turno,
                    t.fecha                                AS fecha,
                    t.hora                                 AS hora,
                    e.nombre                               AS especialidad,
                    CONCAT(pac.apellido, ', ', pac.nombre) AS paciente,
                    t.estado                               AS estado
            FROM turnos t
            JOIN especialidades e ON e.id = t.id_especialidad
            JOIN usuarios pac     ON pac.id = t.id_paciente
            WHERE t.id_medico = ?
            ORDER BY t.fecha DESC, t.hora DESC
        """;

        List<Turno> out = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, idMedico);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date sqlDate = rs.getDate("fecha");
                    Time sqlTime = rs.getTime("hora");

                    LocalDate fecha = (sqlDate != null) ? sqlDate.toLocalDate() : LocalDate.now();
                    LocalTime hora  = (sqlTime != null) ? sqlTime.toLocalTime() : LocalTime.MIDNIGHT;

                    // Reutilizamos el mismo modelo Turno;
                    // en el campo "medico" guardamos el nombre del PACIENTE para la vista del médico
                    out.add(new Turno(
                            rs.getLong("id_turno"),
                            fecha,
                            hora,
                            rs.getString("especialidad"),
                            rs.getString("paciente"),   // acá va el paciente
                            rs.getString("estado")
                    ));
                }
            }
        }
        return out;
    }

    public static int cambiarEstadoComoMedico(long idTurno,
                                              long idMedico,
                                              String nuevoEstado) throws SQLException {
        String sql = """
            UPDATE turnos
               SET estado = ?
             WHERE id = ?
               AND id_medico = ?
               AND estado IN ('AGENDADO', 'NO_ASISTIO', 'ATENDIDO')
        """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nuevoEstado);
            ps.setLong(2, idTurno);
            ps.setLong(3, idMedico);
            return ps.executeUpdate();
        }
    }
}
