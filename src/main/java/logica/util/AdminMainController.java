package logica.util;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;

public class AdminMainController {

    @FXML private StackPane contentPane;

    @FXML
    public void initialize() {
        irPadron();
    }

    private void setCenter(String fxml) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
            Node nodo = loader.load();
            contentPane.getChildren().setAll(nodo);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML public void irPadron() {setCenter("/Padron.fxml");}
    @FXML public void irEspecialidades() {setCenter("/AdminEspecialidades.fxml");}

    @FXML
    public void cerrarSesion() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/InicioSesion.fxml"));
            Node root = loader.load();

            Stage stage = (Stage) contentPane.getScene().getWindow();
            stage.setScene(new Scene((javafx.scene.Parent) root));
            stage.setTitle("CIMAD - Inicio de sesión");
            stage.centerOnScreen();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
