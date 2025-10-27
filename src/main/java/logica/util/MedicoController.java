package logica.util;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;

import java.net.URL;

public class MedicoController {
    @FXML private BorderPane root;
    @FXML private Label tituloL;

    @FXML
    public void initialize() {
        irMisTurnos();
    }

    @FXML
    public void irMisTurnos() {
        setCenter(loadFXML("/MisTurnos.fxml"));
        if (tituloL != null) tituloL.setText("MIS TURNOS (MÉDICO)");
    }

    @FXML
    public void irAgenda() {
        setCenter(loadFXML("/AgendaMedico.fxml"));
        if (tituloL != null) tituloL.setText("MI AGENDA");
    }

    private Node loadFXML(String path) {
        try {
            URL url = getClass().getResource(path.startsWith("/") ? path : "/" + path);
            if (url == null) {
                throw new IllegalStateException("No encontré el recurso FXML en el classpath: " + path);
            }
            return FXMLLoader.load(url);
        } catch (Exception ex) {
            ex.printStackTrace();
            Alert a = new Alert(Alert.AlertType.ERROR, "No pude cargar: " + path);
            a.showAndWait();
            return new Label("No pude cargar: " + path);
        }
    }

    private void setCenter(Node n) {
        if (root == null) {
            throw new IllegalStateException("fx:id=\"root\" no está inyectado. ¿Tiene fx:id en Medico.fxml y controller correcto?");
        }
        root.setCenter(n);
    }
}
