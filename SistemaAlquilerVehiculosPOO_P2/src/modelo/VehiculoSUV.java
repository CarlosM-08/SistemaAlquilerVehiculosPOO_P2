/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author cmu08_12mttuz
 */
public class VehiculoSUV extends Vehiculo{
    
    //CONSTRUCTOR
    public VehiculoSUV(String modelo, double tarifaDiaria, boolean disponible) {
        super(modelo, tarifaDiaria, disponible);
    }
    
    //METODO SOBREESCRITO
    @Override
    public String getCategoria() {
        return "SUV";
    }
    
}
