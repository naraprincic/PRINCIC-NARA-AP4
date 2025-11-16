package logica.dao;

import logica.db.DBConnection;
import logica.modelo.Especialidad;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EspecialidadDAO {
    private static final String INSERT_SQL = "INSERT INTO especialidades (nombre) VALUES (?)";

    public static List<Especialidad> listarTodas() throws SQLException {
        String sql = "SELECT id, nombre FROM especialidades ORDER BY nombre";
        List<Especialidad> out = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) out.add(new Especialidad(rs.getInt(1), rs.getString(2)));
        }
        return out;
    }

    public static Especialidad buscarPorNombreLike(String nombre) throws SQLException {
        String sql = "SELECT id, nombre FROM especialidades WHERE nombre LIKE ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nombre);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return new Especialidad(rs.getInt(1), rs.getString(2));
            }
        }
        return null;
    }

    public void agregar(Especialidad e) throws SQLException {
        try (Connection cn = DBConnection.getConnection();
             PreparedStatement ps = cn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, e.getNombre());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    e.setId(rs.getInt(1));
                }
            }
        }
    }
}
