package model;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Genera archivos XLSX y DOCX reales sin bibliotecas adicionales.
 */
public final class ExportadorConsulta {

        private ExportadorConsulta() {
        }

        public static byte[] crear(
                        ConsultaProceso.Proceso proceso,
                        String radicado,
                        boolean excel) throws IOException {

                Map<String, List<List<String>>> secciones = new LinkedHashMap<>();

                List<List<String>> resumen = new ArrayList<>();

                resumen.add(Arrays.asList("Campo", "Valor"));
                resumen.add(Arrays.asList("Radicado consultado", radicado));

                resumen.add(Arrays.asList(
                                "Fuente",
                                "Consulta de Procesos · Rama Judicial"));

                String fechaExportacion = ZonedDateTime.now(
                                ZoneId.of("America/Bogota")).format(
                                                DateTimeFormatter.ofPattern(
                                                                "yyyy-MM-dd HH:mm:ss XXX"));

                resumen.add(Arrays.asList(
                                "Exportado (Colombia)",
                                fechaExportacion));

                proceso.getDatosConsulta().forEach((clave, valor) ->

                resumen.add(Arrays.asList(
                                "Consulta · " + nombre(clave),
                                valorInforme(clave, valor))));

                proceso.getDetalle().forEach((clave, valor) ->

                resumen.add(Arrays.asList(
                                "Detalle · " + nombre(clave),
                                valorInforme(clave, valor))));

                if (proceso.getDetalleError() != null) {
                        resumen.add(Arrays.asList(
                                        "Aviso: detalle",
                                        proceso.getDetalleError()));
                }

                if (proceso.getSujetosError() != null) {
                        resumen.add(Arrays.asList(
                                        "Aviso: sujetos",
                                        proceso.getSujetosError()));
                }

                if (proceso.getActuacionesError() != null) {
                        resumen.add(Arrays.asList(
                                        "Aviso: actuaciones",
                                        proceso.getActuacionesError()));
                }

                secciones.put("Resumen", resumen);
                secciones.put("Sujetos", tabla(proceso.getSujetos()));

                List<Map<String, Object>> actuaciones = new ArrayList<>();

                proceso.getActuaciones().forEach(actuacion -> actuaciones.add(actuacion.getDatos()));

                actuaciones.sort(
                                Comparator.comparing(
                                                (Map<String, Object> actuacion) -> texto(
                                                                actuacion.get("fechaActuacion")))
                                                .reversed());

                List<List<String>> historial = new ArrayList<>();

                historial.add(Arrays.asList(
                                "Fecha de actuación",
                                "Actuación",
                                "Anotación",
                                "Inicio de término",
                                "Fin de término",
                                "Fecha de registro"));

                for (Map<String, Object> actuacion : actuaciones) {
                        historial.add(Arrays.asList(
                                        fecha(actuacion.get("fechaActuacion")),
                                        texto(actuacion.get("actuacion")),
                                        texto(actuacion.get("anotacion")),
                                        fecha(actuacion.get("fechaInicial")),
                                        fecha(actuacion.get("fechaFinal")),
                                        fecha(actuacion.get("fechaRegistro"))));
                }

                secciones.put("Actuaciones", historial);

                return excel ? xlsx(secciones) : docx(secciones);
        }

        private static List<List<String>> tabla(
                        List<Map<String, Object>> registros) {

                List<List<String>> filas = new ArrayList<>();

                if (registros.isEmpty()) {
                        filas.add(List.of("Información"));
                        filas.add(List.of(
                                        "La consulta no devolvió registros."));
                        return filas;
                }

                Set<String> claves = new LinkedHashSet<>(List.of(
                                "tipoSujeto",
                                "nombreRazonSocial",
                                "identificacion",
                                "esEmplazado"));

                for (Map<String, Object> sujeto : registros) {
                        claves.addAll(sujeto.keySet());
                }

                // Eliminar columnas innecesarias
                claves.removeIf(clave -> clave.equalsIgnoreCase("cant") ||
                                clave.equalsIgnoreCase("cantFilas"));

                // Encabezados de la tabla
                List<String> encabezados = new ArrayList<>();

                for (String clave : claves) {
                        encabezados.add(nombre(clave));
                }

                filas.add(encabezados);

                // Agregar información de los sujetos procesales
                for (Map<String, Object> sujeto : registros) {

                        List<String> fila = new ArrayList<>();

                        for (String clave : claves) {

                                String dato = valorInforme(
                                                clave,
                                                sujeto.get(clave));

                                fila.add(dato);
                        }

                        filas.add(fila);
                }

                return filas;
        }

        // Formato de valores para Word y Excel
        private static String valorInforme(
                        String clave, Object valor) {

                String dato = texto(valor).strip();

                if (clave.equalsIgnoreCase("identificacion")
                                || clave.equalsIgnoreCase("esEmplazado")) {

                        if (dato.isBlank()
                                        || dato.equalsIgnoreCase("null")) {
                                return "Sin dato";
                        }
                }

                if (clave.equalsIgnoreCase("esEmplazado")
                                || clave.equalsIgnoreCase("esPrivado")) {

                        if (dato.equalsIgnoreCase("true")) {
                                return "Sí";
                        }

                        if (dato.equalsIgnoreCase("false")) {
                                return "No";
                        }
                }

                return dato;
        }

        // Nombres de los campos para los informes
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
                                return "ID del sujeto";

                        case "esEmplazado":
                                return "Emplazado";

                        case "fechaActuacion":
                                return "Fecha de actuación";

                        case "actuacion":
                                return "Actuación";

                        case "anotacion":
                                return "Anotación";

                        case "fechaRegistro":
                                return "Fecha de registro";

                        default:

                                String etiqueta = clave.replace('_', ' ')
                                                .replaceAll(
                                                                "([a-záéíóúñ])([A-Z])",
                                                                "$1 $2")
                                                .trim();

                                if (etiqueta.isEmpty()) {
                                        return "";
                                }

                                return Character.toUpperCase(
                                                etiqueta.charAt(0)) + etiqueta.substring(1);
                }
        }

        private static byte[] xlsx(
                        Map<String, List<List<String>>> secciones)
                        throws IOException {

                Map<String, String> partes = new LinkedHashMap<>();

                StringBuilder tipos = new StringBuilder(inicioTipos());

                StringBuilder libro = new StringBuilder(
                                "<workbook "
                                                + "xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" "
                                                + "xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\">"
                                                + "<sheets>");

                StringBuilder relaciones = new StringBuilder(inicioRelaciones());

                int numero = 0;

                for (Map.Entry<String, List<List<String>>> seccion : secciones.entrySet()) {

                        numero++;

                        List<List<String>> filas = seccion.getValue();

                        if (filas.size() > 1048576
                                        || filas.get(0).size() > 16384) {

                                throw new IOException(
                                                "La consulta supera el límite de filas "
                                                                + "o columnas de Excel.");
                        }

                        libro.append("<sheet name=\"")
                                        .append(xml(seccion.getKey()))
                                        .append("\" sheetId=\"")
                                        .append(numero)
                                        .append("\" r:id=\"rId")
                                        .append(numero)
                                        .append("\"/>");

                        relaciones.append(relacion(
                                        "rId" + numero,
                                        "worksheet",
                                        "worksheets/sheet" + numero + ".xml"));

                        tipos.append(tipo(
                                        "/xl/worksheets/sheet" + numero + ".xml",
                                        "application/vnd.openxmlformats-officedocument."
                                                        + "spreadsheetml.worksheet+xml"));

                        StringBuilder hoja = new StringBuilder(
                                        "<worksheet "
                                                        + "xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">"
                                                        + "<sheetViews><sheetView workbookViewId=\"0\">"
                                                        + "<pane ySplit=\"1\" topLeftCell=\"A2\" state=\"frozen\"/>"
                                                        + "</sheetView></sheetViews><cols>");

                        for (int columna = 1; columna <= filas.get(0).size(); columna++) {

                                String cabecera = filas.get(0)
                                                .get(columna - 1)
                                                .toLowerCase(Locale.ROOT);

                                int ancho;

                                if (cabecera.contains("anot")
                                                || cabecera.equals("valor")) {

                                        ancho = 90;

                                } else if (cabecera.contains("nombre")) {

                                        ancho = 56;

                                } else {

                                        ancho = 30;
                                }

                                hoja.append("<col min=\"")
                                                .append(columna)
                                                .append("\" max=\"")
                                                .append(columna)
                                                .append("\" width=\"")
                                                .append(ancho)
                                                .append("\" customWidth=\"1\"/>");
                        }

                        hoja.append("</cols><sheetData>");

                        for (int numeroFila = 0; numeroFila < filas.size(); numeroFila++) {

                                hoja.append("<row r=\"")
                                                .append(numeroFila + 1)
                                                .append("\">");

                                List<String> fila = filas.get(numeroFila);

                                for (int columna = 0; columna < fila.size(); columna++) {

                                        String valor = fila.get(columna);

                                        if (valor.length() > 32767) {
                                                throw new IOException(
                                                                "Una celda supera los 32767 caracteres "
                                                                                + "de Excel. Exporta a Word para "
                                                                                + "conservar el texto completo.");
                                        }

                                        /*
                                         * Guardamos como texto:
                                         * - conserva los 23 dígitos del radicado;
                                         * - evita interpretar el contenido como fórmulas.
                                         */
                                        hoja.append("<c r=\"")
                                                        .append(columna(columna))
                                                        .append(numeroFila + 1)
                                                        .append("\" t=\"inlineStr\" s=\"")
                                                        .append(numeroFila == 0 ? 1 : 0)
                                                        .append("\"><is><t xml:space=\"preserve\">")
                                                        .append(xml(valor))
                                                        .append("</t></is></c>");
                                }

                                hoja.append("</row>");
                        }

                        hoja.append("</sheetData><autoFilter ref=\"A1:")
                                        .append(columna(filas.get(0).size() - 1))
                                        .append(filas.size())
                                        .append("\"/></worksheet>");

                        partes.put(
                                        "xl/worksheets/sheet" + numero + ".xml",
                                        hoja.toString());
                }

                relaciones.append(relacion(
                                "styles",
                                "styles",
                                "styles.xml"));

                relaciones.append("</Relationships>");
                libro.append("</sheets></workbook>");

                tipos.append(tipo(
                                "/xl/workbook.xml",
                                "application/vnd.openxmlformats-officedocument."
                                                + "spreadsheetml.sheet.main+xml"));

                tipos.append(tipo(
                                "/xl/styles.xml",
                                "application/vnd.openxmlformats-officedocument."
                                                + "spreadsheetml.styles+xml"));

                tipos.append("</Types>");

                partes.put("[Content_Types].xml", tipos.toString());

                partes.put(
                                "_rels/.rels",
                                inicioRelaciones()
                                                + relacion(
                                                                "rId1",
                                                                "officeDocument",
                                                                "xl/workbook.xml")
                                                + "</Relationships>");

                partes.put("xl/workbook.xml", libro.toString());

                partes.put(
                                "xl/_rels/workbook.xml.rels",
                                relaciones.toString());

                partes.put(
                                "xl/styles.xml",
                                "<styleSheet "
                                                + "xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">"
                                                + "<fonts count=\"2\">"
                                                + "<font><sz val=\"11\"/><name val=\"Calibri\"/></font>"
                                                + "<font><b/><color rgb=\"FFFFFFFF\"/>"
                                                + "<sz val=\"11\"/><name val=\"Calibri\"/></font>"
                                                + "</fonts>"
                                                + "<fills count=\"3\">"
                                                + "<fill><patternFill patternType=\"none\"/></fill>"
                                                + "<fill><patternFill patternType=\"gray125\"/></fill>"
                                                + "<fill><patternFill patternType=\"solid\">"
                                                + "<fgColor rgb=\"FF202020\"/><bgColor indexed=\"64\"/>"
                                                + "</patternFill></fill>"
                                                + "</fills>"
                                                + "<borders count=\"1\"><border/></borders>"
                                                + "<cellStyleXfs count=\"1\">"
                                                + "<xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\"/>"
                                                + "</cellStyleXfs>"
                                                + "<cellXfs count=\"2\">"
                                                + "<xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" "
                                                + "borderId=\"0\" xfId=\"0\" applyAlignment=\"1\">"
                                                + "<alignment vertical=\"top\" wrapText=\"1\"/></xf>"
                                                + "<xf numFmtId=\"0\" fontId=\"1\" fillId=\"2\" "
                                                + "borderId=\"0\" xfId=\"0\" applyFont=\"1\" "
                                                + "applyFill=\"1\" applyAlignment=\"1\">"
                                                + "<alignment vertical=\"top\" wrapText=\"1\"/></xf>"
                                                + "</cellXfs>"
                                                + "<cellStyles count=\"1\">"
                                                + "<cellStyle name=\"Normal\" xfId=\"0\" builtinId=\"0\"/>"
                                                + "</cellStyles></styleSheet>");

                return zip(partes);
        }

        private static byte[] docx(
                        Map<String, List<List<String>>> secciones)
                        throws IOException {

                Map<String, String> partes = new LinkedHashMap<>();

                StringBuilder documento = new StringBuilder(
                                "<w:document "
                                                + "xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\">"
                                                + "<w:body>");

                documento.append(parrafo(
                                "ACTUALEGAL · Consulta de proceso",
                                true));

                for (Map.Entry<String, List<List<String>>> seccion : secciones.entrySet()) {

                        documento.append(parrafo(seccion.getKey(), true));

                        int columnas = seccion.getValue().get(0).size();

                        int[] anchos = new int[columnas];
                        Arrays.fill(anchos, 14400 / columnas);

                        if (seccion.getKey().equals("Sujetos")
                                        && columnas >= 4) {

                                Arrays.fill(anchos, 9000 / (columnas - 1));

                                anchos[1] = 14400
                                                - anchos[0] * (columnas - 1);
                        }

                        if (seccion.getKey().equals("Actuaciones")) {
                                anchos = new int[] {
                                                1400, 2300, 6500, 1400, 1400, 1400
                                };
                        }

                        documento.append(
                                        "<w:tbl><w:tblPr>"
                                                        + "<w:tblW w:w=\"14400\" w:type=\"dxa\"/>"
                                                        + "<w:tblBorders>");

                        for (String borde : Arrays.asList(
                                        "top", "left", "bottom", "right",
                                        "insideH", "insideV")) {

                                documento.append("<w:")
                                                .append(borde)
                                                .append(
                                                                " w:val=\"single\" w:sz=\"4\" "
                                                                                + "w:color=\"CCCCCC\"/>");
                        }

                        documento.append(
                                        "</w:tblBorders></w:tblPr><w:tblGrid>");

                        for (int columna = 0; columna < columnas; columna++) {

                                documento.append("<w:gridCol w:w=\"")
                                                .append(anchos[columna])
                                                .append("\"/>");
                        }

                        documento.append("</w:tblGrid>");

                        int numeroFila = 0;

                        for (List<String> fila : seccion.getValue()) {
                                boolean cabecera = numeroFila++ == 0;

                                documento.append("<w:tr>");

                                if (cabecera) {
                                        documento.append(
                                                        "<w:trPr><w:tblHeader/></w:trPr>");
                                }

                                int columna = 0;

                                for (String valor : fila) {
                                        documento.append(
                                                        "<w:tc><w:tcPr><w:tcW w:w=\"");

                                        documento.append(anchos[columna++])
                                                        .append("\" w:type=\"dxa\"/>");

                                        if (cabecera) {
                                                documento.append(
                                                                "<w:shd w:fill=\"E8E8E8\"/>");
                                        }

                                        documento.append("</w:tcPr>")
                                                        .append(parrafo(valor, cabecera))
                                                        .append("</w:tc>");
                                }

                                documento.append("</w:tr>");
                        }

                        documento.append("</w:tbl><w:p/>");
                }

                documento.append(
                                "<w:sectPr>"
                                                + "<w:pgSz w:w=\"16838\" w:h=\"11906\" "
                                                + "w:orient=\"landscape\"/>"
                                                + "<w:pgMar w:top=\"720\" w:right=\"1219\" "
                                                + "w:bottom=\"720\" w:left=\"1219\"/>"
                                                + "</w:sectPr></w:body></w:document>");

                partes.put(
                                "[Content_Types].xml",
                                inicioTipos()
                                                + tipo(
                                                                "/word/document.xml",
                                                                "application/vnd.openxmlformats-officedocument."
                                                                                + "wordprocessingml.document.main+xml")
                                                + "</Types>");

                partes.put(
                                "_rels/.rels",
                                inicioRelaciones()
                                                + relacion(
                                                                "rId1",
                                                                "officeDocument",
                                                                "word/document.xml")
                                                + "</Relationships>");

                partes.put(
                                "word/document.xml",
                                documento.toString());

                return zip(partes);
        }

        private static String parrafo(
                        String valor,
                        boolean negrita) {

                StringBuilder parrafo = new StringBuilder(
                                "<w:p><w:r><w:rPr>"
                                                + "<w:rFonts w:ascii=\"Calibri\" w:hAnsi=\"Calibri\"/>"
                                                + "<w:sz w:val=\"20\"/>");

                if (negrita) {
                        parrafo.append("<w:b/>");
                }

                parrafo.append("</w:rPr>");

                String[] lineas = valor
                                .replace("\r\n", "\n")
                                .replace('\r', '\n')
                                .split("\n", -1);

                for (int i = 0; i < lineas.length; i++) {
                        if (i > 0) {
                                parrafo.append("<w:br/>");
                        }

                        parrafo.append("<w:t xml:space=\"preserve\">")
                                        .append(xml(lineas[i]))
                                        .append("</w:t>");
                }

                return parrafo.append("</w:r></w:p>").toString();
        }

        private static String fecha(Object valor) {
                String resultado = texto(valor);

                return resultado.matches("\\d{4}-\\d{2}-\\d{2}.*")
                                ? resultado.substring(0, 10)
                                : resultado;
        }

        private static String texto(Object valor) {

                if (valor == null) {
                        return "";
                }

                if (valor instanceof Boolean) {
                        return Boolean.TRUE.equals(valor)
                                        ? "Sí"
                                        : "No";
                }

                return valor.toString();
        }

        private static String columna(int indice) {
                StringBuilder resultado = new StringBuilder();

                for (int numero = indice + 1; numero > 0; numero = (numero - 1) / 26) {

                        resultado.insert(
                                        0,
                                        (char) ('A' + (numero - 1) % 26));
                }

                return resultado.toString();
        }

        private static String xml(String valor) {
                StringBuilder limpio = new StringBuilder();

                valor.codePoints()
                                .filter(codigo -> codigo == 9
                                                || codigo == 10
                                                || codigo == 13
                                                || (codigo >= 32 && codigo <= 0xD7FF)
                                                || (codigo >= 0xE000 && codigo <= 0xFFFD)
                                                || (codigo >= 0x10000 && codigo <= 0x10FFFF))
                                .forEach(limpio::appendCodePoint);

                return limpio.toString()
                                .replace("&", "&amp;")
                                .replace("<", "&lt;")
                                .replace(">", "&gt;")
                                .replace("\"", "&quot;");
        }

        private static String inicioTipos() {
                return "<Types "
                                + "xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">"
                                + "<Default Extension=\"rels\" "
                                + "ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>"
                                + "<Default Extension=\"xml\" ContentType=\"application/xml\"/>";
        }

        private static String tipo(String ruta, String tipo) {
                return "<Override PartName=\"" + ruta
                                + "\" ContentType=\"" + tipo + "\"/>";
        }

        private static String inicioRelaciones() {
                return "<Relationships "
                                + "xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">";
        }

        private static String relacion(
                        String id,
                        String tipo,
                        String destino) {

                return "<Relationship Id=\"" + id
                                + "\" Type=\"http://schemas.openxmlformats.org/"
                                + "officeDocument/2006/relationships/" + tipo
                                + "\" Target=\"" + destino + "\"/>";
        }

        private static byte[] zip(
                        Map<String, String> partes) throws IOException {

                ByteArrayOutputStream salida = new ByteArrayOutputStream();

                try (ZipOutputStream zip = new ZipOutputStream(salida)) {
                        for (Map.Entry<String, String> parte : partes.entrySet()) {

                                zip.putNextEntry(new ZipEntry(parte.getKey()));

                                String contenido = "<?xml version=\"1.0\" encoding=\"UTF-8\" "
                                                + "standalone=\"yes\"?>"
                                                + parte.getValue();

                                zip.write(contenido.getBytes(
                                                StandardCharsets.UTF_8));

                                zip.closeEntry();
                        }
                }

                return salida.toByteArray();
        }
}