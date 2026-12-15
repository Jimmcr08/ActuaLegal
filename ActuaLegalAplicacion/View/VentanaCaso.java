package View;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import model.Caso;
import model.CasoDAO;
import model.ConsultaProcesosService;
import java.util.Locale;
import java.text.Normalizer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableRowSorter;

/** Coordina el formulario, los filtros y la consulta por radicado de la fila seleccionada. */
public final class VentanaCaso extends JPanel {
    private static final long serialVersionUID = 1L;

    private transient CasoDAO casoDAO;
    private JTable tablaCasos;
    private DefaultTableModel modeloTabla;
    private CardLayout cardLayout;
    private JPanel panelContenidoPrincipal;
    private PanelDashboard panelDashboard;
    private JButton btnRefrescar;
    private boolean cargandoDatos = false;
    private boolean recargaPendiente = false;

    // Campos Formulario
    private JTextField txtClase, txtApoderado, txtDemandante, txtDemandado;
    private JTextField txtCuantia, txtDespacho, txtRadicado, txtEtapa, txtUrlDrive;
    private JComboBox<String> cbClienteRepresentado;
    private JTextArea txtSeguimiento, txtActuaciones;
    private JButton btnGuardar, btnEditar, btnEliminar, btnCancelar, btnBuscarRama;

    private int idCasoSeleccionado = -1;

    // PALETA CORPORATIVA
    private final Color COLOR_NEGRO_MENUS = Color.decode("#031431");
    private final Color COLOR_DORADO_LUJO = Color.WHITE;
    private final Color COLOR_BLANCO_PURO = new Color(255, 255, 255);
    private final Color COLOR_TEXTO_OSCURO = Color.decode("#172D46");
    private final Color COLOR_FONDO_CARD = Color.decode("#F2F6FA");
    private final Color COLOR_ROJO_ACCION = new Color(180, 40, 40);
    private final Color COLOR_HOVER_SIDEBAR = Color.decode("#183253");

    private final transient String token;
    private transient Caso original;

    public VentanaCaso(String token) {
        this.token = token;
        casoDAO = new CasoDAO();
        setLayout(new BorderLayout());

        panelDashboard = new PanelDashboard();

        add(construirSidebarLateral(), BorderLayout.WEST);

        cardLayout = new CardLayout();
        panelContenidoPrincipal = new JPanel(cardLayout);

        panelContenidoPrincipal.add(panelDashboard, "DASHBOARD");
        panelContenidoPrincipal.add(construirVistaTabla(), "TABLA");
        panelContenidoPrincipal.add(construirVistaFormulario(), "FORMULARIO");

        add(panelContenidoPrincipal, BorderLayout.CENTER);

        cardLayout.show(panelContenidoPrincipal, "DASHBOARD");
        actualizarDatos();
    }

    private JPanel construirSidebarLateral() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBackground(COLOR_NEGRO_MENUS);

        JPanel pnlBrand = new JPanel(new GridLayout(2, 1, 0, 5));
        pnlBrand.setOpaque(false);
        pnlBrand.setBorder(new EmptyBorder(30, 20, 30, 20));

        JLabel lblLogo = new JLabel("ACTÚA LEGAL");
        lblLogo.setFont(new Font("Serif", Font.BOLD, 20));
        lblLogo.setForeground(COLOR_DORADO_LUJO);

        JLabel lblSub = new JLabel("AUTOMATIZACIÓN DE CASOS");
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblSub.setForeground(Color.decode("#DFEAF5"));

        pnlBrand.add(lblLogo);
        pnlBrand.add(lblSub);

        JPanel pnlMenu = new JPanel(new GridLayout(6, 1, 0, 8));
        pnlMenu.setOpaque(false);
        pnlMenu.setBorder(new EmptyBorder(10, 15, 10, 15));

        JButton btnNavDash = crearBotonSidebar("📊  Inicio / Dashboard");
        JButton btnNavTabla = crearBotonSidebar("📂  Listado de Casos");
        JButton btnNavNuevo = crearBotonSidebar("➕  Nuevo Registro");

        btnNavDash.addActionListener(e -> {
            cardLayout.show(panelContenidoPrincipal, "DASHBOARD");
            actualizarDatos();
        });
        btnNavTabla.addActionListener(e -> mostrarTabla());
        btnNavNuevo.addActionListener(e -> nuevoCaso());

        pnlMenu.add(btnNavDash);
        pnlMenu.add(btnNavTabla);
        pnlMenu.add(btnNavNuevo);

        sidebar.add(pnlBrand, BorderLayout.NORTH);
        sidebar.add(pnlMenu, BorderLayout.CENTER);

        return sidebar;
    }

    private JButton crearBotonSidebar(String texto) {
        // Creamos un JButton personalizado que dibuja de forma manual su propio fondo
        // negro/hover
        JButton btn = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Dibuja el fondo negro (o el color hover si se pasa el mouse)
                g2.setColor(getBackground());
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.dispose();
                super.paintComponent(g);
            }
        };

        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setForeground(COLOR_BLANCO_PURO);
        btn.setBackground(COLOR_NEGRO_MENUS);
        btn.setHorizontalAlignment(SwingConstants.LEFT);

        // Desactivamos el renderizado de Windows para que no dibuje la caja gris por
        // encima
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);

        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Color.decode("#365779")),
                new EmptyBorder(12, 15, 12, 15)));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Eventos visuales al pasar el cursor
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(COLOR_HOVER_SIDEBAR);
                btn.setForeground(COLOR_DORADO_LUJO);
                btn.repaint();
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(COLOR_NEGRO_MENUS);
                btn.setForeground(COLOR_BLANCO_PURO);
                btn.repaint();
            }
        });

        return btn;
    }

    private JPanel construirVistaTabla() {
        JPanel pnlMain = new JPanel(new BorderLayout(15, 15));
        pnlMain.setBackground(COLOR_FONDO_CARD);
        pnlMain.setBorder(new EmptyBorder(25, 25, 25, 25));

        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setOpaque(false);

        JLabel lblTitulo = new JLabel("Control y Seguimiento de Procesos");
        lblTitulo.setFont(new Font("Serif", Font.BOLD, 22));
        lblTitulo.setForeground(COLOR_TEXTO_OSCURO);

        JButton btnNuevo = crearBotonAccion("+ Registrar Nuevo Caso", COLOR_DORADO_LUJO, COLOR_NEGRO_MENUS);
        btnNuevo.addActionListener(e -> nuevoCaso());

        pnlHeader.add(lblTitulo, BorderLayout.WEST);
        pnlHeader.add(btnNuevo, BorderLayout.EAST);

        String[] columnas = {
                "ID", "No. Radicado", "Parte Defendida", "Demandante", "Demandado",
                "Clase Proceso", "Etapa Procesal", "Cuantía ($)", "Apoderado judicial"
        };

        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaCasos = new JTable(modeloTabla);
        JPanel buscador = crearBuscador();
        pnlHeader.add(buscador, BorderLayout.SOUTH);
        tablaCasos.setRowHeight(32);
        tablaCasos.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tablaCasos.setSelectionBackground(Color.decode("#DCEBFA"));
        tablaCasos.setSelectionForeground(COLOR_TEXTO_OSCURO);

        tablaCasos.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        tablaCasos.getTableHeader().setBackground(COLOR_NEGRO_MENUS);
        tablaCasos.getTableHeader().setForeground(COLOR_DORADO_LUJO);
        javax.swing.table.DefaultTableCellRenderer cabecera = new javax.swing.table.DefaultTableCellRenderer();
        cabecera.setOpaque(true);
        cabecera.setBackground(Color.decode("#031431"));
        cabecera.setForeground(Color.WHITE);
        cabecera.setFont(tablaCasos.getTableHeader().getFont());
        cabecera.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 7, 0, 7));
        tablaCasos.getTableHeader().setDefaultRenderer(cabecera);
        tablaCasos.getTableHeader().setPreferredSize(new Dimension(0, 38));

        tablaCasos.getColumnModel().getColumn(0).setMinWidth(0);
        tablaCasos.getColumnModel().getColumn(0).setMaxWidth(0);
        tablaCasos.getColumnModel().getColumn(0).setWidth(0);

        tablaCasos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        tablaCasos.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
                    int fila = tablaCasos.rowAtPoint(e.getPoint());

                    if (fila >= 0) {
                        tablaCasos.setRowSelectionInterval(fila, fila);
                        consultarFilaSeleccionada();
                    }
                }
            }
        });
        JScrollPane scrollTabla = new JScrollPane(tablaCasos);
        scrollTabla.getViewport().setBackground(COLOR_BLANCO_PURO);
        scrollTabla.setBorder(BorderFactory.createLineBorder(Color.decode("#C6D6E6")));

        JPanel pnlAcciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pnlAcciones.setOpaque(false);

        btnRefrescar = crearBotonAccion("Actualizar Lista 🔁", COLOR_DORADO_LUJO, COLOR_NEGRO_MENUS);
        btnRefrescar.addActionListener(e -> {
            actualizarDatos();
        });

        JButton btnFicha = crearBotonAccion(
                "Consultar", COLOR_NEGRO_MENUS, COLOR_DORADO_LUJO);
        btnFicha.addActionListener(e -> consultarFilaSeleccionada());

        JButton btnCargar = crearBotonAccion("Ver / Editar Caso", COLOR_NEGRO_MENUS, COLOR_DORADO_LUJO);
        btnCargar.addActionListener(e -> {
            int fila = tablaCasos.getSelectedRow();
            if (fila >= 0) {
                int modelRow = tablaCasos.convertRowIndexToModel(fila);
                int id = Integer.parseInt(modeloTabla.getValueAt(modelRow, 0).toString());
                cargarCasoEnFormulario(id);
            } else {
                JOptionPane.showMessageDialog(this, "Seleccione un caso de la lista para ver sus detalles.", "Aviso",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        });

        pnlAcciones.add(btnRefrescar);
        pnlAcciones.add(btnFicha);
        pnlAcciones.add(btnCargar);

        pnlMain.add(pnlHeader, BorderLayout.NORTH);
        pnlMain.add(scrollTabla, BorderLayout.CENTER);
        pnlMain.add(pnlAcciones, BorderLayout.SOUTH);

        return pnlMain;
    }

    private JPanel crearBuscador() {
        TableRowSorter<DefaultTableModel> filtro = new TableRowSorter<>(modeloTabla);
        tablaCasos.setRowSorter(filtro);
        JTextField campo = new JTextField();
        JLabel etiqueta = new JLabel("Buscar por radicado o apoderado judicial");
        etiqueta.setLabelFor(campo);

        JPanel panel = new JPanel(new BorderLayout(8, 4));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(12, 0, 0, 0));
        panel.add(etiqueta, BorderLayout.NORTH);
        panel.add(campo, BorderLayout.CENTER);

        int radicado = modeloTabla.findColumn("No. Radicado");
        int abogado = modeloTabla.findColumn("Apoderado judicial");
        campo.getDocument().addDocumentListener(new DocumentListener() {
            private void actualizarFiltro() {
                String consulta = normalizarBusqueda(campo.getText());
                if (consulta.isEmpty()) {
                    filtro.setRowFilter(null);
                    return;
                }
                filtro.setRowFilter(new RowFilter<DefaultTableModel, Integer>() {
                    @Override
                    public boolean include(Entry<? extends DefaultTableModel, ? extends Integer> fila) {
                        return normalizarBusqueda(fila.getStringValue(radicado)).contains(consulta)
                                || normalizarBusqueda(fila.getStringValue(abogado)).contains(consulta);
                    }
                });
            }

            @Override
            public void insertUpdate(DocumentEvent evento) {
                actualizarFiltro();
            }

            @Override
            public void removeUpdate(DocumentEvent evento) {
                actualizarFiltro();
            }

            @Override
            public void changedUpdate(DocumentEvent evento) {
                actualizarFiltro();
            }
        });
        return panel;
    }

    static String normalizarBusqueda(String texto) {
        if (texto == null) return "";
        if (texto.matches("[0-9 .-]+")) return texto.replaceAll("[^0-9]", "");
        return Normalizer.normalize(texto.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").toLowerCase(Locale.ROOT);
    }

    private JPanel construirVistaFormulario() {
        JPanel pnlMain = new JPanel(new BorderLayout(15, 15));
        pnlMain.setBackground(COLOR_FONDO_CARD);
        pnlMain.setBorder(new EmptyBorder(25, 25, 25, 25));

        JLabel lblTitulo = new JLabel("Ficha de Registro y Gestión del Caso");
        lblTitulo.setFont(new Font("Serif", Font.BOLD, 22));
        lblTitulo.setForeground(COLOR_TEXTO_OSCURO);

        JPanel pnlGrid = new JPanel(new GridLayout(6, 2, 15, 10));
        pnlGrid.setBackground(COLOR_BLANCO_PURO);
        pnlGrid.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.decode("#C6D6E6"), 1),
                new EmptyBorder(15, 20, 15, 20)));

        String[] opcionesCliente = { "DEMANDANTE (Cliente)", "DEMANDADO (Cliente)", "TERCERO / INTERVINIENTE" };
        cbClienteRepresentado = new JComboBox<>(opcionesCliente);
        cbClienteRepresentado.setFont(new Font("SansSerif", Font.BOLD, 12));
        cbClienteRepresentado.setBackground(COLOR_BLANCO_PURO);

        JPanel pnlCbGroup = new JPanel(new BorderLayout(4, 4));
        pnlCbGroup.setOpaque(false);
        JLabel lblCb = new JLabel("Parte que Defiende el Bufete:");
        lblCb.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblCb.setForeground(COLOR_TEXTO_OSCURO);
        pnlCbGroup.add(lblCb, BorderLayout.NORTH);
        pnlCbGroup.add(cbClienteRepresentado, BorderLayout.CENTER);

        txtClase = agregarCampoFormulario(pnlGrid, "Clase de Proceso:");
        pnlGrid.add(pnlCbGroup);

        txtApoderado = agregarCampoFormulario(pnlGrid, "Apoderado Judicial:");
        txtDemandante = agregarCampoFormulario(pnlGrid, "Demandante:");
        txtDemandado = agregarCampoFormulario(pnlGrid, "Demandado:");
        txtCuantia = agregarCampoFormulario(pnlGrid, "Cuantía ($):");
        txtDespacho = agregarCampoFormulario(pnlGrid, "Despacho Judicial:");

        // CAMPO RADICADO + BOTÓN DE BÚSQUEDA EN RAMA JUDICIAL
        JPanel pnlRadicadoGroup = new JPanel(new BorderLayout(4, 4));
        pnlRadicadoGroup.setOpaque(false);
        JLabel lblRad = new JLabel("No. Radicado (23 dígitos):");
        lblRad.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblRad.setForeground(COLOR_TEXTO_OSCURO);

        txtRadicado = new JTextField();
        txtRadicado.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txtRadicado.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.decode("#BCCDDD")),
                new EmptyBorder(2, 8, 2, 8)));

        btnBuscarRama = new JButton("🔍 Consultar");
        btnBuscarRama.setFont(new Font("SansSerif", Font.BOLD, 11));
        btnBuscarRama.setBackground(COLOR_NEGRO_MENUS);
        btnBuscarRama.setForeground(COLOR_DORADO_LUJO);
        btnBuscarRama.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        btnBuscarRama.setContentAreaFilled(true);
        btnBuscarRama.setOpaque(true);
        btnBuscarRama.setFocusPainted(false);
        btnBuscarRama.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnBuscarRama.addActionListener(e -> consultarRamaJudicial());

        JPanel pnlInputAndBtn = new JPanel(new BorderLayout(5, 0));
        pnlInputAndBtn.setOpaque(false);
        pnlInputAndBtn.add(txtRadicado, BorderLayout.CENTER);
        pnlInputAndBtn.add(btnBuscarRama, BorderLayout.EAST);

        pnlRadicadoGroup.add(lblRad, BorderLayout.NORTH);
        pnlRadicadoGroup.add(pnlInputAndBtn, BorderLayout.CENTER);
        pnlGrid.add(pnlRadicadoGroup);

        txtEtapa = agregarCampoFormulario(pnlGrid, "Etapa Procesal:");
        txtUrlDrive = agregarCampoFormulario(pnlGrid, "Enlace Carpeta Google Drive:");

        txtSeguimiento = new JTextArea(2, 10);
        txtActuaciones = new JTextArea(2, 10);

        JPanel pnlAreas = new JPanel(new GridLayout(2, 1, 10, 10));
        pnlAreas.setOpaque(false);
        pnlAreas.add(crearAreaConEtiqueta("Seguimiento y Registro de Actuaciones:", txtSeguimiento));
        pnlAreas.add(crearAreaConEtiqueta("Actuaciones Pendientes por Realizar:", txtActuaciones));

        JPanel pnlBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        pnlBotones.setOpaque(false);

        btnGuardar = crearBotonAccion("Guardar Caso", COLOR_NEGRO_MENUS, COLOR_BLANCO_PURO);
        btnEditar = crearBotonAccion("Actualizar", COLOR_NEGRO_MENUS, Color.WHITE);
        btnEliminar = crearBotonAccion("Eliminar", COLOR_ROJO_ACCION, Color.WHITE);
        btnCancelar = crearBotonAccion("Volver al Listado", Color.LIGHT_GRAY, COLOR_TEXTO_OSCURO);

        pnlBotones.add(btnGuardar);
        pnlBotones.add(btnEditar);
        pnlBotones.add(btnEliminar);
        pnlBotones.add(btnCancelar);

        btnGuardar.addActionListener(e -> guardarCaso());
        btnEditar.addActionListener(e -> editarCaso());
        btnEliminar.addActionListener(e -> eliminarCaso());
        btnCancelar.addActionListener(e -> mostrarTabla());

        JPanel pnlCenter = new JPanel(new BorderLayout(10, 10));
        pnlCenter.setOpaque(false);
        pnlCenter.add(pnlGrid, BorderLayout.NORTH);
        pnlCenter.add(pnlAreas, BorderLayout.CENTER);

        pnlMain.add(lblTitulo, BorderLayout.NORTH);
        pnlMain.add(pnlCenter, BorderLayout.CENTER);
        pnlMain.add(pnlBotones, BorderLayout.SOUTH);

        return pnlMain;
    }

    private JTextField agregarCampoFormulario(JPanel container, String labelText) {
        JPanel pnlGroup = new JPanel(new BorderLayout(4, 4));
        pnlGroup.setOpaque(false);

        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setForeground(COLOR_TEXTO_OSCURO);

        JTextField txt = new JTextField();
        txt.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txt.setPreferredSize(new Dimension(100, 32));
        txt.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.decode("#BCCDDD")),
                new EmptyBorder(2, 8, 2, 8)));

        pnlGroup.add(lbl, BorderLayout.NORTH);
        pnlGroup.add(txt, BorderLayout.CENTER);
        container.add(pnlGroup);

        return txt;
    }

    private JPanel crearAreaConEtiqueta(String labelText, JTextArea area) {
        JPanel pnlGroup = new JPanel(new BorderLayout(4, 4));
        pnlGroup.setOpaque(false);

        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setForeground(COLOR_TEXTO_OSCURO);

        area.setFont(new Font("SansSerif", Font.PLAIN, 13));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(new EmptyBorder(5, 5, 5, 5));

        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createLineBorder(Color.decode("#BCCDDD")));

        pnlGroup.add(lbl, BorderLayout.NORTH);
        pnlGroup.add(scroll, BorderLayout.CENTER);

        return pnlGroup;
    }

    private JButton crearBotonAccion(String texto, Color bg, Color fg) {
        JButton btn = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D lienzo = (Graphics2D) g.create();
                try {
                    lienzo.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);
                    Color fondo = isEnabled() ? getBackground() : Color.decode("#E4EAF0");
                    lienzo.setColor(fondo);
                    lienzo.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                    if (isFocusOwner()) {
                        lienzo.setColor(getForeground());
                        lienzo.drawRoundRect(3, 3, getWidth() - 7, getHeight() - 7, 8, 8);
                    }
                } finally {
                    lienzo.dispose();
                }
                super.paintComponent(g);
            }
        };
        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            protected void paintText(Graphics g, AbstractButton b, Rectangle r, String label) {
                if (b.isEnabled()) {
                    super.paintText(g, b, r, label);
                } else {
                    g.setColor(Color.decode("#4B5C6D"));
                    g.drawString(label, r.x, r.y + g.getFontMetrics().getAscent());
                }
            }
        });
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(140, 36));
        btn.setBorder(BorderFactory.createEmptyBorder());
        return btn;
    }

    public void mostrarTabla() {
        limpiarCampos();
        // Primero cambia de pantalla
        cardLayout.show(panelContenidoPrincipal, "TABLA");
        // Despues solicita la actualizacion en segundo plano
        actualizarDatos();
    }

    public void nuevoCaso() {
        limpiarCampos();
        btnGuardar.setEnabled(true);
        btnEditar.setEnabled(false);
        btnEliminar.setEnabled(false);
        cardLayout.show(panelContenidoPrincipal, "FORMULARIO");
    }

    static boolean radicadoValido(String valor) {
        return valor != null && valor.matches("[0-9 .-]+")
                && valor.replaceAll("[^0-9]", "").length() == 23;
    }

    private boolean validarCamposObligatorios() {
        if (!radicadoValido(txtRadicado.getText())) {
            JOptionPane.showMessageDialog(this, "El radicado debe tener 23 dígitos.");
            return false;
        }
        if (txtClase.getText().trim().isEmpty() || txtApoderado.getText().trim().isEmpty()
                || txtDemandante.getText().trim().isEmpty() || txtDemandado.getText().trim().isEmpty()
                || txtCuantia.getText().trim().isEmpty() || txtDespacho.getText().trim().isEmpty()
                || txtRadicado.getText().trim().isEmpty() || txtEtapa.getText().trim().isEmpty()
                || txtSeguimiento.getText().trim().isEmpty() || txtActuaciones.getText().trim().isEmpty()
                || txtUrlDrive.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Todos los campos son requeridos obligatoriamente para la ficha del caso.",
                    "Información Incompleta", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private void guardarCaso() {
        if (!validarCamposObligatorios())
            return;

        Caso c = obtenerObjetoCaso();
        try {
            new model.ServicioAuth().crearCaso(token, c);
            JOptionPane.showMessageDialog(this, "Caso registrado.");
            mostrarTabla();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Registro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editarCaso() {
        if (idCasoSeleccionado == -1)
            return;
        if (!validarCamposObligatorios())
            return;

        Caso c = obtenerObjetoCaso();
        c.setId(idCasoSeleccionado);
        try {
            boolean cambio = new model.ServicioAuth().editarConHistorial(token, original, c);
            JOptionPane.showMessageDialog(this, cambio ? "Caso actualizado." : "No hay cambios para guardar.");
            mostrarTabla();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Actualización del caso", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarCaso() {
        if (idCasoSeleccionado == -1)
            return;

        int op = JOptionPane.showConfirmDialog(this, "¿Está seguro de eliminar de forma permanente este caso?",
                "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);
        if (op == JOptionPane.YES_OPTION) {
            try {
                new model.ServicioAuth().eliminarCaso(token, original);
                JOptionPane.showMessageDialog(this, "Caso eliminado.");
                mostrarTabla();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Eliminación", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private List<Caso> leerFichas() {
        try {
            return casoDAO.listarCasos();
        } catch (IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Lectura", JOptionPane.ERROR_MESSAGE);
            return List.of();
        }
    }

    public void cargarCasoEnFormulario(int id) {

        List<Caso> lista = leerFichas();
        for (Caso c : lista) {
            if (c.getId() == id) {
                idCasoSeleccionado = id;
                original = c;
                txtClase.setText(c.getClase());
                txtApoderado.setText(c.getApoderadoJudicial());
                txtDemandante.setText(c.getDemandante());
                txtDemandado.setText(c.getDemandado());
                txtCuantia.setText(c.getCuantia());
                txtDespacho.setText(c.getDespachoJudicial());
                txtRadicado.setText(c.getRadicado());
                txtEtapa.setText(c.getEtapaProcesal());
                txtSeguimiento.setText(c.getActuacionesSeguimiento());
                txtActuaciones.setText(c.getActuacionesARealizar());
                txtUrlDrive.setText(c.getUrlDrive());

                if (c.getClienteRepresentado() != null) {
                    cbClienteRepresentado.setSelectedItem(c.getClienteRepresentado());
                }

                btnGuardar.setEnabled(false);
                btnEditar.setEnabled(true);
                btnEliminar.setEnabled(true);

                cardLayout.show(panelContenidoPrincipal, "FORMULARIO");
                break;
            }
        }
    }

    private Caso obtenerObjetoCaso() {
        return new Caso(
                txtClase.getText(), txtApoderado.getText(), txtDemandante.getText(),
                txtDemandado.getText(), txtCuantia.getText().trim(), txtDespacho.getText(),
                txtRadicado.getText().replaceAll("[^0-9]", ""), txtSeguimiento.getText(), txtEtapa.getText(),
                txtActuaciones.getText(), txtUrlDrive.getText().trim(),
                cbClienteRepresentado.getSelectedItem().toString());
    }

    public void actualizarDatos() {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(this::actualizarDatos);
            return;
        }

        // No permite varias consultas simultáneas.
        if (cargandoDatos) {
            recargaPendiente = true;
            return;
        }

        cargandoDatos = true;

        btnRefrescar.setEnabled(false);
        btnRefrescar.setText("Actualizando...");

        new SwingWorker<List<Caso>, Void>() {

            @Override
            protected List<Caso> doInBackground() {
                // La consulta se ejecuta fuera del hilo de la interfaz.
                return casoDAO.listarCasos();
            }

            @Override
            protected void done() {
                try {
                    List<Caso> casos = get();

                    // Cambia las filas solo cuando recibe el resultado.
                    modeloTabla.setRowCount(0);

                    for (Caso c : casos) {
                        modeloTabla.addRow(new Object[] {
                                c.getId(),
                                c.getRadicado(),
                                c.getClienteRepresentado(),
                                c.getDemandante(),
                                c.getDemandado(),
                                c.getClase(),
                                c.getEtapaProcesal(),
                                c.getCuantia(),
                                c.getApoderadoJudicial()
                        });
                    }

                    // Reutiliza la lista para actualizar el dashboard.
                    panelDashboard.actualizarMetricas(casos);

                } catch (Exception ex) {
                    Throwable causa = ex.getCause() == null
                            ? ex
                            : ex.getCause();

                    JOptionPane.showMessageDialog(
                            VentanaCaso.this,
                            "No se pudo actualizar la lista. "
                                    + "Se conservan los datos mostrados.\n"
                                    + causa.getMessage(),
                            "Error de actualización",
                            JOptionPane.ERROR_MESSAGE);

                } finally {
                    cargandoDatos = false;

                    btnRefrescar.setEnabled(true);
                    btnRefrescar.setText("Actualizar Lista");

                    if (recargaPendiente) {
                        recargaPendiente = false;

                        SwingUtilities.invokeLater(
                                VentanaCaso.this::actualizarDatos);
                    }
                }
            }
        }.execute();
    }

    private void limpiarCampos() {
        txtClase.setText("");
        txtApoderado.setText("");
        txtDemandante.setText("");
        txtDemandado.setText("");
        txtCuantia.setText("");
        txtDespacho.setText("");
        txtRadicado.setText("");
        txtEtapa.setText("");
        txtSeguimiento.setText("");
        txtActuaciones.setText("");
        txtUrlDrive.setText("");
        if (cbClienteRepresentado != null && cbClienteRepresentado.getItemCount() > 0) {
            cbClienteRepresentado.setSelectedIndex(0);
        }
        idCasoSeleccionado = -1;
    }

    public void refrescarCorreccionRama(
            ConsultaRamaJudicialDialog dialog) {

        if (!dialog.huboCambiosGuardados()) {
            return;
        }

        actualizarDatos();

        if (idCasoSeleccionado != dialog.getIdCasoActualizado()) {

            return;
        }

        for (Caso caso : leerFichas()) {
            if (caso.getId() != idCasoSeleccionado) {
                continue;
            }

            java.util.Set<String> campos = dialog.getCamposActualizados();

            if (campos.contains("Clase de proceso")) {
                txtClase.setText(caso.getClase());
                original.setClase(caso.getClase());
            }

            if (campos.contains("Despacho")) {
                txtDespacho.setText(caso.getDespachoJudicial());
                original.setDespachoJudicial(caso.getDespachoJudicial());
            }

            if (campos.contains("Demandante(s)")) {
                txtDemandante.setText(caso.getDemandante());
                original.setDemandante(caso.getDemandante());
            }

            if (campos.contains("Demandado(s)")) {
                txtDemandado.setText(caso.getDemandado());
                original.setDemandado(caso.getDemandado());
            }

            break;
        }
    }
        // Abre la consulta del caso seleccionado en el listado.
    private void consultarFilaSeleccionada() {
        int filaVista = tablaCasos.getSelectedRow();

        if (filaVista < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Selecciona un caso del listado."
            );
            return;
        }

        int filaModelo = tablaCasos.convertRowIndexToModel(filaVista);

        // La columna 0 guarda el ID y la columna 1 guarda el radicado.
        Object valor = modeloTabla.getValueAt(filaModelo, 1);
        String radicado = valor == null ? "" : valor.toString();

        abrirConsultaIndividual(radicado);
    }

    // El botón Consultar del formulario usa el radicado escrito.
    private void consultarRamaJudicial() {
        abrirConsultaIndividual(txtRadicado.getText());
    }

    // El listado y el formulario abren la misma ventana de la Rama Judicial.
    private void abrirConsultaIndividual(String radicado) {
        String radicadoLimpio = new ConsultaProcesosService()
                .normalizarRadicacion(radicado);

        if (!radicadoValido(radicado)) {
            JOptionPane.showMessageDialog(
                    this,
                    "El radicado debe tener 23 dígitos.",
                    "Radicado inválido",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Window ventana = SwingUtilities.getWindowAncestor(this);
        JFrame padre = ventana instanceof JFrame ? (JFrame) ventana : null;

        ConsultaRamaJudicialDialog dialogo =
                new ConsultaRamaJudicialDialog(padre, radicadoLimpio, token);

        dialogo.setVisible(true);
        refrescarCorreccionRama(dialogo);
    }
}