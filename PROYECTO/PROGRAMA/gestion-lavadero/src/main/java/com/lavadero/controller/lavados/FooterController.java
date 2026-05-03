package com.lavadero.controller.lavados;

import com.lavadero.enums.Rol;
import com.lavadero.interfaces.ModuloFooterController;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;

import java.util.Optional;

public class FooterController implements ModuloFooterController {

// Atributos
    @FXML private Button btnActualizar;
    @FXML private Button btnEliminar;
    @FXML private Button btnInsertar;
    @FXML private Button btnLimpiar;
    @FXML private Button btnListar;
    @FXML private Button btnExportar;

    private FormController formController;

// Campos Formulario
    @FXML
    private Label lblMensaje;

// Acciones
    @FXML
    void insertar(ActionEvent event) {
        formController.insertarLavado();
    }

    @FXML
    void actualizar(ActionEvent event) {formController.actualizarLavado();}

    @FXML
    void eliminar(ActionEvent event) {

        // Ventana emergente de validación
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmación");
        alert.setHeaderText("Eliminar Lavado");
        alert.setContentText("¿Está seguro que desea eliminar este Lavado?");

        Optional<ButtonType> resultado = alert.showAndWait();

        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            formController.eliminarLavado();
        }
    }

    @FXML
    public void listarTodos(ActionEvent actionEvent) { formController.listarTodos();}

    @FXML
    void limpiar(ActionEvent actionEvent) {
        formController.limpiarForm();
    }

    @FXML
    void exportarTabla(ActionEvent event) {
        formController.exportarTablaLavados();
    }

// Métodos Interfaz
    // Mostar mensaje
    @Override
    public void mostrarMensaje(String mensaje) {
        lblMensaje.setText(mensaje);
    }

    // Limpiar mensaje
    @Override
    public void limpiarMensaje() {
        lblMensaje.setText("");
    }

    // Controlador Footer a Form
    @Override
    public void setFormController(Object formController) {
        this.formController = (FormController) formController;
    }

    // Deshabilitar botones
    @Override
    public void aplicarPermisos(Rol rol) {

        switch (rol) {
            case ADMIN:
                break;

            case OPERARIO:
                btnActualizar.setDisable(true);
                btnEliminar.setDisable(true);
                break;
        }
    }

}//ENDCLASS
