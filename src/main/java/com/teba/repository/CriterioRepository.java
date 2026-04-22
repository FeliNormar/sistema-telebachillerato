package com.teba.repository;

import com.teba.model.CriterioEvaluacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CriterioRepository extends JpaRepository<CriterioEvaluacion, Long> {

    List<CriterioEvaluacion> findByActivoTrueOrderByOrdenAsc();

    @Query("SELECT SUM(c.porcentaje) FROM CriterioEvaluacion c WHERE c.activo = true")
    Integer sumaPorcentajesActivos();
}
