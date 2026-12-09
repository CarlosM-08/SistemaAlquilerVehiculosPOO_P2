/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package vista;
import servicio.GestorAlquileres;
import modelo.Cliente;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import modelo.Alquiler;

//NUEVO ELEMENTO AGREGADO
import javax.swing.table.TableRowSorter;
import javax.swing.RowFilter;

/**
 *
 * @author cmu08_12mttuz
 */
public class FrmClientes extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FrmClientes.class.getName());

    /**
     * Creates new form FrmClientes
     */
    private GestorAlquileres gestor;
    
    //ATRIBUTO DEL NUEVO ELEMENTO AGREGADO    
    private TableRowSorter<DefaultTableModel> ordenador;
    
    private Cliente clienteSeleccionado;

    public FrmClientes() {
        this(new GestorAlquileres());
    }

    public FrmClientes(GestorAlquileres gestor) {
    initComponents();
    this.gestor = gestor;
        AccionesMenu.vincular(this, gestor, FrmClientes::new,
                mniGuardar, mniCargar, mniSalir, mniLimpiar, mniEliminar,
                this::confirmarSalida, this::limpiarCampos, this::eliminarCliente);
        AccionesMenu.vincularExportacion(this, gestor, mniExportar);
        AccionesMenu.vincularAcercaDe(this, mniAcercaDe);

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

        tblClientesRegistrados.getTableHeader().setDefaultRenderer(encabezado);

        tblClientesRegistrados.getColumnModel().getColumn(0).setPreferredWidth(210);
        tblClientesRegistrados.getColumnModel().getColumn(1).setPreferredWidth(70);
        tblClientesRegistrados.getColumnModel().getColumn(2).setPreferredWidth(170);
        tblClientesRegistrados.getColumnModel().getColumn(3).setPreferredWidth(120);
        
        // CONFIGURAR ORDENAMIENTO DE LA TABLA (INSTANCIA DEL NUEVO ELEMENTO AGREGADO)
        ordenador = new TableRowSorter<>(
                (DefaultTableModel) tblClientesRegistrados.getModel());

        tblClientesRegistrados.setRowSorter(ordenador);
        
        // CARGAR INFORMACION INICIAL
        cargarClientes();
        actualizarIndicadores();
        
    }//Fin de constructor
    
    //METODOS AGREGADOS
    private void limpiarCampos() {

        txtNombreCliente.setText("");
        txtEdadCliente.setText("");
        txtIdentidadCliente.setText("");
        txtLicenciaCliente.setText("");

        clienteSeleccionado = null;

        tblClientesRegistrados.clearSelection();

        btnGuardarCliente.setText("Guardar");

        txtNombreCliente.requestFocusInWindow();
    }

    private void validarCampos() {
        if (txtNombreCliente.getText().trim().isEmpty()
                || txtEdadCliente.getText().trim().isEmpty()
                || txtIdentidadCliente.getText().trim().isEmpty()
                || txtLicenciaCliente.getText().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Debe completar todos los campos.");
        }
    }    
    
    private void guardarCliente() {

        try {
            validarCampos();

            String nombre = txtNombreCliente.getText().trim();
            int edad = Integer.parseInt(txtEdadCliente.getText().trim());
            String identidad = txtIdentidadCliente.getText().trim();
            String licencia = txtLicenciaCliente.getText().trim();

            String mensaje;

            // REGISTRAR O MODIFICAR SEGUN CORRESPONDA
            if (clienteSeleccionado == null) {

                Cliente cliente = new Cliente(
                        nombre, edad, identidad, licencia);

                gestor.registrarCliente(cliente);

                mensaje = "Cliente registrado correctamente.";

            } else {

                gestor.modificarCliente(
                        clienteSeleccionado,
                        nombre,
                        edad,
                        identidad,
                        licencia);

                mensaje = "Cliente modificado correctamente.";
            }

            cargarClientes();
            actualizarIndicadores();
            limpiarCampos();

            JOptionPane.showMessageDialog(this, mensaje);

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(this,
                    "La edad debe ser un número entero.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(this,
                    e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarClientes() {

        DefaultTableModel modeloTabla
                = (DefaultTableModel) tblClientesRegistrados.getModel();

        modeloTabla.setRowCount(0);

        for (Cliente cliente : gestor.obtenerClientes()) {

            modeloTabla.addRow(new Object[]{
                cliente.getNombre(),
                cliente.getEdad(),
                cliente.getIdentidad(),
                cliente.getLicencia()
            });
        }
    }    
    
    private void actualizarIndicadores() {

        int totalClientes = gestor.obtenerClientes().size();
        int clientesActivos = 0;

        for (Cliente cliente : gestor.obtenerClientes()) {

            for (Alquiler alquiler : gestor.obtenerAlquileres()) {

                if (alquiler.isActivo()
                        && alquiler.getCliente().getIdentidad()
                                .equals(cliente.getIdentidad())) {

                    clientesActivos++;
                    break;
                }
            }
        }

        int clientesInactivos = totalClientes - clientesActivos;

        lblCantidadTotalClientes.setText(String.valueOf(totalClientes));
        lblCantidadClientesActivos.setText(String.valueOf(clientesActivos));
        lblCantidadClientesInactivos.setText(String.valueOf(clientesInactivos));
    }
    
    private void filtrarClientes() {

        String texto = txtBuscarCliente.getText().trim();

        if (texto.isEmpty()) {

            ordenador.setRowFilter(null);

        } else {

            ordenador.setRowFilter(
                    RowFilter.regexFilter(
                            "(?i)" + java.util.regex.Pattern.quote(texto)));
        }
    }
    
    private void regresarInicio() {

        FrmPrincipal formularioPrincipal = new FrmPrincipal(gestor);

        formularioPrincipal.setLocationRelativeTo(null);
        formularioPrincipal.setVisible(true);

        this.dispose();
    }
    
    private void confirmarSalida() {

        int opcion = JOptionPane.showConfirmDialog(
                this,
                "¿Desea salir del Sistema de Alquiler de Vehículos?",
                "Confirmar salida",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (opcion == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }
    
    private void abrirVehiculos() {

        FrmVehiculos formularioVehiculos = new FrmVehiculos(gestor);

        formularioVehiculos.setLocationRelativeTo(null);
        formularioVehiculos.setVisible(true);

        this.dispose();
    }

    private void abrirAlquileres() {
        FrmAlquileres frm = new FrmAlquileres(gestor);
        frm.setLocationRelativeTo(null);
        frm.setVisible(true);
        dispose();
    }

    // CARGAR DATOS DEL CLIENTE SELECCIONADO
    private void cargarClienteSeleccionado() {

        int filaSeleccionada = tblClientesRegistrados.getSelectedRow();

        if (filaSeleccionada == -1) {
            return;
        }

        int filaModelo = tblClientesRegistrados
                .convertRowIndexToModel(filaSeleccionada);

        clienteSeleccionado = gestor.obtenerClientes().get(filaModelo);

        txtNombreCliente.setText(clienteSeleccionado.getNombre());
        txtEdadCliente.setText(String.valueOf(clienteSeleccionado.getEdad()));
        txtIdentidadCliente.setText(clienteSeleccionado.getIdentidad());
        txtLicenciaCliente.setText(clienteSeleccionado.getLicencia());

        btnGuardarCliente.setText("Modificar");
    }

    // METODO PARA ELIMINAR UN CLIENTE
    private void eliminarCliente() {

        int filaSeleccionada = tblClientesRegistrados.getSelectedRow();

        // VALIDAR QUE EXISTA UNA FILA SELECCIONADA
        if (filaSeleccionada == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Debe seleccionar un cliente.",
                    "Advertencia",
                    JOptionPane.WARNING_MESSAGE);

            return;
        }

        // OBTENER EL CLIENTE SELECCIONADO
        int filaModelo = tblClientesRegistrados
                .convertRowIndexToModel(filaSeleccionada);

        Cliente cliente = gestor.obtenerClientes().get(filaModelo);

        // SOLICITAR CONFIRMACION
        int opcion = JOptionPane.showConfirmDialog(
                this,
                "¿Desea eliminar al cliente "
                + cliente.getNombre() + "?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            // ELIMINAR CLIENTE
            gestor.eliminarCliente(cliente);

            // ACTUALIZAR INFORMACION
            cargarClientes();
            actualizarIndicadores();
            limpiarCampos();

            JOptionPane.showMessageDialog(
                    this,
                    "Cliente eliminado correctamente.");

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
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

        mbrClientes = new javax.swing.JMenuBar();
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

        sepOpcionesClientes = new javax.swing.JPanel();
        lblLogoClientes = new javax.swing.JLabel();
        lblNombreSistemaClientes = new javax.swing.JLabel();
        sepLogoMenuClientes = new javax.swing.JSeparator();
        btnInicioClientes = new javax.swing.JButton();
        btnClientesClientes = new javax.swing.JButton();
        btnVehiculosClientes = new javax.swing.JButton();
        btnAlquileresClientes = new javax.swing.JButton();
        btnSalirClientes = new javax.swing.JButton();
        jSeparator1 = new javax.swing.JSeparator();
        pnlPrincipalClientes = new javax.swing.JPanel();
        pnlEncabezadoClientes = new javax.swing.JPanel();
        lblIconoEncabezadoClientes = new javax.swing.JLabel();
        lblTituloClientes = new javax.swing.JLabel();
        lblSubtituloClientes = new javax.swing.JLabel();
        sepEncabezadoClientes = new javax.swing.JSeparator();
        pnlRegistroClientes = new javax.swing.JPanel();
        lblTituloRegistroClientes = new javax.swing.JLabel();
        lblIconoDatosCliente = new javax.swing.JLabel();
        sepDatosCliente = new javax.swing.JSeparator();
        lblNombreCliente = new javax.swing.JLabel();
        txtNombreCliente = new javax.swing.JTextField();
        lblEdadCliente = new javax.swing.JLabel();
        txtEdadCliente = new javax.swing.JTextField();
        lblIdentidadCliente = new javax.swing.JLabel();
        txtIdentidadCliente = new javax.swing.JTextField();
        lblLicenciaCliente = new javax.swing.JLabel();
        txtLicenciaCliente = new javax.swing.JTextField();
        btnGuardarCliente = new javax.swing.JButton();
        btnLimpiarCliente = new javax.swing.JButton();
        btnEliminarCliente = new javax.swing.JButton();
        pnlClientesRegistrados = new javax.swing.JPanel();
        lblIconoClientesRegistrados = new javax.swing.JLabel();
        lblTituloClientesRegistrados = new javax.swing.JLabel();
        sepClientesRegistrados = new javax.swing.JSeparator();
        txtBuscarCliente = new javax.swing.JTextField();
        lblIconoBuscarCliente = new javax.swing.JLabel();
        scrClientesRegistrados = new javax.swing.JScrollPane();
        tblClientesRegistrados = new javax.swing.JTable();
        pnlTotalClientes = new javax.swing.JPanel();
        lblIconoTotalClientes = new javax.swing.JLabel();
        lblTextoTotalClientes = new javax.swing.JLabel();
        lblCantidadTotalClientes = new javax.swing.JLabel();
        pnlClientesActivos = new javax.swing.JPanel();
        lblIconoClientesActivos = new javax.swing.JLabel();
        lblTextoClientesActivos = new javax.swing.JLabel();
        lblCantidadClientesActivos = new javax.swing.JLabel();
        pnlClientesInactivos = new javax.swing.JPanel();
        lblIconoClientesInactivos = new javax.swing.JLabel();
        lblTextoClientesInactivos = new javax.swing.JLabel();
        lblCantidadClientesInactivos = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Gestión de Clientes - Sistema de Alquiler de Vehículos");
        setMinimumSize(new java.awt.Dimension(1200, 700));
        setResizable(false);

        sepOpcionesClientes.setBackground(new java.awt.Color(16, 43, 80));
        sepOpcionesClientes.setPreferredSize(new java.awt.Dimension(230, 700));

        lblLogoClientes.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblLogoClientes.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/menu/96px/logo_automovil.png"))); // NOI18N

        lblNombreSistemaClientes.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblNombreSistemaClientes.setForeground(new java.awt.Color(255, 255, 255));
        lblNombreSistemaClientes.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblNombreSistemaClientes.setText("<html><center>Alquiler de<br>Vehículos</center></html>");

        sepLogoMenuClientes.setBackground(new java.awt.Color(111, 163, 220));
        sepLogoMenuClientes.setForeground(new java.awt.Color(111, 163, 220));

        btnInicioClientes.setBackground(new java.awt.Color(32, 59, 102));
        btnInicioClientes.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnInicioClientes.setForeground(new java.awt.Color(255, 255, 255));
        btnInicioClientes.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/menu/24px/inicio.png"))); // NOI18N
        btnInicioClientes.setText("Inicio");
        btnInicioClientes.setFocusPainted(false);
        btnInicioClientes.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnInicioClientes.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        btnInicioClientes.setIconTextGap(12);
        btnInicioClientes.setMargin(new java.awt.Insets(2, 15, 2, 2));
        btnInicioClientes.setPreferredSize(new java.awt.Dimension(185, 42));
        btnInicioClientes.addActionListener(this::btnInicioClientesActionPerformed);

        btnClientesClientes.setBackground(new java.awt.Color(32, 59, 102));
        btnClientesClientes.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnClientesClientes.setForeground(new java.awt.Color(255, 255, 255));
        btnClientesClientes.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/menu/24px/clientes.png"))); // NOI18N
        btnClientesClientes.setText("Clientes");
        btnClientesClientes.setFocusPainted(false);
        btnClientesClientes.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnClientesClientes.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        btnClientesClientes.setIconTextGap(12);
        btnClientesClientes.setMargin(new java.awt.Insets(2, 15, 2, 2));
        btnClientesClientes.setOpaque(true);
        btnClientesClientes.setPreferredSize(new java.awt.Dimension(185, 42));

        btnVehiculosClientes.setBackground(new java.awt.Color(32, 59, 102));
        btnVehiculosClientes.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnVehiculosClientes.setForeground(new java.awt.Color(255, 255, 255));
        btnVehiculosClientes.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/menu/24px/vehiculos.png"))); // NOI18N
        btnVehiculosClientes.setText("Vehículos");
        btnVehiculosClientes.setFocusPainted(false);
        btnVehiculosClientes.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnVehiculosClientes.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        btnVehiculosClientes.setIconTextGap(12);
        btnVehiculosClientes.setMargin(new java.awt.Insets(2, 15, 2, 2));
        btnVehiculosClientes.setPreferredSize(new java.awt.Dimension(185, 42));
        btnVehiculosClientes.addActionListener(this::btnVehiculosClientesActionPerformed);

        btnAlquileresClientes.setBackground(new java.awt.Color(32, 59, 102));
        btnAlquileresClientes.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnAlquileresClientes.setForeground(new java.awt.Color(255, 255, 255));
        btnAlquileresClientes.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/menu/24px/alquileres.png"))); // NOI18N
        btnAlquileresClientes.setText("Alquileres");
        btnAlquileresClientes.setFocusPainted(false);
        btnAlquileresClientes.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnAlquileresClientes.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        btnAlquileresClientes.setIconTextGap(12);
        btnAlquileresClientes.setMargin(new java.awt.Insets(2, 15, 2, 2));
        btnAlquileresClientes.setPreferredSize(new java.awt.Dimension(185, 42));
        btnAlquileresClientes.addActionListener(this::btnAlquileresClientesActionPerformed);

        btnSalirClientes.setBackground(new java.awt.Color(32, 59, 102));
        btnSalirClientes.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnSalirClientes.setForeground(new java.awt.Color(255, 255, 255));
        btnSalirClientes.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/menu/24px/salir.png"))); // NOI18N
        btnSalirClientes.setText("SALIR");
        btnSalirClientes.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        btnSalirClientes.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        btnSalirClientes.setIconTextGap(12);
        btnSalirClientes.setMargin(new java.awt.Insets(2, 15, 3, 2));
        btnSalirClientes.setPreferredSize(new java.awt.Dimension(185, 42));
        btnSalirClientes.addActionListener(this::btnSalirClientesActionPerformed);

        jSeparator1.setForeground(new java.awt.Color(111, 163, 220));

        javax.swing.GroupLayout sepOpcionesClientesLayout = new javax.swing.GroupLayout(sepOpcionesClientes);
        sepOpcionesClientes.setLayout(sepOpcionesClientesLayout);
        sepOpcionesClientesLayout.setHorizontalGroup(
            sepOpcionesClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sepOpcionesClientesLayout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addGroup(sepOpcionesClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, sepOpcionesClientesLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addGroup(sepOpcionesClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(lblLogoClientes)
                            .addComponent(lblNombreSistemaClientes, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(66, 66, 66))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, sepOpcionesClientesLayout.createSequentialGroup()
                        .addGroup(sepOpcionesClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(btnInicioClientes, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(sepLogoMenuClientes, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnClientesClientes, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(19, 19, 19))
                    .addGroup(sepOpcionesClientesLayout.createSequentialGroup()
                        .addGroup(sepOpcionesClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(btnSalirClientes, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnAlquileresClientes, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnVehiculosClientes, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jSeparator1))
                        .addGap(0, 0, Short.MAX_VALUE))))
        );
        sepOpcionesClientesLayout.setVerticalGroup(
            sepOpcionesClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(sepOpcionesClientesLayout.createSequentialGroup()
                .addGap(33, 33, 33)
                .addComponent(lblLogoClientes, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblNombreSistemaClientes, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(sepLogoMenuClientes, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(54, 54, 54)
                .addComponent(btnInicioClientes, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnClientesClientes, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnVehiculosClientes, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnAlquileresClientes, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jSeparator1, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnSalirClientes, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pnlPrincipalClientes.setBackground(new java.awt.Color(243, 246, 252));
        pnlPrincipalClientes.setPreferredSize(new java.awt.Dimension(970, 0));

        pnlEncabezadoClientes.setBackground(new java.awt.Color(32, 59, 102));

        lblIconoEncabezadoClientes.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/menu/64px/panel_principal.png"))); // NOI18N

        lblTituloClientes.setBackground(new java.awt.Color(32, 59, 102));
        lblTituloClientes.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblTituloClientes.setForeground(new java.awt.Color(255, 255, 255));
        lblTituloClientes.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblTituloClientes.setText("Gestión de Clientes");

        lblSubtituloClientes.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblSubtituloClientes.setForeground(new java.awt.Color(205, 220, 241));
        lblSubtituloClientes.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblSubtituloClientes.setText("Registro y administración de clientes");

        sepEncabezadoClientes.setForeground(new java.awt.Color(205, 220, 241));
        sepEncabezadoClientes.setOrientation(javax.swing.SwingConstants.VERTICAL);

        javax.swing.GroupLayout pnlEncabezadoClientesLayout = new javax.swing.GroupLayout(pnlEncabezadoClientes);
        pnlEncabezadoClientes.setLayout(pnlEncabezadoClientesLayout);
        pnlEncabezadoClientesLayout.setHorizontalGroup(
            pnlEncabezadoClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlEncabezadoClientesLayout.createSequentialGroup()
                .addGap(45, 45, 45)
                .addComponent(lblIconoEncabezadoClientes)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(sepEncabezadoClientes, javax.swing.GroupLayout.PREFERRED_SIZE, 11, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlEncabezadoClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTituloClientes)
                    .addComponent(lblSubtituloClientes, javax.swing.GroupLayout.PREFERRED_SIZE, 244, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlEncabezadoClientesLayout.setVerticalGroup(
            pnlEncabezadoClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlEncabezadoClientesLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(pnlEncabezadoClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(sepEncabezadoClientes, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlEncabezadoClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addComponent(lblIconoEncabezadoClientes, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, pnlEncabezadoClientesLayout.createSequentialGroup()
                            .addComponent(lblTituloClientes)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(lblSubtituloClientes))))
                .addContainerGap(22, Short.MAX_VALUE))
        );

        pnlRegistroClientes.setBackground(new java.awt.Color(255, 255, 255));
        pnlRegistroClientes.setPreferredSize(new java.awt.Dimension(300, 560));

        lblTituloRegistroClientes.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblTituloRegistroClientes.setForeground(new java.awt.Color(32, 59, 102));
        lblTituloRegistroClientes.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
        lblTituloRegistroClientes.setText("Datos del Cliente");

        lblIconoDatosCliente.setBackground(new java.awt.Color(189, 224, 255));
        lblIconoDatosCliente.setForeground(new java.awt.Color(52, 117, 177));
        lblIconoDatosCliente.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblIconoDatosCliente.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/indicadores_y_tarjetas/64px/clientes_azul.png"))); // NOI18N
        lblIconoDatosCliente.setOpaque(true);

        sepDatosCliente.setBackground(new java.awt.Color(220, 226, 236));
        sepDatosCliente.setForeground(new java.awt.Color(220, 226, 236));

        lblNombreCliente.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblNombreCliente.setForeground(new java.awt.Color(16, 43, 80));
        lblNombreCliente.setText("Nombre completo:");

        txtNombreCliente.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtNombreCliente.setPreferredSize(new java.awt.Dimension(260, 35));

        lblEdadCliente.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblEdadCliente.setForeground(new java.awt.Color(16, 43, 80));
        lblEdadCliente.setText("Edad:");

        txtEdadCliente.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtEdadCliente.setPreferredSize(new java.awt.Dimension(260, 35));

        lblIdentidadCliente.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblIdentidadCliente.setForeground(new java.awt.Color(16, 43, 80));
        lblIdentidadCliente.setText("Identidad:");

        txtIdentidadCliente.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtIdentidadCliente.setPreferredSize(new java.awt.Dimension(260, 35));

        lblLicenciaCliente.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblLicenciaCliente.setForeground(new java.awt.Color(16, 43, 80));
        lblLicenciaCliente.setText("Licencia de conducir:");

        txtLicenciaCliente.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtLicenciaCliente.setPreferredSize(new java.awt.Dimension(260, 35));

        btnGuardarCliente.setBackground(new java.awt.Color(129, 125, 203));
        btnGuardarCliente.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnGuardarCliente.setForeground(new java.awt.Color(255, 255, 255));
        btnGuardarCliente.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/acciones/24px/guardar.png"))); // NOI18N
        btnGuardarCliente.setText("Guardar");
        btnGuardarCliente.setFocusPainted(false);
        btnGuardarCliente.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        btnGuardarCliente.setIconTextGap(8);
        btnGuardarCliente.setPreferredSize(new java.awt.Dimension(125, 42));
        btnGuardarCliente.addActionListener(this::btnGuardarClienteActionPerformed);

        btnLimpiarCliente.setBackground(new java.awt.Color(252, 214, 194));
        btnLimpiarCliente.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnLimpiarCliente.setForeground(new java.awt.Color(16, 43, 80));
        btnLimpiarCliente.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/acciones/24px/limpiar.png"))); // NOI18N
        btnLimpiarCliente.setText("Limpiar");
        btnLimpiarCliente.setFocusPainted(false);
        btnLimpiarCliente.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        btnLimpiarCliente.setIconTextGap(8);
        btnLimpiarCliente.setPreferredSize(new java.awt.Dimension(125, 42));
        btnLimpiarCliente.addActionListener(this::btnLimpiarClienteActionPerformed);

        btnEliminarCliente.setBackground(new java.awt.Color(253, 226, 226));
        btnEliminarCliente.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnEliminarCliente.setForeground(new java.awt.Color(185, 28, 28));
        btnEliminarCliente.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/estados_y_resumenes/24px/advertencia.png"))); // NOI18N
        btnEliminarCliente.setText("Eliminar");
        btnEliminarCliente.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnEliminarCliente.setFocusPainted(false);
        btnEliminarCliente.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        btnEliminarCliente.setIconTextGap(8);
        btnEliminarCliente.setPreferredSize(new java.awt.Dimension(125, 42));
        btnEliminarCliente.addActionListener(this::btnEliminarClienteActionPerformed);

        javax.swing.GroupLayout pnlRegistroClientesLayout = new javax.swing.GroupLayout(pnlRegistroClientes);
        pnlRegistroClientes.setLayout(pnlRegistroClientesLayout);
        pnlRegistroClientesLayout.setHorizontalGroup(
            pnlRegistroClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(sepDatosCliente, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addGroup(pnlRegistroClientesLayout.createSequentialGroup()
                .addGroup(pnlRegistroClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlRegistroClientesLayout.createSequentialGroup()
                        .addGap(15, 15, 15)
                        .addComponent(lblIconoDatosCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 57, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(lblTituloRegistroClientes))
                    .addGroup(pnlRegistroClientesLayout.createSequentialGroup()
                        .addGap(16, 16, 16)
                        .addGroup(pnlRegistroClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblNombreCliente)
                            .addComponent(txtNombreCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 262, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblEdadCliente)
                            .addComponent(lblIdentidadCliente)
                            .addComponent(lblLicenciaCliente)
                            .addGroup(pnlRegistroClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addGroup(pnlRegistroClientesLayout.createSequentialGroup()
                                    .addComponent(btnGuardarCliente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(btnLimpiarCliente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addComponent(txtLicenciaCliente, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(txtIdentidadCliente, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(txtEdadCliente, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                    .addGroup(pnlRegistroClientesLayout.createSequentialGroup()
                        .addGap(77, 77, 77)
                        .addComponent(btnEliminarCliente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(22, 22, 22))
        );
        pnlRegistroClientesLayout.setVerticalGroup(
            pnlRegistroClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlRegistroClientesLayout.createSequentialGroup()
                .addGroup(pnlRegistroClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlRegistroClientesLayout.createSequentialGroup()
                        .addGap(32, 32, 32)
                        .addComponent(lblTituloRegistroClientes)
                        .addGap(34, 34, 34))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlRegistroClientesLayout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(lblIconoDatosCliente)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)))
                .addComponent(sepDatosCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 10, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(21, 21, 21)
                .addComponent(lblNombreCliente)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtNombreCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(lblEdadCliente)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtEdadCliente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(lblIdentidadCliente)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtIdentidadCliente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(lblLicenciaCliente)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtLicenciaCliente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(40, 40, 40)
                .addGroup(pnlRegistroClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnGuardarCliente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLimpiarCliente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(btnEliminarCliente, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pnlClientesRegistrados.setBackground(new java.awt.Color(255, 255, 255));
        pnlClientesRegistrados.setPreferredSize(new java.awt.Dimension(610, 560));

        lblIconoClientesRegistrados.setBackground(new java.awt.Color(234, 227, 250));
        lblIconoClientesRegistrados.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblIconoClientesRegistrados.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/indicadores_y_tarjetas/64px/vehiculos_morado.png"))); // NOI18N
        lblIconoClientesRegistrados.setOpaque(true);

        lblTituloClientesRegistrados.setFont(new java.awt.Font("Segoe UI", 1, 16)); // NOI18N
        lblTituloClientesRegistrados.setForeground(new java.awt.Color(32, 59, 102));
        lblTituloClientesRegistrados.setText("Clientes Registrados");

        sepClientesRegistrados.setBackground(new java.awt.Color(220, 226, 236));
        sepClientesRegistrados.setForeground(new java.awt.Color(220, 226, 236));

        txtBuscarCliente.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        txtBuscarCliente.setForeground(new java.awt.Color(16, 43, 80));
        txtBuscarCliente.setPreferredSize(new java.awt.Dimension(110, 35));
        txtBuscarCliente.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtBuscarClienteKeyReleased(evt);
            }
        });

        lblIconoBuscarCliente.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblIconoBuscarCliente.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/acciones/24px/buscar.png"))); // NOI18N

        tblClientesRegistrados.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblClientesRegistrados.setForeground(new java.awt.Color(16, 43, 80));
        tblClientesRegistrados.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Nombre", "Edad", "Identidad", "Licencia"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.Integer.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblClientesRegistrados.setFillsViewportHeight(true);
        tblClientesRegistrados.setGridColor(new java.awt.Color(220, 226, 236));
        tblClientesRegistrados.setRowHeight(30);
        tblClientesRegistrados.setSelectionBackground(new java.awt.Color(234, 227, 250));
        tblClientesRegistrados.setSelectionForeground(new java.awt.Color(16, 43, 80));
        tblClientesRegistrados.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblClientesRegistradosMouseClicked(evt);
            }
        });
        scrClientesRegistrados.setViewportView(tblClientesRegistrados);

        pnlTotalClientes.setBackground(new java.awt.Color(221, 238, 255));
        pnlTotalClientes.setPreferredSize(new java.awt.Dimension(170, 85));

        lblIconoTotalClientes.setBackground(new java.awt.Color(189, 224, 255));
        lblIconoTotalClientes.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblIconoTotalClientes.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/indicadores_y_tarjetas/48px/clientes_azul.png"))); // NOI18N
        lblIconoTotalClientes.setOpaque(true);

        lblTextoTotalClientes.setFont(new java.awt.Font("Segoe UI", 1, 11)); // NOI18N
        lblTextoTotalClientes.setForeground(new java.awt.Color(16, 43, 80));
        lblTextoTotalClientes.setText("Total clientes");

        lblCantidadTotalClientes.setFont(new java.awt.Font("Segoe UI", 1, 26)); // NOI18N
        lblCantidadTotalClientes.setForeground(new java.awt.Color(16, 43, 80));
        lblCantidadTotalClientes.setText("0");

        javax.swing.GroupLayout pnlTotalClientesLayout = new javax.swing.GroupLayout(pnlTotalClientes);
        pnlTotalClientes.setLayout(pnlTotalClientesLayout);
        pnlTotalClientesLayout.setHorizontalGroup(
            pnlTotalClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTotalClientesLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblIconoTotalClientes)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlTotalClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTextoTotalClientes, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblCantidadTotalClientes))
                .addContainerGap(19, Short.MAX_VALUE))
        );
        pnlTotalClientesLayout.setVerticalGroup(
            pnlTotalClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTotalClientesLayout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(pnlTotalClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(pnlTotalClientesLayout.createSequentialGroup()
                        .addComponent(lblTextoTotalClientes)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblCantidadTotalClientes, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                    .addComponent(lblIconoTotalClientes))
                .addContainerGap(20, Short.MAX_VALUE))
        );

        pnlClientesActivos.setBackground(new java.awt.Color(234, 227, 250));
        pnlClientesActivos.setPreferredSize(new java.awt.Dimension(170, 85));

        lblIconoClientesActivos.setBackground(new java.awt.Color(216, 205, 245));
        lblIconoClientesActivos.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblIconoClientesActivos.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/indicadores_y_tarjetas/48px/mayores_edad.png"))); // NOI18N
        lblIconoClientesActivos.setOpaque(true);

        lblTextoClientesActivos.setFont(new java.awt.Font("Segoe UI", 1, 11)); // NOI18N
        lblTextoClientesActivos.setForeground(new java.awt.Color(16, 43, 80));
        lblTextoClientesActivos.setText("Clientes Activos");

        lblCantidadClientesActivos.setFont(new java.awt.Font("Segoe UI", 1, 26)); // NOI18N
        lblCantidadClientesActivos.setForeground(new java.awt.Color(16, 43, 80));
        lblCantidadClientesActivos.setText("0");

        javax.swing.GroupLayout pnlClientesActivosLayout = new javax.swing.GroupLayout(pnlClientesActivos);
        pnlClientesActivos.setLayout(pnlClientesActivosLayout);
        pnlClientesActivosLayout.setHorizontalGroup(
            pnlClientesActivosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlClientesActivosLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblIconoClientesActivos)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlClientesActivosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTextoClientesActivos, javax.swing.GroupLayout.DEFAULT_SIZE, 98, Short.MAX_VALUE)
                    .addGroup(pnlClientesActivosLayout.createSequentialGroup()
                        .addComponent(lblCantidadClientesActivos)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        pnlClientesActivosLayout.setVerticalGroup(
            pnlClientesActivosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlClientesActivosLayout.createSequentialGroup()
                .addContainerGap(17, Short.MAX_VALUE)
                .addGroup(pnlClientesActivosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(pnlClientesActivosLayout.createSequentialGroup()
                        .addComponent(lblTextoClientesActivos)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblCantidadClientesActivos, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(lblIconoClientesActivos))
                .addGap(20, 20, 20))
        );

        pnlClientesInactivos.setBackground(new java.awt.Color(252, 232, 221));
        pnlClientesInactivos.setPreferredSize(new java.awt.Dimension(170, 85));

        lblIconoClientesInactivos.setBackground(new java.awt.Color(252, 214, 194));
        lblIconoClientesInactivos.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblIconoClientesInactivos.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/indicadores_y_tarjetas/48px/alquileres_naranja.png"))); // NOI18N
        lblIconoClientesInactivos.setOpaque(true);

        lblTextoClientesInactivos.setFont(new java.awt.Font("Segoe UI", 1, 11)); // NOI18N
        lblTextoClientesInactivos.setForeground(new java.awt.Color(16, 43, 80));
        lblTextoClientesInactivos.setText("Clientes Inactivos");

        lblCantidadClientesInactivos.setFont(new java.awt.Font("Segoe UI", 1, 26)); // NOI18N
        lblCantidadClientesInactivos.setForeground(new java.awt.Color(16, 43, 80));
        lblCantidadClientesInactivos.setText("0");

        javax.swing.GroupLayout pnlClientesInactivosLayout = new javax.swing.GroupLayout(pnlClientesInactivos);
        pnlClientesInactivos.setLayout(pnlClientesInactivosLayout);
        pnlClientesInactivosLayout.setHorizontalGroup(
            pnlClientesInactivosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlClientesInactivosLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblIconoClientesInactivos)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnlClientesInactivosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTextoClientesInactivos)
                    .addComponent(lblCantidadClientesInactivos))
                .addContainerGap(14, Short.MAX_VALUE))
        );
        pnlClientesInactivosLayout.setVerticalGroup(
            pnlClientesInactivosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlClientesInactivosLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(pnlClientesInactivosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(pnlClientesInactivosLayout.createSequentialGroup()
                        .addComponent(lblTextoClientesInactivos)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblCantidadClientesInactivos, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                    .addComponent(lblIconoClientesInactivos))
                .addContainerGap(19, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout pnlClientesRegistradosLayout = new javax.swing.GroupLayout(pnlClientesRegistrados);
        pnlClientesRegistrados.setLayout(pnlClientesRegistradosLayout);
        pnlClientesRegistradosLayout.setHorizontalGroup(
            pnlClientesRegistradosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlClientesRegistradosLayout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addComponent(lblIconoClientesRegistrados)
                .addGap(18, 18, 18)
                .addComponent(lblTituloClientesRegistrados)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlClientesRegistradosLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(sepClientesRegistrados, javax.swing.GroupLayout.PREFERRED_SIZE, 610, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlClientesRegistradosLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(pnlClientesRegistradosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlClientesRegistradosLayout.createSequentialGroup()
                        .addComponent(pnlTotalClientes, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(31, 31, 31)
                        .addComponent(pnlClientesActivos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(pnlClientesInactivos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnlClientesRegistradosLayout.createSequentialGroup()
                        .addComponent(txtBuscarCliente, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblIconoBuscarCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(scrClientesRegistrados))
                .addGap(16, 16, 16))
        );
        pnlClientesRegistradosLayout.setVerticalGroup(
            pnlClientesRegistradosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlClientesRegistradosLayout.createSequentialGroup()
                .addGroup(pnlClientesRegistradosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(pnlClientesActivos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlClientesRegistradosLayout.createSequentialGroup()
                        .addGroup(pnlClientesRegistradosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(pnlClientesRegistradosLayout.createSequentialGroup()
                                .addGap(12, 12, 12)
                                .addComponent(lblIconoClientesRegistrados, javax.swing.GroupLayout.PREFERRED_SIZE, 64, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(pnlClientesRegistradosLayout.createSequentialGroup()
                                .addGap(29, 29, 29)
                                .addComponent(lblTituloClientesRegistrados)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(sepClientesRegistrados, javax.swing.GroupLayout.PREFERRED_SIZE, 11, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addGroup(pnlClientesRegistradosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lblIconoBuscarCliente, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtBuscarCliente, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(18, 18, 18)
                        .addComponent(scrClientesRegistrados, javax.swing.GroupLayout.PREFERRED_SIZE, 248, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(33, 33, 33)
                        .addComponent(pnlTotalClientes, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(pnlClientesInactivos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(44, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout pnlPrincipalClientesLayout = new javax.swing.GroupLayout(pnlPrincipalClientes);
        pnlPrincipalClientes.setLayout(pnlPrincipalClientesLayout);
        pnlPrincipalClientesLayout.setHorizontalGroup(
            pnlPrincipalClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlEncabezadoClientes, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(pnlPrincipalClientesLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(pnlRegistroClientes, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(pnlClientesRegistrados, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(22, Short.MAX_VALUE))
        );
        pnlPrincipalClientesLayout.setVerticalGroup(
            pnlPrincipalClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPrincipalClientesLayout.createSequentialGroup()
                .addComponent(pnlEncabezadoClientes, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(pnlPrincipalClientesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(pnlRegistroClientes, javax.swing.GroupLayout.DEFAULT_SIZE, 580, Short.MAX_VALUE)
                    .addComponent(pnlClientesRegistrados, javax.swing.GroupLayout.DEFAULT_SIZE, 580, Short.MAX_VALUE))
                .addGap(0, 23, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addComponent(sepOpcionesClientes, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, 0)
                .addComponent(pnlPrincipalClientes, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlPrincipalClientes, javax.swing.GroupLayout.DEFAULT_SIZE, 721, Short.MAX_VALUE)
            .addComponent(sepOpcionesClientes, javax.swing.GroupLayout.DEFAULT_SIZE, 721, Short.MAX_VALUE)
        );

        mbrClientes.setBackground(new java.awt.Color(243, 246, 252));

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
        mbrClientes.add(mnuArchivo);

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
        mbrClientes.add(mnuGestion);

        mnuAyuda.setForeground(new java.awt.Color(32, 59, 102));
        mnuAyuda.setFont(new java.awt.Font("Segoe UI", 1, 13));
        mnuAyuda.setText("Ayuda");
        mniAcercaDe.setForeground(new java.awt.Color(32, 59, 102));
        mniAcercaDe.setFont(new java.awt.Font("Segoe UI", 0, 13));
        mniAcercaDe.setText("Acerca de");
        mnuAyuda.add(mniAcercaDe);
        mbrClientes.add(mnuAyuda);

        setJMenuBar(mbrClientes);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnLimpiarClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarClienteActionPerformed
        // TODO add your handling code here:
        limpiarCampos();
    }//GEN-LAST:event_btnLimpiarClienteActionPerformed

    private void btnGuardarClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarClienteActionPerformed
        // TODO add your handling code here:
        guardarCliente();
    }//GEN-LAST:event_btnGuardarClienteActionPerformed

    private void txtBuscarClienteKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBuscarClienteKeyReleased
        // TODO add your handling code here:
        filtrarClientes();
    }//GEN-LAST:event_txtBuscarClienteKeyReleased

    private void btnInicioClientesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnInicioClientesActionPerformed
        // TODO add your handling code here:
        regresarInicio();
    }//GEN-LAST:event_btnInicioClientesActionPerformed

    private void btnSalirClientesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSalirClientesActionPerformed
        // TODO add your handling code here:
        confirmarSalida();
    }//GEN-LAST:event_btnSalirClientesActionPerformed

    private void btnVehiculosClientesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVehiculosClientesActionPerformed
        // TODO add your handling code here:
        abrirVehiculos();
    }//GEN-LAST:event_btnVehiculosClientesActionPerformed

    private void btnAlquileresClientesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAlquileresClientesActionPerformed
        // TODO add your handling code here:
        abrirAlquileres();
    }//GEN-LAST:event_btnAlquileresClientesActionPerformed

    private void tblClientesRegistradosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblClientesRegistradosMouseClicked
        // TODO add your handling code here:
        if (evt.getClickCount() == 2) {
            cargarClienteSeleccionado();
        }
    }//GEN-LAST:event_tblClientesRegistradosMouseClicked

    private void btnEliminarClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarClienteActionPerformed
        // TODO add your handling code here:
        eliminarCliente();
    }//GEN-LAST:event_btnEliminarClienteActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new FrmClientes().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAlquileresClientes;
    private javax.swing.JButton btnClientesClientes;
    private javax.swing.JButton btnEliminarCliente;
    private javax.swing.JButton btnGuardarCliente;
    private javax.swing.JButton btnInicioClientes;
    private javax.swing.JButton btnLimpiarCliente;
    private javax.swing.JButton btnSalirClientes;
    private javax.swing.JButton btnVehiculosClientes;
    private javax.swing.JSeparator jSeparator1;
    private javax.swing.JLabel lblCantidadClientesActivos;
    private javax.swing.JLabel lblCantidadClientesInactivos;
    private javax.swing.JLabel lblCantidadTotalClientes;
    private javax.swing.JLabel lblEdadCliente;
    private javax.swing.JLabel lblIconoBuscarCliente;
    private javax.swing.JLabel lblIconoClientesActivos;
    private javax.swing.JLabel lblIconoClientesInactivos;
    private javax.swing.JLabel lblIconoClientesRegistrados;
    private javax.swing.JLabel lblIconoDatosCliente;
    private javax.swing.JLabel lblIconoEncabezadoClientes;
    private javax.swing.JLabel lblIconoTotalClientes;
    private javax.swing.JLabel lblIdentidadCliente;
    private javax.swing.JLabel lblLicenciaCliente;
    private javax.swing.JLabel lblLogoClientes;
    private javax.swing.JLabel lblNombreCliente;
    private javax.swing.JLabel lblNombreSistemaClientes;
    private javax.swing.JLabel lblSubtituloClientes;
    private javax.swing.JLabel lblTextoClientesActivos;
    private javax.swing.JLabel lblTextoClientesInactivos;
    private javax.swing.JLabel lblTextoTotalClientes;
    private javax.swing.JLabel lblTituloClientes;
    private javax.swing.JLabel lblTituloClientesRegistrados;
    private javax.swing.JLabel lblTituloRegistroClientes;
    private javax.swing.JPanel pnlClientesActivos;
    private javax.swing.JPanel pnlClientesInactivos;
    private javax.swing.JPanel pnlClientesRegistrados;
    private javax.swing.JPanel pnlEncabezadoClientes;
    private javax.swing.JPanel pnlPrincipalClientes;
    private javax.swing.JPanel pnlRegistroClientes;
    private javax.swing.JPanel pnlTotalClientes;
    private javax.swing.JScrollPane scrClientesRegistrados;
    private javax.swing.JSeparator sepClientesRegistrados;
    private javax.swing.JSeparator sepDatosCliente;
    private javax.swing.JSeparator sepEncabezadoClientes;
    private javax.swing.JSeparator sepLogoMenuClientes;
    private javax.swing.JPanel sepOpcionesClientes;
    private javax.swing.JTable tblClientesRegistrados;
    private javax.swing.JTextField txtBuscarCliente;
    private javax.swing.JTextField txtEdadCliente;
    private javax.swing.JTextField txtIdentidadCliente;
    private javax.swing.JTextField txtLicenciaCliente;
    private javax.swing.JTextField txtNombreCliente;
    private javax.swing.JMenuBar mbrClientes;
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
