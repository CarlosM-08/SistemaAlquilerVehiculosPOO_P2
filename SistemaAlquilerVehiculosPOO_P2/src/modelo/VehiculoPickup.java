/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author cmu08_12mttuz
 */
public class VehiculoPickup extends Vehiculo {

    // ATRIBUTOS
    private double capacidadCarga;
    private static final long serialVersionUID = 1L;

    // CONSTRUCTOR
    public VehiculoPickup(String modelo, double tarifaDiaria,
            boolean disponible, double capacidadCarga) {

        super(modelo, tarifaDiaria, disponible);
        setCapacidadCarga(capacidadCarga);
    }

    // GETTER Y SETTER
    public double getCapacidadCarga() {
        return capacidadCarga;
    }

    public void setCapacidadCarga(double capacidadCarga) {
        if (!Double.isFinite(capacidadCarga) || capacidadCarga <= 0) {
            throw new IllegalArgumentException(
                    "La capacidad de carga debe ser mayor que cero.");
        }

        this.capacidadCarga = capacidadCarga;
    }

    //METODO SOBREESCRITO
    @Override
    public String getCategoria() {
        return "Pickup";
    }

    @Override
    public String getCaracteristica() {
        return String.format("%.2f kg", getCapacidadCarga());
    }
}
