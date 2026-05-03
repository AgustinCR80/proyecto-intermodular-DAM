package com.lavadero.controller.clientes;

import com.lavadero.dao.ClienteDAO;
import com.lavadero.interfaces.ModuloFormController;
import com.lavadero.model.Cliente;
import com.lavadero.model.Usuario;
import com.lavadero.session.SesionUsuario;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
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
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class FormController implements Initializable, ModuloFormController {

// Atributos
    private ClienteDAO dao = new ClienteDAO();
    private List<Cliente> list = new ArrayList<>();
    private Cliente cliente  = new Cliente();
    private Integer idCliente;
    private int resultado;
    private Usuario usuarioActual = new Usuario();      // Almacenamos el usuario logueado

    private TableController tableController;
    private FooterController footerController;

// Atributos FXML
    @FXML private ComboBox<String> cbEstadoFiltro;
    @FXML private DatePicker dpFechaDesde;
    @FXML private DatePicker dpFechaHasta;
    @FXML private TextField txtDireccion;
    @FXML private TextField txtDni;
    @FXML private TextField txtEmail;
    @FXML private TextField txtFiltroNombre;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;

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

            footerController.mostrarMensaje(  // Pasar String mediante resultado método list.isEmpty()
                    list.isEmpty()
                            ? "No se han encontrado resultados"     // if
                            : list.size() + " clientes encontrados" // else
            );

        } catch (SQLException e) {
            footerController.mostrarMensaje("❌❌ Error al realizar la consulta ❌❌");
            throw new RuntimeException(e);
        }
    }

    // Fecha
    @FXML
    void filtrarFecha(ActionEvent event) {

        LocalDate fechaDesde = dpFechaDesde.getValue();
        LocalDate fechaHasta = dpFechaHasta.getValue();

        try {
            if (fechaDesde == null || fechaHasta == null) {
                footerController.mostrarMensaje("Debes seleccionar ambas fechas");
                return;
            }

            list = dao.searchByDate(fechaDesde, fechaHasta);
            tableController.cargarTabla(list);
            footerController.mostrarMensaje("CONSULTA REALIZADA");

            footerController.mostrarMensaje(  // Pasar String mediante resultado método list.isEmpty()
                    list.isEmpty()
                        ? "No se han encontrado resultados"         // if
                        : list.size() + " Resultados encontrados"   // else
            );

        } catch (SQLException e) {
            footerController.mostrarMensaje("❌❌ Error al realizar la consulta ❌❌");
            throw new RuntimeException(e);
        }
    }

    // Cliente
    @FXML
    void filtrarTexto(ActionEvent event) {

        try {
            if(txtFiltroNombre.getText().isBlank()){        // Campo vacío o con espacios
                footerController.mostrarMensaje("Introduce texto en el campo");

            }else {
                list = dao.searchByText(txtFiltroNombre.getText().trim());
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
   // Cargar la tabla Clientes Activo y mostrar mensaje en el footer.
   // Llamado desde MainController
    @Override
    public void iniciar() {

        try {
            list = dao.findAllActivo();
            tableController.cargarTabla(list);
            footerController.mostrarMensaje(    // Pasar String mediante resultado método list.isEmpty()
                    list.isEmpty()
                            ? "No hay clientes activos"                         // if
                            : list.size() + " clientes activos cargados ✔✔"    // else
            );

        } catch (SQLException e) {
            footerController.mostrarMensaje("❌❌ Error al cargar clientes ❌❌");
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
    // Rellernar los campos de DATOS CLIENTE al seleccionar una fila de la tabla
    public void cargarCliente(Cliente cliente) {

        if (cliente == null) return;

        txtNombre.setText(cliente.getNombre());
        txtTelefono.setText(cliente.getTelefono());
        txtEmail.setText(cliente.getEmail());
        txtDni.setText(cliente.getDniCif());
        txtDireccion.setText(cliente.getDireccion());
    }

    // FOOTER
    public void insertarCliente() {
        // Si los campos Nombre o Dni/Cif están vacíos o con espacios
        if(txtNombre.getText().isBlank() || txtDni.getText().isBlank()){
            footerController.mostrarMensaje("❌❌ Los campos Nombre y DNI/CIF han de estar rellenos ❌❌");

        } else {
            try {
                cliente.setNombre(txtNombre.getText());
                cliente.setTelefono(txtTelefono.getText());
                cliente.setEmail(txtEmail.getText());
                cliente.setDniCif(txtDni.getText());
                cliente.setDireccion(txtDireccion.getText());

                dao.insert(cliente);

                iniciar(); // Refresca tabla y mostrar Clientes Activo incluido el insertado
                limpiarForm();
                footerController.mostrarMensaje("✔✔ Cliente insertado: " + cliente.getInfo());

            } catch (SQLException e) {
                // 23505 -> Código de PSQLException: duplicate key value violates unique constraint, porque dni_cif es UNIQUE
                footerController.mostrarMensaje(   // Pasar String mediante resultado método "23505".equals(e.getSQLState())
                        "23505".equals(e.getSQLState())
                                ? "❌❌ Error: El DNI/CIF ya existe en la base de datos ❌❌"   // if
                                : "❌❌ Error al insertar cliente ❌❌"                         // else
                );
            }
        }
    }

    public void actualizarCliente() {
        cliente = tableController.getSeleccionado();

        // Si no se selecciona ningún cliente
        if (cliente == null) {
            footerController.mostrarMensaje("Selecciona un cliente de la tabla");
        }
        // Si los campos Nombre o Dni/Cif están vacios o con espacios
        else if (txtNombre.getText().isBlank() || txtDni.getText().isBlank()) {
            footerController.mostrarMensaje("❌❌ Los campos Nombre y DNI/CIF han de estar rellenos ❌❌");
        }
        else {
            try {
                cliente.setNombre(txtNombre.getText());
                cliente.setTelefono(txtTelefono.getText());
                cliente.setEmail(txtEmail.getText());
                cliente.setDniCif(txtDni.getText());
                cliente.setDireccion(txtDireccion.getText());
                cliente.setId(cliente.getId());

                dao.update(cliente);

                iniciar(); // Refresca tabla y mostrar Clientes Activo
                limpiarForm();
                footerController.mostrarMensaje("✔✔ Cliente actualizado: " + cliente.getNombre());

            } catch (SQLException e) {
                // 23505 -> Código de PSQLException: duplicate key value violates unique constraint, porque dni_cif es UNIQUE
                footerController.mostrarMensaje(   // Pasar String mediante resultado método "23505".equals(e.getSQLState())
                        "23505".equals(e.getSQLState())
                                ? "❌❌ Error: El DNI/CIF ya existe en la base de datos ❌❌"   // if
                                : "❌❌ Error al insertar cliente ❌❌"                         // else
                );
            }
        }
    }

    public void cambiarEstadoActivo(){
        cliente = tableController.getSeleccionado();

        if (cliente == null) {
            footerController.mostrarMensaje("Selecciona un cliente de la tabla");
            return;
        }

        try {
            idCliente = cliente.getId();

            resultado = dao.activar(idCliente);

            if (resultado > 0){
                iniciar(); // Refresca tabla y mostrar Clientes Activo
                limpiarForm();
                footerController.mostrarMensaje("✔✔ Cliente activado: " + cliente.getNombre());

            }else {
                footerController.mostrarMensaje("❌❌ No se dió de alta a ningún cliente ❌❌");
            }

        } catch (SQLException e) {
            footerController.mostrarMensaje("❌❌ Error al dar de alta a un cliente ❌❌");
        }
    }

    public void cambiarEstadoBaja(){
        cliente = tableController.getSeleccionado();

        if (cliente == null) {
            footerController.mostrarMensaje("Selecciona un cliente de la tabla");
            return;
        }

        try {
            idCliente = cliente.getId();

            resultado = dao.softDelete(idCliente);

            if (resultado > 0){
                iniciar(); // Refresca tabla y mostrar Clientes Activo
                limpiarForm();
                footerController.mostrarMensaje("✔✔ Cliente dado de baja: " + cliente.getNombre());

            }else {
                footerController.mostrarMensaje("❌❌ No se dió de baja a ningún cliente ❌❌");
            }

        } catch (SQLException e) {
            footerController.mostrarMensaje("❌❌ Error al dar de baja a un cliente ❌❌");
        }
    }

    public void eliminarCliente(){
        cliente = tableController.getSeleccionado();

        if (cliente == null) {
            footerController.mostrarMensaje("Selecciona un cliente de la tabla");
            return;
        }

        try {
            idCliente = cliente.getId();

            resultado = dao.delete(idCliente);

            if (resultado > 0){
                iniciar(); // Refresca tabla y mostrar Clientes Activo
                limpiarForm();
                footerController.mostrarMensaje("✔✔ Cliente: " + cliente.getNombre() + " eliminado ✔✔");

            }else {
                footerController.mostrarMensaje("❌❌ No se elimina al cliente " + cliente.getNombre() +
                                                         " porque tiene cisternas asociadas ❌❌");
            }

        } catch (SQLException e) {
            footerController.mostrarMensaje("❌❌ Error al eliminar a un cliente ❌❌");
        }
    }

    public void limpiarForm(){

        txtNombre.clear();
        txtTelefono.clear();
        txtEmail.clear();
        txtDni.clear();
        txtDireccion.clear();
        tableController.limpiarSeleccion();  // Quitar la selección de la fila en la tabla

        footerController.mostrarMensaje("Formulario vaciado");
    }

    public void exportarTablaClientes() {

        try {
            // Obtener datos de la tabla
            List<Cliente> lista = tableController.getDatosTabla();

            if (lista.isEmpty()) {
                footerController.mostrarMensaje("No hay datos para exportar");
                return;
            }

            // Cargar el reporte (.jrxml)
            JasperReport report = JasperCompileManager.compileReport(
                    getClass().getResourceAsStream("/reportes/clientes.jrxml")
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
            fileChooser.setInitialFileName("clientes.pdf");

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


