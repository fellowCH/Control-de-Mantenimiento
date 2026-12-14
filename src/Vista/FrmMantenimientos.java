package Vista;

import Gestion.GestorArchivos;
import Gestion.GestorSistema;
import Modelo.EquipoMedico;
import Modelo.OrdenMantenimiento;
import java.awt.Dimension;
import java.io.File;
import java.io.IOException;
import java.util.Objects;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

/** Formulario para registrar, modificar, eliminar y priorizar órdenes de mantenimiento. */
public class FrmMantenimientos extends javax.swing.JFrame {

    private final GestorSistema gestor;
    private final GestorArchivos gestorArchivos;

    public FrmMantenimientos() {
        this(new GestorSistema());
    }

    public FrmMantenimientos(GestorSistema gestor) {
        initComponents();
        this.gestor = Objects.requireNonNull(gestor, "El gestor es obligatorio.");
        this.gestorArchivos = new GestorArchivos();

        tblMantenimientos.getTableHeader().setReorderingAllowed(false);
        tblMantenimientos.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        setMinimumSize(new Dimension(920, 680));
        setSize(Math.max(getWidth(), 1120), getHeight());
        setLocationRelativeTo(null);

        cargarEquiposEnCombo();
        actualizarTabla();
        actualizarIndicadores();
        configurarEventos();
    }

    private void configurarEventos() {
        btnRegistrar.addActionListener(e -> registrarOrden());
        btnModificar.addActionListener(e -> modificarOrden());
        btnEliminar.addActionListener(e -> eliminarOrden());
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        btnGuardarDatos.addActionListener(e -> guardarDatos());
        btnCargarDatos.addActionListener(e -> cargarDatos());
        btnExportarCSV.addActionListener(e -> exportarCSV());
        tblMantenimientos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                cargarOrdenSeleccionada();
            }
        });
    }

    public final void cargarEquiposEnCombo() {
        EquipoMedico seleccionado = (EquipoMedico) cmbEquipo.getSelectedItem();
        DefaultComboBoxModel<EquipoMedico> modeloCombo = new DefaultComboBoxModel<>();
        for (EquipoMedico equipo : gestor.obtenerEquipos()) {
            modeloCombo.addElement(equipo);
        }
        cmbEquipo.setModel(modeloCombo);
        if (seleccionado != null) {
            cmbEquipo.setSelectedItem(seleccionado);
        }
    }

    private void registrarOrden() {
        try {
            OrdenMantenimiento orden = crearOrdenDesdeFormulario();
            if (!gestor.registrarOrden(orden)) {
                mostrarAviso("Ya existe una orden con el número " + orden.getNumeroOrden()
                        + " o el equipo no está registrado.");
                return;
            }
            actualizarTabla();
            actualizarIndicadores();
            limpiarFormulario();
            lblEstado.setText("Orden registrada: #" + orden.getNumeroOrden());
        } catch (IllegalArgumentException ex) {
            mostrarAviso(ex.getMessage());
        }
    }

    private void modificarOrden() {
        OrdenMantenimiento seleccionada = obtenerOrdenSeleccionada();
        if (seleccionada == null) {
            return;
        }
        int numeroOriginal = seleccionada.getNumeroOrden();
        try {
            OrdenMantenimiento actualizada = crearOrdenDesdeFormulario();
            if (!gestor.modificarOrden(numeroOriginal, actualizada)) {
                mostrarAviso("No se pudo modificar la orden #" + numeroOriginal + ".");
                return;
            }
            actualizarTabla();
            actualizarIndicadores();
            seleccionarFilaPorNumero(numeroOriginal);
            lblEstado.setText("Orden modificada: #" + numeroOriginal);
        } catch (IllegalArgumentException ex) {
            mostrarAviso(ex.getMessage());
        }
    }

    private void eliminarOrden() {
        OrdenMantenimiento orden = obtenerOrdenSeleccionada();
        if (orden == null) {
            return;
        }
        int numero = orden.getNumeroOrden();
        String[] opciones = {"Eliminar", "Cancelar"};
        int opcion = JOptionPane.showOptionDialog(this,
                "¿Eliminar la orden #" + numero + " del equipo " + orden.getEquipo().getNumeroSerie() + "?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE, null, opciones, opciones[1]);
        if (opcion != 0) {
            lblEstado.setText("Eliminación cancelada.");
            return;
        }
        if (!gestor.eliminarOrden(numero)) {
            mostrarAviso("No se pudo eliminar la orden #" + numero + ".");
            return;
        }
        actualizarTabla();
        actualizarIndicadores();
        limpiarFormulario();
        lblEstado.setText("Orden eliminada: #" + numero);
    }

    private void limpiarFormulario() {
        cargarEquiposEnCombo();
        txtNumeroOrden.setText("");
        txtTecnico.setText("");
        txtFecha.setText("");
        txtObservaciones.setText("");
        if (cmbEquipo.getItemCount() > 0) {
            cmbEquipo.setSelectedIndex(0);
        }
        cmbTipoMantenimiento.setSelectedIndex(0);
        cmbEstado.setSelectedIndex(0);
        chkPrioritario.setSelected(false);
        activarModoEdicion(false);
        tblMantenimientos.clearSelection();
        lblEstado.setText("Formulario limpio. Complete los datos para registrar una orden.");
        txtNumeroOrden.requestFocusInWindow();
    }

    private void guardarDatos() {
        try {
            gestorArchivos.guardarSistema(gestor);
            lblEstado.setText("Datos guardados localmente en la carpeta 'datos'.");
            JOptionPane.showMessageDialog(this,
                    "Equipos y órdenes guardados correctamente.",
                    "Guardado local", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            mostrarAviso("Error al guardar los archivos: " + ex.getMessage());
        }
    }

    private void cargarDatos() {
        try {
            gestorArchivos.cargarSistema(gestor);
            cargarEquiposEnCombo();
            actualizarTabla();
            actualizarIndicadores();
            limpiarFormulario();
            lblEstado.setText("Datos cargados desde los archivos locales.");
        } catch (IOException ex) {
            mostrarAviso("Error al cargar los archivos: " + ex.getMessage());
        }
    }

    private void exportarCSV() {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Exportar órdenes de mantenimiento a CSV");
        selector.setFileFilter(new FileNameExtensionFilter("Archivos CSV (*.csv)", "csv"));
        selector.setSelectedFile(new File("ordenes_mantenimiento.csv"));

        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File archivo = selector.getSelectedFile();
        if (!archivo.getName().toLowerCase().endsWith(".csv")) {
            archivo = new File(archivo.getAbsolutePath() + ".csv");
        }

        try {
            gestorArchivos.exportarOrdenesCSV(gestor, archivo);
            lblEstado.setText("CSV exportado: " + archivo.getName());
            JOptionPane.showMessageDialog(this,
                    "Archivo CSV exportado correctamente en:\n" + archivo.getAbsolutePath(),
                    "Exportación CSV", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            mostrarAviso("Error al exportar CSV: " + ex.getMessage());
        }
    }

    private OrdenMantenimiento crearOrdenDesdeFormulario() {
        int numeroOrden;
        try {
            numeroOrden = Integer.parseInt(txtNumeroOrden.getText().trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Ingrese un número de orden entero válido.");
        }

        EquipoMedico equipo = (EquipoMedico) cmbEquipo.getSelectedItem();
        if (equipo == null) {
            throw new IllegalArgumentException("No hay equipos médicos registrados para asociar.");
        }

        String tipo = cmbTipoMantenimiento.getSelectedItem().toString();
        String tecnico = txtTecnico.getText();
        String fecha = txtFecha.getText();
        String estado = cmbEstado.getSelectedItem().toString();
        String observaciones = txtObservaciones.getText();
        boolean prioritario = chkPrioritario.isSelected();

        return new OrdenMantenimiento(
                numeroOrden, equipo, tipo, tecnico, fecha, estado, observaciones, prioritario);
    }

    private OrdenMantenimiento obtenerOrdenSeleccionada() {
        int fila = tblMantenimientos.getSelectedRow();
        if (fila < 0) {
            return null;
        }
        int numeroOrden = Integer.parseInt(tblMantenimientos.getValueAt(fila, 0).toString());
        return gestor.buscarOrden(numeroOrden);
    }

    private void cargarOrdenSeleccionada() {
        OrdenMantenimiento orden = obtenerOrdenSeleccionada();
        if (orden == null) {
            if (!txtNumeroOrden.isEditable()) {
                limpiarFormulario();
            }
            return;
        }

        txtNumeroOrden.setText(String.valueOf(orden.getNumeroOrden()));
        cmbEquipo.setSelectedItem(orden.getEquipo());
        cmbTipoMantenimiento.setSelectedItem(orden.getTipoMantenimiento());
        txtTecnico.setText(orden.getTecnicoResponsable());
        txtFecha.setText(orden.getFecha());
        cmbEstado.setSelectedItem(orden.getEstado());
        chkPrioritario.setSelected(orden.isPrioritario());
        txtObservaciones.setText(orden.getObservaciones());

        activarModoEdicion(true);
        lblEstado.setText("Orden seleccionada: #" + orden.getNumeroOrden());
    }

    private void activarModoEdicion(boolean editando) {
        txtNumeroOrden.setEditable(!editando);
        btnRegistrar.setEnabled(!editando);
        btnModificar.setEnabled(editando);
        btnEliminar.setEnabled(editando);
    }

    private boolean seleccionarFilaPorNumero(int numeroOrden) {
        for (int fila = 0; fila < tblMantenimientos.getRowCount(); fila++) {
            int numFila = Integer.parseInt(tblMantenimientos.getValueAt(fila, 0).toString());
            if (numFila == numeroOrden) {
                tblMantenimientos.setRowSelectionInterval(fila, fila);
                tblMantenimientos.scrollRectToVisible(tblMantenimientos.getCellRect(fila, 0, true));
                return true;
            }
        }
        return false;
    }

    private void actualizarTabla() {
        DefaultTableModel modelo = (DefaultTableModel) tblMantenimientos.getModel();
        tblMantenimientos.clearSelection();
        modelo.setRowCount(0);
        for (OrdenMantenimiento orden : gestor.obtenerOrdenes()) {
            modelo.addRow(new Object[]{
                orden.getNumeroOrden(),
                orden.getEquipo().getNumeroSerie() + " - " + orden.getEquipo().getNombre(),
                orden.getTipoMantenimiento(),
                orden.getTecnicoResponsable(),
                orden.getFecha(),
                orden.getEstado(),
                orden.isPrioritario() ? "Sí" : "No",
                orden.getObservaciones()
            });
        }
    }

    private void actualizarIndicadores() {
        lblTotalOrdenes.setText("Órdenes: " + gestor.contarOrdenes());
        lblPrioritarias.setText("Prioritarias activas: " + gestor.contarOrdenesPrioritariasActivas());
        lblPendientes.setText("Pendientes: " + gestor.contarOrdenesPendientes());
        lblEnProceso.setText("En proceso: " + gestor.contarOrdenesEnProceso());
        lblFinalizadas.setText("Finalizadas: " + gestor.contarOrdenesFinalizadas());
    }

    private void mostrarAviso(String mensaje) {
        lblEstado.setText(mensaje);
        JOptionPane.showMessageDialog(this, mensaje, "Órdenes de mantenimiento", JOptionPane.WARNING_MESSAGE);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitulo = new javax.swing.JLabel();
        pnlDatosOrden = new javax.swing.JPanel();
        lblNumeroOrden = new javax.swing.JLabel();
        txtNumeroOrden = new javax.swing.JTextField();
        lblEquipo = new javax.swing.JLabel();
        cmbEquipo = new javax.swing.JComboBox<>();
        lblTipo = new javax.swing.JLabel();
        cmbTipoMantenimiento = new javax.swing.JComboBox<>();
        lblTecnico = new javax.swing.JLabel();
        txtTecnico = new javax.swing.JTextField();
        pnlEstadoPrioridad = new javax.swing.JPanel();
        lblFecha = new javax.swing.JLabel();
        txtFecha = new javax.swing.JTextField();
        lblEstadoOrden = new javax.swing.JLabel();
        cmbEstado = new javax.swing.JComboBox<>();
        chkPrioritario = new javax.swing.JCheckBox();
        lblObservaciones = new javax.swing.JLabel();
        scrObservaciones = new javax.swing.JScrollPane();
        txtObservaciones = new javax.swing.JTextArea();
        btnRegistrar = new javax.swing.JButton();
        btnModificar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        btnGuardarDatos = new javax.swing.JButton();
        btnCargarDatos = new javax.swing.JButton();
        btnExportarCSV = new javax.swing.JButton();
        lblTotalOrdenes = new javax.swing.JLabel();
        lblPrioritarias = new javax.swing.JLabel();
        lblPendientes = new javax.swing.JLabel();
        lblEnProceso = new javax.swing.JLabel();
        lblFinalizadas = new javax.swing.JLabel();
        scrMantenimientos = new javax.swing.JScrollPane();
        tblMantenimientos = new javax.swing.JTable();
        lblEstado = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Control de mantenimiento · Órdenes de servicio");

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 23)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(25, 58, 71));
        lblTitulo.setText("Gestión de órdenes de mantenimiento");

        pnlDatosOrden.setBorder(javax.swing.BorderFactory.createTitledBorder("Datos de la orden"));

        lblNumeroOrden.setText("Número de orden");

        lblEquipo.setText("Equipo médico");

        lblTipo.setText("Tipo de mantenimiento");

        cmbTipoMantenimiento.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Preventivo", "Correctivo" }));

        lblTecnico.setText("Técnico responsable");

        javax.swing.GroupLayout pnlDatosOrdenLayout = new javax.swing.GroupLayout(pnlDatosOrden);
        pnlDatosOrden.setLayout(pnlDatosOrdenLayout);
        pnlDatosOrdenLayout.setHorizontalGroup(
            pnlDatosOrdenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDatosOrdenLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlDatosOrdenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblNumeroOrden)
                    .addComponent(lblEquipo)
                    .addComponent(lblTipo)
                    .addComponent(lblTecnico))
                .addGap(12, 12, 12)
                .addGroup(pnlDatosOrdenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtNumeroOrden, 160, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cmbEquipo, 160, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cmbTipoMantenimiento, 160, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtTecnico, 160, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(12, 12, 12))
        );
        pnlDatosOrdenLayout.setVerticalGroup(
            pnlDatosOrdenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDatosOrdenLayout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addGroup(pnlDatosOrdenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNumeroOrden)
                    .addComponent(txtNumeroOrden, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(pnlDatosOrdenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblEquipo)
                    .addComponent(cmbEquipo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(pnlDatosOrdenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTipo)
                    .addComponent(cmbTipoMantenimiento, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(pnlDatosOrdenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTecnico)
                    .addComponent(txtTecnico, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(16, 16, 16))
        );

        pnlEstadoPrioridad.setBorder(javax.swing.BorderFactory.createTitledBorder("Programación, prioridad y observaciones"));

        lblFecha.setText("Fecha (dd/MM/aaaa)");

        lblEstadoOrden.setText("Estado");

        cmbEstado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Pendiente", "En proceso", "Finalizado" }));

        chkPrioritario.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        chkPrioritario.setText("Atención prioritaria");

        lblObservaciones.setText("Observaciones");

        txtObservaciones.setColumns(20);
        txtObservaciones.setLineWrap(true);
        txtObservaciones.setRows(3);
        txtObservaciones.setWrapStyleWord(true);
        scrObservaciones.setViewportView(txtObservaciones);

        javax.swing.GroupLayout pnlEstadoPrioridadLayout = new javax.swing.GroupLayout(pnlEstadoPrioridad);
        pnlEstadoPrioridad.setLayout(pnlEstadoPrioridadLayout);
        pnlEstadoPrioridadLayout.setHorizontalGroup(
            pnlEstadoPrioridadLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlEstadoPrioridadLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlEstadoPrioridadLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblFecha)
                    .addComponent(lblEstadoOrden)
                    .addComponent(lblObservaciones))
                .addGap(12, 12, 12)
                .addGroup(pnlEstadoPrioridadLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlEstadoPrioridadLayout.createSequentialGroup()
                        .addComponent(cmbEstado, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(chkPrioritario)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addComponent(txtFecha, 160, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(scrObservaciones, 160, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(12, 12, 12))
        );
        pnlEstadoPrioridadLayout.setVerticalGroup(
            pnlEstadoPrioridadLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlEstadoPrioridadLayout.createSequentialGroup()
                .addGap(6, 6, 6)
                .addGroup(pnlEstadoPrioridadLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblFecha)
                    .addComponent(txtFecha, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(pnlEstadoPrioridadLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblEstadoOrden)
                    .addComponent(cmbEstado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(chkPrioritario))
                .addGap(8, 8, 8)
                .addGroup(pnlEstadoPrioridadLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblObservaciones)
                    .addComponent(scrObservaciones, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8))
        );

        btnRegistrar.setText("Registrar");

        btnModificar.setText("Modificar");
        btnModificar.setEnabled(false);

        btnEliminar.setText("Eliminar");
        btnEliminar.setEnabled(false);

        btnLimpiar.setText("Limpiar");

        btnGuardarDatos.setText("Guardar datos");

        btnCargarDatos.setText("Cargar datos");

        btnExportarCSV.setText("Exportar CSV");

        lblTotalOrdenes.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTotalOrdenes.setText("Órdenes: 0");

        lblPrioritarias.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblPrioritarias.setText("Prioritarias activas: 0");

        lblPendientes.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblPendientes.setText("Pendientes: 0");

        lblEnProceso.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblEnProceso.setText("En proceso: 0");

        lblFinalizadas.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblFinalizadas.setText("Finalizadas: 0");

        tblMantenimientos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "N° Orden", "Equipo médico", "Tipo", "Técnico responsable", "Fecha", "Estado", "Prioritario", "Observaciones"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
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
        tblMantenimientos.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblMantenimientos.setRowHeight(25);
        tblMantenimientos.setFillsViewportHeight(true);
        scrMantenimientos.setViewportView(tblMantenimientos);
        if (tblMantenimientos.getColumnModel().getColumnCount() > 0) {
            tblMantenimientos.getColumnModel().getColumn(0).setPreferredWidth(80);
            tblMantenimientos.getColumnModel().getColumn(1).setPreferredWidth(220);
            tblMantenimientos.getColumnModel().getColumn(2).setPreferredWidth(100);
            tblMantenimientos.getColumnModel().getColumn(3).setPreferredWidth(160);
            tblMantenimientos.getColumnModel().getColumn(4).setPreferredWidth(100);
            tblMantenimientos.getColumnModel().getColumn(5).setPreferredWidth(100);
            tblMantenimientos.getColumnModel().getColumn(6).setPreferredWidth(80);
            tblMantenimientos.getColumnModel().getColumn(7).setPreferredWidth(235);
        }

        lblEstado.setText("Complete los datos para registrar una orden de mantenimiento.");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTitulo)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(pnlDatosOrden, 370, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(14, 14, 14)
                        .addComponent(pnlEstadoPrioridad, 380, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnRegistrar)
                        .addGap(8, 8, 8)
                        .addComponent(btnModificar)
                        .addGap(8, 8, 8)
                        .addComponent(btnEliminar)
                        .addGap(8, 8, 8)
                        .addComponent(btnLimpiar)
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnGuardarDatos)
                        .addGap(8, 8, 8)
                        .addComponent(btnCargarDatos)
                        .addGap(8, 8, 8)
                        .addComponent(btnExportarCSV))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblTotalOrdenes)
                        .addGap(24, 24, 24)
                        .addComponent(lblPrioritarias)
                        .addGap(24, 24, 24)
                        .addComponent(lblPendientes)
                        .addGap(24, 24, 24)
                        .addComponent(lblEnProceso)
                        .addGap(24, 24, 24)
                        .addComponent(lblFinalizadas))
                    .addComponent(scrMantenimientos, 820, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblEstado, 500, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(18, 18, 18))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(lblTitulo)
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlDatosOrden, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(pnlEstadoPrioridad, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnRegistrar)
                    .addComponent(btnModificar)
                    .addComponent(btnEliminar)
                    .addComponent(btnLimpiar)
                    .addComponent(btnGuardarDatos)
                    .addComponent(btnCargarDatos)
                    .addComponent(btnExportarCSV))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTotalOrdenes)
                    .addComponent(lblPrioritarias)
                    .addComponent(lblPendientes)
                    .addComponent(lblEnProceso)
                    .addComponent(lblFinalizadas))
                .addGap(8, 8, 8)
                .addComponent(scrMantenimientos, 180, 280, Short.MAX_VALUE)
                .addGap(10, 10, 10)
                .addComponent(lblEstado)
                .addGap(12, 12, 12))
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCargarDatos;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnExportarCSV;
    private javax.swing.JButton btnGuardarDatos;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnModificar;
    private javax.swing.JButton btnRegistrar;
    private javax.swing.JCheckBox chkPrioritario;
    private javax.swing.JComboBox<EquipoMedico> cmbEquipo;
    private javax.swing.JComboBox<String> cmbEstado;
    private javax.swing.JComboBox<String> cmbTipoMantenimiento;
    private javax.swing.JLabel lblEnProceso;
    private javax.swing.JLabel lblEquipo;
    private javax.swing.JLabel lblEstado;
    private javax.swing.JLabel lblEstadoOrden;
    private javax.swing.JLabel lblFecha;
    private javax.swing.JLabel lblFinalizadas;
    private javax.swing.JLabel lblNumeroOrden;
    private javax.swing.JLabel lblObservaciones;
    private javax.swing.JLabel lblPendientes;
    private javax.swing.JLabel lblPrioritarias;
    private javax.swing.JLabel lblTecnico;
    private javax.swing.JLabel lblTipo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblTotalOrdenes;
    private javax.swing.JPanel pnlDatosOrden;
    private javax.swing.JPanel pnlEstadoPrioridad;
    private javax.swing.JScrollPane scrMantenimientos;
    private javax.swing.JScrollPane scrObservaciones;
    private javax.swing.JTable tblMantenimientos;
    private javax.swing.JTextField txtFecha;
    private javax.swing.JTextField txtNumeroOrden;
    private javax.swing.JTextArea txtObservaciones;
    private javax.swing.JTextField txtTecnico;
    // End of variables declaration//GEN-END:variables
}