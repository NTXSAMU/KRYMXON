package com.ignis.controlador;

import com.ignis.modelo.servicio.*;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;

/**
 * Controlador exclusivo del panel de estadisticas (dashboard.fxml).
 * Se crea una instancia nueva cada vez que se navega al dashboard,
 * eliminando por completo el problema del panel negro al volver.
 */
public class ControladorDashboard implements Initializable {

    private static final Logger log = LoggerFactory.getLogger(ControladorDashboard.class);

    @FXML private Label lblVehiculosDisp;
    @FXML private Label lblValorInventario;
    @FXML private Label lblTotalUsuarios;
    @FXML private Label lblConsultasPend;
    @FXML private Label lblVentasTotales;
    @FXML private Label lblActualizacion;

    private final ServicioVehiculo svcVehiculo = new ServicioVehiculo();
    private final ServicioUsuario  svcUsuario  = new ServicioUsuario();
    private final ServicioConsulta svcConsulta = new ServicioConsulta();
    private final ServicioVenta    svcVenta    = new ServicioVenta();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        cargarEstadisticas();
    }

    public void cargarEstadisticas() {
        try {
            int        disp    = svcVehiculo.countDisponibles();
            BigDecimal valor   = svcVehiculo.totalInventario();
            int        activos = svcUsuario.countActivos();
            int        pend    = svcUsuario.countPendientes();
            int        consul  = svcConsulta.countPendientes();
            int        ventas  = svcVenta.countTotal();

            set(lblVehiculosDisp,  String.valueOf(disp));
            set(lblValorInventario, String.format("%,.0f €", valor));

            String txtUser = activos + " activos";
            if (pend > 0) txtUser += "  |  ⏳ " + pend + " pendientes";
            set(lblTotalUsuarios, txtUser);

            set(lblConsultasPend,  consul > 0 ? "🔔 " + consul + " sin responder" : "✓ Al dia");
            set(lblVentasTotales,  String.valueOf(ventas));

            String hora = java.time.LocalTime.now().toString().substring(0, 8);
            set(lblActualizacion, "Actualizado: " + hora);

        } catch (SQLException e) {
            log.error("Error cargando estadisticas del dashboard: {}", e.getMessage(), e);
            set(lblActualizacion, "⚠ Error al cargar estadisticas");
        }
    }

    // ── Accesos rapidos - notifica al ControladorMain mediante la escena ──────
    @FXML private void irVehiculos()  { navegar("vehiculos"); }
    @FXML private void irUsuarios()   { navegar("usuarios");  }
    @FXML private void irConsultas()  { navegar("consultas"); }
    @FXML private void irVentas()     { navegar("ventas");    }

    private void navegar(String vista) {
        // Buscar el ControladorMain en el arbol de escena y delegarle la navegacion
        javafx.scene.Node node = lblVehiculosDisp.getScene().getRoot();
        Object ctrl = node.getProperties().get("controller");
        if (ctrl instanceof ControladorMain main) {
            main.navegarDesdeHijo(vista);
        }
    }

    private void set(Label lbl, String texto) {
        if (lbl != null) lbl.setText(texto);
    }
}
