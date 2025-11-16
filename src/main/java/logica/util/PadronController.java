package logica.util;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import logica.dao.PadronDAO;
import logica.dao.PadronDAO.ItemPadron;

import java.sql.SQLException;

public class PadronController {

    @FXML private TextField dniTF;
    @FXML private TextField matriculaTF;

    @FXML private TableView<ItemPadron> tablaPadron;
    @FXML private TableColumn<ItemPadron, Number> colDni;
    @FXML private TableColumn<ItemPadron, String> colMat;
    @FXML private TableColumn<ItemPadron, Boolean> colHab;
    @FXML private TableColumn<ItemPadron, Void> colAcc;

    private final ObservableList<ItemPadron> datos = FXCollections.observableArrayList();

    @FXML
    public void initialize() {

        colDni.setCellValueFactory(c -> new javafx.beans.property.SimpleIntegerProperty(c.getValue().getDni()));
        colMat.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getMatricula()));
        colHab.setCellValueFactory(c -> new javafx.beans.property.SimpleBooleanProperty(c.getValue().isHabilitado()));
        tablaPadron.setItems(datos);

        cargarDatos();

        colAcc.setCellFactory(tc -> new TableCell<>() {
            private final Button btn = new Button("Borrar");

            {
                btn.setStyle("-fx-background-color:#b3261e; -fx-text-fill:white; -fx-background-radius:12;");

                btn.setOnAction(e -> {
                    ItemPadron item = getTableView().getItems().get(getIndex());

                    var conf = new Alert(Alert.AlertType.CONFIRMATION, "¿Borrar del padrón el DNI " + item.getDni() + "?", ButtonType.OK, ButtonType.CANCEL);conf.setHeaderText(null);

                    conf.showAndWait().ifPresent(bt -> {
                        if (bt == ButtonType.OK) {
                            try {
                                PadronDAO.eliminar(item.getDni());
                                datos.remove(item);
                            } catch (SQLException ex) {
                                ex.printStackTrace();
                                new Alert(Alert.AlertType.ERROR, "Error eliminando").show();
                            }
                        }
                    });
                });
            }

            @Override
            protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : btn);
            }
        });
    }

    private void cargarDatos() {
        try {
            datos.setAll(PadronDAO.listar());
        } catch (SQLException ex) {
            ex.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Error cargando padrón").show();
        }
    }

    @FXML
    public void agregar() {
        try {
            String dniTxt = dniTF.getText();
            if (dniTxt == null || !dniTxt.matches("\\d{8}")) {
                new Alert(Alert.AlertType.ERROR, "DNI inválido").show();
                return;
            }

            String mat = matriculaTF.getText();
            if (mat == null || mat.isBlank()) {
                new Alert(Alert.AlertType.ERROR, "Ingresá la matrícula").show();
                return;
            }

            int dni = Integer.parseInt(dniTxt);

            if (PadronDAO.existeDni(dni)) {
                PadronDAO.actualizar(dni, mat, true);
            } else {
                PadronDAO.agregar(dni, mat);
            }

            cargarDatos();
            dniTF.clear();
            matriculaTF.clear();

        } catch (Exception ex) {
            ex.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Error guardando en padrón").show();
        }
    }
}
