/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package vista;

import servicio.GestorAlquileres;
import modelo.Vehiculo;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.RowFilter;
import modelo.VehiculoEconomico;
import modelo.VehiculoSUV;
import modelo.VehiculoPickup;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.JRadioButton;
import javax.swing.ButtonGroup;
import javax.swing.JPanel;
import javax.swing.JLabel;
import java.awt.CardLayout;
import java.awt.GridLayout;

/**
 *
 * @author cmu08_12mttuz
 */
public class FrmVehiculos extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FrmVehiculos.class.getName());
    private GestorAlquileres gestor;
    private TableRowSorter<DefaultTableModel> ordenador;

    /**
     * Creates new form FrmVehiculos
     */
    public FrmVehiculos() {
        this(new GestorAlquileres());
    }

    public FrmVehiculos(GestorAlquileres gestor) {
        initComponents();
        this.gestor = gestor;
        AccionesMenu.vincular(this, gestor, FrmVehiculos::new,
                mniGuardar, mniCargar, mniSalir, mniLimpiar, mniEliminar,
                this::confirmarSalida, null, this::eliminarVehiculo);
        AccionesMenu.vincularExportacion(this, gestor, mniExportar);
        AccionesMenu.vincularAcercaDe(this, mniAcercaDe);

        // CONFIGURAR ENCABEZADOS DE LA TABLA
        javax.swing.table.DefaultTableCellRenderer encabezado
                = new javax.swing.table.DefaultTableCellRenderer() {

            @Override
            public java.awt.Component getTableCellRendererComponent(
                    javax.swing.JTable table, Object value,
                    boolean isSelected, boolean hasFocus,
                    int row, int column) {

                super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);

                setBackground(new java.awt.Color(224, 221, 246));
                setForeground(new java.awt.Color(16, 43, 80));
                setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 13));
                setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
                setOpaque(true);

                return this;
            }
        };

        tblVehiculosRegistrados.getTableHeader()
                .setDefaultRenderer(encabezado);

        // CONFIGURAR ANCHO DE LAS COLUMNAS
        tblVehiculosRegistrados.getColumnModel()
                .getColumn(0).setPreferredWidth(250);

        tblVehiculosRegistrados.getColumnModel()
                .getColumn(1).setPreferredWidth(125);

        tblVehiculosRegistrados.getColumnModel()
                .getColumn(2).setPreferredWidth(180);

        tblVehiculosRegistrados.getColumnModel()
                .getColumn(3).setPreferredWidth(145);

        tblVehiculosRegistrados.getColumnModel()
                .getColumn(4).setPreferredWidth(150);

        // CONFIGURAR ALINEACION DE LAS COLUMNAS
        javax.swing.table.DefaultTableCellRenderer centrado
                = new javax.swing.table.DefaultTableCellRenderer();

        centrado.setHorizontalAlignment(
                javax.swing.SwingConstants.CENTER);

        tblVehiculosRegistrados.getColumnModel()
                .getColumn(1).setCellRenderer(centrado);

        tblVehiculosRegistrados.getColumnModel()
                .getColumn(2).setCellRenderer(centrado);

        // CONFIGURAR FORMATO MONETARIO
        javax.swing.table.DefaultTableCellRenderer formatoMoneda
                = new javax.swing.table.DefaultTableCellRenderer() {

            @Override
            protected void setValue(Object value) {

                if (value instanceof Number) {
                    setText(String.format("$%.2f",
                            ((Number) value).doubleValue()));
                } else {
                    super.setValue(value);
                }
            }
        };

        formatoMoneda.setHorizontalAlignment(
                javax.swing.SwingConstants.CENTER);

        tblVehiculosRegistrados.getColumnModel()
                .getColumn(3).setCellRenderer(formatoMoneda);

        // CONFIGURAR COLORES DE LOS ESTADOS
        javax.swing.table.DefaultTableCellRenderer estado
                = new javax.swing.table.DefaultTableCellRenderer() {

            @Override
            public java.awt.Component getTableCellRendererComponent(
                    javax.swing.JTable table, Object value,
                    boolean isSelected, boolean hasFocus,
                    int row, int column) {

                super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);

                setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
                setOpaque(true);

                if (!isSelected) {

                    if ("Disponible".equals(value)) {
                        setBackground(new java.awt.Color(214, 213, 250));
                        setForeground(new java.awt.Color(16, 43, 80));

                    } else if ("Alquilado".equals(value)) {
                        setBackground(new java.awt.Color(255, 216, 194));
                        setForeground(new java.awt.Color(148, 66, 14));

                    } else {
                        setBackground(table.getBackground());
                        setForeground(table.getForeground());
                    }
                }

                return this;
            }
        };

        tblVehiculosRegistrados.getColumnModel()
                .getColumn(4).setCellRenderer(estado);

        // CARGAR CATALOGO DE VEHICULOS
        cargarVehiculos();
        actualizarIndicadores();

        // CONFIGURAR ORDENAMIENTO DE LA TABLA
        ordenador = new TableRowSorter<>(
                (DefaultTableModel) tblVehiculosRegistrados.getModel());

        tblVehiculosRegistrados.setRowSorter(ordenador);

    }//Fin Constructor

    // METODOS AGREGADOS
    private void cargarVehiculos() {

        DefaultTableModel modeloTabla
                = (DefaultTableModel) tblVehiculosRegistrados.getModel();

        modeloTabla.setRowCount(0);

        for (Vehiculo vehiculo : gestor.obtenerVehiculos()) {

            String estado = vehiculo.isDisponible()
                    ? "Disponible" : "Alquilado";

            modeloTabla.addRow(new Object[]{
                vehiculo.getModelo(),
                vehiculo.getCategoria(),
                vehiculo.getCaracteristica(),
                vehiculo.getTarifaDiaria(),
                estado
            });
        }
    }

    private void actualizarIndicadores() {

        int totalVehiculos = gestor.obtenerVehiculos().size();
        int disponibles = 0;
        int alquilados = 0;
        double sumaTarifas = 0;
        double tarifaPromedio = 0;

        for (Vehiculo vehiculo : gestor.obtenerVehiculos()) {

            if (vehiculo.isDisponible()) {
                disponibles++;
            } else {
                alquilados++;
            }

            sumaTarifas += vehiculo.getTarifaDiaria();
        }

        if (totalVehiculos > 0) {
            tarifaPromedio = sumaTarifas / totalVehiculos;
        }

        // ACTUALIZAR TARJETAS
        lblValorTotalVehiculos.setText(String.valueOf(totalVehiculos));
        lblValorDisponibles.setText(String.valueOf(disponibles));
        lblValorAlquilados.setText(String.valueOf(alquilados));
        lblValorTarifaPromedio.setText(String.format("$%.2f", tarifaPromedio));

        // ACTUALIZAR RESUMEN DE DISPONIBILIDAD
        lblDetalleResumenDisponibilidad.setText(
                "Total: " + totalVehiculos
                + " | Disponibles: " + disponibles
                + " | Alquilados: " + alquilados);
    }

    private void filtrarVehiculos() {

        String texto = txtBuscarVehiculo.getText().trim();

        if (texto.isEmpty()) {

            ordenador.setRowFilter(null);

        } else {

            ordenador.setRowFilter(
                    RowFilter.regexFilter(
                            "(?i)" + java.util.regex.Pattern.quote(texto)));
        }
    }

    private void registrarVehiculo() {

        // CAMPOS GENERALES
        JTextField txtModelo = new JTextField();
        JTextField txtTarifa = new JTextField();

        // SELECCION DE CATEGORIA
        JRadioButton rbEconomico = new JRadioButton("Económico", true);
        JRadioButton rbSUV = new JRadioButton("SUV");
        JRadioButton rbPickup = new JRadioButton("Pickup");

        ButtonGroup grupoCategorias = new ButtonGroup();
        grupoCategorias.add(rbEconomico);
        grupoCategorias.add(rbSUV);
        grupoCategorias.add(rbPickup);

        JPanel pnlCategorias = new JPanel();
        pnlCategorias.add(rbEconomico);
        pnlCategorias.add(rbSUV);
        pnlCategorias.add(rbPickup);

        // CAMPOS ESPECIFICOS
        JTextField txtConsumo = new JTextField();
        JTextField txtPasajeros = new JTextField();
        JTextField txtCapacidadCarga = new JTextField();

        JPanel pnlEconomico = new JPanel(new GridLayout(2, 1));
        pnlEconomico.add(new JLabel("Consumo de combustible (L/100 km):"));
        pnlEconomico.add(txtConsumo);

        JPanel pnlSUV = new JPanel(new GridLayout(2, 1));
        pnlSUV.add(new JLabel("Cantidad de pasajeros:"));
        pnlSUV.add(txtPasajeros);

        JPanel pnlPickup = new JPanel(new GridLayout(2, 1));
        pnlPickup.add(new JLabel("Capacidad de carga (kg):"));
        pnlPickup.add(txtCapacidadCarga);

        // DISTRIBUCION DINAMICA DE CAMPOS
        CardLayout distribucion = new CardLayout();
        JPanel pnlCaracteristicas = new JPanel(distribucion);

        pnlCaracteristicas.add(pnlEconomico, "Economico");
        pnlCaracteristicas.add(pnlSUV, "SUV");
        pnlCaracteristicas.add(pnlPickup, "Pickup");

        // ESTADO INICIAL
        txtConsumo.setEnabled(true);
        txtPasajeros.setEnabled(false);
        txtCapacidadCarga.setEnabled(false);

        // EVENTOS DE SELECCION
        rbEconomico.addActionListener(e -> {
            distribucion.show(pnlCaracteristicas, "Economico");

            txtConsumo.setEnabled(true);
            txtPasajeros.setEnabled(false);
            txtCapacidadCarga.setEnabled(false);
        });

        rbSUV.addActionListener(e -> {
            distribucion.show(pnlCaracteristicas, "SUV");

            txtConsumo.setEnabled(false);
            txtPasajeros.setEnabled(true);
            txtCapacidadCarga.setEnabled(false);
        });

        rbPickup.addActionListener(e -> {
            distribucion.show(pnlCaracteristicas, "Pickup");

            txtConsumo.setEnabled(false);
            txtPasajeros.setEnabled(false);
            txtCapacidadCarga.setEnabled(true);
        });

        Object[] campos = {
            "Modelo del vehículo:", txtModelo,
            "Categoría:", pnlCategorias,
            "Tarifa por día ($):", txtTarifa,
            pnlCaracteristicas
        };

        int opcion = JOptionPane.showConfirmDialog(
                this,
                campos,
                "Registrar nuevo vehículo",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (opcion == JOptionPane.OK_OPTION) {

            try {
                String modelo = txtModelo.getText().trim();

                double tarifa = Double.parseDouble(
                        txtTarifa.getText().trim());

                Vehiculo vehiculo;

                // CREAR INSTANCIA SEGUN LA CATEGORIA
                if (rbEconomico.isSelected()) {

                    double consumo = Double.parseDouble(
                            txtConsumo.getText().trim());

                    vehiculo = new VehiculoEconomico(
                            modelo, tarifa, true, consumo);

                } else if (rbSUV.isSelected()) {

                    int pasajeros = Integer.parseInt(
                            txtPasajeros.getText().trim());

                    vehiculo = new VehiculoSUV(
                            modelo, tarifa, true, pasajeros);

                } else {

                    double capacidadCarga = Double.parseDouble(
                            txtCapacidadCarga.getText().trim());

                    vehiculo = new VehiculoPickup(
                            modelo, tarifa, true, capacidadCarga);
                }

                // REGISTRAR VEHICULO
                gestor.registrarVehiculo(vehiculo);

                cargarVehiculos();
                actualizarIndicadores();

                JOptionPane.showMessageDialog(
                        this,
                        "Vehículo registrado correctamente.");

            } catch (NumberFormatException e) {

                JOptionPane.showMessageDialog(
                        this,
                        "Debe ingresar valores numéricos válidos.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);

            } catch (IllegalArgumentException e) {

                JOptionPane.showMessageDialog(
                        this,
                        e.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void editarVehiculo() {

        int filaSeleccionada = tblVehiculosRegistrados.getSelectedRow();

        // VALIDAR QUE EXISTA UN VEHICULO SELECCIONADO
        if (filaSeleccionada == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Debe seleccionar un vehículo.",
                    "Advertencia",
                    JOptionPane.WARNING_MESSAGE);

            return;
        }

        // OBTENER VEHICULO SELECCIONADO
        int filaModelo = tblVehiculosRegistrados
                .convertRowIndexToModel(filaSeleccionada);

        Vehiculo vehiculo = gestor.obtenerVehiculos().get(filaModelo);

        // CAMPOS GENERALES
        JTextField txtModelo = new JTextField(vehiculo.getModelo());

        JTextField txtTarifa = new JTextField(
                String.valueOf(vehiculo.getTarifaDiaria()));

        // CAMPO ESPECIFICO DE LA SUBCLASE
        JTextField txtCaracteristica = new JTextField();

        String etiquetaCaracteristica;

        if (vehiculo instanceof VehiculoEconomico) {

            VehiculoEconomico economico = (VehiculoEconomico) vehiculo;

            etiquetaCaracteristica = "Consumo de combustible (L/100 km):";

            txtCaracteristica.setText(
                    String.valueOf(economico.getConsumoCombustible()));

        } else if (vehiculo instanceof VehiculoSUV) {

            VehiculoSUV suv = (VehiculoSUV) vehiculo;

            etiquetaCaracteristica = "Cantidad de pasajeros:";

            txtCaracteristica.setText(
                    String.valueOf(suv.getCantidadPasajeros()));

        } else if (vehiculo instanceof VehiculoPickup) {

            VehiculoPickup pickup = (VehiculoPickup) vehiculo;

            etiquetaCaracteristica = "Capacidad de carga (kg):";

            txtCaracteristica.setText(
                    String.valueOf(pickup.getCapacidadCarga()));

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Categoría de vehículo no reconocida.");

            return;
        }

        // MOSTRAR CAMPOS PARA EDICION
        Object[] campos = {
            "Modelo del vehículo:", txtModelo,
            "Categoría: " + vehiculo.getCategoria(),
            "Tarifa por día ($):", txtTarifa,
            etiquetaCaracteristica, txtCaracteristica
        };

        int opcion = JOptionPane.showConfirmDialog(
                this,
                campos,
                "Editar vehículo",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (opcion == JOptionPane.OK_OPTION) {

            try {

                String modelo = txtModelo.getText().trim();

                double tarifa = Double.parseDouble(
                        txtTarifa.getText().trim());

                String caracteristica = txtCaracteristica.getText().trim();

                // MODIFICAR VEHICULO MEDIANTE EL GESTOR
                gestor.modificarVehiculo(
                        vehiculo,
                        modelo,
                        tarifa,
                        caracteristica);

                // ACTUALIZAR TABLA E INDICADORES
                cargarVehiculos();
                actualizarIndicadores();

                JOptionPane.showMessageDialog(
                        this,
                        "Vehículo actualizado correctamente.");

            } catch (NumberFormatException e) {

                JOptionPane.showMessageDialog(
                        this,
                        "Debe ingresar valores numéricos válidos.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);

            } catch (IllegalArgumentException e) {

                JOptionPane.showMessageDialog(
                        this,
                        e.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void eliminarVehiculo() {

        int filaSeleccionada = tblVehiculosRegistrados.getSelectedRow();

        // VALIDAR QUE EXISTA UNA FILA SELECCIONADA
        if (filaSeleccionada == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Debe seleccionar un vehículo.",
                    "Advertencia",
                    JOptionPane.WARNING_MESSAGE);

            return;
        }

        // OBTENER EL VEHICULO SELECCIONADO
        int filaModelo = tblVehiculosRegistrados
                .convertRowIndexToModel(filaSeleccionada);

        Vehiculo vehiculo = gestor.obtenerVehiculos().get(filaModelo);

        // SOLICITAR CONFIRMACION
        int opcion = JOptionPane.showConfirmDialog(
                this,
                "¿Desea eliminar el vehículo "
                + vehiculo.getModelo() + "?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            // ELIMINAR VEHICULO
            gestor.eliminarVehiculo(vehiculo);

            // ACTUALIZAR CATALOGO E INDICADORES
            actualizarCatalogo();

            JOptionPane.showMessageDialog(
                    this,
                    "Vehículo eliminado correctamente.");

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizarCatalogo() {

        txtBuscarVehiculo.setText("");

        ordenador.setRowFilter(null);

        cargarVehiculos();

        actualizarIndicadores();

        tblVehiculosRegistrados.clearSelection();
    }
    
    private void regresarInicio() {

        FrmPrincipal formularioPrincipal = new FrmPrincipal(gestor);

        formularioPrincipal.setLocationRelativeTo(null);
        formularioPrincipal.setVisible(true);

        this.dispose();
    }
  
    private void abrirClientes() {

        FrmClientes formularioClientes = new FrmClientes(gestor);

        formularioClientes.setLocationRelativeTo(null);
        formularioClientes.setVisible(true);

        this.dispose();
    }

    private void confirmarSalida() {

        int opcion = JOptionPane.showConfirmDialog(
                this,
                "¿Desea salir del sistema?",
                "Confirmar salida",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (opcion == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    private void abrirAlquileres() {
        FrmAlquileres frm = new FrmAlquileres(gestor);
        frm.setLocationRelativeTo(null);
        frm.setVisible(true);
        dispose();
    }

    

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        mbrVehiculos = new javax.swing.JMenuBar();
        mnuArchivo = new javax.swing.JMenu();
        mniGuardar = new javax.swing.JMenuItem();
        mniCargar = new javax.swing.JMenuItem();
        mniExportar = new javax.swing.JMenuItem();
        jSeparatorArchivo = new javax.swing.JPopupMenu.Separator();
        mniSalir = new javax.swing.JMenuItem();
        mnuGestion = new javax.swing.JMenu();
        mniLimpiar = new javax.swing.JMenuItem();
        mniEliminar = new javax.swing.JMenuItem();
        mnuAyuda = new javax.swing.JMenu();
        mniAcercaDe = new javax.swing.JMenuItem();

        pnlMenuLateralVehiculos = new javax.swing.JPanel();
        lblLogoVehiculos = new javax.swing.JLabel();
        lblNombreSistemaVehiculos = new javax.swing.JLabel();
        sepLogoMenuVehiculos = new javax.swing.JSeparator();
        btnInicioVehiculos = new javax.swing.JButton();
        btnClientesVehiculos = new javax.swing.JButton();
        btnVehiculosVehiculos = new javax.swing.JButton();
        btnAlquileresVehiculos = new javax.swing.JButton();
        btnSalirVehiculos = new javax.swing.JButton();
        sepOpcionesVehiculos = new javax.swing.JSeparator();
        pnlPrincipalVehiculos = new javax.swing.JPanel();
        pnlEncabezadoVehiculos = new javax.swing.JPanel();
        lblIconoEncabezadoVehiculos = new javax.swing.JLabel();
        lblTituloVehiculos = new javax.swing.JLabel();
        lblSubtituloVehiculos = new javax.swing.JLabel();
        sepEncabezadoVehiculos = new javax.swing.JSeparator();
        pnlCatalogoVehiculos = new javax.swing.JPanel();
        lblIconoTituloCatalogo = new javax.swing.JLabel();
        lblTituloCatalogo = new javax.swing.JLabel();
        txtBuscarVehiculo = new javax.swing.JTextField();
        scrVehiculosRegistrados = new javax.swing.JScrollPane();
        tblVehiculosRegistrados = new javax.swing.JTable();
        btnNuevoVehiculo = new javax.swing.JButton();
        btnEditarVehiculo = new javax.swing.JButton();
        btnEliminarVehiculo = new javax.swing.JButton();
        pnlResumenDisponibilidad = new javax.swing.JPanel();
        lblIconoResumenDisponibilidad = new javax.swing.JLabel();
        lblTituloResumenDisponibilidad = new javax.swing.JLabel();
        lblDetalleResumenDisponibilidad = new javax.swing.JLabel();
        lblIconoBuscarVehiculos = new javax.swing.JLabel();
        pnlTarjetaTotalVehiculos = new javax.swing.JPanel();
        lblIconoTotalVehiculos = new javax.swing.JLabel();
        lblTextoTotalVehiculos = new javax.swing.JLabel();
        lblValorTotalVehiculos = new javax.swing.JLabel();
        pnlTarjetaDisponibles = new javax.swing.JPanel();
        lblIconoDisponibles = new javax.swing.JLabel();
        lblTextoDisponibles = new javax.swing.JLabel();
        lblValorDisponibles = new javax.swing.JLabel();
        pnlTarjetaAlquilados = new javax.swing.JPanel();
        lblIconoAlquilados = new javax.swing.JLabel();
        lblTextoAlquilados = new javax.swing.JLabel();
        lblValorAlquilados = new javax.swing.JLabel();
        pnlTarjetaTarifaPromedio = new javax.swing.JPanel();
        lblIconoTarifaPromedio = new javax.swing.JLabel();
        lblTextoTarifaPromedio = new javax.swing.JLabel();
        lblValorTarifaPromedio = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Catálogo de Vehículos");
        setBackground(new java.awt.Color(243, 246, 252));

        pnlMenuLateralVehiculos.setBackground(new java.awt.Color(16, 43, 80));
        pnlMenuLateralVehiculos.setPreferredSize(new java.awt.Dimension(230, 700));

        lblLogoVehiculos.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblLogoVehiculos.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/menu/96px/logo_automovil.png"))); // NOI18N

        lblNombreSistemaVehiculos.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblNombreSistemaVehiculos.setForeground(new java.awt.Color(255, 255, 255));
        lblNombreSistemaVehiculos.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblNombreSistemaVehiculos.setText("<html><center>Alquiler de<br>Vehículos</center></html>");

        sepLogoMenuVehiculos.setBackground(new java.awt.Color(111, 163, 220));
        sepLogoMenuVehiculos.setForeground(new java.awt.Color(111, 163, 220));

        btnInicioVehiculos.setBackground(new java.awt.Color(32, 59, 102));
        btnInicioVehiculos.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnInicioVehiculos.setForeground(new java.awt.Color(255, 255, 255));
        btnInicioVehiculos.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/menu/24px/inicio.png"))); // NOI18N
        btnInicioVehiculos.setText("Inicio");
        btnInicioVehiculos.setFocusPainted(false);
        btnInicioVehiculos.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnInicioVehiculos.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        btnInicioVehiculos.setIconTextGap(12);
        btnInicioVehiculos.setMargin(new java.awt.Insets(2, 15, 2, 2));
        btnInicioVehiculos.setPreferredSize(new java.awt.Dimension(185, 42));
        btnInicioVehiculos.addActionListener(this::btnInicioVehiculosActionPerformed);

        btnClientesVehiculos.setBackground(new java.awt.Color(32, 59, 102));
        btnClientesVehiculos.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnClientesVehiculos.setForeground(new java.awt.Color(255, 255, 255));
        btnClientesVehiculos.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/menu/24px/clientes.png"))); // NOI18N
        btnClientesVehiculos.setText("Clientes");
        btnClientesVehiculos.setFocusPainted(false);
        btnClientesVehiculos.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnClientesVehiculos.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        btnClientesVehiculos.setIconTextGap(12);
        btnClientesVehiculos.setMargin(new java.awt.Insets(2, 15, 2, 2));
        btnClientesVehiculos.setOpaque(true);
        btnClientesVehiculos.setPreferredSize(new java.awt.Dimension(185, 42));
        btnClientesVehiculos.addActionListener(this::btnClientesVehiculosActionPerformed);

        btnVehiculosVehiculos.setBackground(new java.awt.Color(32, 59, 102));
        btnVehiculosVehiculos.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnVehiculosVehiculos.setForeground(new java.awt.Color(255, 255, 255));
        btnVehiculosVehiculos.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/menu/24px/vehiculos.png"))); // NOI18N
        btnVehiculosVehiculos.setText("Vehículos");
        btnVehiculosVehiculos.setFocusPainted(false);
        btnVehiculosVehiculos.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnVehiculosVehiculos.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        btnVehiculosVehiculos.setIconTextGap(12);
        btnVehiculosVehiculos.setMargin(new java.awt.Insets(2, 15, 2, 2));
        btnVehiculosVehiculos.setPreferredSize(new java.awt.Dimension(185, 42));

        btnAlquileresVehiculos.setBackground(new java.awt.Color(32, 59, 102));
        btnAlquileresVehiculos.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnAlquileresVehiculos.setForeground(new java.awt.Color(255, 255, 255));
        btnAlquileresVehiculos.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/menu/24px/alquileres.png"))); // NOI18N
        btnAlquileresVehiculos.setText("Alquileres");
        btnAlquileresVehiculos.setFocusPainted(false);
        btnAlquileresVehiculos.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnAlquileresVehiculos.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        btnAlquileresVehiculos.setIconTextGap(12);
        btnAlquileresVehiculos.setMargin(new java.awt.Insets(2, 15, 2, 2));
        btnAlquileresVehiculos.setPreferredSize(new java.awt.Dimension(185, 42));
        btnAlquileresVehiculos.addActionListener(this::btnAlquileresVehiculosActionPerformed);

        btnSalirVehiculos.setBackground(new java.awt.Color(32, 59, 102));
        btnSalirVehiculos.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnSalirVehiculos.setForeground(new java.awt.Color(255, 255, 255));
        btnSalirVehiculos.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/menu/24px/salir.png"))); // NOI18N
        btnSalirVehiculos.setText("SALIR");
        btnSalirVehiculos.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnSalirVehiculos.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        btnSalirVehiculos.setIconTextGap(12);
        btnSalirVehiculos.setMargin(new java.awt.Insets(2, 15, 3, 2));
        btnSalirVehiculos.setPreferredSize(new java.awt.Dimension(185, 42));
        btnSalirVehiculos.addActionListener(this::btnSalirVehiculosActionPerformed);

        sepOpcionesVehiculos.setForeground(new java.awt.Color(111, 163, 220));

        javax.swing.GroupLayout pnlMenuLateralVehiculosLayout = new javax.swing.GroupLayout(pnlMenuLateralVehiculos);
        pnlMenuLateralVehiculos.setLayout(pnlMenuLateralVehiculosLayout);
        pnlMenuLateralVehiculosLayout.setHorizontalGroup(
            pnlMenuLateralVehiculosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlMenuLateralVehiculosLayout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addGroup(pnlMenuLateralVehiculosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlMenuLateralVehiculosLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addGroup(pnlMenuLateralVehiculosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(lblLogoVehiculos)
                            .addComponent(lblNombreSistemaVehiculos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(66, 66, 66))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlMenuLateralVehiculosLayout.createSequentialGroup()
                        .addGroup(pnlMenuLateralVehiculosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(btnInicioVehiculos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(sepLogoMenuVehiculos, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnClientesVehiculos, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(19, 19, 19))
                    .addGroup(pnlMenuLateralVehiculosLayout.createSequentialGroup()
                        .addGroup(pnlMenuLateralVehiculosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(btnSalirVehiculos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnAlquileresVehiculos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnVehiculosVehiculos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(sepOpcionesVehiculos))
                        .addGap(0, 0, Short.MAX_VALUE))))
        );
        pnlMenuLateralVehiculosLayout.setVerticalGroup(
            pnlMenuLateralVehiculosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlMenuLateralVehiculosLayout.createSequentialGroup()
                .addGap(33, 33, 33)
                .addComponent(lblLogoVehiculos, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblNombreSistemaVehiculos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(sepLogoMenuVehiculos, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(54, 54, 54)
                .addComponent(btnInicioVehiculos, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnClientesVehiculos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnVehiculosVehiculos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnAlquileresVehiculos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(sepOpcionesVehiculos, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnSalirVehiculos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(169, Short.MAX_VALUE))
        );

        pnlPrincipalVehiculos.setBackground(new java.awt.Color(243, 246, 252));

        pnlEncabezadoVehiculos.setBackground(new java.awt.Color(32, 59, 102));

        lblIconoEncabezadoVehiculos.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/menu/64px/panel_principal.png"))); // NOI18N

        lblTituloVehiculos.setBackground(new java.awt.Color(32, 59, 102));
        lblTituloVehiculos.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblTituloVehiculos.setForeground(new java.awt.Color(255, 255, 255));
        lblTituloVehiculos.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblTituloVehiculos.setText("Catálogo de Vehículos");

        lblSubtituloVehiculos.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblSubtituloVehiculos.setForeground(new java.awt.Color(205, 220, 241));
        lblSubtituloVehiculos.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblSubtituloVehiculos.setText("Consulta y disponibilidad de vehículos");

        sepEncabezadoVehiculos.setForeground(new java.awt.Color(205, 220, 241));
        sepEncabezadoVehiculos.setOrientation(javax.swing.SwingConstants.VERTICAL);

        javax.swing.GroupLayout pnlEncabezadoVehiculosLayout = new javax.swing.GroupLayout(pnlEncabezadoVehiculos);
        pnlEncabezadoVehiculos.setLayout(pnlEncabezadoVehiculosLayout);
        pnlEncabezadoVehiculosLayout.setHorizontalGroup(
            pnlEncabezadoVehiculosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlEncabezadoVehiculosLayout.createSequentialGroup()
                .addGap(45, 45, 45)
                .addComponent(lblIconoEncabezadoVehiculos)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(sepEncabezadoVehiculos, javax.swing.GroupLayout.PREFERRED_SIZE, 11, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlEncabezadoVehiculosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTituloVehiculos)
                    .addComponent(lblSubtituloVehiculos, javax.swing.GroupLayout.PREFERRED_SIZE, 244, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(594, Short.MAX_VALUE))
        );
        pnlEncabezadoVehiculosLayout.setVerticalGroup(
            pnlEncabezadoVehiculosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlEncabezadoVehiculosLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(pnlEncabezadoVehiculosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(sepEncabezadoVehiculos, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlEncabezadoVehiculosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addComponent(lblIconoEncabezadoVehiculos, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, pnlEncabezadoVehiculosLayout.createSequentialGroup()
                            .addComponent(lblTituloVehiculos)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(lblSubtituloVehiculos))))
                .addContainerGap(22, Short.MAX_VALUE))
        );

        pnlCatalogoVehiculos.setBackground(new java.awt.Color(255, 255, 255));
        pnlCatalogoVehiculos.setPreferredSize(new java.awt.Dimension(930, 530));

        lblIconoTituloCatalogo.setBackground(new java.awt.Color(214, 200, 250));
        lblIconoTituloCatalogo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/indicadores_y_tarjetas/48px/vehiculos_morado.png"))); // NOI18N
        lblIconoTituloCatalogo.setOpaque(true);

        lblTituloCatalogo.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblTituloCatalogo.setForeground(new java.awt.Color(16, 43, 80));
        lblTituloCatalogo.setText("Vehículos disponibles");

        txtBuscarVehiculo.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtBuscarVehiculo.setForeground(new java.awt.Color(16, 43, 80));
        txtBuscarVehiculo.setPreferredSize(new java.awt.Dimension(420, 35));
        txtBuscarVehiculo.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtBuscarVehiculoKeyReleased(evt);
            }
        });

        scrVehiculosRegistrados.setPreferredSize(new java.awt.Dimension(890, 220));

        tblVehiculosRegistrados.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        tblVehiculosRegistrados.setForeground(new java.awt.Color(16, 43, 80));
        tblVehiculosRegistrados.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Modelo", "Categoría", "Característica", "Tarifa por día", "Estado"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.Double.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblVehiculosRegistrados.setFillsViewportHeight(true);
        tblVehiculosRegistrados.setGridColor(new java.awt.Color(225, 230, 238));
        tblVehiculosRegistrados.setRowHeight(35);
        tblVehiculosRegistrados.setSelectionBackground(new java.awt.Color(224, 221, 246));
        tblVehiculosRegistrados.setSelectionForeground(new java.awt.Color(16, 43, 80));
        scrVehiculosRegistrados.setViewportView(tblVehiculosRegistrados);

        btnNuevoVehiculo.setBackground(new java.awt.Color(32, 59, 102));
        btnNuevoVehiculo.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnNuevoVehiculo.setForeground(new java.awt.Color(255, 255, 255));
        btnNuevoVehiculo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/acciones/24px/nuevo_blanco.png"))); // NOI18N
        btnNuevoVehiculo.setText("Nuevo");
        btnNuevoVehiculo.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnNuevoVehiculo.setFocusPainted(false);
        btnNuevoVehiculo.setIconTextGap(8);
        btnNuevoVehiculo.setPreferredSize(new java.awt.Dimension(130, 42));
        btnNuevoVehiculo.addActionListener(this::btnNuevoVehiculoActionPerformed);

        btnEditarVehiculo.setBackground(new java.awt.Color(234, 227, 250));
        btnEditarVehiculo.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnEditarVehiculo.setForeground(new java.awt.Color(105, 85, 172));
        btnEditarVehiculo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/acciones/24px/editar_morado.png"))); // NOI18N
        btnEditarVehiculo.setText("Editar");
        btnEditarVehiculo.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnEditarVehiculo.setFocusPainted(false);
        btnEditarVehiculo.setIconTextGap(8);
        btnEditarVehiculo.setPreferredSize(new java.awt.Dimension(130, 42));
        btnEditarVehiculo.addActionListener(this::btnEditarVehiculoActionPerformed);

        btnEliminarVehiculo.setBackground(new java.awt.Color(253, 226, 226));
        btnEliminarVehiculo.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnEliminarVehiculo.setForeground(new java.awt.Color(185, 28, 28));
        btnEliminarVehiculo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/estados_y_resumenes/24px/advertencia.png"))); // NOI18N
        btnEliminarVehiculo.setText("Eliminar");
        btnEliminarVehiculo.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnEliminarVehiculo.setFocusPainted(false);
        btnEliminarVehiculo.setIconTextGap(8);
        btnEliminarVehiculo.setPreferredSize(new java.awt.Dimension(130, 42));
        btnEliminarVehiculo.addActionListener(this::btnEliminarVehiculoActionPerformed);

        pnlResumenDisponibilidad.setBackground(new java.awt.Color(221, 238, 255));

        lblIconoResumenDisponibilidad.setBackground(new java.awt.Color(188, 222, 250));
        lblIconoResumenDisponibilidad.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/estados_y_resumenes/48px/resumen_barras_azul.png"))); // NOI18N
        lblIconoResumenDisponibilidad.setOpaque(true);

        lblTituloResumenDisponibilidad.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTituloResumenDisponibilidad.setForeground(new java.awt.Color(16, 43, 80));
        lblTituloResumenDisponibilidad.setText("Resumen de disponibilidad");

        lblDetalleResumenDisponibilidad.setForeground(new java.awt.Color(16, 43, 80));
        lblDetalleResumenDisponibilidad.setText("Total: 0 | Disponibles: 0 | Alquilados: 0");

        javax.swing.GroupLayout pnlResumenDisponibilidadLayout = new javax.swing.GroupLayout(pnlResumenDisponibilidad);
        pnlResumenDisponibilidad.setLayout(pnlResumenDisponibilidadLayout);
        pnlResumenDisponibilidadLayout.setHorizontalGroup(
            pnlResumenDisponibilidadLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlResumenDisponibilidadLayout.createSequentialGroup()
                .addGap(33, 33, 33)
                .addComponent(lblIconoResumenDisponibilidad)
                .addGap(18, 18, 18)
                .addGroup(pnlResumenDisponibilidadLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblDetalleResumenDisponibilidad)
                    .addComponent(lblTituloResumenDisponibilidad))
                .addContainerGap(103, Short.MAX_VALUE))
        );
        pnlResumenDisponibilidadLayout.setVerticalGroup(
            pnlResumenDisponibilidadLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlResumenDisponibilidadLayout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(pnlResumenDisponibilidadLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(pnlResumenDisponibilidadLayout.createSequentialGroup()
                        .addComponent(lblTituloResumenDisponibilidad)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblDetalleResumenDisponibilidad))
                    .addComponent(lblIconoResumenDisponibilidad))
                .addContainerGap(15, Short.MAX_VALUE))
        );

        lblIconoBuscarVehiculos.setForeground(new java.awt.Color(68, 83, 107));
        lblIconoBuscarVehiculos.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/acciones/32px/buscar.png"))); // NOI18N

        javax.swing.GroupLayout pnlCatalogoVehiculosLayout = new javax.swing.GroupLayout(pnlCatalogoVehiculos);
        pnlCatalogoVehiculos.setLayout(pnlCatalogoVehiculosLayout);
        pnlCatalogoVehiculosLayout.setHorizontalGroup(
            pnlCatalogoVehiculosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCatalogoVehiculosLayout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addGroup(pnlCatalogoVehiculosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlCatalogoVehiculosLayout.createSequentialGroup()
                        .addComponent(txtBuscarVehiculo, javax.swing.GroupLayout.PREFERRED_SIZE, 427, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblIconoBuscarVehiculos))
                    .addGroup(pnlCatalogoVehiculosLayout.createSequentialGroup()
                        .addComponent(lblIconoTituloCatalogo)
                        .addGap(18, 18, 18)
                        .addComponent(lblTituloCatalogo, javax.swing.GroupLayout.PREFERRED_SIZE, 252, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlCatalogoVehiculosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addGroup(pnlCatalogoVehiculosLayout.createSequentialGroup()
                            .addComponent(btnNuevoVehiculo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(18, 18, 18)
                            .addComponent(btnEditarVehiculo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(18, 18, 18)
                            .addComponent(btnEliminarVehiculo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(pnlResumenDisponibilidad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addComponent(scrVehiculosRegistrados, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 890, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlCatalogoVehiculosLayout.setVerticalGroup(
            pnlCatalogoVehiculosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCatalogoVehiculosLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(pnlCatalogoVehiculosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblIconoTituloCatalogo)
                    .addGroup(pnlCatalogoVehiculosLayout.createSequentialGroup()
                        .addGap(10, 10, 10)
                        .addComponent(lblTituloCatalogo)))
                .addGap(18, 18, 18)
                .addGroup(pnlCatalogoVehiculosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlCatalogoVehiculosLayout.createSequentialGroup()
                        .addComponent(txtBuscarVehiculo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(scrVehiculosRegistrados, javax.swing.GroupLayout.PREFERRED_SIZE, 227, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(pnlCatalogoVehiculosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(pnlCatalogoVehiculosLayout.createSequentialGroup()
                                .addGap(10, 10, 10)
                                .addComponent(pnlResumenDisponibilidad, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(pnlCatalogoVehiculosLayout.createSequentialGroup()
                                .addGap(35, 35, 35)
                                .addGroup(pnlCatalogoVehiculosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(btnNuevoVehiculo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(btnEditarVehiculo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(btnEliminarVehiculo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                    .addComponent(lblIconoBuscarVehiculos))
                .addGap(104, 104, 104))
        );

        pnlTarjetaTotalVehiculos.setBackground(new java.awt.Color(221, 238, 255));
        pnlTarjetaTotalVehiculos.setPreferredSize(new java.awt.Dimension(220, 90));

        lblIconoTotalVehiculos.setBackground(new java.awt.Color(188, 222, 250));
        lblIconoTotalVehiculos.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblIconoTotalVehiculos.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/indicadores_y_tarjetas/48px/vehiculos_azul.png"))); // NOI18N
        lblIconoTotalVehiculos.setOpaque(true);

        lblTextoTotalVehiculos.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblTextoTotalVehiculos.setForeground(new java.awt.Color(16, 43, 80));
        lblTextoTotalVehiculos.setText("Total vehículos");

        lblValorTotalVehiculos.setFont(new java.awt.Font("Segoe UI", 1, 30)); // NOI18N
        lblValorTotalVehiculos.setForeground(new java.awt.Color(16, 43, 80));
        lblValorTotalVehiculos.setText("0");

        javax.swing.GroupLayout pnlTarjetaTotalVehiculosLayout = new javax.swing.GroupLayout(pnlTarjetaTotalVehiculos);
        pnlTarjetaTotalVehiculos.setLayout(pnlTarjetaTotalVehiculosLayout);
        pnlTarjetaTotalVehiculosLayout.setHorizontalGroup(
            pnlTarjetaTotalVehiculosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTarjetaTotalVehiculosLayout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(lblIconoTotalVehiculos)
                .addGap(18, 18, 18)
                .addGroup(pnlTarjetaTotalVehiculosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTextoTotalVehiculos)
                    .addComponent(lblValorTotalVehiculos))
                .addContainerGap(32, Short.MAX_VALUE))
        );
        pnlTarjetaTotalVehiculosLayout.setVerticalGroup(
            pnlTarjetaTotalVehiculosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTarjetaTotalVehiculosLayout.createSequentialGroup()
                .addContainerGap(20, Short.MAX_VALUE)
                .addGroup(pnlTarjetaTotalVehiculosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(lblIconoTotalVehiculos)
                    .addGroup(pnlTarjetaTotalVehiculosLayout.createSequentialGroup()
                        .addComponent(lblTextoTotalVehiculos)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblValorTotalVehiculos, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(14, 14, 14))
        );

        pnlTarjetaDisponibles.setBackground(new java.awt.Color(234, 227, 250));
        pnlTarjetaDisponibles.setPreferredSize(new java.awt.Dimension(220, 90));

        lblIconoDisponibles.setBackground(new java.awt.Color(214, 200, 250));
        lblIconoDisponibles.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/indicadores_y_tarjetas/48px/vehiculos_morado.png"))); // NOI18N
        lblIconoDisponibles.setOpaque(true);

        lblTextoDisponibles.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblTextoDisponibles.setForeground(new java.awt.Color(16, 43, 80));
        lblTextoDisponibles.setText("Disponibles");

        lblValorDisponibles.setFont(new java.awt.Font("Segoe UI", 1, 30)); // NOI18N
        lblValorDisponibles.setForeground(new java.awt.Color(16, 43, 80));
        lblValorDisponibles.setText("0");

        javax.swing.GroupLayout pnlTarjetaDisponiblesLayout = new javax.swing.GroupLayout(pnlTarjetaDisponibles);
        pnlTarjetaDisponibles.setLayout(pnlTarjetaDisponiblesLayout);
        pnlTarjetaDisponiblesLayout.setHorizontalGroup(
            pnlTarjetaDisponiblesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTarjetaDisponiblesLayout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(lblIconoDisponibles)
                .addGap(18, 18, 18)
                .addGroup(pnlTarjetaDisponiblesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTextoDisponibles)
                    .addComponent(lblValorDisponibles, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(53, Short.MAX_VALUE))
        );
        pnlTarjetaDisponiblesLayout.setVerticalGroup(
            pnlTarjetaDisponiblesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTarjetaDisponiblesLayout.createSequentialGroup()
                .addContainerGap(19, Short.MAX_VALUE)
                .addGroup(pnlTarjetaDisponiblesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(lblIconoDisponibles)
                    .addGroup(pnlTarjetaDisponiblesLayout.createSequentialGroup()
                        .addComponent(lblTextoDisponibles)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblValorDisponibles, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(15, 15, 15))
        );

        pnlTarjetaAlquilados.setBackground(new java.awt.Color(252, 232, 221));
        pnlTarjetaAlquilados.setPreferredSize(new java.awt.Dimension(220, 90));

        lblIconoAlquilados.setBackground(new java.awt.Color(255, 216, 194));
        lblIconoAlquilados.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/indicadores_y_tarjetas/48px/alquileres_naranja.png"))); // NOI18N
        lblIconoAlquilados.setOpaque(true);

        lblTextoAlquilados.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblTextoAlquilados.setForeground(new java.awt.Color(16, 43, 80));
        lblTextoAlquilados.setText("Alquilados");

        lblValorAlquilados.setFont(new java.awt.Font("Segoe UI", 1, 30)); // NOI18N
        lblValorAlquilados.setForeground(new java.awt.Color(16, 43, 80));
        lblValorAlquilados.setText("0");

        javax.swing.GroupLayout pnlTarjetaAlquiladosLayout = new javax.swing.GroupLayout(pnlTarjetaAlquilados);
        pnlTarjetaAlquilados.setLayout(pnlTarjetaAlquiladosLayout);
        pnlTarjetaAlquiladosLayout.setHorizontalGroup(
            pnlTarjetaAlquiladosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTarjetaAlquiladosLayout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addComponent(lblIconoAlquilados)
                .addGap(18, 18, 18)
                .addGroup(pnlTarjetaAlquiladosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTextoAlquilados)
                    .addComponent(lblValorAlquilados))
                .addContainerGap(62, Short.MAX_VALUE))
        );
        pnlTarjetaAlquiladosLayout.setVerticalGroup(
            pnlTarjetaAlquiladosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTarjetaAlquiladosLayout.createSequentialGroup()
                .addContainerGap(20, Short.MAX_VALUE)
                .addGroup(pnlTarjetaAlquiladosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(lblIconoAlquilados)
                    .addGroup(pnlTarjetaAlquiladosLayout.createSequentialGroup()
                        .addComponent(lblTextoAlquilados)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblValorAlquilados, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(14, 14, 14))
        );

        pnlTarjetaTarifaPromedio.setBackground(new java.awt.Color(255, 243, 214));
        pnlTarjetaTarifaPromedio.setPreferredSize(new java.awt.Dimension(220, 90));

        lblIconoTarifaPromedio.setBackground(new java.awt.Color(255, 235, 158));
        lblIconoTarifaPromedio.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/indicadores_y_tarjetas/48px/estado_tarifa.png"))); // NOI18N
        lblIconoTarifaPromedio.setOpaque(true);

        lblTextoTarifaPromedio.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblTextoTarifaPromedio.setForeground(new java.awt.Color(16, 43, 80));
        lblTextoTarifaPromedio.setText("Tarifa promedio");

        lblValorTarifaPromedio.setFont(new java.awt.Font("Segoe UI", 1, 30)); // NOI18N
        lblValorTarifaPromedio.setForeground(new java.awt.Color(16, 43, 80));
        lblValorTarifaPromedio.setText("$0.00");

        javax.swing.GroupLayout pnlTarjetaTarifaPromedioLayout = new javax.swing.GroupLayout(pnlTarjetaTarifaPromedio);
        pnlTarjetaTarifaPromedio.setLayout(pnlTarjetaTarifaPromedioLayout);
        pnlTarjetaTarifaPromedioLayout.setHorizontalGroup(
            pnlTarjetaTarifaPromedioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTarjetaTarifaPromedioLayout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addComponent(lblIconoTarifaPromedio)
                .addGap(18, 18, 18)
                .addGroup(pnlTarjetaTarifaPromedioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTextoTarifaPromedio)
                    .addComponent(lblValorTarifaPromedio))
                .addContainerGap(31, Short.MAX_VALUE))
        );
        pnlTarjetaTarifaPromedioLayout.setVerticalGroup(
            pnlTarjetaTarifaPromedioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTarjetaTarifaPromedioLayout.createSequentialGroup()
                .addContainerGap(20, Short.MAX_VALUE)
                .addGroup(pnlTarjetaTarifaPromedioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(lblValorTarifaPromedio, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlTarjetaTarifaPromedioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(lblTextoTarifaPromedio)
                        .addComponent(lblIconoTarifaPromedio)))
                .addGap(22, 22, 22))
        );

        javax.swing.GroupLayout pnlPrincipalVehiculosLayout = new javax.swing.GroupLayout(pnlPrincipalVehiculos);
        pnlPrincipalVehiculos.setLayout(pnlPrincipalVehiculosLayout);
        pnlPrincipalVehiculosLayout.setHorizontalGroup(
            pnlPrincipalVehiculosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlEncabezadoVehiculos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(pnlPrincipalVehiculosLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(pnlPrincipalVehiculosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(pnlCatalogoVehiculos, javax.swing.GroupLayout.DEFAULT_SIZE, 934, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlPrincipalVehiculosLayout.createSequentialGroup()
                        .addComponent(pnlTarjetaTotalVehiculos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(pnlTarjetaDisponibles, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(pnlTarjetaAlquilados, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(pnlTarjetaTarifaPromedio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlPrincipalVehiculosLayout.setVerticalGroup(
            pnlPrincipalVehiculosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPrincipalVehiculosLayout.createSequentialGroup()
                .addComponent(pnlEncabezadoVehiculos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 16, Short.MAX_VALUE)
                .addGroup(pnlPrincipalVehiculosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlTarjetaTotalVehiculos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(pnlTarjetaDisponibles, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(pnlTarjetaAlquilados, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(pnlTarjetaTarifaPromedio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(pnlCatalogoVehiculos, javax.swing.GroupLayout.PREFERRED_SIZE, 458, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlMenuLateralVehiculos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(pnlPrincipalVehiculos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlMenuLateralVehiculos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(pnlPrincipalVehiculos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        mbrVehiculos.setBackground(new java.awt.Color(243, 246, 252));

        mnuArchivo.setForeground(new java.awt.Color(32, 59, 102));
        mnuArchivo.setFont(new java.awt.Font("Segoe UI", 1, 13));
        mnuArchivo.setText("Archivo");
        mniGuardar.setForeground(new java.awt.Color(32, 59, 102));
        mniGuardar.setFont(new java.awt.Font("Segoe UI", 0, 13));
        mniGuardar.setText("Guardar");
        mnuArchivo.add(mniGuardar);
        mniCargar.setForeground(new java.awt.Color(32, 59, 102));
        mniCargar.setFont(new java.awt.Font("Segoe UI", 0, 13));
        mniCargar.setText("Cargar");
        mnuArchivo.add(mniCargar);
        mniExportar.setForeground(new java.awt.Color(32, 59, 102));
        mniExportar.setFont(new java.awt.Font("Segoe UI", 0, 13));
        mniExportar.setText("Exportar");
        mnuArchivo.add(mniExportar);
        mnuArchivo.add(jSeparatorArchivo);
        mniSalir.setForeground(new java.awt.Color(32, 59, 102));
        mniSalir.setFont(new java.awt.Font("Segoe UI", 0, 13));
        mniSalir.setText("Salir");
        mnuArchivo.add(mniSalir);
        mbrVehiculos.add(mnuArchivo);

        mnuGestion.setForeground(new java.awt.Color(32, 59, 102));
        mnuGestion.setFont(new java.awt.Font("Segoe UI", 1, 13));
        mnuGestion.setText("Gesti\u00f3n");
        mniLimpiar.setForeground(new java.awt.Color(32, 59, 102));
        mniLimpiar.setFont(new java.awt.Font("Segoe UI", 0, 13));
        mniLimpiar.setText("Limpiar formulario");
        mnuGestion.add(mniLimpiar);
        mniEliminar.setForeground(new java.awt.Color(32, 59, 102));
        mniEliminar.setFont(new java.awt.Font("Segoe UI", 0, 13));
        mniEliminar.setText("Eliminar seleccionado");
        mnuGestion.add(mniEliminar);
        mbrVehiculos.add(mnuGestion);

        mnuAyuda.setForeground(new java.awt.Color(32, 59, 102));
        mnuAyuda.setFont(new java.awt.Font("Segoe UI", 1, 13));
        mnuAyuda.setText("Ayuda");
        mniAcercaDe.setForeground(new java.awt.Color(32, 59, 102));
        mniAcercaDe.setFont(new java.awt.Font("Segoe UI", 0, 13));
        mniAcercaDe.setText("Acerca de");
        mnuAyuda.add(mniAcercaDe);
        mbrVehiculos.add(mnuAyuda);

        setJMenuBar(mbrVehiculos);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnInicioVehiculosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnInicioVehiculosActionPerformed
        // TODO add your handling code here:
        regresarInicio();
    }//GEN-LAST:event_btnInicioVehiculosActionPerformed

    private void btnSalirVehiculosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSalirVehiculosActionPerformed
        // TODO add your handling code here:
        confirmarSalida();
    }//GEN-LAST:event_btnSalirVehiculosActionPerformed

    private void btnNuevoVehiculoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevoVehiculoActionPerformed
        // TODO add your handling code here:
        registrarVehiculo();
    }//GEN-LAST:event_btnNuevoVehiculoActionPerformed

    private void txtBuscarVehiculoKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBuscarVehiculoKeyReleased
        // TODO add your handling code here:
        filtrarVehiculos();
    }//GEN-LAST:event_txtBuscarVehiculoKeyReleased

    private void btnEditarVehiculoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditarVehiculoActionPerformed
        // TODO add your handling code here:
        editarVehiculo();
    }//GEN-LAST:event_btnEditarVehiculoActionPerformed

    private void btnEliminarVehiculoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarVehiculoActionPerformed
        // TODO add your handling code here:
        eliminarVehiculo();
    }//GEN-LAST:event_btnEliminarVehiculoActionPerformed

    private void btnClientesVehiculosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClientesVehiculosActionPerformed
        // TODO add your handling code here:
        abrirClientes();
    }//GEN-LAST:event_btnClientesVehiculosActionPerformed

    private void btnAlquileresVehiculosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAlquileresVehiculosActionPerformed
        // TODO add your handling code here:
        abrirAlquileres();
    }//GEN-LAST:event_btnAlquileresVehiculosActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new FrmVehiculos().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAlquileresVehiculos;
    private javax.swing.JButton btnClientesVehiculos;
    private javax.swing.JButton btnEditarVehiculo;
    private javax.swing.JButton btnEliminarVehiculo;
    private javax.swing.JButton btnInicioVehiculos;
    private javax.swing.JButton btnNuevoVehiculo;
    private javax.swing.JButton btnSalirVehiculos;
    private javax.swing.JButton btnVehiculosVehiculos;
    private javax.swing.JLabel lblDetalleResumenDisponibilidad;
    private javax.swing.JLabel lblIconoAlquilados;
    private javax.swing.JLabel lblIconoBuscarVehiculos;
    private javax.swing.JLabel lblIconoDisponibles;
    private javax.swing.JLabel lblIconoEncabezadoVehiculos;
    private javax.swing.JLabel lblIconoResumenDisponibilidad;
    private javax.swing.JLabel lblIconoTarifaPromedio;
    private javax.swing.JLabel lblIconoTituloCatalogo;
    private javax.swing.JLabel lblIconoTotalVehiculos;
    private javax.swing.JLabel lblLogoVehiculos;
    private javax.swing.JLabel lblNombreSistemaVehiculos;
    private javax.swing.JLabel lblSubtituloVehiculos;
    private javax.swing.JLabel lblTextoAlquilados;
    private javax.swing.JLabel lblTextoDisponibles;
    private javax.swing.JLabel lblTextoTarifaPromedio;
    private javax.swing.JLabel lblTextoTotalVehiculos;
    private javax.swing.JLabel lblTituloCatalogo;
    private javax.swing.JLabel lblTituloResumenDisponibilidad;
    private javax.swing.JLabel lblTituloVehiculos;
    private javax.swing.JLabel lblValorAlquilados;
    private javax.swing.JLabel lblValorDisponibles;
    private javax.swing.JLabel lblValorTarifaPromedio;
    private javax.swing.JLabel lblValorTotalVehiculos;
    private javax.swing.JPanel pnlCatalogoVehiculos;
    private javax.swing.JPanel pnlEncabezadoVehiculos;
    private javax.swing.JPanel pnlMenuLateralVehiculos;
    private javax.swing.JPanel pnlPrincipalVehiculos;
    private javax.swing.JPanel pnlResumenDisponibilidad;
    private javax.swing.JPanel pnlTarjetaAlquilados;
    private javax.swing.JPanel pnlTarjetaDisponibles;
    private javax.swing.JPanel pnlTarjetaTarifaPromedio;
    private javax.swing.JPanel pnlTarjetaTotalVehiculos;
    private javax.swing.JScrollPane scrVehiculosRegistrados;
    private javax.swing.JSeparator sepEncabezadoVehiculos;
    private javax.swing.JSeparator sepLogoMenuVehiculos;
    private javax.swing.JSeparator sepOpcionesVehiculos;
    private javax.swing.JTable tblVehiculosRegistrados;
    private javax.swing.JTextField txtBuscarVehiculo;
    private javax.swing.JMenuBar mbrVehiculos;
    private javax.swing.JMenu mnuArchivo;
    private javax.swing.JMenuItem mniGuardar;
    private javax.swing.JMenuItem mniCargar;
    private javax.swing.JMenuItem mniExportar;
    private javax.swing.JPopupMenu.Separator jSeparatorArchivo;
    private javax.swing.JMenuItem mniSalir;
    private javax.swing.JMenu mnuGestion;
    private javax.swing.JMenuItem mniLimpiar;
    private javax.swing.JMenuItem mniEliminar;
    private javax.swing.JMenu mnuAyuda;
    private javax.swing.JMenuItem mniAcercaDe;
    // End of variables declaration//GEN-END:variables
}
