package logica.dao;

import logica.db.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PadronDAO {
    public static boolean existeDni(int dni) throws SQLException {
        String sql = "SELECT 1 FROM padron_medicos WHERE dni = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, dni);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    public static void agregar(int dni, String matricula) throws SQLException {
        String sql = "INSERT INTO padron_medicos (dni, matricula, habilitado) VALUES (?,?,1)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, dni);
            ps.setString(2, matricula);
            ps.executeUpdate();
        }
    }

    public static void actualizar(int dni, String matricula, boolean habilitado) throws SQLException {
        String sql = "UPDATE padron_medicos SET matricula=?, habilitado=? WHERE dni=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, matricula);
            ps.setBoolean(2, habilitado);
            ps.setInt(3, dni);
            ps.executeUpdate();
        }
    }

    public static List<ItemPadron> listar() throws SQLException {
        String sql = "SELECT dni, matricula, habilitado FROM padron_medicos ORDER BY dni";
        List<ItemPadron> out = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.add(new ItemPadron(rs.getInt(1), rs.getString(2), rs.getBoolean(3)));
            }
        }
        return out;
    }

    public static void eliminar(int dni) throws SQLException {
        String sql = "DELETE FROM padron_medicos WHERE dni = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, dni);
            ps.executeUpdate();
        }
    }

    public static class ItemPadron {
        private final int dni; private final String matricula; private final boolean habilitado;
        public ItemPadron(int dni, String matricula, boolean habilitado) {
            this.dni=dni; this.matricula=matricula; this.habilitado=habilitado;
        }
        public int getDni(){return dni;} public String getMatricula(){return matricula;}
        public boolean isHabilitado(){return habilitado;}
    }
}
