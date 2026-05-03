package com.lavadero.controller.lavados;

import com.lavadero.controller.RecetaController;
import com.lavadero.dao.*;
import com.lavadero.interfaces.ModuloFormController;
import com.lavadero.model.*;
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
import java.math.BigDecimal;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class FormController implements Initializable, ModuloFormController {

// Atributos
    private Usuario usuarioActual = new Usuario();      // Almacenamos el usuario logueado
    private UsuarioDAO usuarioDao = new UsuarioDAO();
    private List<Usuario> listaUsuario = new ArrayList<>();
    private Receta receta = new Receta();
    private RecetaDAO recetaDAO = new RecetaDAO();
    private List<Receta> listaRecetas = new ArrayList<>();
    private Cisterna cisterna  = new Cisterna();
    private CisternaDAO cisternaDao = new CisternaDAO();
    private List<Cisterna> listaCisternas = new ArrayList<>();
    private Cliente cliente = new Cliente();
    private ClienteDAO clienteDao = new ClienteDAO();
    private List<Cliente> listaClientes = new ArrayList<>();
    private Lavado lavado = new Lavado();
    private LavadoDAO lavadoDao = new LavadoDAO();
    private List<Lavado> listaLavados = new ArrayList<>();
    private DetalleRecetaDAO detalleRecetaDAO = new DetalleRecetaDAO();
    private List<DetalleReceta> listaDetalleRecetas;
    private RecetaController recetaController = new RecetaController();
    private Integer lavadoId;
    private int resultado;
    private String username;
    private BigDecimal precio;
    private Cisterna cisternaDatos = new Cisterna();
    private Receta  recetaDatos = new Receta();
    private boolean usuarioDatos;
    private boolean clienteActivo;

    private TableController tableController;
    private FooterController footerController;

// Atributos FXML  cbDatosReceta
    @FXML private ComboBox<Cisterna> cbDatosMatricula;
    @FXML private ComboBox<Receta> cbDatosReceta;
    @FXML private ComboBox<Usuario> cbFiltroUsuario;
    @FXML private ComboBox<Receta> cbFiltroReceta;
    @FXML private DatePicker dpFechaDesde;
    @FXML private DatePicker dpFechaHasta;
    @FXML private TextField txtObservaciones;
    @FXML private TextField txtFiltroCliente;
    @FXML private TextField txtFiltroMatricula;
    @FXML private TextField txtDatosUsuario;

    // Al iniciar la pantalla
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        // Obtener los Usuarios e introducirlos en el ComboBox del Filtro
        listaUsuario = obtenerUsuarios();                // listaUsuario = usuarioDao.findAll();
        cbFiltroUsuario.getItems().addAll(listaUsuario); // En el ComboBox se muestra toString de Usuario == username

        // Cargar el Usuario Login en el campo de texto de los Datos, se bloquea para que solo él pueda insertar lavados
        this.usuarioActual = SesionUsuario.getUsuario();  // con this. hacemos referencia al atributo de la clase
        txtDatosUsuario.setText(usuarioActual.getUsername());
        txtDatosUsuario.setDisable(true);
        txtDatosUsuario.setStyle("-fx-opacity: 0.5;");  // Hace que el texto no se vea tan gris claro

        // Obtener todas las Recetas e introducirlas en el ComboBox de Filtro
        listaRecetas = obtenerRecetas();                // listaReceta = recetaDao.findAll();
        cbFiltroReceta.getItems().addAll(listaRecetas); // En el ComboBox se muestra toString de Receta == nombre

        // Obtener las Receta ACTIVO e introducirlos en el ComboBox de Datos
        listaRecetas = obtenerRecetasActivo();                // listaReceta = recetaDao.findAllActivo();
        cbDatosReceta.getItems().addAll(listaRecetas);  // En el ComboBox se muestra toString de Receta == nombre

        // Obtener las Cisternas ACTIVO e introducirlos en el ComboBox de Datos
        listaCisternas = obtenerCisternasActivo();                // listaCisterna = cisternaDao.findAllActivo();
        cbDatosMatricula.getItems().addAll(listaCisternas); // En el ComboBox se muestra toString de Cisterna == matricula

    }

// Acciones del botón BUSCAR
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

            listaLavados = lavadoDao.searchByDate(fechaDesde, fechaHasta);
            tableController.cargarTabla(listaLavados);
            footerController.mostrarMensaje("CONSULTA REALIZADA");

            footerController.mostrarMensaje(  // Pasar String mediante resultado método list.isEmpty()
                    listaLavados.isEmpty()
                            ? "No se han encontrado resultados"              // if
                            : listaLavados.size() + " Lavados encontrados"   // else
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
                // Como listaCisterna es de tipo Cisterna, no podemos cargar la tabla que es de tipo Lavado,->
                // -> así que mediante Bucle For se ejecuta el método lavadoDAO.findByCisterna() ->
                // -> las Id de cada una de las cisternas se obtienen de listaCisternas ->
                // -> se almacenan los resultados en listaLavados
                listaCisternas = cisternaDao.searchByMatricula(txtFiltroMatricula.getText().trim());

                listaLavados.clear();  // Aseguramos que la listaLavados esté vacía

                for (Cisterna c : listaCisternas){
                    listaLavados.addAll(lavadoDao.findByCisterna(c.getId()));
                }

                tableController.cargarTabla(listaLavados);

                footerController.mostrarMensaje(   // Pasar String mediante resultado método list.isEmpty()
                        listaLavados.isEmpty()
                                ? "No se han encontrado resultados"                 // if
                                : listaLavados.size() + " Resultados encontrados"   // else
                );
            }

        } catch (SQLException e) {
            footerController.mostrarMensaje("❌❌ Error al realizar la consulta ❌❌");
            throw new RuntimeException(e);
        }
    }

    // Cliente
    @FXML
    void filtrarCliente(ActionEvent event) {

        try {
            if(txtFiltroCliente.getText().isBlank()){      // Campo vacío o con espacios
                footerController.mostrarMensaje("Introduce texto en el campo");

            }else {
                // Como listaCliente es de tipo Cliente, no podemos cargar la tabla que es de tipo Lavado,->
                // -> así que mediante Bucle For se ejecuta el método lavadoDAO.findByCliente() ->
                // -> las Id de cada uno de los clientes se obtienen de listaClientes ->
                // -> se almacenan los resultados en listaLavados
                listaClientes = clienteDao.searchByName(txtFiltroCliente.getText().trim());

                listaLavados.clear();// Aseguramos que la listaLavado esté vacía

                for (Cliente c : listaClientes){
                    listaLavados.addAll(lavadoDao.findByCliente(c.getId()));
                }

                tableController.cargarTabla(listaLavados);

                footerController.mostrarMensaje(   // Pasar String mediante resultado método list.isEmpty()
                        listaLavados.isEmpty()
                                ? "No se han encontrado resultados"                 // if
                                : listaLavados.size() + " Resultados encontrados"   // else
                );
            }

        } catch (SQLException e) {
            footerController.mostrarMensaje("❌❌ Error al realizar la consulta ❌❌");
            throw new RuntimeException(e);
        }
    }

    // Receta
    @FXML
    void filtrarReceta(ActionEvent event) {

        // Obtenemos el Objeto Receta del ComboBox, en el van todos sus atributos
        Receta seleccionadaFiltro = cbFiltroReceta.getValue();

        if (seleccionadaFiltro == null) {
            footerController.mostrarMensaje("Selecciona una receta");
            return;
        }

        try {
            listaLavados = lavadoDao.findByReceta(seleccionadaFiltro.getId());

            tableController.cargarTabla(listaLavados);

            footerController.mostrarMensaje(  // Pasar String mediante resultado método list.isEmpty()
                    listaLavados.isEmpty()
                            ? "No se ha realizado ningún lavado con la receta " + seleccionadaFiltro.getNombre()             // if
                            : "Se han realizado " + listaLavados.size() + " lavados con la receta " + seleccionadaFiltro.getNombre()  // else
            );

        } catch (SQLException e) {
            footerController.mostrarMensaje("Error al filtrar por Receta");
        }
    }

    // Usuario
    @FXML
    void filtrarUsuario(ActionEvent event) {

        // Obtenemos el Objeto Usuario del ComboBox, en el van todos sus atributos
        Usuario seleccionadoFiltro = cbFiltroUsuario.getValue();

        if (seleccionadoFiltro == null) {
            footerController.mostrarMensaje("Selecciona un usuario");
            return;
        }

        try {
            listaLavados = lavadoDao.findByUsuario(seleccionadoFiltro.getId());

            tableController.cargarTabla(listaLavados);

            footerController.mostrarMensaje(  // Pasar String mediante resultado método list.isEmpty()
                    listaLavados.isEmpty()
                            ? "El usuario " + seleccionadoFiltro.getUsername() + " no ha realizado ningún lavado"                       // if
                            : "El usuario " + seleccionadoFiltro.getUsername() + " ha realizado " + listaLavados.size() + " lavados"    // else
            );

        } catch (SQLException e) {
            footerController.mostrarMensaje("Error al filtrar por Usuario");
        }
    }

// Métodos interfaz
    // Cargar la tabla de últimos 20 lavados y mostrar mensaje en el footer.
    // Llamado desde MainController
    @Override
    public void iniciar() {

        try {
            listaLavados = lavadoDao.findLastTwenty();
            tableController.cargarTabla(listaLavados);
            footerController.mostrarMensaje(    // Pasar String mediante resultado método list.isEmpty()
                    listaLavados.isEmpty()
                            ? "No hay lavados"                                           // if
                            : listaLavados.size() + " últimos lavados realizados ✔✔"    // else
            );

        } catch (SQLException e) {
            footerController.mostrarMensaje("❌❌ Error al cargar lavados ❌❌");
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
    // Obtener todos los Usuarios e introducirlos en los ComboBox de Filtros
    public List<Usuario> obtenerUsuarios(){

        try {
            listaUsuario = usuarioDao.findAll();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return listaUsuario;
    }

    // Obtener todas las Recetas e introducirlas en el ComboBox de Filtros
    public List<Receta> obtenerRecetas(){

        try {
            listaRecetas = recetaDAO.findAll();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return listaRecetas;
    }

    // Obtener las Recetas ACTIVO e introducirlas en el ComboBox de Datos
    public List<Receta> obtenerRecetasActivo(){

        try {
            listaRecetas = recetaDAO.findAllActivo();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return listaRecetas;
    }

    // Obtener las Cisternas ACTIVO e introducir las matrículas en el ComboBox de Datos
    public List<Cisterna> obtenerCisternasActivo(){

        try {
            listaCisternas = cisternaDao.findAllActivo();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return listaCisternas;
    }

    // Obtener el precio total de la receta
    public BigDecimal obtenerPrecio(int id){

        BigDecimal precioReceta = null;

        try {

            // Obtener todos los detalle receta mediante el Id de la receta del ComboBox Datos
            listaDetalleRecetas = detalleRecetaDAO.findByRecetaId(id);
            // Calcular el precio total de todos los detalle receta
            precioReceta = recetaController.calcularCosteTotal(listaDetalleRecetas);

        } catch (SQLException e) {
            footerController.mostrarMensaje("❌❌ No se ha podido obtener el precio de la receta ❌❌");
        }
        return precioReceta;
    }

    // TABLE
    // Rellenar los campos de DATOS LAVADOS al seleccionar una fila de la tabla
    public void cargarLavado(Lavado lavado) {

        if (lavado == null) return;

        // Deshabilitar la elección de matrícula al rellenar los campos de Datos
        cbDatosMatricula.setDisable(true);
        cbDatosMatricula.setStyle("-fx-opacity: 1;");  // Hace que el texto no se vea tan gris claro

        // Rellenar los campos
        // Selecciona en el ComboBox la receta de la tabla
        for (Receta r : cbDatosReceta.getItems()) {         // Recorrer el combobox de objetos Receta
            if (r.getId().equals(lavado.getRecetaId())) {   // Cuando el Id de uno del combobox es igual al de la fila
                cbDatosReceta.setValue(r);                  // Se carga el objeto Receta en el combobox
                break;                                      // El ComboBox queda vacío si la Receta es Baja
            }
        }
        // Selecciona en el ComboBox la matrícula de la tabla
        for (Cisterna c : cbDatosMatricula.getItems()) {    // Recorrer el combobox de objetos Cisterna
            if (c.getId().equals(lavado.getCisternaId())) { // Cuando el Id de uno del combobox es igual al de la fila
                cbDatosMatricula.setValue(c);               // Se carga el objeto Cisterna en el combobox
                break;                                      // El ComboBox queda vacío si la Cisterna es Baja
            }
        }
        // Rellenar observaciones
        txtObservaciones.setText(lavado.getObservaciones());
    }

    // FOOTER
    public void insertarLavado() {

        // Si los campos Receta, Matrícula o Usuario están vacíos
        cisternaDatos = cbDatosMatricula.getValue();
        recetaDatos = cbDatosReceta.getValue();
        usuarioDatos = txtDatosUsuario.getText().isEmpty();

        // Si algún campo está vacío
        if((recetaDatos == null) || (cisternaDatos == null) || usuarioDatos ) {
            footerController.mostrarMensaje("❌❌ Los campos Matricula, Receta o Usuario han de estar rellenos ❌❌");
        return;
        }

        // Comprobar si el Cliente de la fila seleccionada está ACTIVO
        try {
           clienteActivo = cisternaDao.clienteExistsActivoByIdCisterna(cisternaDatos.getId());

        } catch (SQLException e) {
            footerController.mostrarMensaje("❌❌ Error al comprobar si el Cliente del lavado seleccionado está ACTIVO ❌❌");
        }

        // Si el cliente seleccionado no está activo
        if (!clienteActivo) {
            footerController.mostrarMensaje("❌❌ No es posible crear un nuevo lavado porque el cliente de la cisterna no es ACTIVO ❌❌");
        }

        // Insertar lavado
        else {
            try {
                // Obtener el precio de la receta
                precio = obtenerPrecio(recetaDatos.getId());

                // Crear objeto lavado
                lavado.setRecetaId(recetaDatos.getId());
                lavado.setCisternaId(cisternaDatos.getId());
                lavado.setUsuarioId(usuarioActual.getId());
                lavado.setPrecio(precio);
                lavado.setObservaciones(txtObservaciones.getText());

                lavadoDao.insert(lavado);

                // Objeto lavado para mostrar la información
                Lavado lavadoInsert = lavadoDao.findById(lavado.getId());

                iniciar(); // Refresca tabla y mostrar los últimos 20 lavados, incluido el insertado
                limpiarForm();

                footerController.mostrarMensaje("✔✔ Nuevo Lavado creado: " + lavadoInsert.getInfo());

            } catch (SQLException e) {
                footerController.mostrarMensaje("❌❌ Error al insertar el lavado ❌❌");
            }
        }
    }

    public void actualizarLavado() {
        // Solo se actualiza la receta y las observaciones, el precio se actualiza al cambiar de Receta

        // Obtener el objeto lavado seleccionado de la lista
        lavado = tableController.getSeleccionado();

        // Si no se ha seleccionado un lavado de la lista
        if (lavado == null) {
            footerController.mostrarMensaje("Selecciona un lavado de la lista");
            return;
        }

        // Si los campos Receta, Matrícula o Usuario están vacíos
        cisternaDatos = cbDatosMatricula.getValue();
        recetaDatos = cbDatosReceta.getValue();
        usuarioDatos = txtDatosUsuario.getText().isEmpty();

        if((recetaDatos == null) || (cisternaDatos == null) || usuarioDatos ) {
            footerController.mostrarMensaje("❌❌ Los campos Matricula, Receta o Usuario han de estar rellenos ❌❌");
        }

        // Actualizar lavado
        else {
            try {
                // Obtener el precio de la receta
                precio = obtenerPrecio(recetaDatos.getId());

                lavado.setRecetaId(recetaDatos.getId());
                lavado.setPrecio(precio);
                lavado.setObservaciones(txtObservaciones.getText());

                lavadoDao.update(lavado);

                // Objeto lavado para mostrar la información
                Lavado lavadoUpdate = lavadoDao.findById(lavado.getId());

                iniciar(); // Refresca tabla y mostrar los últimos 20 lavados
                limpiarForm();
                footerController.mostrarMensaje("✔✔ Lavado actualizado id: " + lavadoUpdate.getId());

            } catch (SQLException e) {
                footerController.mostrarMensaje("❌❌ Error al actualizar el lavado ❌❌");
            }
        }
    }

    public void eliminarLavado(){

        // Obtener el objeto lavado seleccionado de la lista
        lavado = tableController.getSeleccionado();

        // Si no se ha seleccionado un lavado de la lista
        if (lavado == null) {
            footerController.mostrarMensaje("Selecciona un lavado");
        }

        else {
            try {
                lavadoId = lavado.getId();

                resultado = lavadoDao.delete(lavadoId);

                if (resultado > 0){
                    iniciar(); // Refresca tabla y mostrar los últimos 20 lavados
                    limpiarForm();
                    footerController.mostrarMensaje("✔✔ Lavado: " + lavado.getInfo() + " eliminado ✔✔");

                }else {
                    footerController.mostrarMensaje("❌❌ No se elimina el lavado porque no está en la base de datos ❌❌");
                }

            } catch (SQLException e) {
                footerController.mostrarMensaje("❌❌ Error al eliminar un lavado ❌❌");
            }
        }
    }

    public void listarTodos(){

        try {
            listaLavados = lavadoDao.findAll();
            tableController.cargarTabla(listaLavados);
            footerController.mostrarMensaje(    // Pasar String mediante resultado método list.isEmpty()
                    listaLavados.isEmpty()
                            ? "No hay lavados"                           // if
                            : listaLavados.size() + " lavados cargados"   // else
            );

        } catch (SQLException e) {
            footerController.mostrarMensaje("❌❌ Error al cargar lavados ❌❌");
        }
    }

    public void limpiarForm(){
        cbDatosMatricula.setValue(null);
        cbDatosReceta.setValue(null);
        txtObservaciones.clear();
        cbDatosMatricula.setDisable(false);  // Habilitar selección ComboBox Matrícula
        tableController.limpiarSeleccion();  // Quitar la selección de la fila en la tabla

        footerController.mostrarMensaje("Formulario vaciado");
    }

    public void exportarTablaLavados() {
        try {
            // Obtener datos de la tabla
            List<Lavado> lista = tableController.getDatosTabla();

            if (lista.isEmpty()) {
                footerController.mostrarMensaje("No hay datos para exportar");
                return;
            }

            // Cargar el reporte (.jrxml)
            JasperReport report = JasperCompileManager.compileReport(
                    getClass().getResourceAsStream("/reportes/lavados.jrxml")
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
            fileChooser.setInitialFileName("lavados.pdf");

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




