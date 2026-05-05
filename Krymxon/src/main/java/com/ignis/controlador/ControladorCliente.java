package com.ignis.controlador;

import com.ignis.modelo.datos.GestorConexiones;
import com.ignis.modelo.entidades.Usuario;
import com.ignis.modelo.enumeraciones.Rol;
import com.ignis.modelo.seguridad.HashContrasena;
import com.ignis.modelo.servicio.ServicioUsuario;
import com.ignis.vista.utilidades.GestorAlertas;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ResourceBundle;

/**
 * Vista exclusiva de Clientes.
 * Muestra solo usuarios con rol=Cliente, permite anadirlos, ver su historial
 * de compras y gestionar su estado (activar, desbloquear, eliminar).
 */
public class ControladorCliente implements Initializable {

    @FXML private TableView<Usuario>            tablaClientes;
    @FXML private TableColumn<Usuario, Integer> colId;
    @FXML private TableColumn<Usuario, String>  colNombre, colEmail, colTelefono,
                                                 colEstado, colCompras, colFecha;
    @FXML private TextField buscarField;
    @FXML private Label     lblTotal;
    @FXML private Label     lblInfo;

    private final ServicioUsuario servicio = new ServicioUsuario();
    private final ObservableList<Usuario> datos = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId      .setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getId()).asObject());
        colNombre  .setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreCompleto()));
        colEmail   .setCellValueFactory(c -> new SimpleStringProperty(nvl(c.getValue().getEmail())));
        colTelefono.setCellValueFactory(c -> new SimpleStringProperty(nvl(c.getValue().getTelefono())));
        colFecha   .setCellValueFactory(c -> new SimpleStringProperty(
            c.getValue().getFechaRegistro() != null
                ? c.getValue().getFechaRegistro().toString().substring(0, 16) : ""));

        // Numero de compras realizadas
        colCompras.setCellValueFactory(c -> {
            int compras = contarCompras(c.getValue().getId());
            return new SimpleStringProperty(compras == 0 ? "-" : compras + " compra" + (compras > 1 ? "s" : ""));
        });
        colCompras.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); setStyle(""); return; }
                setText(v);
                setStyle(v.equals("-") ? "-fx-text-fill:#555550;" : "-fx-text-fill:#c9a84c;-fx-font-weight:bold;");
            }
        });

        // Estado
        colEstado.setCellValueFactory(c -> {
            Usuario u = c.getValue();
            if (u.isBloqueado()) return new SimpleStringProperty("🔒 Bloqueado");
            if (!u.isActivo())   return new SimpleStringProperty("⏳ Pendiente");
            return new SimpleStringProperty("✅ Activo");
        });
        colEstado.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); setStyle(""); return; }
                setText(v);
                setStyle(switch (v) {
                    case "✅ Activo"    -> "-fx-text-fill:#c9a84c;-fx-font-weight:bold;";
                    case "🔒 Bloqueado" -> "-fx-text-fill:#f87171;-fx-font-weight:bold;";
                    default             -> "-fx-text-fill:#facc15;";
                });
            }
        });

        // Color de fila
        tablaClientes.setRowFactory(tv -> new TableRow<>() {
            @Override protected void updateItem(Usuario u, boolean empty) {
                super.updateItem(u, empty);
                if (empty || u == null) setStyle("");
                else if (u.isBloqueado()) setStyle("-fx-opacity:0.65;-fx-border-color:#f87171;-fx-border-width:0 0 0 2;");
                else if (!u.isActivo())   setStyle("-fx-opacity:0.65;");
                else                      setStyle("");
            }
        });

        // Doble clic → historial de compras
        tablaClientes.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) verHistorial();
        });

        // Info en barra inferior
        tablaClientes.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
            if (n != null && lblInfo != null)
                lblInfo.setText("Cliente: " + n.getNombreCompleto()
                    + "  |  " + nvl(n.getEmail())
                    + "  |  " + nvl(n.getTelefono())
                    + "  |  " + contarCompras(n.getId()) + " compras  -  Doble clic para ver historial");
        });

        tablaClientes.setItems(datos);
        cargar();
    }

    private void cargar() {
        try {
            String t = buscarField != null ? buscarField.getText().trim() : "";
            datos.setAll(servicio.buscarClientes(t));
            long activos    = datos.stream().filter(u -> u.isActivo() && !u.isBloqueado()).count();
            long bloqueados = datos.stream().filter(Usuario::isBloqueado).count();
            if (lblTotal != null) {
                String txt = datos.size() + " clientes  |  ✅ " + activos + " activos";
                if (bloqueados > 0) txt += "  |  🔒 " + bloqueados + " bloqueados";
                lblTotal.setText(txt);
            }
        } catch (SQLException e) {
            GestorAlertas.error("Error", "No se pudieron cargar los clientes:\n" + e.getMessage());
        }
    }

    @FXML private void buscarClientes() { cargar(); }
    @FXML private void refrescar()      { if (buscarField != null) buscarField.clear(); cargar(); }

    @FXML
    private void nuevoCliente() {
        Dialog<Usuario> dlg = new Dialog<>();
        dlg.setTitle("Nuevo cliente");
        dlg.setHeaderText("Registrar cliente en el sistema");

        GridPane g = new GridPane();
        g.setHgap(12); g.setVgap(10); g.setPadding(new Insets(20));

        TextField fNombre    = campo(g, "Nombre *",    0, "");
        TextField fApellidos = campo(g, "Apellidos",   1, "");
        TextField fEmail     = campo(g, "Email *",     2, "");
        TextField fTelefono  = campo(g, "Telefono",    3, "");
        TextField fDni       = campo(g, "DNI",         4, "");
        TextField fUsername  = campo(g, "Usuario *",   5, "");
        PasswordField fPass  = new PasswordField();
        fPass.setPrefWidth(240); fPass.setPromptText("Contrasena...");
        g.add(new Label("Contrasena *:"), 0, 6); g.add(fPass, 1, 6);

        // Auto-generar username desde el nombre
        fNombre.textProperty().addListener((obs, o, n) -> {
            if (fUsername.getText().isBlank() && !n.isBlank())
                fUsername.setText(n.toLowerCase().replace(" ", "."));
        });

        dlg.getDialogPane().setContent(g);
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dlg.setResultConverter(btn -> {
            if (btn != ButtonType.OK) return null;
            if (fNombre.getText().isBlank() || fEmail.getText().isBlank()
                    || fUsername.getText().isBlank() || fPass.getText().isBlank()) {
                GestorAlertas.error("Campos requeridos", "Rellena los campos marcados con *");
                return null;
            }
            Usuario u = new Usuario();
            u.setNombre(fNombre.getText().trim());
            u.setApellidos(fApellidos.getText().trim());
            u.setEmail(fEmail.getText().trim().toLowerCase());
            u.setTelefono(fTelefono.getText().trim());
            u.setDni(fDni.getText().trim().toUpperCase());
            u.setUsername(fUsername.getText().trim().toLowerCase());
            u.setPasswordHash(HashContrasena.hashear(fPass.getText()));
            u.setRol(Rol.CLIENTE);
            u.setActivo(true);
            return u;
        });

        dlg.showAndWait().ifPresent(u -> {
            try {
                servicio.insertar(u);
                cargar();
                GestorAlertas.info("Cliente registrado",
                    u.getNombreCompleto() + " ha sido anadido correctamente.");
            } catch (Exception e) {
                GestorAlertas.error("Error", e.getMessage());
            }
        });
    }

    @FXML
    private void desbloquear() {
        Usuario sel = seleccionado(); if (sel == null) return;
        if (!sel.isBloqueado()) { GestorAlertas.info("Info", "Esta cuenta no esta bloqueada."); return; }
        confirmar("¿Desbloquear la cuenta de " + sel.getNombreCompleto() + "?",
            () -> servicio.desbloquear(sel.getId()));
    }

    @FXML
    private void toggleActivo() {
        Usuario sel = seleccionado(); if (sel == null) return;
        String acc = sel.isActivo() ? "desactivar" : "activar";
        confirmar("¿" + acc.substring(0,1).toUpperCase() + acc.substring(1)
            + " a " + sel.getNombreCompleto() + "?",
            () -> servicio.setActivo(sel.getId(), !sel.isActivo()));
    }

    @FXML
    private void eliminarCliente() {
        Usuario sel = seleccionado(); if (sel == null) return;
        confirmar("¿Eliminar a " + sel.getNombreCompleto()
            + "?\nSe eliminaran tambien sus reservas, favoritos e historial.",
            () -> servicio.eliminar(sel.getId()));
    }

    // ── Historial de compras ─────────────────────────────────────────────────
    @FXML
    private void verHistorial() {
        Usuario sel = seleccionado(); if (sel == null) return;

        Dialog<Void> dlg = new Dialog<>();
        dlg.setTitle("Historial de compras");
        dlg.setHeaderText("🛒  " + sel.getNombreCompleto() + " - " + nvl(sel.getEmail()));
        dlg.setResizable(true);

        TableView<ObservableList<String>> tabla = new TableView<>();
        tabla.setPrefSize(680, 320);

        String[] cabeceras = {"ID", "Vehiculo", "Precio", "Pago", "Fecha", "Estado"};
        int[]    anchos    = {45, 220, 110, 100, 140, 100};
        for (int i = 0; i < cabeceras.length; i++) {
            TableColumn<ObservableList<String>, String> col = new TableColumn<>(cabeceras[i]);
            final int idx = i;
            col.setCellValueFactory(p -> new SimpleStringProperty(
                idx < p.getValue().size() ? p.getValue().get(idx) : ""));
            col.setPrefWidth(anchos[i]);
            tabla.getColumns().add(col);
        }

        ObservableList<ObservableList<String>> filas = FXCollections.observableArrayList();
        String sql = "SELECT v.id_venta, CONCAT(vh.marca,' ',vh.modelo,' ',vh.anio), " +
                     "CONCAT(FORMAT(v.precio_final,0),' €'), v.forma_pago, " +
                     "DATE_FORMAT(v.fecha_venta,'%d/%m/%Y %H:%i'), v.estado " +
                     "FROM Ventas v JOIN Vehiculos vh ON v.id_vehiculo=vh.id_vehiculo " +
                     "WHERE v.id_cliente=? ORDER BY v.fecha_venta DESC";
        try (Connection con = GestorConexiones.getConexion(Rol.ADMIN);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, sel.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ObservableList<String> fila = FXCollections.observableArrayList();
                    for (int i = 1; i <= 6; i++) fila.add(rs.getString(i) != null ? rs.getString(i) : "-");
                    filas.add(fila);
                }
            }
            GestorConexiones.liberarConexion(Rol.ADMIN, con);
        } catch (SQLException e) {
            GestorAlertas.error("Error", "No se pudo cargar el historial:\n" + e.getMessage());
            return;
        }

        tabla.setItems(filas);
        Label resumen = new Label(filas.isEmpty()
            ? "Este cliente no ha realizado ninguna compra todavia."
            : filas.size() + " compra" + (filas.size() > 1 ? "s" : "") + " registrada" + (filas.size() > 1 ? "s" : ""));
        resumen.setStyle("-fx-text-fill:#888880;-fx-font-size:12px;-fx-padding:8 0 0 0;");

        VBox content = new VBox(8, tabla, resumen);
        content.setPadding(new Insets(16));
        dlg.getDialogPane().setContent(content);
        dlg.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dlg.showAndWait();
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private int contarCompras(int idCliente) {
        try (Connection con = GestorConexiones.getConexion(Rol.ADMIN);
             PreparedStatement ps = con.prepareStatement(
                 "SELECT COUNT(*) FROM Ventas WHERE id_cliente=?")) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                int count = rs.next() ? rs.getInt(1) : 0;
                GestorConexiones.liberarConexion(Rol.ADMIN, con);
                return count;
            }
        } catch (SQLException e) { return 0; }
    }

    private Usuario seleccionado() {
        Usuario sel = tablaClientes.getSelectionModel().getSelectedItem();
        if (sel == null) GestorAlertas.aviso("Sin seleccion", "Selecciona un cliente de la lista.");
        return sel;
    }

    @FunctionalInterface interface AccionSQL { void ejecutar() throws SQLException; }
    private void confirmar(String msg, AccionSQL accion) {
        if (!GestorAlertas.confirmar("Confirmar", msg)) return;
        try { accion.ejecutar(); cargar(); }
        catch (SQLException e) { GestorAlertas.error("Error", e.getMessage()); }
    }

    private TextField campo(GridPane g, String lbl, int row, String val) {
        TextField tf = new TextField(val); tf.setPrefWidth(240);
        tf.setPromptText(lbl.replace("*","").trim()+"...");
        g.add(new Label(lbl+":"), 0, row); g.add(tf, 1, row);
        return tf;
    }

    private String nvl(String s) { return s != null ? s : ""; }
}
