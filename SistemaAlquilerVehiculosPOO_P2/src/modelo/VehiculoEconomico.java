/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author cmu08_12mttuz
 */
public class VehiculoEconomico extends Vehiculo {

    // ATRIBUTOS
    private double consumoCombustible;
    private static final long serialVersionUID = 1L;

    //CONSTRUCTOR
    public VehiculoEconomico(String modelo, double tarifaDiaria,
            boolean disponible, double consumoCombustible) {

        super(modelo, tarifaDiaria, disponible);
        setConsumoCombustible(consumoCombustible);
    }

    // GETTER Y SETTER
    public double getConsumoCombustible() {
        return consumoCombustible;
    }

    public void setConsumoCombustible(double consumoCombustible) {
        if (!Double.isFinite(consumoCombustible)
                || consumoCombustible <= 0) {
            throw new IllegalArgumentException(
                    "El consumo de combustible debe ser mayor que cero.");
        }

        this.consumoCombustible = consumoCombustible;
    }

    //METODO SOBREESCRITO
    @Override
    public String getCategoria() {
        return "Economico";
    }

    @Override
    public String getCaracteristica() {
        return String.format("%.1f L/100 km",
                getConsumoCombustible());
    }

}
