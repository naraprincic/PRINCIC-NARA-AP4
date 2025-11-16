package logica.util;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import logica.dao.HistoriaClinicaDAO;
import logica.modelo.HistoriaClinica;
import logica.modelo.Usuario;

import java.sql.SQLException;
import java.time.LocalDate;

public class HistorialPacienteController {

    @FXML private TableView<HistoriaClinica> tabla;
    @FXML private TableColumn<HistoriaClinica, LocalDate> colFecha;
    @FXML private TableColumn<HistoriaClinica, String> colMedico;
    @FXML private TableColumn<HistoriaClinica, String> colDescripcion;

    private final HistoriaClinicaDAO dao = new HistoriaClinicaDAO();
    private final ObservableList<HistoriaClinica> data = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fecha"));
        colMedico.setCellValueFactory(new PropertyValueFactory<>("nombreMedico"));
        colDescripcion.setCellValueFactory(new PropertyValueFactory<>("descripcion"));

        cargarDatos();
    }

    private void cargarDatos() {
        try {
            Usuario u = Sesion.getUsuarioActual();
            long idPaciente = u.getId();

            data.setAll(dao.listarPorPaciente(idPaciente));
            tabla.setItems(data);
        } catch (SQLException ex) {
            ex.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "No pude cargar el historial clínico.").showAndWait();
        }
    }
}
