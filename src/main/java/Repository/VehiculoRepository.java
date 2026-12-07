package Repository;

import Dao.VehiculoDao;
import modelo.EstadoVehiculo;
import modelo.TipoVehiculo;
import modelo.Vehiculo;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class VehiculoRepository {
    private final VehiculoDao vehiculoDao;

    public VehiculoRepository(VehiculoDao vehiculoDAO) {
        if (vehiculoDAO == null) {
            throw new IllegalArgumentException("El VehiculoDAO no puede ser nulo.");
        }
        this.vehiculoDao = vehiculoDAO;
    }

    public boolean registrarVehiculo(Vehiculo vehiculo) {
        try {
            return vehiculoDao.insertar(vehiculo);
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo registrar el vehículo: " + e.getMessage(), e);
        }
    }

    public boolean actualizarVehiculo(Vehiculo vehiculo) {
        try {
            return vehiculoDao.actualizar(vehiculo);
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo actualizar el vehículo: " + e.getMessage(), e);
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