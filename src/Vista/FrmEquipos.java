package Vista;

import Gestion.GestorSistema;
import Modelo.EquipoImagen;
import Modelo.EquipoMedico;
import Modelo.EquipoMonitoreo;
import java.awt.Dimension;
import java.util.Objects;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;


/** Presenta el inventario y delega las operaciones de equipos al gestor recibido. */
public class FrmEquipos extends javax.swing.JFrame {

    private final GestorSistema gestor;

    // Prepara los controles, carga el inventario del gestor y conecta los eventos.
    public FrmEquipos(GestorSistema gestor) {
        initComponents();
        this.gestor = Objects.requireNonNull(gestor, "El gestor es obligatorio.");

        tblEquipos.getTableHeader().setReorderingAllowed(false);
        tblEquipos.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        setMinimumSize(new Dimension(850, 650));
        setSize(Math.max(getWidth(), 1120), getHeight());
        setLocationRelativeTo(null);

        actualizarCamposEspecificos();
        actualizarTabla();
        actualizarIndicadores();
        configurarEventos();
    }

    // Los botones y los cambios de selección llaman al método que atiende cada acción.
    private void configurarEventos() {
        rdbImagen.addActionListener(evento -> actualizarCamposEspecificos());
        rdbMonitoreo.addActionListener(evento -> actualizarCamposEspecificos());
        btnRegistrar.addActionListener(evento -> registrarEquipo());
        btnModificar.addActionListener(evento -> modificarEquipo());
        btnEliminar.addActionListener(evento -> eliminarEquipo());
        btnLimpiar.addActionListener(evento -> limpiarFormulario());
        btnBuscar.addActionListener(evento -> buscarEquipo());
        txtBuscarSerie.addActionListener(evento -> buscarEquipo());
        btnVerLista.addActionListener(evento -> verLista());
        tblEquipos.getSelectionModel().addListSelectionListener(evento -> {
            if (!evento.getValueIsAdjusting()) {
                cargarEquipoSeleccionado();
            }
        });
    }

    // Las operaciones de registro, modificación y eliminación usan el mismo gestor.
    // Cuando un cambio se aplica, se actualizan la tabla y los indicadores.
    private void registrarEquipo() {
        try {
            EquipoMedico equipo = crearEquipoDesdeFormulario();
            if (!gestor.registrarEquipo(equipo)) {
                mostrarAviso("Ya existe un equipo con esa serie o los datos no son válidos.");
                return;
            }

            actualizarTabla();
            actualizarIndicadores();
            limpiarFormulario();
            lblEstado.setText("Equipo registrado: " + equipo.getNumeroSerie());
        } catch (IllegalArgumentException error) {
            mostrarAviso(error.getMessage());
        }
    }

    private void modificarEquipo() {
        EquipoMedico seleccionado = obtenerEquipoSeleccionado();
        if (seleccionado == null) {
            return;
        }

        String serie = seleccionado.getNumeroSerie();
        try {
            EquipoMedico datosActualizados = crearEquipoDesdeFormulario();
            if (!gestor.modificarEquipo(serie, datosActualizados)) {
                mostrarAviso("No se pudo modificar el equipo. Verifique la serie y la categoría.");
                return;
            }

            actualizarTabla();
            actualizarIndicadores();
            seleccionarFilaPorSerie(serie);
            lblEstado.setText("Equipo modificado: " + serie);
        } catch (IllegalArgumentException error) {
            mostrarAviso(error.getMessage());
        }
    }

    private void eliminarEquipo() {
        EquipoMedico equipo = obtenerEquipoSeleccionado();
        if (equipo == null) {
            return;
        }

        String serie = equipo.getNumeroSerie();
        String[] opciones = {"Eliminar", "Cancelar"};
        int opcion = JOptionPane.showOptionDialog(this,
                "¿Eliminar el equipo " + serie + " (" + equipo.getNombre() + ")?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE, null, opciones, opciones[1]);
        if (opcion != 0) {
            lblEstado.setText("Eliminación cancelada.");
            return;
        }

        if (!gestor.eliminarEquipo(serie)) {
            mostrarAviso("El gestor rechazó la eliminación de " + serie
                    + ". Verifique si el equipo sigue registrado o tiene órdenes asociadas.");
            return;
        }

        actualizarTabla();
        actualizarIndicadores();
        limpiarFormulario();
        lblEstado.setText("Equipo eliminado: " + serie);
    }

    // Restablece los campos y devuelve el formulario al modo de registro.
    private void limpiarFormulario() {
        txtNumeroSerie.setText("");
        txtNombre.setText("");
        txtMarca.setText("");
        txtModelo.setText("");
        txtUbicacion.setText("");
        txtBuscarSerie.setText("");
        txtListaVerificacion.setText("");
        bgTipoEquipo.clearSelection();
        activarModoEdicion(false);
        actualizarCamposEspecificos();
        tblEquipos.clearSelection();
        lblEstado.setText("Formulario limpio. Seleccione una categoría para registrar un equipo.");
        txtNumeroSerie.requestFocusInWindow();
    }

    // La serie vincula lo que se busca con la fila seleccionada y con el objeto del gestor.
    private void buscarEquipo() {
        String consulta = txtBuscarSerie.getText().trim();
        if (consulta.isEmpty()) {
            mostrarAviso("Ingrese el número de serie que desea buscar.");
            return;
        }

        EquipoMedico equipo = gestor.buscarEquipo(consulta);
        if (equipo == null) {
            mostrarAviso("No se encontró un equipo con la serie " + consulta + ".");
            return;
        }

        String serie = equipo.getNumeroSerie();
        if (!seleccionarFilaPorSerie(serie)) {
            actualizarTabla();
            actualizarIndicadores();
            seleccionarFilaPorSerie(serie);
        }
        txtBuscarSerie.setText(consulta);
        lblEstado.setText("Equipo encontrado: " + serie);
    }

    private boolean seleccionarFilaPorSerie(String serie) {
        for (int fila = 0; fila < tblEquipos.getRowCount(); fila++) {
            if (serie.equalsIgnoreCase(tblEquipos.getValueAt(fila, 0).toString())) {
                tblEquipos.setRowSelectionInterval(fila, fila);
                tblEquipos.scrollRectToVisible(tblEquipos.getCellRect(fila, 0, true));
                return true;
            }
        }
        return false;
    }

    private void verLista() {
        EquipoMedico equipo = obtenerEquipoSeleccionado();
        if (equipo != null) {
            mostrarLista(equipo);
            lblEstado.setText("Lista de verificación de " + equipo.getNumeroSerie());
        }
    }

    private void mostrarLista(EquipoMedico equipo) {
        txtListaVerificacion.setText(equipo.obtenerListaVerificacion());
        txtListaVerificacion.setCaretPosition(0);
    }

    private EquipoMedico obtenerEquipoSeleccionado() {
        int fila = tblEquipos.getSelectedRow();
        if (fila < 0) {
            return null;
        }
        String serie = tblEquipos.getValueAt(fila, 0).toString();
        return gestor.buscarEquipo(serie);
    }

    // Al editar, el formulario carga los datos del equipo y bloquea su serie y categoría.
    private void cargarEquipoSeleccionado() {
        EquipoMedico equipo = obtenerEquipoSeleccionado();
        if (equipo == null) {
            if (!txtNumeroSerie.isEditable()) {
                limpiarFormulario();
            }
            return;
        }

        txtNumeroSerie.setText(equipo.getNumeroSerie());
        txtNombre.setText(equipo.getNombre());
        txtMarca.setText(equipo.getMarca());
        txtModelo.setText(equipo.getModelo());
        txtUbicacion.setText(equipo.getUbicacion());

        // Seleccionar por código no ejecuta los eventos de clic de los radios.
        rdbImagen.setSelected(equipo instanceof EquipoImagen);
        rdbMonitoreo.setSelected(equipo instanceof EquipoMonitoreo);
        actualizarCamposEspecificos();
        if (rdbImagen.isSelected()) {
            txtModalidadImagen.setText(((EquipoImagen) equipo).getModalidadImagen());
        } else if (rdbMonitoreo.isSelected()) {
            txtCantidadParametros.setText(String.valueOf(((EquipoMonitoreo) equipo).getCantidadParametros()));
        }

        activarModoEdicion(true);
        mostrarLista(equipo);
        lblEstado.setText("Equipo seleccionado: " + equipo.getNumeroSerie());
    }

    private void activarModoEdicion(boolean editando) {
        txtNumeroSerie.setEditable(!editando);
        rdbImagen.setEnabled(!editando);
        rdbMonitoreo.setEnabled(!editando);
        btnRegistrar.setEnabled(!editando);
        btnModificar.setEnabled(editando);
        btnEliminar.setEnabled(editando);
        btnVerLista.setEnabled(editando);
    }

    private void actualizarCamposEspecificos() {
        txtModalidadImagen.setEnabled(rdbImagen.isSelected());
        txtCantidadParametros.setEnabled(rdbMonitoreo.isSelected());
        if (!rdbImagen.isSelected()) {
            txtModalidadImagen.setText("");
        }
        if (!rdbMonitoreo.isSelected()) {
            txtCantidadParametros.setText("");
        }
    }

    // Convierte lo escrito en una instancia de la categoría elegida para que el modelo la valide.
    private EquipoMedico crearEquipoDesdeFormulario() {
        String nombre = txtNombre.getText();
        String marca = txtMarca.getText();
        String modelo = txtModelo.getText();
        String serie = txtNumeroSerie.getText();
        String ubicacion = txtUbicacion.getText();

        if (rdbImagen.isSelected()) {
            return new EquipoImagen(nombre, marca, modelo, serie, ubicacion, txtModalidadImagen.getText());
        }
        if (rdbMonitoreo.isSelected()) {
            int cantidad;
            try {
                cantidad = Integer.parseInt(txtCantidadParametros.getText().trim());
            } catch (NumberFormatException error) {
                throw new IllegalArgumentException("Ingrese una cantidad de parámetros entera.");
            }
            return new EquipoMonitoreo(nombre, marca, modelo, serie, ubicacion, cantidad);
        }
        throw new IllegalArgumentException("Seleccione una categoría de equipo.");
    }

    // La tabla y los indicadores reflejan el contenido del gestor.
    private void actualizarTabla() {
        DefaultTableModel modelo = (DefaultTableModel) tblEquipos.getModel();
        tblEquipos.clearSelection();
        modelo.setRowCount(0);
        for (EquipoMedico equipo : gestor.obtenerEquipos()) {
            modelo.addRow(new Object[]{
                equipo.getNumeroSerie(), equipo.getNombre(), equipo.getMarca(), equipo.getModelo(),
                equipo.getUbicacion(), equipo.obtenerTipoEquipo(), equipo.obtenerDetalleEspecifico(),
                equipo.calcularCantidadVerificaciones()
            });
        }
    }

    private void actualizarIndicadores() {
        lblTotalEquipos.setText("Equipos: " + gestor.contarEquipos());
        lblTotalImagen.setText("Imagen: " + gestor.contarEquiposImagen());
        lblTotalMonitoreo.setText("Monitoreo: " + gestor.contarEquiposMonitoreo());
        lblTotalVerificaciones.setText("Verificaciones: " + gestor.calcularTotalVerificaciones());
    }

    private void mostrarAviso(String mensaje) {
        lblEstado.setText(mensaje);
        JOptionPane.showMessageDialog(this, mensaje, "Equipos médicos", JOptionPane.WARNING_MESSAGE);
    }


    // Esta sección contiene el diseño y los controles que genera el diseñador visual.
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        bgTipoEquipo = new javax.swing.ButtonGroup();
        lblTitulo = new javax.swing.JLabel();
        pnlDatos = new javax.swing.JPanel();
        lblNumeroSerie = new javax.swing.JLabel();
        txtNumeroSerie = new javax.swing.JTextField();
        lblNombre = new javax.swing.JLabel();
        txtNombre = new javax.swing.JTextField();
        lblMarca = new javax.swing.JLabel();
        txtMarca = new javax.swing.JTextField();
        lblModelo = new javax.swing.JLabel();
        txtModelo = new javax.swing.JTextField();
        lblUbicacion = new javax.swing.JLabel();
        txtUbicacion = new javax.swing.JTextField();
        pnlTipo = new javax.swing.JPanel();
        rdbImagen = new javax.swing.JRadioButton();
        rdbMonitoreo = new javax.swing.JRadioButton();
        lblModalidadImagen = new javax.swing.JLabel();
        txtModalidadImagen = new javax.swing.JTextField();
        lblCantidadParametros = new javax.swing.JLabel();
        txtCantidadParametros = new javax.swing.JTextField();
        btnRegistrar = new javax.swing.JButton();
        btnModificar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        btnVerLista = new javax.swing.JButton();
        lblBuscarSerie = new javax.swing.JLabel();
        txtBuscarSerie = new javax.swing.JTextField();
        btnBuscar = new javax.swing.JButton();
        lblTotalEquipos = new javax.swing.JLabel();
        lblTotalImagen = new javax.swing.JLabel();
        lblTotalMonitoreo = new javax.swing.JLabel();
        lblTotalVerificaciones = new javax.swing.JLabel();
        scrEquipos = new javax.swing.JScrollPane();
        tblEquipos = new javax.swing.JTable();
        lblTituloLista = new javax.swing.JLabel();
        scrListaVerificacion = new javax.swing.JScrollPane();
        txtListaVerificacion = new javax.swing.JTextArea();
        lblEstado = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Control de mantenimiento · Equipos médicos");

        lblTitulo.setText("Gestión de equipos médicos");
        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 23)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(25, 58, 71));

        pnlDatos.setBorder(javax.swing.BorderFactory.createTitledBorder("Datos del equipo"));

        lblNumeroSerie.setText("Número de serie");
        lblNumeroSerie.setLabelFor(txtNumeroSerie);

        lblNombre.setText("Nombre");
        lblNombre.setLabelFor(txtNombre);

        lblMarca.setText("Marca");
        lblMarca.setLabelFor(txtMarca);

        lblModelo.setText("Modelo");
        lblModelo.setLabelFor(txtModelo);

        lblUbicacion.setText("Ubicación");
        lblUbicacion.setLabelFor(txtUbicacion);

        javax.swing.GroupLayout pnlDatosLayout = new javax.swing.GroupLayout(pnlDatos);
        pnlDatos.setLayout(pnlDatosLayout);
        pnlDatosLayout.setHorizontalGroup(
            pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblNumeroSerie)
                    .addComponent(lblNombre)
                    .addComponent(lblMarca)
                    .addComponent(lblModelo)
                    .addComponent(lblUbicacion))
                .addGap(12, 12, 12)
                .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(txtNumeroSerie, 140, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtNombre, 140, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtMarca, 140, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtModelo, 140, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(txtUbicacion, 140, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(12, 12, 12))
        );
        pnlDatosLayout.setVerticalGroup(
            pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlDatosLayout.createSequentialGroup()
                .addGap(5, 5, 5)
                .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNumeroSerie)
                    .addComponent(txtNumeroSerie, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(5, 5, 5)
                .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblNombre)
                    .addComponent(txtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(5, 5, 5)
                .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblMarca)
                    .addComponent(txtMarca, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(5, 5, 5)
                .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblModelo)
                    .addComponent(txtModelo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(5, 5, 5)
                .addGroup(pnlDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblUbicacion)
                    .addComponent(txtUbicacion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(6, 6, 6))
        );

        pnlTipo.setBorder(javax.swing.BorderFactory.createTitledBorder("Categoría y atributo específico"));

        bgTipoEquipo.add(rdbImagen);
        rdbImagen.setText("Imagen");

        bgTipoEquipo.add(rdbMonitoreo);
        rdbMonitoreo.setText("Monitoreo");

        lblModalidadImagen.setText("Modalidad de imagen");
        lblModalidadImagen.setLabelFor(txtModalidadImagen);

        txtModalidadImagen.setEnabled(false);

        lblCantidadParametros.setText("Cantidad de parámetros");
        lblCantidadParametros.setLabelFor(txtCantidadParametros);

        txtCantidadParametros.setEnabled(false);

        javax.swing.GroupLayout pnlTipoLayout = new javax.swing.GroupLayout(pnlTipo);
        pnlTipo.setLayout(pnlTipoLayout);
        pnlTipoLayout.setHorizontalGroup(
            pnlTipoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTipoLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlTipoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlTipoLayout.createSequentialGroup()
                        .addComponent(rdbImagen)
                        .addGap(18, 18, 18)
                        .addComponent(rdbMonitoreo))
                    .addGroup(pnlTipoLayout.createSequentialGroup()
                        .addGroup(pnlTipoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblModalidadImagen)
                            .addComponent(lblCantidadParametros))
                        .addGap(12, 12, 12)
                        .addGroup(pnlTipoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtModalidadImagen, 90, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtCantidadParametros, 90, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addGap(12, 12, 12))
        );
        pnlTipoLayout.setVerticalGroup(
            pnlTipoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTipoLayout.createSequentialGroup()
                .addGap(5, 5, 5)
                .addGroup(pnlTipoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(rdbImagen)
                    .addComponent(rdbMonitoreo))
                .addGap(9, 9, 9)
                .addGroup(pnlTipoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblModalidadImagen)
                    .addComponent(txtModalidadImagen, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(7, 7, 7)
                .addGroup(pnlTipoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblCantidadParametros)
                    .addComponent(txtCantidadParametros, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 57, Short.MAX_VALUE))
        );

        btnRegistrar.setText("Registrar");

        btnModificar.setText("Modificar");
        btnModificar.setEnabled(false);

        btnEliminar.setText("Eliminar");
        btnEliminar.setEnabled(false);

        btnLimpiar.setText("Limpiar");

        btnVerLista.setText("Ver lista");
        btnVerLista.setEnabled(false);

        lblBuscarSerie.setText("Buscar por serie");
        lblBuscarSerie.setLabelFor(txtBuscarSerie);

        btnBuscar.setText("Buscar");

        lblTotalEquipos.setText("Equipos: 0");
        lblTotalEquipos.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N

        lblTotalImagen.setText("Imagen: 0");
        lblTotalImagen.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N

        lblTotalMonitoreo.setText("Monitoreo: 0");
        lblTotalMonitoreo.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N

        lblTotalVerificaciones.setText("Verificaciones: 0");
        lblTotalVerificaciones.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N

        tblEquipos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Número de serie", "Nombre", "Marca", "Modelo", "Ubicación", "Tipo de equipo", "Detalle específico", "Cantidad de verificaciones"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.Integer.class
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
        tblEquipos.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblEquipos.setRowHeight(25);
        tblEquipos.setFillsViewportHeight(true);
        scrEquipos.setViewportView(tblEquipos);
        if (tblEquipos.getColumnModel().getColumnCount() > 0) {
            tblEquipos.getColumnModel().getColumn(0).setPreferredWidth(115);
            tblEquipos.getColumnModel().getColumn(1).setPreferredWidth(160);
            tblEquipos.getColumnModel().getColumn(2).setPreferredWidth(100);
            tblEquipos.getColumnModel().getColumn(3).setPreferredWidth(115);
            tblEquipos.getColumnModel().getColumn(4).setPreferredWidth(115);
            tblEquipos.getColumnModel().getColumn(5).setPreferredWidth(140);
            tblEquipos.getColumnModel().getColumn(6).setPreferredWidth(145);
            tblEquipos.getColumnModel().getColumn(7).setPreferredWidth(164);
        }

        lblTituloLista.setText("Lista de verificación académica");
        lblTituloLista.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N

        txtListaVerificacion.setEditable(false);
        txtListaVerificacion.setLineWrap(true);
        txtListaVerificacion.setWrapStyleWord(true);
        scrListaVerificacion.setViewportView(txtListaVerificacion);

        lblEstado.setText("Seleccione una categoría para registrar un equipo.");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTitulo)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(pnlDatos, 370, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(14, 14, 14)
                        .addComponent(pnlTipo, 355, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnRegistrar)
                        .addGap(8, 8, 8)
                        .addComponent(btnModificar)
                        .addGap(8, 8, 8)
                        .addComponent(btnEliminar)
                        .addGap(8, 8, 8)
                        .addComponent(btnLimpiar)
                        .addGap(8, 8, 8)
                        .addComponent(btnVerLista)
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(lblBuscarSerie)
                        .addGap(8, 8, 8)
                        .addComponent(txtBuscarSerie, 100, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(8, 8, 8)
                        .addComponent(btnBuscar))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblTotalEquipos)
                        .addGap(26, 26, 26)
                        .addComponent(lblTotalImagen)
                        .addGap(26, 26, 26)
                        .addComponent(lblTotalMonitoreo)
                        .addGap(26, 26, 26)
                        .addComponent(lblTotalVerificaciones))
                    .addComponent(scrEquipos, 780, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lblTituloLista)
                    .addComponent(scrListaVerificacion, 780, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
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
                    .addComponent(pnlDatos, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(pnlTipo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnRegistrar)
                    .addComponent(btnModificar)
                    .addComponent(btnEliminar)
                    .addComponent(btnLimpiar)
                    .addComponent(btnVerLista)
                    .addComponent(lblBuscarSerie)
                    .addComponent(txtBuscarSerie, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBuscar))
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTotalEquipos)
                    .addComponent(lblTotalImagen)
                    .addComponent(lblTotalMonitoreo)
                    .addComponent(lblTotalVerificaciones))
                .addGap(7, 7, 7)
                .addComponent(scrEquipos, 140, 221, Short.MAX_VALUE)
                .addGap(12, 12, 12)
                .addComponent(lblTituloLista)
                .addGap(5, 5, 5)
                .addComponent(scrListaVerificacion, 85, 111, 145)
                .addGap(9, 9, 9)
                .addComponent(lblEstado)
                .addGap(12, 12, 12))
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.ButtonGroup bgTipoEquipo;
    private javax.swing.JButton btnBuscar;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnModificar;
    private javax.swing.JButton btnRegistrar;
    private javax.swing.JButton btnVerLista;
    private javax.swing.JLabel lblBuscarSerie;
    private javax.swing.JLabel lblCantidadParametros;
    private javax.swing.JLabel lblEstado;
    private javax.swing.JLabel lblMarca;
    private javax.swing.JLabel lblModalidadImagen;
    private javax.swing.JLabel lblModelo;
    private javax.swing.JLabel lblNombre;
    private javax.swing.JLabel lblNumeroSerie;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblTituloLista;
    private javax.swing.JLabel lblTotalEquipos;
    private javax.swing.JLabel lblTotalImagen;
    private javax.swing.JLabel lblTotalMonitoreo;
    private javax.swing.JLabel lblTotalVerificaciones;
    private javax.swing.JLabel lblUbicacion;
    private javax.swing.JPanel pnlDatos;
    private javax.swing.JPanel pnlTipo;
    private javax.swing.JRadioButton rdbImagen;
    private javax.swing.JRadioButton rdbMonitoreo;
    private javax.swing.JScrollPane scrEquipos;
    private javax.swing.JScrollPane scrListaVerificacion;
    private javax.swing.JTable tblEquipos;
    private javax.swing.JTextField txtBuscarSerie;
    private javax.swing.JTextField txtCantidadParametros;
    private javax.swing.JTextArea txtListaVerificacion;
    private javax.swing.JTextField txtMarca;
    private javax.swing.JTextField txtModalidadImagen;
    private javax.swing.JTextField txtModelo;
    private javax.swing.JTextField txtNombre;
    private javax.swing.JTextField txtNumeroSerie;
    private javax.swing.JTextField txtUbicacion;
    // End of variables declaration//GEN-END:variables
}
