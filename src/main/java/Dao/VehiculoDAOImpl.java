package Dao;

import Coneccion.ConexionBD;
import modelo.EstadoVehiculo;
import modelo.Sedan;
import modelo.SuvCamioneta;
import modelo.TipoServicio;
import modelo.TipoVehiculo;
import modelo.Vehiculo;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class VehiculoDAOImpl implements VehiculoDao {

    private static final String BASE_SELECT =
            "SELECT id_vehiculo, id_cliente, codigo_unico, tipo_vehiculo, modelo, anio, " +
                    "tipo_servicio, cantidad_puertas, valor_calculado, estado " +
                    "FROM vehiculos ";

    @Override
    public boolean insertar(Vehiculo vehiculo) throws SQLException {
        String sql = "INSERT INTO vehiculos (" +
                "id_cliente, codigo_unico, tipo_vehiculo, modelo, anio, " +
                "tipo_servicio, cantidad_puertas, valor_calculado, estado" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, vehiculo.getIdCliente());
            ps.setString(2, vehiculo.getCodigoUnico());
            ps.setString(3, vehiculo.getTipoVehiculo().name());
            ps.setString(4, vehiculo.getModelo());
            ps.setInt(5, vehiculo.getAnio());
            ps.setString(6, vehiculo.getTipoServicio().name());
            ps.setInt(7, vehiculo.getCantidadPuertas());
            ps.setInt(8, vehiculo.getValorCalculado());
            ps.setString(9, vehiculo.getEstado().name());

            int filas = ps.executeUpdate();
            if (filas > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        vehiculo.setIdVehiculo(keys.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    @Override
    public boolean actualizar(Vehiculo vehiculo) throws SQLException {
        String sql = "UPDATE vehiculos SET " +
                "id_cliente = ?, tipo_vehiculo = ?, modelo = ?, anio = ?, " +
                "tipo_servicio = ?, cantidad_puertas = ?, valor_calculado = ?, estado = ? " +
                "WHERE id_vehiculo = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, vehiculo.getIdCliente());
            ps.setString(2, vehiculo.getTipoVehiculo().name());
            ps.setString(3, vehiculo.getModelo());
            ps.setInt(4, vehiculo.getAnio());
            ps.setString(5, vehiculo.getTipoServicio().name());
            ps.setInt(6, vehiculo.getCantidadPuertas());
            ps.setInt(7, vehiculo.getValorCalculado());
            ps.setString(8, vehiculo.getEstado().name());
            ps.setInt(9, vehiculo.getIdVehiculo());

            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminar(int idVehiculo) throws SQLException {
        String sql = "DELETE FROM vehiculos WHERE id_vehiculo = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idVehiculo);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Optional<Vehiculo> buscarPorId(int idVehiculo) throws SQLException {
        String sql = BASE_SELECT + "WHERE id_vehiculo = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idVehiculo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearVehiculo(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public Optional<Vehiculo> buscarPorCodigo(String codigoUnico) throws SQLException {
        String sql = BASE_SELECT + "WHERE codigo_unico = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigoUnico.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearVehiculo(rs));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Vehiculo> listarTodos() throws SQLException {
        String sql = BASE_SELECT + "ORDER BY id_vehiculo DESC";
        List<Vehiculo> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearVehiculo(rs));
            }
        }
        return lista;
    }

    @Override
    public List<Vehiculo> buscarPorCriterio(String criterio) throws SQLException {
        String sql = "SELECT v.id_vehiculo, v.id_cliente, v.codigo_unico, v.tipo_vehiculo, v.modelo, " +
                "v.anio, v.tipo_servicio, v.cantidad_puertas, v.valor_calculado, v.estado " +
                "FROM vehiculos v " +
                "INNER JOIN clientes c ON v.id_cliente = c.id_cliente " +
                "WHERE v.codigo_unico LIKE ? OR v.modelo LIKE ? OR c.rut LIKE ? OR c.nombre_completo LIKE ? " +
                "ORDER BY v.id_vehiculo DESC";

        String patron = "%" + (criterio == null ? "" : criterio.trim()) + "%";
        List<Vehiculo> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, patron);
            ps.setString(2, patron);
            ps.setString(3, patron);
            ps.setString(4, patron);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearVehiculo(rs));
                }
            }
        }
        return lista;
    }

    @Override
    public List<Vehiculo> filtrarPorTipo(TipoVehiculo tipo) throws SQLException {
        if (tipo == null) {
            return listarTodos();
        }
        String sql = BASE_SELECT + "WHERE tipo_vehiculo = ? ORDER BY id_vehiculo DESC";
        List<Vehiculo> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, tipo.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearVehiculo(rs));
                }
            }
        }
        return lista;
    }

    @Override
    public int contarActivosPorCliente(int idCliente) throws SQLException {
        String sql = "SELECT COUNT(*) FROM vehiculos WHERE id_cliente = ? AND estado <> 'ENTREGADO'";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    @Override
    public int contarTotalPorCliente(int idCliente) throws SQLException {
        String sql = "SELECT COUNT(*) FROM vehiculos WHERE id_cliente = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    @Override
    public int contarNoEntregadosPorTipo(TipoVehiculo tipo) throws SQLException {
        String sql = "SELECT COUNT(*) FROM vehiculos WHERE tipo_vehiculo = ? AND estado <> 'ENTREGADO'";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, tipo.name());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    @Override
    public boolean actualizarEstado(int idVehiculo, EstadoVehiculo nuevoEstado) throws SQLException {
        String sql = "UPDATE vehiculos SET estado = ? WHERE id_vehiculo = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nuevoEstado.name());
            ps.setInt(2, idVehiculo);
            return ps.executeUpdate() > 0;
        }
    }

    private Vehiculo mapearVehiculo(ResultSet rs) throws SQLException {
        int idVehiculo = rs.getInt("id_vehiculo");
        int idCliente = rs.getInt("id_cliente");
        String codigo = rs.getString("codigo_unico");
        TipoVehiculo tipo = TipoVehiculo.valueOf(rs.getString("tipo_vehiculo"));
        String modelo = rs.getString("modelo");
        int anio = rs.getInt("anio");
        TipoServicio servicio = TipoServicio.valueOf(rs.getString("tipo_servicio"));
        int puertas = rs.getInt("cantidad_puertas");
        int valorGuardado = rs.getInt("valor_calculado");
        EstadoVehiculo estado = EstadoVehiculo.valueOf(rs.getString("estado"));

        Vehiculo vehiculo;
        if (tipo == TipoVehiculo.SEDAN) {
            vehiculo = new Sedan(idVehiculo, idCliente, codigo, modelo, anio, servicio, puertas, estado);
        } else {
            vehiculo = new SuvCamioneta(idVehiculo, idCliente, codigo, modelo, anio, servicio, puertas, estado);
        }
        vehiculo.setValorCalculado(valorGuardado);
        return vehiculo;
    }
}