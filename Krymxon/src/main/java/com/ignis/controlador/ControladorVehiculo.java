package com.ignis.controlador;

import com.ignis.modelo.entidades.Consulta;
import com.ignis.modelo.entidades.Usuario;
import com.ignis.modelo.entidades.Vehiculo;
import com.ignis.modelo.entidades.Venta;
import com.ignis.modelo.enumeraciones.Disponibilidad;
import com.ignis.modelo.enumeraciones.FormaPago;
import com.ignis.modelo.enumeraciones.Rol;
import com.ignis.modelo.enumeraciones.TipoCombustible;
import com.ignis.modelo.servicio.ServicioConsulta;
import com.ignis.modelo.servicio.ServicioUsuario;
import com.ignis.modelo.servicio.ServicioVehiculo;
import com.ignis.modelo.servicio.ServicioVenta;
import com.ignis.modelo.utilidades.GestorSesion;
import com.ignis.vista.utilidades.GestorAlertas;
import javafx.beans.property.SimpleBooleanProperty;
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
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;

public class ControladorVehiculo implements Initializable {

    @FXML private TableView<Vehiculo>                tablaVehiculos;
    @FXML private TableColumn<Vehiculo, String>      colMatricula;
    @FXML private TableColumn<Vehiculo, String>      colMarca;
    @FXML private TableColumn<Vehiculo, String>      colModelo;
    @FXML private TableColumn<Vehiculo, Integer>     colAnio;
    @FXML private TableColumn<Vehiculo, String>      colColor;
    @FXML private TableColumn<Vehiculo, String>      colKm;
    @FXML private TableColumn<Vehiculo, BigDecimal>  colPrecio;
    @FXML private TableColumn<Vehiculo, String>      colEstado;
    @FXML private TableColumn<Vehiculo, String>      colDisponibilidad;
    @FXML private TableColumn<Vehiculo, Boolean>     colDestacado;
    @FXML private TextField buscarField;
    @FXML private Label     lblTotal;
    @FXML private Label     lblInfo;
    @FXML private Button    btnNuevo;
    @FXML private Button    btnEliminar;
    @FXML private Button    btnSolicitar;

    // Panel de detalle / imagen
    @FXML private ImageView imgVehiculo;
    @FXML private Label     lblSinImagen;
    @FXML private Label     lblDetalleNombre;
    @FXML private Label     lblDetallePrecio;
    @FXML private Label     lblComb;
    @FXML private Label     lblCv;
    @FXML private Label     lblAcel;
    @FXML private Label     lblKm;
    @FXML private Label     lblEstado;
    @FXML private Label     lblDisp;
    @FXML private Label     lblDesc;
    @FXML private VBox      panelDetalle;

    private final ServicioVehiculo  servicio         = new ServicioVehiculo();
    private final ServicioVenta     servicioVenta    = new ServicioVenta();
    private final ServicioUsuario   servicioUsuario  = new ServicioUsuario();
    private final ServicioConsulta  servicioConsulta = new ServicioConsulta();
    private final ObservableList<Vehiculo> datos = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurarColumnas();
        tablaVehiculos.setItems(datos);

        // ── Restricciones por rol ─────────────────────────────────────────────
        boolean esEmpleado = Rol.EMPLEADO.equals(GestorSesion.getRol());
        if (btnNuevo    != null) { btnNuevo.setVisible(!esEmpleado);    btnNuevo.setManaged(!esEmpleado);    }
        if (btnEliminar != null) { btnEliminar.setVisible(!esEmpleado); btnEliminar.setManaged(!esEmpleado); }
        if (btnSolicitar != null) { btnSolicitar.setVisible(esEmpleado); btnSolicitar.setManaged(esEmpleado); }

        // Mostrar detalles en la barra inferior y en el panel lateral al seleccionar
        tablaVehiculos.getSelectionModel().selectedItemProperty()
            .addListener((obs, anterior, seleccionado) -> {
                if (seleccionado != null) {
                    String comb = seleccionado.getTipoCombustible() != null
                        ? seleccionado.getTipoCombustible().getEtiqueta() : "-";
                    if (lblInfo != null)
                        lblInfo.setText(
                            seleccionado.getMarca() + " " + seleccionado.getModelo()
                            + " " + seleccionado.getAnio()
                            + "  |  " + comb
                            + "  |  " + seleccionado.getPotenciaCv() + " CV"
                            + "  |  " + seleccionado.getPrecioFormateado()
                            + "  |  " + (seleccionado.getDisponibilidad() != null
                                ? seleccionado.getDisponibilidad().getEtiqueta() : "-"));
                    actualizarPanelDetalle(seleccionado);
                }
            });

        cargar();
    }

    // ── Configuracion de columnas con lambdas (sin PropertyValueFactory) ──────

    private void configurarColumnas() {

        // Columnas de texto simple
        colMatricula.setCellValueFactory(c ->
            new SimpleStringProperty(c.getValue().getMatricula() != null ? c.getValue().getMatricula() : ""));
        colMarca.setCellValueFactory(c ->
            new SimpleStringProperty(c.getValue().getMarca() != null ? c.getValue().getMarca() : ""));
        colModelo.setCellValueFactory(c ->
            new SimpleStringProperty(c.getValue().getModelo() != null ? c.getValue().getModelo() : ""));
        colColor.setCellValueFactory(c ->
            new SimpleStringProperty(c.getValue().getColor() != null ? c.getValue().getColor() : ""));
        colEstado.setCellValueFactory(c ->
            new SimpleStringProperty(c.getValue().getEstado() != null ? c.getValue().getEstado() : ""));

        // Ano (int → Integer)
        colAnio.setCellValueFactory(c ->
            new SimpleIntegerProperty(c.getValue().getAnio()).asObject());

        // Kilometros formateados
        colKm.setCellValueFactory(c ->
            new SimpleStringProperty(c.getValue().getKilometrosFormateados()));

        // Precio con formato dorado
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

        // Disponibilidad con color segun estado
        colDisponibilidad.setCellValueFactory(c ->
            new SimpleStringProperty(c.getValue().getDisponibilidad() != null
                ? c.getValue().getDisponibilidad().getEtiqueta() : ""));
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

        // Destacado - boolean con lambda explicita (evita isDestacado() vs getDestacado())
        colDestacado.setCellValueFactory(c ->
            new SimpleBooleanProperty(c.getValue().isDestacado()).asObject());
        colDestacado.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Boolean v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : Boolean.TRUE.equals(v) ? "⭐" : "");
                setStyle("");
            }
        });
    }

    // ── Panel de detalle con imagen ───────────────────────────────────────────

    private void actualizarPanelDetalle(Vehiculo v) {
        if (v == null) return;

        // Nombre y precio
        if (lblDetalleNombre != null) lblDetalleNombre.setText(v.getResumen());
        if (lblDetallePrecio != null) lblDetallePrecio.setText(v.getPrecioFormateado());

        // Ficha tecnica
        if (lblComb   != null) lblComb.setText(v.getTipoCombustible() != null ? v.getTipoCombustible().getEtiqueta() : "-");
        if (lblCv     != null) lblCv.setText(v.getPotenciaCv() > 0 ? v.getPotenciaCv() + " CV" : "-");
        if (lblAcel   != null) lblAcel.setText(v.getAceleracion() > 0 ? v.getAceleracion() + " s" : "-");
        if (lblKm     != null) lblKm.setText(v.getKilometrosFormateados());
        if (lblEstado != null) lblEstado.setText(v.getEstado() != null ? v.getEstado() : "-");
        if (lblDisp   != null) {
            String disp = v.getDisponibilidad() != null ? v.getDisponibilidad().getEtiqueta() : "-";
            lblDisp.setText(disp);
            String color = switch (disp) {
                case "Disponible" -> "#c9a84c";
                case "Reservado"  -> "#facc15";
                case "Vendido"    -> "#f87171";
                default           -> "#c8c4b8";
            };
            if (lblDisp != null) lblDisp.setStyle("-fx-text-fill:" + color + ";-fx-font-weight:bold;-fx-font-size:11px;");
        }

        // Descripcion
        if (lblDesc != null)
            lblDesc.setText(v.getDescripcion() != null && !v.getDescripcion().isBlank()
                ? v.getDescripcion() : "Sin descripcion.");

        // Cargar imagen desde classpath o mostrar placeholder
        cargarImagen(v.getImagenUrl());
    }

    private void cargarImagen(String imagenUrl) {
        if (imgVehiculo == null) return;

        boolean cargada = false;

        if (imagenUrl != null && !imagenUrl.isBlank()) {
            // Intentar cargar desde /com/ignis/images/<nombre>
            String ruta = "/com/ignis/images/" + imagenUrl;
            try (InputStream is = getClass().getResourceAsStream(ruta)) {
                if (is != null) {
                    imgVehiculo.setImage(new Image(is));
                    cargada = true;
                }
            } catch (Exception e) {
                log.debug("Imagen no encontrada en classpath: {}", ruta);
            }
        }

        imgVehiculo.setVisible(cargada);
        imgVehiculo.setManaged(cargada);
        if (lblSinImagen != null) {
            lblSinImagen.setVisible(!cargada);
            lblSinImagen.setManaged(!cargada);
        }
    }

    // ── CRUD ──────────────────────────────────────────────────────────────────

    private void cargar() {
        try {
            String t = buscarField != null ? buscarField.getText().trim() : "";
            datos.setAll(servicio.buscar(t));
            long disp = datos.stream().filter(Vehiculo::estaDisponible).count();
            if (lblTotal != null)
                lblTotal.setText(datos.size() + " vehiculos  |  " + disp + " disponibles");
        } catch (SQLException e) {
            log.error("Error cargando vehiculos: {}", e.getMessage(), e);
            GestorAlertas.error("Error al cargar vehiculos",
                "No se pudieron obtener los datos:\n" + e.getMessage());
        }
    }

    private static final org.slf4j.Logger log =
        org.slf4j.LoggerFactory.getLogger(ControladorVehiculo.class);

    @FXML private void buscarVehiculos() { cargar(); }
    @FXML private void refrescar()       { if (buscarField != null) buscarField.clear(); cargar(); }
    @FXML private void nuevoVehiculo()   { mostrarFormulario(null); }

    @FXML
    private void editarVehiculo() {
        Vehiculo sel = tablaVehiculos.getSelectionModel().getSelectedItem();
        if (sel == null) { GestorAlertas.aviso("Sin seleccion", "Selecciona un vehiculo para editar."); return; }
        mostrarFormulario(sel);
    }

    @FXML
    private void eliminarVehiculo() {
        Vehiculo sel = tablaVehiculos.getSelectionModel().getSelectedItem();
        if (sel == null) { GestorAlertas.aviso("Sin seleccion", "Selecciona un vehiculo para eliminar."); return; }
        if (!GestorAlertas.confirmar("Eliminar vehiculo",
                "¿Eliminar " + sel.getResumen() + "?\nEsta accion no se puede deshacer.")) return;
        try { servicio.eliminar(sel.getId()); cargar(); }
        catch (SQLException e) { GestorAlertas.error("Error al eliminar", e.getMessage()); }
    }

    @FXML
    private void toggleDestacado() {
        Vehiculo sel = tablaVehiculos.getSelectionModel().getSelectedItem();
        if (sel == null) { GestorAlertas.aviso("Sin seleccion", "Selecciona un vehiculo."); return; }
        try { servicio.toggleDestacado(sel); cargar(); }
        catch (SQLException e) { GestorAlertas.error("Error", e.getMessage()); }
    }

    @FXML
    private void venderVehiculo() {
        Vehiculo sel = tablaVehiculos.getSelectionModel().getSelectedItem();
        if (sel == null) {
            GestorAlertas.aviso("Sin seleccion", "Selecciona un vehiculo para vender.");
            return;
        }
        if (!sel.estaDisponible()) {
            GestorAlertas.aviso("No disponible",
                "Este vehiculo esta marcado como '" +
                (sel.getDisponibilidad() != null ? sel.getDisponibilidad().getEtiqueta() : "no disponible") +
                "' y no puede venderse.");
            return;
        }

        // ── Cargar clientes activos ───────────────────────────────────────────
        List<Usuario> clientes;
        try {
            clientes = servicioUsuario.obtenerClientes();
        } catch (SQLException e) {
            GestorAlertas.error("Error", "No se pudieron cargar los clientes:\n" + e.getMessage());
            return;
        }
        if (clientes.isEmpty()) {
            GestorAlertas.aviso("Sin clientes",
                "No hay clientes registrados en el sistema.\n" +
                "Anade un usuario con rol 'Cliente' primero.");
            return;
        }

        // ── Dialogo de venta ─────────────────────────────────────────────────
        Dialog<Venta> dlg = new Dialog<>();
        dlg.setTitle("💰 Registrar venta");
        dlg.setHeaderText(sel.getMarca() + " " + sel.getModelo() + " " + sel.getAnio()
                          + " - " + sel.getPrecioFormateado());

        GridPane g = new GridPane();
        g.setHgap(14); g.setVgap(12); g.setPadding(new Insets(24));

        // Cliente
        ComboBox<Usuario> cbCliente = new ComboBox<>(
            FXCollections.observableArrayList(clientes));
        cbCliente.setPrefWidth(280);
        cbCliente.setPromptText("Selecciona un cliente…");
        cbCliente.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(Usuario u, boolean empty) {
                super.updateItem(u, empty);
                setText(empty || u == null ? null : u.getNombreCompleto() + " - " + u.getEmail());
            }
        });
        cbCliente.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(Usuario u, boolean empty) {
                super.updateItem(u, empty);
                setText(empty || u == null ? null : u.getNombreCompleto());
            }
        });

        // Precio final
        TextField fPrecio = new TextField(
            sel.getPrecio() != null ? sel.getPrecio().toPlainString() : "");
        fPrecio.setPrefWidth(280);
        fPrecio.setPromptText("Precio en euros…");

        // Forma de pago
        ComboBox<String> cbPago = new ComboBox<>(FXCollections.observableArrayList(
            "Contado", "Financiacion", "Transferencia"));
        cbPago.setValue("Contado");
        cbPago.setPrefWidth(280);

        // Notas / observaciones
        TextField fNota = new TextField();
        fNota.setPrefWidth(280);
        fNota.setPromptText("Opcional…");

        g.add(new Label("Vehiculo:"),     0, 0);
        g.add(new Label(sel.getResumen() + " · " + sel.getPrecioFormateado()), 1, 0);
        g.add(new Label("Cliente *:"),    0, 1); g.add(cbCliente, 1, 1);
        g.add(new Label("Precio final *:"),0, 2); g.add(fPrecio,  1, 2);
        g.add(new Label("Forma de pago:"),0, 3); g.add(cbPago,   1, 3);
        g.add(new Label("Notas:"),        0, 4); g.add(fNota,    1, 4);

        // Estilo de etiquetas
        g.getChildren().stream()
            .filter(n -> n instanceof Label && GridPane.getColumnIndex(n) == 0)
            .forEach(n -> ((Label) n).setStyle("-fx-text-fill:#888880;-fx-font-size:12px;"));

        dlg.getDialogPane().setContent(g);
        ButtonType btnVender = new ButtonType("💰 Confirmar venta", ButtonBar.ButtonData.OK_DONE);
        dlg.getDialogPane().getButtonTypes().addAll(btnVender, ButtonType.CANCEL);

        dlg.setResultConverter(btn -> {
            if (btn.getButtonData() != ButtonBar.ButtonData.OK_DONE) return null;

            if (cbCliente.getValue() == null) {
                GestorAlertas.error("Campo requerido", "Selecciona un cliente.");
                return null;
            }
            if (fPrecio.getText().isBlank()) {
                GestorAlertas.error("Campo requerido", "Introduce el precio final.");
                return null;
            }

            try {
                Venta v = new Venta();
                v.setIdVehiculo(sel.getId());
                v.setIdCliente(cbCliente.getValue().getId());
                v.setIdEmpleado(GestorSesion.getUsuario() != null
                    ? GestorSesion.getUsuario().getId() : 0);
                v.setPrecioFinal(new java.math.BigDecimal(fPrecio.getText().trim()));
                v.setFormaPago(FormaPago.fromString(cbPago.getValue()));
                v.setEstado("Confirmada");
                return v;
            } catch (NumberFormatException e) {
                GestorAlertas.error("Precio invalido", "Introduce un numero valido en el precio.");
                return null;
            }
        });

        dlg.showAndWait().ifPresent(venta -> {
            try {
                servicioVenta.registrar(venta);
                GestorAlertas.info("✅ Venta registrada",
                    sel.getResumen() + " vendido a "
                    + cbCliente.getValue().getNombreCompleto()
                    + " por " + venta.getPrecioFormateado() + ".");
                cargar();
            } catch (Exception e) {
                GestorAlertas.error("Error al registrar la venta", e.getMessage());
            }
        });
    }

    // ── Solicitud de nuevo vehiculo (solo Empleado) ───────────────────────────

    @FXML
    private void solicitarVehiculo() {
        Dialog<Boolean> dlg = new Dialog<>();
        dlg.setTitle("📋 Solicitar nuevo vehiculo");
        dlg.setHeaderText("Rellena los datos del vehiculo que deseas anadir al catalogo.\nUn administrador revisara y aprobara la solicitud.");

        GridPane g = new GridPane();
        g.setHgap(12); g.setVgap(10); g.setPadding(new Insets(20));

        TextField fMar  = campo(g, "Marca *",       0, "");
        TextField fMod  = campo(g, "Modelo *",      1, "");
        TextField fAnio = campo(g, "Ano *",         2, "");
        TextField fCol  = campo(g, "Color",         3, "");
        TextField fPre  = campo(g, "Precio € *",    4, "");
        TextField fKm   = campo(g, "Kilometros",    5, "0");
        TextField fCv   = campo(g, "Potencia CV",   6, "");

        ComboBox<String> cbComb = combo("Gasolina", "Diesel", "Hibrido", "Electrico");
        ComboBox<String> cbEst  = combo("Nuevo", "Seminuevo", "Ocasion");
        cbComb.setValue("Gasolina");
        cbEst.setValue("Nuevo");
        g.add(new Label("Combustible:"), 0, 7); g.add(cbComb, 1, 7);
        g.add(new Label("Estado:"),      0, 8); g.add(cbEst,  1, 8);

        TextArea taNotas = new TextArea();
        taNotas.setPrefWidth(240); taNotas.setPrefRowCount(3);
        taNotas.setPromptText("Informacion adicional, procedencia, equipamiento…");
        g.add(new Label("Notas:"), 0, 9); g.add(taNotas, 1, 9);

        g.getChildren().stream()
            .filter(n -> n instanceof Label && GridPane.getColumnIndex(n) == 0)
            .forEach(n -> ((Label) n).setStyle("-fx-text-fill:#888880;-fx-font-size:12px;"));

        dlg.getDialogPane().setContent(g);
        ButtonType btnEnviar = new ButtonType("📨 Enviar solicitud", ButtonBar.ButtonData.OK_DONE);
        dlg.getDialogPane().getButtonTypes().addAll(btnEnviar, ButtonType.CANCEL);

        dlg.setResultConverter(btn -> {
            if (btn.getButtonData() != ButtonBar.ButtonData.OK_DONE) return null;
            if (fMar.getText().isBlank() || fMod.getText().isBlank()
                    || fAnio.getText().isBlank() || fPre.getText().isBlank()) {
                GestorAlertas.error("Campos requeridos", "Marca, modelo, ano y precio son obligatorios.");
                return null;
            }
            return true;
        });

        dlg.showAndWait().ifPresent(ok -> {
            try {
                String empleadoNombre = GestorSesion.getUsuario() != null
                    ? GestorSesion.getUsuario().getNombreCompleto() : "Empleado";

                Consulta solicitud = new Consulta();
                solicitud.setNombre(empleadoNombre);
                solicitud.setEmail(GestorSesion.getUsuario() != null
                    ? GestorSesion.getUsuario().getEmail() : "");
                solicitud.setMensaje(
                    "[SOLICITUD_VEHICULO]\n" +
                    "Solicitado por: " + empleadoNombre + "\n" +
                    "─────────────────────────\n" +
                    "Marca:       " + fMar.getText().trim()  + "\n" +
                    "Modelo:      " + fMod.getText().trim()  + "\n" +
                    "Ano:         " + fAnio.getText().trim() + "\n" +
                    "Color:       " + fCol.getText().trim()  + "\n" +
                    "Precio:      " + fPre.getText().trim()  + " €\n" +
                    "Kilometros:  " + fKm.getText().trim()   + "\n" +
                    "Potencia:    " + fCv.getText().trim()   + " CV\n" +
                    "Combustible: " + cbComb.getValue()      + "\n" +
                    "Estado:      " + cbEst.getValue()       + "\n" +
                    (taNotas.getText().isBlank() ? "" : "\nNotas:\n" + taNotas.getText().trim()));

                servicioConsulta.insertar(solicitud);

                GestorAlertas.info("✅ Solicitud enviada",
                    "La solicitud para anadir el vehiculo\n" +
                    fMar.getText().trim() + " " + fMod.getText().trim() + " (" + fAnio.getText().trim() + ")\n\n" +
                    "ha sido enviada al administrador.\nRecibiras confirmacion cuando sea aprobada.");
            } catch (Exception e) {
                GestorAlertas.error("Error", "No se pudo enviar la solicitud:\n" + e.getMessage());
            }
        });
    }

    // ── Formulario de alta / edicion ──────────────────────────────────────────

    private void mostrarFormulario(Vehiculo v) {
        Dialog<Vehiculo> dlg = new Dialog<>();
        dlg.setTitle(v == null ? "Nuevo vehiculo" : "Editar vehiculo");
        dlg.setHeaderText(v == null ? "Anadir vehiculo al catalogo IGNIS"
                                     : v.getMarca() + " " + v.getModelo());

        GridPane g = new GridPane();
        g.setHgap(12); g.setVgap(10); g.setPadding(new Insets(20));

        TextField fMat  = campo(g, "Matricula",    0, v != null ? v.getMatricula()   : "");
        TextField fMar  = campo(g, "Marca *",      1, v != null ? v.getMarca()       : "");
        TextField fMod  = campo(g, "Modelo *",     2, v != null ? v.getModelo()      : "");
        TextField fAnio = campo(g, "Ano *",        3, v != null ? String.valueOf(v.getAnio()) : "");
        TextField fCol  = campo(g, "Color",        4, v != null ? v.getColor()       : "");
        TextField fKm   = campo(g, "Kilometros",   5, v != null ? String.valueOf(v.getKilometros()) : "0");
        TextField fCv   = campo(g, "Potencia CV",  6, v != null ? String.valueOf(v.getPotenciaCv()) : "");
        TextField fAcel = campo(g, "0-100 (s)",    7, v != null ? String.valueOf(v.getAceleracion()) : "");
        TextField fPre  = campo(g, "Precio € *",   8, v != null && v.getPrecio() != null
                                                        ? v.getPrecio().toPlainString() : "");
        TextField fDesc  = campo(g, "Descripcion",  9, v != null ? v.getDescripcion()  : "");
        // ── Selector de imagen con boton Examinar ─────────────────────────────
        TextField fImgUrl = new TextField(v != null && v.getImagenUrl() != null ? v.getImagenUrl() : "");
        fImgUrl.setPrefWidth(180);
        fImgUrl.setPromptText("ej: ferrari-488.jpg");

        Button btnExaminar = new Button("📁 Examinar");
        btnExaminar.setStyle("-fx-background-color:#1e1e18;-fx-border-color:#3a3a2e;-fx-text-fill:#c8c4b8;" +
                             "-fx-border-radius:4;-fx-padding:6 10;-fx-cursor:hand;");
        btnExaminar.setOnAction(ev -> {
            FileChooser fc = new FileChooser();
            fc.setTitle("Seleccionar imagen del vehiculo");
            fc.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Imagenes", "*.jpg", "*.jpeg", "*.png", "*.gif", "*.bmp"));

            // Abrir en la carpeta de imagenes del proyecto si existe
            try {
                URL resUrl = getClass().getResource("/com/ignis/images/");
                if (resUrl != null) {
                    File dir = new File(resUrl.toURI());
                    if (dir.isDirectory()) fc.setInitialDirectory(dir);
                }
            } catch (Exception ignored) {}

            File seleccionado = fc.showOpenDialog(btnExaminar.getScene().getWindow());
            if (seleccionado != null) {
                // Copiar el archivo a la carpeta de recursos de imagenes
                try {
                    URL resUrl = getClass().getResource("/com/ignis/images/");
                    if (resUrl != null) {
                        Path destino = Paths.get(resUrl.toURI()).resolve(seleccionado.getName());
                        Files.copy(seleccionado.toPath(), destino, StandardCopyOption.REPLACE_EXISTING);
                    }
                } catch (Exception ex) {
                    log.warn("No se pudo copiar la imagen automaticamente: {}", ex.getMessage());
                }
                fImgUrl.setText(seleccionado.getName());
            }
        });

        HBox hImagen = new HBox(6, fImgUrl, btnExaminar);
        hImagen.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        g.add(new Label("Imagen:"), 0, 10);
        g.add(hImagen, 1, 10);

        ComboBox<String> cbComb = combo("Gasolina","Diesel","Hibrido","Electrico");
        ComboBox<String> cbTrac = combo("Delantera","Trasera","4x4");
        ComboBox<String> cbEst  = combo("Nuevo","Seminuevo","Ocasion");
        ComboBox<String> cbDisp = combo("Disponible","Reservado","Vendido");
        CheckBox chkDest = new CheckBox("Vehiculo destacado en portada");

        cbComb.setValue(v != null && v.getTipoCombustible() != null
            ? v.getTipoCombustible().getEtiqueta() : "Gasolina");
        cbTrac.setValue(v != null && v.getTraccion() != null ? v.getTraccion() : "Trasera");
        cbEst .setValue(v != null && v.getEstado()   != null ? v.getEstado()   : "Nuevo");
        cbDisp.setValue(v != null && v.getDisponibilidad() != null
            ? v.getDisponibilidad().getEtiqueta() : "Disponible");
        chkDest.setSelected(v != null && v.isDestacado());

        g.add(new Label("Combustible"),     0, 11); g.add(cbComb, 1, 11);
        g.add(new Label("Traccion"),        0, 12); g.add(cbTrac, 1, 12);
        g.add(new Label("Estado"),          0, 13); g.add(cbEst,  1, 13);
        g.add(new Label("Disponibilidad"),  0, 14); g.add(cbDisp, 1, 14);
        g.add(chkDest, 0, 15, 2, 1);

        dlg.getDialogPane().setContent(g);
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dlg.setResultConverter(btn -> {
            if (btn != ButtonType.OK) return null;
            try {
                Vehiculo nv = v != null ? v : new Vehiculo();
                nv.setMatricula(fMat.getText().trim());
                nv.setMarca(fMar.getText().trim());
                nv.setModelo(fMod.getText().trim());
                nv.setAnio(Integer.parseInt(fAnio.getText().trim()));
                nv.setColor(fCol.getText().trim());
                nv.setKilometros(fKm.getText().isBlank() ? 0 : Integer.parseInt(fKm.getText().trim()));
                nv.setPotenciaCv(fCv.getText().isBlank() ? 0 : Integer.parseInt(fCv.getText().trim()));
                nv.setAceleracion(fAcel.getText().isBlank() ? 0 : Double.parseDouble(fAcel.getText().trim()));
                nv.setPrecio(fPre.getText().isBlank() ? null : new BigDecimal(fPre.getText().trim()));
                nv.setDescripcion(fDesc.getText().trim());
                nv.setTipoCombustible(TipoCombustible.fromString(cbComb.getValue()));
                nv.setTraccion(cbTrac.getValue());
                nv.setEstado(cbEst.getValue());
                nv.setDisponibilidad(Disponibilidad.fromString(cbDisp.getValue()));
                nv.setDestacado(chkDest.isSelected());
                nv.setImagenUrl(fImgUrl.getText().trim().isEmpty() ? null : fImgUrl.getText().trim());
                return nv;
            } catch (NumberFormatException e) {
                GestorAlertas.error("Error de formato",
                    "Verifica los campos numericos (Ano, Km, CV, Precio).");
                return null;
            }
        });

        dlg.showAndWait().ifPresent(nv -> {
            try { servicio.guardar(nv); cargar(); }
            catch (Exception e) { GestorAlertas.error("Error al guardar", e.getMessage()); }
        });
    }

    private TextField campo(GridPane g, String lbl, int row, String val) {
        TextField tf = new TextField(val != null ? val : "");
        tf.setPrefWidth(240);
        g.add(new Label(lbl), 0, row);
        g.add(tf, 1, row);
        return tf;
    }

    @SafeVarargs
    private <T> ComboBox<T> combo(T... items) {
        return new ComboBox<>(FXCollections.observableArrayList(items));
    }
}
