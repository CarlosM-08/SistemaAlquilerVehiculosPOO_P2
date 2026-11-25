/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

import java.time.LocalDate;

/**
 *
 * @author cmu08_12mttuz
 */

public class Alquiler {

    // ATRIBUTOS
    private Cliente cliente;
    private Vehiculo vehiculo;
    private int dias;
    private LocalDate fechaAlquiler;
    private LocalDate fechaDevolucion;
    private double total;
    private boolean activo;

    // CONSTRUCTOR
    public Alquiler(Cliente cliente, Vehiculo vehiculo, int dias) {

        // VALIDAR CLIENTE Y VEHICULO
        if (cliente == null || vehiculo == null) {
            throw new IllegalArgumentException("Debe proporcionar un cliente y un vehiculo validos.");
        }
        
        // VALIDAR DIAS SEA MAYOR QUE CERO
        if (dias <= 0) {
            throw new IllegalArgumentException("La cantidad de días debe ser mayor que cero.");
        }
        
        // VALIDAR QUE EL VEHICULO NO ESTE ALQUILADO
        if (!vehiculo.isDisponible()) {
            throw new IllegalArgumentException("El vehículo seleccionado no está disponible.");
        }

        // ASIGNAR DATOS DEL ALQUILER
        this.cliente = cliente;
        this.vehiculo = vehiculo;
        this.dias = dias;

        // CALCULAR FECHAS
        this.fechaAlquiler = LocalDate.now();
        this.fechaDevolucion = fechaAlquiler.plusDays(dias);

        // CALCULAR TOTAL DEL ALQUILER
        this.total = vehiculo.getTarifaDiaria() * dias;

        // ACTUALIZAR ESTADOS
        this.activo = true;
        this.vehiculo.setDisponible(false);
    }

    // METODOS GETTER
    public Cliente getCliente() {
        return cliente;
    }

    public Vehiculo getVehiculo() {
        return vehiculo;
    }

    public int getDias() {
        return dias;
    }

    public LocalDate getFechaAlquiler() {
        return fechaAlquiler;
    }

    public LocalDate getFechaDevolucion() {
        return fechaDevolucion;
    }

    public double getTotal() {
        return total;
    }

    public boolean isActivo() {
        return activo;
    }

    // METODO PARA FINALIZAR EL ALQUILER
    public void finalizarAlquiler() {

        if (activo) {
            this.activo = false;
            vehiculo.setDisponible(true);
        }

    }    

}

