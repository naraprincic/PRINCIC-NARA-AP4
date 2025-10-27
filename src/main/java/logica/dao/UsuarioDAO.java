package logica.dao;

import logica.db.DBConnection;
import logica.modelo.Usuario;

import java.sql.*;

public class UsuarioDAO {

    public static boolean existeDni(int dni) throws SQLException {
        String sql = "SELECT 1 FROM usuarios WHERE dni = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, dni);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    public static Usuario buscarPorDni(int dni) throws SQLException {
        String sql = "SELECT id,dni,nombre,apellido,direccion,telefono,email,rol " +
                "FROM usuarios WHERE dni=? AND activo=1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, dni);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Usuario(
                            rs.getLong("id"), rs.getInt("dni"),
                            rs.getString("nombre"), rs.getString("apellido"),
                            rs.getString("direccion"), rs.getString("telefono"),
                            rs.getString("email"), rs.getString("rol")
                    );
                }
            }
        }
        return null;
    }

    public static long crearPaciente(Usuario u, String passPlano) throws SQLException {
        String sqlU = "INSERT INTO usuarios (dni,nombre,apellido,direccion,telefono,email,rol,pass_hash) " +
                "VALUES (?,?,?,?,?,?, 'PACIENTE', ?)";
        String sqlP = "INSERT INTO pacientes (id_usuario) VALUES (?)";
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement psU = con.prepareStatement(sqlU, Statement.RETURN_GENERATED_KEYS)) {
                psU.setInt(1, u.getDni()); psU.setString(2, u.getNombre()); psU.setString(3, u.getApellido());
                psU.setString(4, u.getDireccion()); psU.setString(5, u.getTelefono()); psU.setString(6, u.getEmail());
                psU.setString(7, passPlano == null ? "" : passPlano);
                psU.executeUpdate();
                long idUsuario;
                try (ResultSet keys = psU.getGeneratedKeys()) { keys.next(); idUsuario = keys.getLong(1); }
                try (PreparedStatement psP = con.prepareStatement(sqlP)) { psP.setLong(1, idUsuario); psP.executeUpdate(); }
                con.commit();
                return idUsuario;
            } catch (SQLException ex) { con.rollback(); throw ex; }
            finally { con.setAutoCommit(true); }
        }
    }

    public static boolean puedeRegistrarseComoMedico(int dni) throws SQLException {
        String sql = "SELECT 1 FROM padron_medicos WHERE dni=? AND habilitado=1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, dni);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    public static long crearMedicoDesdePadron(Usuario u) throws SQLException {
        String sqlMat = "SELECT matricula FROM padron_medicos WHERE dni=? AND habilitado=1";
        String sqlU   = "INSERT INTO usuarios (dni,nombre,apellido,direccion,telefono,email,rol,pass_hash) " +
                "VALUES (?,?,?,?,?,?, 'MEDICO', ?)";
        String sqlM   = "INSERT INTO medicos (id_usuario,matricula,descripcion) VALUES (?,?,?)";
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                String matricula;
                try (PreparedStatement pm = con.prepareStatement(sqlMat)) {
                    pm.setInt(1, u.getDni());
                    try (ResultSet rs = pm.executeQuery()) {
                        if (!rs.next()) throw new SQLException("DNI no figura en padrón");
                        matricula = rs.getString(1);
                    }
                }
                long idUsuario;
                try (PreparedStatement psU = con.prepareStatement(sqlU, Statement.RETURN_GENERATED_KEYS)) {
                    psU.setInt(1, u.getDni()); psU.setString(2, u.getNombre()); psU.setString(3, u.getApellido());
                    psU.setString(4, u.getDireccion()); psU.setString(5, u.getTelefono()); psU.setString(6, u.getEmail());
                    psU.setString(7, ""); // password no requerido en este TP
                    psU.executeUpdate();
                    try (ResultSet keys = psU.getGeneratedKeys()) { keys.next(); idUsuario = keys.getLong(1); }
                }
                try (PreparedStatement psM = con.prepareStatement(sqlM)) {
                    psM.setLong(1, idUsuario); psM.setString(2, matricula); psM.setString(3, "");
                    psM.executeUpdate();
                }
                con.commit();
                return idUsuario;
            } catch (SQLException ex) { con.rollback(); throw ex; }
            finally { con.setAutoCommit(true); }
        }
    }
}
