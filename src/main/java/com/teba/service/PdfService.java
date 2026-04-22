package com.teba.service;

import com.teba.model.DatosFamiliares;
import com.teba.model.Inscripcion;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Servicio que toma el PDF original como plantilla
 * y superpone los datos del alumno usando coordenadas
 * calibradas para el formato TEBAEV.
 *
 * COORDENADAS: Sistema PDFBox (origen 0,0 en esquina inferior izquierda).
 * Tamaño de página: US Letter 612 × 792 puntos.
 *
 * Si el texto no queda exactamente en el campo, ajusta los valores
 * de X e Y en los métodos escribirPagina1() / escribirPagina2().
 */
@Service
public class PdfService {

    private static final Logger log = LoggerFactory.getLogger(PdfService.class);

    @Value("${teba.pdf.output-dir:C:/sistema-teba/inscripciones}")
    private String outputDir;

    private static final DateTimeFormatter FMT_DIA_MES = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final float FONT_SIZE   = 8f;
    private static final float FONT_SMALL  = 7f;

    /**
     * Genera un PDF de calibración con cuadrícula cada 50pt y marcas cada 10pt.
     * Úsalo para identificar las coordenadas exactas de cada campo en tu plantilla.
     * Accede a: /calibrar/1  (página 1) o /calibrar/2 (página 2)
     */
    public byte[] generarCalibracion(int pagina) throws IOException {
        ClassPathResource templateResource = new ClassPathResource("templates/solicitud_template.pdf");
        try (InputStream is = templateResource.getInputStream();
             PDDocument doc = Loader.loadPDF(is.readAllBytes())) {

            PDType1Font font = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
            PDPage page = doc.getPage(pagina - 1);
            float w = page.getMediaBox().getWidth();
            float h = page.getMediaBox().getHeight();

            try (PDPageContentStream cs = new PDPageContentStream(
                    doc, page, PDPageContentStream.AppendMode.APPEND, true, true)) {

                // Líneas cada 50pt — azul claro
                cs.setStrokingColor(0.6f, 0.8f, 1.0f);
                cs.setLineWidth(0.3f);
                for (float x = 0; x <= w; x += 50) {
                    cs.moveTo(x, 0); cs.lineTo(x, h); cs.stroke();
                }
                for (float y = 0; y <= h; y += 50) {
                    cs.moveTo(0, y); cs.lineTo(w, y); cs.stroke();
                }

                // Líneas cada 10pt — gris muy tenue
                cs.setStrokingColor(0.85f, 0.85f, 0.85f);
                cs.setLineWidth(0.15f);
                for (float x = 0; x <= w; x += 10) {
                    if (x % 50 != 0) { cs.moveTo(x, 0); cs.lineTo(x, h); cs.stroke(); }
                }
                for (float y = 0; y <= h; y += 10) {
                    if (y % 50 != 0) { cs.moveTo(0, y); cs.lineTo(w, y); cs.stroke(); }
                }

                // Etiquetas de coordenadas cada 50pt — rojo
                cs.setNonStrokingColor(0.8f, 0f, 0f);
                for (float x = 50; x < w; x += 50) {
                    for (float y = 50; y < h; y += 50) {
                        cs.beginText();
                        cs.setFont(font, 5f);
                        cs.newLineAtOffset(x + 1, y + 1);
                        cs.showText((int)x + "," + (int)y);
                        cs.endText();
                    }
                }
            }

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            doc.save(baos);
            return baos.toByteArray();
        }
    }

    /**
     * Genera el PDF y lo devuelve como array de bytes (para descarga web).
     */
    public byte[] generarPdfBytes(Inscripcion ins) throws IOException {
        ClassPathResource templateResource = new ClassPathResource("templates/solicitud_template.pdf");
        try (InputStream is = templateResource.getInputStream();
             PDDocument doc = Loader.loadPDF(is.readAllBytes())) {

            PDType1Font font     = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
            PDType1Font fontBold = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);

            PDPage page1 = doc.getPage(0);
            try (PDPageContentStream cs = new PDPageContentStream(
                    doc, page1, PDPageContentStream.AppendMode.APPEND, true, true)) {
                escribirPagina1(cs, ins, font, fontBold);
            }
            if (doc.getNumberOfPages() > 1) {
                PDPage page2 = doc.getPage(1);
                try (PDPageContentStream cs = new PDPageContentStream(
                        doc, page2, PDPageContentStream.AppendMode.APPEND, true, true)) {
                    escribirPagina2(cs, ins, font, fontBold);
                }
            }
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            doc.save(baos);
            return baos.toByteArray();
        }
    }

    /**
     * Genera el PDF llenado a partir de la plantilla y lo guarda en disco.
     *   outputDir/[Semestre]o/[Grupo]/NombreCompleto_Sem_Grupo.pdf
     *
     * @return ruta absoluta del archivo generado
     */
    public String generarPdf(Inscripcion ins) throws IOException {
        ClassPathResource templateResource = new ClassPathResource("templates/solicitud_template.pdf");

        try (InputStream is = templateResource.getInputStream();
             PDDocument doc = Loader.loadPDF(is.readAllBytes())) {

            PDType1Font font      = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
            PDType1Font fontBold  = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);

            // ── Página 1 ──────────────────────────────────────────────
            PDPage page1 = doc.getPage(0);
            try (PDPageContentStream cs = new PDPageContentStream(
                    doc, page1, PDPageContentStream.AppendMode.APPEND, true, true)) {
                escribirPagina1(cs, ins, font, fontBold);
            }

            // ── Página 2 ──────────────────────────────────────────────
            if (doc.getNumberOfPages() > 1) {
                PDPage page2 = doc.getPage(1);
                try (PDPageContentStream cs = new PDPageContentStream(
                        doc, page2, PDPageContentStream.AppendMode.APPEND, true, true)) {
                    escribirPagina2(cs, ins, font, fontBold);
                }
            }

            // ── Guardar ───────────────────────────────────────────────
            String ruta = buildOutputPath(ins);
            File file = new File(ruta);
            file.getParentFile().mkdirs();
            doc.save(file);
            log.info("PDF generado: {}", ruta);
            return ruta;
        }
    }

    // ════════════════════════════════════════════════════════════════
    //  CONVERSIÓN: coordenadas en mm → puntos PDFBox
    //  x_pt = x_mm * 2.8346
    //  y_pt = 792 - (y_mm * 2.8346)   [origen inferior-izquierdo]
    // ════════════════════════════════════════════════════════════════
    private static float x(double mm) { return (float)(mm * 2.8346); }
    private static float y(double mm) { return (float)(792 - mm * 2.8346); }

    // ════════════════════════════════════════════════════════════════
    //  PÁGINA 1
    // ════════════════════════════════════════════════════════════════
    private void escribirPagina1(PDPageContentStream cs, Inscripcion i,
                                  PDType1Font font, PDType1Font bold) throws IOException {

        // ── Encabezado ──────────────────────────────────────────────
        // nombrePlantel: x=27.69 → fin≈129.65  ancho≈101mm
        escribirEnCampo(cs, font, FONT_SIZE, x(27.69), y(43.74), i.getNombrePlantel(), 100.0);
        // claveTurno: x=129.65 → fin≈210mm  ancho≈80mm
        escribirEnCampo(cs, font, FONT_SIZE, x(129.65), y(44.27), i.getClavePlantel() + "  " + nvl(i.getTurno()), 78.0);
        // localidad: x=27.87 → fin≈129mm  ancho≈100mm
        escribirEnCampo(cs, font, FONT_SIZE, x(27.87), y(53.80), "Nuevo Ixcatlán, Playa Vicente", 100.0);
        // folioArancel: x=129.65 → fin≈210mm  ancho≈78mm
        // Usa el folio general si está lleno, si no el de 1°
        String folioGeneral = (i.getFolioArancelGeneral() != null && !i.getFolioArancelGeneral().isBlank())
            ? i.getFolioArancelGeneral() : nvl(i.getFolioArancel());
        escribirEnCampo(cs, font, FONT_SIZE, x(127.71), y(54.50), folioGeneral, 78.0);

        // Folios de arancel por semestre (escribe el texto en cada casilla)
        double[][] folioCoords = {
            {139.35, 58.91}, {138.64, 62.79}, {140.05, 66.85},
            {173.57, 58.74}, {173.92, 63.32}, {174.73, 66.85}
        };
        String[] folios = {
            nvl(i.getFolioArancel()),  nvl(i.getFolioArancel2()), nvl(i.getFolioArancel3()),
            nvl(i.getFolioArancel4()), nvl(i.getFolioArancel5()), nvl(i.getFolioArancel6())
        };
        for (int f = 0; f < 6; f++) {
            if (!folios[f].isBlank())
                escribir(cs, font, FONT_SMALL, x(folioCoords[f][0]), y(folioCoords[f][1]), folios[f]);
        }

        // Semestre a cursar — solo marca el check en la sección de Telebachillerato
        if (i.getSemestreACursar() != null) {
            double[][] semCoords = {
                {28.93, 178.60}, {37.78, 178.60}, {48.58, 178.60},
                {51.92, 178.60}, {59.59, 178.60}, {66.50, 178.60}
            };
            int idx = i.getSemestreACursar() - 1;
            if (idx >= 0 && idx < semCoords.length) {
                marcarCheck(cs, font, true, x(semCoords[idx][0]), y(semCoords[idx][1]));
            }
        }

        // Fecha solicitud
        if (i.getFecha() != null) {
            String[] f = i.getFecha().format(FMT_DIA_MES).split("/");
            escribir(cs, font, FONT_SIZE, x(37.22), y(66.68), f[0]);
            escribir(cs, font, FONT_SIZE, x(48.33), y(67.20), f[1]);
            escribir(cs, font, FONT_SIZE, x(62.74), y(66.85), f[2]);
        }
        escribir(cs, font, FONT_SIZE, x(82.02), y(65.79), nvl(i.getAnioEscolar()));

        // ── Datos del solicitante ────────────────────────────────────
        // nombres: x=41.44 → fin≈106.50  ancho≈65mm
        escribirEnCampo(cs, bold, FONT_SIZE, x(41.44),  y(84.72), nvl(i.getNombres()), 63.0);
        // apellidoPaterno: x=106.50 → fin≈152.29  ancho≈46mm
        escribirEnCampo(cs, bold, FONT_SIZE, x(106.50), y(84.42), nvl(i.getPrimerApellido()), 44.0);
        // apellidoMaterno: x=152.29 → fin≈210mm  ancho≈56mm
        escribirEnCampo(cs, bold, FONT_SIZE, x(152.29), y(84.94), nvl(i.getSegundoApellido()), 54.0);

        // Nacimiento
        // localidadNac: x=30.04 → fin≈68.17  ancho≈38mm
        escribirEnCampo(cs, font, FONT_SIZE, x(30.04),  y(97.14), nvl(i.getLocalidadNacimiento()), 36.0);
        // municipioNac: x=68.17 → fin≈100.70  ancho≈32mm
        escribirEnCampo(cs, font, FONT_SIZE, x(68.17),  y(97.55), nvl(i.getMunicipioNacimiento()), 30.0);
        // estadoNac: x=100.70 → fin≈133.44  ancho≈32mm
        escribirEnCampo(cs, font, FONT_SIZE, x(100.70), y(97.14), nvl(i.getEstadoNacimiento()), 30.0);
        if (i.getFechaNacimiento() != null) {
            String[] fn = i.getFechaNacimiento().format(FMT_DIA_MES).split("/");
            escribir(cs, font, FONT_SIZE, x(133.44), y(97.55), fn[0]);
            escribir(cs, font, FONT_SIZE, x(145.66), y(97.55), fn[1]);
            escribir(cs, font, FONT_SIZE, x(153.46), y(97.55), fn[2]);
        }
        // Nacionalidad
        marcarCheck(cs, font, "MEX".equals(i.getNacionalidad()),                                 x(167.66), y(97.84));
        marcarCheck(cs, font, !"MEX".equals(i.getNacionalidad()) && i.getNacionalidad() != null, x(178.45), y(97.84));
        // Sexo
        marcarCheck(cs, font, "MASC".equals(i.getSexo()), x(189.45), y(97.84));
        marcarCheck(cs, font, "FEM".equals(i.getSexo()),  x(199.87), y(97.84));

        // Tipo sangre / Lengua materna / CURP
        // tipoSangre: x=46.21 → fin≈89.92  ancho≈43mm
        escribirEnCampo(cs, font, FONT_SMALL, x(46.21),  y(103.56), nvl(i.getTipoSangre()), 41.0);
        // lenguaMaterna: x=89.92 → fin≈137.99  ancho≈48mm
        escribirEnCampo(cs, font, FONT_SMALL, x(89.92),  y(103.77), nvl(i.getLenguaMaterna()), 46.0);
        // curp: x=137.99 → fin≈210mm  ancho≈70mm
        escribirEnCampo(cs, font, FONT_SMALL, x(137.99), y(103.97), nvl(i.getCurp()), 68.0);

        // Domicilio
        // domicilio: x=29.63 → fin≈69.20  ancho≈39mm
        escribirEnCampo(cs, font, FONT_SIZE, x(29.63),  y(112.46), nvl(i.getDomicilio()), 37.0);
        // colonia: x=69.20 → fin≈104.22  ancho≈35mm
        escribirEnCampo(cs, font, FONT_SIZE, x(69.20),  y(112.88), nvl(i.getColonia()), 33.0);
        // localidadDom: x=104.22 → fin≈145.45  ancho≈41mm
        escribirEnCampo(cs, font, FONT_SIZE, x(104.22), y(112.67), nvl(i.getLocalidadDomicilio()), 39.0);
        // municipioDom: x=145.45 → fin≈180.68  ancho≈35mm
        escribirEnCampo(cs, font, FONT_SIZE, x(145.45), y(112.88), nvl(i.getMunicipioDomicilio()), 33.0);
        // cp: x=180.68 → fin≈210mm  ancho≈28mm
        escribirEnCampo(cs, font, FONT_SIZE, x(180.68), y(112.67), nvl(i.getCodigoPostal()), 26.0);

        // Teléfono / Correo
        // telefono: x=53.66 → fin≈126.18  ancho≈72mm
        escribirEnCampo(cs, font, FONT_SIZE, x(53.66),  y(119.09), nvl(i.getTelefono()), 70.0);
        // correo: x=126.18 → fin≈210mm  ancho≈82mm
        escribirEnCampo(cs, font, FONT_SIZE, x(126.18), y(119.30), nvl(i.getCorreoElectronico()), 80.0);

        // ── Datos de Secundaria ──────────────────────────────────────
        // plantelSec: x=25.44 → fin≈103.98  ancho≈78mm
        escribirEnCampo(cs, font, FONT_SIZE, x(25.44),  y(134.62), nvl(i.getPlantelSecundaria()), 76.0);
        // localidadSec: x=103.98 → fin≈178.87  ancho≈74mm
        escribirEnCampo(cs, font, FONT_SIZE, x(103.98), y(134.01), nvl(i.getLocalidadSecundaria()), 72.0);

        if (i.getFechaConclusionSec() != null)
            escribir(cs, font, FONT_SMALL, x(178.87), y(148.44),
                    i.getFechaConclusionSec().format(FMT_DIA_MES));

        marcarCheck(cs, font, "CON_CERT".equals(i.getTipoAlumno()),       x(35.28),  y(150.11));
        marcarCheck(cs, font, "FALTA_CERT".equals(i.getTipoAlumno()),     x(59.70),  y(150.11));
        marcarCheck(cs, font, "ESCOLARIZADA".equals(i.getModalidadSec()), x(82.47),  y(150.11));
        marcarCheck(cs, font, "IVEA".equals(i.getModalidadSec()),         x(97.05),  y(150.11));
        marcarCheck(cs, font, "MAT".equals(i.getTurnoSec()),              x(106.87), y(150.11));
        marcarCheck(cs, font, "VESP".equals(i.getTurnoSec()),             x(116.91), y(150.11));
        marcarCheck(cs, font, "NOCT".equals(i.getTurnoSec()),             x(128.35), y(150.11));
        marcarCheck(cs, font, "ABIERTO".equals(i.getTurnoSec()),          x(142.39), y(150.11));
        marcarCheck(cs, font, "SEV".equals(i.getDependenciaSec()),        x(154.48), y(150.11));
        marcarCheck(cs, font, "SEP".equals(i.getDependenciaSec()),        x(162.22), y(150.11));
        marcarCheck(cs, font, "OTRO".equals(i.getDependenciaSec()),       x(172.07), y(150.11));

        // ── Datos de Telebachillerato ────────────────────────────────
        // plantelTele: X=26.28 Y=165.81 — ancho 48mm para no chocar con fecha
        escribirMultilinea(cs, font, FONT_SIZE, x(26.28), y(165.81), nvl(i.getPlantelProcedencia()), 48.0, 1, 7f);
        // claveTele: x=104.39 → fin≈136.54  ancho≈32mm
        escribirEnCampo(cs, font, FONT_SIZE, x(104.39), y(165.39), nvl(i.getClaveProcedencia()), 30.0);
        // localidadTele: x=136.54 → fin≈210mm  ancho≈72mm
        escribirEnCampo(cs, font, FONT_SIZE, x(136.54), y(165.32), "Nuevo Ixcatlán, Playa Vicente", 70.0);

        // fechaConclusionTele: X=76.73 Y=165.10
        if (i.getFechaConclusionTele() != null)
            escribir(cs, font, FONT_SMALL, x(76.73), y(165.10),
                    i.getFechaConclusionTele().format(FMT_DIA_MES));

        // Grupo CFFE
        if (i.getGrupoCffe() != null) {
            double[] xCffe = {75.89, 83.23, 90.68, 97.80};
            int idx = i.getGrupoCffe() - 1;
            if (idx >= 0 && idx < xCffe.length)
                marcarCheck(cs, font, true, x(xCffe[idx]), y(178.60));
        }

        // Grupo A-G
        if (i.getGrupo() != null) {
            String[] grupos = {"A","B","C","D","E","F","G"};
            double[] xGrupo = {114.53, 121.77, 129.32, 136.56, 143.68, 151.24, 158.47};
            for (int g = 0; g < grupos.length; g++) {
                if (grupos[g].equals(i.getGrupo()))
                    marcarCheck(cs, font, true, x(xGrupo[g]), y(178.60));
            }
        }

        // Tipo alumno Telebachillerato
        marcarCheck(cs, font, "REGULAR".equals(i.getTipoAlumnoTele()),   x(47.82),  y(194.58));
        marcarCheck(cs, font, "IRREGULAR".equals(i.getTipoAlumnoTele()), x(78.91),  y(196.66));
        marcarCheck(cs, font, "REPETIDOR".equals(i.getTipoAlumnoTele()), x(141.52), y(195.98));

        if ("IRREGULAR".equals(i.getTipoAlumnoTele()))
            escribir(cs, font, FONT_SMALL, x(90.25), y(185.83), nvl(i.getMateriasIrregular()));
        if ("REPETIDOR".equals(i.getTipoAlumnoTele()))
            escribir(cs, font, FONT_SMALL, x(151.67), y(185.62), nvl(i.getMateriasRepetidor()));

        // ── Datos de la Madre ────────────────────────────────────────
        escribirDatosMadre(cs, font, bold, i.getDatosMadre());
    }

    private void escribirDatosMadre(PDPageContentStream cs, PDType1Font font,
                                     PDType1Font bold, DatosFamiliares d) throws IOException {
        if (d == null) return;
        // nombre: x=26.86 → fin≈86.69  ancho≈60mm
        escribirEnCampo(cs, bold, FONT_SIZE, x(26.86), y(220.02), nvl(d.getNombre()), 58.0);
        // curp: x=86.69 → fin≈128.40  ancho≈42mm
        escribirEnCampo(cs, font, FONT_SIZE, x(86.69), y(219.41), nvl(d.getCurp()), 40.0);
        if (d.getFechaNacimiento() != null) {
            String[] fn = d.getFechaNacimiento().format(FMT_DIA_MES).split("/");
            escribir(cs, font, FONT_SIZE, x(128.40), y(219.62), fn[0] + "/" + fn[1] + "/" + fn[2]);
        }
        marcarCheck(cs, font, "MASC".equals(d.getSexo()),               x(164.41), y(221.23));
        marcarCheck(cs, font, "FEM".equals(d.getSexo()),                 x(176.61), y(221.23));
        marcarCheck(cs, font, Boolean.TRUE.equals(d.getEsTutor()),       x(187.62), y(221.23));
        marcarCheck(cs, font, Boolean.FALSE.equals(d.getEsTutor()),      x(198.74), y(221.23));

        // estadoCivil: x=26.05 → fin≈47.01  ancho≈21mm
        escribirEnCampo(cs, font, FONT_SIZE, x(26.05),  y(230.80), nvl(d.getEstadoCivil()), 19.0);
        // domicilio: x=47.01 → fin≈86.48  ancho≈39mm
        escribirEnCampo(cs, font, FONT_SIZE, x(47.01),  y(230.80), nvl(d.getDomicilio()), 37.0);
        // localidad: x=86.48 → fin≈129.62  ancho≈43mm
        escribirEnCampo(cs, font, FONT_SIZE, x(86.48),  y(231.00), nvl(d.getLocalidad()), 41.0);
        // entidad: x=129.62 → fin≈158.92  ancho≈29mm
        escribirEnCampo(cs, font, FONT_SIZE, x(129.62), y(230.60), nvl(d.getEntidadFed()), 27.0);
        // telefono: x=158.92 → fin≈183.75  ancho≈25mm
        escribirEnCampo(cs, font, FONT_SIZE, x(158.92), y(230.39), nvl(d.getTelefono()), 23.0);
        // cp: x=183.75 → fin≈210mm  ancho≈25mm
        escribirEnCampo(cs, font, FONT_SIZE, x(183.75), y(230.60), nvl(d.getCodigoPostal()), 23.0);

        // ocupacion: x=41.71 → fin≈108.26  ancho≈66mm
        escribirEnCampo(cs, font, FONT_SIZE, x(41.71),  y(236.90), nvl(d.getOcupacion()), 64.0);
        // nivelEstudios madre: X=108.26 Y=237.10 — ancho hasta x≈138.98 = 30mm, font 7 1 línea
        escribirMultilinea(cs, font, FONT_SMALL, x(86.16), y(238.88), nvl(d.getNivelEstudios()), 50.0, 1, 7f);
        // grado: x=138.98 → fin≈164.41  ancho≈25mm
        escribirEnCampo(cs, font, FONT_SIZE, x(138.98), y(236.70), nvl(d.getGrado()), 23.0);
        marcarCheck(cs, font, Boolean.TRUE.equals(d.getSabeLeerEscribir()),  x(164.73), y(240.01));
        marcarCheck(cs, font, Boolean.FALSE.equals(d.getSabeLeerEscribir()), x(175.53), y(240.01));
    }

    // ════════════════════════════════════════════════════════════════
    //  PÁGINA 2
    // ════════════════════════════════════════════════════════════════
    private void escribirPagina2(PDPageContentStream cs, Inscripcion i,
                                  PDType1Font font, PDType1Font bold) throws IOException {

        // ── Datos del Padre ──────────────────────────────────────────
        escribirDatosPadre(cs, font, bold, i.getDatosPadre());

        // ── Datos del Tutor ──────────────────────────────────────────
        // Escribe siempre que haya datos — sea madre, padre o tercero
        DatosFamiliares tutor = i.getDatosTutor();
        if (tutor != null && tutor.tienesDatos())
            escribirDatosTutor(cs, font, bold, tutor);

        // ── Documentos ──────────────────────────────────────────────
        marcarCheck(cs, font, i.isDocActaNacimiento(),        x(27.91), y(122.50));
        marcarCheck(cs, font, i.isDocCartaBuenaConducta(),    x(27.91), y(126.60));
        marcarCheck(cs, font, i.isDocCurp(),                  x(27.91), y(130.56));
        marcarCheck(cs, font, i.isDocConstanciaLegalizada(),  x(27.91), y(134.38));
        marcarCheck(cs, font, i.isDocCertificadoSecundaria(), x(118.19), y(123.05));
        marcarCheck(cs, font, i.isDocFotografias(),           x(118.19), y(127.07));
        marcarCheck(cs, font, i.isDocCartaResponsiva(),       x(118.19), y(130.90));
        marcarCheck(cs, font, i.getDocOtros() != null && !i.getDocOtros().isBlank(), x(117.80), y(134.90));
        if (i.getDocOtros() != null && !i.getDocOtros().isBlank())
            escribir(cs, font, FONT_SMALL, x(131.27), y(134.25), i.getDocOtros());

        // ── Becas ────────────────────────────────────────────────────
        marcarCheck(cs, font, i.isBecaBenitoJuarez(), x(27.78), y(163.36));
        marcarCheck(cs, font, i.isBecaExcelencia(),   x(27.78), y(167.24));
        marcarCheck(cs, font, i.isBecaRitaCetina(),   x(27.78), y(170.76));
        marcarCheck(cs, font, i.getBecaOtra() != null && !i.getBecaOtra().isBlank(), x(28.07), y(173.96));
        if (i.getBecaOtra() != null && !i.getBecaOtra().isBlank())
            escribir(cs, font, FONT_SMALL, x(39.73), y(173.64), i.getBecaOtra());

        // ── Discapacidades ───────────────────────────────────────────
        marcarCheck(cs, font, i.isDiscAprendizaje(),  x(115.28), y(147.55));
        marcarCheck(cs, font, i.isDiscLenguaje(),     x(115.28), y(151.59));
        marcarCheck(cs, font, i.isDiscConducta(),     x(115.28), y(155.22));
        marcarCheck(cs, font, i.isDiscIntelectual(),  x(115.28), y(158.73));
        marcarCheck(cs, font, i.isDiscMotriz(),       x(115.28), y(162.15));
        marcarCheck(cs, font, i.isDiscVisual(),       x(115.28), y(165.72));
        marcarCheck(cs, font, i.isDiscAuditiva(),     x(115.28), y(169.24));
        marcarCheck(cs, font, i.isDiscPsicosocial(),  x(115.28), y(172.49));
        marcarCheck(cs, font, i.isDiscTea(),          x(115.28), y(175.80));
        marcarCheck(cs, font, i.isDiscTdah(),         x(115.28), y(179.21));
        marcarCheck(cs, font, i.getDiscOtra() != null && !i.getDiscOtra().isBlank(), x(115.18), y(185.94));
        if (i.getDiscOtra() != null && !i.getDiscOtra().isBlank())
            escribir(cs, font, FONT_SMALL, x(127.38), y(185.51), i.getDiscOtra());
    }

    private void escribirDatosPadre(PDPageContentStream cs, PDType1Font font,
                                     PDType1Font bold, DatosFamiliares d) throws IOException {
        if (d == null || !d.tienesDatos()) return;
        escribir(cs, bold, FONT_SIZE, x(26.05), y(45.55), nvl(d.getNombre()));
        escribir(cs, font, FONT_SIZE, x(86.08), y(45.55), nvl(d.getCurp()));
        if (d.getFechaNacimiento() != null) {
            String[] fn = d.getFechaNacimiento().format(FMT_DIA_MES).split("/");
            escribir(cs, font, FONT_SIZE, x(129.21), y(45.55), fn[0] + "/" + fn[1] + "/" + fn[2]);
        }
        marcarCheck(cs, font, "MASC".equals(d.getSexo()),               x(164.62), y(46.84));
        marcarCheck(cs, font, "FEM".equals(d.getSexo()),                 x(175.74), y(46.84));
        marcarCheck(cs, font, Boolean.TRUE.equals(d.getEsTutor()),       x(187.83), y(46.84));
        marcarCheck(cs, font, Boolean.FALSE.equals(d.getEsTutor()),      x(198.84), y(46.84));

        escribirEnCampo(cs, font, FONT_SIZE, x(26.45),  y(56.12), nvl(d.getEstadoCivil()), 18.0);
        escribirEnCampo(cs, font, FONT_SIZE, x(46.40),  y(56.12), nvl(d.getDomicilio()), 38.0);
        escribirEnCampo(cs, font, FONT_SIZE, x(86.28),  y(55.72), nvl(d.getLocalidad()), 41.0);
        escribirEnCampo(cs, font, FONT_SIZE, x(129.42), y(55.92), nvl(d.getEntidadFed()), 27.0);
        escribirEnCampo(cs, font, FONT_SIZE, x(159.33), y(56.33), nvl(d.getTelefono()), 24.0);
        escribirEnCampo(cs, font, FONT_SIZE, x(186.14), y(55.72), nvl(d.getCodigoPostal()), 22.0);

        escribir(cs, font, FONT_SIZE, x(41.92),  y(62.62), nvl(d.getOcupacion()));
        // nivelEstudios padre: X=87.84 Y=63.85
        escribirMultilinea(cs, font, FONT_SMALL, x(87.84), y(63.85), nvl(d.getNivelEstudios()), 50.0, 1, 7f);
        escribir(cs, font, FONT_SIZE, x(138.78), y(61.82), nvl(d.getGrado()));
        marcarCheck(cs, font, Boolean.TRUE.equals(d.getSabeLeerEscribir()),  x(164.84), y(64.86));
        marcarCheck(cs, font, Boolean.FALSE.equals(d.getSabeLeerEscribir()), x(175.73), y(64.86));
    }

    private void escribirDatosTutor(PDPageContentStream cs, PDType1Font font,
                                     PDType1Font bold, DatosFamiliares d) throws IOException {
        if (d == null || !d.tienesDatos()) return;
        escribir(cs, bold, FONT_SIZE, x(26.05), y(83.98), nvl(d.getNombre()));
        escribir(cs, font, FONT_SIZE, x(85.67), y(84.39), nvl(d.getCurp()));
        if (d.getFechaNacimiento() != null) {
            String[] fn = d.getFechaNacimiento().format(FMT_DIA_MES).split("/");
            escribir(cs, font, FONT_SIZE, x(128.81), y(84.80), fn[0] + "/" + fn[1] + "/" + fn[2]);
        }
        marcarCheck(cs, font, "MASC".equals(d.getSexo()),               x(164.84), y(86.01));
        marcarCheck(cs, font, "FEM".equals(d.getSexo()),                 x(176.28), y(86.01));
        marcarCheck(cs, font, Boolean.TRUE.equals(d.getEsTutor()),       x(187.73), y(86.01));
        marcarCheck(cs, font, Boolean.FALSE.equals(d.getEsTutor()),      x(198.95), y(86.01));

        escribir(cs, font, FONT_SIZE, x(27.00),  y(95.17), nvl(d.getEstadoCivil()));
        escribirEnCampo(cs, font, FONT_SIZE, x(45.99), y(95.78), nvl(d.getDomicilio()), 38.0);
        escribirEnCampo(cs, font, FONT_SIZE, x(86.08), y(95.57), nvl(d.getLocalidad()), 41.0);
        escribir(cs, font, FONT_SIZE, x(129.42), y(95.37), nvl(d.getEntidadFed()));
        escribir(cs, font, FONT_SIZE, x(159.53), y(95.78), nvl(d.getTelefono()));
        escribir(cs, font, FONT_SIZE, x(183.75), y(94.96), nvl(d.getCodigoPostal()));

        escribir(cs, font, FONT_SIZE, x(41.10),  y(101.27), nvl(d.getOcupacion()));
        // nivelEstudios tutor: X=86.25 Y=103.19
        escribirMultilinea(cs, font, FONT_SMALL, x(86.25), y(103.19), nvl(d.getNivelEstudios()), 48.0, 1, 7f);
        escribir(cs, font, FONT_SIZE, x(138.78), y(101.06), nvl(d.getGrado()));
        marcarCheck(cs, font, Boolean.TRUE.equals(d.getSabeLeerEscribir()),  x(164.41), y(104.57));
        marcarCheck(cs, font, Boolean.FALSE.equals(d.getSabeLeerEscribir()), x(175.85), y(104.57));
    }

    // ════════════════════════════════════════════════════════════════
    //  Helpers compartidos
    // ════════════════════════════════════════════════════════════════

    /** Escribe texto en las coordenadas indicadas */
    private void escribir(PDPageContentStream cs, PDType1Font font, float size,
                          float x, float y, String texto) throws IOException {
        if (texto == null || texto.isBlank()) return;
        cs.beginText();
        cs.setFont(font, size);
        cs.newLineAtOffset(x, y);
        cs.showText(sanitizar(texto));
        cs.endText();
    }

    /** Dibuja una "X" pequeña para las casillas de verificación */
    private void marcarCheck(PDPageContentStream cs, PDType1Font font,
                              boolean activo, float x, float y) throws IOException {
        if (!activo) return;
        cs.beginText();
        cs.setFont(font, 8f);
        cs.newLineAtOffset(x + 1f, y + 1f);
        cs.showText("X");
        cs.endText();
    }

    /** Ruta de salida: outputDir/[Semestre]o/[Grupo]/Nombre_Sem_Grupo.pdf */
    private String buildOutputPath(Inscripcion i) {
        String sem   = i.getSemestreACursar() != null ? i.getSemestreACursar() + "o" : "SIN_SEM";
        String grupo = i.getGrupo() != null ? i.getGrupo() : "SIN_GRUPO";
        String nombre = sanitizarRuta(i.getNombreCompleto());
        String archivo = String.format("%s_%s_%s.pdf", nombre, sem, grupo);
        return outputDir + File.separator + sem + File.separator + grupo + File.separator + archivo;
    }

    private String nvl(String val) {
        return val != null ? val : "";
    }

    /** Elimina caracteres no imprimibles y reemplaza los no-ASCII básicos */
    private String sanitizar(String s) {
        return s.replaceAll("[^\u0020-\u007E\u00C0-\u00FF]", "?");
    }

    private String sanitizarRuta(String s) {
        return s.replaceAll("[^a-zA-Z0-9ÁÉÍÓÚáéíóúÑñ _-]", "").trim().replace(" ", "_");
    }

    /**
     * Escribe texto en múltiples líneas si no cabe en el ancho del campo.
     * Las líneas se escriben hacia ABAJO desde y, con interlineado de lineHeight pt.
     * @param maxWidthMm  ancho máximo del campo en mm
     * @param maxLines    máximo de líneas permitidas (0 = sin límite)
     * @param lineHeight  separación entre líneas en puntos (ej. 8f)
     */
    private void escribirMultilinea(PDPageContentStream cs, PDType1Font font, float size,
                                     float x, float y, String texto,
                                     double maxWidthMm, int maxLines, float lineHeight) throws IOException {
        if (texto == null || texto.isBlank()) return;
        float maxPt = (float)(maxWidthMm * 2.8346) - 2f;
        String s = sanitizar(texto);

        // Divide en palabras y construye líneas
        java.util.List<String> lineas = new java.util.ArrayList<>();
        String[] palabras = s.split(" ");
        StringBuilder linea = new StringBuilder();

        for (String palabra : palabras) {
            String prueba = linea.length() == 0 ? palabra : linea + " " + palabra;
            float w = font.getStringWidth(prueba) / 1000f * size;
            if (w <= maxPt) {
                linea = new StringBuilder(prueba);
            } else {
                if (linea.length() > 0) lineas.add(linea.toString());
                // Si la palabra sola es más larga que el campo, la parte por caracteres
                if (font.getStringWidth(palabra) / 1000f * size > maxPt) {
                    StringBuilder parte = new StringBuilder();
                    for (char c : palabra.toCharArray()) {
                        String p2 = parte + String.valueOf(c);
                        if (font.getStringWidth(p2) / 1000f * size <= maxPt) {
                            parte.append(c);
                        } else {
                            lineas.add(parte.toString());
                            parte = new StringBuilder(String.valueOf(c));
                        }
                    }
                    linea = parte;
                } else {
                    linea = new StringBuilder(palabra);
                }
            }
        }
        if (linea.length() > 0) lineas.add(linea.toString());

        // Escribe cada línea hacia abajo
        float yActual = y;
        for (int l = 0; l < lineas.size(); l++) {
            if (maxLines > 0 && l >= maxLines) break;
            cs.beginText();
            cs.setFont(font, size);
            cs.newLineAtOffset(x, yActual);
            cs.showText(lineas.get(l));
            cs.endText();
            yActual -= lineHeight;
        }
    }

    /**
     * Escribe texto con truncado automático al ancho del campo.
     * @param maxWidthMm ancho máximo del campo en mm (0 = sin límite)
     */
    private void escribirEnCampo(PDPageContentStream cs, PDType1Font font, float size,
                                  float x, float y, String texto, double maxWidthMm) throws IOException {
        // Usa multilinea con máximo 2 líneas y separación de 7pt
        escribirMultilinea(cs, font, size, x, y, texto, maxWidthMm, 2, 7f);
    }
}
