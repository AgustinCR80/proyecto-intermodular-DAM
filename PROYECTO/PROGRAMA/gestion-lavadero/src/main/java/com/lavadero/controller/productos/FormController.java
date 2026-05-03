package com.lavadero.controller.productos;

import com.lavadero.dao.DetalleRecetaDAO;
import com.lavadero.dao.ProductoDAO;
import com.lavadero.interfaces.ModuloFormController;
import com.lavadero.model.Producto;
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
import java.math.BigDecimal;
import java.net.URL;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class FormController implements Initializable, ModuloFormController {

// Atributos
    private Producto producto = new Producto();
    private ProductoDAO dao = new ProductoDAO();
    private List<Producto> list = new ArrayList<>();
    private DetalleRecetaDAO detalleRecetaDAO = new DetalleRecetaDAO();
    private BigDecimal precio;
    private Integer idProducto;
    private int resultado;
    private int resultadoDetalleDao;
    private Usuario usuarioActual = new Usuario();      // Almacenamos el usuario logueado

    private TableController tableController;
    private FooterController footerController;

// Atributos FXML
    @FXML private ComboBox<String> cbEstadoFiltro;
    @FXML private TextField txtNombre;
    @FXML private TextField txtFiltroNombre;
    @FXML private TextField txtPrecio;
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
                            ? "No se han encontrado resultados"         // if
                            : list.size() + " productos encontrados"    // else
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
   // Cargar la tabla Productos Activo y mostrar mensaje en el footer.
   // Llamado desde MainController
    @Override
    public void iniciar() {

        try {
            list = dao.findAllActivo();
            tableController.cargarTabla(list);
            footerController.mostrarMensaje(    // Pasar String mediante resultado método list.isEmpty()
                    list.isEmpty()
                            ? "No hay productos activos"                         // if
                            : list.size() + " productos activos cargados ✔✔"    // else
            );

        } catch (SQLException e) {
            footerController.mostrarMensaje("❌❌ Error al cargar productos ❌❌");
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
    // Rellernar los campos de DATOS PRODUCTO al seleccionar una fila de la tabla
    public void cargarProducto(Producto producto) {

        if (producto == null) return;

        txtNombre.setText(producto.getNombre());
        txtPrecio.setText(String.valueOf(producto.getPrecio()));
        txtDescripcion.setText(producto.getDescripcion());
    }

    // FOOTER
    public void insertarProducto() {

        // Si los campos Nombre o precio están vacios o con espacios
        if (txtNombre.getText().isBlank() || txtPrecio.getText().isBlank()) {
            footerController.mostrarMensaje("❌❌ Los campos Nombre y Precio han de estar rellenos ❌❌");
            return;
        }

        // Si precio no es un número o es menor o igual a cero
        try {
            precio = new BigDecimal(txtPrecio.getText());

            if (precio.compareTo(BigDecimal.ZERO) <= 0) {  // BigDecimal es un objeto, no se pueden utilizar comparadores
                footerController.mostrarMensaje("❌❌ El precio ha de ser mayor a cero ❌❌");
                return;
            }

        } catch (NumberFormatException e) {
            footerController.mostrarMensaje("❌❌ El valor introducido no es un número ❌❌");
            return;
        }

        try {
            producto.setNombre(txtNombre.getText());
            producto.setPrecio(new BigDecimal(txtPrecio.getText()));
            producto.setDescripcion(txtDescripcion.getText());

            dao.insert(producto);

            iniciar(); // Refresca tabla y mostrar Productos Activo incluido el insertado
            limpiarForm();
            footerController.mostrarMensaje("✔✔ Producto insertado: " + producto.getInfo());

        } catch (SQLException e) {
            // 23505 -> Código de PSQLException: duplicate key value violates unique constraint, porque nombre es UNIQUE
            footerController.mostrarMensaje(   // Pasar String mediante resultado método "23505".equals(e.getSQLState())
                    "23505".equals(e.getSQLState())
                            ? "❌❌ Error: El nombre del producto ya existe en la base de datos ❌❌"   // if
                            : "❌❌ Error al insertar un producto ❌❌"                                     // else
            );
        }
    }

    public void actualizarProducto() {
        producto = tableController.getSeleccionado();

        // Si no se selecciona ningún producto
        if (producto == null) {
            footerController.mostrarMensaje("Selecciona un producto de la tabla");
            return;
        }
        // Si los campos Nombre o precio están vacios o con espacios
        else if (txtNombre.getText().isBlank() || txtPrecio.getText().isBlank()) {
            footerController.mostrarMensaje("❌❌ Los campos Nombre y Precio han de estar rellenos ❌❌");
            return;
        }

        // Si precio no es un número o es menor o igual a cero
        try {
            precio = new BigDecimal(txtPrecio.getText());

            if (precio.compareTo(BigDecimal.ZERO) <= 0) {  // BigDecimal es un objeto, no se pueden utilizar comparadores
                footerController.mostrarMensaje("❌❌ El precio ha de ser mayor a cero ❌❌");
                return;
            }

        } catch (NumberFormatException e) {
            footerController.mostrarMensaje("❌❌ El valor introducido no es un número ❌❌");
            return;
        }

        try {
            producto.setNombre(txtNombre.getText());
            producto.setPrecio(new BigDecimal(txtPrecio.getText()));
            producto.setDescripcion(txtDescripcion.getText());
            producto.setId(producto.getId());

            dao.update(producto);

            iniciar(); // Refresca tabla y mostrar Productos Activo
            limpiarForm();
            footerController.mostrarMensaje("✔✔ Producto actualizado: " + producto.getNombre());

        } catch (SQLException e) {
            // 23505 -> Código de PSQLException: duplicate key value violates unique constraint, porque nombre es UNIQUE
            footerController.mostrarMensaje(   // Pasar String mediante resultado método "23505".equals(e.getSQLState())
                    "23505".equals(e.getSQLState())
                            ? "❌❌ Error: El nombre ya existe en la base de datos ❌❌"   // if
                            : "❌❌ Error al insertar un producto ❌❌"                    // else
            );
        }
    }

    public void cambiarEstadoActivo(){
        producto = tableController.getSeleccionado();

        if (producto == null) {
            footerController.mostrarMensaje("Selecciona un producto");
            return;
        }

        try {
            idProducto = producto.getId();

            resultado = dao.activar(idProducto);

            if (resultado > 0){
                iniciar(); // Refresca tabla y mostrar Productos Activo
                limpiarForm();
                footerController.mostrarMensaje("✔✔ Producto activado: " + producto.getNombre());

            }else {
                footerController.mostrarMensaje("❌❌ No se dió de alta a ningún producto ❌❌");
            }

        } catch (SQLException e) {
            footerController.mostrarMensaje("❌❌ Error al dar de alta a un producto ❌❌");
        }
    }

    public void cambiarEstadoBaja(){
        producto = tableController.getSeleccionado();

        if (producto == null) {
            footerController.mostrarMensaje("Selecciona un producto");
            return;
        }

        try {
            idProducto = producto.getId();

            resultado = dao.softDelete(idProducto);

            if (resultado > 0){
                // Eliminar los registros de DetalleReceta donde esté este producto
                resultadoDetalleDao = detalleRecetaDAO.deleteProducto(idProducto);

                iniciar(); // Refresca tabla y mostrar Productos Activo
                limpiarForm();

                // Si el producto tiene asociadas recetas activas (es detalleReceta de alguna Receta)
                if (resultadoDetalleDao > 0) {
                    footerController.mostrarMensaje("✔✔ Producto dado de baja: " + producto.getNombre() + " y eliminado de sus recetas activas");

                // No forma parte de ninguna receta
                } else {
                    footerController.mostrarMensaje("✔✔ Producto dado de baja: " + producto.getNombre());
                }

            }else {
                footerController.mostrarMensaje("❌❌ No se dió de baja a ningún producto ❌❌");
            }

        } catch (SQLException e) {
            footerController.mostrarMensaje("❌❌ Error al dar de baja a un producto ❌❌");
        }
    }

    public void eliminarProducto(){
        producto = tableController.getSeleccionado();

        if (producto == null) {
            footerController.mostrarMensaje("Selecciona un producto");
            return;
        }

        try {
            idProducto = producto.getId();

            resultado = dao.delete(idProducto);

            if (resultado > 0){
                iniciar(); // Refresca tabla y mostrar Productos Activo
                limpiarForm();
                footerController.mostrarMensaje("✔✔ Producto: " + producto.getNombre() + " eliminado ✔✔");

            }else {
                footerController.mostrarMensaje("❌❌ No se elimina el producto " + producto.getNombre() +
                                                         " porque tiene recetas asociadas ❌❌");
            }

        } catch (SQLException e) {
            footerController.mostrarMensaje("❌❌ Error al eliminar un producto ❌❌");
        }
    }

    public void limpiarForm(){
        txtNombre.clear();
        txtPrecio.clear();
        txtDescripcion.clear();
        tableController.limpiarSeleccion();  // Quitar la selección de la fila en la tabla

        footerController.mostrarMensaje("Formulario vaciado");
    }

    public void exportarTablaProductos() {
        try {
            // Obtener datos de la tabla
            List<Producto> lista = tableController.getDatosTabla();

            if (lista.isEmpty()) {
                footerController.mostrarMensaje("No hay datos para exportar");
                return;
            }

            // Cargar el reporte (.jrxml)
            JasperReport report = JasperCompileManager.compileReport(
                    getClass().getResourceAsStream("/reportes/productos.jrxml")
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
            fileChooser.setInitialFileName("productos.pdf");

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


