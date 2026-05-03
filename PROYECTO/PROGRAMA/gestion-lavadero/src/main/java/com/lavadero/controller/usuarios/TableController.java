package com.lavadero.controller.usuarios;

import com.lavadero.interfaces.ModuloTableController;
import com.lavadero.model.Usuario;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class TableController implements Initializable, ModuloTableController<Usuario> {

// Atributos
    private FormController formController;

// Atributos FXML
    @FXML private TableView<Usuario> tablaUsuarios;
    @FXML private TableColumn<Usuario, Integer> colId;
    @FXML private TableColumn<Usuario, String> colUsername;
    @FXML private TableColumn<Usuario, String> colRol;
    @FXML private TableColumn<Usuario, String> colEstado;

// Al iniciar la pantalla
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        // Ajusta el contenido de la tabla al contenedor donde va ubicada.
        tablaUsuarios.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Asignarle a cada columna de que tipo es el valor que tienen que mostrar
        // Enlazar las columnas de la tabla con la clase Usuario
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colUsername.setCellValueFactory(new PropertyValueFactory<>("username"));
        colRol.setCellValueFactory(new PropertyValueFactory<>("rol"));

        // ESTADO (convertir de enum a String)
        colEstado.setCellValueFactory(cellData ->
                new SimpleStringProperty(
                        cellData.getValue().getEstado().toString()
                )
        );

        // Escuchar el click en la fila de la tabla y cargar el objeto Usuario en el Form y borrar mensaje del footer
        tablaUsuarios.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    if (newSelection != null && formController != null) {
                        formController.cargarUsuario(newSelection);
                        formController.borrarMensaje();
                    }
                }
        );
    }

// Métodos Interfaz
    // Cargar datos del form en la tabla
    @Override
    public void cargarTabla(List<Usuario> lista) {

        tablaUsuarios.getItems().setAll(lista);
    }

    // Obtener usuario seleccionada de la tabla
    @Override
    public Usuario getSeleccionado() {

        return tablaUsuarios.getSelectionModel().getSelectedItem();
    }

    // Obtener la tabla completa para exportar a PDF
    @Override
    public List<Usuario> getDatosTabla() {
        return tablaUsuarios.getItems();
    }

    // Quitar selección del usuario en la tabla
    @Override
    public void limpiarSeleccion() {

        tablaUsuarios.getSelectionModel().clearSelection();
    }

    // Controlador Table a Form
    @Override
    public void setFormController(Object formController) {

        this.formController = (FormController) formController;
    }
}//ENDCLASS
