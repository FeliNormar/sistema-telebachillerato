package com.teba.service;

import com.teba.model.Calificacion;
import com.teba.model.CriterioEvaluacion;
import com.teba.model.Inscripcion;
import com.teba.repository.CalificacionRepository;
import com.teba.repository.CriterioRepository;
import com.teba.repository.InscripcionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional
public class CalificacionService {

    private final CalificacionRepository calRepo;
    private final CriterioRepository criterioRepo;
    private final InscripcionRepository inscRepo;

    public CalificacionService(CalificacionRepository calRepo,
                                CriterioRepository criterioRepo,
                                InscripcionRepository inscRepo) {
        this.calRepo = calRepo;
        this.criterioRepo = criterioRepo;
        this.inscRepo = inscRepo;
    }

    // ── Criterios ────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<CriterioEvaluacion> criteriosActivos() {
        return criterioRepo.findByActivoTrueOrderByOrdenAsc();
    }

    @Transactional(readOnly = true)
    public List<CriterioEvaluacion> todosCriterios() {
        return criterioRepo.findAll(
            org.springframework.data.domain.Sort.by("orden", "id"));
    }

    public CriterioEvaluacion guardarCriterio(CriterioEvaluacion c) {
        return criterioRepo.save(c);
    }

    public void eliminarCriterio(Long id) {
        criterioRepo.deleteById(id);
    }

    /** Valida que la suma de porcentajes activos sea exactamente 100 */
    @Transactional(readOnly = true)
    public int sumaPorcentajes() {
        Integer suma = criterioRepo.sumaPorcentajesActivos();
        return suma != null ? suma : 0;
    }

    /** Inicializa criterios por defecto si la tabla está vacía */
    public void inicializarCriteriosPorDefecto() {
        if (criterioRepo.count() == 0) {
            criterioRepo.saveAll(List.of(
                new CriterioEvaluacion("Examen",           20, 1),
                new CriterioEvaluacion("Tareas",           40, 2),
                new CriterioEvaluacion("Asistencias",      20, 3),
                new CriterioEvaluacion("Actividad en clase", 20, 4)
            ));
        }
    }

    // ── Calificaciones ───────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<Calificacion> calificacionesDeAlumno(Long inscripcionId) {
        return calRepo.findByInscripcionIdOrderByMateriaAscParcialAsc(inscripcionId);
    }

    /**
     * Guarda o actualiza la calificación de un alumno.
     * @param inscripcionId  ID del alumno
     * @param materia        nombre de la materia
     * @param parcial        1, 2 o 3
     * @param valores        mapa criterioId → calificación (0.0-10.0)
     * @param usuario        quien captura
     */
    public Calificacion guardarCalificacion(Long inscripcionId, String materia, int parcial,
                                             Map<Long, Double> valores, String usuario) {
        Inscripcion ins = inscRepo.findById(inscripcionId)
            .orElseThrow(() -> new IllegalArgumentException("Alumno no encontrado: " + inscripcionId));

        Calificacion cal = calRepo
            .findByInscripcionIdAndMateriaAndParcial(inscripcionId, materia, parcial)
            .orElse(new Calificacion());

        cal.setInscripcion(ins);
        cal.setMateria(materia);
        cal.setParcial(parcial);
        cal.setCapturadoPor(usuario);

        // Construir JSON de valores y calcular final
        List<CriterioEvaluacion> criterios = criterioRepo.findByActivoTrueOrderByOrdenAsc();
        StringBuilder json = new StringBuilder("{");
        double final_ = 0.0;
        for (CriterioEvaluacion c : criterios) {
            Double val = valores.getOrDefault(c.getId(), 0.0);
            if (val == null) val = 0.0;
            json.append("\"").append(c.getNombre().replace("\"", ""))
                .append("\":\"").append(String.format("%.2f", val)).append("\",");
            final_ += val * c.getPorcentaje() / 100.0;
        }
        if (json.charAt(json.length() - 1) == ',')
            json.deleteCharAt(json.length() - 1);
        json.append("}");

        cal.setValoresCriterios(json.toString());
        cal.setCalificacionFinal(Math.round(final_ * 10.0) / 10.0);

        return calRepo.save(cal);
    }

    /** Parsea el JSON de valores a un mapa nombre→valor */
    public Map<String, String> parsearValores(String json) {
        Map<String, String> map = new LinkedHashMap<>();
        if (json == null || json.isBlank()) return map;
        // Formato: {"Examen":"8.50","Tareas":"9.00"}
        String inner = json.replaceAll("[{}]", "");
        for (String par : inner.split(",")) {
            String[] kv = par.split(":");
            if (kv.length == 2) {
                String k = kv[0].replaceAll("\"", "").trim();
                String v = kv[1].replaceAll("\"", "").trim();
                map.put(k, v);
            }
        }
        return map;
    }

    @Transactional(readOnly = true)
    public List<String> materiasPorSemestre(Integer semestre) {
        return calRepo.materiasPorSemestre(semestre);
    }

    @Transactional(readOnly = true)
    public List<Calificacion> calificacionesPorSemestreYGrupo(Integer semestre, String grupo) {
        return calRepo.findBySemestreAndGrupo(semestre, grupo);
    }
}
