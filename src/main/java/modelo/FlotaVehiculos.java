package modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class FlotaVehiculos {
    private final List<Vehiculo> vehiculos = new ArrayList<>();

    public void agregar(Vehiculo vehiculo) {
        if (vehiculo == null) {
            throw new IllegalArgumentException("El vehículo no puede ser nulo.");
        }
        vehiculos.add(vehiculo);
    }

    public boolean eliminarPorCodigo(String codigoUnico) {
        if (codigoUnico == null || codigoUnico.isBlank()) {
            return false;
        }
        return vehiculos.removeIf(v -> v.getCodigoUnico().equalsIgnoreCase(codigoUnico.trim()));
    }

    public Optional<Vehiculo> buscarPorCodigo(String codigoUnico) {
        if (codigoUnico == null || codigoUnico.isBlank()) {
            return Optional.empty();
        }
        for (Vehiculo v : vehiculos) {
            if (v.getCodigoUnico().equalsIgnoreCase(codigoUnico.trim())) {
                return Optional.of(v);
            }
        }
        return Optional.empty();
    }

    public List<Vehiculo> filtrarPorTipo(TipoVehiculo tipo) {
        List<Vehiculo> resultado = new ArrayList<>();
        if (tipo == null) {
            resultado.addAll(vehiculos);
            return resultado;
        }
        for (Vehiculo v : vehiculos) {
            if (v.getTipoVehiculo() == tipo) {
                resultado.add(v);
            }
        }
        return resultado;
    }

    public int calcularSumaValores() {
        int total = 0;
        for (Vehiculo v : vehiculos) {
            total += v.getValorCalculado();
        }
        return total;
    }

    public int cantidad() {
        return vehiculos.size();
    }

    public List<Vehiculo> obtenerTodos() {
        return Collections.unmodifiableList(vehiculos);
    }
}

