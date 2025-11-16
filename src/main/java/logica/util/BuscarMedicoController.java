package logica.util;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import logica.dao.MedicoDAO;
import logica.modelo.Medico;
import javafx.scene.Node;

import java.sql.SQLException;
import java.util.List;

public class BuscarMedicoController extends BaseController {
    @FXML private TextField txtNombreApellidoMatricula;
    @FXML private TextField txtEspecialidad;
    @FXML private TableView<Medico> tabla;
    @FXML private TableColumn<Medico, String> colMedico;
    @FXML private TableColumn<Medico, String> colMatricula;
    @FXML private Label lblTotal;
    @FXML private TableColumn<Medico, String> colEspecialidades;

    private final ObservableList<Medico> datos = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colMedico.setCellValueFactory(c -> {
            Medico m = c.getValue();
            String ape = m.getApellido() == null ? "" : m.getApellido();
            String nom = m.getNombre()   == null ? "" : m.getNombre();
            String nombreCompleto = (ape.isBlank()? "" : ape) + (ape.isBlank() || nom.isBlank()? "" : ", ") + (nom.isBlank()? "" : nom);
            return new ReadOnlyStringWrapper(nombreCompleto);
        });
        colMatricula.setCellValueFactory(c -> new ReadOnlyStringWrapper(maybe(c.getValue().getMatricula()))
        );

        tabla.setItems(datos);
        colEspecialidades.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getEspecialidades())
        );
        txtNombreApellidoMatricula.setOnAction(e -> buscar());
        txtEspecialidad.setOnAction(e -> buscar());
    }

    private String maybe(String s) { return s == null ? "" : s; }

    @FXML
    public void buscar() {
        try {
            String t = txtNombreApellidoMatricula.getText();
            String esp = txtEspecialidad.getText();
            List<Medico> lista = MedicoDAO.buscar(t, esp);
            datos.setAll(lista);
            lblTotal.setText("Resultados: " + lista.size());
        } catch (SQLException ex) {
            ex.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Error buscando médicos", ButtonType.OK).showAndWait();
        }
    }

    @FXML
    public void limpiar() {
        txtNombreApellidoMatricula.clear();
        txtEspecialidad.clear();
        datos.clear();
        lblTotal.setText("Resultados: 0");
    }

    @Override
    protected Node getMainNode() {
        return tabla;
    }

}
