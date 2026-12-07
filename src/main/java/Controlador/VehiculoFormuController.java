package Controlador;

import Repository.ClienteRepository;
import Repository.VehiculoRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import modelo.Cliente;
import modelo.EstadoVehiculo;
import modelo.Sedan;
import modelo.SuvCamioneta;
import modelo.TipoServicio;
import modelo.TipoVehiculo;
import modelo.Vehiculo;

import java.time.Year;

public class VehiculoFormuController {

    private static final int ID_CLIENTE_PREVIEW = 1;

    @FXML private Label lblTitulo;
    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<TipoVehiculo> cmbTipo;
    @FXML private TextField txtModelo;
    @FXML private Spinner<Integer> spnAnio;
    @FXML private Spinner<Integer> spnPuertas;
    @FXML private ComboBox<TipoServicio> cmbServicio;
    @FXML private ComboBox<EstadoVehiculo> cmbEstado;
    @FXML private Label lblValorCalculado;
    @FXML private Label lblError;
    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;

    private VehiculoRepository vehiculoRepository;
    private ClienteRepository clienteRepository;
    private Vehiculo vehiculoEnEdicion;
    private boolean guardadoExitoso = false;

    @FXML
    public void initialize() {
        cmbTipo.getItems().setAll(TipoVehiculo.values());
        cmbServicio.getItems().setAll(TipoServicio.values());
        cmbEstado.getItems().setAll(EstadoVehiculo.values());

        int anioInicial = Math.min(Math.max(Year.now().getValue(), Vehiculo.ANIO_MIN), Vehiculo.ANIO_MAX);
        spnAnio.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(
                Vehiculo.ANIO_MIN, Vehiculo.ANIO_MAX, anioInicial));
        spnPuertas.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(
                Vehiculo.PUERTAS_MIN, Vehiculo.PUERTAS_MAX, 4));
        configurarCommitSpinner(spnAnio);
        configurarCommitSpinner(spnPuertas);

        cmbTipo.setValue(TipoVehiculo.SEDAN);
        cmbServicio.setValue(TipoServicio.LAVADO_NORMAL);
        cmbEstado.setValue(EstadoVehiculo.INGRESADO);

        cmbTipo.valueProperty().addListener((obs, o, n) -> actualizarPreviewPrecio());
        cmbServicio.valueProperty().addListener((obs, o, n) -> actualizarPreviewPrecio());

        actualizarPreviewPrecio();
    }
    
    private void configurarCommitSpinner(Spinner<Integer> spinner) {
        spinner.getEditor().focusedProperty().addListener((obs, eraFocus, esFocus) -> {
            if (!esFocus) {
                confirmarSpinner(spinner);
            }
        });
    }

    private void confirmarSpinner(Spinner<Integer> spinner) {
        String texto = spinner.getEditor().getText();
        try {
            spinner.getValueFactory().setValue(Integer.parseInt(texto.trim()));
        } catch (NumberFormatException | NullPointerException e) {
            spinner.getEditor().setText(String.valueOf(spinner.getValue()));
        }
    }

    public void setVehiculoRepository(VehiculoRepository vehiculoRepository) {
        this.vehiculoRepository = vehiculoRepository;
    }

    public void setClienteRepository(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
        try {
            cmbCliente.getItems().setAll(clienteRepository.listarClientes());
            if (cmbCliente.getItems().isEmpty()) {
                lblError.setText("No hay clientes registrados. Crea uno primero con el botón \"Clientes\".");
            }
        } catch (IllegalStateException e) {
            lblError.setText(e.getMessage());
        }
    }

    public void cargarVehiculoParaEdicion(Vehiculo vehiculo) {
        this.vehiculoEnEdicion = vehiculo;
        lblTitulo.setText("Editar Vehículo — " + vehiculo.getCodigoUnico());

        cmbCliente.getItems().stream()
                .filter(c -> c.getIdCliente() == vehiculo.getIdCliente())
                .findFirst()
                .ifPresent(cmbCliente::setValue);

        txtCodigo.setText(vehiculo.getCodigoUnico());
        txtCodigo.setDisable(true);
        cmbTipo.setValue(vehiculo.getTipoVehiculo());
        txtModelo.setText(vehiculo.getModelo());
        spnAnio.getValueFactory().setValue(vehiculo.getAnio());
        spnPuertas.getValueFactory().setValue(vehiculo.getCantidadPuertas());
        cmbServicio.setValue(vehiculo.getTipoServicio());
        cmbEstado.setValue(vehiculo.getEstado());

        actualizarPreviewPrecio();
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    private Vehiculo crearInstanciaVehiculo(
            int idVehiculo,
            int idCliente,
            String codigo,
            TipoVehiculo tipo,
            String modeloVehiculo,
            int anio,
            TipoServicio servicio,
            int puertas,
            EstadoVehiculo estado
    ) {
        return switch (tipo) {
            case SEDAN -> new Sedan(
                    idVehiculo,
                    idCliente,
                    codigo,
                    modeloVehiculo,
                    anio,
                    servicio,
                    puertas,
                    estado
            );
            case SUV_CAMIONETA -> new SuvCamioneta(
                    idVehiculo,
                    idCliente,
                    codigo,
                    modeloVehiculo,
                    anio,
                    servicio,
                    puertas,
                    estado
            );
            default -> throw new IllegalArgumentException("Tipo de vehículo no soportado: " + tipo);
        };
    }

    private void actualizarPreviewPrecio() {
        TipoVehiculo tipo = cmbTipo.getValue();
        TipoServicio servicio = cmbServicio.getValue();
        if (tipo == null || servicio == null) {
            lblValorCalculado.setText("$0");
            return;
        }
        try {
            Vehiculo temp = crearInstanciaVehiculo(
                    0,
                    ID_CLIENTE_PREVIEW,
                    "AA-0000",
                    tipo,
                    "ModeloBase",
                    Year.now().getValue(),
                    servicio,
                    4,
                    EstadoVehiculo.INGRESADO
            );
            lblValorCalculado.setText("$" + temp.getValorCalculado());
        } catch (Exception e) {
            lblValorCalculado.setText("$0");
        }
    }

    @FXML
    private void onGuardar() {
        lblError.setText("");
        confirmarSpinner(spnAnio);
        confirmarSpinner(spnPuertas);

        if (vehiculoRepository == null) {
            lblError.setText("Error interno: el repositorio no fue inicializado.");
            return;
        }

        String codigo = txtCodigo.getText() == null ? "" : txtCodigo.getText().trim().toUpperCase();
        String modelo = txtModelo.getText() == null ? "" : txtModelo.getText().trim();
        Cliente cliente = cmbCliente.getValue();
        TipoVehiculo tipo = cmbTipo.getValue();
        TipoServicio servicio = cmbServicio.getValue();
        EstadoVehiculo estado = cmbEstado.getValue();
        Integer anio = spnAnio.getValue();
        Integer puertas = spnPuertas.getValue();

        if (cliente == null) {
            lblError.setText("Selecciona el cliente dueño del vehículo.");
            return;
        }
        if (!codigo.matches("^[A-Z]{2}-\\d{4}$")) {
            lblError.setText("El código debe tener el formato AA-0000 (ej: BD-6723).");
            return;
        }
        if (modelo.isEmpty()) {
            lblError.setText("Debes ingresar el modelo del vehículo.");
            return;
        }
        if (tipo == null || servicio == null || estado == null || anio == null || puertas == null) {
            lblError.setText("Completa todos los campos obligatorios.");
            return;
        }

        try {
            if (vehiculoEnEdicion == null) {
                Vehiculo nuevo = crearInstanciaVehiculo(
                        0,
                        cliente.getIdCliente(),
                        codigo,
                        tipo,
                        modelo,
                        anio,
                        servicio,
                        puertas,
                        estado
                );
                vehiculoRepository.registrarVehiculo(nuevo);
            } else {
                int idActual = vehiculoEnEdicion.getIdVehiculo();
                Vehiculo actualizado = crearInstanciaVehiculo(
                        idActual,
                        cliente.getIdCliente(),
                        vehiculoEnEdicion.getCodigoUnico(),
                        tipo,
                        modelo,
                        anio,
                        servicio,
                        puertas,
                        estado
                );
                actualizado.recalcularValor();
                vehiculoRepository.actualizarVehiculo(actualizado);
            }

            guardadoExitoso = true;
            cerrarVentana();
        } catch (IllegalArgumentException | IllegalStateException e) {
            e.printStackTrace();
            lblError.setText(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            lblError.setText("Error inesperado: " + e);
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) btnCancelar.getScene().getWindow();
        stage.close();
    }
}