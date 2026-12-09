/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package vista;
import servicio.GestorAlquileres;
import modelo.Cliente;
import modelo.Vehiculo;
import java.time.LocalDate;
import javax.swing.JOptionPane;
import modelo.Alquiler;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableRowSorter;
import javax.swing.RowFilter;

/**
 *
 * @author cmu08_12mttuz
 */
public class FrmAlquileres extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FrmAlquileres.class.getName());
    private GestorAlquileres gestor;
    private TableRowSorter<DefaultTableModel> ordenador;

    /**
     * Creates new form FrmAlquileres
     */
    public FrmAlquileres() {
        this(new GestorAlquileres());
    }

    public FrmAlquileres(GestorAlquileres gestor) {
        initComponents();
        this.gestor = gestor;
        AccionesMenu.vincular(this, gestor, FrmAlquileres::new,
                mniGuardar, mniCargar, mniSalir, mniLimpiar, mniEliminar,
                this::confirmarSalida, this::limpiarCampos, null);
        AccionesMenu.vincularExportacion(this, gestor, mniExportar);
        AccionesMenu.vincularAcercaDe(this, mniAcercaDe);

        configurarTabla();
        cargarClientes();
        cargarVehiculos();
        actualizarFechas();
        cargarAlquileres();
        actualizarIndicadores();

        ordenador = new TableRowSorter<>(
                (DefaultTableModel) tblHistorialAlquileres.getModel());

        tblHistorialAlquileres.setRowSorter(ordenador);

    }//Fin del Constructor

    //METODOS AGREGADOS
    private void cargarClientes() {
        cmbClienteAlquiler.removeAllItems();

        for (Cliente cliente : gestor.obtenerClientes()) {
            cmbClienteAlquiler.addItem(cliente.getNombre()
                    + " - " + cliente.getIdentidad());
        }

        cmbClienteAlquiler.setSelectedIndex(-1);
    }

    private void cargarVehiculos() {

        cmbVehiculoAlquiler.removeAllItems();

        int numero = 1;

        for (Vehiculo vehiculo : gestor.obtenerVehiculos()) {

            if (vehiculo.isDisponible()) {

                cmbVehiculoAlquiler.addItem(
                        String.format("%02d - %s",
                                numero, vehiculo.getModelo()));
            }

            numero++;
        }

        cmbVehiculoAlquiler.setSelectedIndex(-1);
    }

    private void actualizarFechas() {
        int dias = (int) spnDiasAlquiler.getValue();

        LocalDate fechaAlquiler = LocalDate.now();
        LocalDate fechaDevolucion = fechaAlquiler.plusDays(dias);

        txtFechaAlquiler.setText(fechaAlquiler.toString());
        txtFechaDevolucion.setText(fechaDevolucion.toString());
    }

    private Vehiculo obtenerVehiculoSeleccionado() {
        int indice = cmbVehiculoAlquiler.getSelectedIndex();

        if (indice == -1) {
            return null;
        }

        int posicion = 0;

        for (Vehiculo vehiculo : gestor.obtenerVehiculos()) {
            if (vehiculo.isDisponible()) {
                if (posicion == indice) {
                    return vehiculo;
                }
                posicion++;
            }
        }

        return null;
    }

    private void calcularTotal() {

        Vehiculo vehiculo = obtenerVehiculoSeleccionado();

        if (vehiculo == null) {
            lblValorTotalPagar.setText("$0.00");
            return;
        }

        int dias = (int) spnDiasAlquiler.getValue();

        boolean incluyeSeguro = chkIncluyeSeguro.isSelected();

        try {

            double total = Alquiler.calcularTotal(
                    vehiculo, dias, incluyeSeguro);

            lblValorTotalPagar.setText(
                    String.format("$%.2f", total));

        } catch (IllegalArgumentException e) {

            lblValorTotalPagar.setText("Importe inválido");
        }
    }

    private void regresarInicio() {
        FrmPrincipal ventana = new FrmPrincipal(gestor);
        ventana.setLocationRelativeTo(null);
        ventana.setVisible(true);
        this.dispose();
    }

    private void abrirClientes() {
        FrmClientes ventana = new FrmClientes(gestor);
        ventana.setLocationRelativeTo(null);
        ventana.setVisible(true);
        this.dispose();
    }

    private void abrirVehiculos() {
        FrmVehiculos ventana = new FrmVehiculos(gestor);
        ventana.setLocationRelativeTo(null);
        ventana.setVisible(true);
        this.dispose();
    }

    private void abrirAlquileres() {
        FrmAlquileres ventana = new FrmAlquileres(gestor);
        ventana.setLocationRelativeTo(null);
        ventana.setVisible(true);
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

    private Cliente obtenerClienteSeleccionado() {
        int indice = cmbClienteAlquiler.getSelectedIndex();

        if (indice == -1) {
            return null;
        }

        return gestor.obtenerClientes().get(indice);
    }

    private void registrarAlquiler() {

        try {

            Cliente cliente = obtenerClienteSeleccionado();
            Vehiculo vehiculo = obtenerVehiculoSeleccionado();

            int dias = (int) spnDiasAlquiler.getValue();

            boolean incluyeSeguro = chkIncluyeSeguro.isSelected();

            // VALIDAR CLIENTE
            if (cliente == null) {
                throw new IllegalArgumentException(
                        "Debe seleccionar un cliente.");
            }

            // VALIDAR VEHICULO
            if (vehiculo == null) {
                throw new IllegalArgumentException(
                        "Debe seleccionar un vehículo.");
            }

            // REGISTRAR ALQUILER
            gestor.registrarAlquiler(
                    cliente, vehiculo, dias, incluyeSeguro);

            // ACTUALIZAR INFORMACION
            cargarVehiculos();
            cargarAlquileres();
            actualizarIndicadores();
            limpiarCampos();

            JOptionPane.showMessageDialog(
                    this,
                    "Alquiler registrado correctamente.",
                    "Registro de alquiler",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Error de registro",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarAlquileres() {

        DefaultTableModel modelo
                = (DefaultTableModel) tblHistorialAlquileres.getModel();

        modelo.setRowCount(0);

        for (Alquiler alquiler : gestor.obtenerAlquileres()) {

            modelo.addRow(new Object[]{
                alquiler.getCliente().getNombre(),
                alquiler.getVehiculo().getModelo(),
                alquiler.getDias(),
                alquiler.getFechaAlquiler().toString(),
                alquiler.getFechaDevolucion().toString(),
                alquiler.isIncluyeSeguro() ? "Sí" : "No",
                alquiler.getTotal(),
                alquiler.isActivo() ? "Activo" : "Finalizado"
            });
        }
    }

    private void configurarTabla() {

        // CONFIGURAR ENCABEZADO
        tblHistorialAlquileres.getTableHeader().setBackground(
                new java.awt.Color(224, 221, 246));

        tblHistorialAlquileres.getTableHeader().setForeground(
                new java.awt.Color(16, 43, 80));

        tblHistorialAlquileres.getTableHeader().setFont(
                new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 12));

        // CONFIGURAR ALINEACION
        DefaultTableCellRenderer centrado
                = new DefaultTableCellRenderer();

        centrado.setHorizontalAlignment(
                javax.swing.SwingConstants.CENTER);

        tblHistorialAlquileres.getColumnModel().getColumn(2)
                .setCellRenderer(centrado);

        tblHistorialAlquileres.getColumnModel().getColumn(3)
                .setCellRenderer(centrado);

        tblHistorialAlquileres.getColumnModel().getColumn(4)
                .setCellRenderer(centrado);

        tblHistorialAlquileres.getColumnModel().getColumn(5)
                .setCellRenderer(centrado);

        // CONFIGURAR ANCHO DE COLUMNAS
        int[] anchos = {90, 90, 35, 75, 75, 50, 65, 70};

        for (int i = 0; i < anchos.length; i++) {

            tblHistorialAlquileres.getColumnModel().getColumn(i)
                    .setPreferredWidth(anchos[i]);
        }

        // CONFIGURAR FORMATO MONETARIO
        DefaultTableCellRenderer moneda
                = new DefaultTableCellRenderer() {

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

        moneda.setHorizontalAlignment(
                javax.swing.SwingConstants.CENTER);

        tblHistorialAlquileres.getColumnModel().getColumn(6)
                .setCellRenderer(moneda);

        // CONFIGURAR COLORES DE LOS ESTADOS
        DefaultTableCellRenderer estado
                = new DefaultTableCellRenderer() {

            @Override
            public java.awt.Component getTableCellRendererComponent(
                    javax.swing.JTable table, Object value,
                    boolean isSelected, boolean hasFocus,
                    int row, int column) {

                super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);

                setHorizontalAlignment(
                        javax.swing.SwingConstants.CENTER);

                if (!isSelected) {

                    if ("Activo".equals(value)) {

                        setBackground(
                                new java.awt.Color(255, 216, 194));

                        setForeground(
                                new java.awt.Color(156, 70, 20));

                    } else {

                        setBackground(
                                new java.awt.Color(214, 213, 250));

                        setForeground(
                                new java.awt.Color(16, 43, 80));
                    }
                }

                return this;
            }
        };

        tblHistorialAlquileres.getColumnModel().getColumn(7)
                .setCellRenderer(estado);
    }
    
    private void actualizarIndicadores() {
        int activos = 0;
        int finalizados = 0;
        double ingresos = 0;

        for (Alquiler alquiler : gestor.obtenerAlquileres()) {
            if (alquiler.isActivo()) {
                activos++;
            } else {
                finalizados++;
            }

            ingresos += alquiler.getTotal();
        }

        lblValorActivos.setText(String.valueOf(activos));
        lblValorFinalizados.setText(String.valueOf(finalizados));
        lblValorIngresos.setText(String.format("$%.2f", ingresos));
    }

    private void limpiarCampos() {

        cmbClienteAlquiler.setSelectedIndex(-1);
        cmbVehiculoAlquiler.setSelectedIndex(-1);

        chkIncluyeSeguro.setSelected(false);

        spnDiasAlquiler.setValue(1);

        actualizarFechas();
        calcularTotal();
    }

    private void filtrarAlquileres() {
        String texto = txtBuscarAlquileres.getText().trim();

        if (texto.isEmpty()) {
            ordenador.setRowFilter(null);
        } else {
            ordenador.setRowFilter(RowFilter.regexFilter(
                    "(?i)" + java.util.regex.Pattern.quote(texto)));
        }
    }

    private void finalizarAlquiler() {
        int filaSeleccionada = tblHistorialAlquileres.getSelectedRow();

        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Debe seleccionar un alquiler.",
                    "Finalizar alquiler",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int filaModelo = tblHistorialAlquileres
                .convertRowIndexToModel(filaSeleccionada);

        Alquiler alquiler = gestor.obtenerAlquileres().get(filaModelo);

        if (!alquiler.isActivo()) {
            JOptionPane.showMessageDialog(
                    this,
                    "El alquiler seleccionado ya fue finalizado.",
                    "Finalizar alquiler",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int opcion = JOptionPane.showConfirmDialog(
                this,
                "¿Desea finalizar el alquiler seleccionado?",
                "Confirmar finalización",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);

        if (opcion == JOptionPane.YES_OPTION) {
            gestor.finalizarAlquiler(alquiler);

            cargarVehiculos();
            cargarAlquileres();
            actualizarIndicadores();
            calcularTotal();

            JOptionPane.showMessageDialog(
                    this,
                    "Alquiler finalizado correctamente.",
                    "Finalizar alquiler",
                    JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        mbrAlquileres = new javax.swing.JMenuBar();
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

        pnlMenuLateralAlquileres = new javax.swing.JPanel();
        lblLogoAlquileres = new javax.swing.JLabel();
        lblNombreSistemaAlquileres = new javax.swing.JLabel();
        sepLogoMenuAlquileres = new javax.swing.JSeparator();
        btnInicioAlquileres = new javax.swing.JButton();
        btnClientesAlquileres = new javax.swing.JButton();
        btnVehiculosAlquileres = new javax.swing.JButton();
        btnAlquileresAlquileres = new javax.swing.JButton();
        btnSalirAlquileres = new javax.swing.JButton();
        sepOpcionesAlquileres = new javax.swing.JSeparator();
        pnlPrincipalAlquileres = new javax.swing.JPanel();
        pnlEncabezadoAlquileres = new javax.swing.JPanel();
        lblIconoEncabezadoAlquileres = new javax.swing.JLabel();
        lblTituloAlquileres = new javax.swing.JLabel();
        lblSubtituloAlquileres = new javax.swing.JLabel();
        sepEncabezadoAlquileres = new javax.swing.JSeparator();
        pnlRegistroAlquileres = new javax.swing.JPanel();
        lblIconoRegistroAlquiler = new javax.swing.JLabel();
        lblTituloRegistroAlquiler = new javax.swing.JLabel();
        sepRegistroAlquiler = new javax.swing.JSeparator();
        lblClienteAlquiler = new javax.swing.JLabel();
        cmbClienteAlquiler = new javax.swing.JComboBox<>();
        lblVehiculoAlquiler = new javax.swing.JLabel();
        cmbVehiculoAlquiler = new javax.swing.JComboBox<>();
        lblDiasAlquiler = new javax.swing.JLabel();
        spnDiasAlquiler = new javax.swing.JSpinner();
        lblFechaAlquiler = new javax.swing.JLabel();
        txtFechaAlquiler = new javax.swing.JTextField();
        lblFechaDevolucion = new javax.swing.JLabel();
        txtFechaDevolucion = new javax.swing.JTextField();
        pnlTotalPagarAlquiler = new javax.swing.JPanel();
        lblTextoTotalPagar = new javax.swing.JLabel();
        lblValorTotalPagar = new javax.swing.JLabel();
        btnLimpiarAlquiler = new javax.swing.JButton();
        btnRegistrarAlquiler = new javax.swing.JButton();
        chkIncluyeSeguro = new javax.swing.JCheckBox();
        pnlHistorialAlquileres = new javax.swing.JPanel();
        lblIconoHistorialAlquileres = new javax.swing.JLabel();
        lblTituloHistorialAlquileres = new javax.swing.JLabel();
        scrHistorialAlquileres = new javax.swing.JScrollPane();
        tblHistorialAlquileres = new javax.swing.JTable();
        btnFinalizarAlquiler = new javax.swing.JButton();
        txtBuscarAlquileres = new javax.swing.JTextField();
        lblIconoBuscarAlquileres = new javax.swing.JLabel();
        pnlIndicadoresAlquileres = new javax.swing.JPanel();
        pnlTarjetaActivos = new javax.swing.JPanel();
        lblIconoActivos = new javax.swing.JLabel();
        lblTituloActivos = new javax.swing.JLabel();
        lblValorActivos = new javax.swing.JLabel();
        pnlTarjetaFinalizados = new javax.swing.JPanel();
        lblIconoFinalizados = new javax.swing.JLabel();
        lblTituloFinalizados = new javax.swing.JLabel();
        lblValorFinalizados = new javax.swing.JLabel();
        pnlTarjetaIngresos = new javax.swing.JPanel();
        lblIconoIngresos = new javax.swing.JLabel();
        lblTituloIngresos = new javax.swing.JLabel();
        lblValorIngresos = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Gestión de Alquileres");
        setResizable(false);

        pnlMenuLateralAlquileres.setBackground(new java.awt.Color(16, 43, 80));
        pnlMenuLateralAlquileres.setPreferredSize(new java.awt.Dimension(230, 700));

        lblLogoAlquileres.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblLogoAlquileres.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/menu/96px/logo_automovil.png"))); // NOI18N

        lblNombreSistemaAlquileres.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblNombreSistemaAlquileres.setForeground(new java.awt.Color(255, 255, 255));
        lblNombreSistemaAlquileres.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblNombreSistemaAlquileres.setText("<html><center>Alquiler de<br>Vehículos</center></html>");

        sepLogoMenuAlquileres.setBackground(new java.awt.Color(111, 163, 220));
        sepLogoMenuAlquileres.setForeground(new java.awt.Color(111, 163, 220));

        btnInicioAlquileres.setBackground(new java.awt.Color(32, 59, 102));
        btnInicioAlquileres.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnInicioAlquileres.setForeground(new java.awt.Color(255, 255, 255));
        btnInicioAlquileres.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/menu/24px/inicio.png"))); // NOI18N
        btnInicioAlquileres.setText("Inicio");
        btnInicioAlquileres.setFocusPainted(false);
        btnInicioAlquileres.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnInicioAlquileres.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        btnInicioAlquileres.setIconTextGap(12);
        btnInicioAlquileres.setMargin(new java.awt.Insets(2, 15, 2, 2));
        btnInicioAlquileres.setPreferredSize(new java.awt.Dimension(185, 42));
        btnInicioAlquileres.addActionListener(this::btnInicioAlquileresActionPerformed);

        btnClientesAlquileres.setBackground(new java.awt.Color(32, 59, 102));
        btnClientesAlquileres.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnClientesAlquileres.setForeground(new java.awt.Color(255, 255, 255));
        btnClientesAlquileres.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/menu/24px/clientes.png"))); // NOI18N
        btnClientesAlquileres.setText("Clientes");
        btnClientesAlquileres.setFocusPainted(false);
        btnClientesAlquileres.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnClientesAlquileres.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        btnClientesAlquileres.setIconTextGap(12);
        btnClientesAlquileres.setMargin(new java.awt.Insets(2, 15, 2, 2));
        btnClientesAlquileres.setOpaque(true);
        btnClientesAlquileres.setPreferredSize(new java.awt.Dimension(185, 42));
        btnClientesAlquileres.addActionListener(this::btnClientesAlquileresActionPerformed);

        btnVehiculosAlquileres.setBackground(new java.awt.Color(32, 59, 102));
        btnVehiculosAlquileres.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnVehiculosAlquileres.setForeground(new java.awt.Color(255, 255, 255));
        btnVehiculosAlquileres.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/menu/24px/vehiculos.png"))); // NOI18N
        btnVehiculosAlquileres.setText("Vehículos");
        btnVehiculosAlquileres.setFocusPainted(false);
        btnVehiculosAlquileres.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnVehiculosAlquileres.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        btnVehiculosAlquileres.setIconTextGap(12);
        btnVehiculosAlquileres.setMargin(new java.awt.Insets(2, 15, 2, 2));
        btnVehiculosAlquileres.setPreferredSize(new java.awt.Dimension(185, 42));
        btnVehiculosAlquileres.addActionListener(this::btnVehiculosAlquileresActionPerformed);

        btnAlquileresAlquileres.setBackground(new java.awt.Color(32, 59, 102));
        btnAlquileresAlquileres.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnAlquileresAlquileres.setForeground(new java.awt.Color(255, 255, 255));
        btnAlquileresAlquileres.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/menu/24px/alquileres.png"))); // NOI18N
        btnAlquileresAlquileres.setText("Alquileres");
        btnAlquileresAlquileres.setFocusPainted(false);
        btnAlquileresAlquileres.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnAlquileresAlquileres.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        btnAlquileresAlquileres.setIconTextGap(12);
        btnAlquileresAlquileres.setMargin(new java.awt.Insets(2, 15, 2, 2));
        btnAlquileresAlquileres.setPreferredSize(new java.awt.Dimension(185, 42));
        btnAlquileresAlquileres.addActionListener(this::btnAlquileresAlquileresActionPerformed);

        btnSalirAlquileres.setBackground(new java.awt.Color(32, 59, 102));
        btnSalirAlquileres.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnSalirAlquileres.setForeground(new java.awt.Color(255, 255, 255));
        btnSalirAlquileres.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/menu/24px/salir.png"))); // NOI18N
        btnSalirAlquileres.setText("SALIR");
        btnSalirAlquileres.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnSalirAlquileres.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        btnSalirAlquileres.setIconTextGap(12);
        btnSalirAlquileres.setMargin(new java.awt.Insets(2, 15, 3, 2));
        btnSalirAlquileres.setPreferredSize(new java.awt.Dimension(185, 42));
        btnSalirAlquileres.addActionListener(this::btnSalirAlquileresActionPerformed);

        sepOpcionesAlquileres.setForeground(new java.awt.Color(111, 163, 220));

        javax.swing.GroupLayout pnlMenuLateralAlquileresLayout = new javax.swing.GroupLayout(pnlMenuLateralAlquileres);
        pnlMenuLateralAlquileres.setLayout(pnlMenuLateralAlquileresLayout);
        pnlMenuLateralAlquileresLayout.setHorizontalGroup(
            pnlMenuLateralAlquileresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlMenuLateralAlquileresLayout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addGroup(pnlMenuLateralAlquileresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlMenuLateralAlquileresLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addGroup(pnlMenuLateralAlquileresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(lblLogoAlquileres)
                            .addComponent(lblNombreSistemaAlquileres, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(66, 66, 66))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlMenuLateralAlquileresLayout.createSequentialGroup()
                        .addGroup(pnlMenuLateralAlquileresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(btnInicioAlquileres, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(sepLogoMenuAlquileres, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnClientesAlquileres, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(19, 19, 19))
                    .addGroup(pnlMenuLateralAlquileresLayout.createSequentialGroup()
                        .addGroup(pnlMenuLateralAlquileresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(btnSalirAlquileres, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnAlquileresAlquileres, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnVehiculosAlquileres, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(sepOpcionesAlquileres))
                        .addGap(0, 0, Short.MAX_VALUE))))
        );
        pnlMenuLateralAlquileresLayout.setVerticalGroup(
            pnlMenuLateralAlquileresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlMenuLateralAlquileresLayout.createSequentialGroup()
                .addGap(33, 33, 33)
                .addComponent(lblLogoAlquileres, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblNombreSistemaAlquileres, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(sepLogoMenuAlquileres, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(54, 54, 54)
                .addComponent(btnInicioAlquileres, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnClientesAlquileres, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnVehiculosAlquileres, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnAlquileresAlquileres, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(sepOpcionesAlquileres, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnSalirAlquileres, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pnlPrincipalAlquileres.setBackground(new java.awt.Color(243, 246, 252));
        pnlPrincipalAlquileres.setPreferredSize(new java.awt.Dimension(970, 0));

        pnlEncabezadoAlquileres.setBackground(new java.awt.Color(32, 59, 102));

        lblIconoEncabezadoAlquileres.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/menu/64px/panel_principal.png"))); // NOI18N

        lblTituloAlquileres.setBackground(new java.awt.Color(32, 59, 102));
        lblTituloAlquileres.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblTituloAlquileres.setForeground(new java.awt.Color(255, 255, 255));
        lblTituloAlquileres.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblTituloAlquileres.setText("Gestión de Alquileres");

        lblSubtituloAlquileres.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblSubtituloAlquileres.setForeground(new java.awt.Color(205, 220, 241));
        lblSubtituloAlquileres.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblSubtituloAlquileres.setText("Registro y control de alquileres");

        sepEncabezadoAlquileres.setForeground(new java.awt.Color(205, 220, 241));
        sepEncabezadoAlquileres.setOrientation(javax.swing.SwingConstants.VERTICAL);

        javax.swing.GroupLayout pnlEncabezadoAlquileresLayout = new javax.swing.GroupLayout(pnlEncabezadoAlquileres);
        pnlEncabezadoAlquileres.setLayout(pnlEncabezadoAlquileresLayout);
        pnlEncabezadoAlquileresLayout.setHorizontalGroup(
            pnlEncabezadoAlquileresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlEncabezadoAlquileresLayout.createSequentialGroup()
                .addGap(45, 45, 45)
                .addComponent(lblIconoEncabezadoAlquileres)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(sepEncabezadoAlquileres, javax.swing.GroupLayout.PREFERRED_SIZE, 11, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlEncabezadoAlquileresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTituloAlquileres)
                    .addComponent(lblSubtituloAlquileres, javax.swing.GroupLayout.PREFERRED_SIZE, 244, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(588, Short.MAX_VALUE))
        );
        pnlEncabezadoAlquileresLayout.setVerticalGroup(
            pnlEncabezadoAlquileresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlEncabezadoAlquileresLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(pnlEncabezadoAlquileresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(sepEncabezadoAlquileres, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlEncabezadoAlquileresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addComponent(lblIconoEncabezadoAlquileres, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, pnlEncabezadoAlquileresLayout.createSequentialGroup()
                            .addComponent(lblTituloAlquileres)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(lblSubtituloAlquileres))))
                .addContainerGap(22, Short.MAX_VALUE))
        );

        pnlRegistroAlquileres.setBackground(new java.awt.Color(255, 255, 255));
        pnlRegistroAlquileres.setPreferredSize(new java.awt.Dimension(300, 515));

        lblIconoRegistroAlquiler.setBackground(new java.awt.Color(189, 224, 255));
        lblIconoRegistroAlquiler.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblIconoRegistroAlquiler.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/indicadores_y_tarjetas/48px/alquileres_azul.png"))); // NOI18N
        lblIconoRegistroAlquiler.setOpaque(true);

        lblTituloRegistroAlquiler.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblTituloRegistroAlquiler.setForeground(new java.awt.Color(32, 59, 102));
        lblTituloRegistroAlquiler.setText("Registrar alquiler");

        sepRegistroAlquiler.setBackground(new java.awt.Color(220, 226, 236));
        sepRegistroAlquiler.setForeground(new java.awt.Color(220, 226, 236));

        lblClienteAlquiler.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblClienteAlquiler.setForeground(new java.awt.Color(16, 43, 80));
        lblClienteAlquiler.setText("Cliente:");

        cmbClienteAlquiler.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cmbClienteAlquiler.setForeground(new java.awt.Color(16, 43, 80));
        cmbClienteAlquiler.setPreferredSize(new java.awt.Dimension(260, 30));

        lblVehiculoAlquiler.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblVehiculoAlquiler.setForeground(new java.awt.Color(16, 43, 80));
        lblVehiculoAlquiler.setText("Vehículo:");

        cmbVehiculoAlquiler.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        cmbVehiculoAlquiler.setForeground(new java.awt.Color(16, 43, 80));
        cmbVehiculoAlquiler.setPreferredSize(new java.awt.Dimension(260, 30));
        cmbVehiculoAlquiler.addActionListener(this::cmbVehiculoAlquilerActionPerformed);

        lblDiasAlquiler.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblDiasAlquiler.setForeground(new java.awt.Color(16, 43, 80));
        lblDiasAlquiler.setText("Cantidad de días:");

        spnDiasAlquiler.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        spnDiasAlquiler.setModel(new javax.swing.SpinnerNumberModel(1, 1, null, 1));
        spnDiasAlquiler.setPreferredSize(new java.awt.Dimension(260, 30));
        spnDiasAlquiler.addChangeListener(this::spnDiasAlquilerStateChanged);

        lblFechaAlquiler.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblFechaAlquiler.setForeground(new java.awt.Color(16, 43, 80));
        lblFechaAlquiler.setText("Fecha de alquiler:");

        txtFechaAlquiler.setEditable(false);
        txtFechaAlquiler.setBackground(new java.awt.Color(243, 246, 252));
        txtFechaAlquiler.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtFechaAlquiler.setForeground(new java.awt.Color(16, 43, 80));
        txtFechaAlquiler.setPreferredSize(new java.awt.Dimension(260, 25));

        lblFechaDevolucion.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblFechaDevolucion.setForeground(new java.awt.Color(16, 43, 80));
        lblFechaDevolucion.setText("Fecha de devolución:");

        txtFechaDevolucion.setEditable(false);
        txtFechaDevolucion.setBackground(new java.awt.Color(243, 246, 252));
        txtFechaDevolucion.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtFechaDevolucion.setForeground(new java.awt.Color(16, 43, 80));
        txtFechaDevolucion.setPreferredSize(new java.awt.Dimension(260, 25));

        pnlTotalPagarAlquiler.setBackground(new java.awt.Color(221, 238, 255));
        pnlTotalPagarAlquiler.setPreferredSize(new java.awt.Dimension(260, 45));

        lblTextoTotalPagar.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTextoTotalPagar.setForeground(new java.awt.Color(16, 43, 80));
        lblTextoTotalPagar.setText("Total a pagar:");

        lblValorTotalPagar.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblValorTotalPagar.setForeground(new java.awt.Color(16, 43, 80));
        lblValorTotalPagar.setText("$0.00");

        javax.swing.GroupLayout pnlTotalPagarAlquilerLayout = new javax.swing.GroupLayout(pnlTotalPagarAlquiler);
        pnlTotalPagarAlquiler.setLayout(pnlTotalPagarAlquilerLayout);
        pnlTotalPagarAlquilerLayout.setHorizontalGroup(
            pnlTotalPagarAlquilerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTotalPagarAlquilerLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblTextoTotalPagar)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 96, Short.MAX_VALUE)
                .addComponent(lblValorTotalPagar)
                .addContainerGap())
        );
        pnlTotalPagarAlquilerLayout.setVerticalGroup(
            pnlTotalPagarAlquilerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTotalPagarAlquilerLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlTotalPagarAlquilerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTextoTotalPagar)
                    .addComponent(lblValorTotalPagar))
                .addContainerGap(9, Short.MAX_VALUE))
        );

        btnLimpiarAlquiler.setBackground(new java.awt.Color(252, 214, 194));
        btnLimpiarAlquiler.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnLimpiarAlquiler.setForeground(new java.awt.Color(16, 43, 80));
        btnLimpiarAlquiler.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/acciones/24px/limpiar.png"))); // NOI18N
        btnLimpiarAlquiler.setText("Limpiar");
        btnLimpiarAlquiler.setFocusPainted(false);
        btnLimpiarAlquiler.setIconTextGap(8);
        btnLimpiarAlquiler.setPreferredSize(new java.awt.Dimension(125, 35));
        btnLimpiarAlquiler.addActionListener(this::btnLimpiarAlquilerActionPerformed);

        btnRegistrarAlquiler.setBackground(new java.awt.Color(129, 125, 203));
        btnRegistrarAlquiler.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnRegistrarAlquiler.setForeground(new java.awt.Color(255, 255, 255));
        btnRegistrarAlquiler.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/acciones/24px/guardar.png"))); // NOI18N
        btnRegistrarAlquiler.setText("Registrar");
        btnRegistrarAlquiler.setFocusPainted(false);
        btnRegistrarAlquiler.setIconTextGap(8);
        btnRegistrarAlquiler.setPreferredSize(new java.awt.Dimension(125, 35));
        btnRegistrarAlquiler.addActionListener(this::btnRegistrarAlquilerActionPerformed);

        chkIncluyeSeguro.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        chkIncluyeSeguro.setText("Seguro +$5/día");
        chkIncluyeSeguro.addActionListener(this::chkIncluyeSeguroActionPerformed);

        javax.swing.GroupLayout pnlRegistroAlquileresLayout = new javax.swing.GroupLayout(pnlRegistroAlquileres);
        pnlRegistroAlquileres.setLayout(pnlRegistroAlquileresLayout);
        pnlRegistroAlquileresLayout.setHorizontalGroup(
            pnlRegistroAlquileresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlRegistroAlquileresLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(pnlRegistroAlquileresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlRegistroAlquileresLayout.createSequentialGroup()
                        .addComponent(btnRegistrarAlquiler, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnLimpiarAlquiler, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlRegistroAlquileresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addComponent(lblFechaDevolucion)
                        .addComponent(cmbVehiculoAlquiler, 0, 263, Short.MAX_VALUE)
                        .addComponent(lblVehiculoAlquiler)
                        .addComponent(cmbClienteAlquiler, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblClienteAlquiler)
                        .addComponent(sepRegistroAlquiler, javax.swing.GroupLayout.PREFERRED_SIZE, 258, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(pnlRegistroAlquileresLayout.createSequentialGroup()
                            .addComponent(lblIconoRegistroAlquiler)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addComponent(lblTituloRegistroAlquiler))
                        .addComponent(txtFechaAlquiler, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(txtFechaDevolucion, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblFechaAlquiler)
                        .addGroup(pnlRegistroAlquileresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addGroup(pnlRegistroAlquileresLayout.createSequentialGroup()
                                .addComponent(lblDiasAlquiler)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(chkIncluyeSeguro))
                            .addComponent(spnDiasAlquiler, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(pnlTotalPagarAlquiler, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(19, Short.MAX_VALUE))
        );
        pnlRegistroAlquileresLayout.setVerticalGroup(
            pnlRegistroAlquileresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlRegistroAlquileresLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(pnlRegistroAlquileresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblIconoRegistroAlquiler)
                    .addGroup(pnlRegistroAlquileresLayout.createSequentialGroup()
                        .addGap(11, 11, 11)
                        .addComponent(lblTituloRegistroAlquiler)))
                .addGap(18, 18, 18)
                .addComponent(sepRegistroAlquiler, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblClienteAlquiler)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbClienteAlquiler, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblVehiculoAlquiler)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbVehiculoAlquiler, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlRegistroAlquileresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblDiasAlquiler)
                    .addComponent(chkIncluyeSeguro))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(spnDiasAlquiler, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblFechaAlquiler)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtFechaAlquiler, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblFechaDevolucion)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtFechaDevolucion, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 16, Short.MAX_VALUE)
                .addComponent(pnlTotalPagarAlquiler, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlRegistroAlquileresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnRegistrarAlquiler, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLimpiarAlquiler, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(19, 19, 19))
        );

        pnlHistorialAlquileres.setBackground(new java.awt.Color(255, 255, 255));
        pnlHistorialAlquileres.setPreferredSize(new java.awt.Dimension(602, 410));

        lblIconoHistorialAlquileres.setBackground(new java.awt.Color(214, 200, 250));
        lblIconoHistorialAlquileres.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/estados_y_resumenes/48px/historial.png"))); // NOI18N
        lblIconoHistorialAlquileres.setOpaque(true);

        lblTituloHistorialAlquileres.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblTituloHistorialAlquileres.setForeground(new java.awt.Color(32, 59, 102));
        lblTituloHistorialAlquileres.setText("Historial de alquileres");

        scrHistorialAlquileres.setPreferredSize(new java.awt.Dimension(566, 285));

        tblHistorialAlquileres.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblHistorialAlquileres.setForeground(new java.awt.Color(16, 43, 80));
        tblHistorialAlquileres.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Cliente", "Vehículo", "Días", "Alquiler", "Devolución", "Seguro", "Total", "Estado"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.Double.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblHistorialAlquileres.setFillsViewportHeight(true);
        tblHistorialAlquileres.setGridColor(new java.awt.Color(225, 230, 238));
        tblHistorialAlquileres.setRowHeight(30);
        scrHistorialAlquileres.setViewportView(tblHistorialAlquileres);

        btnFinalizarAlquiler.setBackground(new java.awt.Color(252, 214, 194));
        btnFinalizarAlquiler.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnFinalizarAlquiler.setForeground(new java.awt.Color(16, 43, 80));
        btnFinalizarAlquiler.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/acciones/24px/finalizar_alquiler_naranja.png"))); // NOI18N
        btnFinalizarAlquiler.setText("Finalizar alquiler");
        btnFinalizarAlquiler.setFocusPainted(false);
        btnFinalizarAlquiler.setIconTextGap(8);
        btnFinalizarAlquiler.setPreferredSize(new java.awt.Dimension(175, 35));
        btnFinalizarAlquiler.addActionListener(this::btnFinalizarAlquilerActionPerformed);

        txtBuscarAlquileres.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtBuscarAlquileres.setForeground(new java.awt.Color(16, 43, 80));
        txtBuscarAlquileres.setPreferredSize(new java.awt.Dimension(420, 35));
        txtBuscarAlquileres.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtBuscarAlquileresKeyReleased(evt);
            }
        });

        lblIconoBuscarAlquileres.setForeground(new java.awt.Color(68, 83, 107));
        lblIconoBuscarAlquileres.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/acciones/32px/buscar.png"))); // NOI18N

        javax.swing.GroupLayout pnlHistorialAlquileresLayout = new javax.swing.GroupLayout(pnlHistorialAlquileres);
        pnlHistorialAlquileres.setLayout(pnlHistorialAlquileresLayout);
        pnlHistorialAlquileresLayout.setHorizontalGroup(
            pnlHistorialAlquileresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHistorialAlquileresLayout.createSequentialGroup()
                .addGroup(pnlHistorialAlquileresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlHistorialAlquileresLayout.createSequentialGroup()
                        .addGap(409, 409, 409)
                        .addComponent(btnFinalizarAlquiler, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlHistorialAlquileresLayout.createSequentialGroup()
                        .addGap(21, 21, 21)
                        .addComponent(lblIconoHistorialAlquileres)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblTituloHistorialAlquileres))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlHistorialAlquileresLayout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addGroup(pnlHistorialAlquileresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(pnlHistorialAlquileresLayout.createSequentialGroup()
                                .addComponent(txtBuscarAlquileres, javax.swing.GroupLayout.PREFERRED_SIZE, 427, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(lblIconoBuscarAlquileres))
                            .addComponent(scrHistorialAlquileres, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(18, 18, 18))
        );
        pnlHistorialAlquileresLayout.setVerticalGroup(
            pnlHistorialAlquileresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHistorialAlquileresLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(pnlHistorialAlquileresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblIconoHistorialAlquileres, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlHistorialAlquileresLayout.createSequentialGroup()
                        .addGap(10, 10, 10)
                        .addComponent(lblTituloHistorialAlquileres)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(pnlHistorialAlquileresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlHistorialAlquileresLayout.createSequentialGroup()
                        .addComponent(txtBuscarAlquileres, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(scrHistorialAlquileres, javax.swing.GroupLayout.PREFERRED_SIZE, 249, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnFinalizarAlquiler, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(lblIconoBuscarAlquileres))
                .addGap(14, 14, 14))
        );

        pnlIndicadoresAlquileres.setBackground(new java.awt.Color(243, 246, 252));
        pnlIndicadoresAlquileres.setPreferredSize(new java.awt.Dimension(602, 90));

        pnlTarjetaActivos.setBackground(new java.awt.Color(221, 238, 255));
        pnlTarjetaActivos.setPreferredSize(new java.awt.Dimension(194, 90));

        lblIconoActivos.setBackground(new java.awt.Color(188, 222, 250));
        lblIconoActivos.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/indicadores_y_tarjetas/48px/clientes_azul.png"))); // NOI18N
        lblIconoActivos.setOpaque(true);

        lblTituloActivos.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTituloActivos.setForeground(new java.awt.Color(32, 59, 102));
        lblTituloActivos.setText("Alquileres activos");

        lblValorActivos.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblValorActivos.setForeground(new java.awt.Color(16, 43, 80));
        lblValorActivos.setText("0");

        javax.swing.GroupLayout pnlTarjetaActivosLayout = new javax.swing.GroupLayout(pnlTarjetaActivos);
        pnlTarjetaActivos.setLayout(pnlTarjetaActivosLayout);
        pnlTarjetaActivosLayout.setHorizontalGroup(
            pnlTarjetaActivosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTarjetaActivosLayout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addComponent(lblIconoActivos)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlTarjetaActivosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTituloActivos)
                    .addComponent(lblValorActivos, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(20, Short.MAX_VALUE))
        );
        pnlTarjetaActivosLayout.setVerticalGroup(
            pnlTarjetaActivosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTarjetaActivosLayout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(pnlTarjetaActivosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlTarjetaActivosLayout.createSequentialGroup()
                        .addComponent(lblTituloActivos)
                        .addGap(3, 3, 3)
                        .addComponent(lblValorActivos))
                    .addComponent(lblIconoActivos))
                .addContainerGap(20, Short.MAX_VALUE))
        );

        pnlTarjetaFinalizados.setBackground(new java.awt.Color(232, 226, 250));
        pnlTarjetaFinalizados.setPreferredSize(new java.awt.Dimension(194, 90));

        lblIconoFinalizados.setBackground(new java.awt.Color(214, 200, 250));
        lblIconoFinalizados.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/estados_y_resumenes/48px/finalizado_morado.png"))); // NOI18N
        lblIconoFinalizados.setOpaque(true);

        lblTituloFinalizados.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTituloFinalizados.setForeground(new java.awt.Color(32, 59, 102));
        lblTituloFinalizados.setText("Alquileres finalizados");

        lblValorFinalizados.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblValorFinalizados.setForeground(new java.awt.Color(16, 43, 80));
        lblValorFinalizados.setText("0");

        javax.swing.GroupLayout pnlTarjetaFinalizadosLayout = new javax.swing.GroupLayout(pnlTarjetaFinalizados);
        pnlTarjetaFinalizados.setLayout(pnlTarjetaFinalizadosLayout);
        pnlTarjetaFinalizadosLayout.setHorizontalGroup(
            pnlTarjetaFinalizadosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTarjetaFinalizadosLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(lblIconoFinalizados, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlTarjetaFinalizadosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTituloFinalizados)
                    .addComponent(lblValorFinalizados, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );
        pnlTarjetaFinalizadosLayout.setVerticalGroup(
            pnlTarjetaFinalizadosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTarjetaFinalizadosLayout.createSequentialGroup()
                .addContainerGap(22, Short.MAX_VALUE)
                .addGroup(pnlTarjetaFinalizadosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(lblIconoFinalizados)
                    .addGroup(pnlTarjetaFinalizadosLayout.createSequentialGroup()
                        .addComponent(lblTituloFinalizados)
                        .addGap(3, 3, 3)
                        .addComponent(lblValorFinalizados)))
                .addGap(19, 19, 19))
        );

        pnlTarjetaIngresos.setBackground(new java.awt.Color(252, 230, 215));
        pnlTarjetaIngresos.setPreferredSize(new java.awt.Dimension(194, 90));

        lblIconoIngresos.setBackground(new java.awt.Color(252, 214, 194));
        lblIconoIngresos.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/estados_y_resumenes/48px/ingresos.png"))); // NOI18N
        lblIconoIngresos.setOpaque(true);

        lblTituloIngresos.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTituloIngresos.setForeground(new java.awt.Color(32, 59, 102));
        lblTituloIngresos.setText("Ingresos estimados");

        lblValorIngresos.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblValorIngresos.setForeground(new java.awt.Color(16, 43, 80));
        lblValorIngresos.setText("$0.00");

        javax.swing.GroupLayout pnlTarjetaIngresosLayout = new javax.swing.GroupLayout(pnlTarjetaIngresos);
        pnlTarjetaIngresos.setLayout(pnlTarjetaIngresosLayout);
        pnlTarjetaIngresosLayout.setHorizontalGroup(
            pnlTarjetaIngresosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTarjetaIngresosLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(lblIconoIngresos)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlTarjetaIngresosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTituloIngresos)
                    .addComponent(lblValorIngresos))
                .addContainerGap(16, Short.MAX_VALUE))
        );
        pnlTarjetaIngresosLayout.setVerticalGroup(
            pnlTarjetaIngresosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTarjetaIngresosLayout.createSequentialGroup()
                .addContainerGap(22, Short.MAX_VALUE)
                .addGroup(pnlTarjetaIngresosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblIconoIngresos)
                    .addGroup(pnlTarjetaIngresosLayout.createSequentialGroup()
                        .addComponent(lblTituloIngresos)
                        .addGap(3, 3, 3)
                        .addComponent(lblValorIngresos)))
                .addGap(19, 19, 19))
        );

        javax.swing.GroupLayout pnlIndicadoresAlquileresLayout = new javax.swing.GroupLayout(pnlIndicadoresAlquileres);
        pnlIndicadoresAlquileres.setLayout(pnlIndicadoresAlquileresLayout);
        pnlIndicadoresAlquileresLayout.setHorizontalGroup(
            pnlIndicadoresAlquileresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlIndicadoresAlquileresLayout.createSequentialGroup()
                .addComponent(pnlTarjetaActivos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(pnlTarjetaFinalizados, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(pnlTarjetaIngresos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        pnlIndicadoresAlquileresLayout.setVerticalGroup(
            pnlIndicadoresAlquileresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlTarjetaActivos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addComponent(pnlTarjetaFinalizados, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addComponent(pnlTarjetaIngresos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        javax.swing.GroupLayout pnlPrincipalAlquileresLayout = new javax.swing.GroupLayout(pnlPrincipalAlquileres);
        pnlPrincipalAlquileres.setLayout(pnlPrincipalAlquileresLayout);
        pnlPrincipalAlquileresLayout.setHorizontalGroup(
            pnlPrincipalAlquileresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlEncabezadoAlquileres, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(pnlPrincipalAlquileresLayout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addComponent(pnlRegistroAlquileres, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(pnlPrincipalAlquileresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlHistorialAlquileres, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(pnlIndicadoresAlquileres, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 0, Short.MAX_VALUE))
        );
        pnlPrincipalAlquileresLayout.setVerticalGroup(
            pnlPrincipalAlquileresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPrincipalAlquileresLayout.createSequentialGroup()
                .addComponent(pnlEncabezadoAlquileres, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(pnlPrincipalAlquileresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlPrincipalAlquileresLayout.createSequentialGroup()
                        .addComponent(pnlHistorialAlquileres, javax.swing.GroupLayout.DEFAULT_SIZE, 447, Short.MAX_VALUE)
                        .addGap(18, 18, 18)
                        .addComponent(pnlIndicadoresAlquileres, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(pnlRegistroAlquileres, javax.swing.GroupLayout.DEFAULT_SIZE, 555, Short.MAX_VALUE))
                .addGap(24, 24, 24))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlMenuLateralAlquileres, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(pnlPrincipalAlquileres, javax.swing.GroupLayout.DEFAULT_SIZE, 964, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlMenuLateralAlquileres, javax.swing.GroupLayout.DEFAULT_SIZE, 697, Short.MAX_VALUE)
            .addComponent(pnlPrincipalAlquileres, javax.swing.GroupLayout.PREFERRED_SIZE, 697, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        mbrAlquileres.setBackground(new java.awt.Color(243, 246, 252));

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
        mbrAlquileres.add(mnuArchivo);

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
        mbrAlquileres.add(mnuGestion);

        mnuAyuda.setForeground(new java.awt.Color(32, 59, 102));
        mnuAyuda.setFont(new java.awt.Font("Segoe UI", 1, 13));
        mnuAyuda.setText("Ayuda");
        mniAcercaDe.setForeground(new java.awt.Color(32, 59, 102));
        mniAcercaDe.setFont(new java.awt.Font("Segoe UI", 0, 13));
        mniAcercaDe.setText("Acerca de");
        mnuAyuda.add(mniAcercaDe);
        mbrAlquileres.add(mnuAyuda);

        setJMenuBar(mbrAlquileres);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnInicioAlquileresActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnInicioAlquileresActionPerformed
        // TODO add your handling code here:
        regresarInicio();
    }//GEN-LAST:event_btnInicioAlquileresActionPerformed

    private void btnClientesAlquileresActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnClientesAlquileresActionPerformed
        // TODO add your handling code here:
        abrirClientes();
    }//GEN-LAST:event_btnClientesAlquileresActionPerformed

    private void btnSalirAlquileresActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSalirAlquileresActionPerformed
        // TODO add your handling code here:
        confirmarSalida();
    }//GEN-LAST:event_btnSalirAlquileresActionPerformed

    private void txtBuscarAlquileresKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBuscarAlquileresKeyReleased
        // TODO add your handling code here:
        filtrarAlquileres();
    }//GEN-LAST:event_txtBuscarAlquileresKeyReleased

    private void spnDiasAlquilerStateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_spnDiasAlquilerStateChanged
        // TODO add your handling code here:
        actualizarFechas();
        calcularTotal();
    }//GEN-LAST:event_spnDiasAlquilerStateChanged

    private void cmbVehiculoAlquilerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbVehiculoAlquilerActionPerformed
        // TODO add your handling code here:
        actualizarFechas();
        calcularTotal();
    }//GEN-LAST:event_cmbVehiculoAlquilerActionPerformed

    private void btnVehiculosAlquileresActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVehiculosAlquileresActionPerformed
        // TODO add your handling code here:
        abrirVehiculos();
    }//GEN-LAST:event_btnVehiculosAlquileresActionPerformed

    private void btnAlquileresAlquileresActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAlquileresAlquileresActionPerformed
        // TODO add your handling code here:
        abrirAlquileres();
    }//GEN-LAST:event_btnAlquileresAlquileresActionPerformed

    private void btnRegistrarAlquilerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarAlquilerActionPerformed
        // TODO add your handling code here:
        registrarAlquiler();
    }//GEN-LAST:event_btnRegistrarAlquilerActionPerformed

    private void btnLimpiarAlquilerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarAlquilerActionPerformed
        // TODO add your handling code here:
        limpiarCampos();
    }//GEN-LAST:event_btnLimpiarAlquilerActionPerformed

    private void btnFinalizarAlquilerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFinalizarAlquilerActionPerformed
        // TODO add your handling code here:
        finalizarAlquiler();
    }//GEN-LAST:event_btnFinalizarAlquilerActionPerformed

    private void chkIncluyeSeguroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkIncluyeSeguroActionPerformed
        // TODO add your handling code here:
        calcularTotal();
    }//GEN-LAST:event_chkIncluyeSeguroActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new FrmAlquileres().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAlquileresAlquileres;
    private javax.swing.JButton btnClientesAlquileres;
    private javax.swing.JButton btnFinalizarAlquiler;
    private javax.swing.JButton btnInicioAlquileres;
    private javax.swing.JButton btnLimpiarAlquiler;
    private javax.swing.JButton btnRegistrarAlquiler;
    private javax.swing.JButton btnSalirAlquileres;
    private javax.swing.JButton btnVehiculosAlquileres;
    private javax.swing.JCheckBox chkIncluyeSeguro;
    private javax.swing.JComboBox<String> cmbClienteAlquiler;
    private javax.swing.JComboBox<String> cmbVehiculoAlquiler;
    private javax.swing.JLabel lblClienteAlquiler;
    private javax.swing.JLabel lblDiasAlquiler;
    private javax.swing.JLabel lblFechaAlquiler;
    private javax.swing.JLabel lblFechaDevolucion;
    private javax.swing.JLabel lblIconoActivos;
    private javax.swing.JLabel lblIconoBuscarAlquileres;
    private javax.swing.JLabel lblIconoEncabezadoAlquileres;
    private javax.swing.JLabel lblIconoFinalizados;
    private javax.swing.JLabel lblIconoHistorialAlquileres;
    private javax.swing.JLabel lblIconoIngresos;
    private javax.swing.JLabel lblIconoRegistroAlquiler;
    private javax.swing.JLabel lblLogoAlquileres;
    private javax.swing.JLabel lblNombreSistemaAlquileres;
    private javax.swing.JLabel lblSubtituloAlquileres;
    private javax.swing.JLabel lblTextoTotalPagar;
    private javax.swing.JLabel lblTituloActivos;
    private javax.swing.JLabel lblTituloAlquileres;
    private javax.swing.JLabel lblTituloFinalizados;
    private javax.swing.JLabel lblTituloHistorialAlquileres;
    private javax.swing.JLabel lblTituloIngresos;
    private javax.swing.JLabel lblTituloRegistroAlquiler;
    private javax.swing.JLabel lblValorActivos;
    private javax.swing.JLabel lblValorFinalizados;
    private javax.swing.JLabel lblValorIngresos;
    private javax.swing.JLabel lblValorTotalPagar;
    private javax.swing.JLabel lblVehiculoAlquiler;
    private javax.swing.JPanel pnlEncabezadoAlquileres;
    private javax.swing.JPanel pnlHistorialAlquileres;
    private javax.swing.JPanel pnlIndicadoresAlquileres;
    private javax.swing.JPanel pnlMenuLateralAlquileres;
    private javax.swing.JPanel pnlPrincipalAlquileres;
    private javax.swing.JPanel pnlRegistroAlquileres;
    private javax.swing.JPanel pnlTarjetaActivos;
    private javax.swing.JPanel pnlTarjetaFinalizados;
    private javax.swing.JPanel pnlTarjetaIngresos;
    private javax.swing.JPanel pnlTotalPagarAlquiler;
    private javax.swing.JScrollPane scrHistorialAlquileres;
    private javax.swing.JSeparator sepEncabezadoAlquileres;
    private javax.swing.JSeparator sepLogoMenuAlquileres;
    private javax.swing.JSeparator sepOpcionesAlquileres;
    private javax.swing.JSeparator sepRegistroAlquiler;
    private javax.swing.JSpinner spnDiasAlquiler;
    private javax.swing.JTable tblHistorialAlquileres;
    private javax.swing.JTextField txtBuscarAlquileres;
    private javax.swing.JTextField txtFechaAlquiler;
    private javax.swing.JTextField txtFechaDevolucion;
    private javax.swing.JMenuBar mbrAlquileres;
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
