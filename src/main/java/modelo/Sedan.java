package modelo;

public class Sedan extends Vehiculo{
    @Override
    public int calcularCostoFinal() {
        return 0;
    }

    public static final int TARIFA_BASE = 35000;
    public static final int RECARGO_NORMAL = 5000;
    public static final int RECARGO_INTENSO = 10000;
    public static final int RECARGO_INTERNO = 5000;

    public Sedan(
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
                TipoVehiculo.SEDAN,
                modelo,
                anio,
                tipoServicio,
                cantidadPuertas,
                estado
        );
    }

    @Override
    public TipoVehiculo getTipoEsperado() {
        return TipoVehiculo.SEDAN;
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
}

