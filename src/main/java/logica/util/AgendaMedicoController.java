package logica.util;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;

import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;
import javafx.scene.control.Dialog;
import javafx.scene.control.ButtonType;

import javafx.scene.layout.GridPane;

import logica.dao.AgendaDAO;
import logica.modelo.Slot;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

public class AgendaMedicoController {

    @FXML private DatePicker fechaDP;

    @FXML private TableView<Slot> tablaAgenda;
    @FXML private TableColumn<Slot, String>  colHora;
    @FXML private TableColumn<Slot, String>  colDisponible;
    @FXML private TableColumn<Slot, Void>    colAcciones;

    private final ObservableList<Slot> datos = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        fechaDP.setValue(LocalDate.now());
        colHora.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getHora().toString()));

        colDisponible.setCellValueFactory(c -> {
            LocalDateTime dt = LocalDateTime.of(c.getValue().getDia(), c.getValue().getHora());
            String txt = dt.isBefore(LocalDateTime.now()) ? "Pasado" : "Disponible";
            return new ReadOnlyStringWrapper(txt);
        });

        colAcciones.setCellFactory(tc -> new TableCellConBoton());
        tablaAgenda.setItems(datos);
        cargarAgendaParaFecha(fechaDP.getValue());

        fechaDP.valueProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) {
                cargarAgendaParaFecha(newV);
            }
        });
    }

    private class TableCellConBoton extends javafx.scene.control.TableCell<Slot, Void> {
        private final Button btn = new Button("Editar");

        TableCellConBoton() {
            btn.setOnAction(e -> {
                Slot s = getTableView().getItems().get(getIndex());
                Alert a = new Alert(Alert.AlertType.INFORMATION,
                        "Diálogo en construcción para editar/bloquear el horario:\n" + s.getDia() + " " + s.getHora());
                a.setHeaderText(null);
                a.showAndWait();
            });
        }

        @Override
        protected void updateItem(Void item, boolean empty) {
            super.updateItem(item, empty);
            setGraphic(empty ? null : btn);
        }
    }

    @FXML
    private void agregarHorario() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Agregar horario");
        dialog.setHeaderText("Definir un rango para agregar a la agenda");

        Label l1 = new Label("Hora inicio:");
        Label l2 = new Label("Hora fin:");
        Label l3 = new Label("Intervalo (min):");

        ComboBox<String> desdeCB = new ComboBox<>();
        ComboBox<String> hastaCB = new ComboBox<>();
        TextField intervaloTF = new TextField();

        for (int h = 7; h <= 22; h++) {
            desdeCB.getItems().add(String.format("%02d:00", h));
            desdeCB.getItems().add(String.format("%02d:30", h));
            hastaCB.getItems().add(String.format("%02d:00", h));
            hastaCB.getItems().add(String.format("%02d:30", h));
        }

        desdeCB.setValue("08:00");
        hastaCB.setValue("17:00");
        intervaloTF.setText("30");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        grid.add(l1, 0, 0); grid.add(desdeCB, 1, 0);
        grid.add(l2, 0, 1); grid.add(hastaCB, 1, 1);
        grid.add(l3, 0, 2); grid.add(intervaloTF, 1, 2);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK) {
                try {
                    // Validaciones
                    LocalTime inicio = LocalTime.parse(desdeCB.getValue());
                    LocalTime fin    = LocalTime.parse(hastaCB.getValue());
                    int intervalo    = Integer.parseInt(intervaloTF.getText());

                    if (!fin.isAfter(inicio)) {
                        showError("La hora fin debe ser posterior a la hora inicio");
                        return;
                    }
                    if (intervalo <= 0 || intervalo > 180) {
                        showError("Intervalo inválido (1 a 180 min)");
                        return;
                    }

                    LocalDate fecha = fechaDP.getValue();
                    if (fecha == null) {
                        showError("Seleccioná una fecha en el calendario");
                        return;
                    }

                    int diaSemana = fecha.getDayOfWeek().getValue(); // 1..7 (lunes=1)

                    long idMedico = Sesion.getUsuarioActual().getId();

                    AgendaDAO.agregarFila(
                            idMedico,
                            diaSemana,
                            inicio,
                            fin,
                            intervalo
                    );

                    showInfo("Horario agregado correctamente.");
                    cargarAgendaParaFecha(fecha);

                } catch (Exception ex) {
                    ex.printStackTrace();
                    showError("Error al cargar horario.");
                }
            }
        });
    }

    private void cargarAgendaParaFecha(LocalDate fecha) {
        datos.clear();
        if (fecha == null) return;

        try {
            long idMedico = Sesion.getUsuarioActual().getId();

            Map<Integer, List<AgendaDAO.AgendaRow>> agenda = AgendaDAO.cargarAgenda(idMedico);
            int dow = fecha.getDayOfWeek().getValue();

            List<AgendaDAO.AgendaRow> filas = agenda.get(dow);
            if (filas == null) return;

            for (AgendaDAO.AgendaRow row : filas) {
                LocalTime t = row.horaInicio;
                while (!t.isAfter(row.horaFin.minusMinutes(row.intervalo))) {
                    datos.add(new Slot(fecha, t));
                    t = t.plusMinutes(row.intervalo);
                }
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            showError("Error cargando agenda del médico");
        }
    }

    private void showError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg);
        a.setHeaderText(null);
        a.showAndWait();
    }

    private void showInfo(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, msg);
        a.setHeaderText(null);
        a.showAndWait();
    }
}
