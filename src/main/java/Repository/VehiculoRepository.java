package Repository;

import Dao.VehiculoDao;
import modelo.EstadoVehiculo;
import modelo.TipoVehiculo;
import modelo.Vehiculo;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class VehiculoRepository {
    public static final int MAX_ACTIVOS_POR_CLIENTE = 3;   // R2
    public static final int CAPACIDAD_SEDAN = 8;           // R3
    public static final int CAPACIDAD_SUV = 6;             // R3
    /** Un cliente es fiel si tiene MÁS de este número de vehículos ingresados (es decir, 3 o más). */
    public static final int VEHICULOS_PARA_FIDELIDAD = 2;
    public static final double DESCUENTO_FIDELIDAD = 10.0; // porcentaje

    private final VehiculoDao vehiculoDao;

    public VehiculoRepository(VehiculoDao vehiculoDAO) {
        if (vehiculoDAO == null) {
            throw new IllegalArgumentException("El VehiculoDAO no puede ser nulo.");
        }
        this.vehiculoDao = vehiculoDAO;
    }

    public boolean registrarVehiculo(Vehiculo vehiculo) {
        validarLimites(vehiculo, null);
        try {
            return vehiculoDao.insertar(vehiculo);
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo registrar el vehículo: " + e.getMessage(), e);
        }
    }

    public boolean actualizarVehiculo(Vehiculo vehiculo) {
        validarLimites(vehiculo, buscarPorId(vehiculo.getIdVehiculo()).orElse(null));
        try {
            return vehiculoDao.actualizar(vehiculo);
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo actualizar el vehículo: " + e.getMessage(), e);
        }
    }

    /**
     * R2: máximo 3 vehículos activos por cliente.
     * R3: capacidad de la sucursal 8 sedán y 6 SUV/camioneta.
     * Solo cuentan los vehículos que no están en estado ENTREGADO.
     * @param anterior versión guardada del vehículo (null si es nuevo), para no contarlo dos veces.
     */
    private void validarLimites(Vehiculo nuevo, Vehiculo anterior) {
        if (nuevo.getEstado() == EstadoVehiculo.ENTREGADO) {
            return;
        }
        boolean activoAntes = anterior != null && anterior.getEstado() != EstadoVehiculo.ENTREGADO;

        int activosCliente = contarActivosPorCliente(nuevo.getIdCliente());
        if (activoAntes && anterior.getIdCliente() == nuevo.getIdCliente()) {
            activosCliente--;
        }
        if (activosCliente >= MAX_ACTIVOS_POR_CLIENTE) {
            throw new IllegalStateException("El cliente ya tiene " + MAX_ACTIVOS_POR_CLIENTE
                    + " vehículos activos (máximo permitido). Entrega alguno antes de ingresar otro.");
        }

        int capacidad = nuevo.getTipoVehiculo() == TipoVehiculo.SEDAN ? CAPACIDAD_SEDAN : CAPACIDAD_SUV;
        int ocupados = contarNoEntregadosPorTipo(nuevo.getTipoVehiculo());
        if (activoAntes && anterior.getTipoVehiculo() == nuevo.getTipoVehiculo()) {
            ocupados--;
        }
        if (ocupados >= capacidad) {
            throw new IllegalStateException("La sucursal alcanzó su capacidad máxima para "
                    + nuevo.getTipoVehiculo() + " (" + capacidad + " vehículos sin entregar).");
        }
    }

    public boolean eliminarVehiculo(int idVehiculo) {
        try {
            return vehiculoDao.eliminar(idVehiculo);
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo eliminar el vehículo: " + e.getMessage(), e);
        }
    }

    public Optional<Vehiculo> buscarPorId(int idVehiculo) {
        try {
            return vehiculoDao.buscarPorId(idVehiculo);
        } catch (SQLException e) {
            throw new IllegalStateException("Error al buscar vehículo por ID: " + e.getMessage(), e);
        }
    }

    public Optional<Vehiculo> buscarPorCodigo(String codigoUnico) {
        try {
            return vehiculoDao.buscarPorCodigo(codigoUnico);
        } catch (SQLException e) {
            throw new IllegalStateException("Error al buscar vehículo por código: " + e.getMessage(), e);
        }
    }

    public List<Vehiculo> listarVehiculos() {
        try {
            return vehiculoDao.listarTodos();
        } catch (SQLException e) {
            throw new IllegalStateException("Error al listar vehículos: " + e.getMessage(), e);
        }
    }

    public List<Vehiculo> buscarPorCriterio(String criterio) {
        try {
            return vehiculoDao.buscarPorCriterio(criterio);
        } catch (SQLException e) {
            throw new IllegalStateException("Error al buscar vehículos: " + e.getMessage(), e);
        }
    }

    public List<Vehiculo> filtrarPorTipo(TipoVehiculo tipo) {
        try {
            return vehiculoDao.filtrarPorTipo(tipo);
        } catch (SQLException e) {
            throw new IllegalStateException("Error al filtrar vehículos por tipo: " + e.getMessage(), e);
        }
    }

    public int contarActivosPorCliente(int idCliente) {
        try {
            return vehiculoDao.contarActivosPorCliente(idCliente);
        } catch (SQLException e) {
            throw new IllegalStateException("Error al contar vehículos activos del cliente: " + e.getMessage(), e);
        }
    }

    public int contarTotalPorCliente(int idCliente) {
        try {
            return vehiculoDao.contarTotalPorCliente(idCliente);
        } catch (SQLException e) {
            throw new IllegalStateException("Error al contar vehículos del cliente: " + e.getMessage(), e);
        }
    }

    /** Cliente fiel: tiene más de 2 vehículos ingresados (en cualquier estado). */
    public boolean esClienteFiel(int idCliente) {
        return contarTotalPorCliente(idCliente) > VEHICULOS_PARA_FIDELIDAD;
    }

    public int contarNoEntregadosPorTipo(TipoVehiculo tipo) {
        try {
            return vehiculoDao.contarNoEntregadosPorTipo(tipo);
        } catch (SQLException e) {
            throw new IllegalStateException("Error al contar vehículos por tipo: " + e.getMessage(), e);
        }
    }

    public boolean actualizarEstado(int idVehiculo, EstadoVehiculo nuevoEstado) {
        try {
            return vehiculoDao.actualizarEstado(idVehiculo, nuevoEstado);
        } catch (SQLException e) {
            throw new IllegalStateException("Error al actualizar el estado del vehículo: " + e.getMessage(), e);
        }
    }
}