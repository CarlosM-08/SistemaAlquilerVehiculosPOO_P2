/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;
import interfaces.IExportable;

import java.time.LocalDate;

/**
 *
 * @author cmu08_12mttuz
 */

public class Alquiler implements IExportable{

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
            throw new IllegalArgumentException(
                    "Debe proporcionar un cliente y un vehículo válidos.");
        }

        // VALIDAR DIAS
        if (dias <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad de días debe ser mayor que cero.");
        }

        // VALIDAR DISPONIBILIDAD
        if (!vehiculo.isDisponible()) {
            throw new IllegalArgumentException(
                    "El vehículo seleccionado no está disponible.");
        }

        // ASIGNAR DATOS DEL ALQUILER
        this.cliente = cliente;
        this.vehiculo = vehiculo;
        this.dias = dias;

        // CALCULAR FECHAS
        this.fechaAlquiler = LocalDate.now();
        this.fechaDevolucion = fechaAlquiler.plusDays(dias);

        // CALCULAR TOTAL DEL ALQUILER
        this.total = vehiculo.calcularCosto(dias);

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
    
    //EXPORTAR ALQUILERES
    @Override
    public String exportarCSV() {

        return IExportable.escaparCSV(getCliente().getNombre()) + ","
                + IExportable.escaparCSV(getCliente().getIdentidad()) + ","
                + IExportable.escaparCSV(getVehiculo().getModelo()) + ","
                + getDias() + ","
                + getFechaAlquiler() + ","
                + getFechaDevolucion() + ","
                + getTotal() + ","
                + (isActivo() ? "Activo" : "Finalizado");
    }

}

