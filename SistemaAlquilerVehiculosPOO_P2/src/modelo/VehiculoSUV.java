/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author cmu08_12mttuz
 */
public class VehiculoSUV extends Vehiculo {

    // ATRIBUTOS
    private int cantidadPasajeros;
    private static final long serialVersionUID = 1L;

    // CONSTRUCTOR
    public VehiculoSUV(String modelo, double tarifaDiaria,
            boolean disponible, int cantidadPasajeros) {

        super(modelo, tarifaDiaria, disponible);
        setCantidadPasajeros(cantidadPasajeros);
    }

    // GETTER Y SETTER
    public int getCantidadPasajeros() {
        return cantidadPasajeros;
    }

    public void setCantidadPasajeros(int cantidadPasajeros) {
        if (cantidadPasajeros <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad de pasajeros debe ser mayor que cero.");
        }

        this.cantidadPasajeros = cantidadPasajeros;
    }

    //METODO SOBREESCRITO
    @Override
    public String getCategoria() {
        return "SUV";
    }

    @Override
    public String getCaracteristica() {
        return getCantidadPasajeros() + " pasajeros";
    }

}
