package com.teba.service;

import com.teba.model.Calificacion;
import com.teba.model.CriterioEvaluacion;
import com.teba.model.Inscripcion;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.*;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Genera lista de asistencia en Excel (.xlsx) con:
 *  - Logo institucional
 *  - Encabezado: escuela, semestre, grupo, ciclo escolar
 *  - Alumnos en orden alfabético
 *  - Columnas de asistencia: fechas lunes-viernes durante 6 meses
 *    agrupadas por mes (cada mes en su propia hoja)
 */
@Service
public class ExcelService {

    private static final String ESCUELA   = "Telebachillerato Nuevo Ixcatlán";
    private static final String CLAVE     = "30ETH0473K";
    private static final String MUNICIPIO = "Playa Vicente, Veracruz";
    private static final DateTimeFormatter FMT_MES  = DateTimeFormatter.ofPattern("MMMM yyyy", new Locale("es", "MX"));
    private static final DateTimeFormatter FMT_DIA  = DateTimeFormatter.ofPattern("dd/MM");

    // ─────────────────────────────────────────────────────────────────
    //  ENTRADA PRINCIPAL
    // ─────────────────────────────────────────────────────────────────

    /**
     * Genera el libro Excel con una hoja por mes (6 meses = 6 hojas).
     * Cada hoja contiene la lista de alumnos con columnas de asistencia
     * para cada día hábil (lunes-viernes) de ese mes.
     */
    public byte[] generarListaAsistencia(List<Inscripcion> alumnos,
                                          int semestre, String grupo) throws IOException {
        try (XSSFWorkbook wb = new XSSFWorkbook()) {

            // Fecha de inicio del semestre (hoy, ajustado al lunes más cercano)
            LocalDate inicio = calcularInicioSemestre();

            // Generar 6 meses (una hoja por mes)
            for (int mes = 0; mes < 6; mes++) {
                LocalDate inicioMes = inicio.plusMonths(mes).withDayOfMonth(1);
                // Ajustar al primer día del mes que sea el inicio real
                if (mes == 0) inicioMes = inicio;

                crearHojaMes(wb, alumnos, semestre, grupo, inicioMes, mes + 1);
            }

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            wb.write(baos);
            return baos.toByteArray();
        }
    }

    /**
     * Genera el libro con todos los grupos de un semestre (una hoja por grupo).
     */
    public byte[] generarListaAsistenciaPorSemestre(List<Inscripcion> alumnos,
                                                     int semestre) throws IOException {
        // Agrupar por grupo, orden alfabético dentro de cada grupo
        Map<String, List<Inscripcion>> porGrupo = alumnos.stream()
            .collect(Collectors.groupingBy(
                i -> i.getGrupo() != null ? i.getGrupo() : "SIN GRUPO",
                TreeMap::new,
                Collectors.toList()
            ));

        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            LocalDate inicio = calcularInicioSemestre();

            for (Map.Entry<String, List<Inscripcion>> entry : porGrupo.entrySet()) {
                String grupo = entry.getKey();
                List<Inscripcion> lista = entry.getValue()
                    .stream()
                    .sorted(Comparator.comparing(Inscripcion::getPrimerApellido,
                            Comparator.nullsLast(String::compareToIgnoreCase))
                        .thenComparing(Inscripcion::getNombres,
                            Comparator.nullsLast(String::compareToIgnoreCase)))
                    .collect(Collectors.toList());

                // Una hoja por mes por grupo
                for (int mes = 0; mes < 6; mes++) {
                    LocalDate inicioMes = mes == 0 ? inicio
                            : inicio.plusMonths(mes).withDayOfMonth(1);
                    crearHojaMes(wb, lista, semestre, grupo, inicioMes, mes + 1);
                }
            }

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            wb.write(baos);
            return baos.toByteArray();
        }
    }

    // ─────────────────────────────────────────────────────────────────
    //  CREAR HOJA DE UN MES
    // ─────────────────────────────────────────────────────────────────

    private void crearHojaMes(XSSFWorkbook wb, List<Inscripcion> alumnos,
                               int semestre, String grupo,
                               LocalDate inicioMes, int numMes) {

        // Nombre de la hoja: "Mes 1 - Enero 2025 - Grupo A"
        String nombreHoja = "Mes " + numMes + " - "
            + capitalizar(inicioMes.format(FMT_MES))
            + (grupo != null && !grupo.isBlank() ? " - Gr." + grupo : "");
        if (nombreHoja.length() > 31) nombreHoja = nombreHoja.substring(0, 31);

        Sheet sheet = wb.createSheet(nombreHoja);
        sheet.setDisplayGridlines(true);
        sheet.setPrintGridlines(true);

        // Días hábiles del mes
        List<LocalDate> diasHabiles = getDiasHabiles(inicioMes);

        // Anchos de columna
        sheet.setColumnWidth(0, 700);    // #
        sheet.setColumnWidth(1, 9500);   // Nombre
        sheet.setColumnWidth(2, 1800);   // Sem
        sheet.setColumnWidth(3, 1800);   // Grupo
        for (int d = 0; d < diasHabiles.size(); d++)
            sheet.setColumnWidth(4 + d, 1600);
        sheet.setColumnWidth(4 + diasHabiles.size(), 2200); // Total

        // Estilos
        Estilos e = new Estilos(wb);

        int fila = 0;

        // ── Fila 1: Logo + Título institucional ──────────────────────
        fila = crearEncabezado(wb, sheet, e, semestre, grupo, inicioMes, diasHabiles.size(), fila);

        // ── Fila encabezados de columnas ─────────────────────────────
        fila = crearEncabezadoColumnas(sheet, e, diasHabiles, fila);

        // ── Filas de alumnos ─────────────────────────────────────────
        fila = crearFilasAlumnos(sheet, e, alumnos, semestre, grupo, diasHabiles, fila);

        // ── Fila de totales ──────────────────────────────────────────
        crearFilaTotales(sheet, e, alumnos.size(), diasHabiles.size(), fila);
    }

    // ─────────────────────────────────────────────────────────────────
    //  ENCABEZADO INSTITUCIONAL
    // ─────────────────────────────────────────────────────────────────

    private int crearEncabezado(XSSFWorkbook wb, Sheet sheet, Estilos e,
                                 int semestre, String grupo, LocalDate mes,
                                 int numDias, int fila) {
        int totalCols = 4 + numDias + 1;

        // Fila 0: Logo + Nombre escuela
        Row r0 = sheet.createRow(fila++);
        r0.setHeightInPoints(40);

        // Intentar insertar logo
        try {
            ClassPathResource logo = new ClassPathResource("static/logo.png");
            if (logo.exists()) {
                try (InputStream is = logo.getInputStream()) {
                    int picIdx = wb.addPicture(is.readAllBytes(), Workbook.PICTURE_TYPE_PNG);
                    Drawing<?> drawing = sheet.createDrawingPatriarch();
                    ClientAnchor anchor = wb.getCreationHelper().createClientAnchor();
                    anchor.setCol1(0); anchor.setRow1(fila - 1);
                    anchor.setCol2(1); anchor.setRow2(fila + 1);
                    drawing.createPicture(anchor, picIdx);
                }
            }
        } catch (Exception ignored) {}

        Cell cEscuela = r0.createCell(1);
        cEscuela.setCellValue(ESCUELA);
        cEscuela.setCellStyle(e.titulo);
        sheet.addMergedRegion(new CellRangeAddress(fila - 1, fila - 1, 1, totalCols - 1));

        // Fila 1: Clave + Municipio
        Row r1 = sheet.createRow(fila++);
        r1.setHeightInPoints(16);
        Cell cClave = r1.createCell(1);
        cClave.setCellValue("Clave: " + CLAVE + "   |   " + MUNICIPIO);
        cClave.setCellStyle(e.subtitulo);
        sheet.addMergedRegion(new CellRangeAddress(fila - 1, fila - 1, 1, totalCols - 1));

        // Fila 2: Semestre, Grupo, Mes, Ciclo
        Row r2 = sheet.createRow(fila++);
        r2.setHeightInPoints(18);
        String ciclo = calcularCicloEscolar();
        String info = semestre + "° Semestre"
            + (grupo != null && !grupo.isBlank() ? "   Grupo: " + grupo : "")
            + "   |   " + capitalizar(mes.format(FMT_MES))
            + "   |   Ciclo Escolar: " + ciclo;
        Cell cInfo = r2.createCell(1);
        cInfo.setCellValue(info);
        cInfo.setCellStyle(e.infoSemestre);
        sheet.addMergedRegion(new CellRangeAddress(fila - 1, fila - 1, 1, totalCols - 1));

        // Fila vacía separadora
        sheet.createRow(fila++).setHeightInPoints(6);

        return fila;
    }

    // ─────────────────────────────────────────────────────────────────
    //  ENCABEZADO DE COLUMNAS (fechas)
    // ─────────────────────────────────────────────────────────────────

    private int crearEncabezadoColumnas(Sheet sheet, Estilos e,
                                         List<LocalDate> dias, int fila) {
        // Fila con día de semana abreviado
        Row rDia = sheet.createRow(fila++);
        rDia.setHeightInPoints(14);
        celda(rDia, 0, "#", e.colHeader);
        celda(rDia, 1, "Nombre Completo", e.colHeader);
        celda(rDia, 2, "Sem", e.colHeader);
        celda(rDia, 3, "Gpo", e.colHeader);
        for (int d = 0; d < dias.size(); d++) {
            String abrev = dias.get(d).getDayOfWeek()
                .getDisplayName(TextStyle.SHORT, new Locale("es", "MX"));
            celda(rDia, 4 + d, capitalizar(abrev), e.diaHeader);
        }
        celda(rDia, 4 + dias.size(), "Total", e.colHeader);

        // Fila con fecha dd/MM
        Row rFecha = sheet.createRow(fila++);
        rFecha.setHeightInPoints(14);
        celda(rFecha, 0, "", e.colHeader);
        celda(rFecha, 1, "", e.colHeader);
        celda(rFecha, 2, "", e.colHeader);
        celda(rFecha, 3, "", e.colHeader);
        for (int d = 0; d < dias.size(); d++)
            celda(rFecha, 4 + d, dias.get(d).format(FMT_DIA), e.fechaHeader);
        celda(rFecha, 4 + dias.size(), "", e.colHeader);

        return fila;
    }

    // ─────────────────────────────────────────────────────────────────
    //  FILAS DE ALUMNOS
    // ─────────────────────────────────────────────────────────────────

    private int crearFilasAlumnos(Sheet sheet, Estilos e,
                                   List<Inscripcion> alumnos, int semestre, String grupo,
                                   List<LocalDate> dias, int fila) {
        for (int idx = 0; idx < alumnos.size(); idx++) {
            Inscripcion ins = alumnos.get(idx);
            boolean alt = idx % 2 == 1;
            Row row = sheet.createRow(fila++);
            row.setHeightInPoints(15);

            CellStyle csData  = alt ? e.dataAlt  : e.data;
            CellStyle csAsist = alt ? e.asistAlt : e.asist;

            celda(row, 0, String.valueOf(idx + 1), csData);
            celda(row, 1, ins.getNombreCompleto(), csData);
            celda(row, 2, String.valueOf(semestre), csData);
            celda(row, 3, ins.getGrupo() != null ? ins.getGrupo() : "", csData);

            // Casillas de asistencia vacías
            for (int d = 0; d < dias.size(); d++)
                row.createCell(4 + d).setCellStyle(csAsist);

            // Columna total (fórmula COUNTA)
            int colTotal = 4 + dias.size();
            Cell cTotal = row.createCell(colTotal);
            // Fórmula: cuenta celdas no vacías en la fila
            String colInicio = columnLetra(4);
            String colFin    = columnLetra(3 + dias.size());
            cTotal.setCellFormula("COUNTA(" + colInicio + (fila) + ":" + colFin + (fila) + ")");
            cTotal.setCellStyle(e.total);
        }
        return fila;
    }

    // ─────────────────────────────────────────────────────────────────
    //  FILA DE TOTALES + RESUMEN PARCIAL
    // ─────────────────────────────────────────────────────────────────

    private void crearFilaTotales(Sheet sheet, Estilos e,
                                   int numAlumnos, int numDias, int fila) {
        // Fila separadora
        Row sep = sheet.createRow(fila++);
        sep.setHeightInPoints(4);

        // Fila: TOTAL ASISTENCIAS POR DÍA
        Row rowDia = sheet.createRow(fila++);
        rowDia.setHeightInPoints(16);
        celda(rowDia, 0, "", e.totalHeader);
        celda(rowDia, 1, "TOTAL ASISTENCIAS POR DÍA", e.totalHeader);
        celda(rowDia, 2, "", e.totalHeader);
        celda(rowDia, 3, "", e.totalHeader);

        int primeraFilaDatos = fila - numAlumnos - 2; // ajuste por sep + esta fila
        for (int d = 0; d < numDias; d++) {
            String col = columnLetra(4 + d);
            Cell c = rowDia.createCell(4 + d);
            c.setCellFormula("COUNTA(" + col + primeraFilaDatos + ":" + col + (fila - 3) + ")");
            c.setCellStyle(e.totalHeader);
        }
        celda(rowDia, 4 + numDias, "", e.totalHeader);

        // Fila: RESUMEN DEL MES (días hábiles totales vs asistencias)
        Row rowRes = sheet.createRow(fila++);
        rowRes.setHeightInPoints(16);
        celda(rowRes, 0, "", e.resumenHeader);
        // Texto: "Días hábiles del mes: XX"
        Cell cRes = rowRes.createCell(1);
        cRes.setCellValue("Días hábiles del mes: " + numDias
            + "   |   Completa el registro de asistencias diariamente (A=Asistió, F=Falta, R=Retardo)");
        cRes.setCellStyle(e.resumenHeader);
        sheet.addMergedRegion(new CellRangeAddress(fila - 1, fila - 1, 1, 4 + numDias));

        // Fila: % ASISTENCIA POR ALUMNO
        Row rowPct = sheet.createRow(fila++);
        rowPct.setHeightInPoints(16);
        celda(rowPct, 0, "", e.pctHeader);
        celda(rowPct, 1, "% ASISTENCIA (Total/Días hábiles × 100)", e.pctHeader);
        celda(rowPct, 2, "", e.pctHeader);
        celda(rowPct, 3, "", e.pctHeader);
        for (int d = 0; d < numDias; d++)
            celda(rowPct, 4 + d, "", e.pctHeader);

        // Columna de % por alumno — referencia a la columna Total de cada alumno
        int colTotal = 4 + numDias;
        String colTotalLetra = columnLetra(colTotal);
        for (int idx = 0; idx < numAlumnos; idx++) {
            int filaAlumno = primeraFilaDatos + idx;
            Cell cPct = rowPct.createCell(colTotal);
            // Fórmula: =ROUND(E{fila}/numDias*100,1)&"%"  — usamos valor numérico
            // Ponemos la fórmula en la misma fila del alumno, columna % (colTotal+1)
            // En realidad agregamos columna extra de %
            break; // solo necesitamos la fila de encabezado aquí
        }
        // Agregar columna % a cada fila de alumno
        int colPct = colTotal + 1;
        sheet.setColumnWidth(colPct, 2000);
        // Encabezado % en fila de días y fechas (retroactivo — no podemos, ya se crearon)
        // Lo dejamos como nota en la fila resumen

        celda(rowPct, colTotal, "% Asist.", e.pctHeader);
        // Rellenar % por alumno
        for (int idx = 0; idx < numAlumnos; idx++) {
            int filaAlumno = primeraFilaDatos + idx;
            Row rowAlumno = sheet.getRow(filaAlumno);
            if (rowAlumno == null) continue;
            Cell cPct = rowAlumno.createCell(colPct);
            // =ROUND(Total/numDias*100,1)
            cPct.setCellFormula("ROUND(" + colTotalLetra + filaAlumno + "/" + numDias + "*100,1)");
            cPct.setCellStyle(e.pctCell);
        }
    }

    // ─────────────────────────────────────────────────────────────────
    //  UTILIDADES
    // ─────────────────────────────────────────────────────────────────

    /** Días hábiles (lun-vie) del mes de la fecha dada */
    private List<LocalDate> getDiasHabiles(LocalDate inicio) {
        List<LocalDate> dias = new ArrayList<>();
        // Primer día del mes
        LocalDate dia = inicio.withDayOfMonth(1);
        // Si inicio es posterior al 1, empezar desde inicio
        if (inicio.getDayOfMonth() > 1) dia = inicio;
        LocalDate fin = inicio.withDayOfMonth(inicio.lengthOfMonth());
        while (!dia.isAfter(fin)) {
            DayOfWeek dow = dia.getDayOfWeek();
            if (dow != DayOfWeek.SATURDAY && dow != DayOfWeek.SUNDAY)
                dias.add(dia);
            dia = dia.plusDays(1);
        }
        return dias;
    }

    /** Calcula el inicio del semestre: primer lunes del mes actual o del mes de inicio de ciclo */
    private LocalDate calcularInicioSemestre() {
        LocalDate hoy = LocalDate.now();
        int mes = hoy.getMonthValue();
        // Semestres: Ago-Ene (meses 8-1) y Feb-Jul (meses 2-7)
        int mesInicio = (mes >= 8) ? 8 : 2;
        LocalDate inicio = LocalDate.of(hoy.getYear(), mesInicio, 1);
        // Si el mes de inicio ya pasó este año pero estamos en enero, ajustar año
        if (mesInicio == 8 && mes < 8) inicio = inicio.minusYears(1);
        // Avanzar al primer lunes
        while (inicio.getDayOfWeek() != DayOfWeek.MONDAY)
            inicio = inicio.plusDays(1);
        return inicio;
    }

    /** Ciclo escolar: "2024-2025" */
    private String calcularCicloEscolar() {
        LocalDate hoy = LocalDate.now();
        int anio = hoy.getMonthValue() >= 8 ? hoy.getYear() : hoy.getYear() - 1;
        return anio + "-" + (anio + 1);
    }

    /** Convierte índice de columna (0-based) a letra Excel: 0→A, 4→E */
    private String columnLetra(int col) {
        StringBuilder sb = new StringBuilder();
        col++;
        while (col > 0) {
            col--;
            sb.insert(0, (char)('A' + col % 26));
            col /= 26;
        }
        return sb.toString();
    }

    private String capitalizar(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    private void celda(Row row, int col, String value, CellStyle style) {
        Cell c = row.createCell(col);
        c.setCellValue(value != null ? value : "");
        c.setCellStyle(style);
    }

    // ─────────────────────────────────────────────────────────────────
    //  ESTILOS
    // ─────────────────────────────────────────────────────────────────

    private static class Estilos {
        CellStyle titulo, subtitulo, infoSemestre;
        CellStyle colHeader, diaHeader, fechaHeader;
        CellStyle data, dataAlt, asist, asistAlt, total, totalHeader;
        CellStyle resumenHeader, pctHeader, pctCell;

        // Colores TEBAEV
        private static final byte[] GUINDA      = {(byte)0x7a, (byte)0x15, (byte)0x35}; // #7a1535
        private static final byte[] GUINDA_CLARO= {(byte)0xb5, (byte)0x4a, (byte)0x6e}; // #b54a6e
        private static final byte[] DORADO      = {(byte)0xc4, (byte)0x97, (byte)0x3a}; // #c4973a
        private static final byte[] DORADO_CLARO= {(byte)0xf5, (byte)0xe6, (byte)0xc0}; // #f5e6c0
        private static final byte[] CREMA       = {(byte)0xfd, (byte)0xf5, (byte)0xf7}; // #fdf5f7

        Estilos(XSSFWorkbook wb) {
            // Fuentes
            XSSFFont fTitulo = wb.createFont();
            fTitulo.setBold(true); fTitulo.setFontHeightInPoints((short)14);
            fTitulo.setColor(new XSSFColor(GUINDA, null));

            XSSFFont fSub = wb.createFont();
            fSub.setFontHeightInPoints((short)10);
            fSub.setColor(IndexedColors.GREY_50_PERCENT.getIndex());

            XSSFFont fInfo = wb.createFont();
            fInfo.setBold(true); fInfo.setFontHeightInPoints((short)11);
            fInfo.setColor(new XSSFColor(GUINDA, null));

            XSSFFont fHeader = wb.createFont();
            fHeader.setBold(true); fHeader.setColor(IndexedColors.WHITE.getIndex());
            fHeader.setFontHeightInPoints((short)9);

            XSSFFont fDia = wb.createFont();
            fDia.setBold(true); fDia.setColor(IndexedColors.WHITE.getIndex());
            fDia.setFontHeightInPoints((short)8);

            XSSFFont fData = wb.createFont();
            fData.setFontHeightInPoints((short)9);

            XSSFFont fTotal = wb.createFont();
            fTotal.setBold(true); fTotal.setFontHeightInPoints((short)9);
            fTotal.setColor(IndexedColors.WHITE.getIndex());

            XSSFFont fPct = wb.createFont();
            fPct.setBold(true); fPct.setFontHeightInPoints((short)9);
            fPct.setColor(new XSSFColor(GUINDA, null));

            // Título
            XSSFCellStyle csTitulo = wb.createCellStyle();
            csTitulo.setFont(fTitulo);
            csTitulo.setAlignment(HorizontalAlignment.CENTER);
            csTitulo.setVerticalAlignment(VerticalAlignment.CENTER);
            titulo = csTitulo;

            // Subtítulo
            XSSFCellStyle csSub = wb.createCellStyle();
            csSub.setFont(fSub);
            csSub.setAlignment(HorizontalAlignment.CENTER);
            subtitulo = csSub;

            // Info semestre — fondo dorado claro
            XSSFCellStyle csInfo = wb.createCellStyle();
            csInfo.setFont(fInfo);
            csInfo.setAlignment(HorizontalAlignment.CENTER);
            csInfo.setFillForegroundColor(new XSSFColor(DORADO_CLARO, null));
            csInfo.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            infoSemestre = csInfo;

            // Encabezado columnas — fondo guinda
            XSSFCellStyle csColH = wb.createCellStyle();
            csColH.setFont(fHeader);
            csColH.setFillForegroundColor(new XSSFColor(GUINDA, null));
            csColH.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            csColH.setAlignment(HorizontalAlignment.CENTER);
            csColH.setVerticalAlignment(VerticalAlignment.CENTER);
            setBorder(csColH, BorderStyle.THIN);
            colHeader = csColH;

            // Encabezado días (lun-vie) — fondo guinda claro
            XSSFCellStyle csDiaH = wb.createCellStyle();
            csDiaH.setFont(fDia);
            csDiaH.setFillForegroundColor(new XSSFColor(GUINDA_CLARO, null));
            csDiaH.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            csDiaH.setAlignment(HorizontalAlignment.CENTER);
            setBorder(csDiaH, BorderStyle.THIN);
            diaHeader = csDiaH;

            // Encabezado fechas dd/MM — fondo dorado
            XSSFCellStyle csFechaH = wb.createCellStyle();
            csFechaH.setFont(fDia);
            csFechaH.setFillForegroundColor(new XSSFColor(DORADO, null));
            csFechaH.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            csFechaH.setAlignment(HorizontalAlignment.CENTER);
            setBorder(csFechaH, BorderStyle.THIN);
            fechaHeader = csFechaH;

            // Datos normales
            XSSFCellStyle csData = wb.createCellStyle();
            csData.setFont(fData);
            setBorder(csData, BorderStyle.THIN);
            data = csData;

            // Datos alternados — crema suave
            XSSFCellStyle csDataAlt = wb.createCellStyle();
            csDataAlt.setFont(fData);
            csDataAlt.setFillForegroundColor(new XSSFColor(CREMA, null));
            csDataAlt.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            setBorder(csDataAlt, BorderStyle.THIN);
            dataAlt = csDataAlt;

            // Asistencia normal
            XSSFCellStyle csAsist = wb.createCellStyle();
            csAsist.setAlignment(HorizontalAlignment.CENTER);
            setBorder(csAsist, BorderStyle.THIN);
            asist = csAsist;

            // Asistencia alternada
            XSSFCellStyle csAsistAlt = wb.createCellStyle();
            csAsistAlt.setAlignment(HorizontalAlignment.CENTER);
            csAsistAlt.setFillForegroundColor(new XSSFColor(CREMA, null));
            csAsistAlt.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            setBorder(csAsistAlt, BorderStyle.THIN);
            asistAlt = csAsistAlt;

            // Total por alumno — dorado claro
            XSSFCellStyle csTotal = wb.createCellStyle();
            csTotal.setFont(fPct);
            csTotal.setFillForegroundColor(new XSSFColor(DORADO_CLARO, null));
            csTotal.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            csTotal.setAlignment(HorizontalAlignment.CENTER);
            setBorder(csTotal, BorderStyle.THIN);
            total = csTotal;

            // Fila total general — dorado oscuro
            XSSFCellStyle csTotalH = wb.createCellStyle();
            csTotalH.setFont(fTotal);
            csTotalH.setFillForegroundColor(new XSSFColor(DORADO, null));
            csTotalH.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            csTotalH.setAlignment(HorizontalAlignment.CENTER);
            setBorder(csTotalH, BorderStyle.THIN);
            totalHeader = csTotalH;

            // Resumen del mes — dorado muy claro
            XSSFCellStyle csResumen = wb.createCellStyle();
            csResumen.setFont(fInfo);
            csResumen.setFillForegroundColor(new XSSFColor(DORADO_CLARO, null));
            csResumen.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            csResumen.setAlignment(HorizontalAlignment.LEFT);
            setBorder(csResumen, BorderStyle.THIN);
            resumenHeader = csResumen;

            // Encabezado % asistencia — guinda
            XSSFCellStyle csPctH = wb.createCellStyle();
            csPctH.setFont(fTotal);
            csPctH.setFillForegroundColor(new XSSFColor(GUINDA, null));
            csPctH.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            csPctH.setAlignment(HorizontalAlignment.CENTER);
            setBorder(csPctH, BorderStyle.THIN);
            pctHeader = csPctH;

            // Celda % por alumno — crema con texto guinda
            XSSFCellStyle csPct = wb.createCellStyle();
            csPct.setFont(fPct);
            csPct.setFillForegroundColor(new XSSFColor(DORADO_CLARO, null));
            csPct.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            csPct.setAlignment(HorizontalAlignment.CENTER);
            setBorder(csPct, BorderStyle.THIN);
            pctCell = csPct;
        }

        private void setBorder(XSSFCellStyle cs, BorderStyle bs) {
            cs.setBorderTop(bs); cs.setBorderBottom(bs);
            cs.setBorderLeft(bs); cs.setBorderRight(bs);
        }
    }

    // ─────────────────────────────────────────────────────────────────
    //  BOLETA DE CALIFICACIONES
    // ─────────────────────────────────────────────────────────────────

    public byte[] generarBoleta(List<Inscripcion> alumnos, int semestre, String grupo,
                                 List<Calificacion> calificaciones,
                                 List<CriterioEvaluacion> criterios) throws IOException {
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            Estilos e = new Estilos(wb);

            List<String> materias = calificaciones.stream()
                .map(Calificacion::getMateria)
                .distinct().sorted().collect(Collectors.toList());
            if (materias.isEmpty()) materias = List.of("Sin materias");

            // Índice: alumnoId → materia → parcial → calificación final
            Map<Long, Map<String, Map<Integer, Double>>> idx = new HashMap<>();
            for (Calificacion c : calificaciones) {
                idx.computeIfAbsent(c.getInscripcion().getId(), k -> new HashMap<>())
                   .computeIfAbsent(c.getMateria(), k -> new HashMap<>())
                   .put(c.getParcial(), c.getCalificacionFinal());
            }

            String nombreHoja = "Boleta " + semestre + "°"
                + (grupo != null && !grupo.isBlank() ? " Gr." + grupo : "");
            if (nombreHoja.length() > 31) nombreHoja = nombreHoja.substring(0, 31);
            Sheet sheet = wb.createSheet(nombreHoja);

            int fila = 0;
            int totalCols = 2 + materias.size() * 4 + 1;

            // Encabezado
            Row r0 = sheet.createRow(fila++);
            r0.setHeightInPoints(36);
            Cell cTit = r0.createCell(0);
            cTit.setCellValue(ESCUELA + " — Boleta de Calificaciones");
            cTit.setCellStyle(e.titulo);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, Math.max(totalCols - 1, 5)));

            Row r1 = sheet.createRow(fila++);
            r1.setHeightInPoints(15);
            Cell cSub = r1.createCell(0);
            cSub.setCellValue("Clave: " + CLAVE + "   |   " + MUNICIPIO
                + "   |   " + semestre + "° Semestre"
                + (grupo != null && !grupo.isBlank() ? "   Grupo: " + grupo : "")
                + "   |   Ciclo: " + calcularCicloEscolar());
            cSub.setCellStyle(e.subtitulo);
            sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, Math.max(totalCols - 1, 5)));

            Row rCrit = sheet.createRow(fila++);
            rCrit.setHeightInPoints(15);
            StringBuilder critText = new StringBuilder("Criterios: ");
            for (CriterioEvaluacion c : criterios)
                critText.append(c.getNombre()).append(" ").append(c.getPorcentaje()).append("%  |  ");
            Cell cCrit = rCrit.createCell(0);
            cCrit.setCellValue(critText.toString());
            cCrit.setCellStyle(e.infoSemestre);
            sheet.addMergedRegion(new CellRangeAddress(2, 2, 0, Math.max(totalCols - 1, 5)));

            sheet.createRow(fila++).setHeightInPoints(4);

            // Encabezado columnas
            Row rH = sheet.createRow(fila++);
            rH.setHeightInPoints(18);
            sheet.setColumnWidth(0, 600);
            sheet.setColumnWidth(1, 9000);
            celda(rH, 0, "#", e.colHeader);
            celda(rH, 1, "Nombre Completo", e.colHeader);

            int col = 2;
            for (String mat : materias) {
                Cell cMat = rH.createCell(col);
                cMat.setCellValue(mat);
                cMat.setCellStyle(e.diaHeader);
                sheet.addMergedRegion(new CellRangeAddress(fila - 1, fila - 1, col, col + 3));
                sheet.setColumnWidth(col, 2200); sheet.setColumnWidth(col+1, 2200);
                sheet.setColumnWidth(col+2, 2200); sheet.setColumnWidth(col+3, 2400);
                col += 4;
            }
            celda(rH, col, "Prom. Final", e.colHeader);
            sheet.setColumnWidth(col, 2800);

            Row rSub = sheet.createRow(fila++);
            rSub.setHeightInPoints(14);
            celda(rSub, 0, "", e.colHeader); celda(rSub, 1, "", e.colHeader);
            col = 2;
            for (int m = 0; m < materias.size(); m++) {
                celda(rSub, col, "P1", e.fechaHeader); celda(rSub, col+1, "P2", e.fechaHeader);
                celda(rSub, col+2, "P3", e.fechaHeader); celda(rSub, col+3, "Prom", e.totalHeader);
                col += 4;
            }
            celda(rSub, col, "", e.colHeader);

            int primerFilaAlumno = fila + 1;
            for (int i = 0; i < alumnos.size(); i++) {
                Inscripcion ins = alumnos.get(i);
                boolean alt = i % 2 == 1;
                Row row = sheet.createRow(fila++);
                row.setHeightInPoints(15);
                CellStyle csD = alt ? e.dataAlt : e.data;
                celda(row, 0, String.valueOf(i + 1), csD);
                celda(row, 1, ins.getNombreCompleto(), csD);

                Map<String, Map<Integer, Double>> matMap =
                    idx.getOrDefault(ins.getId(), Collections.emptyMap());
                col = 2;
                List<String> colsPromMateria = new ArrayList<>();
                for (String mat : materias) {
                    Map<Integer, Double> parcMap = matMap.getOrDefault(mat, Collections.emptyMap());
                    celdaNum(row, col,   parcMap.get(1), alt ? e.asistAlt : e.asist);
                    celdaNum(row, col+1, parcMap.get(2), alt ? e.asistAlt : e.asist);
                    celdaNum(row, col+2, parcMap.get(3), alt ? e.asistAlt : e.asist);
                    String c1 = columnLetra(col)+""+fila, c2 = columnLetra(col+1)+""+fila, c3 = columnLetra(col+2)+""+fila;
                    Cell cProm = row.createCell(col+3);
                    cProm.setCellFormula("IFERROR(AVERAGE("+c1+","+c2+","+c3+"),\"\")");
                    cProm.setCellStyle(e.total);
                    colsPromMateria.add(columnLetra(col+3)+""+fila);
                    col += 4;
                }
                Cell cFinal = row.createCell(col);
                if (!colsPromMateria.isEmpty())
                    cFinal.setCellFormula("IFERROR(AVERAGE("+String.join(",", colsPromMateria)+"),\"\")");
                cFinal.setCellStyle(e.totalHeader);
            }

            // Fila promedio del grupo
            Row rProm = sheet.createRow(fila++);
            rProm.setHeightInPoints(16);
            celda(rProm, 0, "", e.totalHeader);
            celda(rProm, 1, "PROMEDIO DEL GRUPO", e.totalHeader);
            col = 2;
            for (int m = 0; m < materias.size(); m++) {
                for (int p = 0; p < 4; p++) {
                    String colL = columnLetra(col+p);
                    Cell c = rProm.createCell(col+p);
                    c.setCellFormula("IFERROR(AVERAGE("+colL+primerFilaAlumno+":"+colL+(fila-1)+"),\"\")");
                    c.setCellStyle(e.totalHeader);
                }
                col += 4;
            }
            String colFL = columnLetra(col);
            Cell cFG = rProm.createCell(col);
            cFG.setCellFormula("IFERROR(AVERAGE("+colFL+primerFilaAlumno+":"+colFL+(fila-1)+"),\"\")");
            cFG.setCellStyle(e.totalHeader);

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            wb.write(baos);
            return baos.toByteArray();
        }
    }

    private void celdaNum(Row row, int col, Double value, CellStyle style) {
        Cell c = row.createCell(col);
        if (value != null) c.setCellValue(value);
        c.setCellStyle(style);
    }

    // ─────────────────────────────────────────────────────────────────
    //  GUARDAR EN CARPETA LOCAL
    // ─────────────────────────────────────────────────────────────────

    public Path guardarExcelLocal(byte[] bytes, int semestre, String grupo,
                                   String nombreArchivo) throws IOException {
        Path dir = Paths.get(System.getProperty("user.home"), "Downloads", "TEBA-Inscripciones",
            semestre + "o_Semestre",
            grupo != null && !grupo.isBlank() ? "Grupo_" + grupo : "Todos");
        Files.createDirectories(dir);
        Path archivo = dir.resolve(nombreArchivo);
        Files.write(archivo, bytes);
        return archivo;
    }

    public Path guardarBoletaLocal(byte[] bytes, int semestre, String grupo,
                                    String nombreArchivo) throws IOException {
        Path dir = Paths.get(System.getProperty("user.home"), "Downloads", "TEBA-Inscripciones",
            semestre + "o_Semestre", "Boletas",
            grupo != null && !grupo.isBlank() ? "Grupo_" + grupo : "General");
        Files.createDirectories(dir);
        Path archivo = dir.resolve(nombreArchivo);
        Files.write(archivo, bytes);
        return archivo;
    }
}
