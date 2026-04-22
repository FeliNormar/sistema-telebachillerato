package com.teba.model;

import jakarta.persistence.Embeddable;
import java.time.LocalDate;

@Embeddable
public class DatosFamiliares {

    private String    nombre;
    private String    curp;
    private LocalDate fechaNacimiento;
    private String    sexo;
    private Boolean   esTutor;
    private String    estadoCivil;
    private String    domicilio;
    private String    localidad;
    private String    municipio;
    private String    entidadFed;
    private String    telefono;
    private String    codigoPostal;
    private String    ocupacion;
    private String    nivelEstudios;
    private String    grado;
    private Boolean   sabeLeerEscribir;

    public DatosFamiliares() {}

    public boolean tienesDatos() {
        return nombre != null && !nombre.isBlank();
    }

    public String getNombre() { return nombre; }
    public void setNombre(String v) { this.nombre = v; }

    public String getCurp() { return curp; }
    public void setCurp(String v) { this.curp = v; }

    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(LocalDate v) { this.fechaNacimiento = v; }

    public String getSexo() { return sexo; }
    public void setSexo(String v) { this.sexo = v; }

    public Boolean getEsTutor() { return esTutor; }
    public void setEsTutor(Boolean v) { this.esTutor = v; }

    public String getEstadoCivil() { return estadoCivil; }
    public void setEstadoCivil(String v) { this.estadoCivil = v; }

    public String getDomicilio() { return domicilio; }
    public void setDomicilio(String v) { this.domicilio = v; }

    public String getLocalidad() { return localidad; }
    public void setLocalidad(String v) { this.localidad = v; }

    public String getMunicipio() { return municipio; }
    public void setMunicipio(String v) { this.municipio = v; }

    public String getEntidadFed() { return entidadFed; }
    public void setEntidadFed(String v) { this.entidadFed = v; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String v) { this.telefono = v; }

    public String getCodigoPostal() { return codigoPostal; }
    public void setCodigoPostal(String v) { this.codigoPostal = v; }

    public String getOcupacion() { return ocupacion; }
    public void setOcupacion(String v) { this.ocupacion = v; }

    public String getNivelEstudios() { return nivelEstudios; }
    public void setNivelEstudios(String v) { this.nivelEstudios = v; }

    public String getGrado() { return grado; }
    public void setGrado(String v) { this.grado = v; }

    public Boolean getSabeLeerEscribir() { return sabeLeerEscribir; }
    public void setSabeLeerEscribir(Boolean v) { this.sabeLeerEscribir = v; }
}
