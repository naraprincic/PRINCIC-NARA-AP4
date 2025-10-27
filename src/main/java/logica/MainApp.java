package logica.util;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader fxml = new FXMLLoader(getClass().getResource("/InicioSesion.fxml"));
        stage.setScene(new Scene(fxml.load()));
        stage.setTitle("CIMAD");
        stage.show();
    }


    public static void main(String[] args) { launch(args); }
}
