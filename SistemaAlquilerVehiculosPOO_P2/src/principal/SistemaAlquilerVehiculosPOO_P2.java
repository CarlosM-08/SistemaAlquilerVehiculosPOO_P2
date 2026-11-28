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
import servicio.GestorAlquileres;

public class SistemaAlquilerVehiculosPOO_P2 {

    public static void main(String[] args) {

        System.out.println("======================================");
        System.out.println(" SISTEMA DE ALQUILER DE VEHICULOS");
        System.out.println(" PRUEBAS FUNCIONALES Y VALIDACIONES");
        System.out.println("======================================");

        // CREAR EL GESTOR DEL SISTEMA
        GestorAlquileres gestor = new GestorAlquileres();

        // ==========================================
        // PRUEBA 1: REGISTRAR VEHICULOS
        // ==========================================
        Vehiculo vehiculo1 = new VehiculoEconomico("Toyota Corolla", 30.00, true);
        Vehiculo vehiculo2 = new VehiculoSUV("Toyota RAV4", 50.00, true);
        Vehiculo vehiculo3 = new VehiculoPickup("Toyota Hilux", 55.00, true);

        gestor.registrarVehiculo(vehiculo1);
        gestor.registrarVehiculo(vehiculo2);
        gestor.registrarVehiculo(vehiculo3);

        System.out.println("\n===== PRUEBA 1: CATALOGO DE VEHICULOS =====");

        for (Vehiculo vehiculo : gestor.obtenerVehiculos()) {
            System.out.println(
                    vehiculo.getModelo()
                    + " - " + vehiculo.getCategoria()
                    + " - $" + vehiculo.getTarifaDiaria()
                    + " - Disponible: " + vehiculo.isDisponible()
            );
        }

        // ==========================================
        // PRUEBA 2: REGISTRAR Y BUSCAR CLIENTE
        // ==========================================
        Cliente cliente1 = new Cliente(
                "Carlos", 37, "0801198900000", "LIC001"
        );

        gestor.registrarCliente(cliente1);

        Cliente clienteEncontrado = gestor.buscarCliente("0801198900000");

        System.out.println("\n===== PRUEBA 2: REGISTRO Y BUSQUEDA =====");

        if (clienteEncontrado != null) {
            System.out.println("Cliente encontrado: "
                    + clienteEncontrado.getNombre());
        } else {
            System.out.println("Cliente no encontrado.");
        }

        // ==========================================
        // PRUEBA 3: IDENTIDAD DUPLICADA
        // ==========================================
        System.out.println("\n===== PRUEBA 3: IDENTIDAD DUPLICADA =====");

        try {
            Cliente clienteDuplicado = new Cliente(
                    "Pedro", 25, "0801198900000", "LIC002"
            );

            gestor.registrarCliente(clienteDuplicado);

            System.out.println("ERROR: Se permitio registrar una identidad duplicada.");

        } catch (IllegalArgumentException e) {
            System.out.println("VALIDACION CORRECTA: " + e.getMessage());
        }

        // ==========================================
        // PRUEBA 4: REGISTRAR ALQUILER
        // ==========================================
        System.out.println("\n===== PRUEBA 4: REGISTRAR ALQUILER =====");

        System.out.println("Disponibilidad inicial: "
                + vehiculo1.isDisponible());

        Alquiler alquiler1 = gestor.registrarAlquiler(
                cliente1, vehiculo1, 3
        );

        System.out.println("Cliente: "
                + alquiler1.getCliente().getNombre());

        System.out.println("Vehiculo: "
                + alquiler1.getVehiculo().getModelo());

        System.out.println("Dias alquilados: "
                + alquiler1.getDias());

        System.out.println("Total: $"
                + alquiler1.getTotal());

        System.out.println("Fecha de alquiler: "
                + alquiler1.getFechaAlquiler());

        System.out.println("Fecha de devolucion: "
                + alquiler1.getFechaDevolucion());

        System.out.println("Alquiler activo: "
                + alquiler1.isActivo());

        System.out.println("Vehiculo disponible: "
                + vehiculo1.isDisponible());

        // ==========================================
        // PRUEBA 5: VEHICULO NO DISPONIBLE
        // ==========================================
        System.out.println("\n===== PRUEBA 5: VEHICULO NO DISPONIBLE =====");

        try {
            gestor.registrarAlquiler(cliente1, vehiculo1, 2);

            System.out.println("ERROR: Se permitio alquilar un vehiculo ocupado.");

        } catch (IllegalArgumentException e) {
            System.out.println("VALIDACION CORRECTA: " + e.getMessage());
        }

        // ==========================================
        // PRUEBA 6: DIAS INVALIDOS
        // ==========================================
        System.out.println("\n===== PRUEBA 6: DIAS INVALIDOS =====");

        try {
            gestor.registrarAlquiler(cliente1, vehiculo2, 0);

            System.out.println("ERROR: Se permitio registrar cero dias.");

        } catch (IllegalArgumentException e) {
            System.out.println("VALIDACION CORRECTA: " + e.getMessage());
        }

        // VERIFICAR QUE EL VEHICULO SIGA DISPONIBLE
        System.out.println("Toyota RAV4 disponible: "
                + vehiculo2.isDisponible());

        // ==========================================
        // PRUEBA 7: ALQUILER NO REGISTRADO
        // ==========================================
        System.out.println("\n===== PRUEBA 7: ALQUILER NO REGISTRADO =====");

        // ESTE ALQUILER SE CREA FUERA DEL GESTOR
        Alquiler alquilerExterno = new Alquiler(
                cliente1, vehiculo3, 2
        );

        try {
            gestor.finalizarAlquiler(alquilerExterno);

            System.out.println("ERROR: Se finalizo un alquiler no registrado.");

        } catch (IllegalArgumentException e) {
            System.out.println("VALIDACION CORRECTA: " + e.getMessage());
        }

        // RESTAURAR EL VEHICULO DE LA PRUEBA
        alquilerExterno.finalizarAlquiler();

        // ==========================================
        // PRUEBA 8: CONSULTAR ALQUILERES
        // ==========================================
        System.out.println("\n===== PRUEBA 8: ALQUILERES REGISTRADOS =====");

        System.out.println("Total de alquileres: "
                + gestor.obtenerAlquileres().size());

        // ==========================================
        // PRUEBA 9: FINALIZAR ALQUILER
        // ==========================================
        System.out.println("\n===== PRUEBA 9: DEVOLUCION =====");

        gestor.finalizarAlquiler(alquiler1);

        System.out.println("Alquiler activo: "
                + alquiler1.isActivo());

        System.out.println("Toyota Corolla disponible: "
                + vehiculo1.isDisponible());

        // ==========================================
        // PRUEBA 10: ESTADO FINAL DEL CATALOGO
        // ==========================================
        System.out.println("\n===== PRUEBA 10: ESTADO FINAL =====");

        for (Vehiculo vehiculo : gestor.obtenerVehiculos()) {
            System.out.println(
                    vehiculo.getModelo()
                    + " - Disponible: " + vehiculo.isDisponible()
            );
        }

        System.out.println("\n======================================");
        System.out.println(" PRUEBAS FINALIZADAS");
        System.out.println("======================================");
    }
}
