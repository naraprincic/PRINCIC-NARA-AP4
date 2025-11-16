package logica.util;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class MedicoController extends BaseController {

    @FXML private BorderPane root;
    @FXML private Label tituloL;

    @Override
    protected Node getMainNode() {
        return root;
    }

    @FXML
    public void initialize() {
        irMisTurnosMedico();
    }

    @FXML
    public void irMisTurnosMedico() {
        cargarVista("/MisTurnos.fxml", "MIS TURNOS (MÉDICO)");
    }

    @FXML
    public void irAgenda() {
        cargarVista("/AgendaMedico.fxml", "MI AGENDA");
    }

    @FXML
    public void irPerfilMedico() {
        cargarVista("/Perfil.fxml", "MI PERFIL");
    }

    @FXML
    public void irHistoriaClinica() {
        cargarVista(Views.HISTORIA_MEDICO, "HISTORIA CLÍNICA");
    }


    private void cargarVista(String fxmlPath, String titulo) {
        try {
            URL url = getClass().getResource(fxmlPath);
            if (url == null) {
                throw new IllegalStateException("No encontré el recurso FXML: " + fxmlPath);
            }

            FXMLLoader loader = new FXMLLoader(url);
            Node contenido = loader.load();

            root.setCenter(contenido);
            if (tituloL != null) {
                tituloL.setText(titulo);
            }

        } catch (IOException ex) {
            ex.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "No pude cargar la vista: " + fxmlPath).showAndWait();
        }
    }

    @FXML
    public void cerrarSesion() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/InicioSesion.fxml"));
            Node loginRoot = loader.load();

            Stage stage = (Stage) root.getScene().getWindow();
            stage.setScene(new Scene((javafx.scene.Parent) loginRoot));
            stage.setTitle("CIMAD - Inicio de sesión");
            stage.centerOnScreen();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
