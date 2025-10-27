// logica/MedicoController.java
package logica;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;

public class MedicoController {
    @FXML private BorderPane root;
    @FXML private Label tituloL;

    @FXML
    public void initialize() {
        // al abrir, mostrar “Mis turnos”
        irMisTurnos();
    }

    @FXML
    public void irMisTurnos() {
        setCenter(load("/MedicoTurnos.fxml"));
        tituloL.setText("MIS TURNOS (MÉDICO)");
    }

    @FXML
    public void irAgenda() {
        setCenter(load("/AgendaMedico.fxml"));
        tituloL.setText("MI AGENDA");
    }

    private Node load(String fxml) {
        try { return FXMLLoader.load(getClass().getResource(fxml)); }
        catch (Exception ex) { ex.printStackTrace(); return new Label("No pude cargar: "+fxml); }
    }

    private void setCenter(Node n) { root.setCenter(n); }
}
