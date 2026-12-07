package Dao;

import modelo.EstadoVehiculo;
import modelo.TipoVehiculo;
import modelo.Vehiculo;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface VehiculoDao {
    boolean insertar(Vehiculo vehiculo) throws SQLException;
    boolean actualizar(Vehiculo vehiculo) throws SQLException;
    boolean eliminar(int idVehiculo) throws SQLException;
    Optional<Vehiculo> buscarPorId(int idVehiculo) throws SQLException;
    Optional<Vehiculo> buscarPorCodigo(String codigoUnico) throws SQLException;
    List<Vehiculo> listarTodos() throws SQLException;
    List<Vehiculo> buscarPorCriterio(String criterio) throws SQLException;
    List<Vehiculo> filtrarPorTipo(TipoVehiculo tipo) throws SQLException;
    int contarActivosPorCliente(int idCliente) throws SQLException;
    int contarTotalPorCliente(int idCliente) throws SQLException;
    int contarNoEntregadosPorTipo(TipoVehiculo tipo) throws SQLException;
    boolean actualizarEstado(int idVehiculo, EstadoVehiculo nuevoEstado) throws SQLException;
}

