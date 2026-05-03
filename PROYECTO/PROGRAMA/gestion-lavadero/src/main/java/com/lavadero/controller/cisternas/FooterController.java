package com.lavadero.controller.cisternas;

import com.lavadero.enums.Rol;
import com.lavadero.interfaces.ModuloFooterController;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

public class FooterController implements ModuloFooterController {

    // Atributos
    @FXML private Button btnActualizar;
    @FXML private Button btnEliminar;
    @FXML private Button btnInsertar;
    @FXML private Button btnLimpiar;
    @FXML private Button btnBaja;
    @FXML private Button btnAlta;
    @FXML private Button btnExportar;

    private FormController formController;

// Campos Formulario
    @FXML
    private Label lblMensaje;

// Acciones
    @FXML
    void insertar(ActionEvent event) {
        formController.insertarCisterna();
    }

    @FXML
    void actualizar(ActionEvent event) {
        formController.actualizarCisterna();
    }

    @FXML
    void darAlta(ActionEvent event) {
        formController.cambiarEstadoActivo();
    }

    @FXML
    void darBaja(ActionEvent event) {
        formController.cambiarEstadoBaja();
    }

    @FXML
    void eliminar(ActionEvent event) {
        formController.eliminarCisterna();
    }

    @FXML
    void exportarTabla(ActionEvent event) {
        formController.exportarTablaCisternas();
    }

    @FXML
    void limpiar(ActionEvent actionEvent) {
        formController.limpiarForm();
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

    @Override
    public void aplicarPermisos(Rol rol) {

        switch (rol) {
            case ADMIN:
                break;

            case OPERARIO:
                btnActualizar.setDisable(true);
                btnEliminar.setDisable(true);
                btnBaja.setDisable(true);
                btnAlta.setDisable(true);
                break;
        }
    }
}//ENDCLASS
