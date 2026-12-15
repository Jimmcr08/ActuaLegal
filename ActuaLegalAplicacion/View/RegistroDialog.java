package View;

import model.ServicioAuth;

import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.Arrays;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Valida los datos del registro y solicita el alta en Supabase Auth. */
public final class RegistroDialog extends JDialog {
    private static final long serialVersionUID = 1L;

    private static final Color NEGRO = Color.decode("#031431");
    private static final Color DORADO = Color.WHITE;
    private static final Color FONDO = Color.decode("#FFFFFF");
    private static final Color TEXTO = Color.decode("#172D46");
    private static final Color GRIS = Color.decode("#50657A");
    private static final Color BORDE = Color.decode("#BCCDDD");
    private static final Color ERROR = new Color(170, 45, 45);

    private final JTextField campoNombre = new JTextField(25);
    private final JTextField campoCorreo = new JTextField(25);

    private final JPasswordField campoClave =
            new JPasswordField(25);

    private final JPasswordField campoConfirmacion =
            new JPasswordField(25);

    private final JCheckBox mostrarClaves =
            new JCheckBox("Mostrar contraseñas");

    private final JButton botonRegistrar =
            new JButton("Crear mi cuenta");

    private final JButton botonVolver =
            new JButton("Volver al inicio de sesión");

    private final JLabel estado = new JLabel(" ");

    public RegistroDialog(JDialog propietario) {
        super(
                propietario,
                "ActuaLegal · Crear cuenta",
                true
        );

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel principal = new JPanel(new BorderLayout());

        principal.add(
                crearPanelMarca(),
                BorderLayout.WEST
        );

        principal.add(
                crearFormulario(),
                BorderLayout.CENTER
        );

        setContentPane(principal);

        botonRegistrar.addActionListener(e -> registrar());
        botonVolver.addActionListener(e -> dispose());

        char caracterClave = campoClave.getEchoChar();
        char caracterConfirmacion =
                campoConfirmacion.getEchoChar();

        mostrarClaves.addActionListener(e -> {
            boolean mostrar = mostrarClaves.isSelected();

            campoClave.setEchoChar(
                    mostrar ? (char) 0 : caracterClave
            );

            campoConfirmacion.setEchoChar(
                    mostrar ? (char) 0 : caracterConfirmacion
            );
        });

        getRootPane().setDefaultButton(botonRegistrar);

        pack();
        setResizable(false);
        setLocationRelativeTo(propietario);

        SwingUtilities.invokeLater(
                () -> campoNombre.requestFocusInWindow()
        );
    }

    private JPanel crearPanelMarca() {
        JPanel panel = new JPanel(new BorderLayout());

        panel.setBackground(NEGRO);
        panel.setPreferredSize(new Dimension(270, 650));
        panel.setBorder(new EmptyBorder(38, 30, 30, 30));

        JLabel marca = new JLabel("ACTUA LEGAL");

        marca.setFont(
                new Font("SansSerif", Font.BOLD, 23)
        );

        marca.setForeground(Color.WHITE);

        panel.add(marca, BorderLayout.NORTH);

        JPanel centro = new JPanel();
        centro.setOpaque(false);

        centro.setLayout(
                new BoxLayout(centro, BoxLayout.Y_AXIS)
        );

        JLabel titulo = new JLabel(
                "<html>Tu cuenta<br>de trabajo</html>"
        );

        titulo.setFont(
                new Font("SansSerif", Font.BOLD, 27)
        );

        titulo.setForeground(Color.WHITE);
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel linea = new JPanel();
        linea.setBackground(DORADO);
        linea.setPreferredSize(new Dimension(45, 3));
        linea.setMaximumSize(new Dimension(45, 3));
        linea.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel descripcion = new JLabel(
                "<html>Registra tus datos para<br>"
                + "acceder a la aplicación.</html>"
        );

        descripcion.setFont(
                new Font("SansSerif", Font.PLAIN, 13)
        );

        descripcion.setForeground(
                Color.decode("#DFEAF5")
        );

        descripcion.setAlignmentX(Component.LEFT_ALIGNMENT);

        centro.add(Box.createVerticalGlue());
        centro.add(titulo);
        centro.add(Box.createVerticalStrut(22));
        centro.add(linea);
        centro.add(Box.createVerticalStrut(20));
        centro.add(descripcion);
        centro.add(Box.createVerticalGlue());

        panel.add(centro, BorderLayout.CENTER);

        JLabel pie = new JLabel(
                "Sistema de gestión procesal"
        );

        pie.setFont(
                new Font("SansSerif", Font.PLAIN, 11)
        );

        pie.setForeground(Color.decode("#CBDDEF"));

        panel.add(pie, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel crearFormulario() {
        JPanel exterior = new JPanel(new GridBagLayout());

        exterior.setBackground(FONDO);
        exterior.setBorder(new EmptyBorder(28, 40, 28, 40));

        JPanel formulario = new JPanel();
        formulario.setOpaque(false);

        formulario.setLayout(
                new BoxLayout(formulario, BoxLayout.Y_AXIS)
        );

        JLabel titulo = new JLabel("Crear cuenta");

        titulo.setFont(
                new Font("SansSerif", Font.BOLD, 29)
        );

        titulo.setForeground(TEXTO);
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitulo = new JLabel(
                "Completa tus datos para registrarte."
        );

        subtitulo.setFont(
                new Font("SansSerif", Font.PLAIN, 13)
        );

        subtitulo.setForeground(GRIS);
        subtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        formulario.add(titulo);
        formulario.add(Box.createVerticalStrut(7));
        formulario.add(subtitulo);
        formulario.add(Box.createVerticalStrut(23));

        agregarCampo(
                formulario,
                "Nombre completo",
                campoNombre
        );

        formulario.add(Box.createVerticalStrut(14));

        agregarCampo(
                formulario,
                "Correo electrónico",
                campoCorreo
        );

        formulario.add(Box.createVerticalStrut(14));

        agregarCampo(
                formulario,
                "Contraseña",
                campoClave
        );

        JLabel ayuda = new JLabel(
                "Utiliza al menos 8 caracteres."
        );

        ayuda.setFont(
                new Font("SansSerif", Font.PLAIN, 11)
        );

        ayuda.setForeground(GRIS);
        ayuda.setAlignmentX(Component.LEFT_ALIGNMENT);

        formulario.add(Box.createVerticalStrut(5));
        formulario.add(ayuda);
        formulario.add(Box.createVerticalStrut(14));

        agregarCampo(
                formulario,
                "Confirmar contraseña",
                campoConfirmacion
        );

        mostrarClaves.setOpaque(false);
        mostrarClaves.setForeground(GRIS);

        mostrarClaves.setFont(
                new Font("SansSerif", Font.PLAIN, 12)
        );

        mostrarClaves.setFocusPainted(false);
        mostrarClaves.setAlignmentX(Component.LEFT_ALIGNMENT);
        mostrarClaves.setBorder(new EmptyBorder(0, 0, 0, 0));

        formulario.add(Box.createVerticalStrut(12));
        formulario.add(mostrarClaves);
        formulario.add(Box.createVerticalStrut(10));

        estado.setFont(
                new Font("SansSerif", Font.PLAIN, 12)
        );

        estado.setForeground(GRIS);
        estado.setAlignmentX(Component.LEFT_ALIGNMENT);
        estado.setPreferredSize(new Dimension(340, 24));
        estado.setMaximumSize(new Dimension(340, 24));

        formulario.add(estado);
        formulario.add(Box.createVerticalStrut(8));

        configurarBoton(
                botonRegistrar,
                NEGRO,
                Color.WHITE
        );

        configurarBoton(
                botonVolver,
                Color.WHITE,
                TEXTO
        );

        formulario.add(botonRegistrar);
        formulario.add(Box.createVerticalStrut(10));
        formulario.add(botonVolver);

        exterior.add(formulario);

        return exterior;
    }

    private void agregarCampo(
            JPanel formulario,
            String texto,
            JTextField campo) {

        JLabel etiqueta = new JLabel(texto);

        etiqueta.setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

        etiqueta.setForeground(TEXTO);
        etiqueta.setAlignmentX(Component.LEFT_ALIGNMENT);

        campo.setFont(
                new Font("SansSerif", Font.PLAIN, 14)
        );

        campo.setForeground(TEXTO);
        campo.setBackground(Color.WHITE);
        campo.setCaretColor(TEXTO);

        campo.setPreferredSize(new Dimension(340, 42));
        campo.setMaximumSize(new Dimension(340, 42));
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
        formulario.add(Box.createVerticalStrut(6));
        formulario.add(campo);
    }

    private void aplicarBorde(
            JTextField campo,
            Color color) {

        campo.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(color),
                        new EmptyBorder(9, 12, 9, 12)
                )
        );
    }

    private void configurarBoton(
            JButton boton,
            Color fondo,
            Color texto) {

        boton.setFont(
                new Font("SansSerif", Font.BOLD, 13)
        );

        boton.setBackground(fondo);
        boton.setForeground(texto);

        boton.setOpaque(true);
        boton.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        boton.setContentAreaFilled(true);
        boton.setFocusPainted(false);

        boton.setCursor(
                Cursor.getPredefinedCursor(
                        Cursor.HAND_CURSOR
                )
        );

        boton.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                fondo.equals(Color.WHITE)
                                        ? BORDE
                                        : fondo
                        ),
                        new EmptyBorder(12, 16, 12, 16)
                )
        );

        boton.setAlignmentX(Component.LEFT_ALIGNMENT);
        boton.setPreferredSize(new Dimension(340, 44));
        boton.setMaximumSize(new Dimension(340, 44));
    }

    private void registrar() {
        String nombre = campoNombre.getText().trim();
        String correo = campoCorreo.getText().trim();

        char[] clave = campoClave.getPassword();

        char[] confirmacion =
                campoConfirmacion.getPassword();

        String error = null;

        if (nombre.isEmpty() || correo.isEmpty()) {
            error = "Completa tu nombre y correo.";

        } else if (clave.length < 8) {
            error = "La contraseña necesita al menos 8 caracteres.";

        } else if (!Arrays.equals(clave, confirmacion)) {
            error = "Las contraseñas no coinciden.";
        }

        Arrays.fill(confirmacion, '\0');

        if (error != null) {
            Arrays.fill(clave, '\0');

            estado.setForeground(ERROR);
            estado.setText(error);

            return;
        }

        habilitarCampos(false);

        estado.setForeground(GRIS);
        estado.setText("Enviando el registro...");

        botonRegistrar.setText("Registrando...");

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);

        new SwingWorker<Void, Void>() {

            @Override
            protected Void doInBackground() throws Exception {
                try {
                    ServicioAuth servicio =
                            new ServicioAuth();

                    servicio.registrarUsuario(
                            nombre,
                            correo,
                            clave
                    );

                    return null;

                } finally {
                    Arrays.fill(clave, '\0');
                }
            }

            @Override
            protected void done() {
                campoClave.setText("");
                campoConfirmacion.setText("");

                try {
                    get();

                    JOptionPane.showMessageDialog(
                            RegistroDialog.this,
                            "Solicitud enviada.\n\n"
                            + "Si el registro requiere confirmación, "
                            + "revisa tu correo antes de iniciar sesión.\n\n"
                            + "Si ya tenías una cuenta, utiliza "
                            + "la opción de iniciar sesión.",
                            "Registro",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                    dispose();

                } catch (Exception ex) {
                    Throwable causa = ex.getCause() == null
                            ? ex
                            : ex.getCause();

                    estado.setForeground(ERROR);
                    estado.setText(
                            "No se pudo completar el registro."
                    );

                    JOptionPane.showMessageDialog(
                            RegistroDialog.this,
                            causa.getMessage(),
                            "Error de registro",
                            JOptionPane.ERROR_MESSAGE
                    );

                } finally {
                    habilitarCampos(true);

                    botonRegistrar.setText(
                            "Crear mi cuenta"
                    );

                    setDefaultCloseOperation(
                            DISPOSE_ON_CLOSE
                    );
                }
            }
        }.execute();
    }

    private void habilitarCampos(boolean habilitar) {
        campoNombre.setEnabled(habilitar);
        campoCorreo.setEnabled(habilitar);
        campoClave.setEnabled(habilitar);
        campoConfirmacion.setEnabled(habilitar);
        mostrarClaves.setEnabled(habilitar);
        botonRegistrar.setEnabled(habilitar);
        botonVolver.setEnabled(habilitar);
    }
}