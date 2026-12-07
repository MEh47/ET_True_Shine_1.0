package modelo;

public enum EstadoVehiculo {
    INGRESADO,
    EN_LAVADO_PULIDO,
    LISTO_PARA_ENTREGA,
    ENTREGADO;

    public EstadoVehiculo siguienteEstado() {
        int idx = this.ordinal();
        if (idx + 1 >= values().length) {
            throw new IllegalStateException("El vehículo ya se encuentra en el último estado: " + this);
        }
        return values()[idx + 1];
    }
}