package com.teba.model;

import jakarta.persistence.*;

/**
 * Criterio de evaluación configurable por el docente.
 * Ejemplo: Examen=20, Tareas=40, Asistencias=20, Actividad=20
 * La suma de todos los porcentajes activos debe ser 100.
 */
@Entity
@Table(name = "criterios_evaluacion")
public class CriterioEvaluacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String nombre;          // "Examen", "Tareas", "Asistencias", etc.

    @Column(nullable = false)
    private int porcentaje;         // 0-100

    private boolean activo = true;

    private int orden = 0;          // para ordenar en la UI

    public CriterioEvaluacion() {}

    public CriterioEvaluacion(String nombre, int porcentaje, int orden) {
        this.nombre = nombre;
        this.porcentaje = porcentaje;
        this.orden = orden;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public int getPorcentaje() { return porcentaje; }
    public void setPorcentaje(int porcentaje) { this.porcentaje = porcentaje; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public int getOrden() { return orden; }
    public void setOrden(int orden) { this.orden = orden; }
}
