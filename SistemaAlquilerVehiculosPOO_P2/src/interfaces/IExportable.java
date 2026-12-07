/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package interfaces;

/**
 *
 * @author cmu08_12mttuz
 */
public interface IExportable {

    // METODO PARA EXPORTAR INFORMACION
    String exportarCSV();

    // METODO AUXILIAR PARA PROTEGER CAMPOS DE TEXTO
    static String escaparCSV(String texto) {
        return "\"" + texto.replace("\"", "\"\"") + "\"";
    }

}
