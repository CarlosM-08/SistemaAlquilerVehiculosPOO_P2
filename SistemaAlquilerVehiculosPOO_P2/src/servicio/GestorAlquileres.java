/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package servicio;

import java.util.ArrayList;
import modelo.Cliente;
import modelo.Vehiculo;
import modelo.Alquiler;
import modelo.VehiculoEconomico;
import modelo.VehiculoSUV;
import modelo.VehiculoPickup;

/**
 *
 * @author cmu08_12mttuz
 */
public class GestorAlquileres {

    // LISTAS PARA ALMACENAR LOS REGISTROS DEL SISTEMA
    private ArrayList<Cliente> clientes;
    private ArrayList<Vehiculo> vehiculos;
    private ArrayList<Alquiler> alquileres;

    // CONSTRUCTOR
    public GestorAlquileres() {
        this.clientes = new ArrayList<>();
        this.vehiculos = new ArrayList<>();
        this.alquileres = new ArrayList<>();

        cargarCatalogoInicial();

    }

    // METODO PARA REGISTRAR CLIENTES
    public void registrarCliente(Cliente cliente) {

        // VALIDAR QUE EL CLIENTE EXISTA
        if (cliente == null) {
            throw new IllegalArgumentException("Debe proporcionar un cliente valido.");
        }

        // VALIDAR QUE LA IDENTIDAD NO ESTE REPETIDA
        for (int i = 0; i < clientes.size(); i++) {

            Cliente c = clientes.get(i);

            if (c.getIdentidad().equals(cliente.getIdentidad())) {
                throw new IllegalArgumentException("Ya existe un cliente registrado con esta identidad.");
            }
        }

        // AGREGAR CLIENTE A LA LISTA
        clientes.add(cliente);
    }

    // METODO PARA BUSCAR CLIENTES POR IDENTIDAD
    public Cliente buscarCliente(String identidad) {

        for (int i = 0; i < clientes.size(); i++) {

            Cliente cliente = clientes.get(i);

            if (cliente.getIdentidad().equals(identidad)) {
                return cliente;
            }
        }

        return null;
    }

    // METODO PARA OBTENER LOS CLIENTES REGISTRADOS
    public ArrayList<Cliente> obtenerClientes() {
        return new ArrayList<>(clientes);
    }

    // METODO PARA REGISTRAR VEHICULOS
    public void registrarVehiculo(Vehiculo vehiculo) {

        // VALIDAR QUE EL VEHICULO EXISTA
        if (vehiculo == null) {
            throw new IllegalArgumentException(
                    "Debe proporcionar un vehículo válido.");
        }

        // VALIDAR QUE EL VEHICULO NO ESTE REGISTRADO
        if (vehiculos.contains(vehiculo)) {
            throw new IllegalArgumentException(
                    "El vehículo ya se encuentra registrado.");
        }

        // AGREGAR VEHICULO A LA LISTA
        vehiculos.add(vehiculo);
    }

    // METODO PARA OBTENER LOS VEHICULOS REGISTRADOS
    public ArrayList<Vehiculo> obtenerVehiculos() {
        return new ArrayList<>(vehiculos);
    }

    // METODO PARA REGISTRAR ALQUILERES
    public Alquiler registrarAlquiler(Cliente cliente, Vehiculo vehiculo, int dias) {

        // VALIDAR QUE EL CLIENTE ESTE REGISTRADO
        if (cliente == null || !clientes.contains(cliente)) {
            throw new IllegalArgumentException(
                    "El cliente no se encuentra registrado.");
        }

        // VALIDAR QUE EL VEHICULO ESTE REGISTRADO
        if (vehiculo == null || !vehiculos.contains(vehiculo)) {
            throw new IllegalArgumentException(
                    "El vehículo no se encuentra registrado.");
        }

        // VALIDAR QUE EL VEHICULO NO TENGA UN ALQUILER ACTIVO
        for (Alquiler alquiler : alquileres) {
            if (alquiler.getVehiculo() == vehiculo && alquiler.isActivo()) {
                throw new IllegalArgumentException(
                        "El vehículo ya tiene un alquiler activo.");
            }
        }

        // CREAR UN NUEVO ALQUILER
        Alquiler nuevoAlquiler = new Alquiler(cliente, vehiculo, dias);

        // GUARDAR EL ALQUILER EN LA LISTA
        alquileres.add(nuevoAlquiler);

        // DEVOLVER EL ALQUILER REGISTRADO
        return nuevoAlquiler;
    }

    // METODO PARA OBTENER LOS ALQUILERES REGISTRADOS
    public ArrayList<Alquiler> obtenerAlquileres() {
        return new ArrayList<>(alquileres);
    }

    // METODO PARA FINALIZAR UN ALQUILER REGISTRADO
    public void finalizarAlquiler(Alquiler alquiler) {

        // VALIDAR QUE EL ALQUILER EXISTA
        if (alquiler == null) {
            throw new IllegalArgumentException(
                    "Debe proporcionar un alquiler válido.");
        }

        // VALIDAR QUE EL ALQUILER ESTE REGISTRADO
        if (!alquileres.contains(alquiler)) {
            throw new IllegalArgumentException(
                    "El alquiler no se encuentra registrado.");
        }

        // VALIDAR QUE EL ALQUILER ESTE ACTIVO
        if (!alquiler.isActivo()) {
            throw new IllegalArgumentException(
                    "El alquiler ya ha sido finalizado.");
        }

        // FINALIZAR EL ALQUILER
        alquiler.finalizarAlquiler();
    }

    // METODO PARA CARGAR EL CATALOGO INICIAL
    private void cargarCatalogoInicial() {

        if (vehiculos.isEmpty()) {

            // VEHICULOS ECONOMICOS
            Vehiculo vehiculo1 = new VehiculoEconomico(
                    "Toyota Corolla", 30.00, true, 6.5);

            Vehiculo vehiculo2 = new VehiculoEconomico(
                    "Honda Civic", 35.00, true, 7.0);

            Vehiculo vehiculo3 = new VehiculoEconomico(
                    "Hyundai Elantra", 32.00, true, 6.8);

            Vehiculo vehiculo4 = new VehiculoEconomico(
                    "Kia Rio", 28.00, true, 6.1);

            // VEHICULOS SUV
            Vehiculo vehiculo5 = new VehiculoSUV(
                    "Toyota RAV4", 50.00, true, 5);

            Vehiculo vehiculo6 = new VehiculoSUV(
                    "Ford Explorer", 60.00, true, 7);

            Vehiculo vehiculo7 = new VehiculoSUV(
                    "Honda CR-V", 52.00, true, 5);

            Vehiculo vehiculo8 = new VehiculoSUV(
                    "Hyundai Tucson", 48.00, true, 5);

            // VEHICULOS PICKUP
            Vehiculo vehiculo9 = new VehiculoPickup(
                    "Toyota Hilux", 55.00, true, 1000);

            Vehiculo vehiculo10 = new VehiculoPickup(
                    "Ford Ranger", 58.00, true, 1050);

            Vehiculo vehiculo11 = new VehiculoPickup(
                    "Nissan Frontier", 53.00, true, 900);

            Vehiculo vehiculo12 = new VehiculoPickup(
                    "Mitsubishi L200", 50.00, true, 1000);

            // REGISTRAR VEHICULOS
            registrarVehiculo(vehiculo1);
            registrarVehiculo(vehiculo2);
            registrarVehiculo(vehiculo3);
            registrarVehiculo(vehiculo4);
            registrarVehiculo(vehiculo5);
            registrarVehiculo(vehiculo6);
            registrarVehiculo(vehiculo7);
            registrarVehiculo(vehiculo8);
            registrarVehiculo(vehiculo9);
            registrarVehiculo(vehiculo10);
            registrarVehiculo(vehiculo11);
            registrarVehiculo(vehiculo12);
        }
    }

}
