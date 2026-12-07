package Dao;

import modelo.Cliente;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface ClienteDao {
    boolean insertar(Cliente cliente) throws SQLException;
    boolean actualizar(Cliente cliente) throws SQLException;
    boolean eliminar(int idCliente) throws SQLException;
    Optional<Cliente> buscarPorId(int idCliente) throws SQLException;
    Optional<Cliente> buscarPorRut(String rut) throws SQLException;
    List<Cliente> listarTodos() throws SQLException;
}
