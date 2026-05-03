package com.lavadero.controller.clientes;

import com.lavadero.interfaces.ModuloTableController;
import com.lavadero.model.Cliente;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

public class TableController implements Initializable, ModuloTableController<Cliente> {

// Atributos
    private FormController formController;

// Atributos FXML
    @FXML private TableView<Cliente> tablaClientes;
    @FXML private TableColumn<Cliente, Integer> colId;
    @FXML private TableColumn<Cliente, String> colNombre;
    @FXML private TableColumn<Cliente, String> colEstado;
    @FXML private TableColumn<Cliente, String> colDniCif;
    @FXML private TableColumn<Cliente, String> colAlta;
    @FXML private TableColumn<Cliente, String> colEmail;
    @FXML private TableColumn<Cliente, String> colTelefono;
    @FXML private TableColumn<Cliente, String> colDireccion;

// Al iniciar la pantalla
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        // Ajusta el contenido de la tabla al contenedor donde va ubicada.
        tablaClientes.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Asignarle a cada columna de que tipo es el valor que tienen que mostrar
        // Enlazar las columnas de la tabla con la clase Cliente
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colDniCif.setCellValueFactory(new PropertyValueFactory<>("dniCif"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colDireccion.setCellValueFactory(new PropertyValueFactory<>("direccion"));

        // ESTADO (convertir de enum a String)
        colEstado.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(
                        cellData.getValue().getEstado().toString()
                )
        );
        // FECHA (convertir de LocalDateTime a String formateado)
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        colAlta.setCellValueFactory(cellData ->
                new SimpleStringProperty(
                        cellData.getValue().getFechaAlta() != null
                                ? cellData.getValue().getFechaAlta().format(formatter)
                                : ""
                )
        );

        // Escuchar el click en la fila de la tabla y cargar el objeto Cliente en el Form y borrar mensaje del footer
        tablaClientes.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    if (newSelection != null && formController != null) {
                        formController.cargarCliente(newSelection);
                        formController.borrarMensaje();
                    }
                }
        );
    }

// Métodos Interfaz
    // Cargar datos del form en la tabla
    @Override
    public void cargarTabla(List<Cliente> lista) {

        tablaClientes.getItems().setAll(lista);
    }

    // Obtener cliente seleccionado de la tabla
    @Override
    public Cliente getSeleccionado() {

        return tablaClientes.getSelectionModel().getSelectedItem();
    }

    // Obtener la tabla completa para exportar a PDF
    @Override
    public List<Cliente> getDatosTabla() {
        return tablaClientes.getItems();
    }

    // Quitar selección del cliente en la tabla
    @Override
    public void limpiarSeleccion() {

        tablaClientes.getSelectionModel().clearSelection();
    }

    // Controlador Table a Form
    @Override
    public void setFormController(Object formController) {

        this.formController = (FormController) formController;
    }
}//ENDCLASS
