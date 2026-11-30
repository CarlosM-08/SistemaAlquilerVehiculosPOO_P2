/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package servicio;

import java.util.ArrayList;
import modelo.Cliente;
import modelo.Vehiculo;
import modelo.Alquiler;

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
            throw new IllegalArgumentException("Debe proporcionar un vehiculo valido.");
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
            throw new IllegalArgumentException("Debe proporcionar un alquiler valido.");
        }

        // VALIDAR QUE EL ALQUILER ESTE REGISTRADO
        if (!alquileres.contains(alquiler)) {
            throw new IllegalArgumentException("El alquiler no se encuentra registrado.");
        }

        // FINALIZAR EL ALQUILER
        alquiler.finalizarAlquiler();
    }

}
