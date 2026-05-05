package com.ignis.controlador;

import com.ignis.modelo.entidades.Usuario;
import com.ignis.modelo.enumeraciones.Rol;
import com.ignis.modelo.seguridad.HashContrasena;
import com.ignis.modelo.servicio.ServicioUsuario;
import com.ignis.modelo.utilidades.GestorSesion;
import com.ignis.vista.utilidades.GestorAlertas;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.control.*;

import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;

/**
 * Gestion de STAFF (Administradores y Empleados).
 * Los clientes tienen su propia vista en ControladorCliente.
 *
 * Diferencias segun rol del usuario en sesion:
 *  - ADMIN    → puede crear staff, cambiar roles, desbloquear, eliminar cualquier cuenta
 *  - EMPLEADO → puede ver la lista pero NO puede crear, cambiar roles ni eliminar
 */
public class ControladorUsuario implements Initializable {

    @FXML private TableView<Usuario>           tablaUsuarios;
    @FXML private TableColumn<Usuario, Integer> colId;
    @FXML private TableColumn<Usuario, String>  colNombre, colEmail, colTelefono,
                                                 colRol, colEstado, colFecha;
    @FXML private TextField buscarField;
    @FXML private Label     lblTotal;
    @FXML private Label     lblInfo;

    // Botones restringidos a ADMIN
    @FXML private Button btnNuevo;
    @FXML private Button btnCambiarRol;
    @FXML private Button btnEliminar;

    private final ServicioUsuario servicio = new ServicioUsuario();
    private final ObservableList<Usuario> datos = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Configurar columnas
        colId.setCellValueFactory(c -> new javafx.beans.property.SimpleIntegerProperty(c.getValue().getId()).asObject());
        colNombre  .setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreCompleto()));
        colEmail   .setCellValueFactory(c -> new SimpleStringProperty(nvl(c.getValue().getEmail())));
        colTelefono.setCellValueFactory(c -> new SimpleStringProperty(nvl(c.getValue().getTelefono())));
        colRol     .setCellValueFactory(c -> new SimpleStringProperty(
            c.getValue().getRol() != null ? c.getValue().getRol().getEtiqueta() : ""));
        colFecha   .setCellValueFactory(c -> new SimpleStringProperty(
            c.getValue().getFechaRegistro() != null
                ? c.getValue().getFechaRegistro().toString().substring(0, 16) : ""));

        // Estado: verificado / pendiente / bloqueado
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

        // Color de fila segun estado
        tablaUsuarios.setRowFactory(tv -> new TableRow<>() {
            @Override protected void updateItem(Usuario u, boolean empty) {
                super.updateItem(u, empty);
                if (empty || u == null) setStyle("");
                else if (u.isBloqueado()) setStyle("-fx-opacity:0.65;-fx-border-color:#f87171;-fx-border-width:0 0 0 2;");
                else if (!u.isActivo())   setStyle("-fx-opacity:0.65;");
                else                      setStyle("");
            }
        });

        // Info en barra inferior
        tablaUsuarios.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
            if (n != null && lblInfo != null)
                lblInfo.setText(n.getNombreCompleto() + "  |  " + nvl(n.getEmail())
                    + "  |  " + (n.getRol() != null ? n.getRol().getEtiqueta() : "")
                    + "  |  " + (n.isBloqueado() ? "BLOQUEADO" : n.isActivo() ? "Activo" : "Pendiente"));
        });

        // Restricciones por rol: EMPLEADO no puede crear/cambiar rol/eliminar staff
        boolean esAdmin = Rol.ADMIN.equals(GestorSesion.getRol());
        if (btnNuevo     != null) btnNuevo.setVisible(esAdmin);
        if (btnCambiarRol!= null) btnCambiarRol.setVisible(esAdmin);
        if (btnEliminar  != null) btnEliminar.setVisible(esAdmin);

        tablaUsuarios.setItems(datos);
        cargar();
    }

    private void cargar() {
        try {
            String t = buscarField != null ? buscarField.getText().trim() : "";
            datos.setAll(servicio.buscarStaff(t));
            long activos    = datos.stream().filter(u -> u.isActivo() && !u.isBloqueado()).count();
            long bloqueados = datos.stream().filter(Usuario::isBloqueado).count();
            if (lblTotal != null) {
                String txt = datos.size() + " empleados  |  ✅ " + activos + " activos";
                if (bloqueados > 0) txt += "  |  🔒 " + bloqueados + " bloqueados";
                lblTotal.setText(txt);
            }
        } catch (SQLException e) {
            GestorAlertas.error("Error", "No se pudo cargar el personal:\n" + e.getMessage());
        }
    }

    @FXML private void buscarUsuarios() { cargar(); }
    @FXML private void refrescar()      { if (buscarField != null) buscarField.clear(); cargar(); }

    @FXML
    private void nuevoUsuario() {
        if (!Rol.ADMIN.equals(GestorSesion.getRol())) return;
        mostrarFormularioNuevo();
    }

    @FXML
    private void verificarManual() {
        Usuario sel = seleccionado(); if (sel == null) return;
        if (sel.isActivo()) { GestorAlertas.info("Info", "Esta cuenta ya esta activa."); return; }
        confirmarYejecutar("¿Activar la cuenta de " + sel.getNombreCompleto() + "?",
            () -> servicio.setActivo(sel.getId(), true));
    }

    @FXML
    private void desbloquear() {
        Usuario sel = seleccionado(); if (sel == null) return;
        if (!sel.isBloqueado()) { GestorAlertas.info("Info", "Esta cuenta no esta bloqueada."); return; }
        confirmarYejecutar("¿Desbloquear la cuenta de " + sel.getNombreCompleto() + "?\nSe resetearan los intentos fallidos.",
            () -> servicio.desbloquear(sel.getId()));
    }

    @FXML
    private void toggleActivo() {
        Usuario sel = seleccionado(); if (sel == null) return;
        String accion = sel.isActivo() ? "desactivar" : "activar";
        confirmarYejecutar("¿" + accion.substring(0,1).toUpperCase() + accion.substring(1)
            + " la cuenta de " + sel.getNombreCompleto() + "?",
            () -> servicio.setActivo(sel.getId(), !sel.isActivo()));
    }

    @FXML
    private void cambiarRol() {
        if (!Rol.ADMIN.equals(GestorSesion.getRol())) return;
        Usuario sel = seleccionado(); if (sel == null) return;
        ChoiceDialog<String> dlg = new ChoiceDialog<>(
            sel.getRol() != null ? sel.getRol().getEtiqueta() : "Empleado",
            "Empleado", "Administrador");
        dlg.setTitle("Cambiar rol"); dlg.setHeaderText(sel.getNombreCompleto());
        dlg.setContentText("Nuevo rol:");
        dlg.showAndWait().ifPresent(rol -> {
            try { servicio.setRol(sel.getId(), rol); cargar(); }
            catch (SQLException e) { GestorAlertas.error("Error", e.getMessage()); }
        });
    }

    @FXML
    private void eliminarUsuario() {
        if (!Rol.ADMIN.equals(GestorSesion.getRol())) return;
        Usuario sel = seleccionado(); if (sel == null) return;
        confirmarYejecutar("¿Eliminar a " + sel.getNombreCompleto() + "?\nEsta accion no se puede deshacer.",
            () -> servicio.eliminar(sel.getId()));
    }

    // ── Formulario para crear nuevo empleado/admin ────────────────────────────
    private void mostrarFormularioNuevo() {
        Dialog<Usuario> dlg = new Dialog<>();
        dlg.setTitle("Nuevo miembro del equipo");
        dlg.setHeaderText("Crear cuenta de Empleado o Administrador");

        javafx.scene.layout.GridPane g = new javafx.scene.layout.GridPane();
        g.setHgap(12); g.setVgap(10); g.setPadding(new Insets(20));

        TextField fNombre    = campo(g, "Nombre *",     0, "");
        TextField fApellidos = campo(g, "Apellidos",    1, "");
        TextField fEmail     = campo(g, "Email *",      2, "");
        TextField fTelefono  = campo(g, "Telefono",     3, "");
        TextField fUsername  = campo(g, "Usuario *",    4, "");
        PasswordField fPass  = new PasswordField(); fPass.setPrefWidth(240); fPass.setPromptText("Contrasena...");
        g.add(new Label("Contrasena *:"), 0, 5); g.add(fPass, 1, 5);

        ComboBox<String> cbRol = new ComboBox<>(FXCollections.observableArrayList("Empleado", "Administrador"));
        cbRol.setValue("Empleado"); cbRol.setPrefWidth(240);
        g.add(new Label("Rol *:"), 0, 6); g.add(cbRol, 1, 6);

        dlg.getDialogPane().setContent(g);
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dlg.setResultConverter(btn -> {
            if (btn != ButtonType.OK) return null;
            if (fNombre.getText().isBlank() || fEmail.getText().isBlank()
                    || fUsername.getText().isBlank() || fPass.getText().isBlank()) {
                GestorAlertas.error("Campos requeridos", "Rellena todos los campos marcados con *");
                return null;
            }
            Usuario u = new Usuario();
            u.setNombre(fNombre.getText().trim());
            u.setApellidos(fApellidos.getText().trim());
            u.setEmail(fEmail.getText().trim().toLowerCase());
            u.setTelefono(fTelefono.getText().trim());
            u.setUsername(fUsername.getText().trim().toLowerCase());
            u.setPasswordHash(HashContrasena.hashear(fPass.getText()));
            u.setRol(Rol.fromString(cbRol.getValue()));
            u.setActivo(true);
            return u;
        });

        dlg.showAndWait().ifPresent(u -> {
            try {
                servicio.insertar(u);
                cargar();
                GestorAlertas.info("Cuenta creada", u.getNombreCompleto() + " anadido correctamente.");
            } catch (Exception e) { GestorAlertas.error("Error", e.getMessage()); }
        });
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private Usuario seleccionado() {
        Usuario sel = tablaUsuarios.getSelectionModel().getSelectedItem();
        if (sel == null) GestorAlertas.aviso("Sin seleccion", "Selecciona un usuario de la lista.");
        return sel;
    }

    @FunctionalInterface interface AccionSQL { void ejecutar() throws SQLException; }

    private void confirmarYejecutar(String mensaje, AccionSQL accion) {
        if (!GestorAlertas.confirmar("Confirmar accion", mensaje)) return;
        try { accion.ejecutar(); cargar(); }
        catch (SQLException e) { GestorAlertas.error("Error", e.getMessage()); }
    }

    private TextField campo(javafx.scene.layout.GridPane g, String lbl, int row, String val) {
        TextField tf = new TextField(val); tf.setPrefWidth(240); tf.setPromptText(lbl.replace("*","").trim()+"...");
        g.add(new Label(lbl+":"), 0, row); g.add(tf, 1, row);
        return tf;
    }

    private String nvl(String s) { return s != null ? s : ""; }
}
