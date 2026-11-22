/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package principal;

import modelo.Vehiculo;
import modelo.VehiculoEconomico;
import modelo.VehiculoSUV;
import modelo.VehiculoPickup;

/**
 *
 * @author cmu08_12mttuz
 */
public class SistemaAlquilerVehiculosPOO_P2 {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        // TODO code application logic here
        
        Vehiculo[] vehiculos = {
    new VehiculoEconomico("Toyota Corolla", 30.00, true),
    new VehiculoSUV("Toyota RAV4", 50.00, true),
    new VehiculoPickup("Toyota Hilux", 55.00, true)
};

for (Vehiculo vehiculo : vehiculos) {
    System.out.println(vehiculo.getModelo()
            + " - " + vehiculo.getCategoria()
            + " - $" + vehiculo.getTarifaDiaria());
}
    }
    
}
