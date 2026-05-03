package com.lavadero.controller.detalleRecetas;

import com.lavadero.interfaces.ModuloTableController;
import com.lavadero.model.DetalleReceta;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import java.math.BigDecimal;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class TableController implements Initializable, ModuloTableController<DetalleReceta> {

// Atributos
    private FormController formController;

// Atributos FXML
    @FXML private TableView<DetalleReceta> tablaDetalleRecetas;
    @FXML private TableColumn<DetalleReceta, String> colReceta;
    @FXML private TableColumn<DetalleReceta, String> colProducto;
    @FXML private TableColumn<DetalleReceta, String> colCantidad;
    @FXML private TableColumn<DetalleReceta, String> colPrecio;
    @FXML private TableColumn<DetalleReceta, BigDecimal> colCoste;

// Al iniciar la pantalla
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        // Ajusta el contenido de la tabla al contenedor donde va ubicada.
        tablaDetalleRecetas.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Asignarle a cada columna de que tipo es el valor que tienen que mostrar
        // Enlazar las columnas de la tabla con la clase DetalleReceta
        colReceta.setCellValueFactory(new PropertyValueFactory<>("recetaNombre"));
        colProducto.setCellValueFactory(new PropertyValueFactory<>("productoNombre"));
        colCantidad.setCellValueFactory(new PropertyValueFactory<>("cantidad"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precioProducto"));
        // COSTE (Calcular el precio detalleReceta total, .getCoste())
        colCoste.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleObjectProperty<>(
                        cellData.getValue().getCoste()  // getCoste -> método en DetalleReceta que calcula el ->
                )                                       // -> precio total del DetalleReceta (precio * cantidad)
        );

        // Escuchar el click en la fila de la tabla y cargar el objeto DetalleReceta en el Form y borrar mensaje del footer
        tablaDetalleRecetas.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    if (newSelection != null && formController != null) {
                        formController.cargarDetalleReceta(newSelection);
                        formController.borrarMensaje();
                    }
                }
        );
    }

// Métodos Interfaz
    // Cargar datos del form en la tabla
    @Override
    public void cargarTabla(List<DetalleReceta> lista) {

        tablaDetalleRecetas.getItems().setAll(lista);
    }

    // Obtener detalle receta seleccionado de la tabla
    @Override
    public DetalleReceta getSeleccionado() {

        return tablaDetalleRecetas.getSelectionModel().getSelectedItem();
    }

    // Obtener la tabla completa para exportar a PDF
    @Override
    public List<DetalleReceta> getDatosTabla() {
        return tablaDetalleRecetas.getItems();
    }

    // Quitar selección del detalle receta en la tabla
    @Override
    public void limpiarSeleccion() {

        tablaDetalleRecetas.getSelectionModel().clearSelection();
    }

    // Controlador Table a Form
    @Override
    public void setFormController(Object formController) {

        this.formController = (FormController) formController;
    }
}//ENDCLASS
