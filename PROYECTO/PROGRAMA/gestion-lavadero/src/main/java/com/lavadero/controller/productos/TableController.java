package com.lavadero.controller.productos;

import com.lavadero.interfaces.ModuloTableController;
import com.lavadero.model.Producto;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class TableController implements Initializable, ModuloTableController<Producto> {

// Atributos
    private FormController formController;

// Atributos FXML
    @FXML private TableView<Producto> tablaProductos;
    @FXML private TableColumn<Producto, Integer> colId;
    @FXML private TableColumn<Producto, String> colNombre;
    @FXML private TableColumn<Producto, String> colPrecio;
    @FXML private TableColumn<Producto, String> colEstado;
    @FXML private TableColumn<Producto, String> colDescripcion;

// Al iniciar la pantalla
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        // Ajusta el contenido de la tabla al contenedor donde va ubicada.
        tablaProductos.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Asignarle a cada columna de que tipo es el valor que tienen que mostrar
        // Enlazar las columnas de la tabla con la clase Producto
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colDescripcion.setCellValueFactory(new PropertyValueFactory<>("descripcion"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));

        // ESTADO (convertir de enum a String)
        colEstado.setCellValueFactory(cellData ->
                new SimpleStringProperty(
                        cellData.getValue().getEstado().toString()
                )
        );

        // Escuchar el click en la fila de la tabla y cargar el objeto Producto en el Form y borrar mensaje del footer
        tablaProductos.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    if (newSelection != null && formController != null) {
                        formController.cargarProducto(newSelection);
                        formController.borrarMensaje();
                    }
                }
        );
    }

// Métodos Interfaz
    // Cargar datos del form en la tabla
    @Override
    public void cargarTabla(List<Producto> lista) {

        tablaProductos.getItems().setAll(lista);
    }

    // Obtener cliente seleccionado de la tabla
    @Override
    public Producto getSeleccionado() {

        return tablaProductos.getSelectionModel().getSelectedItem();
    }

    // Obtener la tabla completa para exportar a PDF
    @Override
    public List<Producto> getDatosTabla() {
        return tablaProductos.getItems();
    }

    // Quitar selección del producto en la tabla
    @Override
    public void limpiarSeleccion() {

        tablaProductos.getSelectionModel().clearSelection();
    }

    // Controlador Table a Form
    @Override
    public void setFormController(Object formController) {

        this.formController = (FormController) formController;
    }
}//ENDCLASS
