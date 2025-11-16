package logica.util;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.util.StringConverter;
import logica.dao.EspecialidadDAO;
import logica.dao.MedicoDAO;
import logica.dao.TurnoDAO;
import logica.modelo.Especialidad;
import logica.modelo.Medico;
import logica.modelo.Slot;

import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class SolicitarController extends BaseController {

    @FXML private ComboBox<Especialidad> espCB;
    @FXML private ComboBox<Medico> medicoCB;
    @FXML private TableView<Slot> tablaSlots;
    @FXML private TableColumn<Slot, String> colDia;
    @FXML private TableColumn<Slot, String> colHora;
    private final ObservableList<Slot> slots = FXCollections.observableArrayList();
    private Especialidad especialidadElegida;

    @FXML
    public void initialize() {
        colDia.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getDia().format(DateTimeFormatter.ofPattern("EEEE dd/MM"))));
        colHora.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getHora().toString()));tablaSlots.setItems(slots);

        espCB.setConverter(new StringConverter<>() {
            @Override
            public String toString(Especialidad e) {
                return e == null ? "" : e.getNombre();
            }

            @Override
            public Especialidad fromString(String s) {
                return null;
            }
        });
        medicoCB.setConverter(new StringConverter<>() {
            @Override
            public String toString(Medico m) {
                return m == null ? "" : m.getApellido() + ", " + m.getNombre();
            }

            @Override
            public Medico fromString(String s) {
                return null;
            }
        });

        espCB.setOnAction(ev -> cargarMedicos());
        medicoCB.setOnAction(ev -> cargarSlots());

        cargarEspecialidades();
    }

    private void cargarEspecialidades() {
        try {
            List<Especialidad> todas = EspecialidadDAO.listarTodas();
            espCB.getItems().setAll(todas);
            if (!todas.isEmpty()) {
                espCB.getSelectionModel().selectFirst();
                cargarMedicos();
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            err("Error cargando especialidades");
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
            err("Error cargando médicos");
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
                    21
            ));
        } catch (SQLException ex) {
            ex.printStackTrace();
            err("Error cargando turnos disponibles");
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
            err("Seleccioná una especialidad, un médico y un horario");
            return;
        }
        try {
            TurnoDAO.reservar(
                    med.getIdUsuario(),
                    Sesion.getUsuarioActual().getId(),
                    especialidadElegida.getId(),
                    sel.getDia(),
                    sel.getHora()
            );
            cargarSlots();
            info("¡Turno reservado!");
        } catch (SQLException ex) {
            ex.printStackTrace();
            String msg = (ex.getMessage() != null && ex.getMessage().contains("uq_turno_unico"))
                    ? "Ese horario se tomó recién. Probá otro."
                    : "Error al reservar";
            err(msg);
        }
    }

    @FXML
    public void abrirFiltros(ActionEvent e) {
        info("Filtros: próximamente");
    }

    @Override
    protected Node getMainNode() {
        return tablaSlots;
    }
}
