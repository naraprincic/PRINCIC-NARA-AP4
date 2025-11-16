package logica.util;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;

import java.net.URL;

public abstract class BaseController {

    protected abstract Node getMainNode();

    protected void goTo(String fxmlPath, Node anyNodeInScene, String onErrorMsg) {
        try {
            URL url = getClass().getResource(fxmlPath);
            if (url == null) {
                throw new IllegalStateException("No encontré el recurso FXML: " + fxmlPath);
            }
            Parent root = FXMLLoader.load(url);
            Stage stage = stageOf(anyNodeInScene);
            stage.setScene(new Scene(root));
        } catch (Exception ex) {
            ex.printStackTrace();
            err(onErrorMsg);
        }
    }

    protected Stage stageOf(Node n) {
        if (n == null || n.getScene() == null || n.getScene().getWindow() == null) {
            throw new IllegalStateException("No pude obtener el Stage desde el nodo proporcionado.");
        }
        return (Stage) n.getScene().getWindow();
    }

    protected void goMisTurnos(Node n)      { goTo(Views.MIS_TURNOS,    n, "No pude abrir Mis Turnos"); }
    protected void goSolicitar(Node n)      { goTo(Views.SOLICITAR,     n, "No pude abrir Solicitar Turno"); }
    protected void goBuscarMedico(Node n)   { goTo(Views.BUSCAR_MEDICO, n, "No pude abrir Buscar Médico"); }
    protected void goAgregarM(Node n)          { goTo(Views.ADMIN,         n, "No pude abrir Agregar Médico"); }
    protected void goMedico(Node n)          { goTo(Views.MEDICO,         n, "No pude abrir Médico"); }
    protected void goInicioSesion(Node n)   { goTo(Views.INICIO_SESION, n, "No pude abrir Inicio de sesión"); }
    protected void goRegistro(Node n)       { goTo(Views.REGISTRO,      n, "No pude abrir Registro"); }
    protected void goPerfil(Node n)         { goTo(Views.PERFIL_PACIENTE, n, "No pude abrir Perfil");}

    @FXML public void irPerfil() { goPerfil(getMainNode()); }
    @FXML public void irMisTurnos() { goMisTurnos(getMainNode()); }
    @FXML public void irSolicitarTurno() { goSolicitar(getMainNode()); }
    @FXML public void irBuscarMedico() { goBuscarMedico(getMainNode()); }
    @FXML public void irBuscarEspecialidades() { info("Sección en construcción"); }
    @FXML public void irRecetas() { info("Sección en construcción"); }
    @FXML public void irHistorial() { info("Sección en construcción"); }
    @FXML public void irInfo() { info("CIMAD – Demo TP"); }
    @FXML public void irAgregarM() { goAgregarM(getMainNode()); }
    @FXML public void irMedico() { goMedico(getMainNode()); }

    protected void err(String m)  { new Alert(Alert.AlertType.ERROR, m, ButtonType.OK).showAndWait(); }
    protected void info(String m) { new Alert(Alert.AlertType.INFORMATION, m, ButtonType.OK).showAndWait(); }
    protected void warn(String m) { new Alert(Alert.AlertType.WARNING, m, ButtonType.OK).showAndWait(); }
}
