package logica;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import logica.dao.EspecialidadDAO;
import logica.dao.MedicoDAO;
import logica.dao.TurnoDAO;
import logica.modelo.Especialidad;
import logica.modelo.Medico;
import logica.modelo.Slot;
import logica.util.Session;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.StringConverter;

import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class SolicitarController {

    @FXML private ComboBox<Especialidad> espCB;
    @FXML private ComboBox<Medico>       medicoCB;
    @FXML private TableView<Slot>         tablaSlots;
    @FXML private TableColumn<Slot,String> colDia;
    @FXML private TableColumn<Slot,String> colHora;

    private final ObservableList<Slot> slots = FXCollections.observableArrayList();
    private Especialidad especialidadElegida;

    @FXML
    public void initialize() {
        colDia.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(
                        c.getValue().getDia().format(DateTimeFormatter.ofPattern("EEEE dd/MM"))
                ));
        colHora.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getHora().toString()));
        tablaSlots.setItems(slots);

        espCB.setConverter(new StringConverter<>() {
            @Override public String toString(Especialidad e) { return e == null ? "" : e.getNombre(); }
            @Override public Especialidad fromString(String s) { return null; }
        });
        medicoCB.setConverter(new StringConverter<>() {
            @Override public String toString(Medico m) { return m == null ? "" : m.getApellido() + ", " + m.getNombre(); }
            @Override public Medico fromString(String s) { return null; }
        });

        espCB.setOnAction(ev -> cargarMedicos());
        medicoCB.setOnAction(ev -> cargarSlots());

        cargarEspecialidades();
    }

    private void cargarEspecialidades() {
        try {
            List<Especialidad> todas = EspecialidadDAO.listarTodas(); // <-- ver nota abajo
            espCB.getItems().setAll(todas);
            if (!todas.isEmpty()) {
                espCB.getSelectionModel().selectFirst();
                cargarMedicos();
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            alertErr("Error cargando especialidades");
        }
    }

    private void cargarMedicos() {
        try {
            slots.clear();
            medicoCB.getItems().clear();

            especialidadElegida = espCB.getSelectionModel().getSelectedItem();
            if (especialidadElegida == null) return;

            List<Medico> medicos = MedicoDAO.listarPorEspecialidad(especialidadElegida.getId());
            medicoCB.getItems().setAll(medicos);
            if (!medicos.isEmpty()) {
                medicoCB.getSelectionModel().selectFirst();
                cargarSlots();
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            alertErr("Error cargando médicos");
        }
    }

    private void cargarSlots() {
        try {
            slots.clear();
            Medico med = medicoCB.getSelectionModel().getSelectedItem();
            if (med == null || especialidadElegida == null) return;

            slots.addAll(TurnoDAO.slotsDisponibles(
                    med.getIdUsuario(),
                    especialidadElegida.getId(),
                    21 // días hacia adelante
            ));
        } catch (SQLException ex) {
            ex.printStackTrace();
            alertErr("Error cargando turnos disponibles");
        }
    }

    @FXML
    public void buscar(ActionEvent e) {
        cargarMedicos();
    }

    @FXML
    public void solicitarTurno(ActionEvent e) {
        Slot sel = tablaSlots.getSelectionModel().getSelectedItem();
        Medico med = medicoCB.getSelectionModel().getSelectedItem();
        if (sel == null || med == null || especialidadElegida == null) {
            alertErr("Seleccioná una especialidad, un médico y un horario");
            return;
        }
        try {
            TurnoDAO.reservar(
                    med.getIdUsuario(),
                    Session.getUsuarioActual().getId(),
                    especialidadElegida.getId(),
                    sel.getDia(),
                    sel.getHora()
            );
            cargarSlots();
            alertInfo("¡Turno reservado!");
        } catch (SQLException ex) {
            String msg = (ex.getMessage() != null && ex.getMessage().contains("uq_turno_unico"))
                    ? "Ese horario se tomó recién. Probá otro."
                    : "Error al reservar";
            alertErr(msg);
        }
    }

    @FXML
    public void abrirFiltros(ActionEvent e) {
        new Alert(Alert.AlertType.INFORMATION, "Filtros: próximamente 😉", ButtonType.OK).showAndWait();
    }

    @FXML
    public void irMisTurnos() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/MisTurnos.fxml"));
            Stage stage = (Stage) tablaSlots.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (Exception ex) {
            ex.printStackTrace();
            alertErr("No pude abrir Mis Turnos");
        }
    }

    @FXML
    public void irSolicitarTurno() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/Solicitar.fxml"));
            Stage stage = (Stage) tablaSlots.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (Exception ex) {
            ex.printStackTrace();
            alertErr("No pude abrir Solicitar Turno");
        }
    }


    // Menú (placeholders)
    @FXML public void irBuscarMedico() { alertInfo("Sección en construcción"); }
    @FXML public void irBuscarEspecialidades() { alertInfo("Sección en construcción"); }
    @FXML public void irRecetas() { alertInfo("Sección en construcción"); }
    @FXML public void irHistorial() { alertInfo("Sección en construcción"); }
    @FXML public void irPerfil() { alertInfo("Sección en construcción"); }
    @FXML public void irInfo() { alertInfo("CIMAD – Demo TP"); }

    // Util
    private void alertErr(String m) { new Alert(Alert.AlertType.ERROR, m, ButtonType.OK).showAndWait(); }
    private void alertInfo(String m) { new Alert(Alert.AlertType.INFORMATION, m, ButtonType.OK).showAndWait(); }

}
