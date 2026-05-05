package com.ignis.controlador;

import com.ignis.modelo.servicio.ServicioAutenticacion;
import com.ignis.modelo.servicio.ServicioAutenticacion.ResultadoLogin;
import com.ignis.vista.Aplicacion;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URL;
import java.util.ResourceBundle;

public class ControladorLogin implements Initializable {

    private static final Logger log = LoggerFactory.getLogger(ControladorLogin.class);

    private final ServicioAutenticacion servicioAuth = new ServicioAutenticacion();
    private boolean limpiandoProgramaticamente = false;

    @FXML private TextField     txtUsername;
    @FXML private PasswordField txtContrasena;
    @FXML private TextField     txtContrasenaVisible;
    @FXML private Button        btnTogglePass;
    @FXML private Button        btnLogin;
    @FXML private Label         lblError;

    private boolean contrasenaVisible = false;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        ocultarError();

        txtUsername.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) txtContrasena.requestFocus();
        });
        txtContrasena.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) onLogin();
        });

        txtUsername.textProperty().addListener((obs, prev, next) -> {
            if (!limpiandoProgramaticamente) ocultarError();
        });
        txtContrasena.textProperty().addListener((obs, prev, next) -> {
            if (!limpiandoProgramaticamente) ocultarError();
            // Sincronizar con el campo visible
            if (!contrasenaVisible) txtContrasenaVisible.setText(next);
        });
        txtContrasenaVisible.textProperty().addListener((obs, prev, next) -> {
            if (!limpiandoProgramaticamente) ocultarError();
            // Sincronizar con el campo oculto
            if (contrasenaVisible) txtContrasena.setText(next);
        });
        txtContrasenaVisible.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) onLogin();
        });

        Platform.runLater(() -> txtUsername.requestFocus());
    }

    @FXML
    private void toggleContrasena() {
        contrasenaVisible = !contrasenaVisible;
        if (contrasenaVisible) {
            txtContrasenaVisible.setText(txtContrasena.getText());
            txtContrasena.setVisible(false);
            txtContrasena.setManaged(false);
            txtContrasenaVisible.setVisible(true);
            txtContrasenaVisible.setManaged(true);
            txtContrasenaVisible.requestFocus();
            txtContrasenaVisible.positionCaret(txtContrasenaVisible.getText().length());
            btnTogglePass.setText("🙈");
        } else {
            txtContrasena.setText(txtContrasenaVisible.getText());
            txtContrasenaVisible.setVisible(false);
            txtContrasenaVisible.setManaged(false);
            txtContrasena.setVisible(true);
            txtContrasena.setManaged(true);
            txtContrasena.requestFocus();
            txtContrasena.positionCaret(txtContrasena.getText().length());
            btnTogglePass.setText("👁");
        }
    }

    @FXML
    public void onLogin() {
        String username   = txtUsername.getText().trim();
        String contrasena = contrasenaVisible
            ? txtContrasenaVisible.getText()
            : txtContrasena.getText();

        if (username.isEmpty() || contrasena.isEmpty()) {
            mostrarError("Por favor, introduce usuario y contrasena.");
            return;
        }

        btnLogin.setDisable(true);
        ocultarError();

        ResultadoLogin resultado = servicioAuth.login(username, contrasena);

        if (resultado == ResultadoLogin.EXITO) {
            log.info("Acceso concedido, navegando al panel principal");
            Aplicacion.navegarA("Main");
        } else {
            limpiandoProgramaticamente = true;
            txtContrasena.clear();
            txtContrasenaVisible.clear();
            limpiandoProgramaticamente = false;

            mostrarError(servicioAuth.getMensajeError(resultado));
            txtContrasena.requestFocus();
            btnLogin.setDisable(false);
        }
    }

    private void mostrarError(String mensaje) {
        lblError.setText(mensaje);
        lblError.setVisible(true);
        lblError.setManaged(true);
    }

    private void ocultarError() {
        lblError.setVisible(false);
        lblError.setManaged(false);
    }
}
