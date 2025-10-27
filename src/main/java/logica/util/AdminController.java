package logica.util;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import logica.dao.PadronDAO;
import logica.dao.PadronDAO.ItemPadron;

import java.sql.SQLException;
import java.util.Objects;

public class AdminController {
    @FXML private TextField dniTF, matriculaTF;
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
        recargar();

        colAcc.setCellFactory(tc -> new TableCell<>() {
            private final Button btn = new Button("Borrar");
            {
                btn.setStyle("-fx-background-color:#b3261e; -fx-text-fill:white; -fx-background-radius:12;");
                btn.setOnAction(e -> {
                    ItemPadron item = getTableView().getItems().get(getIndex());
                    var conf = new Alert(Alert.AlertType.CONFIRMATION,
                            "¿Borrar del padrón el DNI " + item.getDni() + "?", ButtonType.OK, ButtonType.CANCEL);
                    conf.setHeaderText(null);
                    conf.showAndWait().ifPresent(bt -> {
                        if (bt == ButtonType.OK) {
                            try {
                                PadronDAO.eliminar(item.getDni());
                                getTableView().getItems().remove(item);
                                info("Eliminado");
                            } catch (SQLException ex) {
                                ex.printStackTrace();
                                alert("Error eliminando");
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
                alert("DNI inválido (debe tener 8 dígitos numéricos)");
                return;
            }

            int dni = Integer.parseInt(dniTexto);
            String mat = matriculaTF.getText();
            if (mat == null || mat.isBlank()) {
                alert("Ingresá la matrícula");
                return;
            }


            if (PadronDAO.existeDni(dni)) PadronDAO.actualizar(dni, mat, true);
            else PadronDAO.agregar(dni, mat);

            recargar();
            dniTF.clear(); matriculaTF.clear();
            info("Guardado");
        } catch (SQLException ex) { ex.printStackTrace(); alert("Error guardando en padrón"); }
    }

    @FXML
    public void irAgregarMedico() {
        try {
            var root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/Admin.fxml")));
            Stage st = (Stage) tablaPadron.getScene().getWindow();
            st.setScene(new Scene((Parent) root));
        } catch (Exception ex) {
            ex.printStackTrace();
            err("No pude abrir Agregar Medico");
        }
    }

    @FXML public void salir() { ((Stage) tablaPadron.getScene().getWindow()).close(); }

    private void recargar() {
        try { datos.setAll(PadronDAO.listar()); }
        catch (SQLException ex) { ex.printStackTrace(); alert("Error cargando padrón"); }
    }

    private void alert(String m){ new Alert(Alert.AlertType.ERROR,m,ButtonType.OK).showAndWait(); }
    private void info(String m){ new Alert(Alert.AlertType.INFORMATION,m,ButtonType.OK).showAndWait(); }
    private void err(String m)  { new Alert(Alert.AlertType.ERROR, m, ButtonType.OK).showAndWait(); }
}
