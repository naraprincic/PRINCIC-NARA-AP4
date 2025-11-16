package logica.util;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class PacienteMainController extends BaseController {

    @FXML
    private StackPane contentPane;

    @Override
    protected Node getMainNode() {
        return contentPane;
    }

    @FXML
    public void initialize() {
        irMisTurnos();
    }

    private void cargarVista(String fxmlPath) {
        try {
            URL url = getClass().getResource(fxmlPath);
            if (url == null) {
                throw new IllegalStateException("No encontré el recurso FXML: " + fxmlPath);
            }

            FXMLLoader loader = new FXMLLoader(url);
            Node contenido = loader.load();

            contentPane.getChildren().setAll(contenido);

        } catch (IOException ex) {
            ex.printStackTrace();
            err("No pude cargar la vista: " + fxmlPath);
        }
    }


    @FXML
    @Override
    public void irMisTurnos() {
        cargarVista(Views.MIS_TURNOS);
    }

    @FXML
    @Override
    public void irPerfil() {
        cargarVista(Views.PERFIL_PACIENTE);
    }

    @FXML
    @Override
    public void irSolicitarTurno() {
        cargarVista(Views.SOLICITAR);
    }

    @FXML
    @Override
    public void irBuscarMedico() {
        cargarVista(Views.BUSCAR_MEDICO);
    }

    @FXML
    @Override
    public void irHistorial() {
        cargarVista(Views.HISTORIAL_PACIENTE);
    }

    @FXML
    @Override
    public void irRecetas() {
        info("Recetas - sección en construcción");
    }

    @FXML
    @Override
    public void irInfo() {
        info("CIMAD – Panel Paciente (demo TP)");
    }

    @FXML
    public void cerrarSesion() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(Views.INICIO_SESION));
            Node loginRoot = loader.load();

            Stage stage = (Stage) contentPane.getScene().getWindow();
            stage.setScene(new Scene((javafx.scene.Parent) loginRoot));
            stage.setTitle("CIMAD - Inicio de sesión");
            stage.centerOnScreen();
        } catch (IOException e) {
            e.printStackTrace();
            err("No pude volver a la pantalla de inicio de sesión");
        }
    }
}
