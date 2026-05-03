package com.lavadero.controller.usuarios;

import com.lavadero.dao.UsuarioDAO;
import com.lavadero.enums.Rol;
import com.lavadero.interfaces.ModuloFormController;
import com.lavadero.model.Usuario;
import com.lavadero.session.SesionUsuario;
import com.lavadero.util.PasswordUtil;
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
    private Usuario usuario  = new Usuario();
    private UsuarioDAO dao = new UsuarioDAO();
    private List<Usuario> list = new ArrayList<>();
    private Integer idUsuario;
    private int resultado;
    private Usuario usuarioActual = new Usuario();      // Almacenamos el usuario logueado

    private TableController tableController;
    private FooterController footerController;

// Atributos FXML
    @FXML private ComboBox<String> cbEstadoFiltro;
    @FXML private ComboBox<Rol> cbRolFiltro;
    @FXML private ComboBox<Rol> cbRolDatos;
    @FXML private TextField txtFiltroUsername;
    @FXML private TextField txtUsername;
    @FXML private TextField txtPassword;

// Al iniciar la pantalla
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        // Obtener los valores de ComboBox Estado e inicializar con "Todos"
        cbEstadoFiltro.getItems().addAll("Todos", "Activo", "Baja");
        cbEstadoFiltro.setValue("Todos"); // valor por defecto

        // Obtener los valores de los ComboBox Rol
        cbRolFiltro.getItems().addAll(Rol.values());
        cbRolDatos.getItems().addAll(Rol.values());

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
                            ? "No se han encontrado resultados"        // if
                            : list.size() + " usuarios encontrados"    // else
            );

        } catch (SQLException e) {
            footerController.mostrarMensaje("❌❌ Error al realizar la consulta ❌❌");
            throw new RuntimeException(e);
        }
    }

    // Usuario
    @FXML
    void filtrarUsuario(ActionEvent event) {
        try {
            if(txtFiltroUsername.getText().isBlank()){        // Campo vacío o con espacios
                footerController.mostrarMensaje("Introduce texto en el campo");

            }else {
                list = dao.searchByUsername(txtFiltroUsername.getText().trim());
                tableController.cargarTabla(list);

                footerController.mostrarMensaje(   // Pasar String mediante resultado método list.isEmpty()
                        list.isEmpty()
                                ? "No se han encontrado resultados"       // if
                                : list.size() + " usuarios encontrados"   // else
                );
            }

        } catch (SQLException e) {
            footerController.mostrarMensaje("❌❌ Error al realizar la consulta ❌❌");
            throw new RuntimeException(e);
        }
    }

    // Rol
    @FXML
    void filtrarRol(ActionEvent event) {

        try {
            Rol rolSeleccionado = cbRolFiltro.getValue();

            // Si no se selecciona ningún Rol
            if (rolSeleccionado == null) {
                footerController.mostrarMensaje("Selecciona un rol");
                return;
            }

            list = dao.findByRol(rolSeleccionado);
            tableController.cargarTabla(list);

            footerController.mostrarMensaje(  // Pasar String mediante resultado método list.isEmpty()
                    list.isEmpty()
                            ? "No se han encontrado usuarios con ese rol"   // if
                            : list.size() + " usuarios encontrados"         // else
            );

        } catch (SQLException e) {
            footerController.mostrarMensaje("❌❌ Error al filtrar por rol ❌❌");
        }
    }

// Métodos interfaz
    // Cargar la tabla Usuarios Activo y mostrar mensaje en el footer.
    // Llamado desde MainController
    @Override
    public void iniciar() {

        try {
            list = dao.findAllActivo();
            tableController.cargarTabla(list);
            footerController.mostrarMensaje(    // Pasar String mediante resultado método list.isEmpty()
                    list.isEmpty()
                            ? "No hay usuarios activos"                        // if
                            : list.size() + " usuarios activos cargados ✔✔"   // else
            );

        } catch (SQLException e) {
            footerController.mostrarMensaje("❌❌ Error al cargar usuarios ❌❌");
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
    // Rellernar los campos de DATOS USUARIO al seleccionar una fila de la tabla
    public void cargarUsuario(Usuario usuario) {

        if (usuario == null) return;

        txtUsername.setText(usuario.getUsername());
        cbRolDatos.setValue(usuario.getRol());
    }

    // FOOTER
    public void insertarUsuario() {

        // Si los campos Username y Rol están vacios
        boolean username = txtUsername.getText().isEmpty();
        boolean rol = cbRolDatos.getValue() == null;
        boolean password = txtPassword.getText().isEmpty();

        if(username || rol || password) {
            footerController.mostrarMensaje("❌❌ Los campos Username, Rol y Password han de estar rellenos ❌❌");
            return;
        }

        try {
            usuario.setUsername(txtUsername.getText());
            usuario.setPassword(PasswordUtil.hashPassword(txtPassword.getText()));
            usuario.setRol(cbRolDatos.getValue());

            dao.insert(usuario);

            iniciar(); // Refresca tabla y mostrar Usuarios Activo incluida la insertado
            limpiarForm();
            footerController.mostrarMensaje("✔✔ Usuario insertado: " + usuario.getInfo());

        } catch (SQLException e) {
            // 23505 -> Código de PSQLException: duplicate key value violates unique constraint, porque username es UNIQUE
            footerController.mostrarMensaje(        // Pasar String mediante resultado método "23505".equals(e.getSQLState())
                    "23505".equals(e.getSQLState())
                            ? "❌❌ Error: El usuario ya existe en la base de datos ❌❌"   // if
                            : "❌❌ Error al insertar un usuario ❌❌"                      // else
            );
        }
    }

    public void actualizarUsuario() {

        usuario = tableController.getSeleccionado();

        // Si los campos Username y Rol están vacios
        boolean username = txtUsername.getText().isEmpty();
        boolean rol = cbRolDatos.getValue() == null;
        boolean password = txtPassword.getText().isEmpty();

        // Si no se selecciona ningún usuario
        if (usuario == null) {
            footerController.mostrarMensaje("Selecciona un usuario de la tabla");
        }

        // Campos vacíos
        else if (username || rol || password) {
            footerController.mostrarMensaje("❌❌ Los campos Username, Rol y Password han de estar rellenos ❌❌");
        }

        // Si el Usuario a actualizar no es el mismo que el logueado
        else if (usuarioActual != null && !usuario.getId().equals(usuarioActual.getId())) {
            footerController.mostrarMensaje("❌❌ El usuario a actualizar no es el mismo que el de la sesión ❌❌");
        }

        // Actualizar Usuario
        else {
            try {
                usuario.setUsername(txtUsername.getText());
                usuario.setPassword(PasswordUtil.hashPassword(txtPassword.getText()));
                usuario.setRol(cbRolDatos.getValue());

                dao.update(usuario);

                iniciar(); // Refresca tabla y mostrar Usuarios Activo
                limpiarForm();
                footerController.mostrarMensaje("✔✔ Usuario actualizado: " + usuario.getUsername());

            } catch (SQLException e) {
                // 23505 -> Código de PSQLException: duplicate key value violates unique constraint, porque Username es UNIQUE
                footerController.mostrarMensaje(   // Pasar String mediante resultado método "23505".equals(e.getSQLState())
                        "23505".equals(e.getSQLState())
                                ? "❌❌ Error: El usuario ya existe en la base de datos ❌❌"   // if
                                : "❌❌ Error al insertar el usuario ❌❌"                      // else
                );
            }
        }
    }

    public void cambiarEstadoActivo(){
        usuario = tableController.getSeleccionado();

        if (usuario == null) {
            footerController.mostrarMensaje("Selecciona un usuario de la tabla");
            return;
        }

        try {
            idUsuario = usuario.getId();

            resultado = dao.activar(idUsuario);

            if (resultado > 0){
                iniciar(); // Refresca tabla y mostrar Usuarios Activo
                limpiarForm();
                footerController.mostrarMensaje("✔✔ Usuario activado: " + usuario.getUsername());

            }else {
                footerController.mostrarMensaje("❌❌ No se dió de alta a ningún usuario ❌❌");
            }

        } catch (SQLException e) {
            footerController.mostrarMensaje("❌❌ Error al dar de alta a un usuario ❌❌");
        }
    }

    public void cambiarEstadoBaja(){

        usuario = tableController.getSeleccionado();


        if (usuario == null) {
            footerController.mostrarMensaje("Selecciona un usuario de la tabla");
            return;
        }

        // El usuario logueado no puede darse de baja a sí mismo
        if (usuarioActual != null && usuario.getId().equals(usuarioActual.getId())) {
            footerController.mostrarMensaje("❌❌  No es posible dar de baja al usuario actualmente logueado ❌❌");
            return;
        }

        try {
            idUsuario = usuario.getId();

            resultado = dao.softDelete(idUsuario);

            if (resultado > 0){
                iniciar();      // Refresca tabla y mostrar Usuarios Activo
                limpiarForm();
                footerController.mostrarMensaje("✔✔ Usuario dado de baja: " + usuario.getUsername());

            }else {
                footerController.mostrarMensaje("❌❌ No se dió de baja a ningún usuario ❌❌");
            }

        } catch (SQLException e) {
            footerController.mostrarMensaje("❌❌ Error al dar de baja a un usuario ❌❌");
        }
    }

    public void eliminarUsuario(){

        usuario = tableController.getSeleccionado();

        if (usuario == null) {
            footerController.mostrarMensaje("Selecciona un usuario de la tabla");
        }

        // El usuario logueado no se puede eliminar a sí mismo
        else if (usuarioActual != null && usuario.getId().equals(usuarioActual.getId())) {
            footerController.mostrarMensaje("❌❌  No es posible eliminar al usuario actualmente logueado ❌❌");
        }

        else {
            try {
                idUsuario = usuario.getId();

                resultado = dao.delete(idUsuario);

                if (resultado > 0){
                    iniciar();      // Refresca tabla y mostrar Usuarios Activo
                    limpiarForm();
                    footerController.mostrarMensaje("✔✔ Usuario: " + usuario.getUsername() + " eliminado ✔✔");

                }else {
                    footerController.mostrarMensaje("❌❌ No se elimina el usuario " + usuario.getUsername() +
                            " porque tiene lavados asociados ❌❌");
                }

            } catch (SQLException e) {
                footerController.mostrarMensaje("❌❌ Error al eliminar a un usuario ❌❌");
            }
        }
    }

    public void limpiarForm(){

        txtUsername.clear();
        cbRolDatos.setValue(null);
        txtPassword.clear();
        tableController.limpiarSeleccion();  // Quitar la selección de la fila en la tabla

        footerController.mostrarMensaje("Formulario vaciado");
    }

    public void exportarTablaUsuarios() {

        try {
            // Obtener datos de la tabla
            List<Usuario> lista = tableController.getDatosTabla();

            if (lista.isEmpty()) {
                footerController.mostrarMensaje("No hay datos para exportar");
                return;
            }

            // Cargar el reporte (.jrxml)
            JasperReport report = JasperCompileManager.compileReport(
                    getClass().getResourceAsStream("/reportes/usuarios.jrxml")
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
            fileChooser.setInitialFileName("usuarios.pdf");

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




