import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JMenuBar;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.UIManager;

import View.LoginDialog;
import View.VentanaCaso;
import model.FuenteDatos;
import model.ServicioAuth;

/** Comprueba conectividad y abre la interfaz según el perfil autenticado. */
public class Main {

    public static void main(String[] args) {
        String archivos = model.ConfiguracionWindows.comprobar();
        final boolean problema = !archivos.isEmpty() || !FuenteDatos.hayConexion();
        final String aviso = archivos.isEmpty() ? FuenteDatos.ultimoError() : archivos;

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                java.util.logging.Logger.getLogger("ActuaLegal").warning("Se usará el estilo predeterminado.");
            }

            if (problema) {
                JOptionPane.showMessageDialog(
                        null,
                        aviso,
                        "ActuaLegal · Estado de la base",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            java.net.URL rutaLogo = Main.class.getResource("/imagenes/logo.png");
            java.awt.Image icono = null;

            if (rutaLogo != null) {
                icono = new javax.swing.ImageIcon(rutaLogo).getImage();
            } else {
                java.util.logging.Logger.getLogger("ActuaLegal").warning("No se encontró /imagenes/logo.png");
            }

            LoginDialog login = new LoginDialog(null);
            if (icono != null) {
                login.setIconImage(icono);
            }
            login.setVisible(true);

            String token = login.getToken();
            if (token == null || token.isBlank()) {
                return;
            }

            String nombre = login.getNombreUsuario();
            boolean esAdmin = login.esAdministrador();
            String rol = esAdmin ? "Administrador" : "Usuario";

            JFrame marcoPrincipal = new JFrame("ActuaLegal · " + nombre + " · " + rol);
            marcoPrincipal.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            marcoPrincipal.setSize(1200, 750);
            marcoPrincipal.setContentPane(new VentanaCaso(token));

            if (esAdmin) {
                JButton botonMovimientos = new JButton("Ver movimientos");
                botonMovimientos.addActionListener(e -> mostrarMovimientos(marcoPrincipal, botonMovimientos, token));

                JMenuBar barra = new JMenuBar();
                barra.add(botonMovimientos);
                marcoPrincipal.setJMenuBar(barra);
            }

            marcoPrincipal.setLocationRelativeTo(null);
            if (icono != null) {
                marcoPrincipal.setIconImage(icono);
            }
            marcoPrincipal.setVisible(true);
        });
    }

    private static void mostrarMovimientos(JFrame ventana, JButton boton, String token) {
        boton.setEnabled(false);
        boton.setText("Consultando...");

        // Consulta Supabase en segundo plano para que la ventana siga respondiendo.
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws Exception {
                ServicioAuth servicio = new ServicioAuth();
                return servicio.consultarMovimientos(token);
            }

            @Override
            protected void done() {
                boton.setText("Ver movimientos");
                boton.setEnabled(true);

                try {
                    String movimientos = get();

                    if ("[]".equals(movimientos.trim())) {
                        JOptionPane.showMessageDialog(
                                ventana,
                                "La consulta no devolvió movimientos.",
                                "Historial de movimientos",
                                JOptionPane.INFORMATION_MESSAGE);
                        return;
                    }

                    JTextArea texto = new JTextArea(movimientos, 18, 65);
                    texto.setEditable(false);
                    texto.setLineWrap(true);
                    texto.setWrapStyleWord(true);
                    texto.setCaretPosition(0);

                    JOptionPane.showMessageDialog(
                            ventana,
                            new JScrollPane(texto),
                            "Historial de movimientos",
                            JOptionPane.PLAIN_MESSAGE);
                } catch (Exception ex) {
                    Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(
                            ventana,
                            "No se pudo consultar el historial.\n" + causa.getMessage(),
                            "ActuaLegal · Movimientos",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
}