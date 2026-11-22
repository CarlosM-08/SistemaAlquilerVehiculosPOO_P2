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
    public Vehiculo(String modelo, double tarifaDiaria, boolean disponible){
    this.modelo = modelo;    
    setTarifaDiaria(tarifaDiaria);
    this.disponible = disponible;
    }//Fin de construtor
    
    //GETTER Y SETTER

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }
    
    public double getTarifaDiaria() {
        return tarifaDiaria;
    }

    public void setTarifaDiaria(double tarifaDiaria) {
        if (tarifaDiaria > 0) {
            this.tarifaDiaria = tarifaDiaria;
        } else {
            throw new IllegalArgumentException("La tarifa diaria debe ser mayor que cero.");
        }//Fin if/else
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
