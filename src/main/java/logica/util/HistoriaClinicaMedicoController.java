package logica.util;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import logica.dao.HistoriaClinicaDAO;
import logica.dao.UsuarioDAO;
import logica.modelo.HistoriaClinica;
import logica.modelo.Usuario;

import java.sql.SQLException;
import java.time.LocalDate;

public class HistoriaClinicaMedicoController {

    @FXML private TextField txtDniPaciente;
    @FXML private DatePicker dpFecha;
    @FXML private TextArea txtDescripcion;

    private final HistoriaClinicaDAO hcDao = new HistoriaClinicaDAO();
    private final UsuarioDAO usuarioDao = new UsuarioDAO();

    @FXML
    public void initialize() {
        dpFecha.setValue(LocalDate.now());
    }

    @FXML
    public void guardarHistoriaClinica() {
        try {
            int dni = Integer.parseInt(txtDniPaciente.getText().trim());

            Usuario paciente = usuarioDao.buscarPorDni(dni);
            if (paciente == null) {
                new Alert(Alert.AlertType.ERROR, "No encontré un paciente con ese DNI.").showAndWait();
                return;
            }

            long idPaciente = paciente.getId();

            LocalDate fecha = dpFecha.getValue();
            String descripcion = txtDescripcion.getText().trim();

            if (descripcion.isEmpty()) {
                new Alert(Alert.AlertType.WARNING, "La descripción no puede estar vacía.").showAndWait();
                return;
            }

            Usuario medico = Sesion.getUsuarioActual();
            long idMedico = medico.getId();

            HistoriaClinica hc = new HistoriaClinica();
            hc.setIdPaciente(idPaciente);
            hc.setIdMedico(idMedico);
            hc.setFecha(fecha != null ? fecha : LocalDate.now());
            hc.setDescripcion(descripcion);

            hcDao.agregar(hc);

            new Alert(Alert.AlertType.INFORMATION, "Historia clínica guardada correctamente.").showAndWait();
            txtDescripcion.clear();

        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.ERROR, "DNI inválido.").showAndWait();
        } catch (SQLException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Error al guardar la historia clínica.").showAndWait();
        }
    }
}
