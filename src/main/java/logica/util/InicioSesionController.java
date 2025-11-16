package logica.util;

import logica.dao.UsuarioDAO;
import logica.modelo.Usuario;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.net.URL;

public class InicioSesionController {

    @FXML private TextField usuarioTF;
    @FXML private PasswordField passPF;
    @FXML private Label inicioSMsgL;

    @FXML
    public void inicioSBAccion(ActionEvent e) {
        try {
            String txt = usuarioTF.getText();
            if (txt == null || !txt.matches("\\d+")) {
                inicioSMsgL.setText("Ingresá un DNI válido");
                return;
            }

            Usuario u = UsuarioDAO.buscarPorDni(Integer.parseInt(txt));
            if (u == null) {
                inicioSMsgL.setText("No existe un usuario con ese DNI");
                return;
            }

            Sesion.setUsuarioActual(u);

            String rol = u.getRol() == null ? "" : u.getRol().toUpperCase();
            String fxml;
            String titulo;

            switch (rol) {
                case "ADMIN":
                    fxml   = Views.ADMIN;
                    titulo = "CIMAD - Panel Admin";
                    break;
                case "MEDICO":
                    fxml   = Views.MEDICO;
                    titulo = "CIMAD - Panel Médico";
                    break;
                case "PACIENTE":
                default:

                    fxml   = Views.PACIENTE_MAIN;
                    titulo = "CIMAD - Turnos";
                    break;
            }

            URL vista = getClass().getResource(fxml);
            if (vista == null) {
                inicioSMsgL.setText("No encuentro la vista: " + fxml + " (revisá /resources)");
                return;
            }

            Stage st = (Stage) ((Button) e.getSource()).getScene().getWindow();
            st.setScene(new Scene(FXMLLoader.load(vista)));
            st.setTitle(titulo);
            st.show();

        } catch (Exception ex) {
            ex.printStackTrace();
            inicioSMsgL.setText("Error al iniciar sesión");
        }
    }

    @FXML
    public void registrarseBAccion(ActionEvent e) {
        try {
            Stage st = (Stage) ((Button) e.getSource()).getScene().getWindow();
            st.setScene(new Scene(
                    FXMLLoader.load(getClass().getResource(Views.REGISTRO))
            ));
        } catch (Exception ex) {
            ex.printStackTrace();
            inicioSMsgL.setText("No se pudo abrir Registro");
        }
    }

    @FXML
    public void volverBAccion(ActionEvent e) {
        ((Stage) ((Button) e.getSource()).getScene().getWindow()).close();
    }
}
