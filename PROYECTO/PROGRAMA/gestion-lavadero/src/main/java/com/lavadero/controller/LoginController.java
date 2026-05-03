package com.lavadero.controller;

import com.lavadero.model.Usuario;
import com.lavadero.service.LoginService;
import com.lavadero.session.SesionUsuario;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {

    @FXML
    private Label lblMensaje;

    @FXML
    private PasswordField txtPassword;

    @FXML
    private TextField txtUsername;

    @FXML
    private void handleLogin(ActionEvent event) {
        String user = txtUsername.getText();
        String pass = txtPassword.getText();

        if (user.isEmpty() || pass.isEmpty()) {
            lblMensaje.setText("Rellena todos los campos");
            return;
        }
        try {
            // Preguntar a la base de datos si el user existe y está 'ACTIVO' y el pass es correcto
            // Obtenemos un usuario a través de usuarioDAO.findByUsername(username)
            LoginService loginService = new LoginService();
            Usuario usuario = loginService.login(user, pass);

            if (usuario != null) {
                lblMensaje.setText("✔✔ Login correcto ✔✔");

                // Guardar sesión con el usuario logueado
                SesionUsuario.setUsuario(usuario);

                // Cambiar a la pantalla principal
                abrirPantallaPrincipal(event);

            } else {
                lblMensaje.setText("❌❌ Usuario no encontrado o contraseña incorrecta ❌❌");
            }

        } catch (Exception e) {
            lblMensaje.setText("❌❌ Error en el sistema ❌❌");
            e.printStackTrace();
        }
    }

    // Método para abrir la pantalla principal
    private void abrirPantallaPrincipal(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/lavadero/main-view.fxml")
            );

            // Crea la escena y le asocia la parte gráfica
            Parent root = loader.load();

            // Obtener la ventana (window) de la escena (scene) donde está txtUsername
            Stage stage = (Stage) txtUsername.getScene().getWindow();

            // Pone la escena (/com/lavadero/main-view.fxml) en la ventana
            stage.getScene().setRoot(root);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}//ENDCLASS
