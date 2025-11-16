package logica.util;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import logica.dao.EspecialidadDAO;
import logica.modelo.Especialidad;

import java.sql.SQLException;
import java.util.List;

public class AdminEspecialidadesController {

    @FXML private TableView<Especialidad> tablaEspecialidades;
    @FXML private TableColumn<Especialidad, Integer> colId;
    @FXML private TableColumn<Especialidad, String> colNombre;
    @FXML private TextField txtNombre;

    private final EspecialidadDAO dao = new EspecialidadDAO();
    private final ObservableList<Especialidad> data = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        cargarEspecialidades();
    }

    private void cargarEspecialidades() {
        try {
            List<Especialidad> lista = dao.listarTodas();
            data.setAll(lista);
            tablaEspecialidades.setItems(data);
        } catch (SQLException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "No pude cargar las especialidades.").showAndWait();
        }
    }

    @FXML
    public void agregarEspecialidad() {
        String nombre = txtNombre.getText().trim();

        if (nombre.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "El nombre de la especialidad no puede estar vacío.").showAndWait();
            return;
        }

        try {
            Especialidad esp = new Especialidad();
            esp.setNombre(nombre);

            dao.agregar(esp);
            txtNombre.clear();
            cargarEspecialidades();

            new Alert(Alert.AlertType.INFORMATION, "Especialidad agregada correctamente.").showAndWait();

        } catch (SQLException e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Error al agregar la especialidad.").showAndWait();
        }
    }
}
