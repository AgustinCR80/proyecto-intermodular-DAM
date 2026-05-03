package com.lavadero.controller;

import com.lavadero.interfaces.ModuloFooterController;
import com.lavadero.interfaces.ModuloFormController;
import com.lavadero.interfaces.ModuloTableController;
import com.lavadero.model.Usuario;
import com.lavadero.session.SesionUsuario;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.animation.TranslateTransition;
import javafx.util.Duration;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class MainController implements Initializable { // Para ejecutar código al abrir la pantalla

    // Hay que tener una variable por cada uno de los elementos de fxml
    @FXML private BorderPane root;
    @FXML private Label lblBienvenida;
    @FXML private Button btnMenu;
    @FXML private VBox leftMenu;
    @FXML private VBox centerArea;
    @FXML private ScrollPane rightContainer;
    @FXML private VBox rightArea;
    @FXML private VBox bottomArea;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        // Todo el código que se ponga aquí, se ejecuta nada más cargar la Scene
        // Pone el username en el header
        Usuario usuarioActual = SesionUsuario.getUsuario();
        lblBienvenida.setText(usuarioActual.getUsername());

        // Estado inicial (MAIN VIEW)
        ocultarTodoModoInicio();        // Línea 191

        // Escuchar el tamaño de la ventana y ajustar el tamaño
        lblBienvenida.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                newScene.widthProperty().addListener((o, oldVal, newVal) -> {
                    ajustarLayout(newVal.doubleValue());
                });
            }
        });
    }


    // LOGOUT
    // Pulsar el botón de cerrar sesión
    @FXML
    void handleLogout(ActionEvent event) {

        try {
            // Cerrar sesión
            SesionUsuario.cerrarSesion();

            // Cargar la pantalla login
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/lavadero/login.fxml")
            );

            // Crea la escena y le asocia la parte gráfica
            Parent root = loader.load();

            // Obtener la ventana (window) de la escena (scene) donde está lblBienvenida
            Stage stage = (Stage) lblBienvenida.getScene().getWindow();

            // Pone la escena (/com/lavadero/login.fxml) en la ventana
            stage.getScene().setRoot(root);


        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    // NAVEGACIÓN //
    // Elegir a qué sección de la aplicación ir
    @FXML
    void irCisternas(ActionEvent event) {

        activarModoApp();

        cargarModulo(  // Crear y conectar controladores de las pantallas

                "/com/lavadero/cisternas-view/cisternas-form.fxml",
                "/com/lavadero/cisternas-view/cisternas-table.fxml",
                "/com/lavadero/cisternas-view/cisternas-footer.fxml"
        );
        ajustarLayout(lblBienvenida.getScene().getWidth());
    }

    @FXML
    void irClientes(ActionEvent event) {

        activarModoApp();

        cargarModulo(  // Crear y conectar controladores de las pantallas

                "/com/lavadero/clientes-view/clientes-form.fxml",
                "/com/lavadero/clientes-view/clientes-table.fxml",
                "/com/lavadero/clientes-view/clientes-footer.fxml"
        );
        ajustarLayout(lblBienvenida.getScene().getWidth());
    }

    @FXML
    void irProductos(ActionEvent event) {

        activarModoApp();

        cargarModulo(  // Crear y conectar controladores de las pantallas

                "/com/lavadero/productos-view/productos-form.fxml",
                "/com/lavadero/productos-view/productos-table.fxml",
                "/com/lavadero/productos-view/productos-footer.fxml"
        );
        ajustarLayout(lblBienvenida.getScene().getWidth());
    }

    @FXML
    void irLavados(ActionEvent event) {

       activarModoApp();

       cargarModulo(  // Crear y conectar controladores de las pantallas
                "/com/lavadero/lavados-view/lavados-form.fxml",
                "/com/lavadero/lavados-view/lavados-table.fxml",
                "/com/lavadero/lavados-view/lavados-footer.fxml"
        );
        ajustarLayout(lblBienvenida.getScene().getWidth());
    }

    @FXML
    void irRecetas(ActionEvent event) {

        activarModoApp();

        cargarModulo(  // Crear y conectar controladores de las pantallas

                "/com/lavadero/recetas-view/recetas-form.fxml",
                "/com/lavadero/recetas-view/recetas-table.fxml",
                "/com/lavadero/recetas-view/recetas-footer.fxml"
        );
        ajustarLayout(lblBienvenida.getScene().getWidth());
    }

    @FXML
    void irUsuarios(ActionEvent event) {

      activarModoApp();

      cargarModulo(  // Crear y conectar controladores de las pantallas
                "/com/lavadero/usuarios-view/usuarios-form.fxml",
                "/com/lavadero/usuarios-view/usuarios-table.fxml",
                "/com/lavadero/usuarios-view/usuarios-footer.fxml"
        );
        ajustarLayout(lblBienvenida.getScene().getWidth());
    }

    public void irDetalleReceta(ActionEvent actionEvent) {

        activarModoApp();

        cargarModulo(  // Crear y conectar controladores de las pantallas
                "/com/lavadero/detalleRecetas-view/detalleReceta-form.fxml",
                "/com/lavadero/detalleRecetas-view/detalleReceta-table.fxml",
                "/com/lavadero/detalleRecetas-view/detalleReceta-footer.fxml"
        );
        ajustarLayout(lblBienvenida.getScene().getWidth());
    }


    // MODOS DE PANTALLA //
    // Estado inicial (main-view)
    // Deshabilitar el footer y el menu desplegable izquierdo
    private void ocultarTodoModoInicio() {
        btnMenu.setVisible(false);
        btnMenu.setManaged(false);

        leftMenu.setVisible(false);
        leftMenu.setManaged(false);

        root.setRight(null);
        root.setBottom(null);
    }

    // Estado cuando entras a módulos (clientes, cisternas, usuarios,...)
    // Footer y menu desplegable activos
    private void activarModoApp() {

        // Mostrar botón menu desplegable
        btnMenu.setVisible(true);
        btnMenu.setManaged(true);

        // IMPORTANTE: menú sigue oculto
        leftMenu.setVisible(false);
        leftMenu.setManaged(false);

        // Mostrar paneles
        root.setRight(rightContainer);
        root.setBottom(bottomArea);
    }


    // AJUSTAR PANTALLA //
    // Método para ajustar el contenido a las dimensiones de la pantalla
    private void ajustarLayout(double ancho) {

        if (ancho < 800) {
            // PANTALLA PEQUEÑA
            leftMenu.setVisible(false);
            leftMenu.setManaged(false);
            rightContainer.setVisible(false);
            rightContainer.setManaged(false);

        } else if (ancho < 1000) {
            // PANTALLA MEDIANA
            rightContainer.setVisible(false);
            rightContainer.setManaged(false);

        } else {
            // PANTALLA GRANDE
            rightContainer.setVisible(true);
            rightContainer.setManaged(true);
        }
    }


    // MENÚ DESPLEGABLE //
    // Método para mostrar y ocultar el menu desplegable de la izquierda al pulsarbotón Menu
    @FXML
    private void toggleMenu() {

        if (!leftMenu.isVisible()) {

            leftMenu.setVisible(true);
            leftMenu.setManaged(true);

            TranslateTransition tt = new TranslateTransition(Duration.millis(200), leftMenu);
            tt.setFromX(-200);
            tt.setToX(0);
            tt.play();

        } else {
            TranslateTransition tt = new TranslateTransition(Duration.millis(200), leftMenu);
            tt.setFromX(0);
            tt.setToX(-200);

            tt.setOnFinished(e -> {
                leftMenu.setVisible(false);
                leftMenu.setManaged(false);
            });

            tt.play();
        }
    }


    // CREAR CONTROLADORES Y CONECTARLOS //
    // Conectar Form, Footer y Table
    private void cargarModulo(String form, String table, String footer) {

        try {
            // Controlador tableController
            FXMLLoader loaderTabla = new FXMLLoader(getClass().getResource(table));
            Node tablaNode = loaderTabla.load();
            ModuloTableController<?> tableController = loaderTabla.getController();

            // Controlador footerController
            FXMLLoader loaderFooter = new FXMLLoader(getClass().getResource(footer));
            Node footerNode = loaderFooter.load();
            ModuloFooterController footerController = loaderFooter.getController();

            // Controlador formController
            FXMLLoader loaderForm = new FXMLLoader(getClass().getResource(form));
            Node formNode = loaderForm.load();
            ModuloFormController formController = loaderForm.getController();

            // Conectar controlador Form con controladores Table y Footer
            formController.setTableController(tableController);
            formController.setFooterController(footerController);

            // Conectar controlador Table con Form
            tableController.setFormController(formController);

            // Conectar controlador Footer con Form
            footerController.setFormController(formController);

            // Renderizar
            centerArea.getChildren().setAll(formNode);
            rightArea.getChildren().setAll(tablaNode);
            bottomArea.getChildren().setAll(footerNode);

            VBox.setVgrow(formNode, javafx.scene.layout.Priority.ALWAYS);
            VBox.setVgrow(tablaNode, javafx.scene.layout.Priority.ALWAYS);
            VBox.setVgrow(footerNode, javafx.scene.layout.Priority.NEVER);

            // Método que se ejecuta al iniciar las vista, carga la tabla y el mensaje en el footer
            formController.iniciar();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}//ENDCLASS

