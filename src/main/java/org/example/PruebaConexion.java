package org.example;

import Dao.VehiculoDAOImpl;
import modelo.Vehiculo;
import Repository.VehiculoRepository;
import java.util.List;

public class PruebaConexion {
    public static void main(String[] args) {
        VehiculoRepository repo = new VehiculoRepository(new VehiculoDAOImpl());
        List<Vehiculo> vehiculos = repo.listarVehiculos();

        System.out.println("Conexión exitosa. Vehículos recuperados: " + vehiculos.size());
        for (Vehiculo v : vehiculos) {
            System.out.println(
                    v.getCodigoUnico() + " | " +
                            v.getTipoVehiculo() + " | " +
                            v.getModelo() + " | $" +
                            v.getValorCalculado()
            );
        }
    }
}