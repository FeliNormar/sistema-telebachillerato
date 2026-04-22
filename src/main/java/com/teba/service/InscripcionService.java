package com.teba.service;

import com.teba.dto.InscripcionRequest;
import com.teba.model.Inscripcion;
import com.teba.repository.InscripcionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class InscripcionService {

    private static final Logger log = LoggerFactory.getLogger(InscripcionService.class);

    private final InscripcionRepository repo;
    private final PdfService pdfService;

    public InscripcionService(InscripcionRepository repo, PdfService pdfService) {
        this.repo       = repo;
        this.pdfService = pdfService;
    }

    /**
     * Valida, persiste y genera el PDF de una inscripción.
     * @return ruta del PDF generado
     */
    public String registrar(InscripcionRequest req, String usuario) {
        // Validación de negocio: al menos uno de los padres debe tener datos
        boolean madreLlena = req.getMadreNombre() != null && !req.getMadreNombre().isBlank();
        boolean padreLleno = req.getPadreNombre() != null && !req.getPadreNombre().isBlank();
        if (!madreLlena && !padreLleno) {
            throw new IllegalArgumentException("Debe capturarse al menos un padre o tutor.");
        }

        Inscripcion ins = req.toEntity(usuario);
        ins = repo.save(ins);

        try {
            return pdfService.generarPdf(ins);
        } catch (Exception e) {
            log.error("Error generando PDF para inscripción {}: {}", ins.getId(), e.getMessage());
            throw new RuntimeException("Inscripción guardada (id=" + ins.getId()
                    + ") pero el PDF no pudo generarse: " + e.getMessage(), e);
        }
    }

    @Transactional(readOnly = true)
    public List<Inscripcion> buscar(String termino) {
        if (termino == null || termino.isBlank())
            return repo.findAllByOrderByPrimerApellidoAscNombresAsc();
        return repo.findByNombresContainingIgnoreCaseOrPrimerApellidoContainingIgnoreCase(
                termino, termino);
    }

    @Transactional(readOnly = true)
    public Optional<Inscripcion> buscarPorId(Long id) {
        return repo.findById(id);
    }

    @Transactional(readOnly = true)
    public long totalInscripciones() {
        return repo.count();
    }

    @Transactional(readOnly = true)
    public List<Object[]> resumenPorSemestre() {
        return repo.contarPorSemestre();
    }

    public void eliminar(Long id) {
        repo.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<Object[]> lenguasIndigenas() {
        return repo.contarPorLenguaIndigena();
    }

    @Transactional(readOnly = true)
    public List<Inscripcion> alumnosPorSemestre(Integer semestre) {
        return repo.findBySemestreACursarOrderByPrimerApellidoAscNombresAsc(semestre);
    }

    @Transactional(readOnly = true)
    public List<Integer> semestresRegistrados() {
        return repo.semestresRegistrados();
    }

    @Transactional(readOnly = true)
    public List<com.teba.model.Inscripcion> alumnosPorSemestreYGrupo(Integer semestre, String grupo) {
        return repo.findBySemestreACursarAndGrupoOrderByPrimerApellidoAscNombresAsc(semestre, grupo);
    }

    @Transactional(readOnly = true)
    public List<String> gruposPorSemestre(Integer semestre) {
        return repo.gruposPorSemestre(semestre);
    }

    @Transactional(readOnly = true)
    public List<Inscripcion> alumnosPorSemestreYAnio(Integer semestre, String anio) {
        return repo.findBySemestreACursarAndAnioEscolar(semestre, anio);
    }

    @Transactional(readOnly = true)
    public List<Inscripcion> alumnosPorSemestreGrupoYAnio(Integer semestre, String grupo, String anio) {
        return repo.findBySemestreACursarAndGrupoAndAnioEscolar(semestre, grupo, anio);
    }

    @Transactional(readOnly = true)
    public List<String> aniosEscolaresRegistrados() {
        return repo.aniosEscolaresRegistrados();
    }
}
