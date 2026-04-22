package com.teba.repository;

import com.teba.model.Calificacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CalificacionRepository extends JpaRepository<Calificacion, Long> {

    List<Calificacion> findByInscripcionIdOrderByMateriaAscParcialAsc(Long inscripcionId);

    Optional<Calificacion> findByInscripcionIdAndMateriaAndParcial(
            Long inscripcionId, String materia, int parcial);

    /** Todas las calificaciones de un semestre y grupo para la boleta grupal */
    @Query("SELECT c FROM Calificacion c " +
           "JOIN c.inscripcion i " +
           "WHERE i.semestreACursar = :semestre " +
           "AND (:grupo IS NULL OR i.grupo = :grupo) " +
           "ORDER BY i.primerApellido, i.nombres, c.materia, c.parcial")
    List<Calificacion> findBySemestreAndGrupo(
            @org.springframework.data.repository.query.Param("semestre") Integer semestre,
            @org.springframework.data.repository.query.Param("grupo") String grupo);

    /** Materias distintas registradas para un semestre */
    @Query("SELECT DISTINCT c.materia FROM Calificacion c " +
           "JOIN c.inscripcion i WHERE i.semestreACursar = :semestre ORDER BY c.materia")
    List<String> materiasPorSemestre(
            @org.springframework.data.repository.query.Param("semestre") Integer semestre);
}
