package vista;

import interfaces.IExportable;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.StandardCopyOption;
import java.util.List;
import servicio.ExportadorCSV;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.function.Function;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.KeyStroke;
import javax.swing.filechooser.FileNameExtensionFilter;
import servicio.GestorAlquileres;
import servicio.PersistenciaDatos;

/** Acciones comunes a las cuatro barras de menú. */
final class AccionesMenu {

    private AccionesMenu() {
    }

    static void vincular(JFrame ventana, GestorAlquileres gestor,
            Function<GestorAlquileres, JFrame> reconstruir,
            JMenuItem guardar, JMenuItem cargar, JMenuItem salir,
            JMenuItem limpiar, JMenuItem eliminar,
            Runnable alSalir, Runnable alLimpiar, Runnable alEliminar) {
        configurar(guardar, "control S", () -> guardar(ventana, gestor));
        configurar(cargar, "control O", () -> cargar(ventana, reconstruir));
        configurar(salir, "control Q", alSalir);
        configurar(limpiar, "control L", alLimpiar);
        configurar(eliminar, "DELETE", alEliminar);
    }

    private static void configurar(JMenuItem opcion, String tecla, Runnable accion) {
        if (accion == null) {
            opcion.setEnabled(false);
            return;
        }
        opcion.setAccelerator(KeyStroke.getKeyStroke(tecla));
        opcion.addActionListener(evento -> accion.run());
    }

    static void vincularExportacion(JFrame ventana, GestorAlquileres gestor,
            JMenuItem exportar) {
        configurar(exportar, "control E", () -> exportar(ventana, gestor));
    }

    private enum Reporte {
        CLIENTES("Clientes", "clientes.csv", "Nombre,Edad,Identidad,Licencia"),
        VEHICULOS("Vehículos", "vehiculos.csv",
                "Modelo,Categoría,Característica,Tarifa diaria,Estado"),
        ALQUILERES("Alquileres", "alquileres.csv",
                "Cliente,Identidad,Vehículo,Días,Fecha de alquiler,Fecha de devolución,Seguro,Total,Estado");

        private final String etiqueta;
        private final String archivo;
        private final String encabezado;

        Reporte(String etiqueta, String archivo, String encabezado) {
            this.etiqueta = etiqueta;
            this.archivo = archivo;
            this.encabezado = encabezado;
        }

        @Override
        public String toString() {
            return etiqueta;
        }

        private List<? extends IExportable> registros(GestorAlquileres gestor) {
            return switch (this) {
                case CLIENTES -> gestor.obtenerClientes();
                case VEHICULOS -> gestor.obtenerVehiculos();
                case ALQUILERES -> gestor.obtenerAlquileres();
            };
        }
    }

    private static void exportar(JFrame ventana, GestorAlquileres gestor) {
        Reporte reporte = (Reporte) JOptionPane.showInputDialog(
                ventana, "¿Qué registros deseas exportar?", "Exportar a CSV",
                JOptionPane.QUESTION_MESSAGE, null, Reporte.values(), Reporte.CLIENTES);
        if (reporte == null) {
            return;
        }
        Path destino = elegirArchivo(ventana, "Exportar " + reporte, "csv", reporte.archivo);
        if (destino == null) {
            return;
        }
        try {
            List<? extends IExportable> registros = reporte.registros(gestor);
            Path temporal = Files.createTempFile(destino.getParent(), "reporte-", ".tmp");
            try {
                ExportadorCSV.exportar(temporal, reporte.encabezado, registros);
                try {
                    Files.move(temporal, destino, StandardCopyOption.REPLACE_EXISTING,
                            StandardCopyOption.ATOMIC_MOVE);
                } catch (AtomicMoveNotSupportedException ex) {
                    Files.move(temporal, destino, StandardCopyOption.REPLACE_EXISTING);
                }
            } finally {
                Files.deleteIfExists(temporal);
            }
            informar(ventana, "Exportación completada",
                    registros.size() + " registro(s). Archivo: " + destino);
        } catch (IOException | RuntimeException ex) {
            mostrarError(ventana, "No se pudo exportar el reporte", ex);
        }
    }

    static void vincularAcercaDe(JFrame ventana, JMenuItem acercaDe) {
        configurar(acercaDe, "F1", () -> mostrarAcercaDe(ventana));
    }

    private static void mostrarAcercaDe(JFrame ventana) {
        javax.swing.JLabel contenido = new javax.swing.JLabel(
                "<html><div style='width:290px;padding:10px;color:#203B66;'>"
                + "<h2>Sistema de Alquiler de Vehículos</h2>"
                + "<p>Proyecto académico de Programación II</p>"
                + "<p>Registro de clientes, catálogo de vehículos y gestión de alquileres.</p>"
                + "<p>Desarrollado con Java Swing.</p></div></html>");
        contenido.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
        JOptionPane.showMessageDialog(ventana, contenido, "Acerca de",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private static void guardar(JFrame ventana, GestorAlquileres gestor) {
        Path destino = elegirArchivo(ventana, "Guardar datos del sistema", "dat",
                "alquileres.dat");
        if (destino == null) {
            return;
        }
        try {
            PersistenciaDatos.guardar(destino, gestor);
            informar(ventana, "Datos guardados", "Archivo: " + destino);
        } catch (IOException | SecurityException ex) {
            mostrarError(ventana, "No se pudieron guardar los datos", ex);
        }
    }

    private static void cargar(JFrame ventana,
            Function<GestorAlquileres, JFrame> reconstruir) {
        Path ruta = elegirArchivo(ventana, "Cargar datos del sistema", "dat", null);
        if (ruta == null || !confirmar(ventana, "Cargar datos",
                "Cargar este archivo reemplazará los datos de la sesión actual. "
                + "Los cambios no guardados se perderán. ¿Deseas continuar?")) {
            return;
        }
        try {
            GestorAlquileres datos = PersistenciaDatos.cargar(ruta);
            JFrame actualizada = reconstruir.apply(datos);
            actualizada.setLocationRelativeTo(ventana);
            actualizada.setVisible(true);
            ventana.dispose();
            informar(actualizada, "Datos cargados", "Archivo: " + ruta);
        } catch (IOException | ClassNotFoundException | RuntimeException ex) {
            mostrarError(ventana, "No se pudieron cargar los datos", ex);
        }
    }

    private static Path elegirArchivo(JFrame ventana, String titulo,
            String extension, String nombreSugerido) {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle(titulo);
        selector.setAcceptAllFileFilterUsed(false);
        selector.setFileFilter(new FileNameExtensionFilter(
                "Archivo ." + extension, extension));

        boolean escritura = nombreSugerido != null;
        if (escritura) {
            selector.setSelectedFile(new java.io.File(selector.getCurrentDirectory(),
                    nombreSugerido));
        }
        int respuesta = escritura ? selector.showSaveDialog(ventana)
                : selector.showOpenDialog(ventana);
        if (respuesta != JFileChooser.APPROVE_OPTION) {
            return null;
        }

        Path ruta = selector.getSelectedFile().toPath().toAbsolutePath().normalize();
        String sufijo = "." + extension;
        if (escritura && !ruta.getFileName().toString()
                .toLowerCase(Locale.ROOT).endsWith(sufijo)) {
            ruta = ruta.resolveSibling(ruta.getFileName() + sufijo);
        }
        if (escritura && Files.exists(ruta)
                && !confirmar(ventana, "Reemplazar archivo",
                        "Ya existe " + ruta.getFileName() + ". ¿Deseas reemplazarlo?")) {
            return null;
        }
        return ruta;
    }

    private static boolean confirmar(JFrame ventana, String titulo, String mensaje) {
        return JOptionPane.showConfirmDialog(ventana, mensaje, titulo,
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE)
                == JOptionPane.YES_OPTION;
    }

    private static void informar(JFrame ventana, String titulo, String mensaje) {
        JOptionPane.showMessageDialog(ventana, mensaje, titulo,
                JOptionPane.INFORMATION_MESSAGE);
    }

    private static void mostrarError(JFrame ventana, String titulo, Exception ex) {
        JOptionPane.showMessageDialog(ventana, ex.getMessage(), titulo,
                JOptionPane.ERROR_MESSAGE);
    }
}
