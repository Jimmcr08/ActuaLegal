package View;

import model.ServicioAuth;

import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.Arrays;
import java.util.Map;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Obtiene la sesión y el perfil en segundo plano antes de abrir el listado. */
public final class LoginDialog extends JDialog {
    private static final long serialVersionUID = 1L;

        private static final Color NEGRO = Color.decode("#031431");
        private static final Color DORADO = Color.WHITE;
        private static final Color FONDO = Color.decode("#FFFFFF");
        private static final Color TEXTO = Color.decode("#172D46");
        private static final Color GRIS = Color.decode("#50657A");
        private static final Color BORDE = Color.decode("#BCCDDD");
        private static final Color ERROR = new Color(170, 45, 45);

        private final JTextField campoCorreo = new JTextField(25);
        private final JPasswordField campoClave = new JPasswordField(25);
        private final JButton botonEntrar = new JButton("Iniciar sesión");
        private final JButton botonCrear = new JButton("Crear cuenta");
        private final JCheckBox mostrarClave = new JCheckBox("Mostrar contraseña");
        private final JLabel estado = new JLabel(" ");

        private transient String token;
        private String nombreUsuario;
        private String rolUsuario;

        public LoginDialog(Frame propietario) {
                super(propietario, "ActuaLegal · Acceso", true);
                setDefaultCloseOperation(DISPOSE_ON_CLOSE);

                JPanel principal = new JPanel(new BorderLayout());
                principal.add(crearPanelMarca(), BorderLayout.WEST);
                principal.add(crearFormulario(), BorderLayout.CENTER);
                setContentPane(principal);

                botonEntrar.addActionListener(e -> iniciarSesion());

                botonCrear.addActionListener(e -> {
                        RegistroDialog registro = new RegistroDialog(this);
                        registro.setVisible(true);
                });

                char caracterOriginal = campoClave.getEchoChar();
                mostrarClave.addActionListener(e -> campoClave.setEchoChar(
                                mostrarClave.isSelected() ? (char) 0 : caracterOriginal));

                getRootPane().setDefaultButton(botonEntrar);
                pack();
                setResizable(false);
                setLocationRelativeTo(propietario);
                SwingUtilities.invokeLater(() -> campoCorreo.requestFocusInWindow());
        }

        private JPanel crearPanelMarca() {
                JPanel panel = new JPanel(new BorderLayout());
                panel.setBackground(NEGRO);
                panel.setPreferredSize(new Dimension(270, 500));
                panel.setBorder(new EmptyBorder(38, 30, 30, 30));

                JLabel marca = new JLabel("ACTUA LEGAL");
                marca.setFont(new Font("SansSerif", Font.BOLD, 23));
                marca.setForeground(Color.WHITE);
                panel.add(marca, BorderLayout.NORTH);

                JPanel centro = new JPanel();
                centro.setOpaque(false);
                centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));

                JLabel titulo = new JLabel("<html>Gestión de<br>procesos judiciales</html>");
                titulo.setFont(new Font("SansSerif", Font.BOLD, 25));
                titulo.setForeground(Color.WHITE);
                titulo.setAlignmentX(Component.LEFT_ALIGNMENT);

                JPanel linea = new JPanel();
                linea.setBackground(DORADO);
                linea.setPreferredSize(new Dimension(45, 3));
                linea.setMaximumSize(new Dimension(45, 3));
                linea.setAlignmentX(Component.LEFT_ALIGNMENT);

                JLabel descripcion = new JLabel(
                                "<html>Consulta y seguimiento de<br>los casos de tu equipo.</html>");
                descripcion.setFont(new Font("SansSerif", Font.PLAIN, 13));
                descripcion.setForeground(Color.decode("#DFEAF5"));
                descripcion.setAlignmentX(Component.LEFT_ALIGNMENT);

                centro.add(Box.createVerticalGlue());
                centro.add(titulo);
                centro.add(Box.createVerticalStrut(22));
                centro.add(linea);
                centro.add(Box.createVerticalStrut(20));
                centro.add(descripcion);
                centro.add(Box.createVerticalGlue());
                panel.add(centro, BorderLayout.CENTER);

                JLabel pie = new JLabel("Sistema de gestión procesal");
                pie.setFont(new Font("SansSerif", Font.PLAIN, 11));
                pie.setForeground(Color.decode("#CBDDEF"));
                panel.add(pie, BorderLayout.SOUTH);

                return panel;
        }

        private JPanel crearFormulario() {
                JPanel exterior = new JPanel(new GridBagLayout());
                exterior.setBackground(FONDO);
                exterior.setBorder(new EmptyBorder(30, 40, 30, 40));

                JPanel formulario = new JPanel();
                formulario.setOpaque(false);
                formulario.setLayout(new BoxLayout(formulario, BoxLayout.Y_AXIS));

                JLabel titulo = new JLabel("Bienvenido");
                titulo.setFont(new Font("SansSerif", Font.BOLD, 29));
                titulo.setForeground(TEXTO);
                titulo.setAlignmentX(Component.LEFT_ALIGNMENT);

                JLabel subtitulo = new JLabel("Ingresa con tu cuenta de ActuaLegal.");
                subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 13));
                subtitulo.setForeground(GRIS);
                subtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

                formulario.add(titulo);
                formulario.add(Box.createVerticalStrut(7));
                formulario.add(subtitulo);
                formulario.add(Box.createVerticalStrut(28));

                agregarCampo(formulario, "Correo electrónico", campoCorreo);
                formulario.add(Box.createVerticalStrut(16));
                agregarCampo(formulario, "Contraseña", campoClave);

                mostrarClave.setOpaque(false);
                mostrarClave.setForeground(GRIS);
                mostrarClave.setFont(new Font("SansSerif", Font.PLAIN, 12));
                mostrarClave.setFocusPainted(false);
                mostrarClave.setAlignmentX(Component.LEFT_ALIGNMENT);
                mostrarClave.setBorder(new EmptyBorder(0, 0, 0, 0));

                formulario.add(Box.createVerticalStrut(12));
                formulario.add(mostrarClave);
                formulario.add(Box.createVerticalStrut(12));

                estado.setFont(new Font("SansSerif", Font.PLAIN, 12));
                estado.setForeground(GRIS);
                estado.setAlignmentX(Component.LEFT_ALIGNMENT);
                estado.setPreferredSize(new Dimension(330, 22));
                estado.setMaximumSize(new Dimension(330, 22));

                formulario.add(estado);
                formulario.add(Box.createVerticalStrut(8));

                configurarBoton(botonEntrar, NEGRO, Color.WHITE);
                configurarBoton(botonCrear, Color.WHITE, TEXTO);

                formulario.add(botonEntrar);
                formulario.add(Box.createVerticalStrut(10));
                formulario.add(botonCrear);

                exterior.add(formulario);
                return exterior;
        }

        private void agregarCampo(JPanel formulario, String texto, JTextField campo) {
                JLabel etiqueta = new JLabel(texto);
                etiqueta.setLabelFor(campo);
                etiqueta.setFont(new Font("SansSerif", Font.BOLD, 12));
                etiqueta.setForeground(TEXTO);
                etiqueta.setAlignmentX(Component.LEFT_ALIGNMENT);

                campo.setFont(new Font("SansSerif", Font.PLAIN, 14));
                campo.setForeground(TEXTO);
                campo.setBackground(Color.WHITE);
                campo.setCaretColor(TEXTO);
                campo.setPreferredSize(new Dimension(330, 43));
                campo.setMaximumSize(new Dimension(330, 43));
                campo.setAlignmentX(Component.LEFT_ALIGNMENT);

                aplicarBorde(campo, BORDE);

                campo.addFocusListener(new FocusAdapter() {
                        @Override
                        public void focusGained(FocusEvent e) {
                                aplicarBorde(campo, NEGRO);
                        }

                        @Override
                        public void focusLost(FocusEvent e) {
                                aplicarBorde(campo, BORDE);
                        }
                });

                formulario.add(etiqueta);
                formulario.add(Box.createVerticalStrut(7));
                formulario.add(campo);
        }

        private void aplicarBorde(JTextField campo, Color color) {
                campo.setBorder(BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(color),
                                new EmptyBorder(9, 12, 9, 12)));
        }

        private void configurarBoton(JButton boton, Color fondo, Color texto) {
                boton.setFont(new Font("SansSerif", Font.BOLD, 13));
                boton.setBackground(fondo);
                boton.setForeground(texto);
                boton.setOpaque(true);
                boton.setUI(new javax.swing.plaf.basic.BasicButtonUI());
                boton.setContentAreaFilled(true);
                boton.setFocusPainted(false);
                boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

                Color colorBorde = fondo.equals(Color.WHITE) ? BORDE : fondo;

                boton.setBorder(BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(colorBorde),
                                new EmptyBorder(12, 16, 12, 16)));

                boton.setAlignmentX(Component.LEFT_ALIGNMENT);
                boton.setPreferredSize(new Dimension(330, 44));
                boton.setMaximumSize(new Dimension(330, 44));
        }

        private void iniciarSesion() {
                String correo = campoCorreo.getText().trim();
                char[] clave = campoClave.getPassword();

                if (correo.isEmpty() || clave.length == 0) {
                        Arrays.fill(clave, '\0');
                        estado.setForeground(ERROR);
                        estado.setText("Escribe tu correo y contraseña.");
                        return;
                }

                habilitarCampos(false);
                estado.setForeground(GRIS);
                estado.setText("Comprobando los datos...");
                botonEntrar.setText("Ingresando...");
                setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);

                new SwingWorker<String, Void>() {

                        @Override
                        protected String doInBackground() throws Exception {
                                try {
                                        ServicioAuth servicio = new ServicioAuth();

                                        // 1. Comprueba el correo y la contraseña.
                                        String tokenAcceso = servicio.iniciarSesion(correo, clave);

                                        // 2. Crea el perfil si es el primer ingreso.
                                        servicio.asegurarPerfil(tokenAcceso);

                                        // 3. Lee el nombre y el rol guardados en perfiles.
                                        Map<?, ?> perfil = servicio.leerMiPerfil(tokenAcceso);

                                        Object nombre = perfil.get("nombre");
                                        if (nombre == null || nombre.toString().isBlank()) {
                                                nombreUsuario = correo;
                                        } else {
                                                nombreUsuario = nombre.toString().trim();
                                        }

                                        Object rolRecibido = perfil.get("rol");


                                        rolUsuario = rolRecibido == null ? "" : rolRecibido.toString().trim();
                                        return tokenAcceso;

                                } finally {
                                        Arrays.fill(clave, '\0');
                                }
                        }

                        @Override
                        protected void done() {
                                campoClave.setText("");

                                try {
                                        token = get();
                                        dispose();

                                } catch (Exception ex) {
                                        Throwable causa = ex.getCause() == null ? ex : ex.getCause();

                                        estado.setForeground(ERROR);
                                        estado.setText("No se pudo iniciar sesión.");

                                        JOptionPane.showMessageDialog(
                                                        LoginDialog.this,
                                                        causa.getMessage(),
                                                        "Error de acceso",
                                                        JOptionPane.ERROR_MESSAGE);

                                } finally {
                                        habilitarCampos(true);
                                        botonEntrar.setText("Iniciar sesión");
                                        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
                                }
                        }
                }.execute();
        }

        private void habilitarCampos(boolean habilitar) {
                botonEntrar.setEnabled(habilitar);
                botonCrear.setEnabled(habilitar);
                campoCorreo.setEnabled(habilitar);
                campoClave.setEnabled(habilitar);
                mostrarClave.setEnabled(habilitar);
        }

        public String getToken() {
                return token;
        }

        public String getNombreUsuario() {
                return nombreUsuario;
        }

        public boolean esAdministrador() {
                return rolUsuario != null && "administrador".equalsIgnoreCase(rolUsuario.strip());
        }
}