package com.teba.repository;

import com.teba.model.Inscripcion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InscripcionRepository extends JpaRepository<Inscripcion, Long> {

    /** Buscar por nombre completo (contiene) */
    List<Inscripcion> findByNombresContainingIgnoreCaseOrPrimerApellidoContainingIgnoreCase(
            String nombres, String apellido);

    /** Buscar por CURP exacto */
    List<Inscripcion> findByCurp(String curp);

    /** Buscar por semestre y grupo */
    List<Inscripcion> findBySemestreACursarAndGrupo(Integer semestre, String grupo);

    /** Todos ordenados por apellido */
    List<Inscripcion> findAllByOrderByPrimerApellidoAscNombresAsc();

    /** Contar por semestre */
    @Query("SELECT s.semestreACursar, COUNT(s) FROM Inscripcion s GROUP BY s.semestreACursar ORDER BY s.semestreACursar")
    List<Object[]> contarPorSemestre();

    /** Alumnos con lengua indígena (no nulo, no vacío, no 'Español') */
    @Query("SELECT s.lenguaMaterna, COUNT(s) FROM Inscripcion s " +
           "WHERE s.lenguaMaterna IS NOT NULL AND s.lenguaMaterna <> '' " +
           "AND LOWER(s.lenguaMaterna) <> 'español' AND LOWER(s.lenguaMaterna) <> 'espanol' " +
           "GROUP BY s.lenguaMaterna ORDER BY COUNT(s) DESC")
    List<Object[]> contarPorLenguaIndigena();

    /** Todos los alumnos de un semestre, orden alfabético */
    List<Inscripcion> findBySemestreACursarOrderByPrimerApellidoAscNombresAsc(Integer semestre);

    /** Alumnos de un semestre y grupo, orden alfabético */
    List<Inscripcion> findBySemestreACursarAndGrupoOrderByPrimerApellidoAscNombresAsc(Integer semestre, String grupo);

    /** Semestres distintos registrados */
    @Query("SELECT DISTINCT s.semestreACursar FROM Inscripcion s WHERE s.semestreACursar IS NOT NULL ORDER BY s.semestreACursar")
    List<Integer> semestresRegistrados();

    /** Grupos distintos de un semestre */
    @Query("SELECT DISTINCT s.grupo FROM Inscripcion s WHERE s.semestreACursar = :semestre AND s.grupo IS NOT NULL ORDER BY s.grupo")
    List<String> gruposPorSemestre(@org.springframework.data.repository.query.Param("semestre") Integer semestre);

    /** Alumnos de un semestre filtrados por año escolar */
    @Query("SELECT s FROM Inscripcion s WHERE s.semestreACursar = :semestre AND s.anioEscolar = :anio ORDER BY s.primerApellido ASC, s.nombres ASC")
    List<Inscripcion> findBySemestreACursarAndAnioEscolar(
            @org.springframework.data.repository.query.Param("semestre") Integer semestre,
            @org.springframework.data.repository.query.Param("anio") String anio);

    /** Alumnos de un semestre, grupo y año escolar */
    @Query("SELECT s FROM Inscripcion s WHERE s.semestreACursar = :semestre AND s.grupo = :grupo AND s.anioEscolar = :anio ORDER BY s.primerApellido ASC, s.nombres ASC")
    List<Inscripcion> findBySemestreACursarAndGrupoAndAnioEscolar(
            @org.springframework.data.repository.query.Param("semestre") Integer semestre,
            @org.springframework.data.repository.query.Param("grupo") String grupo,
            @org.springframework.data.repository.query.Param("anio") String anio);

    /** Años escolares distintos registrados */
    @Query("SELECT DISTINCT s.anioEscolar FROM Inscripcion s WHERE s.anioEscolar IS NOT NULL ORDER BY s.anioEscolar DESC")
    List<String> aniosEscolaresRegistrados();

    /** Total de inscripciones */
    long count();
}
