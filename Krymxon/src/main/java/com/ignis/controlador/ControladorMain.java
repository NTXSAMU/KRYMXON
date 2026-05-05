package com.ignis.controlador;

import com.ignis.modelo.enumeraciones.Rol;
import com.ignis.modelo.utilidades.GestorInactividad;
import com.ignis.modelo.utilidades.GestorSesion;
import com.ignis.vista.Aplicacion;
import com.ignis.vista.utilidades.GestorAlertas;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.BorderPane;
import javafx.util.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controlador del contenedor principal.
 *
 * Diferencias ADMIN vs EMPLEADO:
 *  - ADMIN:    ve toda la barra lateral incluyendo "Personal" (gestion de staff)
 *              y puede crear/eliminar empleados, cambiar roles
 *  - EMPLEADO: NO ve la seccion "ADMINISTRACIoN" ni el boton "Personal"
 *              Solo gestiona vehiculos, clientes, ventas y consultas
 */
public class ControladorMain implements Initializable {

    private static final Logger log = LoggerFactory.getLogger(ControladorMain.class);

    @FXML private BorderPane mainPane;
    @FXML private Label lblUsuario;
    @FXML private Label lblRol;
    @FXML private Label lblInactividad;

    @FXML private Button btnDashboard;
    @FXML private Button btnVehiculos;
    @FXML private Button btnClientes;
    @FXML private Button btnVentas;
    @FXML private Button btnConsultas;
    @FXML private Button btnPortalCliente;

    // Solo ADMIN
    @FXML private Button    btnUsuarios;
    @FXML private Separator sepAdmin;
    @FXML private Label     lblSeccionAdmin;

    private Timeline timerInactividad;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Info del usuario en sesion
        if (lblUsuario != null) lblUsuario.setText(GestorSesion.getNombreUsuario());
        if (lblRol     != null) lblRol.setText(GestorSesion.getRol().getEtiqueta());

        // ── Restricciones por rol ─────────────────────────────────────────
        boolean esAdmin = Rol.ADMIN.equals(GestorSesion.getRol());
        setVisible(btnUsuarios,     esAdmin);
        setVisible(sepAdmin,        esAdmin);
        setVisible(lblSeccionAdmin, esAdmin);

        // Registrar este controlador en el nodo raiz para que los hijos puedan encontrarlo
        Platform.runLater(() -> {
            if (mainPane.getScene() != null) {
                mainPane.getScene().getRoot().getProperties().put("controller", this);
            }
        });

        // Ticker del contador de inactividad (1 segundo)
        timerInactividad = new Timeline(
            new KeyFrame(Duration.seconds(1),
                e -> Platform.runLater(this::actualizarContadorInactividad))
        );
        timerInactividad.setCycleCount(Timeline.INDEFINITE);
        timerInactividad.play();

        cargarVista("dashboard");
        marcarBotonActivo(btnDashboard);
    }

    public void detenerTimers() {
        if (timerInactividad != null) timerInactividad.stop();
    }

    // ── Navegacion sidebar ────────────────────────────────────────────────────

    @FXML private void mostrarDashboard()     { cargarVista("dashboard");      marcarBotonActivo(btnDashboard);     }
    @FXML private void mostrarVehiculos()     { cargarVista("vehiculos");      marcarBotonActivo(btnVehiculos);     }
    @FXML private void mostrarClientes()      { cargarVista("clientes");       marcarBotonActivo(btnClientes);      }
    @FXML private void mostrarVentas()        { cargarVista("ventas");         marcarBotonActivo(btnVentas);        }
    @FXML private void mostrarConsultas()     { cargarVista("consultas");      marcarBotonActivo(btnConsultas);     }
    @FXML private void mostrarPortalCliente() { cargarVista("portal_cliente"); marcarBotonActivo(btnPortalCliente); }
    @FXML private void mostrarUsuarios()      {
        if (!Rol.ADMIN.equals(GestorSesion.getRol())) return;
        cargarVista("usuarios");
        marcarBotonActivo(btnUsuarios);
    }

    /** Llamado desde ControladorDashboard (accesos rapidos). */
    public void navegarDesdeHijo(String vista) {
        switch (vista) {
            case "vehiculos" -> mostrarVehiculos();
            case "clientes"  -> mostrarClientes();
            case "ventas"    -> mostrarVentas();
            case "consultas" -> mostrarConsultas();
            case "usuarios"  -> mostrarUsuarios();
        }
    }

    @FXML
    private void onLogout() {
        if (GestorAlertas.confirmar("Cerrar sesion", "¿Deseas cerrar la sesion actual?")) {
            detenerTimers();
            new com.ignis.modelo.servicio.ServicioAutenticacion().logout();
            Aplicacion.navegarA("Login");
        }
    }

    // ── Carga de sub-vistas ───────────────────────────────────────────────────

    private void cargarVista(String nombre) {
        try {
            String ruta = "/com/ignis/view/" + nombre + ".fxml";
            FXMLLoader loader = new FXMLLoader(getClass().getResource(ruta));
            Parent pane = loader.load();
            mainPane.setCenter(pane);
            if (mainPane.getScene() != null) {
                mainPane.getScene().getRoot().getProperties().put("controller", this);
            } else {
                mainPane.getProperties().put("controller", this);
            }
        } catch (IOException e) {
            log.error("Error cargando vista '{}': {}", nombre, e.getMessage(), e);
            GestorAlertas.error("Error de navegacion",
                "No se pudo cargar la vista '" + nombre + "':\n" + e.getMessage());
        }
    }

    // ── Contador de inactividad ───────────────────────────────────────────────

    private void actualizarContadorInactividad() {
        if (lblInactividad == null) return;
        GestorInactividad gi = GestorInactividad.getInstance();
        if (!gi.isActivo()) {
            lblInactividad.setText("⏱ Sesion activa");
            lblInactividad.setStyle("-fx-text-fill:#555550;-fx-font-size:9px;-fx-padding:4 0 0 0;");
            return;
        }
        int seg = gi.getSegundosRestantes();
        lblInactividad.setText(String.format("⏱ Cierre en %d:%02d", seg / 60, seg % 60));
        lblInactividad.setStyle(seg <= 60
            ? "-fx-text-fill:#f87171;-fx-font-size:9px;-fx-font-weight:bold;-fx-padding:4 0 0 0;"
            : "-fx-text-fill:#555550;-fx-font-size:9px;-fx-padding:4 0 0 0;");
    }

    private void marcarBotonActivo(Button activo) {
        for (Button b : new Button[]{btnDashboard, btnVehiculos, btnClientes, btnVentas, btnConsultas, btnPortalCliente, btnUsuarios}) {
            if (b != null) b.getStyleClass().remove("active");
        }
        if (activo != null) activo.getStyleClass().add("active");
    }

    private void setVisible(javafx.scene.Node node, boolean visible) {
        if (node != null) { node.setVisible(visible); node.setManaged(visible); }
    }
}
