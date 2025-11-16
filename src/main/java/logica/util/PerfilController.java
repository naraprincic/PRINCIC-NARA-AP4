package logica.util;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import logica.dao.EspecialidadDAO;
import logica.dao.MedicoDAO;
import logica.modelo.Especialidad;
import logica.modelo.Usuario;

import java.sql.SQLException;
import java.util.List;

public class PerfilController {

    @FXML private Label lblNombre;
    @FXML private Label lblDni;
    @FXML private Label lblCorreo;
    @FXML private Label lblTelefono;
    @FXML private Label lblDireccion;
    @FXML private Label lblRol;

    @FXML private VBox boxEspecialidades;
    @FXML private ListView<Especialidad> lstEspecialidades;
    @FXML private ComboBox<Especialidad> cbEspecialidadesDisponibles;

    private final ObservableList<Especialidad> especialidadesAsignadas   = FXCollections.observableArrayList();
    private final ObservableList<Especialidad> especialidadesDisponibles = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        Usuario u = Sesion.getUsuarioActual();
        if (u == null) {
            showError("No hay usuario en sesión.");
            return;
        }

        String nombreCompleto = (u.getApellido() == null ? "" : u.getApellido()) + ((u.getApellido() != null && !u.getApellido().isBlank() && u.getNombre() != null && !u.getNombre().isBlank()) ? ", " : "") + (u.getNombre() == null ? "" : u.getNombre());

        lblNombre.setText(nombreCompleto);
        lblDni.setText(String.valueOf(u.getDni()));
        lblCorreo.setText(nullToEmpty(u.getEmail()));
        lblTelefono.setText(nullToEmpty(u.getTelefono()));
        lblDireccion.setText(nullToEmpty(u.getDireccion()));
        lblRol.setText(nullToEmpty(u.getRol()));

        boolean esMedico = "MEDICO".equalsIgnoreCase(u.getRol());

        if (!esMedico) {
            if (boxEspecialidades != null) {
                boxEspecialidades.setVisible(false);
                boxEspecialidades.setManaged(false);
            }
            return;
        }

        if (boxEspecialidades != null) {
            boxEspecialidades.setVisible(true);
            boxEspecialidades.setManaged(true);
        }

        if (lstEspecialidades != null) {
            lstEspecialidades.setItems(especialidadesAsignadas);
        }
        if (cbEspecialidadesDisponibles != null) {
            cbEspecialidadesDisponibles.setItems(especialidadesDisponibles);
        }

        cargarEspecialidadesMedico(u.getId());
    }

    private void cargarEspecialidadesMedico(long idMedico) {
        try {
            List<Especialidad> asignadas = MedicoDAO.listarEspecialidadesDeMedico(idMedico);
            especialidadesAsignadas.setAll(asignadas);

            List<Especialidad> todas = EspecialidadDAO.listarTodas();

            especialidadesDisponibles.clear();
            for (Especialidad e : todas) {
                boolean yaAsignada = asignadas.stream()
                        .anyMatch(a -> a.getId() == e.getId());
                if (!yaAsignada) {
                    especialidadesDisponibles.add(e);
                }
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            showError("Error cargando especialidades del médico.");
        }
    }

    @FXML
    private void agregarEspecialidad() {
        Usuario u = Sesion.getUsuarioActual();
        if (u == null) {
            showError("No hay usuario en sesión.");
            return;
        }

        Especialidad seleccionada = cbEspecialidadesDisponibles.getValue();
        if (seleccionada == null) {
            showWarning("Seleccioná una especialidad para agregar.");
            return;
        }

        try {
            MedicoDAO.agregarEspecialidadAMedico(u.getId(), seleccionada.getId());

            cargarEspecialidadesMedico(u.getId());
            showInfo("Especialidad agregada correctamente.");

        } catch (SQLException ex) {
            ex.printStackTrace();
            showError("Error al agregar la especialidad al médico.");
        }
    }

    @FXML
    private void quitarEspecialidad() {
        Usuario u = Sesion.getUsuarioActual();
        if (u == null) {
            showError("No hay usuario en sesión.");
            return;
        }

        Especialidad seleccionada = lstEspecialidades.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            showWarning("Seleccioná una especialidad para quitar.");
            return;
        }

        Alert conf = new Alert(Alert.AlertType.CONFIRMATION, "¿Quitar la especialidad '" + seleccionada.getNombre() + "'?", ButtonType.OK, ButtonType.CANCEL);
        conf.setHeaderText(null);
        conf.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK) {
                try {
                    MedicoDAO.quitarEspecialidadDeMedico(u.getId(), seleccionada.getId());
                    cargarEspecialidadesMedico(u.getId());
                    showInfo("Especialidad quitada correctamente.");
                } catch (SQLException ex) {
                    ex.printStackTrace();
                    showError("Error al quitar la especialidad.");
                }
            }
        });
    }

    private String nullToEmpty(String s) {
        return s == null ? "" : s;
    }

    private void showError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg);
        a.setHeaderText(null);
        a.showAndWait();
    }

    private void showWarning(String msg) {
        Alert a = new Alert(Alert.AlertType.WARNING, msg);
        a.setHeaderText(null);
        a.showAndWait();
    }

    private void showInfo(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, msg);
        a.setHeaderText(null);
        a.showAndWait();
    }
}
