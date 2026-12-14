package Vista;

import Gestion.GestorArchivos;
import Gestion.GestorSistema;
import java.awt.Dimension;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import java.util.Objects;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.KeyStroke;
import javax.swing.filechooser.FileNameExtensionFilter;



// ESE FORN ES MAS BASICO Y SENCILLO SOLAMENTE PARA QUE MUESRTE LA INFORMACION ABAJO DE ALGUNOS DATOS PERO EN ESENCIA VIAJAR POR LOS FORMS


public class FrmPrincipal extends javax.swing.JFrame {

    private final GestorSistema gestor;
    private final GestorArchivos gestorArchivos;

    public FrmPrincipal() {
        this(new GestorSistema());
    }

    public FrmPrincipal(GestorSistema gestor) {
        initComponents();
        this.gestor = Objects.requireNonNull(gestor, "El gestor es obligatorio.");
        this.gestorArchivos = new GestorArchivos();

        setMinimumSize(new Dimension(760, 440));
        setLocationRelativeTo(null);

        actualizarIndicadores();
    }

// MODULOS PARA ABRIR, ASI SE MODIFICA AQUI SI ALGO FALLA AL BRIR EL FORM Y SOLO PEGARLO EN LA ACCION DEL BOTON
    private void abrirEquipos() { 
        FrmEquipos frm = new FrmEquipos(gestor);
        frm.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                actualizarIndicadores();
            }
        });
        frm.setVisible(true);
    }

    private void abrirMantenimientos() {
        FrmMantenimientos frm = new FrmMantenimientos(gestor);
        frm.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                actualizarIndicadores();
            }
        });
        frm.setVisible(true);
    }

    private void abrirHistorial() {
        new FrmHistorial(gestor).setVisible(true);
    }

    //ESTE ACTUALIZA LOS DATOS Y LA PROGRESSBAR
    
    public final void actualizarIndicadores() {
        int equipos = gestor.contarEquipos();
        int ordenes = gestor.contarOrdenes();
        int prioritarias = gestor.contarOrdenesPrioritariasActivas();
        int finalizadas = gestor.contarOrdenesFinalizadas();

        lblEquipos.setText("Equipos registrados: " + equipos);
        lblOrdenes.setText("Órdenes totales: " + ordenes);
        lblPrioritarias.setText("Prioritarias activas: " + prioritarias);

        int porcentaje = (ordenes == 0) ? 0 : (finalizadas * 100) / ordenes;
        pgbAvanceMantenimiento.setValue(porcentaje);
        pgbAvanceMantenimiento.setString(porcentaje + "% finalizadas (" + finalizadas + "/" + ordenes + ")");
    }

    private void guardarDatos() {
        try {
            gestorArchivos.guardarSistema(gestor);
            lblEstado.setText("Datos guardados correctamente en la carpeta 'datos'.");
            JOptionPane.showMessageDialog(this, "Datos guardados correctamente.");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error al guardar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportarCSV(boolean sonEquipos) {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Archivos CSV (*.csv)", "csv"));
        chooser.setSelectedFile(new File(sonEquipos ? "equipos_medicos.csv" : "ordenes_mantenimiento.csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File archivo = chooser.getSelectedFile();
            if (!archivo.getName().toLowerCase().endsWith(".csv")) {
                archivo = new File(archivo.getAbsolutePath() + ".csv");
            }
            try {
                if (sonEquipos) {
                    gestorArchivos.exportarEquiposCSV(gestor, archivo);
                } else {
                    gestorArchivos.exportarOrdenesCSV(gestor, archivo);
                }
                lblEstado.setText("Archivo exportado: " + archivo.getName());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error al exportar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitulo = new javax.swing.JLabel();
        pnlAccesos = new javax.swing.JPanel();
        btnEquipos = new javax.swing.JButton();
        btnMantenimientos = new javax.swing.JButton();
        btnHistorial = new javax.swing.JButton();
        pnlIndicadores = new javax.swing.JPanel();
        lblEquipos = new javax.swing.JLabel();
        lblOrdenes = new javax.swing.JLabel();
        lblPrioritarias = new javax.swing.JLabel();
        lblAvanceTitulo = new javax.swing.JLabel();
        btnRefrescar = new javax.swing.JButton();
        pgbAvanceMantenimiento = new javax.swing.JProgressBar();
        lblEstado = new javax.swing.JLabel();
        menuBar = new javax.swing.JMenuBar();
        mnuModulos = new javax.swing.JMenu();
        mniEquipos = new javax.swing.JMenuItem();
        mniMantenimientos = new javax.swing.JMenuItem();
        mniHistorial = new javax.swing.JMenuItem();
        mnuArchivo = new javax.swing.JMenu();
        mniGuardar = new javax.swing.JMenuItem();
        jSeparator1 = new javax.swing.JPopupMenu.Separator();
        mniExportarEquipos = new javax.swing.JMenuItem();
        mniExportarOrdenes = new javax.swing.JMenuItem();
        jSeparator2 = new javax.swing.JPopupMenu.Separator();
        mniSalir = new javax.swing.JMenuItem();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Sistema de Control de Mantenimiento de Equipos Médicos");

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(25, 58, 71));
        lblTitulo.setText("Control de Mantenimiento · Equipos Médicos");

        pnlAccesos.setBorder(javax.swing.BorderFactory.createTitledBorder("Accesos directos"));

        btnEquipos.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnEquipos.setText("Equipos Médicos");
        btnEquipos.addActionListener(this::btnEquiposActionPerformed);

        btnMantenimientos.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnMantenimientos.setText("Ordenes de Mantenimiento");
        btnMantenimientos.addActionListener(this::btnMantenimientosActionPerformed);

        btnHistorial.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnHistorial.setText("Historial por Equipo");
        btnHistorial.addActionListener(this::btnHistorialActionPerformed);

        javax.swing.GroupLayout pnlAccesosLayout = new javax.swing.GroupLayout(pnlAccesos);
        pnlAccesos.setLayout(pnlAccesosLayout);
        pnlAccesosLayout.setHorizontalGroup(
            pnlAccesosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlAccesosLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(btnEquipos, 200, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(14, 14, 14)
                .addComponent(btnMantenimientos, 220, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(14, 14, 14)
                .addComponent(btnHistorial, 200, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(14, 14, 14))
        );
        pnlAccesosLayout.setVerticalGroup(
            pnlAccesosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlAccesosLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(pnlAccesosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnEquipos, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnMantenimientos, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnHistorial, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(14, 14, 14))
        );

        pnlIndicadores.setBorder(javax.swing.BorderFactory.createTitledBorder("Indicadores generales de mantenimiento"));

        lblEquipos.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblEquipos.setText("Equipos registrados: 0");

        lblOrdenes.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblOrdenes.setText("Órdenes totales: 0");

        lblPrioritarias.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblPrioritarias.setText("Prioritarias activas: 0");

        lblAvanceTitulo.setText("Porcentaje de órdenes finalizadas:");

        btnRefrescar.setText("Actualizar indicadores");
        btnRefrescar.addActionListener(this::btnRefrescarActionPerformed);

        pgbAvanceMantenimiento.setStringPainted(true);

        javax.swing.GroupLayout pnlIndicadoresLayout = new javax.swing.GroupLayout(pnlIndicadores);
        pnlIndicadores.setLayout(pnlIndicadoresLayout);
        pnlIndicadoresLayout.setHorizontalGroup(
            pnlIndicadoresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlIndicadoresLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(pnlIndicadoresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlIndicadoresLayout.createSequentialGroup()
                        .addComponent(lblEquipos)
                        .addGap(32, 32, 32)
                        .addComponent(lblOrdenes)
                        .addGap(32, 32, 32)
                        .addComponent(lblPrioritarias)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(pnlIndicadoresLayout.createSequentialGroup()
                        .addComponent(lblAvanceTitulo)
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnRefrescar))
                    .addComponent(pgbAvanceMantenimiento, 400, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(14, 14, 14))
        );
        pnlIndicadoresLayout.setVerticalGroup(
            pnlIndicadoresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlIndicadoresLayout.createSequentialGroup()
                .addGap(10, 10, 10)
                .addGroup(pnlIndicadoresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblEquipos)
                    .addComponent(lblOrdenes)
                    .addComponent(lblPrioritarias))
                .addGap(14, 14, 14)
                .addGroup(pnlIndicadoresLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblAvanceTitulo)
                    .addComponent(btnRefrescar))
                .addGap(8, 8, 8)
                .addComponent(pgbAvanceMantenimiento, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14))
        );

        lblEstado.setText("Sistema listo. Seleccione un módulo para comenzar.");

        mnuModulos.setText("Módulos");

        mniEquipos.setText("Gestión de equipos médicos");
        mnuModulos.add(mniEquipos);

        mniMantenimientos.setText("Órdenes de mantenimiento");
        mnuModulos.add(mniMantenimientos);

        mniHistorial.setText("Historial por equipo");
        mnuModulos.add(mniHistorial);

        menuBar.add(mnuModulos);

        mnuArchivo.setText("Archivo");

        mniGuardar.setText("Guardar datos");
        mnuArchivo.add(mniGuardar);
        mnuArchivo.add(jSeparator1);

        mniExportarEquipos.setText("Exportar equipos a CSV");
        mnuArchivo.add(mniExportarEquipos);

        mniExportarOrdenes.setText("Exportar órdenes a CSV");
        mnuArchivo.add(mniExportarOrdenes);
        mnuArchivo.add(jSeparator2);

        mniSalir.setText("Salir");
        mnuArchivo.add(mniSalir);

        menuBar.add(mnuArchivo);

        setJMenuBar(menuBar);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTitulo)
                    .addComponent(pnlAccesos, 720, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlIndicadores, 720, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblEstado, 500, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(20, 20, 20))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(lblTitulo)
                .addGap(16, 16, 16)
                .addComponent(pnlAccesos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addComponent(pnlIndicadores, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addComponent(lblEstado)
                .addGap(14, 14, 14))
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnMantenimientosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMantenimientosActionPerformed
       abrirMantenimientos();
    }//GEN-LAST:event_btnMantenimientosActionPerformed

    private void btnEquiposActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEquiposActionPerformed
       abrirEquipos();
    }//GEN-LAST:event_btnEquiposActionPerformed

    private void btnHistorialActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHistorialActionPerformed
        abrirHistorial();
    }//GEN-LAST:event_btnHistorialActionPerformed

    private void btnRefrescarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefrescarActionPerformed
        // TODO add your handling code here:
        actualizarIndicadores();
        
    }//GEN-LAST:event_btnRefrescarActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnEquipos;
    private javax.swing.JButton btnHistorial;
    private javax.swing.JButton btnMantenimientos;
    private javax.swing.JButton btnRefrescar;
    private javax.swing.JPopupMenu.Separator jSeparator1;
    private javax.swing.JPopupMenu.Separator jSeparator2;
    private javax.swing.JLabel lblAvanceTitulo;
    private javax.swing.JLabel lblEquipos;
    private javax.swing.JLabel lblEstado;
    private javax.swing.JLabel lblOrdenes;
    private javax.swing.JLabel lblPrioritarias;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JMenuBar menuBar;
    private javax.swing.JMenuItem mniEquipos;
    private javax.swing.JMenuItem mniExportarEquipos;
    private javax.swing.JMenuItem mniExportarOrdenes;
    private javax.swing.JMenuItem mniGuardar;
    private javax.swing.JMenuItem mniHistorial;
    private javax.swing.JMenuItem mniMantenimientos;
    private javax.swing.JMenuItem mniSalir;
    private javax.swing.JMenu mnuArchivo;
    private javax.swing.JMenu mnuModulos;
    private javax.swing.JProgressBar pgbAvanceMantenimiento;
    private javax.swing.JPanel pnlAccesos;
    private javax.swing.JPanel pnlIndicadores;
    // End of variables declaration//GEN-END:variables
}