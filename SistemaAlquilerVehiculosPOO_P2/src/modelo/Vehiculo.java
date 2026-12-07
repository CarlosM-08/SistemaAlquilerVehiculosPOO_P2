/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author cmu08_12mttuz
 */
public abstract class Vehiculo {
    
    //ATRIBUTOS
    private String modelo;    
    private double tarifaDiaria;
    private boolean disponible;
    
    //CONSTRUTOR
    public Vehiculo(String modelo, double tarifaDiaria, boolean disponible) {
        setModelo(modelo);
        setTarifaDiaria(tarifaDiaria);
        this.disponible = disponible;
    }//Fin de construtor

    //GETTER Y SETTER

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        if (modelo == null || modelo.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El modelo del vehículo no puede estar vacío.");
        }

        this.modelo = modelo.trim();
    }
    
    public double getTarifaDiaria() {
        return tarifaDiaria;
    }

    public void setTarifaDiaria(double tarifaDiaria) {
        if (!Double.isFinite(tarifaDiaria) || tarifaDiaria <= 0) {
            throw new IllegalArgumentException(
                    "La tarifa diaria debe ser un número válido mayor que cero.");
        }

        this.tarifaDiaria = tarifaDiaria;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }
    
    //METODOS
    
    public abstract String getCategoria();            
    
    
}//FIN DE CLASS
