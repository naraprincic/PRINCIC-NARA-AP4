package logica.util;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import logica.dao.TurnoDAO;
import logica.modelo.Turno;

import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class MisTurnosController {

    @FXML private TableView<Turno> tabla;
    @FXML private TableColumn<Turno, String> colFecha;
    @FXML private TableColumn<Turno, String> colHora;
    @FXML private TableColumn<Turno, String> colEsp;
    @FXML private TableColumn<Turno, String> colMed;
    @FXML private TableColumn<Turno, String> colEst;
    @FXML private TableColumn<Turno, Void>   colAcc;

    private final ObservableList<Turno> datos = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        DateTimeFormatter df = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DateTimeFormatter hf = DateTimeFormatter.ofPattern("HH:mm");

        colFecha.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getFecha().format(df)));
        colHora.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getHora().format(hf)));
        colEsp.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getEspecialidad()));
        colMed.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getMedico()));
        colEst.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getEstado()));

        tabla.setItems(datos);

        cargarTurnosSegunRol();
        configurarAcciones();
    }

    private void cargarTurnosSegunRol() {
        var u = Sesion.getUsuarioActual();
        if (u == null) return;

        try {
            List<Turno> lista;

            if ("MEDICO".equalsIgnoreCase(u.getRol())) {
                lista = TurnoDAO.listarDeMedico(u.getId());
            } else {
                lista = TurnoDAO.listarDePaciente(u.getId());
            }

            datos.setAll(lista);

        } catch (SQLException ex) {
            ex.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Error cargando turnos").showAndWait();
        }
    }

    private void configurarAcciones() {
        var u = Sesion.getUsuarioActual();
        if (u == null) return;

        boolean esMedico = "MEDICO".equalsIgnoreCase(u.getRol());

        if (esMedico) {
            colAcc.setCellFactory(col -> new TableCell<>() {

                private final Button btnAtendido   = new Button("Atendido");
                private final Button btnNoAsistio  = new Button("No asistió");
                private final HBox cont = new HBox(5, btnAtendido, btnNoAsistio);

                {
                    btnAtendido.setOnAction(e -> cambiarEstado("ATENDIDO"));
                    btnNoAsistio.setOnAction(e -> cambiarEstado("NO_ASISTIO"));
                }

                private void cambiarEstado(String nuevo) {
                    Turno t = getTableView().getItems().get(getIndex());
                    try {
                        int n = TurnoDAO.cambiarEstadoComoMedico(t.getId(), u.getId(), nuevo);
                        if (n > 0) {
                            t.setEstado(nuevo);
                            tabla.refresh();
                        } else {
                            new Alert(Alert.AlertType.WARNING, "No se pudo cambiar el estado del turno").showAndWait();
                        }
                    } catch (SQLException ex) {
                        ex.printStackTrace();
                        new Alert(Alert.AlertType.ERROR, "Error al actualizar estado").showAndWait();
                    }
                }

                @Override
                protected void updateItem(Void item, boolean empty) {
                    super.updateItem(item, empty);
                    setGraphic(empty ? null : cont);
                }
            });

        } else {
            colAcc.setCellFactory(col -> new TableCell<>() {

                private final Button btnCancelar = new Button("Cancelar");
                {
                    btnCancelar.setOnAction(e -> {
                        Turno t = getTableView().getItems().get(getIndex());

                        Alert conf = new Alert(Alert.AlertType.CONFIRMATION, "¿Cancelar el turno del " + t.getFecha() + " a las " + t.getHora() + "?", ButtonType.OK, ButtonType.CANCEL);
                        conf.setHeaderText(null);
                        conf.showAndWait().ifPresent(bt -> {
                            if (bt == ButtonType.OK) {
                                try {
                                    int n = TurnoDAO.cancelar(t.getId(), u.getId());
                                    if (n > 0) {
                                        t.setEstado("CANCELADO");
                                        tabla.refresh();
                                    } else {
                                        new Alert(Alert.AlertType.WARNING, "No se pudo cancelar (puede que ya haya pasado o no esté AGENDADO)").showAndWait();
                                    }
                                } catch (SQLException ex) {
                                    ex.printStackTrace();
                                    new Alert(Alert.AlertType.ERROR, "Error al cancelar el turno").showAndWait();
                                }
                            }
                        });
                    });
                }

                @Override
                protected void updateItem(Void item, boolean empty) {
                    super.updateItem(item, empty);
                    setGraphic(empty ? null : btnCancelar);
                }
            });
        }
    }
}
