/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;
import interfaces.IExportable;
import java.io.Serializable;

/**
 *
 * @author cmu08_12mttuz
 */
public abstract class Vehiculo implements IExportable, Serializable {
    
    //ATRIBUTOS
    private String modelo;    
    private double tarifaDiaria;
    private boolean disponible;
    private static final long serialVersionUID = 1L;
    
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
    
    //METODOS AGREGADOS    
    public abstract String getCategoria();
    
    public abstract String getCaracteristica();

    public double calcularCosto(int dias) {

        if (dias <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad de días debe ser mayor que cero.");
        }

        double costo = getTarifaDiaria() * dias;

        if (!Double.isFinite(costo)) {
            throw new IllegalArgumentException(
                    "El costo calculado del alquiler no es válido.");
        }

        return costo;
    }

    //EXPORTAR VEHICULOS
    @Override
    public String exportarCSV() {

        return IExportable.escaparCSV(getModelo()) + ","
                + IExportable.escaparCSV(getCategoria()) + ","
                + IExportable.escaparCSV(getCaracteristica()) + ","
                + getTarifaDiaria() + ","
                + (isDisponible() ? "Disponible" : "Alquilado");
    }

}//FIN DE CLASS
