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
public class Cliente implements IExportable, Serializable {
    
    //ATRIBUTOS
    private String nombre;
    private int edad;
    private String identidad;
    private String licencia;
    private static final long serialVersionUID = 1L;
    
    
    //CONSTRUTOR
    public Cliente(String nombre, int edad, String identidad, String licencia) {
        setNombre(nombre);
        setEdad(edad);
        setIdentidad(identidad);
        setLicencia(licencia);
    }//Fin de constructor
    
    //GETTER Y SETTER

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "El nombre del cliente no puede estar vacío.");
        }

        this.nombre = nombre.trim();
    }
 

    public int getEdad() {
        return edad;
    }

    public void setEdad(int edad) {
        if (edad >= 18) {
        this.edad = edad;
    } else {
        throw new IllegalArgumentException(// se agrega esta instrucción que genere una excepción cuando se reciba un argumento inválido.
            "El cliente debe tener al menos 18 años."
        );
    }
    }

    public String getIdentidad() {
        return identidad;
    }

    public void setIdentidad(String identidad) {
        if (identidad == null || identidad.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "La identidad del cliente no puede estar vacía.");
        }

        this.identidad = identidad.trim();
    }

    public String getLicencia() {
        return licencia;
    }

    public void setLicencia(String licencia) {
        if (licencia == null || licencia.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "La licencia del cliente no puede estar vacía.");
        }

        this.licencia = licencia.trim();
    }

    // METODO PARA EXPORTAR CLIENTES
    @Override
    public String exportarCSV() {

        return IExportable.escaparCSV(getNombre()) + ","
                + getEdad() + ","
                + IExportable.escaparCSV(getIdentidad()) + ","
                + IExportable.escaparCSV(getLicencia());
    }

}
