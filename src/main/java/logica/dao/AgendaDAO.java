package logica.dao;

import logica.db.DBConnection;

import java.sql.*;
import java.time.LocalTime;
import java.util.*;

public class AgendaDAO {

    public static class AgendaRow {
        public final int diaSemana; public final LocalTime horaInicio, horaFin; public final int intervalo;
        public AgendaRow(int dow, LocalTime hi, LocalTime hf, int it) {
            this.diaSemana = dow; this.horaInicio = hi; this.horaFin = hf; this.intervalo = it;
        }
    }

    public static class AgendaItem {
        public final long id;
        public final int diaSemana;
        public final LocalTime horaInicio, horaFin;
        public final int intervalo;
        public AgendaItem(long id, int dow, LocalTime hi, LocalTime hf, int inter) {
            this.id = id; this.diaSemana = dow; this.horaInicio = hi; this.horaFin = hf; this.intervalo = inter;
        }
    }

    public static Map<Integer, List<AgendaRow>> cargarAgenda(long idMedico) throws SQLException {
        String sql = "SELECT dia_semana, hora_inicio, hora_fin, intervalo FROM agenda WHERE id_medico = ?";
        Map<Integer, List<AgendaRow>> map = new HashMap<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, idMedico);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int dow = rs.getInt(1);
                    Time hi = rs.getTime(2), hf = rs.getTime(3);
                    int inter = rs.getInt(4);
                    map.computeIfAbsent(dow, k -> new ArrayList<>()).add(new AgendaRow(dow, hi.toLocalTime(), hf.toLocalTime(), inter));
                }
            }
        }
        return map;
    }

    public static List<AgendaItem> listarItems(long idMedico) throws SQLException {
        String sql = "SELECT id, dia_semana, hora_inicio, hora_fin, intervalo FROM agenda WHERE id_medico = ? ORDER BY dia_semana, hora_inicio";
        List<AgendaItem> out = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, idMedico);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(new AgendaItem(
                            rs.getLong("id"),
                            rs.getInt("dia_semana"),
                            rs.getTime("hora_inicio").toLocalTime(),
                            rs.getTime("hora_fin").toLocalTime(),
                            rs.getInt("intervalo")
                    ));
                }
            }
        }
        return out;
    }

    public static int insertar(long idMedico, int diaSemana, LocalTime horaInicio, LocalTime horaFin, int intervalo) throws SQLException {
        String sql = "INSERT INTO agenda (id_medico, dia_semana, hora_inicio, hora_fin, intervalo) VALUES (?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, idMedico);
            ps.setInt(2, diaSemana);
            ps.setTime(3, Time.valueOf(horaInicio));
            ps.setTime(4, Time.valueOf(horaFin));
            ps.setInt(5, intervalo);
            return ps.executeUpdate();
        }
    }

    public static int borrar(long idAgenda, long idMedico) throws SQLException {
        String sql = "DELETE FROM agenda WHERE id = ? AND id_medico = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, idAgenda);
            ps.setLong(2, idMedico);
            return ps.executeUpdate();
        }
    }
    public static void agregarFila(long idMedico, int diaSemana,
                                   LocalTime inicio, LocalTime fin, int intervalo) throws SQLException {

        String sql = """
        INSERT INTO agenda (id_medico, dia_semana, hora_inicio, hora_fin, intervalo)
        VALUES (?, ?, ?, ?, ?)
    """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, idMedico);
            ps.setInt(2, diaSemana);
            ps.setTime(3, Time.valueOf(inicio));
            ps.setTime(4, Time.valueOf(fin));
            ps.setInt(5, intervalo);

            ps.executeUpdate();
        }
    }

}