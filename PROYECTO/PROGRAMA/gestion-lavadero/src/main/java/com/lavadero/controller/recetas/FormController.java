package com.lavadero.controller.recetas;

import com.lavadero.dao.RecetaDAO;
import com.lavadero.interfaces.ModuloFormController;
import com.lavadero.model.Receta;
import com.lavadero.model.Usuario;
import com.lavadero.session.SesionUsuario;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.net.URL;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class FormController implements Initializable, ModuloFormController {

// Atributos
    private Receta receta = new Receta();
    private RecetaDAO dao = new RecetaDAO();
    private List<Receta> list = new ArrayList<>();
    private Integer idReceta;
    private int tiempo;
    private int resultado;
    private Usuario usuarioActual = new Usuario();      // Almacenamos el usuario logueado

    private TableController tableController;
    private FooterController footerController;

// Atributos FXML
    @FXML private ComboBox<String> cbEstadoFiltro;
    @FXML private TextField txtNombre;
    @FXML private TextField txtFiltroNombre;
    @FXML private TextField txtTiempo;
    @FXML private TextField txtTipo;
    @FXML private TextField txtDescripcion;

// Al iniciar la pantalla
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        // Obtener los valores de ComboBox e inicializar con "Todos"
        cbEstadoFiltro.getItems().addAll("Todos", "Activo", "Baja");
        cbEstadoFiltro.setValue("Todos"); // valor por defecto

        // Obtener el usuario logueado
        this.usuarioActual = SesionUsuario.getUsuario();  // con this. hacemos referencia al atributo de la clase
    }

// Acciones del botón BUSCAR
    // Estado
    @FXML
    void filtrarEstado(ActionEvent event) {

        try {
            // Activo
            if (cbEstadoFiltro.getValue().equals("Activo")){
                list = dao.findAllActivo();
            }
            // Baja
            else if (cbEstadoFiltro.getValue().equals("Baja")){
                list = dao.findAllBaja();
            }
            // Todos
            else {
                list = dao.findAll();
            }
            tableController.cargarTabla(list);

            footerController.mostrarMensaje(        // Pasar String mediante resultado método list.isEmpty()
                    list.isEmpty()
                            ? "No se han encontrado resultados"       // if
                            : list.size() + " recetas encontradas"    // else
            );

        } catch (SQLException e) {
            footerController.mostrarMensaje("❌❌ Error al realizar la consulta ❌❌");
            throw new RuntimeException(e);
        }
    }

    @FXML
    void filtrarTexto(ActionEvent event) {

        try {
            if(txtFiltroNombre.getText().isBlank()){        // Campo vacío o con espacios
                footerController.mostrarMensaje("Introduce texto en el campo");

            }else {
                list = dao.searchByNombre(txtFiltroNombre.getText().trim());
                tableController.cargarTabla(list);

                footerController.mostrarMensaje(   // Pasar String mediante resultado método list.isEmpty()
                        list.isEmpty()
                                ? "No se han encontrado resultados"         // if
                                : list.size() + " Resultados encontrados"   // else
                );
            }

        } catch (SQLException e) {
            footerController.mostrarMensaje("❌❌ Error al realizar la consulta ❌❌");
            throw new RuntimeException(e);
        }
    }

// Métodos interfaz
   // Cargar la tabla Recetas Activo y mostrar mensaje en el footer.
   // Llamado desde MainController
    @Override
    public void iniciar() {

        try {
            list = dao.findAllActivo();
            tableController.cargarTabla(list);
            footerController.mostrarMensaje(    // Pasar String mediante resultado método list.isEmpty()
                    list.isEmpty()
                            ? "No hay recetas activas"                         // if
                            : list.size() + " recetas activas cargados ✔✔"    // else
            );

        } catch (SQLException e) {
            footerController.mostrarMensaje("❌❌ Error al cargar recetas ❌❌");
        }
    }

    // Controlador Form a Table
    @Override
    public void setTableController(Object tableController) {
        this.tableController = (TableController) tableController;
    }

    // Controlador Form a Footer
    @Override
    public void setFooterController(Object footerController) {
        this.footerController = (FooterController) footerController;
        // Aplicar habilitaciones a los botones del footer en función del Rol del usuario logueado
        this.footerController.aplicarPermisos(usuarioActual.getRol());
    }

// MÉTODOS
    // TABLE
    // Rellernar los campos de DATOS RECETA al seleccionar una fila de la tabla
    public void cargarReceta(Receta receta) {

        if (receta == null) return;

        txtNombre.setText(receta.getNombre());
        txtTipo.setText(receta.getTipo());
        txtTiempo.setText(String.valueOf(receta.getTiempo()));
        txtDescripcion.setText(receta.getDescripcion());

    }

    // FOOTER
    public void insertarReceta() {

        // Si los campos Nombre, Tipo o Tiempo están vacios o con espacios
        if (txtNombre.getText().isBlank() || txtTipo.getText().isBlank() || txtTiempo.getText().isBlank()) {
            footerController.mostrarMensaje("❌❌ Los campos Nombre, Tipo y Tiempo han de estar rellenos ❌❌");
            return;
        }

        // Si Tiempo no es un número o es menor o igual a cero
        try {
            tiempo = Integer.parseInt(txtTiempo.getText());

            if (tiempo <= 0) {
                footerController.mostrarMensaje("❌❌ El tiempo ha de ser mayor a cero ❌❌");
                return;
            }

        } catch (NumberFormatException e) {
            footerController.mostrarMensaje("❌❌ El valor introducido no es un número ❌❌");
            return;
        }

        try {
            receta.setNombre(txtNombre.getText());
            receta.setTipo(txtTipo.getText());
            receta.setTiempo(Integer.parseInt(txtTiempo.getText()));
            receta.setDescripcion(txtDescripcion.getText());

            dao.insert(receta);

            iniciar(); // Refresca tabla y mostrar Recetas Activo incluida la insertada
            limpiarForm();
            footerController.mostrarMensaje("✔✔ Receta insertada: " + receta.getInfo());

        } catch (SQLException e) {
            // 23505 -> Código de PSQLException: duplicate key value violates unique constraint, porque nombre es UNIQUE
            footerController.mostrarMensaje(   // Pasar String mediante resultado método "23505".equals(e.getSQLState())
                    "23505".equals(e.getSQLState())
                            ? "❌❌ Error: El nombre de la receta ya existe en la base de datos ❌❌"   // if
                            : "❌❌ Error al insertar una receta ❌❌"                                  // else
            );
        }
    }

    public void actualizarReceta() {

        receta = tableController.getSeleccionado();

        // Si no se selecciona ninguna receta
        if (receta == null) {
            footerController.mostrarMensaje("Selecciona una receta de la tabla");
            return;
        }

        // Si los campos Nombre, Tipo o Tiempo están vacios o con espacios
        else if (txtNombre.getText().isBlank() || txtTipo.getText().isBlank() || txtTiempo.getText().isBlank()) {
            footerController.mostrarMensaje("❌❌ Los campos Nombre, Tipo y Tiempo han de estar rellenos ❌❌");
            return;
        }

        // Si Tiempo no es un número o es menor o igual a cero
        try {
            tiempo = Integer.parseInt(txtTiempo.getText());

            if (tiempo <= 0) {
                footerController.mostrarMensaje("❌❌ El tiempo ha de ser mayor a cero ❌❌");
                return;
            }

        } catch (NumberFormatException e) {
            footerController.mostrarMensaje("❌❌ El valor introducido no es un número ❌❌");
            return;
        }

        try {
            receta.setNombre(txtNombre.getText());
            receta.setTipo(txtTipo.getText());
            receta.setTiempo(Integer.parseInt(txtTiempo.getText()));
            receta.setDescripcion(txtDescripcion.getText());
            receta.setId(receta.getId());

            dao.update(receta);

            iniciar(); // Refresca tabla y mostrar Recetas Activo
            limpiarForm();
            footerController.mostrarMensaje("✔✔ Receta actualizada: " + receta.getNombre());

        } catch (SQLException e) {
            // 23505 -> Código de PSQLException: duplicate key value violates unique constraint, porque nombre es UNIQUE
            footerController.mostrarMensaje(   // Pasar String mediante resultado método "23505".equals(e.getSQLState())
                    "23505".equals(e.getSQLState())
                            ? "❌❌ Error: El nombre ya existe en la base de datos ❌❌"   // if
                            : "❌❌ Error al insertar una receta ❌❌"                     // else
            );
        }
    }

    public void cambiarEstadoActivo(){
        receta = tableController.getSeleccionado();

        if (receta == null) {
            footerController.mostrarMensaje("Selecciona una receta");
            return;
        }

        try {
            idReceta = receta.getId();

            resultado = dao.activar(idReceta);

            if (resultado > 0){
                iniciar(); // Refresca tabla y mostrar Receta Activo
                limpiarForm();
                footerController.mostrarMensaje("✔✔ Receta activada: " + receta.getNombre());

            }else {
                footerController.mostrarMensaje("❌❌ No se dió de alta a ninguna receta ❌❌");
            }

        } catch (SQLException e) {
            footerController.mostrarMensaje("❌❌ Error al dar de alta a una receta ❌❌");
        }
    }

    public void cambiarEstadoBaja(){
        receta = tableController.getSeleccionado();

        if (receta == null) {
            footerController.mostrarMensaje("Selecciona una receta");
            return;
        }

        try {
            idReceta = receta.getId();

            resultado = dao.softDelete(idReceta);

            if (resultado > 0){
                iniciar(); // Refresca tabla y mostrar Recetas Activo
                limpiarForm();
                footerController.mostrarMensaje("✔✔ Receta dada de baja: " + receta.getNombre());

            }else {
                footerController.mostrarMensaje("❌❌ No se dió de baja a ninguna receta ❌❌");
            }

        } catch (SQLException e) {
            footerController.mostrarMensaje("❌❌ Error al dar de baja a una receta ❌❌");
        }
    }

    public void eliminarReceta(){
        receta = tableController.getSeleccionado();

        if (receta == null) {
            footerController.mostrarMensaje("Selecciona una receta");
            return;
        }

        try {
            idReceta = receta.getId();

            resultado = dao.delete(idReceta);

            if (resultado > 0){
                iniciar(); // Refresca tabla y mostrar Recetas Activo
                limpiarForm();
                footerController.mostrarMensaje("✔✔ Receta: " + receta.getNombre() + " eliminada ✔✔");

            }else {
                footerController.mostrarMensaje("❌❌ No se elimina la receta " + receta.getNombre() +
                                                         " porque tiene lavados asociados ❌❌");
            }

        } catch (SQLException e) {
            footerController.mostrarMensaje("❌❌ Error al eliminar una receta ❌❌");
        }
    }

    public void limpiarForm(){
        txtNombre.clear();
        txtTipo.clear();
        txtTiempo.clear();
        txtDescripcion.clear();
        tableController.limpiarSeleccion();  // Quitar la selección de la fila en la tabla

        footerController.mostrarMensaje("Formulario vaciado");
    }

    public void exportarTablaRecetas() {
        try {
            // Obtener datos de la tabla
            List<Receta> lista = tableController.getDatosTabla();

            if (lista.isEmpty()) {
                footerController.mostrarMensaje("No hay datos para exportar");
                return;
            }

            // Cargar el reporte (.jrxml)
            JasperReport report = JasperCompileManager.compileReport(
                    getClass().getResourceAsStream("/reportes/recetas.jrxml")
            );

            // DataSource
            JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(lista);

            // Parámetros (vacío por ahora)
            Map<String, Object> parametros = new HashMap<>();

            // Llenar reporte
            JasperPrint jasperPrint = JasperFillManager.fillReport(report, parametros, dataSource);

            // Elegir dónde guardar
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Guardar PDF");
            fileChooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("PDF files", "*.pdf")
            );
            fileChooser.setInitialFileName("recetas.pdf");

            File file = fileChooser.showSaveDialog(new Stage());

            // Exportar a PDF
            if (file != null) {

                JasperExportManager.exportReportToPdfFile(jasperPrint, file.getAbsolutePath());
                footerController.mostrarMensaje("✔✔ PDF exportado correctamente");
            }

        } catch (Exception e) {
            e.printStackTrace();
            footerController.mostrarMensaje("❌ Error al exportar PDF");
        }
    }

    public void borrarMensaje(){

        footerController.limpiarMensaje();
    }
}//ENDCLASS


