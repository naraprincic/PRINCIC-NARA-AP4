package logica;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import logica.dao.TurnoDAO;
import logica.modelo.Turno;
import logica.util.Session;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.Locale;

public class MisTurnosController {

    @FXML private TableView<Turno> tabla;
    @FXML private TableColumn<Turno, String> colFecha;
    @FXML private TableColumn<Turno, String> colHora;
    @FXML private TableColumn<Turno, String> colEsp;
    @FXML private TableColumn<Turno, String> colMed;
    @FXML private TableColumn<Turno, String> colEst;
    @FXML private TableColumn<Turno, Void>   colAcc;
    @FXML private BorderPane root;

    private final ObservableList<Turno> datos = FXCollections.observableArrayList();

    private static final DateTimeFormatter FMT_FECHA =
            DateTimeFormatter.ofPattern("EEEE dd/MM").withLocale(new Locale("es", "AR"));
    private static final DateTimeFormatter FMT_HORA =
            DateTimeFormatter.ofPattern("HH:mm");

    @FXML
    public void initialize() {
        colFecha.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(c.getValue().getFecha().format(FMT_FECHA)));

        colHora.setCellValueFactory(c ->
                new ReadOnlyStringWrapper(c.getValue().getHora().format(FMT_HORA)));

        colEsp.setCellValueFactory(new PropertyValueFactory<>("especialidad"));
        colMed.setCellValueFactory(new PropertyValueFactory<>("medico"));
        colEst.setCellValueFactory(new PropertyValueFactory<>("estado"));

        colAcc.setCellFactory(tc -> new TableCell<>() {
            private final Button btn = new Button("Cancelar");
            {
                btn.setStyle("-fx-background-color:#b3261e; -fx-text-fill:white; -fx-background-radius:14;");
                btn.setOnAction(e -> {
                    Turno t = getTableView().getItems().get(getIndex());
                    try {
                        int ok = TurnoDAO.cancelar(t.getIdTurno(), Session.getUsuarioActual().getId());
                        if (ok == 1) {
                            getTableView().getItems().remove(t);
                            info("Turno cancelado.");
                        } else {
                            err("No se pudo cancelar (verificá estado/fecha).");
                        }
                    } catch (SQLException ex) {
                        ex.printStackTrace();
                        err("Error cancelando el turno.");
                    }
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btn);
            }
        });

        tabla.setItems(datos);
        cargarDatos();
    }

    private void cargarDatos() {
        try {
            List<Turno> lista = TurnoDAO.listarDePaciente(Session.getUsuarioActual().getId());
            datos.setAll(lista);
        } catch (SQLException ex) {
            ex.printStackTrace();
            err("No pude cargar tus turnos.");
        }
    }

    @FXML
    public void irSolicitarTurno() {
        try {
            var root = FXMLLoader.load(getClass().getResource("/Solicitar.fxml"));
            Stage st = (Stage) tabla.getScene().getWindow();
            st.setScene(new Scene((Parent) root));
        } catch (Exception ex) {
            ex.printStackTrace();
            err("No pude abrir Solicitar Turno");
        }
    }

    @FXML
    public void irMisTurnos() {
        try {
            var root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/MisTurnos.fxml")));
            Stage st = (Stage) tabla.getScene().getWindow();
            st.setScene(new Scene((Parent) root));
        } catch (Exception ex) {
            ex.printStackTrace();
            err("No pude abrir Mis Turnos");
        }
    }

    @FXML public void irBuscarMedico() { alertInfo("Sección en construcción"); }
    @FXML public void irBuscarEspecialidades() { alertInfo("Sección en construcción"); }
    @FXML public void irRecetas() { alertInfo("Sección en construcción"); }
    @FXML public void irHistorial() { alertInfo("Sección en construcción"); }
    @FXML public void irPerfil() { alertInfo("Sección en construcción"); }
    @FXML public void irInfo() { alertInfo("CIMAD – Demo TP"); }

    private void err(String m)  { new Alert(Alert.AlertType.ERROR, m, ButtonType.OK).showAndWait(); }
    private void info(String m) { new Alert(Alert.AlertType.INFORMATION, m, ButtonType.OK).showAndWait(); }
    private void alertInfo(String m) { new Alert(Alert.AlertType.INFORMATION, m, ButtonType.OK).showAndWait(); }
}