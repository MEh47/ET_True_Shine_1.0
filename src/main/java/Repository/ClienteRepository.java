package Repository;

import Dao.ClienteDao;
import modelo.Cliente;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class ClienteRepository {
    private final ClienteDao clienteDao;

    public ClienteRepository(ClienteDao clienteDao) {
        if (clienteDao == null) {
            throw new IllegalArgumentException("El ClienteDao no puede ser nulo.");
        }
        this.clienteDao = clienteDao;
    }

    public boolean registrarCliente(Cliente cliente) {
        try {
            return clienteDao.insertar(cliente);
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo registrar el cliente en la base de datos: " + e.getMessage(), e);
        }
    }

    public boolean actualizarCliente(Cliente cliente) {
        try {
            return clienteDao.actualizar(cliente);
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo actualizar el cliente: " + e.getMessage(), e);
        }
    }

    public boolean eliminarCliente(int idCliente) {
        try {
            return clienteDao.eliminar(idCliente);
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo eliminar el cliente (puede tener vehículos asociados): " + e.getMessage(), e);
        }
    }

    public Optional<Cliente> buscarPorId(int idCliente) {
        try {
            return clienteDao.buscarPorId(idCliente);
        } catch (SQLException e) {
            throw new IllegalStateException("Error al buscar cliente por ID: " + e.getMessage(), e);
        }
    }

    public Optional<Cliente> buscarPorRut(String rut) {
        try {
            return clienteDao.buscarPorRut(rut);
        } catch (SQLException e) {
            throw new IllegalStateException("Error al buscar cliente por RUT: " + e.getMessage(), e);
        }
    }

    public List<Cliente> listarClientes() {
        try {
            return clienteDao.listarTodos();
        } catch (SQLException e) {
            throw new IllegalStateException("Error al listar clientes: " + e.getMessage(), e);
        }
    }
}