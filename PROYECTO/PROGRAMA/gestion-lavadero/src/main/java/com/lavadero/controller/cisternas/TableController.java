package com.lavadero.controller.cisternas;

import com.lavadero.interfaces.ModuloTableController;
import com.lavadero.model.Cisterna;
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

public class TableController implements Initializable, ModuloTableController<Cisterna> {

// Atributos
    private FormController formController;

// Atributos FXML
    @FXML private TableView<Cisterna> tablaCisternas;
    @FXML private TableColumn<Cisterna, Integer> colId;
    @FXML private TableColumn<Cisterna, String> colMatricula;
    @FXML private TableColumn<Cisterna, String> colNombre;
    @FXML private TableColumn<Cisterna, String> colEstado;
    @FXML private TableColumn<Cisterna, String> colMaterial;
    @FXML private TableColumn<Cisterna, String> colCapacidad;
    @FXML private TableColumn<Cisterna, String> colAlta;

// Al iniciar la pantalla
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        // Ajusta el contenido de la tabla al contenedor donde va ubicada.
        tablaCisternas.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Asignarle a cada columna de que tipo es el valor que tienen que mostrar
        // Enlazar las columnas de la tabla con la clase Cisterna
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colMatricula.setCellValueFactory(new PropertyValueFactory<>("matricula"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("clienteNombre"));
        colMaterial.setCellValueFactory(new PropertyValueFactory<>("material"));
        colCapacidad.setCellValueFactory(new PropertyValueFactory<>("capacidadLitros"));

        // ESTADO (convertir de enum a String)
        colEstado.setCellValueFactory(cellData ->
                new SimpleStringProperty(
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

        // Escuchar el click en la fila de la tabla y cargar el objeto Cisterna en el Form y borrar mensaje del footer
        tablaCisternas.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    if (newSelection != null && formController != null) {
                        formController.cargarCisterna(newSelection);
                        formController.borrarMensaje();
                    }
                }
        );
    }

// Métodos Interfaz
    // Cargar datos del form en la tabla
    @Override
    public void cargarTabla(List<Cisterna> lista) {

        tablaCisternas.getItems().setAll(lista);
    }

    // Obtener cisterna seleccionada de la tabla
    @Override
    public Cisterna getSeleccionado() {

        return tablaCisternas.getSelectionModel().getSelectedItem();
    }

    // Obtener la tabla completa para exportar a PDF
    @Override
    public List<Cisterna> getDatosTabla() {
        return tablaCisternas.getItems();
    }

    // Quitar selección de la cisterna en la tabla
    @Override
    public void limpiarSeleccion() {

        tablaCisternas.getSelectionModel().clearSelection();
    }

    // Controlador Table a Form
    @Override
    public void setFormController(Object formController) {

        this.formController = (FormController) formController;
    }
}//ENDCLASS
