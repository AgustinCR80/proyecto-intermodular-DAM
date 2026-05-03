package com.lavadero.controller.cisternas;

import com.lavadero.dao.CisternaDAO;
import com.lavadero.dao.ClienteDAO;
import com.lavadero.interfaces.ModuloFormController;
import com.lavadero.model.Cisterna;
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
    private Cisterna cisterna  = new Cisterna();
    private Cliente cliente = new Cliente();
    private CisternaDAO cisternaDao = new CisternaDAO();
    private List<Cisterna> listaCisternas = new ArrayList<>();
    private ClienteDAO clienteDao = new ClienteDAO();
    private List<Cliente> listaCliente = new ArrayList<>();
    private Integer idCisterna;
    private int resultado;
    private Usuario usuarioActual = new Usuario();      // Almacenamos el usuario logueado
    private Double comprobar;

    private TableController tableController;
    private FooterController footerController;

// Atributos FXML
    @FXML private ComboBox<String> cbEstadoFiltro;
    @FXML private ComboBox<Cliente> cbnombreClientesFiltro;
    @FXML private ComboBox<Cliente> cbnombreClientesDatos;
    @FXML private DatePicker dpFechaDesde;
    @FXML private DatePicker dpFechaHasta;
    @FXML private TextField txtCapacidad;
    @FXML private TextField txtFiltroMatricula;
    @FXML private TextField txtMaterial;
    @FXML private TextField txtMatricula;

// Al iniciar la pantalla
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        // Obtener los valores de ComboBox e inicializar con "Todos"
        cbEstadoFiltro.getItems().addAll("Todos", "Activo", "Baja");
        cbEstadoFiltro.setValue("Todos"); // valor por defecto

        // Obtener los clientes ACTIVO e introducirlos en los ComboBox
        listaCliente = obtenerClientes();               // listaCliente = clienteDao.findAllActivo();
        cbnombreClientesFiltro.getItems().addAll(listaCliente); // En el ComboBox se muestra toString de Cliente == Nombre
        cbnombreClientesDatos.getItems().addAll(listaCliente);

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
                listaCisternas = cisternaDao.findAllActivo();
            }
            // Baja
            else if (cbEstadoFiltro.getValue().equals("Baja")){
                listaCisternas = cisternaDao.findAllBaja();
            }
            // Todos
            else {
                listaCisternas = cisternaDao.findAll();
            }

            tableController.cargarTabla(listaCisternas);

            footerController.mostrarMensaje(  // Pasar String mediante resultado método list.isEmpty()
                    listaCisternas.isEmpty()
                            ? "No se han encontrado resultados"                  // if
                            : listaCisternas.size() + " cisternas encontradas"   // else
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

            listaCisternas = cisternaDao.searchByDate(fechaDesde, fechaHasta);
            tableController.cargarTabla(listaCisternas);
            footerController.mostrarMensaje("CONSULTA REALIZADA");

            footerController.mostrarMensaje(  // Pasar String mediante resultado método list.isEmpty()
                    listaCisternas.isEmpty()
                            ? "No se han encontrado resultados"                   // if
                            : listaCisternas.size() + " Resultados encontrados"   // else
            );

        } catch (SQLException e) {
            footerController.mostrarMensaje("❌❌ Error al realizar la consulta ❌❌");
            throw new RuntimeException(e);
        }
    }

    // Matrícula
    @FXML
    void filtrarMatricula(ActionEvent event) {
        try {
            if(txtFiltroMatricula.getText().isBlank()){        // Campo vacío o con espacios
                footerController.mostrarMensaje("Introduce texto en el campo");

            }else {
                listaCisternas = cisternaDao.searchByMatricula(txtFiltroMatricula.getText().trim());
                tableController.cargarTabla(listaCisternas);

                footerController.mostrarMensaje(   // Pasar String mediante resultado método list.isEmpty()
                        listaCisternas.isEmpty()
                                ? "No se han encontrado resultados"                   // if
                                : listaCisternas.size() + " Resultados encontrados"   // else
                );
            }

        } catch (SQLException e) {
            footerController.mostrarMensaje("❌❌ Error al realizar la consulta ❌❌");
            throw new RuntimeException(e);
        }
    }

    @FXML
    void filtrarCliente(ActionEvent event) {

        // Obtenemos el Objeto Cliente del ComboBox, en el van todos sus atributos
        Cliente seleccionadoFiltro = cbnombreClientesFiltro.getValue();

        if (seleccionadoFiltro == null) {
            footerController.mostrarMensaje("Selecciona un cliente");
            return;
        }

        try {
            listaCisternas = cisternaDao.findByClienteId(seleccionadoFiltro.getId());

            // Si el cliente no tiene cisternas
            if (listaCisternas.isEmpty()){
                footerController.mostrarMensaje("El cliente no tiene cisternas");
                tableController.cargarTabla(listaCisternas);
                return;
            }
            // El cliente tiene cisternas
            tableController.cargarTabla(listaCisternas);
            footerController.mostrarMensaje(listaCisternas.size() + " cisternas cargadas");

        } catch (SQLException e) {
            footerController.mostrarMensaje("Error al filtrar por cliente");
        }
    }

// Métodos interfaz
    // Cargar la tabla Cisternas Activo y mostrar mensaje en el footer.
    // Llamado desde MainController
    @Override
    public void iniciar() {

        try {
            listaCisternas = cisternaDao.findAllActivo();
            tableController.cargarTabla(listaCisternas);
            footerController.mostrarMensaje(    // Pasar String mediante resultado método list.isEmpty()
                    listaCisternas.isEmpty()
                            ? "No hay cisternas activas"                                   // if
                            : listaCisternas.size() + " cisternas activas cargadas ✔✔"    // else
            );

        } catch (SQLException e) {
            footerController.mostrarMensaje("❌❌ Error al cargar cisternas ❌❌");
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
    //FORM
    public List<Cliente> obtenerClientes(){

        try {
            listaCliente = clienteDao.findAllActivo();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return listaCliente;
    }

    // TABLE
    // Rellenar los campos de DATOS CISTERNA al seleccionar una fila de la tabla
    public void cargarCisterna(Cisterna cisterna) {

        if (cisterna == null) return;

        txtMatricula.setText(cisterna.getMatricula());
        txtMaterial.setText(cisterna.getMaterial());
        txtCapacidad.setText(String.valueOf(cisterna.getCapacidadLitros()));

        try {
            // Obtener el objeto Cliente de la Cisterna seleccionada en la tabla
            Cliente cliente = clienteDao.findById(cisterna.getClienteId());

            // Añadir el Cliente en el ComboBox de Clientes ACTIVO de los Datos. Se añade en el caso de que ->
            // -> sea BAJA, de esta manera podremos actualizar la Cisterna por su Cliente o por otro ACTIVO
            boolean existe = cbnombreClientesDatos.getItems()
                                .stream()                                                   // Comprobar si el Cliente ->
                                .anyMatch(c -> c.getId().equals(cliente.getId()));  // -> existe en el ComboBox

            if (!existe) {  // Al no estar en el ComboBox por ser BAJA, se añade
                cbnombreClientesDatos.getItems().add(cliente);
            }

            // Seleccionarlo en el ComboBox siempre
            cbnombreClientesDatos.setValue(cliente);

        } catch (SQLException e) {
            footerController.mostrarMensaje("❌❌ Error al seleccionar una fila de la tabla ❌❌");
        }
    }

    // FOOTER
    public void insertarCisterna() {

        // Cliente del ComboBox (solo ACTIVO)
        Cliente seleccionadoDatos = cbnombreClientesDatos.getValue();

        // Si los campos Matricula, Material o Capacidad están vacios
        Boolean matricula = txtMatricula.getText().isEmpty();
        Boolean material = txtMaterial.getText().isEmpty();
        Boolean capacidad = txtCapacidad.getText().isEmpty();

        if(matricula || material || capacidad) {
            footerController.mostrarMensaje("❌❌ Los campos Matricula, Cliente, Material o Capacidad han de estar rellenos ❌❌");
            return;
        }

        if (seleccionadoDatos == null) {
            footerController.mostrarMensaje("Selecciona una cisterna");
            return;
        }

        // Si Capacidad no es un número
        try {
            comprobar = Double.parseDouble(txtCapacidad.getText());

        } catch (NumberFormatException e) {
            footerController.mostrarMensaje("❌❌ Capacidad no es un número válido ❌❌");
            return;
        }

        // Si Capacidad es igual o menor que cero
        if (Double.parseDouble(txtCapacidad.getText()) <= 0) {
            footerController.mostrarMensaje("❌❌ La capacidad de la cisterna ha de ser mayor que cero ❌❌");
            return;
        }

        try {
            cisterna.setMatricula(txtMatricula.getText());
            cisterna.setClienteId(seleccionadoDatos.getId());
            cisterna.setMaterial(txtMaterial.getText());
            cisterna.setCapacidadLitros(Double.parseDouble(txtCapacidad.getText()));

            cisternaDao.insert(cisterna);

            iniciar(); // Refresca tabla y mostrar Cisternas Activo incluida la insertada
            limpiarForm();
            footerController.mostrarMensaje("✔✔ Cisterna insertada: " + cisterna.getinfo());

        } catch (SQLException e) {
            // 23505 -> Código de PSQLException: duplicate key value violates unique constraint, porque dni_cif es UNIQUE
            footerController.mostrarMensaje(        // Pasar String mediante resultado método "23505".equals(e.getSQLState())
                    "23505".equals(e.getSQLState())
                            ? "❌❌ Error: La matrícula ya existe en la base de datos ❌❌"   // if
                            : "❌❌ Error al insertar cisterna ❌❌"                          // else
            );
        }
    }

    public void actualizarCisterna() {

        // Obtener el objeto Cisterna seleccionado de la tabla
        cisterna = tableController.getSeleccionado();

        // Si los campos Matricula, Material o Capacidad están vacios
        Boolean matricula = txtMatricula.getText().isEmpty();
        Boolean material = txtMaterial.getText().isEmpty();
        Boolean capacidad = txtCapacidad.getText().isEmpty();

        // Si no se selecciona ninguna cisterna
        if (cisterna == null) {
            footerController.mostrarMensaje("Selecciona una cisterna de la tabla");
            return;
        }

        // Campos vacios
        else if (matricula || material || capacidad) {
            footerController.mostrarMensaje("❌❌ Los campos Matricula, Cliente, Material o Capacidad han de estar rellenos ❌❌");
            return;
        }

        // Si Capacidad no es un número
        try {
            comprobar = Double.parseDouble(txtCapacidad.getText());

        } catch (NumberFormatException e) {
            footerController.mostrarMensaje("❌❌ Capacidad no es un número válido ❌❌");
            return;
        }

        // Si Capacidad es igual o menor que cero
        if (Double.parseDouble(txtCapacidad.getText()) <= 0) {
            footerController.mostrarMensaje("❌❌ La capacidad de la cisterna ha de ser mayor que cero ❌❌");
            return;
        }

        // Actualizar Cisterna
        try {
            cisterna.setMatricula(txtMatricula.getText());
            cisterna.setClienteId(cbnombreClientesDatos.getValue().getId());
            cisterna.setMaterial(txtMaterial.getText());
            cisterna.setCapacidadLitros(Double.parseDouble(txtCapacidad.getText()));
            cisterna.setId(cisterna.getId());

            cisternaDao.update(cisterna);

            iniciar(); // Refresca tabla y mostrar Cisternas Activo
            limpiarForm();
            footerController.mostrarMensaje("✔✔ Cisterna actualizada: " + cisterna.getMatricula());

        } catch (SQLException e) {
            // 23505 -> Código de PSQLException: duplicate key value violates unique constraint, porque dni_cif es UNIQUE
            footerController.mostrarMensaje(   // Pasar String mediante resultado método "23505".equals(e.getSQLState())
                    "23505".equals(e.getSQLState())
                            ? "❌❌ Error: La matrícula ya existe en la base de datos ❌❌"   // if
                            : "❌❌ Error al insertar la cisterna ❌❌"                       // else
            );
        }
    }

    public void cambiarEstadoActivo(){
        cisterna = tableController.getSeleccionado();

        if (cisterna == null) {
            footerController.mostrarMensaje("Selecciona una cisterna de la tabla");
            return;
        }

        try {
            idCisterna = cisterna.getId();

            resultado = cisternaDao.activar(idCisterna);

            if (resultado > 0){
                iniciar(); // Refresca tabla y mostrar Cisternas Activo
                limpiarForm();
                footerController.mostrarMensaje("✔✔ Cisterna activada: " + cisterna.getMatricula());

            }else {
                footerController.mostrarMensaje("❌❌ No se dió de alta a ninguna cisterna ❌❌");
            }

        } catch (SQLException e) {
            footerController.mostrarMensaje("❌❌ Error al dar de alta a una cisterna ❌❌");
        }
    }

    public void cambiarEstadoBaja(){

        cisterna = tableController.getSeleccionado();

        if (cisterna == null) {
            footerController.mostrarMensaje("Selecciona una cisterna de la tabla");
            return;
        }

        try {
            idCisterna = cisterna.getId();

            resultado = cisternaDao.softDelete(idCisterna);

            if (resultado > 0){
                iniciar(); // Refresca tabla y mostrar Cisternas Activo
                limpiarForm();
                footerController.mostrarMensaje("✔✔ Cisterna dada de baja: " + cisterna.getMatricula());

            }else {
                footerController.mostrarMensaje("❌❌ No se dió de baja a ninguna cisterna ❌❌");
            }

        } catch (SQLException e) {
            footerController.mostrarMensaje("❌❌ Error al dar de baja a una cisterna ❌❌");
        }
    }

    public void eliminarCisterna(){

        cisterna = tableController.getSeleccionado();

        if (cisterna == null) {
            footerController.mostrarMensaje("Selecciona una cisterna de la tabla");
            return;
        }

        try {
            idCisterna = cisterna.getId();

            resultado = cisternaDao.delete(idCisterna);

            if (resultado > 0){
                iniciar(); // Refresca tabla y mostrar Clientes Activo
                limpiarForm();
                footerController.mostrarMensaje("✔✔ Cisterna: " + cisterna.getMatricula() + " eliminada ✔✔");

            }else {
                footerController.mostrarMensaje("❌❌ No se elimina la cisterna " + cisterna.getMatricula() +
                        " porque tiene lavados asociados ❌❌");
            }

        } catch (SQLException e) {
            footerController.mostrarMensaje("❌❌ Error al eliminar a una cisterna ❌❌");
        }
    }

    public void limpiarForm(){

        txtMatricula.clear();
        txtMaterial.clear();
        txtCapacidad.clear();

        // Volver a cargar los Clientes ACTIVO EN EL ComboBox de Datos
        cbnombreClientesDatos.getItems().clear();
        cbnombreClientesDatos.getItems().addAll(listaCliente);
        cbnombreClientesDatos.setValue(null);

        tableController.limpiarSeleccion();  // Quitar la selección de la fila en la tabla

        footerController.mostrarMensaje("Formulario vaciado");
    }

    public void exportarTablaCisternas() {

        try {
            // Obtener datos de la tabla
            List<Cisterna> lista = tableController.getDatosTabla();

            if (lista.isEmpty()) {
                footerController.mostrarMensaje("No hay datos para exportar");
                return;
            }

            // Cargar el reporte (.jrxml)
            JasperReport report = JasperCompileManager.compileReport(
                    getClass().getResourceAsStream("/reportes/cisternas.jrxml")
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
            fileChooser.setInitialFileName("cisternas.pdf");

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




