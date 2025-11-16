package logica.util;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.stage.Stage;
import logica.dao.PadronDAO;
import logica.dao.PadronDAO.ItemPadron;

import java.sql.SQLException;

public class AdminController extends BaseController {

    @FXML private TextField dniTF, matriculaTF;
    @FXML private TableView<ItemPadron> tablaPadron;
    @FXML private TableColumn<ItemPadron, Number> colDni;
    @FXML private TableColumn<ItemPadron, String> colMat;
    @FXML private TableColumn<ItemPadron, Boolean> colHab;
    @FXML private TableColumn<ItemPadron, Void> colAcc;

    private final ObservableList<ItemPadron> datos = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colDni.setCellValueFactory(c ->
                new javafx.beans.property.SimpleIntegerProperty(c.getValue().getDni()));
        colMat.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getMatricula()));
        colHab.setCellValueFactory(c ->
                new javafx.beans.property.SimpleBooleanProperty(c.getValue().isHabilitado()));

        tablaPadron.setItems(datos);
        recargar();

        colAcc.setCellFactory(tc -> new TableCell<>() {
            private final Button btn = new Button("Borrar");
            {
                btn.setStyle("-fx-background-color:#b3261e; -fx-text-fill:white; -fx-background-radius:12;");
                btn.setOnAction(e -> {
                    ItemPadron item = getTableView().getItems().get(getIndex());
                    var conf = new Alert(
                            Alert.AlertType.CONFIRMATION,
                            "¿Borrar del padrón el DNI " + item.getDni() + "?",
                            ButtonType.OK,
                            ButtonType.CANCEL
                    );
                    conf.setHeaderText(null);
                    conf.showAndWait().ifPresent(bt -> {
                        if (bt == ButtonType.OK) {
                            try {
                                PadronDAO.eliminar(item.getDni());
                                getTableView().getItems().remove(item);
                                info("Eliminado"); // viene de BaseController
                            } catch (SQLException ex) {
                                ex.printStackTrace();
                                err("Error eliminando"); // BaseController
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

    @FXML
    public void agregar() {
        try {
            String dniTexto = dniTF.getText();
            if (dniTexto == null || !dniTexto.matches("\\d{8}")) {
                err("DNI inválido (debe tener 8 dígitos numéricos)");
                return;
            }

            int dni = Integer.parseInt(dniTexto);
            String mat = matriculaTF.getText();
            if (mat == null || mat.isBlank()) {
                err("Ingresá la matrícula");
                return;
            }

            if (PadronDAO.existeDni(dni)) {
                PadronDAO.actualizar(dni, mat, true);
            } else {
                PadronDAO.agregar(dni, mat);
            }

            recargar();
            dniTF.clear();
            matriculaTF.clear();
            info("Guardado"); // BaseController
        } catch (SQLException ex) {
            ex.printStackTrace();
            err("Error guardando en padrón"); // BaseController
        }
    }

    @FXML
    public void salir() {
        ((Stage) tablaPadron.getScene().getWindow()).close();
    }

    private void recargar() {
        try {
            datos.setAll(PadronDAO.listar());
        } catch (SQLException ex) {
            ex.printStackTrace();
            err("Error cargando padrón");
        }
    }

    @Override
    protected Node getMainNode() {
        return tablaPadron;
    }
}
