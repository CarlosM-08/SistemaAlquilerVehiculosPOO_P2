/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package servicio;

import interfaces.IExportable;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 *
 * @author cmu08_12mttuz
 */
public final class ExportadorCSV {

    private ExportadorCSV() {
    }

    // EXPORTAR REGISTROS A UN ARCHIVO CSV
    public static void exportar(
            Path ruta,
            String encabezado,
            List<? extends IExportable> registros
    ) throws IOException {

        try (BufferedWriter escritor = Files.newBufferedWriter(
                ruta, StandardCharsets.UTF_8)) {

            escritor.write(encabezado);
            escritor.newLine();

            for (IExportable registro : registros) {
                escritor.write(registro.exportarCSV());
                escritor.newLine();
            }
        }
    }

}
