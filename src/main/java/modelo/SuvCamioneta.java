package modelo;

public class SuvCamioneta extends Vehiculo{
    public static final int TARIFA_BASE = 45000;
    public static final int RECARGO_NORMAL = 6000;
    public static final int RECARGO_INTENSO = 12000;
    public static final int RECARGO_INTERNO = 5000;

    public SuvCamioneta(
            int idVehiculo,
            int idCliente,
            String codigoUnico,
            String modelo,
            int anio,
            TipoServicio tipoServicio,
            int cantidadPuertas,
            EstadoVehiculo estado
    ) {
        super(
                idVehiculo,
                idCliente,
                codigoUnico,
                TipoVehiculo.SUV_CAMIONETA,
                modelo,
                anio,
                tipoServicio,
                cantidadPuertas,
                estado
        );
    }

    @Override
    public TipoVehiculo getTipoEsperado() {
        return TipoVehiculo.SUV_CAMIONETA;
    }

    @Override
    public int calcularValorServicio() {
        int total = TARIFA_BASE;
        if (getTipoServicio() == TipoServicio.LAVADO_INTENSO) {
            total += RECARGO_INTENSO;
        } else if (getTipoServicio() == TipoServicio.LAVADO_INTERNO) {
            total += RECARGO_INTERNO;
        } else {
            total += RECARGO_NORMAL;
        }
        return total;
    }

    @Override
    public int calcularCostoFinal() {
        return 0;
    }
}

