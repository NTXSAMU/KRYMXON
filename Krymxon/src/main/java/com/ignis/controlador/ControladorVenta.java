package com.ignis.controlador;

import com.ignis.modelo.entidades.Venta;
import com.ignis.modelo.servicio.ServicioVenta;
import com.ignis.vista.utilidades.GestorAlertas;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;

public class ControladorVenta implements Initializable {

    @FXML private TableView<ObservableList<String>>            tablaVentas;
    @FXML private TableColumn<ObservableList<String>, String>  colId, colVehiculo, colCliente,
                                                                colPrecio, colFormaPago, colFecha, colEstado;
    @FXML private Label lblTotal;

    private final ServicioVenta servicio = new ServicioVenta();
    private final ObservableList<ObservableList<String>> datos = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        bindCol(colId,        0);
        bindCol(colVehiculo,  1);
        bindCol(colCliente,   2);
        bindCol(colPrecio,    3);
        bindCol(colFormaPago, 4);
        bindCol(colFecha,     5);
        bindCol(colEstado,    6);

        // Color del precio en dorado
        colPrecio.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); setStyle(""); return; }
                setText(v);
                setStyle("-fx-text-fill:#c9a84c;-fx-font-weight:bold;");
            }
        });

        // Color del estado
        colEstado.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); setStyle(""); return; }
                setText(v);
                setStyle(switch (v) {
                    case "Confirmada"  -> "-fx-text-fill:#c9a84c;-fx-font-weight:bold;";
                    case "Completada"  -> "-fx-text-fill:#4ade80;-fx-font-weight:bold;";
                    case "Cancelada"   -> "-fx-text-fill:#f87171;";
                    default            -> "-fx-text-fill:#facc15;";
                });
            }
        });

        // Colorear filas segun estado
        tablaVentas.setRowFactory(tv -> new TableRow<>() {
            @Override protected void updateItem(ObservableList<String> item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setStyle(""); return; }
                String estado = item.size() > 6 ? item.get(6) : "";
                setStyle(switch (estado) {
                    case "Cancelada"  -> "-fx-opacity:0.45;";
                    case "Completada" -> "-fx-opacity:0.7;";
                    default           -> "";
                });
            }
        });

        tablaVentas.setItems(datos);
        cargar();
    }

    private void bindCol(TableColumn<ObservableList<String>, String> col, int idx) {
        col.setCellValueFactory(p -> new SimpleStringProperty(
            idx < p.getValue().size() ? p.getValue().get(idx) : ""));
    }

    @FXML private void refrescar() { cargar(); }

    private void cargar() {
        datos.clear();
        try {
            List<Venta> ventas = servicio.obtenerTodas();
            for (Venta v : ventas) {
                ObservableList<String> fila = FXCollections.observableArrayList();
                fila.add(String.valueOf(v.getId()));
                fila.add(v.getVehiculo() != null ? v.getVehiculo().getMarca() : "Vehiculo #" + v.getIdVehiculo());
                fila.add(v.getCliente()  != null ? v.getCliente().getNombre()  : "Cliente #"  + v.getIdCliente());
                fila.add(v.getPrecioFormateado());
                fila.add(v.getFormaPago() != null ? v.getFormaPago().getEtiqueta() : "-");
                fila.add(v.getFechaVenta() != null
                    ? v.getFechaVenta().toString().substring(0, 16).replace("T", " ") : "-");
                fila.add(v.getEstado() != null ? v.getEstado() : "-");
                datos.add(fila);
            }
            if (lblTotal != null) {
                long confirmadas = ventas.stream()
                    .filter(v -> "Confirmada".equals(v.getEstado()) || "Completada".equals(v.getEstado()))
                    .count();
                lblTotal.setText(ventas.size() + " ventas  |  " + confirmadas + " confirmadas");
            }
        } catch (SQLException e) {
            GestorAlertas.error("Error", "No se pudieron cargar las ventas:\n" + e.getMessage());
        }
    }
}
