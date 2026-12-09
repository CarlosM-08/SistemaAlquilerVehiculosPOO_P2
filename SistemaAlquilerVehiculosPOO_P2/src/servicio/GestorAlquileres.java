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
import java.io.Serializable;

/**
 *
 * @author cmu08_12mttuz
 */
public class GestorAlquileres implements Serializable{
    
    private static final long serialVersionUID = 1L;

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

    // METODO PARA MODIFICAR CLIENTES
    public void modificarCliente(Cliente cliente, String nombre, int edad, String identidad, String licencia) {

        // VALIDAR QUE EL CLIENTE ESTE REGISTRADO
        if (cliente == null || !clientes.contains(cliente)) {
            throw new IllegalArgumentException(
                    "El cliente no se encuentra registrado.");
        }

        // VALIDAR LOS NUEVOS DATOS
        Cliente datosActualizados = new Cliente(
                nombre, edad, identidad, licencia);

        // VALIDAR QUE LA IDENTIDAD NO PERTENEZCA A OTRO CLIENTE
        Cliente existente = buscarCliente(
                datosActualizados.getIdentidad());

        if (existente != null && existente != cliente) {
            throw new IllegalArgumentException(
                    "Ya existe otro cliente con esta identidad.");
        }

        // PROTEGER LOS DATOS DEL HISTORIAL DE ALQUILERES
        for (Alquiler alquiler : alquileres) {

            if (alquiler.getCliente() == cliente) {

                if (!cliente.getIdentidad().equals(
                        datosActualizados.getIdentidad())
                        || !cliente.getNombre().equals(
                                datosActualizados.getNombre())) {

                    throw new IllegalArgumentException(
                            "No se puede modificar el nombre o la identidad "
                            + "de un cliente con historial de alquileres.");
                }
            }
        }

        // ACTUALIZAR LOS DATOS DEL CLIENTE
        cliente.setNombre(datosActualizados.getNombre());
        cliente.setEdad(datosActualizados.getEdad());
        cliente.setIdentidad(datosActualizados.getIdentidad());
        cliente.setLicencia(datosActualizados.getLicencia());
    }

    // METODO PARA ELIMINAR CLIENTES
    public void eliminarCliente(Cliente cliente) {

        // VALIDAR QUE EL CLIENTE ESTE REGISTRADO
        if (cliente == null || !clientes.contains(cliente)) {
            throw new IllegalArgumentException(
                    "El cliente no se encuentra registrado.");
        }

        // VALIDAR QUE NO TENGA HISTORIAL DE ALQUILERES
        for (Alquiler alquiler : alquileres) {

            if (alquiler.getCliente() == cliente) {
                throw new IllegalArgumentException(
                        "No se puede eliminar un cliente "
                        + "con historial de alquileres.");
            }
        }

        // ELIMINAR CLIENTE DE LA LISTA
        clientes.remove(cliente);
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

    // METODO PARA MODIFICAR VEHICULOS
    public void modificarVehiculo(Vehiculo vehiculo, String modelo, double tarifa, String caracteristica) {

        // VALIDAR QUE EL VEHICULO ESTE REGISTRADO
        if (vehiculo == null || !vehiculos.contains(vehiculo)) {
            throw new IllegalArgumentException(
                    "El vehículo no se encuentra registrado.");
        }

        // VALIDAR LOS DATOS GENERALES
        if (modelo == null || modelo.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El modelo del vehículo no puede estar vacío.");
        }

        if (!Double.isFinite(tarifa) || tarifa <= 0) {
            throw new IllegalArgumentException(
                    "La tarifa debe ser mayor que cero.");
        }

        if (caracteristica == null || caracteristica.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Debe completar la característica del vehículo.");
        }

        // PROTEGER EL HISTORIAL DE ALQUILERES
        for (Alquiler alquiler : alquileres) {

            if (alquiler.getVehiculo() == vehiculo
                    && !vehiculo.getModelo().equals(modelo.trim())) {

                throw new IllegalArgumentException(
                        "No se puede modificar el modelo de un vehículo "
                        + "con historial de alquileres.");
            }
        }

        // ACTUALIZAR EL ATRIBUTO ESPECIFICO
        if (vehiculo instanceof VehiculoEconomico) {

            VehiculoEconomico economico = (VehiculoEconomico) vehiculo;

            economico.setConsumoCombustible(
                    Double.parseDouble(caracteristica.trim()));

        } else if (vehiculo instanceof VehiculoSUV) {

            VehiculoSUV suv = (VehiculoSUV) vehiculo;

            suv.setCantidadPasajeros(
                    Integer.parseInt(caracteristica.trim()));

        } else if (vehiculo instanceof VehiculoPickup) {

            VehiculoPickup pickup = (VehiculoPickup) vehiculo;

            pickup.setCapacidadCarga(
                    Double.parseDouble(caracteristica.trim()));

        } else {

            throw new IllegalArgumentException(
                    "Categoría de vehículo no reconocida.");
        }

        // ACTUALIZAR LOS DATOS GENERALES
        vehiculo.setModelo(modelo);
        vehiculo.setTarifaDiaria(tarifa);
    }

    // METODO PARA ELIMINAR VEHICULOS
    public void eliminarVehiculo(Vehiculo vehiculo) {

        // VALIDAR QUE EL VEHICULO ESTE REGISTRADO
        if (vehiculo == null || !vehiculos.contains(vehiculo)) {
            throw new IllegalArgumentException(
                    "El vehículo no se encuentra registrado.");
        }

        // VALIDAR LA DISPONIBILIDAD DEL VEHICULO
        if (!vehiculo.isDisponible()) {
            throw new IllegalArgumentException(
                    "No se puede eliminar un vehículo no disponible.");
        }

        // VALIDAR QUE NO TENGA HISTORIAL DE ALQUILERES
        for (Alquiler alquiler : alquileres) {

            if (alquiler.getVehiculo() == vehiculo) {
                throw new IllegalArgumentException(
                        "No se puede eliminar un vehículo "
                        + "con historial de alquileres.");
            }
        }

        // ELIMINAR VEHICULO DEL CATALOGO
        vehiculos.remove(vehiculo);
    }

    // METODO PARA OBTENER LOS VEHICULOS REGISTRADOS
    public ArrayList<Vehiculo> obtenerVehiculos() {
        return new ArrayList<>(vehiculos);
    }

    // METODO PARA REGISTRAR ALQUILERES SIN SEGURO
    public Alquiler registrarAlquiler(Cliente cliente,
            Vehiculo vehiculo, int dias) {

        return registrarAlquiler(cliente, vehiculo, dias, false);
    }

    // METODO PARA REGISTRAR ALQUILERES CON OPCION DE SEGURO
    public Alquiler registrarAlquiler(Cliente cliente,
            Vehiculo vehiculo, int dias, boolean incluyeSeguro) {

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

            if (alquiler.getVehiculo() == vehiculo
                    && alquiler.isActivo()) {

                throw new IllegalArgumentException(
                        "El vehículo ya tiene un alquiler activo.");
            }
        }

        // CREAR UN NUEVO ALQUILER
        Alquiler nuevoAlquiler = new Alquiler(
                cliente, vehiculo, dias, incluyeSeguro);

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
