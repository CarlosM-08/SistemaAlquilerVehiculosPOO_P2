/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package principal;

import modelo.Cliente;
import modelo.Vehiculo;
import modelo.VehiculoEconomico;
import modelo.VehiculoSUV;
import modelo.VehiculoPickup;
import modelo.Alquiler;

/**
 *
 * @author cmu08_12mttuz
 */
public class SistemaAlquilerVehiculosPOO_P2 {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        // TODO code application logic here

        Vehiculo[] vehiculos = {
            new VehiculoEconomico("Toyota Corolla", 30.00, true),
            new VehiculoSUV("Toyota RAV4", 50.00, true),
            new VehiculoPickup("Toyota Hilux", 55.00, true)
        };

        for (Vehiculo vehiculo : vehiculos) {
            System.out.println(vehiculo.getModelo()
                    + " - " + vehiculo.getCategoria()
                    + " - $" + vehiculo.getTarifaDiaria());
        }

// PRUEBA DE REGISTRO DE ALQUILER
// Crear un cliente
        Cliente cliente1 = new Cliente(
                "Carlos",
                37,
                "0801198900000",
                "LIC001"
        );

// Crear un vehiculo
        Vehiculo vehiculo1 = new VehiculoEconomico(
                "Toyota Corolla",
                30.00,
                true
        );

// Consultar disponibilidad inicial
        System.out.println("Disponibilidad inicial: "
                + vehiculo1.isDisponible());

// Registrar un alquiler de tres dias
        Alquiler alquiler1 = new Alquiler(cliente1, vehiculo1, 3);

// Consultar disponibilidad despues del alquiler
        System.out.println("Disponibilidad despues del alquiler: "
                + vehiculo1.isDisponible());

// MOSTRAR INFORMACION DEL ALQUILER
        System.out.println("Cliente: "
                + alquiler1.getCliente().getNombre());

        System.out.println("Vehiculo: "
                + alquiler1.getVehiculo().getModelo());

        System.out.println("Dias alquilados: "
                + alquiler1.getDias());

        System.out.println("Total del alquiler: $"
                + alquiler1.getTotal());

        System.out.println("Fecha de devolucion: "
                + alquiler1.getFechaDevolucion());

// FINALIZAR ALQUILER
        alquiler1.finalizarAlquiler();

        System.out.println("Alquiler activo: "
                + alquiler1.isActivo());

        System.out.println("Disponibilidad despues de devolver: "
                + vehiculo1.isDisponible());

    }

}
