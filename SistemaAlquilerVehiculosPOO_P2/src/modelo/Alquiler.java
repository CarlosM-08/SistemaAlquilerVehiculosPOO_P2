/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;
import interfaces.IExportable;
import java.time.LocalDate;
import java.io.Serializable;

/**
 *
 * @author cmu08_12mttuz
 */

public class Alquiler implements IExportable, Serializable{

    // ATRIBUTOS
    private Cliente cliente;
    private Vehiculo vehiculo;
    private int dias;
    private LocalDate fechaAlquiler;
    private LocalDate fechaDevolucion;
    private double total;
    private boolean activo;
    private boolean incluyeSeguro;
    private static final long serialVersionUID = 1L;
    
    // CONSTANTE
    private static final double TARIFA_SEGURO_DIARIA = 5.00;

    // CONSTRUCTOR SIN SEGURO
    public Alquiler(Cliente cliente, Vehiculo vehiculo, int dias) {

        this(cliente, vehiculo, dias, false);
    }

// CONSTRUCTOR CON OPCION DE SEGURO
    public Alquiler(Cliente cliente, Vehiculo vehiculo,
            int dias, boolean incluyeSeguro) {

        // VALIDAR CLIENTE Y VEHICULO
        if (cliente == null || vehiculo == null) {
            throw new IllegalArgumentException(
                    "Debe proporcionar un cliente y un vehículo válidos.");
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
        this.incluyeSeguro = incluyeSeguro;

        // CALCULAR TOTAL DEL ALQUILER
        this.total = calcularTotal(vehiculo, dias, incluyeSeguro);

        // CALCULAR FECHAS
        this.fechaAlquiler = LocalDate.now();
        this.fechaDevolucion = fechaAlquiler.plusDays(dias);

        // ACTUALIZAR ESTADOS
        this.activo = true;
        this.vehiculo.setDisponible(false);
    }//Fin de Constructor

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

    public boolean isIncluyeSeguro() {
        return incluyeSeguro;
    }

    // METODO PARA FINALIZAR EL ALQUILER
    public void finalizarAlquiler() {

        if (activo) {
            this.activo = false;
            vehiculo.setDisponible(true);
        }
    }

    // METODO PARA CALCULAR EL TOTAL DEL ALQUILER
    public static double calcularTotal(Vehiculo vehiculo,
            int dias, boolean incluyeSeguro) {

        if (vehiculo == null) {
            throw new IllegalArgumentException(
                    "Debe seleccionar un vehículo válido.");
        }

        double total = vehiculo.calcularCosto(dias);

        if (incluyeSeguro) {
            total += TARIFA_SEGURO_DIARIA * dias;
        }

        if (!Double.isFinite(total)) {
            throw new IllegalArgumentException(
                    "El importe total del alquiler no es válido.");
        }

        return total;
    }
    
    
    // METODO PARA EXPORTAR ALQUILERES
    @Override
    public String exportarCSV() {

        return IExportable.escaparCSV(getCliente().getNombre()) + ","
                + IExportable.escaparCSV(getCliente().getIdentidad()) + ","
                + IExportable.escaparCSV(getVehiculo().getModelo()) + ","
                + getDias() + ","
                + getFechaAlquiler() + ","
                + getFechaDevolucion() + ","
                + (isIncluyeSeguro() ? "Sí" : "No") + ","
                + getTotal() + ","
                + (isActivo() ? "Activo" : "Finalizado");
    }

}

