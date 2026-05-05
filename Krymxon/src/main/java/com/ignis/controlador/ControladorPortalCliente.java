package com.ignis.controlador;

import com.ignis.modelo.entidades.Consulta;
import com.ignis.modelo.entidades.Vehiculo;
import com.ignis.modelo.servicio.ServicioConsulta;
import com.ignis.modelo.servicio.ServicioVehiculo;
import com.ignis.vista.utilidades.GestorAlertas;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;

import java.io.InputStream;
import java.math.BigDecimal;
import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

/**
 * Portal del Cliente - vista de simulacion de compra y envio de consultas.
 *
 * Permite:
 *  1. Explorar el catalogo de vehiculos disponibles con imagenes.
 *  2. Simular la solicitud de compra de un vehiculo (genera una Venta pendiente).
 *  3. Enviar una consulta sobre un vehiculo concreto o una consulta general.
 */
public class ControladorPortalCliente implements Initializable {

    private static final org.slf4j.Logger log =
        org.slf4j.LoggerFactory.getLogger(ControladorPortalCliente.class);

    // Tabla catalogo
    @FXML private TableView<Vehiculo>               tablaVehiculos;
    @FXML private TableColumn<Vehiculo, String>     colMarca, colModelo, colColor, colCombustible, colDisponibilidad;
    @FXML private TableColumn<Vehiculo, Integer>    colAnio, colPotencia;
    @FXML private TableColumn<Vehiculo, BigDecimal> colPrecio;

    // Controles de busqueda
    @FXML private TextField buscarField;
    @FXML private CheckBox  chkSoloDisponibles;
    @FXML private Label     lblInfo;

    // Panel de detalle
    @FXML private ImageView imgVehiculo;
    @FXML private Label     lblSinImagen;
    @FXML private Label     lblNombre;
    @FXML private Label     lblPrecio;
    @FXML private Label     lblComb;
    @FXML private Label     lblCv;
    @FXML private Label     lblAcel;
    @FXML private Label     lblKm;
    @FXML private Label     lblDescripcion;

    // Botones de accion
    @FXML private Button btnComprar;
    @FXML private Button btnConsultar;

    private final ServicioVehiculo  servicioVehiculo  = new ServicioVehiculo();
    private final ServicioConsulta  servicioConsulta  = new ServicioConsulta();
    private final ObservableList<Vehiculo> datos       = FXCollections.observableArrayList();
    private Vehiculo vehiculoSeleccionado;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurarColumnas();
        tablaVehiculos.setItems(datos);

        tablaVehiculos.getSelectionModel().selectedItemProperty()
            .addListener((obs, anterior, sel) -> {
                vehiculoSeleccionado = sel;
                actualizarDetalle(sel);
                boolean haySeleccion = sel != null && sel.estaDisponible();
                btnComprar.setDisable(!haySeleccion);
                btnConsultar.setDisable(sel == null);
            });

        cargar();
    }

    // ── Columnas ─────────────────────────────────────────────────────────────

    private void configurarColumnas() {
        colMarca.setCellValueFactory(c ->
            new SimpleStringProperty(nvl(c.getValue().getMarca())));
        colModelo.setCellValueFactory(c ->
            new SimpleStringProperty(nvl(c.getValue().getModelo())));
        colAnio.setCellValueFactory(c ->
            new SimpleIntegerProperty(c.getValue().getAnio()).asObject());
        colColor.setCellValueFactory(c ->
            new SimpleStringProperty(nvl(c.getValue().getColor())));
        colCombustible.setCellValueFactory(c ->
            new SimpleStringProperty(c.getValue().getTipoCombustible() != null
                ? c.getValue().getTipoCombustible().getEtiqueta() : "-"));
        colPotencia.setCellValueFactory(c ->
            new SimpleIntegerProperty(c.getValue().getPotenciaCv()).asObject());

        colPrecio.setCellValueFactory(c ->
            new SimpleObjectProperty<>(c.getValue().getPrecio()));
        colPrecio.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(BigDecimal p, boolean empty) {
                super.updateItem(p, empty);
                if (empty || p == null) { setText(null); setStyle(""); return; }
                setText(String.format("%,.0f €", p));
                setStyle("-fx-text-fill:#c9a84c;-fx-font-weight:bold;");
            }
        });

        colDisponibilidad.setCellValueFactory(c ->
            new SimpleStringProperty(c.getValue().getDisponibilidad() != null
                ? c.getValue().getDisponibilidad().getEtiqueta() : "-"));
        colDisponibilidad.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); setStyle(""); return; }
                setText(v);
                setStyle(switch (v) {
                    case "Disponible" -> "-fx-text-fill:#c9a84c;-fx-font-weight:bold;";
                    case "Reservado"  -> "-fx-text-fill:#facc15;";
                    case "Vendido"    -> "-fx-text-fill:#f87171;";
                    default -> "";
                });
            }
        });
    }

    // ── Carga de datos ────────────────────────────────────────────────────────

    private void cargar() {
        try {
            String termino = buscarField != null ? buscarField.getText().trim() : "";
            List<Vehiculo> lista = servicioVehiculo.buscar(termino);

            if (chkSoloDisponibles != null && chkSoloDisponibles.isSelected()) {
                lista = lista.stream().filter(Vehiculo::estaDisponible).collect(Collectors.toList());
            }

            datos.setAll(lista);
            long disp = datos.stream().filter(Vehiculo::estaDisponible).count();
            if (lblInfo != null)
                lblInfo.setText(datos.size() + " vehiculos  |  🟡 " + disp + " disponibles");
        } catch (SQLException e) {
            log.error("Error cargando catalogo portal cliente: {}", e.getMessage(), e);
            GestorAlertas.error("Error al cargar catalogo", e.getMessage());
        }
    }

    @FXML private void buscar()    { cargar(); }
    @FXML private void refrescar() { if (buscarField != null) buscarField.clear(); cargar(); }

    // ── Detalle del vehiculo ──────────────────────────────────────────────────

    private void actualizarDetalle(Vehiculo v) {
        if (v == null) {
            limpiarDetalle();
            return;
        }
        lblNombre.setText(v.getResumen());
        lblPrecio.setText(v.getPrecioFormateado());
        lblComb.setText(v.getTipoCombustible() != null ? v.getTipoCombustible().getEtiqueta() : "-");
        lblCv.setText(v.getPotenciaCv() > 0 ? v.getPotenciaCv() + " CV" : "-");
        lblAcel.setText(v.getAceleracion() > 0 ? v.getAceleracion() + " s" : "-");
        lblKm.setText(v.getKilometrosFormateados());
        lblDescripcion.setText(v.getDescripcion() != null && !v.getDescripcion().isBlank()
            ? v.getDescripcion() : "Sin descripcion disponible.");
        cargarImagen(v.getImagenUrl());
    }

    private void limpiarDetalle() {
        lblNombre.setText("-");
        lblPrecio.setText("-");
        lblComb.setText("-");
        lblCv.setText("-");
        lblAcel.setText("-");
        lblKm.setText("-");
        lblDescripcion.setText("Selecciona un vehiculo del catalogo.");
        if (imgVehiculo != null) { imgVehiculo.setImage(null); imgVehiculo.setVisible(false); imgVehiculo.setManaged(false); }
        if (lblSinImagen != null) { lblSinImagen.setVisible(true); lblSinImagen.setManaged(true); }
    }

    private void cargarImagen(String imagenUrl) {
        if (imgVehiculo == null) return;
        boolean cargada = false;
        if (imagenUrl != null && !imagenUrl.isBlank()) {
            String ruta = "/com/ignis/images/" + imagenUrl;
            try (InputStream is = getClass().getResourceAsStream(ruta)) {
                if (is != null) { imgVehiculo.setImage(new Image(is)); cargada = true; }
            } catch (Exception e) {
                log.debug("Imagen no encontrada: {}", ruta);
            }
        }
        imgVehiculo.setVisible(cargada);
        imgVehiculo.setManaged(cargada);
        if (lblSinImagen != null) { lblSinImagen.setVisible(!cargada); lblSinImagen.setManaged(!cargada); }
    }

    // ── Acciones del cliente ──────────────────────────────────────────────────

    /**
     * Simula la solicitud de compra: muestra un dialogo con los datos del
     * vehiculo, los datos del comprador y la forma de pago. Genera una
     * Consulta en la BD con el tipo "Solicitud de compra".
     */
    @FXML
    private void solicitarCompra() {
        if (vehiculoSeleccionado == null) return;

        Dialog<Boolean> dlg = new Dialog<>();
        dlg.setTitle("💰 Solicitar compra");
        dlg.setHeaderText(vehiculoSeleccionado.getResumen()
            + " - " + vehiculoSeleccionado.getPrecioFormateado());

        GridPane g = new GridPane();
        g.setHgap(12); g.setVgap(10); g.setPadding(new Insets(20));

        TextField fNombre  = campo(g, "Nombre completo *", 0, "");
        TextField fEmail   = campo(g, "Email *",           1, "");
        TextField fTel     = campo(g, "Telefono",          2, "");

        ComboBox<String> cbPago = new ComboBox<>(
            FXCollections.observableArrayList("Contado", "Financiacion", "Transferencia"));
        cbPago.setValue("Contado");
        cbPago.setPrefWidth(240);
        g.add(new Label("Forma de pago:"), 0, 3); g.add(cbPago, 1, 3);

        TextArea taNotas = new TextArea();
        taNotas.setPrefWidth(240); taNotas.setPrefRowCount(3);
        taNotas.setPromptText("Observaciones, preguntas adicionales…");
        g.add(new Label("Notas:"), 0, 4); g.add(taNotas, 1, 4);

        // Resumen del vehiculo
        Label lblResumen = new Label(
            "Vehiculo: " + vehiculoSeleccionado.getResumen() + "\n" +
            "Precio:   " + vehiculoSeleccionado.getPrecioFormateado() + "\n" +
            "Estado:   " + nvl(vehiculoSeleccionado.getEstado()));
        lblResumen.setStyle("-fx-text-fill:#c9a84c;-fx-font-size:11px;-fx-padding:0 0 8 0;");
        g.add(lblResumen, 0, 5, 2, 1);

        // Estilo de etiquetas
        g.getChildren().stream()
            .filter(n -> n instanceof Label && GridPane.getColumnIndex(n) == 0)
            .forEach(n -> ((Label) n).setStyle("-fx-text-fill:#888880;-fx-font-size:12px;"));

        dlg.getDialogPane().setContent(g);
        ButtonType btnEnviar = new ButtonType("💰 Confirmar solicitud", ButtonBar.ButtonData.OK_DONE);
        dlg.getDialogPane().getButtonTypes().addAll(btnEnviar, ButtonType.CANCEL);

        dlg.setResultConverter(btn -> {
            if (btn.getButtonData() != ButtonBar.ButtonData.OK_DONE) return null;
            if (fNombre.getText().isBlank() || fEmail.getText().isBlank()) {
                GestorAlertas.error("Campos requeridos", "Nombre y email son obligatorios.");
                return null;
            }
            return true;
        });

        dlg.showAndWait().ifPresent(ok -> {
            // Registrar la solicitud como una consulta especial en la BD
            try {
                Consulta c = new Consulta();
                c.setIdVehiculo(vehiculoSeleccionado.getId());
                c.setNombre(fNombre.getText().trim());
                c.setEmail(fEmail.getText().trim().toLowerCase());
                c.setTelefono(fTel.getText().trim());
                c.setMensaje(
                    "[SOLICITUD DE COMPRA]\n" +
                    "Vehiculo: " + vehiculoSeleccionado.getResumen() + "\n" +
                    "Precio: " + vehiculoSeleccionado.getPrecioFormateado() + "\n" +
                    "Forma de pago preferida: " + cbPago.getValue() + "\n\n" +
                    (taNotas.getText().isBlank() ? "" : "Notas del cliente:\n" + taNotas.getText()));
                servicioConsulta.insertar(c);

                GestorAlertas.info("✅ Solicitud enviada",
                    "Tu solicitud de compra ha sido registrada.\n\n" +
                    "Un asesor de IGNIS Concesionario se pondra en\n" +
                    "contacto contigo en menos de 24 horas.\n\n" +
                    "Vehiculo: " + vehiculoSeleccionado.getResumen() + "\n" +
                    "Email de contacto: " + fEmail.getText().trim());
            } catch (SQLException e) {
                log.error("Error registrando solicitud de compra: {}", e.getMessage(), e);
                GestorAlertas.error("Error", "No se pudo registrar la solicitud:\n" + e.getMessage());
            }
        });
    }

    /**
     * Permite al cliente enviar una consulta sobre el vehiculo seleccionado.
     */
    @FXML
    private void enviarConsulta() {
        if (vehiculoSeleccionado == null) return;
        abrirDialogoConsulta(vehiculoSeleccionado);
    }

    /**
     * Consulta general al equipo sin vehiculo concreto.
     */
    @FXML
    private void consultaGeneral() {
        abrirDialogoConsulta(null);
    }

    private void abrirDialogoConsulta(Vehiculo vehiculo) {
        Dialog<Boolean> dlg = new Dialog<>();
        dlg.setTitle("✉️ Enviar consulta");
        dlg.setHeaderText(vehiculo != null
            ? "Consulta sobre: " + vehiculo.getResumen()
            : "Consulta general a IGNIS Concesionario");

        GridPane g = new GridPane();
        g.setHgap(12); g.setVgap(10); g.setPadding(new Insets(20));

        TextField fNombre = campo(g, "Nombre completo *", 0, "");
        TextField fEmail  = campo(g, "Email *",           1, "");
        TextField fTel    = campo(g, "Telefono",          2, "");

        TextArea taMensaje = new TextArea();
        taMensaje.setPrefWidth(340); taMensaje.setPrefRowCount(5);
        taMensaje.setPromptText("Escribe tu consulta aqui…");
        g.add(new Label("Mensaje *:"), 0, 3); g.add(taMensaje, 1, 3);

        if (vehiculo != null) {
            Label lblRef = new Label("Referencia: " + vehiculo.getResumen()
                + " - " + vehiculo.getPrecioFormateado());
            lblRef.setStyle("-fx-text-fill:#555550;-fx-font-size:11px;");
            g.add(lblRef, 0, 4, 2, 1);
        }

        g.getChildren().stream()
            .filter(n -> n instanceof Label && GridPane.getColumnIndex(n) == 0)
            .forEach(n -> ((Label) n).setStyle("-fx-text-fill:#888880;-fx-font-size:12px;"));

        dlg.getDialogPane().setContent(g);
        ButtonType btnEnviar = new ButtonType("✉️ Enviar consulta", ButtonBar.ButtonData.OK_DONE);
        dlg.getDialogPane().getButtonTypes().addAll(btnEnviar, ButtonType.CANCEL);

        dlg.setResultConverter(btn -> {
            if (btn.getButtonData() != ButtonBar.ButtonData.OK_DONE) return null;
            if (fNombre.getText().isBlank() || fEmail.getText().isBlank()
                    || taMensaje.getText().isBlank()) {
                GestorAlertas.error("Campos requeridos", "Nombre, email y mensaje son obligatorios.");
                return null;
            }
            return true;
        });

        dlg.showAndWait().ifPresent(ok -> {
            try {
                Consulta c = new Consulta();
                if (vehiculo != null) c.setIdVehiculo(vehiculo.getId());
                c.setNombre(fNombre.getText().trim());
                c.setEmail(fEmail.getText().trim().toLowerCase());
                c.setTelefono(fTel.getText().trim());
                c.setMensaje(taMensaje.getText().trim());
                servicioConsulta.insertar(c);

                GestorAlertas.info("✅ Consulta enviada",
                    "Tu consulta ha sido registrada y sera respondida\n" +
                    "por nuestro equipo a la mayor brevedad.\n\n" +
                    "Email de respuesta: " + fEmail.getText().trim());
            } catch (Exception e) {
                log.error("Error registrando consulta: {}", e.getMessage(), e);
                GestorAlertas.error("Error", "No se pudo registrar la consulta:\n" + e.getMessage());
            }
        });
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private TextField campo(GridPane g, String lbl, int row, String val) {
        TextField tf = new TextField(val != null ? val : "");
        tf.setPrefWidth(240);
        tf.setPromptText(lbl.replace("*", "").trim() + "…");
        g.add(new Label(lbl + ":"), 0, row);
        g.add(tf, 1, row);
        return tf;
    }

    private String nvl(String s) { return s != null ? s : ""; }
}
