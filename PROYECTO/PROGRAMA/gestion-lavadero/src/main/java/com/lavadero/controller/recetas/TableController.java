package com.lavadero.controller.recetas;

import com.lavadero.interfaces.ModuloTableController;
import com.lavadero.model.Receta;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class TableController implements Initializable, ModuloTableController<Receta> {

// Atributos
    private FormController formController;

// Atributos FXML
    @FXML private TableView<Receta> tablaRecetas;
    @FXML private TableColumn<Receta, Integer> colId;
    @FXML private TableColumn<Receta, String> colNombre;
    @FXML private TableColumn<Receta, String> colTipo;
    @FXML private TableColumn<Receta, String> colTiempo;
    @FXML private TableColumn<Receta, String> colEstado;
    @FXML private TableColumn<Receta, String> colDescripcion;

// Al iniciar la pantalla
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        // Ajusta el contenido de la tabla al contenedor donde va ubicada.
        tablaRecetas.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Asignarle a cada columna de que tipo es el valor que tienen que mostrar
        // Enlazar las columnas de la tabla con la clase Receta
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colTiempo.setCellValueFactory(new PropertyValueFactory<>("tiempo"));
        colDescripcion.setCellValueFactory(new PropertyValueFactory<>("descripcion"));

        // ESTADO (convertir de enum a String)
        colEstado.setCellValueFactory(cellData ->
                new SimpleStringProperty(
                        cellData.getValue().getEstado().toString()
                )
        );

        // Escuchar el click en la fila de la tabla y cargar el objeto Receta en el Form y borrar mensaje del footer
        tablaRecetas.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    if (newSelection != null && formController != null) {
                        formController.cargarReceta(newSelection);
                        formController.borrarMensaje();
                    }
                }
        );
    }

// Métodos Interfaz
    // Cargar datos del form en la tabla
    @Override
    public void cargarTabla(List<Receta> lista) {

        tablaRecetas.getItems().setAll(lista);
    }

    // Obtener receta seleccionada de la tabla
    @Override
    public Receta getSeleccionado() {

        return tablaRecetas.getSelectionModel().getSelectedItem();
    }

    // Obtener la tabla completa para exportar a PDF
    @Override
    public List<Receta> getDatosTabla() {
        return tablaRecetas.getItems();
    }

    // Quitar selección de la receta en la tabla
    @Override
    public void limpiarSeleccion() {

        tablaRecetas.getSelectionModel().clearSelection();
    }

    // Controlador Table a Form
    @Override
    public void setFormController(Object formController) {

        this.formController = (FormController) formController;
    }


}//ENDCLASS
