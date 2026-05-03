package com.lavadero.controller.detalleRecetas;

import com.lavadero.enums.Rol;
import com.lavadero.interfaces.ModuloFooterController;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import java.util.Optional;

public class FooterController implements ModuloFooterController {

// Atributos
    @FXML private Button btnActualizar;
    @FXML private Button btnEliminar;
    @FXML private Button btnInsertar;
    @FXML private Button btnLimpiar;
    @FXML private Button btnExportar;

    private FormController formController;

// Campos Formulario
    @FXML
    private Label lblMensaje;

// Acciones
    @FXML
    void insertar(ActionEvent event) {
        formController.insertarDetalleReceta();
    }

    @FXML
    void actualizar(ActionEvent event) {
        formController.actualizarDetalleReceta();
    }

    @FXML
    void eliminar(ActionEvent event) {

        // Ventana emergente de validación
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmación");
        alert.setHeaderText("Eliminar Detalle Receta");
        alert.setContentText("¿Está seguro que desea eliminar este Detalle Receta?");

        Optional<ButtonType> resultado = alert.showAndWait();

        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            formController.eliminarDetalleReceta();
        }
    }

    @FXML
    void limpiar(ActionEvent actionEvent) {
        formController.limpiarForm();
    }

    @FXML
    void exportarTabla(ActionEvent event) {formController.exportarTablaDetalleRecetas();}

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

