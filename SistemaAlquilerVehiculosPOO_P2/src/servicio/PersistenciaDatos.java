/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package servicio;

import java.io.IOException;
import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 *
 * @author cmu08_12mttuz
 */
public final class PersistenciaDatos {

    // CONSTRUCTOR PRIVADO
    private PersistenciaDatos() {
    }

    // METODO PARA GUARDAR LOS DATOS DEL SISTEMA
    public static void guardar(Path ruta, GestorAlquileres gestor)
            throws IOException {

        if (gestor == null) {
            throw new IllegalArgumentException(
                    "No hay datos para guardar.");
        }

        Path destino = ruta.toAbsolutePath();

        Path temporal = Files.createTempFile(
                destino.getParent(), "alquileres-", ".tmp");

        try {

            try (ObjectOutputStream salida = new ObjectOutputStream(
                    Files.newOutputStream(temporal))) {

                salida.writeObject(gestor);
            }

            try {

                Files.move(temporal, destino,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);

            } catch (AtomicMoveNotSupportedException e) {

                Files.move(temporal, destino,
                        StandardCopyOption.REPLACE_EXISTING);
            }

        } finally {

            Files.deleteIfExists(temporal);
        }
    }

    // METODO PARA CARGAR LOS DATOS DEL SISTEMA
    public static GestorAlquileres cargar(Path ruta)
            throws IOException, ClassNotFoundException {

        try (ObjectInputStream entrada = new ObjectInputStream(
                Files.newInputStream(ruta))) {

            entrada.setObjectInputFilter(
                    ObjectInputFilter.Config.createFilter(
                            "maxdepth=20;maxrefs=100000;maxbytes=20000000;"
                            + "maxarray=100000;"
                            + "servicio.GestorAlquileres;"
                            + "modelo.Cliente;modelo.Vehiculo;"
                            + "modelo.VehiculoEconomico;"
                            + "modelo.VehiculoSUV;modelo.VehiculoPickup;"
                            + "modelo.Alquiler;java.util.ArrayList;"
                            + "java.time.Ser;java.time.LocalDate;"
                            + "java.lang.Object;java.lang.String;!*"));

            Object datos = entrada.readObject();

            if (!(datos instanceof GestorAlquileres)) {

                throw new IOException(
                        "El archivo no contiene datos del sistema.");
            }

            return (GestorAlquileres) datos;
        }
    }
}
