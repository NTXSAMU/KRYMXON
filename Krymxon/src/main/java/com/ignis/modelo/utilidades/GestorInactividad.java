package com.ignis.modelo.utilidades;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.util.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Gestor de inactividad del usuario.
 *
 * Monitoriza eventos de raton y teclado sobre la escena activa.
 * Si el usuario no interactua durante {@link #TIMEOUT_MINUTOS} minutos,
 * cierra la sesion automaticamente y navega a la pantalla de login.
 *
 * Uso:
 *   GestorInactividad.getInstance().iniciar(scene, onTimeout);
 *   GestorInactividad.getInstance().detener();
 */
public final class GestorInactividad {

    private static final Logger log = LoggerFactory.getLogger(GestorInactividad.class);

    /** Tiempo de inactividad en minutos antes del logout automatico. */
    public static final int TIMEOUT_MINUTOS = 2;

    private static final GestorInactividad INSTANCIA = new GestorInactividad();

    private Timeline timer;
    private Runnable accionTimeout;
    private Scene escenaActual;
    private boolean activo = false;

    // Tiempo restante en segundos para mostrar en la UI (opcional)
    private int segundosRestantes = TIMEOUT_MINUTOS * 60;

    private GestorInactividad() {}

    public static GestorInactividad getInstance() { return INSTANCIA; }

    /**
     * Inicia el temporizador de inactividad sobre la escena indicada.
     *
     * @param escena       Escena JavaFX sobre la que registrar los eventos
     * @param onTimeout    Accion a ejecutar cuando se agota el tiempo (en JavaFX thread)
     */
    public void iniciar(Scene escena, Runnable onTimeout) {
        detener(); // parar cualquier timer previo
        this.escenaActual  = escena;
        this.accionTimeout = onTimeout;
        this.activo        = true;
        segundosRestantes  = TIMEOUT_MINUTOS * 60;

        // Registrar listeners de actividad sobre la escena
        escena.setOnMouseMoved(  e -> resetear());
        escena.setOnMouseClicked(e -> resetear());
        escena.setOnKeyPressed(  e -> resetear());
        escena.setOnMouseDragged(e -> resetear());
        escena.setOnScroll(      e -> resetear());

        // Contador de 1 segundo que decrementa
        timer = new Timeline(new KeyFrame(Duration.seconds(1), e -> tick()));
        timer.setCycleCount(Timeline.INDEFINITE);
        timer.play();

        log.info("GestorInactividad iniciado - timeout: {} min", TIMEOUT_MINUTOS);
    }

    /** Detiene el temporizador y elimina los listeners de la escena. */
    public void detener() {
        activo = false;
        if (timer != null) {
            timer.stop();
            timer = null;
        }
        if (escenaActual != null) {
            escenaActual.setOnMouseMoved(null);
            escenaActual.setOnMouseClicked(null);
            escenaActual.setOnKeyPressed(null);
            escenaActual.setOnMouseDragged(null);
            escenaActual.setOnScroll(null);
            escenaActual = null;
        }
        log.debug("GestorInactividad detenido");
    }

    /** Reinicia el contador al detectar actividad del usuario. */
    public void resetear() {
        if (activo) segundosRestantes = TIMEOUT_MINUTOS * 60;
    }

    /** Devuelve los segundos que quedan antes del logout (para mostrar en UI). */
    public int getSegundosRestantes() { return segundosRestantes; }

    /** Devuelve si el gestor esta activo. */
    public boolean isActivo() { return activo; }

    // ── Logica interna ────────────────────────────────────────────────────────

    private void tick() {
        if (!activo) return;
        segundosRestantes--;

        // Aviso en consola a 1 minuto restante
        if (segundosRestantes == 60) {
            log.warn("GestorInactividad - 1 minuto para cierre automatico de sesion");
        }

        if (segundosRestantes <= 0) {
            log.warn("GestorInactividad - sesion cerrada por inactividad ({} min)", TIMEOUT_MINUTOS);
            detener();
            Platform.runLater(() -> {
                if (accionTimeout != null) accionTimeout.run();
            });
        }
    }
}
