package Controlador;

import Dao.ClienteDAOImpl;
import Repository.ClienteRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import modelo.Cliente;

import java.util.Optional;

public class ClientesController {

    private static final String FORMATO_RUT = "^\\d{1,2}\\.?\\d{3}\\.?\\d{3}-[\\dkK]$";

    @FXML private TextField txtBuscar;
    @FXML private TableView<Cliente> tblClientes;
    @FXML private TableColumn<Cliente, String> colRut;
    @FXML private TableColumn<Cliente, String> colNombre;
    @FXML private TableColumn<Cliente, String> colCorreo;
    @FXML private TableColumn<Cliente, String> colTelefono;
    @FXML private Label lblResumen;

    @FXML private Label lblTitulo;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtCorreo;
    @FXML private TextField txtTelefono;
    @FXML private Label lblError;
    @FXML private Button btnNuevo;
    @FXML private Button btnGuardar;
    @FXML private Button btnEliminar;
    @FXML private Button btnCerrar;

    private ClienteRepository clienteRepository;
    private final ObservableList<Cliente> listaBase = FXCollections.observableArrayList();
    private FilteredList<Cliente> listaFiltrada;
    private Cliente clienteEnEdicion;

    @FXML
    public void initialize() {
        clienteRepository = new ClienteRepository(new ClienteDAOImpl());

        colRut.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getRut()));
        colNombre.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombreCompleto()));
        colCorreo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCorreo()));
        colTelefono.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTelefono()));

        listaFiltrada = new FilteredList<>(listaBase, c -> true);
        tblClientes.setItems(listaFiltrada);

        txtBuscar.textProperty().addListener((obs, o, n) -> aplicarFiltro());
        tblClientes.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionado) -> {
            if (seleccionado != null) {
                cargarEnFormulario(seleccionado);
            }
        });

        prepararNuevo();
        cargarClientes();
    }

    private void cargarClientes() {
        try {
            listaBase.setAll(clienteRepository.listarClientes());
            aplicarFiltro();
        } catch (IllegalStateException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de persistencia", e.getMessage());
        }
    }

    private void aplicarFiltro() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        listaFiltrada.setPredicate(c -> texto.isEmpty()
                || c.getRut().toLowerCase().contains(texto)
                || c.getNombreCompleto().toLowerCase().contains(texto)
                || c.getCorreo().toLowerCase().contains(texto)
                || c.getTelefono().toLowerCase().contains(texto));
        lblResumen.setText("Total visibles: " + listaFiltrada.size() + " de " + listaBase.size());
    }

    private void cargarEnFormulario(Cliente cliente) {
        clienteEnEdicion = cliente;
        lblTitulo.setText("Editar cliente");
        lblError.setText("");
        txtRut.setText(cliente.getRut());
        txtNombre.setText(cliente.getNombreCompleto());
        txtCorreo.setText(cliente.getCorreo());
        txtTelefono.setText(cliente.getTelefono());
        btnEliminar.setDisable(false);
    }

    private void prepararNuevo() {
        clienteEnEdicion = null;
        tblClientes.getSelectionModel().clearSelection();
        lblTitulo.setText("Nuevo cliente");
        lblError.setText("");
        txtRut.clear();
        txtNombre.clear();
        txtCorreo.clear();
        txtTelefono.clear();
        btnEliminar.setDisable(true);
    }

    @FXML
    private void onNuevo() {
        prepararNuevo();
        txtRut.requestFocus();
    }

    @FXML
    private void onGuardar() {
        lblError.setText("");
        String rut = txtRut.getText() == null ? "" : txtRut.getText().trim().toUpperCase();

        if (!rut.matches(FORMATO_RUT)) {
            lblError.setText("El RUT debe tener el formato 12.345.678-9 (o 12345678-9).");
            return;
        }

        try {
            Optional<Cliente> existente = clienteRepository.buscarPorRut(rut);
            if (existente.isPresent()
                    && (clienteEnEdicion == null || existente.get().getIdCliente() != clienteEnEdicion.getIdCliente())) {
                lblError.setText("Ya existe un cliente registrado con ese RUT.");
                return;
            }

            // El constructor del modelo valida nombre, correo y teléfono.
            Cliente datos = new Cliente(rut, txtNombre.getText(), txtCorreo.getText(), txtTelefono.getText());

            boolean ok;
            if (clienteEnEdicion == null) {
                ok = clienteRepository.registrarCliente(datos);
            } else {
                datos.setIdCliente(clienteEnEdicion.getIdCliente());
                ok = clienteRepository.actualizarCliente(datos);
            }

            if (!ok) {
                lblError.setText("No se guardaron cambios en la base de datos.");
                return;
            }

            cargarClientes();
            prepararNuevo();
        } catch (IllegalArgumentException | IllegalStateException e) {
            e.printStackTrace();
            lblError.setText(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            lblError.setText("Error inesperado: " + e);
        }
    }

    @FXML
    private void onEliminar() {
        if (clienteEnEdicion == null) {
            return;
        }
        Alert confirmacion = new Alert(
                Alert.AlertType.CONFIRMATION,
                "¿Seguro que deseas eliminar al cliente " + clienteEnEdicion.getNombreCompleto() + "?",
                ButtonType.YES,
                ButtonType.NO
        );
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.YES) {
            try {
                if (clienteRepository.eliminarCliente(clienteEnEdicion.getIdCliente())) {
                    cargarClientes();
                    prepararNuevo();
                } else {
                    mostrarAlerta(Alert.AlertType.WARNING, "No eliminado", "No se encontró el cliente en la base de datos.");
                }
            } catch (IllegalStateException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "No se puede eliminar",
                        "El cliente tiene vehículos asociados. Elimina o reasigna sus vehículos primero.");
            }
        }
    }

    @FXML
    private void onCerrar() {
        ((Stage) btnCerrar.getScene().getWindow()).close();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}
