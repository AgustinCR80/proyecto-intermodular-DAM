package com.lavadero.controller.detalleRecetas;

import com.lavadero.controller.RecetaController;
import com.lavadero.dao.*;
import com.lavadero.interfaces.ModuloFormController;
import com.lavadero.model.*;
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
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;
import java.math.BigDecimal;
import java.net.URL;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;


public class FormController implements Initializable, ModuloFormController {

// Atributos
    private Receta receta = new Receta();
    private Producto producto = new Producto();
    private DetalleRecetaDAO detalleRecetaDAO = new DetalleRecetaDAO();
    private RecetaDAO recetaDAO = new RecetaDAO();
    private ProductoDAO productoDAO = new ProductoDAO();
    private List<DetalleReceta> listaDetalleRecetas = new ArrayList<>();
    private List<Receta> listaRecetas = new ArrayList<>();
    private List<Producto> listaProductos = new ArrayList<>();
    private RecetaController recetaController = new RecetaController();
    private int resultado;
    private BigDecimal cantidad;
    private BigDecimal total;
    private Usuario usuarioActual = new Usuario();      // Almacenamos el usuario logueado

    private TableController tableController;
    private FooterController footerController;

// Atributos FXML
    @FXML private ComboBox<String> cbEstadoFiltro;
    @FXML private ComboBox<Receta> cbnombreRecetaFiltro;
    @FXML private ComboBox<Receta> cbnombreRecetaDatos;
    @FXML private ComboBox<Producto> cbnombreProductoFiltro;
    @FXML private ComboBox<Producto> cbnombreProductoDatos;
    @FXML private TextField txtCantidad;

// Al iniciar la pantalla
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        // Obtener los valores de ComboBox e inicializar con "Todos"
        cbEstadoFiltro.getItems().addAll("Todos", "Activo", "Baja");
        cbEstadoFiltro.setValue("Todos"); // valor por defecto

        // Obtener las Recetas ACTIVO e introducirlas en los ComboBox
        listaRecetas = obtenerRecetas();               // listaRecetas = recetaDao.findAllActivo();
        cbnombreRecetaFiltro.getItems().addAll(listaRecetas);
        cbnombreRecetaDatos.getItems().addAll(listaRecetas);

        // Obtener los Productos ACTIVO e introducirlos en los ComboBox
        listaProductos =  obtenerProductos();          // productoDAO.findAllActivo();
        cbnombreProductoDatos.getItems().addAll(listaProductos);
        cbnombreProductoFiltro.getItems().addAll(listaProductos);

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
                listaRecetas = recetaDAO.findAllActivo();
            }
            // Baja
            else if (cbEstadoFiltro.getValue().equals("Baja")){
                listaRecetas = recetaDAO.findAllBaja();
            }
            // Todos
            else {
                listaRecetas = recetaDAO.findAll();
            }

            // Como listaRecetas es de tipo Receta, no podemos cargar la tabla que es de tipo DetalleReceta,->
            // -> así que mediante Bucle For se ejecuta el método detalleRecetaDAO.findByRecetaId() ->
            // -> las Id de cada una de las recetas se obtienen de listaRecetas ->
            // -> se almacenan los resultados en listaDetalleRecetas
            listaDetalleRecetas.clear(); // Aseguramos que la listaDetalleRecetas esté vacía

            for (Receta r : listaRecetas) {
                listaDetalleRecetas.addAll(detalleRecetaDAO.findByRecetaId(r.getId()));
            }

            tableController.cargarTabla(listaDetalleRecetas);

            footerController.mostrarMensaje(        // Pasar String mediante resultado método list.isEmpty()
                    listaDetalleRecetas.isEmpty()
                            ? "No se han encontrado resultados"                                 // if
                            : listaDetalleRecetas.size() + " detalles receta encontrados ✔✔"   // else
            );

        } catch (SQLException e) {
            footerController.mostrarMensaje("❌❌ Error al realizar la consulta ❌❌");
            throw new RuntimeException(e);
        }
    }

    @FXML
    void filtrarReceta(ActionEvent event) {

        Receta recetaSeleccionadaFiltro = cbnombreRecetaFiltro.getValue();

        if (recetaSeleccionadaFiltro == null) {
            footerController.mostrarMensaje("Selecciona una receta");
            return;
        }

        try {
            listaDetalleRecetas = detalleRecetaDAO.findByRecetaId(recetaSeleccionadaFiltro.getId());
            tableController.cargarTabla(listaDetalleRecetas);

            total = recetaController.calcularCosteTotal(listaDetalleRecetas);

            // Formatear el total a dos decimales para mostrar en el footer
            BigDecimal totalFormateado = total.setScale(2, RoundingMode.HALF_UP);

            footerController.mostrarMensaje(
                    listaDetalleRecetas.isEmpty()     // Pasar String mediante resultado método list.isEmpty()
                            ? "No hay detalles para esta receta"                                  // if
                            : listaDetalleRecetas.size() + " detalles | Total: " + totalFormateado + " €"   // else
            );

        } catch (SQLException e) {
            footerController.mostrarMensaje("Error al filtrar receta");
        }
    }

    @FXML
    void filtrarProducto(ActionEvent event) {

        Producto productoSeleccionadoFiltro = cbnombreProductoFiltro.getValue();

        if (productoSeleccionadoFiltro == null) {
            footerController.mostrarMensaje("Selecciona un producto");
            return;
        }

        try {
            listaDetalleRecetas = detalleRecetaDAO.findByProductoId(productoSeleccionadoFiltro.getId());
            tableController.cargarTabla(listaDetalleRecetas);

            footerController.mostrarMensaje(            // Pasar String mediante resultado método list.isEmpty()
                    listaDetalleRecetas.isEmpty()
                            ? productoSeleccionadoFiltro.getNombre() + " no forma parte de ninguna receta"                                                                                 // if
                            : "En " + listaDetalleRecetas.size() + " recetas se utiliza el producto " + productoSeleccionadoFiltro.getNombre()   // else
            );

        } catch (SQLException e) {
            footerController.mostrarMensaje("Error al filtrar receta");
        }
    }

// Métodos interfaz
    // Cargar la tabla con todos los detalle receta y mostrar mensaje en el footer.
    // Llamado desde MainController
    @Override
    public void iniciar() {

        try {
            listaRecetas = recetaDAO.findAllActivo();
            // Como listaRecetas es de tipo Receta, no podemos cargar la tabla que es de tipo DetalleReceta,->
            // -> así que mediante Bucle For se ejecuta el método detalleRecetaDAO.findByRecetaId() ->
            // -> las Id de cada una de las recetas se obtienen de listaRecetas ->
            // -> se almacenan los resultados en listaDetalleRecetas
            listaDetalleRecetas.clear(); // Aseguramos que la listaDetalleRecetas esté vacía

            for (Receta r : listaRecetas) {
                listaDetalleRecetas.addAll(detalleRecetaDAO.findByRecetaId(r.getId()));
            }

            tableController.cargarTabla(listaDetalleRecetas);
            footerController.mostrarMensaje(    // Pasar String mediante resultado método list.isEmpty()
                    listaDetalleRecetas.isEmpty()
                            ? "No hay datos"                                                    // if
                            : listaDetalleRecetas.size() + " detalles receta encontrados ✔✔"   // else
            );

        } catch (SQLException e) {
            footerController.mostrarMensaje("❌❌ Error al cargar datos ❌❌");
        }
    }

    // Controlador Form a Table
    @Override
    public void setTableController(Object tableController) {
        this.tableController = (TableController) tableController;
        this.tableController.setFormController(this);
    }

    // Controlador Form a Footer
    @Override
    public void setFooterController(Object footerController) {
        this.footerController = (FooterController) footerController;
        // Aplicar habilitaciones a los botones del footer en función del Rol del usuario logueado
        this.footerController.aplicarPermisos(usuarioActual.getRol());
    }

// MÉTODOS
    //FORM
    public List<Receta> obtenerRecetas(){

        try {
            listaRecetas = recetaDAO.findAllActivo();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return listaRecetas;
    }

    public List<Producto> obtenerProductos(){

        try {
            listaProductos = productoDAO.findAllActivo();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return listaProductos;
    }

    // TABLE
    // Rellernar los campos de DATOS CISTERNA al seleccionar una fila de la tabla
    public void cargarDetalleReceta(DetalleReceta detalleReceta) {

        if (detalleReceta == null) return;

        // Bloquear combos cuando se seleccione un detalle receta de la tabla
        cbnombreRecetaDatos.setDisable(true);
        cbnombreRecetaDatos.setStyle("-fx-opacity: 1;");  // Hace que el texto no se vea tan gris

        cbnombreProductoDatos.setDisable(true);
        cbnombreProductoDatos.setStyle("-fx-opacity: 1;");  // Hace que el texto no se vea tan gris

        txtCantidad.setText(String.valueOf(detalleReceta.getCantidad()));

        // Selecciona en el ComboBox la receta de la tabla
        for (Receta r : cbnombreRecetaDatos.getItems()) {         // Recorrer el combobox de objetos receta
            if (r.getId().equals(detalleReceta.getRecetaId())) {  // Cuando el Id de uno del combobox es igual al de la fila
                cbnombreRecetaDatos.setValue(r);                  // Se carga el objeto receta en el combobox
                break;
            }
        }
        // Selecciona en el ComboBox el producto de la tabla
        for (Producto p : cbnombreProductoDatos.getItems()) {
            if (p.getId().equals(detalleReceta.getProductoId())) {
                cbnombreProductoDatos.setValue(p);
                break;
            }
        }
    }

    // FOOTER
    public void insertarDetalleReceta() {

        // Obtener los objetos Receta y Producto de los ComboBox
        receta = cbnombreRecetaDatos.getValue();
        producto = cbnombreProductoDatos.getValue();

        // Si alguno de los campos está vacíos
        if (receta == null || producto == null || txtCantidad.getText().isEmpty()) {
            footerController.mostrarMensaje("❌❌ Receta, Producto y Cantidad obligatorios ❌❌");
            return;
        }

        // Si cantidad no es un número o es menor o igual a cero
        try {
            cantidad = new BigDecimal(txtCantidad.getText());

            if (cantidad.compareTo(BigDecimal.ZERO) <= 0) {
                footerController.mostrarMensaje("❌❌ Cantidad debe ser mayor que 0 ❌❌");
                return;
            }

        } catch (NumberFormatException e) {
            footerController.mostrarMensaje("❌❌ El valor introducido no es un número ❌❌");
            return;
        }

        // Crear el objeto Detalle Receta para método insert
        try {
            DetalleReceta dr = new DetalleReceta();
            dr.setRecetaId(receta.getId());
            dr.setProductoId(producto.getId());
            dr.setCantidad(cantidad);

            resultado = detalleRecetaDAO.insert(dr);

            // Gestionar el resultado obtenido del método insert
            switch (resultado) {
                case 1:
                    footerController.mostrarMensaje("❌❌ La receta no está ACTIVA ❌❌");
                    break;
                case 2:
                    footerController.mostrarMensaje("❌❌ El producto no está ACTIVO ❌❌");
                    break;
                case 3:
                    footerController.mostrarMensaje("❌❌ Ya existe ese producto en la receta ❌❌");
                    break;
                case 4:
                    iniciar(); // recarga tabla
                    limpiarForm();
                    footerController.mostrarMensaje("✔ Detalle receta insertado");
                    break;
            }

        } catch (SQLException e) {
            footerController.mostrarMensaje("❌❌ Error al insertar ❌❌");
        }
    }

    // Solamente se actualiza la cantidad del detalle receta
    public void actualizarDetalleReceta() {

        // Obtener el objeto Detalle Receta de la tabla
        DetalleReceta seleccionado = tableController.getSeleccionado();

        // Si no se selecciona ningún de talle receta de la tabla
        if (seleccionado == null) {
            footerController.mostrarMensaje("Selecciona un detalle receta de la tabla");
            return;
        }

        // Si el campo cantidad está vacío
        if (txtCantidad.getText().isEmpty()) {
            footerController.mostrarMensaje("❌❌ Introduce la cantidad ❌❌");
            return;
        }

        // Si cantidad no es un número o es menor o igual a cero
        try {
            cantidad = new BigDecimal(txtCantidad.getText());

            if (cantidad.compareTo(BigDecimal.ZERO) <= 0) {
                footerController.mostrarMensaje("❌❌ Cantidad debe ser mayor que 0 ❌❌");
                return;
            }

        } catch (NumberFormatException e) {
            footerController.mostrarMensaje("❌❌ El valor introducido no es un número ❌❌");
            return;
        }

        // Actualizar detalle receta
        try {
            // Modificar la cantidad
            seleccionado.setCantidad(cantidad);

            int filas = detalleRecetaDAO.updateCantidad(seleccionado);

            // Si se ha modificado el detalle de la receta
            if (filas > 0) {
                iniciar();
                limpiarForm();
                footerController.mostrarMensaje("✔ Cantidad actualizada del detalle receta " + seleccionado.getRecetaNombre() + " " + seleccionado.getProductoNombre());
            } else {
                footerController.mostrarMensaje("❌❌ No se pudo actualizar la cantidad ❌❌");
            }

        } catch (SQLException e) {
            footerController.mostrarMensaje("❌❌ Error al actualizar la cantidad ❌❌");
        }
    }

    public void eliminarDetalleReceta(){

        // Obtener el objeto Detalle Receta de la tabla
        DetalleReceta seleccionado = tableController.getSeleccionado();

        // Si no se selecciona ningún de talle receta de la tabla
        if (seleccionado == null) {
            footerController.mostrarMensaje("Selecciona un detalle receta de la tabla");
            return;
        }

        // Borrar detalle receta
        try {
            int filas = detalleRecetaDAO.delete(
                    seleccionado.getRecetaId(),
                    seleccionado.getProductoId()
            );

            // Si se ha elminado el detalle receta
            if (filas > 0) {
                iniciar();
                limpiarForm();
                footerController.mostrarMensaje("✔ Detalle receta eliminado");
            } else {
                footerController.mostrarMensaje("❌❌ No se pudo eliminar el detalle receta ❌❌");
            }

        } catch (SQLException e) {
            footerController.mostrarMensaje("❌❌ Error al eliminar el detalle receta ❌❌");
        }
    }

    public void limpiarForm(){
        cbnombreRecetaDatos.setValue(null);
        cbnombreProductoDatos.setValue(null);
        txtCantidad.clear();

        // Desbloquear combos cuando se edite la cantidad
        cbnombreRecetaDatos.setDisable(false);
        cbnombreProductoDatos.setDisable(false);

        tableController.limpiarSeleccion();  // Quitar la selección de la fila en la tabla

        footerController.mostrarMensaje("Formulario vaciado");
    }

    public void exportarTablaDetalleRecetas() {
        try {
            // Obtener datos de la tabla
            List<DetalleReceta> lista = tableController.getDatosTabla();

            if (lista.isEmpty()) {
                footerController.mostrarMensaje("No hay datos para exportar");
                return;
            }

            // Cargar el reporte (.jrxml)
            JasperReport report = JasperCompileManager.compileReport(
                    getClass().getResourceAsStream("/reportes/detalleRecetas.jrxml")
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
            fileChooser.setInitialFileName("detalleRecetas.pdf");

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




