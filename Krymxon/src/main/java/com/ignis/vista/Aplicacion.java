package com.ignis.vista;

import com.ignis.modelo.datos.GestorConexiones;
import com.ignis.modelo.servicio.ServicioAutenticacion;
import com.ignis.modelo.utilidades.GestorInactividad;
import com.ignis.modelo.utilidades.GestorSesion;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Objects;

public class Aplicacion extends Application {

    private static final Logger log = LoggerFactory.getLogger(Aplicacion.class);
    private static Stage escenarioPrincipal;

    @Override
    public void start(Stage stage) {
        Font.loadFont(getClass().getResourceAsStream("/com/ignis/fonts/FoughtKnight.ttf"), 14);
        escenarioPrincipal = stage;
        escenarioPrincipal.getIcons().add(new Image(
            Objects.requireNonNull(getClass().getResourceAsStream("/com/ignis/images/LOGO.png"))));
        if (!GestorConexiones.testConexion()) {
            mostrarErrorConexion();
            return;
        }
        stage.setTitle("KRYMXON - Panel de Administracion");
        stage.setMinWidth(960);
        stage.setMinHeight(620);
        stage.setOnCloseRequest(e -> {
            GestorInactividad.getInstance().detener();
            GestorConexiones.cerrarPool();
            log.info("Aplicacion cerrada correctamente");
        });
        navegarA("Login");
        stage.show();
    }

    public static void navegarA(String nombre) {
        try {
            String ruta = "/com/ignis/view/" + nombre.toLowerCase() + ".fxml";
            FXMLLoader loader = new FXMLLoader(Aplicacion.class.getResource(ruta));
            Scene scene = new Scene(loader.load());
            escenarioPrincipal.setScene(scene);

            if ("Login".equalsIgnoreCase(nombre)) {
                GestorInactividad.getInstance().detener();
                escenarioPrincipal.setWidth(440);
                escenarioPrincipal.setHeight(520);
                escenarioPrincipal.centerOnScreen();
            } else {
                GestorInactividad.getInstance().iniciar(scene, () -> {
                    log.warn("Sesion cerrada automaticamente por inactividad de {} min",
                             GestorInactividad.TIMEOUT_MINUTOS);
                    new ServicioAutenticacion().logout();
                    navegarA("Login");
                    mostrarAvisoInactividad();
                });
                escenarioPrincipal.setMaximized(true);
            }
            log.debug("Navegando a vista: {}", nombre);
        } catch (IOException e) {
            log.error("Error cargando vista '{}': {}", nombre, e.getMessage(), e);
        }
    }

    private static void mostrarAvisoInactividad() {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.WARNING);
        alert.setTitle("Sesion cerrada");
        alert.setHeaderText("Cierre automatico por inactividad");
        alert.setContentText(
            "La sesion se ha cerrado automaticamente por " +
            GestorInactividad.TIMEOUT_MINUTOS + " minutos de inactividad.\n\n" +
            "Vuelve a iniciar sesion para continuar.");
        alert.showAndWait();
    }

    private void mostrarErrorConexion() {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.ERROR);
        alert.setTitle("Error de conexion");
        alert.setHeaderText("No se pudo conectar a la base de datos");
        alert.setContentText(
                "Verifica que MySQL esta en ejecucion y que la base de datos ignis_gestor existe.\n" +
                "Ejecuta primero: mysql -u root -p < src/main/resources/script.sql\n\n" +
                "Comprueba los datos en db.properties.");
        alert.showAndWait();
        System.exit(1);
    }

    @Override
    public void stop() {
        GestorInactividad.getInstance().detener();
        GestorConexiones.cerrarPool();
    }

    public static void main(String[] args) { launch(args); }
}
