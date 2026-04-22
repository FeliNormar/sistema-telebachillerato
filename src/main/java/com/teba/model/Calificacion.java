package com.teba.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Calificación de un alumno en una materia y parcial.
 * Guarda el valor numérico (0-10) por cada criterio de evaluación.
 * La calificación final se calcula aplicando los porcentajes configurados.
 */
@Entity
@Table(name = "calificaciones",
       uniqueConstraints = @UniqueConstraint(columnNames = {"inscripcion_id","materia","parcial"}))
public class Calificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inscripcion_id", nullable = false)
    private Inscripcion inscripcion;

    @Column(nullable = false, length = 100)
    private String materia;

    @Column(nullable = false)
    private int parcial;            // 1, 2 o 3

    // Valores por criterio (0.0 - 10.0), almacenados como JSON compacto
    // Formato: {"Examen":"8.5","Tareas":"9.0","Asistencias":"10.0","Actividad":"7.5"}
    @Column(length = 1000)
    private String valoresCriterios;

    private Double calificacionFinal;

    private LocalDateTime fechaCaptura;
    private String capturadoPor;

    @PrePersist
    @PreUpdate
    protected void onSave() {
        this.fechaCaptura = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Inscripcion getInscripcion() { return inscripcion; }
    public void setInscripcion(Inscripcion inscripcion) { this.inscripcion = inscripcion; }

    public String getMateria() { return materia; }
    public void setMateria(String materia) { this.materia = materia; }

    public int getParcial() { return parcial; }
    public void setParcial(int parcial) { this.parcial = parcial; }

    public String getValoresCriterios() { return valoresCriterios; }
    public void setValoresCriterios(String valoresCriterios) { this.valoresCriterios = valoresCriterios; }

    public Double getCalificacionFinal() { return calificacionFinal; }
    public void setCalificacionFinal(Double calificacionFinal) { this.calificacionFinal = calificacionFinal; }

    public LocalDateTime getFechaCaptura() { return fechaCaptura; }
    public void setFechaCaptura(LocalDateTime fechaCaptura) { this.fechaCaptura = fechaCaptura; }

    public String getCapturadoPor() { return capturadoPor; }
    public void setCapturadoPor(String capturadoPor) { this.capturadoPor = capturadoPor; }
}
