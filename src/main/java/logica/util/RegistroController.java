package logica.util;

import logica.dao.UsuarioDAO;
import logica.modelo.Usuario;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class RegistroController {
    @FXML private TextField nombreTF, apellidoTF, dniTF, correoTF, telefonoTF, direccionTF;
    @FXML private PasswordField passPF;
    @FXML private ComboBox<String> tipoUsuarioCB;
    @FXML private Label registroMsgL;

    @FXML
    public void initialize() {
        tipoUsuarioCB.getItems().setAll("PACIENTE", "MEDICO");
    }

    @FXML
    public void registrarseBAccion(ActionEvent e) {
        try {
            if (nombreTF.getText().isBlank() || apellidoTF.getText().isBlank() || dniTF.getText().isBlank() ||
                    correoTF.getText().isBlank() || telefonoTF.getText().isBlank() || direccionTF.getText().isBlank() ||
                    tipoUsuarioCB.getValue() == null) {
                registroMsgL.setText("Completá todos los campos"); return;
            }
            if (!dniTF.getText().matches("\\d+")) { registroMsgL.setText("DNI inválido"); return; }

            int dni = Integer.parseInt(dniTF.getText());
            if (UsuarioDAO.existeDni(dni)) { registroMsgL.setText("Ese DNI ya está registrado"); return; }

            Usuario u = new Usuario(0, dni, nombreTF.getText(), apellidoTF.getText(),
                    direccionTF.getText(), telefonoTF.getText(), correoTF.getText(), tipoUsuarioCB.getValue());

            if ("PACIENTE".equals(u.getRol())) {
                UsuarioDAO.crearPaciente(u, passPF.getText());
            } else {
                if (!UsuarioDAO.puedeRegistrarseComoMedico(dni)) { registroMsgL.setText("DNI no figura en padrón"); return; }
                UsuarioDAO.crearMedicoDesdePadron(u);
            }

            Stage st = (Stage)((Button)e.getSource()).getScene().getWindow();
            st.setScene(new Scene(FXMLLoader.load(getClass().getResource("/InicioSesion.fxml"))));
        } catch (Exception ex) { ex.printStackTrace(); registroMsgL.setText("Error al registrar"); }
    }

    @FXML
    public void volverBAccion(ActionEvent e) {
        try {
            Stage st = (Stage)((Button)e.getSource()).getScene().getWindow();
            st.setScene(new Scene(FXMLLoader.load(getClass().getResource("/InicioSesion.fxml"))));
        } catch (Exception ex) { ex.printStackTrace(); }
    }
}
