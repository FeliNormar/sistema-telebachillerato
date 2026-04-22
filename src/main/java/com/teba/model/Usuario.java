package com.teba.model;

import jakarta.persistence.*;

@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 50)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false, length = 20)
    private String rol = "USER"; // ADMIN o USER

    @Column(length = 100)
    private String nombreCompleto;

    @Column(length = 100)
    private String cargo; // ej. "Docente", "Director", "Secretaria"

    private boolean activo = true;

    public Usuario() {}

    public Long getId() { return id; }
    public void setId(Long v) { this.id = v; }

    public String getUsername() { return username; }
    public void setUsername(String v) { this.username = v; }

    public String getPassword() { return password; }
    public void setPassword(String v) { this.password = v; }

    public String getRol() { return rol; }
    public void setRol(String v) { this.rol = v; }

    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String v) { this.nombreCompleto = v; }

    public String getCargo() { return cargo; }
    public void setCargo(String v) { this.cargo = v; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean v) { this.activo = v; }
}
