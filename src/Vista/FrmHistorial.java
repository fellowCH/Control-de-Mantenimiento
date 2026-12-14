package Vista;

import Gestion.GestorSistema;
import Modelo.EquipoMedico;
import Modelo.OrdenMantenimiento;
import java.awt.Dimension;
import java.util.List;
import java.util.Objects;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/** Muestra el historial de órdenes de mantenimiento filtradas por equipo médico. */
public class FrmHistorial extends javax.swing.JFrame {

    private final GestorSistema gestor;

    public FrmHistorial() {
        this(new GestorSistema());
    }

    public FrmHistorial(GestorSistema gestor) {
        initComponents();
        this.gestor = Objects.requireNonNull(gestor, "El gestor es obligatorio.");

        tblHistorial.getTableHeader().setReorderingAllowed(false);
        tblHistorial.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        setMinimumSize(new Dimension(850, 520));
        setSize(Math.max(getWidth(), 1020), getHeight());
        setLocationRelativeTo(null);

        cargarEquipos();
        configurarEventos();
        consultarHistorial();
    }

    private void configurarEventos() {
        cmbEquipo.addActionListener(e -> consultarHistorial());
        btnActualizar.addActionListener(e -> {
            cargarEquipos();
            consultarHistorial();
        });
    }

    public final void cargarEquipos() {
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

    private void consultarHistorial() {
        DefaultTableModel modelo = (DefaultTableModel) tblHistorial.getModel();
        modelo.setRowCount(0);

        EquipoMedico equipo = (EquipoMedico) cmbEquipo.getSelectedItem();
        if (equipo == null) {
            lblDetalleEquipo.setText("Equipo: Ninguno seleccionado");
            lblTotalRegistros.setText("Órdenes encontradas: 0");
            lblEstado.setText("No hay equipos médicos registrados en el sistema.");
            return;
        }

        lblDetalleEquipo.setText("Ubicación: " + equipo.getUbicacion()
                + " | Categoría: " + equipo.obtenerTipoEquipo()
                + " (" + equipo.obtenerDetalleEspecifico() + ")");

        List<OrdenMantenimiento> historial = gestor.obtenerOrdenesPorEquipo(equipo.getNumeroSerie());
        for (OrdenMantenimiento orden : historial) {
            modelo.addRow(new Object[]{
                orden.getNumeroOrden(),
                orden.getFecha(),
                orden.getTipoMantenimiento(),
                orden.getTecnicoResponsable(),
                orden.getEstado(),
                orden.isPrioritario() ? "Sí" : "No",
                orden.getObservaciones()
            });
        }

        lblTotalRegistros.setText("Órdenes encontradas: " + historial.size());
        lblEstado.setText("Mostrando historial del equipo " + equipo.getNumeroSerie() + ".");
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitulo = new javax.swing.JLabel();
        pnlFiltro = new javax.swing.JPanel();
        lblSeleccionarEquipo = new javax.swing.JLabel();
        cmbEquipo = new javax.swing.JComboBox<>();
        btnActualizar = new javax.swing.JButton();
        lblDetalleEquipo = new javax.swing.JLabel();
        lblTotalRegistros = new javax.swing.JLabel();
        scrHistorial = new javax.swing.JScrollPane();
        tblHistorial = new javax.swing.JTable();
        lblEstado = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Control de mantenimiento · Historial por equipo");

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 23)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(25, 58, 71));
        lblTitulo.setText("Historial de mantenimiento por equipo");

        pnlFiltro.setBorder(javax.swing.BorderFactory.createTitledBorder("Selección de equipo médico"));

        lblSeleccionarEquipo.setText("Equipo médico");

        btnActualizar.setText("Actualizar");

        lblDetalleEquipo.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        lblDetalleEquipo.setText("Ubicación: - | Categoría: -");

        javax.swing.GroupLayout pnlFiltroLayout = new javax.swing.GroupLayout(pnlFiltro);
        pnlFiltro.setLayout(pnlFiltroLayout);
        pnlFiltroLayout.setHorizontalGroup(
            pnlFiltroLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFiltroLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlFiltroLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlFiltroLayout.createSequentialGroup()
                        .addComponent(lblSeleccionarEquipo)
                        .addGap(12, 12, 12)
                        .addComponent(cmbEquipo, 250, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(12, 12, 12)
                        .addComponent(btnActualizar))
                    .addComponent(lblDetalleEquipo, 400, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(12, 12, 12))
        );
        pnlFiltroLayout.setVerticalGroup(
            pnlFiltroLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFiltroLayout.createSequentialGroup()
                .addGap(8, 8, 8)
                .addGroup(pnlFiltroLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblSeleccionarEquipo)
                    .addComponent(cmbEquipo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnActualizar))
                .addGap(8, 8, 8)
                .addComponent(lblDetalleEquipo)
                .addGap(8, 8, 8))
        );

        lblTotalRegistros.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTotalRegistros.setText("Órdenes encontradas: 0");

        tblHistorial.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Número de orden", "Fecha", "Tipo de mantenimiento", "Técnico responsable", "Estado", "Prioridad", "Observaciones"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Integer.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblHistorial.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblHistorial.setRowHeight(25);
        tblHistorial.setFillsViewportHeight(true);
        scrHistorial.setViewportView(tblHistorial);
        if (tblHistorial.getColumnModel().getColumnCount() > 0) {
            tblHistorial.getColumnModel().getColumn(0).setPreferredWidth(115);
            tblHistorial.getColumnModel().getColumn(1).setPreferredWidth(100);
            tblHistorial.getColumnModel().getColumn(2).setPreferredWidth(155);
            tblHistorial.getColumnModel().getColumn(3).setPreferredWidth(165);
            tblHistorial.getColumnModel().getColumn(4).setPreferredWidth(100);
            tblHistorial.getColumnModel().getColumn(5).setPreferredWidth(85);
            tblHistorial.getColumnModel().getColumn(6).setPreferredWidth(250);
        }

        lblEstado.setText("Seleccione un equipo médico para visualizar su historial.");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTitulo)
                    .addComponent(pnlFiltro, 780, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblTotalRegistros)
                    .addComponent(scrHistorial, 780, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblEstado, 500, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(18, 18, 18))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(lblTitulo)
                .addGap(12, 12, 12)
                .addComponent(pnlFiltro, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addComponent(lblTotalRegistros)
                .addGap(8, 8, 8)
                .addComponent(scrHistorial, 180, 280, Short.MAX_VALUE)
                .addGap(10, 10, 10)
                .addComponent(lblEstado)
                .addGap(12, 12, 12))
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnActualizar;
    private javax.swing.JComboBox<EquipoMedico> cmbEquipo;
    private javax.swing.JLabel lblDetalleEquipo;
    private javax.swing.JLabel lblEstado;
    private javax.swing.JLabel lblSeleccionarEquipo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblTotalRegistros;
    private javax.swing.JPanel pnlFiltro;
    private javax.swing.JScrollPane scrHistorial;
    private javax.swing.JTable tblHistorial;
    // End of variables declaration//GEN-END:variables
}