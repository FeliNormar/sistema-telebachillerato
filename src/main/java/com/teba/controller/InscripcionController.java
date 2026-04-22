package com.teba.controller;

import com.teba.dto.InscripcionRequest;
import com.teba.service.ExcelService;
import com.teba.service.InscripcionService;
import com.teba.service.PdfService;
import jakarta.validation.Valid;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.List;

@Controller
public class InscripcionController {

    private final InscripcionService service;
    private final PdfService pdfService;
    private final ExcelService excelService;

    public InscripcionController(InscripcionService service, PdfService pdfService, ExcelService excelService) {
        this.service = service;
        this.pdfService = pdfService;
        this.excelService = excelService;
    }

    // ─── Login ────────────────────────────────────────────────────────
    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    // ─── Dashboard ────────────────────────────────────────────────────
    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model,
                            @RequestParam(required = false) String q) {
        model.addAttribute("inscripciones", service.buscar(q));
        model.addAttribute("total", service.totalInscripciones());
        model.addAttribute("resumen", service.resumenPorSemestre());
        model.addAttribute("q", q);
        return "dashboard";
    }

    // ─── Nueva inscripción ────────────────────────────────────────────
    @GetMapping("/inscripcion/nueva")
    public String nuevaForm(Model model) {
        model.addAttribute("request", new InscripcionRequest());
        return "inscripcion";
    }

    @PostMapping("/inscripcion/nueva")
    public String guardar(@Valid @ModelAttribute("request") InscripcionRequest req,
                          BindingResult result,
                          @AuthenticationPrincipal UserDetails user,
                          RedirectAttributes redir,
                          Model model) {
        if (result.hasErrors()) {
            return "inscripcion";
        }
        try {
            String pdfRuta = service.registrar(req, user.getUsername());
            redir.addFlashAttribute("exito",
                    "Inscripción guardada. PDF generado en: " + pdfRuta);
            return "redirect:/dashboard";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "inscripcion";
        } catch (Exception e) {
            model.addAttribute("error", "Error inesperado: " + e.getMessage());
            return "inscripcion";
        }
    }

    // ─── Ver detalle ──────────────────────────────────────────────────
    @GetMapping("/inscripcion/{id}")
    public String ver(@PathVariable Long id, Model model) {
        return service.buscarPorId(id)
                .map(ins -> { model.addAttribute("ins", ins); return "detalle"; })
                .orElse("redirect:/dashboard");
    }

    // ─── Estadísticas / Gráficas ──────────────────────────────────────
    @GetMapping("/estadisticas")
    public String estadisticas(Model model) {
        model.addAttribute("lenguas", service.lenguasIndigenas());
        List<Integer> semestres = service.semestresRegistrados();
        model.addAttribute("semestres", semestres);
        model.addAttribute("anios", service.aniosEscolaresRegistrados());
        // Mapa semestre (String) → lista de grupos, para acceso fácil en Thymeleaf
        java.util.Map<String, List<String>> gruposPorSem = new java.util.LinkedHashMap<>();
        for (Integer sem : semestres) {
            List<String> grupos = service.gruposPorSemestre(sem);
            if (grupos != null && !grupos.isEmpty()) {
                gruposPorSem.put(String.valueOf(sem), grupos);
            }
        }
        model.addAttribute("gruposPorSem", gruposPorSem);
        return "estadisticas";
    }

    // ─── Exportar Excel — todos los grupos de un semestre ────────────
    @GetMapping("/excel/asistencia/{semestre}")
    public ResponseEntity<ByteArrayResource> exportarExcel(
            @PathVariable Integer semestre,
            @RequestParam(required = false) String anio) {
        try {
            List<com.teba.model.Inscripcion> alumnos = anio != null && !anio.isBlank()
                ? service.alumnosPorSemestreYAnio(semestre, anio)
                : service.alumnosPorSemestre(semestre);
            byte[] bytes = excelService.generarListaAsistenciaPorSemestre(alumnos, semestre);
            String filename = "Lista_Asistencia_" + semestre + "Sem"
                + (anio != null ? "_" + anio.replace("/","-") : "") + ".xlsx";
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .contentLength(bytes.length)
                    .body(new ByteArrayResource(bytes));
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/excel/asistencia/{semestre}/{grupo}")
    public ResponseEntity<ByteArrayResource> exportarExcelGrupo(
            @PathVariable Integer semestre,
            @PathVariable String grupo,
            @RequestParam(required = false) String anio) {
        try {
            List<com.teba.model.Inscripcion> alumnos = anio != null && !anio.isBlank()
                ? service.alumnosPorSemestreGrupoYAnio(semestre, grupo, anio)
                : service.alumnosPorSemestreYGrupo(semestre, grupo);
            byte[] bytes = excelService.generarListaAsistencia(alumnos, semestre, grupo);
            String filename = "Lista_Asistencia_" + semestre + "Sem_Gr" + grupo
                + (anio != null ? "_" + anio.replace("/","-") : "") + ".xlsx";
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .contentLength(bytes.length)
                    .body(new ByteArrayResource(bytes));
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    // ─── Calibración PDF (solo para ajustar coordenadas) ─────────────
    @GetMapping("/calibrar/{pagina}")
    public ResponseEntity<ByteArrayResource> calibrar(@PathVariable int pagina) {
        try {
            byte[] bytes = pdfService.generarCalibracion(pagina);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"calibracion_p" + pagina + ".pdf\"")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(new ByteArrayResource(bytes));
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    // ─── Descargar PDF ────────────────────────────────────────────────
    @GetMapping("/inscripcion/{id}/pdf")
    public ResponseEntity<ByteArrayResource> descargarPdf(@PathVariable Long id) {
        return service.buscarPorId(id).map(ins -> {
            try {
                byte[] pdfBytes = pdfService.generarPdfBytes(ins);
                String nombre = ins.getNombreCompleto().replace(" ", "_") + ".pdf";
                return ResponseEntity.ok()
                        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + nombre + "\"")
                        .contentType(MediaType.APPLICATION_PDF)
                        .contentLength(pdfBytes.length)
                        .body(new ByteArrayResource(pdfBytes));
            } catch (IOException e) {
                return ResponseEntity.internalServerError().<ByteArrayResource>build();
            }
        }).orElse(ResponseEntity.notFound().build());
    }

    // ─── Eliminar ─────────────────────────────────────────────────────
    @PostMapping("/inscripcion/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes redir) {
        service.eliminar(id);
        redir.addFlashAttribute("exito", "Inscripción eliminada.");
        return "redirect:/dashboard";
    }
}
