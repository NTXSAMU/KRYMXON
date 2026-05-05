package com.ignis.controlador;

import com.ignis.modelo.entidades.Consulta;
import com.ignis.modelo.servicio.ServicioConsulta;
import com.ignis.vista.utilidades.GestorAlertas;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.awt.Desktop;
import java.net.URI;
import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;

public class ControladorConsulta implements Initializable {

    @FXML private TableView<Consulta>              tablaConsultas;
    @FXML private TableColumn<Consulta, String>    colId, colNombre, colEmail,
                                                    colVehiculo, colMensaje, colFecha, colEstado;
    @FXML private Label lblTotal;

    private final ServicioConsulta servicio = new ServicioConsulta();
    private final ObservableList<Consulta> datos = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId      .setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getId())));
        colNombre  .setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colEmail   .setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));
        colVehiculo.setCellValueFactory(c -> new SimpleStringProperty(
            esSolicitudVehiculo(c.getValue())
                ? "🚗 SOLICITUD ALTA"
                : c.getValue().getAsunto()));
        colVehiculo.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); setStyle(""); return; }
                setText(v);
                setStyle(v.startsWith("🚗 SOLICITUD")
                    ? "-fx-text-fill:#60a5fa;-fx-font-weight:bold;"
                    : "");
            }
        });
        colMensaje .setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMensajeCorto()));
        colFecha   .setCellValueFactory(c -> new SimpleStringProperty(
            c.getValue().getFechaConsulta() != null
                ? c.getValue().getFechaConsulta().toString().substring(0, 16) : ""));
        colEstado  .setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstadoTexto()));

        // Resaltar solicitudes de vehiculo en azul, pendientes en dorado, respondidas en gris
        tablaConsultas.setRowFactory(tv -> new TableRow<>() {
            @Override protected void updateItem(Consulta c, boolean empty) {
                super.updateItem(c, empty);
                if (empty || c == null) { setStyle(""); return; }
                if (ControladorConsulta.this.esSolicitudVehiculo(c))
                    setStyle("-fx-border-color:#60a5fa;-fx-border-width:0 0 0 4;-fx-background-color:#0d1a2e;");
                else if (c.isRespondida())
                    setStyle("-fx-opacity:0.5;");
                else
                    setStyle("-fx-border-color:#c9a84c;-fx-border-width:0 0 0 3;");
            }
        });

        // Colorear estado
        colEstado.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); setStyle(""); return; }
                setText(v);
                setStyle("Pendiente".equals(v)
                    ? "-fx-text-fill:#c9a84c;-fx-font-weight:bold;"
                    : "-fx-opacity:0.5;");
            }
        });

        tablaConsultas.setItems(datos);
        cargar();
    }

    @FXML private void refrescar() { cargar(); }

    @FXML
    private void marcarRespondida() {
        Consulta sel = tablaConsultas.getSelectionModel().getSelectedItem();
        if (sel == null) { GestorAlertas.aviso("Seleccion", "Selecciona una consulta."); return; }
        if (sel.isRespondida()) { GestorAlertas.info("Info", "Esta consulta ya esta respondida."); return; }
        try { servicio.marcarRespondida(sel.getId()); cargar(); }
        catch (SQLException e) { GestorAlertas.error("Error", e.getMessage()); }
    }

    @FXML
private void responderDialogo() {
    Consulta sel = tablaConsultas.getSelectionModel().getSelectedItem();
    if (sel == null) { GestorAlertas.aviso("Seleccion", "Selecciona una consulta."); return; }
    if (sel.isRespondida()) { GestorAlertas.info("Info", "Esta consulta ya esta respondida."); return; }
    try { servicio.marcarRespondida(sel.getId()); cargar(); }
    catch (SQLException e) { GestorAlertas.error("Error", e.getMessage()); }
}

    private void abrirEmail(Consulta consulta, String cuerpo) {
        try {
            String asunto = "Re: " + consulta.getAsunto() + " - IGNIS Concesionario Premium";
            String mailto = "mailto:" + encode(consulta.getEmail())
                          + "?subject=" + encode(asunto)
                          + "&body="    + encode(cuerpo);

            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.MAIL)) {
                Desktop.getDesktop().mail(new URI(mailto));
                try { servicio.marcarRespondida(consulta.getId()); cargar(); } catch (Exception ignored) {}
                GestorAlertas.info("Correo abierto", "Se ha abierto tu cliente de correo.\nConsulta marcada como respondida.");
            } else {
                GestorAlertas.info("Datos de respuesta",
                    "Para: " + consulta.getEmail() + "\nAsunto: " + asunto + "\n\n" + cuerpo);
            }
        } catch (Exception e) {
            GestorAlertas.error("Error", "No se pudo abrir el cliente de correo:\n" + e.getMessage());
        }
    }

    @FXML
    private void eliminar() {
        Consulta sel = tablaConsultas.getSelectionModel().getSelectedItem();
        if (sel == null) { GestorAlertas.aviso("Seleccion", "Selecciona una consulta."); return; }
        if (!GestorAlertas.confirmar("Eliminar consulta",
                "¿Eliminar la consulta de " + sel.getNombre() + "?")) return;
        try { servicio.eliminar(sel.getId()); cargar(); }
        catch (SQLException e) { GestorAlertas.error("Error", e.getMessage()); }
    }

    /** Detecta si una consulta es en realidad una solicitud de alta de vehiculo enviada por un empleado. */
    private boolean esSolicitudVehiculo(Consulta c) {
        return c != null && c.getMensaje() != null
            && c.getMensaje().startsWith("[SOLICITUD_VEHICULO]");
    }

    private void cargar() {
        try {
            List<Consulta> lista = servicio.obtenerTodas();
            datos.setAll(lista);
            long pendientes = lista.stream().filter(c -> !c.isRespondida()).count();
            if (lblTotal != null)
                lblTotal.setText(lista.size() + " consultas  |  🔔 " + pendientes + " pendientes");
        } catch (SQLException e) {
            GestorAlertas.error("Error", "No se pudieron cargar las consultas:\n" + e.getMessage());
        }
    }

    private String encode(String s) {
        try { return java.net.URLEncoder.encode(s, "UTF-8").replace("+", "%20"); }
        catch (Exception e) { return s; }
    }
}
