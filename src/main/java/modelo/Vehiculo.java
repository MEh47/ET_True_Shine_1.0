package modelo;

public abstract class Vehiculo implements CalculablerServicio {
    public static final String PATRON_CODIGO = "^[A-Z]{2}-[0-9]{4}$";
    public static final int ANIO_MIN = 1990;
    public static final int ANIO_MAX = 2026;
    public static final int PUERTAS_MIN = 2;
    public static final int PUERTAS_MAX = 4;

    private int idVehiculo;
    private int idCliente;
    private String codigoUnico;
    private TipoVehiculo tipoVehiculo;
    private String modelo;
    private int anio;
    private TipoServicio tipoServicio;
    private int cantidadPuertas;
    private EstadoVehiculo estado;
    private int valorCalculado;

    protected Vehiculo(
            int idVehiculo,
            int idCliente,
            String codigoUnico,
            TipoVehiculo tipoVehiculo,
            String modelo,
            int anio,
            TipoServicio tipoServicio,
            int cantidadPuertas,
            EstadoVehiculo estado
    ) {
        this.idVehiculo = idVehiculo;
        setIdCliente(idCliente);
        setCodigoUnico(codigoUnico);
        setTipoVehiculo(tipoVehiculo);
        setModelo(modelo);
        setAnio(anio);
        setTipoServicio(tipoServicio);
        setCantidadPuertas(cantidadPuertas);
        setEstado(estado != null ? estado : EstadoVehiculo.INGRESADO);
        recalcularValor();
    }

    public abstract TipoVehiculo getTipoEsperado();

    public void recalcularValor() {
        this.valorCalculado = calcularValorServicio();
    }

    @Override
    public int calcularCostoFinal() {
        return calcularCostoFinal(0.0);
    }

    @Override
    public int calcularCostoFinal(double porcentajeDescuento) {
        if (porcentajeDescuento < 0 || porcentajeDescuento > 100) {
            throw new IllegalArgumentException("El porcentaje de descuento debe estar entre 0 y 100.");
        }
        int base = calcularValorServicio();
        double montoFinal = base * (1.0 - (porcentajeDescuento / 100.0));
        return (int) Math.round(montoFinal);
    }

    public int getIdVehiculo() {
        return idVehiculo;
    }

    public void setIdVehiculo(int idVehiculo) {
        this.idVehiculo = idVehiculo;
    }

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        if (idCliente <= 0) {
            throw new IllegalArgumentException("Debes asociar el vehículo a un cliente válido.");
        }
        this.idCliente = idCliente;
    }

    public String getCodigoUnico() {
        return codigoUnico;
    }

    public void setCodigoUnico(String codigoUnico) {
        if (codigoUnico == null || !codigoUnico.trim().matches(PATRON_CODIGO)) {
            throw new IllegalArgumentException(
                    "El código único debe tener el formato AA-0000 (dos mayúsculas, guion y cuatro dígitos)."
            );
        }
        this.codigoUnico = codigoUnico.trim();
    }

    public TipoVehiculo getTipoVehiculo() {
        return tipoVehiculo;
    }

    public void setTipoVehiculo(TipoVehiculo tipoVehiculo) {
        if (tipoVehiculo == null) {
            throw new IllegalArgumentException("El tipo de vehículo es obligatorio.");
        }
        if (tipoVehiculo != getTipoEsperado()) {
            throw new IllegalArgumentException(
                    "Tipo incompatible: se esperaba " + getTipoEsperado() + " pero se recibió " + tipoVehiculo
            );
        }
        this.tipoVehiculo = tipoVehiculo;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        if (modelo == null || modelo.trim().isEmpty()) {
            throw new IllegalArgumentException("El modelo del vehículo es obligatorio.");
        }
        this.modelo = modelo.trim();
        recalcularValor();
    }

    public int getAnio() {
        return anio;
    }

    public void setAnio(int anio) {
        if (anio < ANIO_MIN || anio > ANIO_MAX) {
            throw new IllegalArgumentException(
                    "El año debe estar entre " + ANIO_MIN + " y " + ANIO_MAX + "."
            );
        }
        this.anio = anio;
    }

    public TipoServicio getTipoServicio() {
        return tipoServicio;
    }

    public void setTipoServicio(TipoServicio tipoServicio) {
        if (tipoServicio == null) {
            throw new IllegalArgumentException("El tipo de servicio es obligatorio.");
        }
        this.tipoServicio = tipoServicio;
        recalcularValor();
    }

    public int getCantidadPuertas() {
        return cantidadPuertas;
    }

    public void setCantidadPuertas(int cantidadPuertas) {
        if (cantidadPuertas < PUERTAS_MIN || cantidadPuertas > PUERTAS_MAX) {
            throw new IllegalArgumentException(
                    "La cantidad de puertas debe estar entre " + PUERTAS_MIN + " y " + PUERTAS_MAX + "."
            );
        }
        this.cantidadPuertas = cantidadPuertas;
        recalcularValor();
    }

    public EstadoVehiculo getEstado() {
        return estado;
    }

    public void setEstado(EstadoVehiculo estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado del vehículo es obligatorio.");
        }
        this.estado = estado;
    }

    public int getValorCalculado() {
        return valorCalculado;
    }

    public void setValorCalculado(int valorCalculado) {
        if (valorCalculado < 0) {
            throw new IllegalArgumentException("El valor calculado no puede ser negativo.");
        }
        this.valorCalculado = valorCalculado;
    }
}

