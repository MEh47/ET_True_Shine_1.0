package Controlador;

import Dao.ClienteDAOImpl;
import Dao.VehiculoDAOImpl;
import Repository.ClienteRepository;
import Repository.VehiculoRepository;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import modelo.Cliente;
import modelo.EstadoVehiculo;
import modelo.TipoVehiculo;
import modelo.Vehiculo;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class ControladorPrincipal{

    private static final String OPCION_TODOS = "TODOS";

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private Button btnLimpiarFiltro;

    @FXML private TableView<Vehiculo> tblVehiculos;
    @FXML private TableColumn<Vehiculo, String> colCodigo;
    @FXML private TableColumn<Vehiculo, String> colCliente;
    @FXML private TableColumn<Vehiculo, String> colTipo;
    @FXML private TableColumn<Vehiculo, String> colModelo;
    @FXML private TableColumn<Vehiculo, Integer> colAnio;
    @FXML private TableColumn<Vehiculo, Integer> colPuertas;
    @FXML private TableColumn<Vehiculo, String> colServicio;
    @FXML private TableColumn<Vehiculo, String> colEstado;
    @FXML private TableColumn<Vehiculo, Integer> colValor;

    @FXML private Button btnNuevo;
    @FXML private Button btnEditar;
    @FXML private Button btnAvanzarEstado;
    @FXML private Button btnEliminar;
    @FXML private Button btnClientes;
    @FXML private Label lblResumen;

    private VehiculoRepository vehiculoRepository;
    private ClienteRepository clienteRepository;
    private final Map<Integer, String> nombresClientes = new HashMap<>();
    private final ObservableList<Vehiculo> listaBase = FXCollections.observableArrayList();
    private FilteredList<Vehiculo> listaFiltrada;

    @FXML
    public void initialize() {
        this.vehiculoRepository = new VehiculoRepository(new VehiculoDAOImpl());
        this.clienteRepository = new ClienteRepository(new ClienteDAOImpl());

        configurarColumnas();
        configurarFiltros();
        configurarSeleccion();
        cargarDatosDesdeRepositorio();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCodigoUnico()));
        colCliente.setCellValueFactory(data -> new SimpleStringProperty(
                nombresClientes.getOrDefault(data.getValue().getIdCliente(), "Cliente #" + data.getValue().getIdCliente())));
        colTipo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTipoVehiculo().name()));
        colModelo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getModelo()));
        colAnio.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getAnio()).asObject());
        colPuertas.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getCantidadPuertas()).asObject());
        colServicio.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTipoServicio().name()));
        colEstado.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEstado().name()));
        colValor.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getValorCalculado()).asObject());
    }

    private void configurarFiltros() {
        cmbFiltroTipo.getItems().add(OPCION_TODOS);
        for (TipoVehiculo tipo : TipoVehiculo.values()) {
            cmbFiltroTipo.getItems().add(tipo.name());
        }
        cmbFiltroTipo.setValue(OPCION_TODOS);

        listaFiltrada = new FilteredList<>(listaBase, v -> true);
        tblVehiculos.setItems(listaFiltrada);

        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltro());
        cmbFiltroTipo.valueProperty().addListener((obs, oldVal, newVal) -> aplicarFiltro());
    }

    private void aplicarFiltro() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipoSeleccionado = cmbFiltroTipo.getValue();

        listaFiltrada.setPredicate(vehiculo -> {
            if (tipoSeleccionado != null && !OPCION_TODOS.equals(tipoSeleccionado)) {
                if (!vehiculo.getTipoVehiculo().name().equals(tipoSeleccionado)) {
                    return false;
                }
            }
            if (texto.isEmpty()) {
                return true;
            }
            return vehiculo.getCodigoUnico().toLowerCase().contains(texto)
                    || nombresClientes.getOrDefault(vehiculo.getIdCliente(), "").toLowerCase().contains(texto)
                    || vehiculo.getModelo().toLowerCase().contains(texto)
                    || vehiculo.getTipoServicio().name().toLowerCase().contains(texto)
                    || vehiculo.getEstado().name().toLowerCase().contains(texto);
        });

        actualizarResumen();
    }

    private void configurarSeleccion() {
        actualizarBotonesSeleccion();
        tblVehiculos.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            actualizarBotonesSeleccion();
        });
    }

    private void actualizarBotonesSeleccion() {
        Vehiculo seleccionado = tblVehiculos.getSelectionModel().getSelectedItem();
        boolean haySeleccion = seleccionado != null;
        btnEditar.setDisable(!haySeleccion);
        btnEliminar.setDisable(!haySeleccion);
        btnAvanzarEstado.setDisable(!haySeleccion || seleccionado.getEstado() == EstadoVehiculo.ENTREGADO);
    }

    public void cargarDatosDesdeRepositorio() {
        try {
            nombresClientes.clear();
            for (Cliente c : clienteRepository.listarClientes()) {
                nombresClientes.put(c.getIdCliente(), c.getNombreCompleto());
            }
            listaBase.setAll(vehiculoRepository.listarVehiculos());
            tblVehiculos.refresh();
            aplicarFiltro();
        } catch (IllegalStateException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de persistencia", e.getMessage());
        }
    }

    private void actualizarResumen() {
        lblResumen.setText("Total visibles: " + listaFiltrada.size() + " de " + listaBase.size());
    }

    @FXML
    private void onLimpiarFiltro() {
        txtBuscar.clear();
        cmbFiltroTipo.setValue(OPCION_TODOS);
    }

    @FXML
    private void onNuevoVehiculo() {
        abrirFormularioVehiculo(null);
    }

    @FXML
    private void onEditarVehiculo() {
        Vehiculo seleccionado = tblVehiculos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Selecciona un vehículo para editar.");
            return;
        }
        abrirFormularioVehiculo(seleccionado);
    }

    private void abrirFormularioVehiculo(Vehiculo vehiculoEditar) {
        try {
            URL fxmlUrl = getClass().getResource("/Vistas/FormuSecu-view.fxml");
            if (fxmlUrl == null) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error de interfaz",
                        "No se encontró /Vistas/FormuSecu-view.fxml. Haz Build > Rebuild Project.");
                return;
            }
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();

            VehiculoFormuController formController = loader.getController();
            formController.setVehiculoRepository(this.vehiculoRepository);
            formController.setClienteRepository(this.clienteRepository);
            if (vehiculoEditar != null) {
                formController.cargarVehiculoParaEdicion(vehiculoEditar);
            }

            Stage modalStage = new Stage();
            modalStage.setTitle(vehiculoEditar == null ? "Nuevo Vehículo" : "Editar Vehículo");
            modalStage.initModality(Modality.APPLICATION_MODAL);
            modalStage.initOwner(tblVehiculos.getScene().getWindow());
            modalStage.setResizable(false);
            modalStage.setScene(new Scene(root));
            modalStage.showAndWait();

            if (formController.isGuardadoExitoso()) {
                cargarDatosDesdeRepositorio();
            }
        } catch (IOException e) {
            e.printStackTrace();
            mostrarAlerta(Alert.AlertType.ERROR, "Error de interfaz",
                    "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    @FXML
    private void onAbrirClientes() {
        try {
            URL fxmlUrl = getClass().getResource("/Vistas/Clientes-view.fxml");
            if (fxmlUrl == null) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error de interfaz",
                        "No se encontró /Vistas/Clientes-view.fxml. Haz Build > Rebuild Project.");
                return;
            }
            Parent root = new FXMLLoader(fxmlUrl).load();

            Stage modalStage = new Stage();
            modalStage.setTitle("Gestión de Clientes");
            modalStage.initModality(Modality.APPLICATION_MODAL);
            modalStage.initOwner(tblVehiculos.getScene().getWindow());
            modalStage.setScene(new Scene(root));
            modalStage.showAndWait();

            cargarDatosDesdeRepositorio();
        } catch (IOException e) {
            e.printStackTrace();
            mostrarAlerta(Alert.AlertType.ERROR, "Error de interfaz",
                    "No se pudo abrir la gestión de clientes: " + e.getMessage());
        }
    }

    @FXML
    private void onAvanzarEstado() {
        Vehiculo seleccionado = tblVehiculos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            return;
        }
        try {
            EstadoVehiculo siguiente = seleccionado.getEstado().siguienteEstado();
            boolean actualizado = vehiculoRepository.actualizarEstado(seleccionado.getIdVehiculo(), siguiente);
            if (actualizado) {
                cargarDatosDesdeRepositorio();
            } else {
                mostrarAlerta(Alert.AlertType.WARNING, "Sin cambios", "No se pudo actualizar el estado del vehículo.");
            }
        } catch (IllegalStateException | IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Cambio de estado no válido", e.getMessage());
        }
    }

    @FXML
    private void onEliminarVehiculo() {
        Vehiculo seleccionado = tblVehiculos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            return;
        }

        Alert confirmacion = new Alert(
                Alert.AlertType.CONFIRMATION,
                "¿Seguro que deseas eliminar el vehículo " + seleccionado.getCodigoUnico() + "?",
                ButtonType.YES,
                ButtonType.NO
        );
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.YES) {
            try {
                boolean eliminado = vehiculoRepository.eliminarVehiculo(seleccionado.getIdVehiculo());
                if (eliminado) {
                    cargarDatosDesdeRepositorio();
                } else {
                    mostrarAlerta(Alert.AlertType.WARNING, "No eliminado", "No se encontró el registro en la base de datos.");
                }
            } catch (IllegalStateException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar", e.getMessage());
            }
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}