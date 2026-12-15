package View;

import model.ConsultaProceso;
import model.ConsultaProcesosService;
import model.ExportadorConsulta;
import model.SincronizadorCaso;
import model.SincronizadorCaso.Cambio;
import model.SincronizadorCaso.CasoGuardado;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

import java.nio.file.*;

import java.util.*;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

/** Presenta el proceso seleccionado y solicita confirmación antes de corregir la ficha. */
public final class ConsultaRamaJudicialDialog extends JDialog {
    private static final long serialVersionUID = 1L;

        private final String radicado;

        private final transient ConsultaProcesosService servicio = new ConsultaProcesosService();

        private final JComboBox<Opcion> selector = new JComboBox<>();

        private final JLabel estado = new JLabel(" ");

        private final JButton consultar = new JButton("Actualizar consulta");

        private final JButton excel = new JButton("Exportar Excel");

        private final JButton word = new JButton("Exportar Word");

        private final JButton corregir = new JButton("Corregir caso guardado");

        private final DefaultTableModel informacion = modelo("Campo", "Valor");

        private final DefaultTableModel sujetos = modelo();

        private final DefaultTableModel actuaciones = modelo(
                        "Fecha de actuación",
                        "Actuación",
                        "Anotación",
                        "Inicio de término",
                        "Fin de término",
                        "Fecha de registro");

        private final JTable tablaActuaciones = tabla(actuaciones);
        private final JTable tablaSujetos = tabla(sujetos);

        private final JTextArea anotacion = new JTextArea();

        private boolean ocupado;
        private boolean cambiosGuardados;

        private int idCasoActualizado = -1;

        private final transient Set<String> camposActualizados = new HashSet<>();

        private final transient String token;

        public ConsultaRamaJudicialDialog(JFrame parent, String radicado) {
                this(parent, radicado, null);
                corregir.setEnabled(false);
        }

        public ConsultaRamaJudicialDialog(
                        JFrame parent,
                        String radicado, String token) {

                super(parent, "ActuaLegal · Consulta de procesos", true);

                this.token = token;
                this.radicado = servicio.normalizarRadicacion(radicado);

                setDefaultCloseOperation(DISPOSE_ON_CLOSE);
                setMinimumSize(new Dimension(900, 620));
                setSize(1180, 780);
                setLocationRelativeTo(parent);

                JPanel raiz = new JPanel(new BorderLayout(0, 12));

                raiz.setBorder(new EmptyBorder(16, 18, 16, 18));
                raiz.setBackground(Color.decode("#F2F6FA"));
                consultar.setUI(new javax.swing.plaf.basic.BasicButtonUI());
                consultar.setOpaque(true);
                consultar.setBackground(Color.decode("#031431"));
                consultar.setForeground(Color.WHITE);

                setContentPane(raiz);

                JPanel cabecera = new JPanel(new BorderLayout(12, 8));

                JLabel titulo = new JLabel(
                                "RAMA JUDICIAL · " + this.radicado);

                titulo.setFont(
                                new Font("SansSerif", Font.BOLD, 18));

                cabecera.add(titulo, BorderLayout.NORTH);
                cabecera.add(selector, BorderLayout.CENTER);
                cabecera.add(consultar, BorderLayout.EAST);

                raiz.add(cabecera, BorderLayout.NORTH);

                JTabbedPane pestanas = new JTabbedPane();

                JTable tablaInfo = tabla(informacion);

                tablaInfo.getColumnModel()
                                .getColumn(0)
                                .setPreferredWidth(280);

                tablaInfo.getColumnModel()
                                .getColumn(1)
                                .setPreferredWidth(700);

                pestanas.addTab(
                                "Resumen",
                                new JScrollPane(tablaInfo));

                pestanas.addTab(
                                "Sujetos procesales",
                                new JScrollPane(tablaSujetos));

                tablaActuaciones.setSelectionMode(
                                ListSelectionModel.SINGLE_SELECTION);

                int[] anchos = {
                                145, 230, 560, 145, 145, 145
                };

                for (int i = 0; i < anchos.length; i++) {
                        tablaActuaciones.getColumnModel()
                                        .getColumn(i)
                                        .setPreferredWidth(anchos[i]);
                }

                anotacion.setEditable(false);
                anotacion.setLineWrap(true);
                anotacion.setWrapStyleWord(true);

                anotacion.setFont(
                                new Font("SansSerif", Font.PLAIN, 14));

                anotacion.setBorder(
                                new EmptyBorder(12, 12, 12, 12));

                JScrollPane texto = new JScrollPane(anotacion);

                texto.setBorder(
                                BorderFactory.createTitledBorder(
                                                "Anotación completa de la fila seleccionada"));

                JSplitPane division = new JSplitPane(
                                JSplitPane.VERTICAL_SPLIT,
                                new JScrollPane(tablaActuaciones),
                                texto);

                division.setResizeWeight(0.7);

                pestanas.addTab("Actuaciones", division);

                raiz.add(pestanas, BorderLayout.CENTER);

                JPanel pie = new JPanel(new BorderLayout());

                pie.add(estado, BorderLayout.NORTH);

                JPanel botones = new JPanel(
                                new FlowLayout(FlowLayout.RIGHT));

                for (JButton boton : Arrays.asList(excel, word, corregir)) {

                        botones.add(boton);
                }

                JButton cerrar = new JButton("Cerrar");

                cerrar.addActionListener(e -> dispose());

                botones.add(cerrar);

                pie.add(botones, BorderLayout.SOUTH);

                raiz.add(pie, BorderLayout.SOUTH);

                selector.addActionListener(e -> {
                        if (!ocupado) {
                                mostrar();
                        }
                });

                consultar.addActionListener(e -> consultar());
                excel.addActionListener(e -> exportar(true));
                word.addActionListener(e -> exportar(false));
                corregir.addActionListener(e -> corregirCaso());

                tablaActuaciones.getSelectionModel()
                                .addListSelectionListener(e -> {
                                        if (!e.getValueIsAdjusting()) {
                                                int fila = tablaActuaciones.getSelectedRow();

                                                anotacion.setText(
                                                                fila < 0
                                                                                ? ""
                                                                                : String.valueOf(
                                                                                                actuaciones.getValueAt(
                                                                                                                tablaActuaciones
                                                                                                                                .convertRowIndexToModel(
                                                                                                                                                fila),
                                                                                                                2)));

                                                anotacion.setCaretPosition(0);
                                        }
                                });

                consultar();
        }

        public boolean huboCambiosGuardados() {
                return cambiosGuardados;
        }

        public int getIdCasoActualizado() {
                return idCasoActualizado;
        }

        public Set<String> getCamposActualizados() {
                return new HashSet<>(camposActualizados);
        }

        private ConsultaProceso.Proceso seleccionado() {
                Opcion opcion = (Opcion) selector.getSelectedItem();

                return opcion == null ? null : opcion.proceso;
        }

        private void consultar() {
                selector.removeAllItems();
                limpiar();

                tarea(
                                "Consultando la Rama Judicial…",
                                () -> servicio
                                                .consultarProcesoCompletoPorRadicado(radicado),
                                resultado -> {
                                        ocupado = true;

                                        for (ConsultaProceso.Proceso proceso : resultado.getProcesos()) {

                                                selector.addItem(new Opcion(proceso));
                                        }

                                        ocupado = false;

                                        mostrar();
                                        habilitar(false);

                                        estado.setText(
                                                        resultado.getProcesos().isEmpty()
                                                                        ? "No se encontraron procesos."
                                                                        : "Selecciona el proceso que deseas "
                                                                                        + "exportar o usar para corregir el caso.");
                                });
        }

        private void limpiar() {
                informacion.setRowCount(0);

                sujetos.setRowCount(0);
                sujetos.setColumnCount(0);

                actuaciones.setRowCount(0);
                anotacion.setText("");
        }

        private void mostrar() {
                limpiar();

                ConsultaProceso.Proceso proceso = seleccionado();

                if (proceso == null) {
                        return;
                }

                proceso.getDatosConsulta().forEach((clave, valor) -> {
                        // Oculta este dato técnico del resumen.
                        if ("cantFilas".equals(clave)) {
                                return;
                        }

                        String etiqueta = "esPrivado".equals(clave)
                                        ? "Proceso privado"
                                        : "Consulta · " + nombre(clave);

                        informacion.addRow(new Object[] {
                                        etiqueta,
                                        texto(valor)
                        });
                });

                proceso.getDetalle().forEach((clave, valor) -> informacion.addRow(new Object[] {
                                "Detalle · " + nombre(clave),
                                texto(valor)
                }));

                if (proceso.getDetalleError() != null) {
                        informacion.addRow(new Object[] {
                                        "Aviso: detalle",
                                        proceso.getDetalleError()
                        });
                }

                if (proceso.getSujetosError() != null) {
                        informacion.addRow(new Object[] {
                                        "Aviso: sujetos",
                                        proceso.getSujetosError()
                        });
                }

                if (proceso.getActuacionesError() != null) {
                        informacion.addRow(new Object[] {
                                        "Aviso: actuaciones",
                                        proceso.getActuacionesError()
                        });
                }

                Set<String> claves = new LinkedHashSet<>();

                // Estas tres columnas aparecen primero.
                claves.add("tipoSujeto");
                claves.add("nombreRazonSocial");
                claves.add("identificacion");

                for (Map<String, Object> sujeto : proceso.getSujetos()) {
                        for (String clave : sujeto.keySet()) {
                                if ("cant".equalsIgnoreCase(clave)
                                                || "cantFilas".equalsIgnoreCase(clave)) {
                                        continue;
                                }
                                claves.add(clave);
                        }
                }

                for (String clave : claves) {
                        sujetos.addColumn(nombre(clave));
                }

                for (Map<String, Object> sujeto : proceso.getSujetos()) {
                        List<String> fila = new ArrayList<>();

                        for (String clave : claves) {
                                String valor = texto(sujeto.get(clave));

                                if ("identificacion".equals(clave) && valor.isBlank()) {
                                        valor = "Sin dato";
                                }

                                fila.add(valor);
                        }

                        sujetos.addRow(fila.toArray());
                }

                for (int i = 0; i < tablaSujetos.getColumnCount(); i++) {

                        tablaSujetos.getColumnModel()
                                        .getColumn(i)
                                        .setPreferredWidth(260);
                }

                tablaActuaciones.getRowSorter().setSortKeys(null);

                List<ConsultaProceso.Actuacion> lista = new ArrayList<>(proceso.getActuaciones());

                lista.sort(
                                Comparator.comparing(
                                                (ConsultaProceso.Actuacion actuacion) -> texto(
                                                                actuacion.getDatos()
                                                                                .get("fechaActuacion")))
                                                .reversed());

                for (ConsultaProceso.Actuacion actuacion : lista) {
                        Map<String, Object> datos = actuacion.getDatos();

                        actuaciones.addRow(new Object[] {
                                        fecha(datos.get("fechaActuacion")),
                                        texto(datos.get("actuacion")),
                                        texto(datos.get("anotacion")),
                                        fecha(datos.get("fechaInicial")),
                                        fecha(datos.get("fechaFinal")),
                                        fecha(datos.get("fechaRegistro"))
                        });
                }

                if (actuaciones.getRowCount() > 0) {
                        tablaActuaciones.setRowSelectionInterval(0, 0);
                }
        }

        private void exportar(boolean esExcel) {
                ConsultaProceso.Proceso proceso = seleccionado();

                if (proceso == null) {
                        return;
                }

                boolean incompleto = proceso.getDetalleError() != null
                                || proceso.getSujetosError() != null
                                || proceso.getActuacionesError() != null;

                if (incompleto) {
                        int respuesta = JOptionPane.showConfirmDialog(
                                        this,
                                        "Hay secciones que no se pudieron consultar.\n"
                                                        + "¿Exportar los datos disponibles con sus avisos?",
                                        "Consulta incompleta",
                                        JOptionPane.YES_NO_OPTION);

                        if (respuesta != JOptionPane.YES_OPTION) {
                                return;
                        }
                }

                String extension = esExcel ? ".xlsx" : ".docx";

                JFileChooser elegir = new JFileChooser();

                elegir.setDialogTitle(
                                "Exportar el proceso seleccionado");

                elegir.setSelectedFile(new java.io.File(
                                "Consulta_" + radicado + extension));

                if (elegir.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {

                        return;
                }

                Path destino = elegir.getSelectedFile()
                                .toPath()
                                .toAbsolutePath();

                if (!destino.getFileName()
                                .toString()
                                .toLowerCase(Locale.ROOT)
                                .endsWith(extension)) {

                        destino = destino.resolveSibling(
                                        destino.getFileName() + extension);
                }

                final Path archivo = destino;

                final boolean reemplazar = Files.exists(archivo);

                if (reemplazar) {
                        int respuesta = JOptionPane.showConfirmDialog(
                                        this,
                                        "El archivo existe. ¿Reemplazarlo?",
                                        "Confirmar",
                                        JOptionPane.YES_NO_OPTION);

                        if (respuesta != JOptionPane.YES_OPTION) {
                                return;
                        }
                }

                tarea(
                                "Generando archivo…",
                                () -> {
                                        byte[] contenido = ExportadorConsulta.crear(
                                                        proceso,
                                                        radicado,
                                                        esExcel);

                                        Path temporal = Files.createTempFile(
                                                        archivo.getParent(),
                                                        "actualegal-",
                                                        ".tmp");

                                        try {
                                                Files.write(temporal, contenido);

                                                if (reemplazar) {
                                                        Files.move(
                                                                        temporal,
                                                                        archivo,
                                                                        StandardCopyOption.REPLACE_EXISTING);
                                                } else {
                                                        Files.move(temporal, archivo);
                                                }
                                        } finally {
                                                Files.deleteIfExists(temporal);
                                        }

                                        return archivo;
                                },
                                guardado -> JOptionPane.showMessageDialog(
                                                this,
                                                "Archivo guardado en:\n" + guardado));
        }

        private void corregirCaso() {
                ConsultaProceso.Proceso proceso = seleccionado();

                if (proceso == null) {
                        return;
                }

                // Comprueba el radicado recibido cuando la fuente lo incluye.
                for (Map<String, Object> datos : Arrays.asList(
                                proceso.getDatosConsulta(),
                                proceso.getDetalle())) {

                        String llave = SincronizadorCaso.limpiar(
                                        texto(datos.get("llaveProceso")));

                        if (!llave.isEmpty()
                                        && !llave.equals(radicado)) {

                                JOptionPane.showMessageDialog(
                                                this,
                                                "El proceso seleccionado tiene otro radicado.\n"
                                                                + "No se actualizará el caso.");

                                return;
                        }
                }

                tarea(
                                "Buscando el caso guardado…",
                                () -> SincronizadorCaso.buscar(radicado),
                                casos -> {
                                        if (casos.isEmpty()) {
                                                JOptionPane.showMessageDialog(
                                                                this,
                                                                "No hay un caso guardado con este radicado.\n"
                                                                                + "Guarda primero el caso.\n\n"
                                                                                + "Si el radicado guardado está equivocado, "
                                                                                + "corrígelo manualmente antes de sincronizar.");

                                                return;
                                        }

                                        CasoGuardado caso = casos.get(0);

                                        if (casos.size() > 1) {
                                                caso = (CasoGuardado) JOptionPane.showInputDialog(
                                                                this,
                                                                "Selecciona el caso que deseas corregir:",
                                                                "Caso guardado",
                                                                JOptionPane.QUESTION_MESSAGE,
                                                                null,
                                                                casos.toArray(),
                                                                casos.get(0));
                                        }

                                        if (caso != null) {
                                                comparar(caso, proceso);
                                        }
                                });
        }

        private void comparar(
                        CasoGuardado caso,
                        ConsultaProceso.Proceso proceso) {

                List<Cambio> cambios = SincronizadorCaso.comparar(caso, proceso);

                if (cambios.isEmpty()) {
                        JOptionPane.showMessageDialog(
                                        this,
                                        "No hay diferencias en los campos "
                                                        + "que se pueden comprobar.\n"
                                                        + "Los campos vacíos o las secciones con errores "
                                                        + "no se usan para reemplazar datos.");

                        return;
                }

                DefaultTableModel comparacion = new DefaultTableModel(
                                new Object[] {
                                                "Aplicar",
                                                "Campo",
                                                "Guardado",
                                                "Rama Judicial"
                                },
                                0) {
                        @Override
                        public Class<?> getColumnClass(int columna) {
                                return columna == 0
                                                ? Boolean.class
                                                : String.class;
                        }

                        @Override
                        public boolean isCellEditable(
                                        int fila,
                                        int columna) {

                                return columna == 0;
                        }
                };

                for (Cambio cambio : cambios) {
                        comparacion.addRow(new Object[] {
                                        false,
                                        cambio.campo,
                                        texto(cambio.anterior),
                                        cambio.nuevo
                        });
                }

                JTable tabla = new JTable(comparacion);

                tabla.setRowHeight(34);

                tabla.getColumnModel()
                                .getColumn(0)
                                .setPreferredWidth(55);

                tabla.getColumnModel()
                                .getColumn(2)
                                .setPreferredWidth(320);

                tabla.getColumnModel()
                                .getColumn(3)
                                .setPreferredWidth(320);

                JTextArea detalle = new JTextArea(6, 65);

                detalle.setEditable(false);
                detalle.setLineWrap(true);
                detalle.setWrapStyleWord(true);

                tabla.getSelectionModel()
                                .addListSelectionListener(e -> {
                                        int fila = tabla.getSelectedRow();

                                        if (fila >= 0) {
                                                Cambio cambio = cambios.get(fila);

                                                detalle.setText(
                                                                cambio.campo
                                                                                + "\n\nGuardado:\n"
                                                                                + texto(cambio.anterior)
                                                                                + "\n\nRama Judicial:\n"
                                                                                + cambio.nuevo);

                                                detalle.setCaretPosition(0);
                                        }
                                });

                JPanel panel = new JPanel(new BorderLayout(0, 8));

                panel.add(
                                new JLabel(
                                                "Caso " + caso.id
                                                                + " · Marca los campos que deseas reemplazar."),
                                BorderLayout.NORTH);

                JScrollPane listado = new JScrollPane(tabla);

                listado.setPreferredSize(
                                new Dimension(900, 180));

                panel.add(listado, BorderLayout.CENTER);

                panel.add(
                                new JScrollPane(detalle),
                                BorderLayout.SOUTH);

                tabla.setRowSelectionInterval(0, 0);

                int respuesta = JOptionPane.showConfirmDialog(
                                this,
                                panel,
                                "Comparar antes de guardar",
                                JOptionPane.OK_CANCEL_OPTION,
                                JOptionPane.PLAIN_MESSAGE);

                if (respuesta != JOptionPane.OK_OPTION) {
                        return;
                }

                if (tabla.isEditing()) {
                        tabla.getCellEditor().stopCellEditing();
                }

                List<Cambio> seleccionados = new ArrayList<>();

                for (int i = 0; i < cambios.size(); i++) {
                        if (Boolean.TRUE.equals(
                                        comparacion.getValueAt(i, 0))) {

                                seleccionados.add(cambios.get(i));
                        }
                }

                if (seleccionados.isEmpty()) {
                        return;
                }

                tarea(
                                "Guardando campos seleccionados…",
                                () -> {
                                        SincronizadorCaso.guardar(token,
                                                        caso,
                                                        seleccionados);

                                        return true;
                                },
                                resultado -> {
                                        cambiosGuardados = true;
                                        idCasoActualizado = caso.id;

                                        seleccionados.forEach(cambio -> camposActualizados.add(cambio.campo));

                                        JOptionPane.showMessageDialog(
                                                        this,
                                                        "Se actualizaron los campos seleccionados "
                                                                        + "del caso " + caso.id + ".");

                                        dispose();
                                });
        }

        /*
         * Ejecuta consultas, exportaciones y guardados sin bloquear
         * el hilo principal de Swing.
         */
        private <T> void tarea(
                        String mensaje,
                        Callable<T> trabajo,
                        Consumer<T> alTerminar) {

                habilitar(true);
                estado.setText(mensaje);

                new SwingWorker<T, Void>() {
                        @Override
                        protected T doInBackground() throws Exception {
                                return trabajo.call();
                        }

                        @Override
                        protected void done() {
                                habilitar(false);

                                try {
                                        T resultado = get();

                                        estado.setText("Operación terminada.");
                                        alTerminar.accept(resultado);

                                } catch (Exception ex) {
                                        Throwable causa = ex.getCause() == null
                                                        ? ex
                                                        : ex.getCause();

                                        estado.setText(
                                                        "No se pudo completar la operación.");

                                        JOptionPane.showMessageDialog(
                                                        ConsultaRamaJudicialDialog.this,
                                                        causa.getMessage(),
                                                        "Error",
                                                        JOptionPane.ERROR_MESSAGE);
                                }
                        }
                }.execute();
        }

        private void habilitar(boolean trabajando) {
                ocupado = trabajando;

                consultar.setEnabled(!trabajando);
                selector.setEnabled(!trabajando);

                boolean disponible = !trabajando && seleccionado() != null;

                excel.setEnabled(disponible);
                word.setEnabled(disponible);
                corregir.setEnabled(disponible);
        }

        private static DefaultTableModel modelo(
                        String... columnas) {

                return new DefaultTableModel(columnas, 0) {
                        @Override
                        public boolean isCellEditable(
                                        int fila,
                                        int columna) {

                                return false;
                        }
                };
        }

        private static JTable tabla(
                        DefaultTableModel modelo) {

                JTable tabla = new JTable(modelo);

                tabla.setFont(
                                new Font("SansSerif", Font.PLAIN, 13));

                tabla.setRowHeight(34);
                tabla.setFillsViewportHeight(true);
                tabla.setAutoCreateRowSorter(true);

                tabla.setAutoResizeMode(
                                JTable.AUTO_RESIZE_OFF);

                return tabla;
        }

        private static String texto(Object valor) {
                if (valor == null) {
                        return "";
                }

                if (valor instanceof Boolean) {
                        return Boolean.TRUE.equals(valor) ? "Si" : "No";
                }
                return valor.toString();
        }

        private static String nombre(String clave) {
                switch (clave) {
                        case "idProceso":
                                return "ID del proceso";
                        case "idRegProceso":
                                return "ID del registro del proceso";
                        case "idConexion":
                                return "ID de conexión";
                        case "llaveProceso":
                                return "Número de radicación";
                        case "fechaProceso":
                                return "Fecha de radicación";
                        case "fechaUltimaActuacion":
                                return "Fecha de la última actuación";
                        case "despacho":
                                return "Despacho judicial";
                        case "codDespachoCompleto":
                                return "Código completo del despacho";
                        case "departamento":
                                return "Departamento";
                        case "sujetosProcesales":
                                return "Sujetos procesales";
                        case "esPrivado":
                                return "Proceso privado";
                        case "tipoProceso":
                                return "Tipo de proceso";
                        case "claseProceso":
                                return "Clase de proceso";
                        case "subclaseProceso":
                                return "Subclase de proceso";
                        case "recurso":
                                return "Recurso";
                        case "ponente":
                                return "Ponente";
                        case "tipoSujeto":
                                return "Tipo de sujeto";
                        case "nombreRazonSocial":
                                return "Nombre o razón social";
                        case "identificacion":
                                return "Identificación";
                        case "idRegSujeto":
                                return "ID del registro del sujeto";
                        case "esEmplazado":
                                return "Emplazado";
                        default:
                                String etiqueta = clave.replace('_', ' ')
                                                .replaceAll("([a-záéíóúñ])([A-Z])", "$1 $2")
                                                .trim();

                                if (etiqueta.isEmpty())
                                        return "";
                                return Character.toUpperCase(etiqueta.charAt(0))
                                                + etiqueta.substring(1);
                }
        }

        private static String fecha(Object valor) {
                String resultado = texto(valor);

                return resultado.matches("\\d{4}-\\d{2}-\\d{2}.*")
                                ? resultado.substring(0, 10)
                                : resultado;
        }

        private static final class Opcion {

                final ConsultaProceso.Proceso proceso;

                Opcion(ConsultaProceso.Proceso proceso) {
                        this.proceso = proceso;
                }

                @Override
                public String toString() {
                        return texto(
                                        proceso.getDatosConsulta().get("despacho"))
                                        + " · ID "
                                        + texto(
                                                        proceso.getDatosConsulta()
                                                                        .get("idProceso"));
                }
        }
}