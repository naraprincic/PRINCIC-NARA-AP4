package logica.dao;

import logica.db.DBConnection;
import logica.modelo.HistoriaClinica;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class HistoriaClinicaDAO {

    private static final String INSERT_SQL =
            "INSERT INTO historia_clinica (id_paciente, id_medico, fecha, descripcion) " +
                    "VALUES (?, ?, ?, ?)";

    private static final String SELECT_BY_PACIENTE =
            "SELECT hc.id_historia, hc.id_paciente, hc.id_medico, hc.fecha, hc.descripcion, " +
                    "       CONCAT(u.nombre, ' ', u.apellido) AS nombre_medico " +
                    "FROM historia_clinica hc " +
                    "JOIN medicos m ON hc.id_medico = m.id_usuario " +
                    "JOIN usuarios u ON m.id_usuario = u.id " +
                    "WHERE hc.id_paciente = ? " +
                    "ORDER BY hc.fecha DESC, hc.id_historia DESC";


    private static final String SELECT_BY_PACIENTE_MEDICO =
            "SELECT hc.id_historia, hc.id_paciente, hc.id_medico, hc.fecha, hc.descripcion " +
                    "FROM historia_clinica hc " +
                    "WHERE hc.id_paciente = ? " +
                    "ORDER BY hc.fecha DESC, hc.id_historia DESC";

    public void agregar(HistoriaClinica hc) throws SQLException {
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, hc.getIdPaciente());
            ps.setLong(2, hc.getIdMedico());
            ps.setDate(3, Date.valueOf(hc.getFecha()));
            ps.setString(4, hc.getDescripcion());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    hc.setIdHistoria(rs.getLong(1));
                }
            }
        }
    }

    public List<HistoriaClinica> listarPorPaciente(long idPaciente) throws SQLException {
        List<HistoriaClinica> list = new ArrayList<>();

        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(SELECT_BY_PACIENTE)) {

            ps.setLong(1, idPaciente);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    HistoriaClinica hc = new HistoriaClinica();
                    hc.setIdHistoria(rs.getLong("id_historia"));
                    hc.setIdPaciente(rs.getLong("id_paciente"));
                    hc.setIdMedico(rs.getLong("id_medico"));
                    hc.setFecha(rs.getDate("fecha").toLocalDate());
                    hc.setDescripcion(rs.getString("descripcion"));
                    hc.setNombreMedico(rs.getString("nombre_medico"));
                    list.add(hc);
                }
            }
        }
        return list;
    }

}
