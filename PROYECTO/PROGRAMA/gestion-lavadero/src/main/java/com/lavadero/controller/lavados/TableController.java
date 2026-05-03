package com.lavadero.controller.lavados;

import com.lavadero.interfaces.ModuloTableController;
import com.lavadero.model.Lavado;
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

public class TableController implements Initializable, ModuloTableController<Lavado> {

// Atributos
    private FormController formController;

// Atributos FXML
@FXML private TableView<Lavado> tablaLavados;
    @FXML private TableColumn<Lavado, Integer> colId;
    @FXML private TableColumn<Lavado, String> colCliente;
    @FXML private TableColumn<Lavado, String> colCisterna;
    @FXML private TableColumn<Lavado, String> colReceta;
    @FXML private TableColumn<Lavado, String> colUsuario;
    @FXML private TableColumn<Lavado, String> colFecha;
    @FXML private TableColumn<Lavado, Double> colPrecio;
    @FXML private TableColumn<Lavado, String> colObservaciones;

// Al iniciar la pantalla
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        // Ajusta el contenido de la tabla al contenedor donde va ubicada.
        tablaLavados.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Asignarle a cada columna de que tipo es el valor que tienen que mostrar
        // Enlazar las columnas de la tabla con la clase Cisterna
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colCliente.setCellValueFactory(new PropertyValueFactory<>("clienteNombre"));
        colCisterna.setCellValueFactory(new PropertyValueFactory<>("cisternaMatricula"));
        colReceta.setCellValueFactory(new PropertyValueFactory<>("recetaNombre"));
        colUsuario.setCellValueFactory(new PropertyValueFactory<>("usuarioNombre"));
        colPrecio.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colObservaciones.setCellValueFactory(new PropertyValueFactory<>("observaciones"));

        // FECHA (convertir de LocalDateTime a String formateado)
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        colFecha.setCellValueFactory(cellData ->
                new SimpleStringProperty(
                        cellData.getValue().getFechaInicio() != null
                                ? cellData.getValue().getFechaInicio().format(formatter)
                                : ""
                )
        );

        // Escuchar el click en la fila de la tabla y cargar los datos del objeto Lavado en el Form Datos y borrar mensaje del footer
        tablaLavados.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    if (newSelection != null && formController != null) {
                        formController.cargarLavado(newSelection);
                        formController.borrarMensaje();
                    }
                }
        );
    }

// Métodos Interfaz
    // Cargar datos del form en la tabla
    @Override
    public void cargarTabla(List<Lavado> lista) {

        tablaLavados.getItems().setAll(lista);
    }

    // Obtener lavado seleccionado de la tabla
    @Override
    public Lavado getSeleccionado() {

        return tablaLavados.getSelectionModel().getSelectedItem();
    }

    // Obtener la tabla completa para exportar a PDF
    @Override
    public List<Lavado> getDatosTabla() {
        return tablaLavados.getItems();
    }

    // Quitar selección del lavado en la tabla
    @Override
    public void limpiarSeleccion() {

        tablaLavados.getSelectionModel().clearSelection();
    }

    // Controlador Table a Form
    @Override
    public void setFormController(Object formController) {

        this.formController = (FormController) formController;
    }
}//ENDCLASS
