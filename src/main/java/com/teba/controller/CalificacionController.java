package com.teba.controller;

import com.teba.model.Calificacion;
import com.teba.model.CriterioEvaluacion;
import com.teba.model.Inscripcion;
import com.teba.service.CalificacionService;
import com.teba.service.ExcelService;
import com.teba.service.InscripcionService;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.*;

@Controller
public class CalificacionController {

    private final CalificacionService calService;
    private final InscripcionService inscService;
    private final ExcelService excelService;

    public CalificacionController(CalificacionService calService,
                                   InscripcionService inscService,
                                   ExcelService excelService) {
        this.calService = calService;
        this.inscService = inscService;
        this.excelService = excelService;
    }

    // ── Criterios de evaluación ──────────────────────────────────────

    @GetMapping("/criterios")
    public String criterios(Model model) {
        model.addAttribute("criterios", calService.todosCriterios());
        model.addAttribute("suma", calService.sumaPorcentajes());
        model.addAttribute("nuevo", new CriterioEvaluacion());
        return "criterios";
    }

    @PostMapping("/criterios/guardar")
    public String guardarCriterio(@ModelAttribute CriterioEvaluacion c,
                                   RedirectAttributes redir) {
        calService.guardarCriterio(c);
        redir.addFlashAttribute("exito", "Criterio guardado.");
        return "redirect:/criterios";
    }

    @PostMapping("/criterios/{id}/eliminar")
    public String eliminarCriterio(@PathVariable Long id, RedirectAttributes redir) {
        calService.eliminarCriterio(id);
        redir.addFlashAttribute("exito", "Criterio eliminado.");
        return "redirect:/criterios";
    }

    @PostMapping("/criterios/{id}/toggle")
    public String toggleCriterio(@PathVariable Long id, RedirectAttributes redir) {
        calService.todosCriterios().stream()
            .filter(c -> c.getId().equals(id))
            .findFirst().ifPresent(c -> {
                c.setActivo(!c.isActivo());
                calService.guardarCriterio(c);
            });
        return "redirect:/criterios";
    }

    // ── Captura de calificaciones ────────────────────────────────────

    /** Formulario de captura para un alumno */
    @GetMapping("/calificaciones/{inscripcionId}")
    public String formulario(@PathVariable Long inscripcionId, Model model) {
        return inscService.buscarPorId(inscripcionId).map(ins -> {
            model.addAttribute("ins", ins);
            model.addAttribute("criterios", calService.criteriosActivos());
            model.addAttribute("calificaciones", calService.calificacionesDeAlumno(inscripcionId));
            model.addAttribute("parciales", List.of(1, 2, 3));
            return "boleta_captura";
        }).orElse("redirect:/dashboard");
    }

    /** Guardar calificaciones de un alumno */
    @PostMapping("/calificaciones/{inscripcionId}/guardar")
    public String guardar(@PathVariable Long inscripcionId,
                          @RequestParam String materia,
                          @RequestParam int parcial,
                          @RequestParam Map<String, String> params,
                          @AuthenticationPrincipal UserDetails user,
                          RedirectAttributes redir) {
        List<CriterioEvaluacion> criterios = calService.criteriosActivos();
        Map<Long, Double> valores = new HashMap<>();
        for (CriterioEvaluacion c : criterios) {
            String key = "criterio_" + c.getId();
            String val = params.get(key);
            try {
                valores.put(c.getId(), val != null ? Double.parseDouble(val) : 0.0);
            } catch (NumberFormatException e) {
                valores.put(c.getId(), 0.0);
            }
        }
        calService.guardarCalificacion(inscripcionId, materia, parcial, valores, user.getUsername());
        redir.addFlashAttribute("exito", "Calificación guardada.");
        return "redirect:/calificaciones/" + inscripcionId;
    }

    // ── Boleta Excel ─────────────────────────────────────────────────

    @GetMapping("/boleta/excel/{semestre}/{grupo}")
    public ResponseEntity<ByteArrayResource> boletaExcel(
            @PathVariable Integer semestre,
            @PathVariable String grupo) {
        try {
            List<Inscripcion> alumnos = inscService.alumnosPorSemestreYGrupo(semestre, grupo);
            List<Calificacion> cals = calService.calificacionesPorSemestreYGrupo(semestre, grupo);
            List<CriterioEvaluacion> criterios = calService.criteriosActivos();

            byte[] bytes = excelService.generarBoleta(alumnos, semestre, grupo, cals, criterios);

            // Guardar copia local
            String filename = "Boleta_" + semestre + "Sem_Grupo" + grupo + ".xlsx";
            excelService.guardarBoletaLocal(bytes, semestre, grupo, filename);

            return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType(
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .contentLength(bytes.length)
                .body(new ByteArrayResource(bytes));
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/boleta/excel/{semestre}")
    public ResponseEntity<ByteArrayResource> boletaExcelSemestre(@PathVariable Integer semestre) {
        try {
            List<Inscripcion> alumnos = inscService.alumnosPorSemestre(semestre);
            List<Calificacion> cals = calService.calificacionesPorSemestreYGrupo(semestre, null);
            List<CriterioEvaluacion> criterios = calService.criteriosActivos();

            byte[] bytes = excelService.generarBoleta(alumnos, semestre, null, cals, criterios);
            String filename = "Boleta_" + semestre + "Semestre.xlsx";
            excelService.guardarBoletaLocal(bytes, semestre, null, filename);

            return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType(
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .contentLength(bytes.length)
                .body(new ByteArrayResource(bytes));
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
