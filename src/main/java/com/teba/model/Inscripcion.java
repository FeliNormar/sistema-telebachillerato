package com.teba.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "inscripciones")
public class Inscripcion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ─── ENCABEZADO ──────────────────────────────────────────────────
    private String nombrePlantel = "Telebachillerato Nuevo Ixcatlán";
    private String clavePlantel  = "30ETH0473K";
    private String turno;
    private String localidadPlantel;
    private String municipioPlantel;
    private String folioArancel;
    private String folioArancelGeneral;  // Folio libre sin número de semestre
    private String folioArancel2;
    private String folioArancel3;
    private String folioArancel4;
    private String folioArancel5;
    private String folioArancel6;
    private LocalDate fecha;
    private String anioEscolar;

    // ─── DATOS DEL SOLICITANTE ────────────────────────────────────────
    private String nombres;
    private String primerApellido;
    private String segundoApellido;
    private String localidadNacimiento;
    private String municipioNacimiento;
    private String estadoNacimiento;
    private LocalDate fechaNacimiento;
    private String nacionalidad;
    private String sexo;
    private String tipoSangre;
    private String lenguaMaterna;
    private String curp;
    private String domicilio;
    private String colonia;
    private String localidadDomicilio;
    private String municipioDomicilio;
    @Column(length = 10)
    private String codigoPostal;
    private String telefono;
    private String correoElectronico;

    // ─── DATOS DE SECUNDARIA ──────────────────────────────────────────
    private String plantelSecundaria;
    private String localidadSecundaria;
    private String tipoAlumno;
    private String modalidadSec;
    private String turnoSec;
    private String dependenciaSec;
    private LocalDate fechaConclusionSec;

    // ─── DATOS DE TELEBACHILLERATO ────────────────────────────────────
    private String plantelProcedencia;
    private String claveProcedencia;
    private String localidadProcedencia;       // Localidad y municipio del plantel de procedencia
    private String numeroControl;              // Número de control (reinscripción)
    private LocalDate fechaConclusionTele;
    private Integer semestreACursar;
    private Integer grupoCffe;
    private String grupo;
    private String tipoAlumnoTele;
    private String materiasIrregular;
    private String materiasRepetidor;

    // ─── DATOS DE LA MADRE ───────────────────────────────────────────
    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name="nombre",          column=@Column(name="madre_nombre")),
        @AttributeOverride(name="curp",            column=@Column(name="madre_curp")),
        @AttributeOverride(name="fechaNacimiento", column=@Column(name="madre_fecha_nac")),
        @AttributeOverride(name="sexo",            column=@Column(name="madre_sexo")),
        @AttributeOverride(name="esTutor",         column=@Column(name="madre_es_tutor")),
        @AttributeOverride(name="estadoCivil",     column=@Column(name="madre_estado_civil")),
        @AttributeOverride(name="domicilio",       column=@Column(name="madre_domicilio")),
        @AttributeOverride(name="localidad",       column=@Column(name="madre_localidad")),
        @AttributeOverride(name="municipio",       column=@Column(name="madre_municipio")),
        @AttributeOverride(name="entidadFed",      column=@Column(name="madre_entidad")),
        @AttributeOverride(name="telefono",        column=@Column(name="madre_telefono")),
        @AttributeOverride(name="codigoPostal",    column=@Column(name="madre_cp")),
        @AttributeOverride(name="ocupacion",       column=@Column(name="madre_ocupacion")),
        @AttributeOverride(name="nivelEstudios",   column=@Column(name="madre_nivel_estudios")),
        @AttributeOverride(name="grado",           column=@Column(name="madre_grado")),
        @AttributeOverride(name="sabeLeerEscribir",column=@Column(name="madre_sabe_leer"))
    })
    private DatosFamiliares datosMadre;

    // ─── DATOS DEL PADRE ─────────────────────────────────────────────
    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name="nombre",          column=@Column(name="padre_nombre")),
        @AttributeOverride(name="curp",            column=@Column(name="padre_curp")),
        @AttributeOverride(name="fechaNacimiento", column=@Column(name="padre_fecha_nac")),
        @AttributeOverride(name="sexo",            column=@Column(name="padre_sexo")),
        @AttributeOverride(name="esTutor",         column=@Column(name="padre_es_tutor")),
        @AttributeOverride(name="estadoCivil",     column=@Column(name="padre_estado_civil")),
        @AttributeOverride(name="domicilio",       column=@Column(name="padre_domicilio")),
        @AttributeOverride(name="localidad",       column=@Column(name="padre_localidad")),
        @AttributeOverride(name="municipio",       column=@Column(name="padre_municipio")),
        @AttributeOverride(name="entidadFed",      column=@Column(name="padre_entidad")),
        @AttributeOverride(name="telefono",        column=@Column(name="padre_telefono")),
        @AttributeOverride(name="codigoPostal",    column=@Column(name="padre_cp")),
        @AttributeOverride(name="ocupacion",       column=@Column(name="padre_ocupacion")),
        @AttributeOverride(name="nivelEstudios",   column=@Column(name="padre_nivel_estudios")),
        @AttributeOverride(name="grado",           column=@Column(name="padre_grado")),
        @AttributeOverride(name="sabeLeerEscribir",column=@Column(name="padre_sabe_leer"))
    })
    private DatosFamiliares datosPadre;

    // ─── DATOS DEL TUTOR ─────────────────────────────────────────────
    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name="nombre",          column=@Column(name="tutor_nombre")),
        @AttributeOverride(name="curp",            column=@Column(name="tutor_curp")),
        @AttributeOverride(name="fechaNacimiento", column=@Column(name="tutor_fecha_nac")),
        @AttributeOverride(name="sexo",            column=@Column(name="tutor_sexo")),
        @AttributeOverride(name="esTutor",         column=@Column(name="tutor_es_tutor")),
        @AttributeOverride(name="estadoCivil",     column=@Column(name="tutor_estado_civil")),
        @AttributeOverride(name="domicilio",       column=@Column(name="tutor_domicilio")),
        @AttributeOverride(name="localidad",       column=@Column(name="tutor_localidad")),
        @AttributeOverride(name="municipio",       column=@Column(name="tutor_municipio")),
        @AttributeOverride(name="entidadFed",      column=@Column(name="tutor_entidad")),
        @AttributeOverride(name="telefono",        column=@Column(name="tutor_telefono")),
        @AttributeOverride(name="codigoPostal",    column=@Column(name="tutor_cp")),
        @AttributeOverride(name="ocupacion",       column=@Column(name="tutor_ocupacion")),
        @AttributeOverride(name="nivelEstudios",   column=@Column(name="tutor_nivel_estudios")),
        @AttributeOverride(name="grado",           column=@Column(name="tutor_grado")),
        @AttributeOverride(name="sabeLeerEscribir",column=@Column(name="tutor_sabe_leer"))
    })
    private DatosFamiliares datosTutor;

    // ─── DOCUMENTOS PRESENTADOS ───────────────────────────────────────
    private boolean docActaNacimiento;
    private boolean docCartaBuenaConducta;
    private boolean docCurp;
    private boolean docConstanciaLegalizada;
    private boolean docCertificadoSecundaria;
    private boolean docFotografias;
    private boolean docCartaResponsiva;
    private String  docOtros;

    // ─── BECAS ────────────────────────────────────────────────────────
    private boolean becaBenitoJuarez;
    private boolean becaExcelencia;
    private boolean becaRitaCetina;
    private String  becaOtra;

    // ─── DISCAPACIDADES ───────────────────────────────────────────────
    private boolean discAprendizaje;
    private boolean discLenguaje;
    private boolean discConducta;
    private boolean discIntelectual;
    private boolean discMotriz;
    private boolean discVisual;
    private boolean discAuditiva;
    private boolean discPsicosocial;
    private boolean discTea;
    private boolean discTdah;
    private String  discOtra;

    // ─── METADATA ────────────────────────────────────────────────────
    private LocalDateTime fechaRegistro;
    private String registradoPor;

    @PrePersist
    protected void onCreate() {
        this.fechaRegistro = LocalDateTime.now();
    }

    public String getNombreCompleto() {
        return String.format("%s %s %s",
            nombres != null ? nombres : "",
            primerApellido != null ? primerApellido : "",
            segundoApellido != null ? segundoApellido : "").trim();
    }

    // ─── GETTERS Y SETTERS ────────────────────────────────────────────
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombrePlantel() { return nombrePlantel; }
    public void setNombrePlantel(String v) { this.nombrePlantel = v; }

    public String getClavePlantel() { return clavePlantel; }
    public void setClavePlantel(String v) { this.clavePlantel = v; }

    public String getTurno() { return turno; }
    public void setTurno(String v) { this.turno = v; }

    public String getLocalidadPlantel() { return localidadPlantel; }
    public void setLocalidadPlantel(String v) { this.localidadPlantel = v; }

    public String getMunicipioPlantel() { return municipioPlantel; }
    public void setMunicipioPlantel(String v) { this.municipioPlantel = v; }

    public String getFolioArancel() { return folioArancel; }
    public void setFolioArancel(String v) { this.folioArancel = v; }

    public String getFolioArancelGeneral() { return folioArancelGeneral; }
    public void setFolioArancelGeneral(String v) { this.folioArancelGeneral = v; }

    public String getFolioArancel2() { return folioArancel2; }
    public void setFolioArancel2(String v) { this.folioArancel2 = v; }

    public String getFolioArancel3() { return folioArancel3; }
    public void setFolioArancel3(String v) { this.folioArancel3 = v; }

    public String getFolioArancel4() { return folioArancel4; }
    public void setFolioArancel4(String v) { this.folioArancel4 = v; }

    public String getFolioArancel5() { return folioArancel5; }
    public void setFolioArancel5(String v) { this.folioArancel5 = v; }

    public String getFolioArancel6() { return folioArancel6; }
    public void setFolioArancel6(String v) { this.folioArancel6 = v; }

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate v) { this.fecha = v; }

    public String getAnioEscolar() { return anioEscolar; }
    public void setAnioEscolar(String v) { this.anioEscolar = v; }

    public String getNombres() { return nombres; }
    public void setNombres(String v) { this.nombres = v; }

    public String getPrimerApellido() { return primerApellido; }
    public void setPrimerApellido(String v) { this.primerApellido = v; }

    public String getSegundoApellido() { return segundoApellido; }
    public void setSegundoApellido(String v) { this.segundoApellido = v; }

    public String getLocalidadNacimiento() { return localidadNacimiento; }
    public void setLocalidadNacimiento(String v) { this.localidadNacimiento = v; }

    public String getMunicipioNacimiento() { return municipioNacimiento; }
    public void setMunicipioNacimiento(String v) { this.municipioNacimiento = v; }

    public String getEstadoNacimiento() { return estadoNacimiento; }
    public void setEstadoNacimiento(String v) { this.estadoNacimiento = v; }

    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(LocalDate v) { this.fechaNacimiento = v; }

    public String getNacionalidad() { return nacionalidad; }
    public void setNacionalidad(String v) { this.nacionalidad = v; }

    public String getSexo() { return sexo; }
    public void setSexo(String v) { this.sexo = v; }

    public String getTipoSangre() { return tipoSangre; }
    public void setTipoSangre(String v) { this.tipoSangre = v; }

    public String getLenguaMaterna() { return lenguaMaterna; }
    public void setLenguaMaterna(String v) { this.lenguaMaterna = v; }

    public String getCurp() { return curp; }
    public void setCurp(String v) { this.curp = v; }

    public String getDomicilio() { return domicilio; }
    public void setDomicilio(String v) { this.domicilio = v; }

    public String getColonia() { return colonia; }
    public void setColonia(String v) { this.colonia = v; }

    public String getLocalidadDomicilio() { return localidadDomicilio; }
    public void setLocalidadDomicilio(String v) { this.localidadDomicilio = v; }

    public String getMunicipioDomicilio() { return municipioDomicilio; }
    public void setMunicipioDomicilio(String v) { this.municipioDomicilio = v; }

    public String getCodigoPostal() { return codigoPostal; }
    public void setCodigoPostal(String v) { this.codigoPostal = v; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String v) { this.telefono = v; }

    public String getCorreoElectronico() { return correoElectronico; }
    public void setCorreoElectronico(String v) { this.correoElectronico = v; }

    public String getPlantelSecundaria() { return plantelSecundaria; }
    public void setPlantelSecundaria(String v) { this.plantelSecundaria = v; }

    public String getLocalidadSecundaria() { return localidadSecundaria; }
    public void setLocalidadSecundaria(String v) { this.localidadSecundaria = v; }

    public String getTipoAlumno() { return tipoAlumno; }
    public void setTipoAlumno(String v) { this.tipoAlumno = v; }

    public String getModalidadSec() { return modalidadSec; }
    public void setModalidadSec(String v) { this.modalidadSec = v; }

    public String getTurnoSec() { return turnoSec; }
    public void setTurnoSec(String v) { this.turnoSec = v; }

    public String getDependenciaSec() { return dependenciaSec; }
    public void setDependenciaSec(String v) { this.dependenciaSec = v; }

    public LocalDate getFechaConclusionSec() { return fechaConclusionSec; }
    public void setFechaConclusionSec(LocalDate v) { this.fechaConclusionSec = v; }

    public String getPlantelProcedencia() { return plantelProcedencia; }
    public void setPlantelProcedencia(String v) { this.plantelProcedencia = v; }

    public String getClaveProcedencia() { return claveProcedencia; }
    public void setClaveProcedencia(String v) { this.claveProcedencia = v; }

    public String getLocalidadProcedencia() { return localidadProcedencia; }
    public void setLocalidadProcedencia(String v) { this.localidadProcedencia = v; }

    public String getNumeroControl() { return numeroControl; }
    public void setNumeroControl(String v) { this.numeroControl = v; }

    public LocalDate getFechaConclusionTele() { return fechaConclusionTele; }
    public void setFechaConclusionTele(LocalDate v) { this.fechaConclusionTele = v; }

    public Integer getSemestreACursar() { return semestreACursar; }
    public void setSemestreACursar(Integer v) { this.semestreACursar = v; }

    public Integer getGrupoCffe() { return grupoCffe; }
    public void setGrupoCffe(Integer v) { this.grupoCffe = v; }

    public String getGrupo() { return grupo; }
    public void setGrupo(String v) { this.grupo = v; }

    public String getTipoAlumnoTele() { return tipoAlumnoTele; }
    public void setTipoAlumnoTele(String v) { this.tipoAlumnoTele = v; }

    public String getMateriasIrregular() { return materiasIrregular; }
    public void setMateriasIrregular(String v) { this.materiasIrregular = v; }

    public String getMateriasRepetidor() { return materiasRepetidor; }
    public void setMateriasRepetidor(String v) { this.materiasRepetidor = v; }

    public DatosFamiliares getDatosMadre() { return datosMadre; }
    public void setDatosMadre(DatosFamiliares v) { this.datosMadre = v; }

    public DatosFamiliares getDatosPadre() { return datosPadre; }
    public void setDatosPadre(DatosFamiliares v) { this.datosPadre = v; }

    public DatosFamiliares getDatosTutor() { return datosTutor; }
    public void setDatosTutor(DatosFamiliares v) { this.datosTutor = v; }

    public boolean isDocActaNacimiento() { return docActaNacimiento; }
    public void setDocActaNacimiento(boolean v) { this.docActaNacimiento = v; }

    public boolean isDocCartaBuenaConducta() { return docCartaBuenaConducta; }
    public void setDocCartaBuenaConducta(boolean v) { this.docCartaBuenaConducta = v; }

    public boolean isDocCurp() { return docCurp; }
    public void setDocCurp(boolean v) { this.docCurp = v; }

    public boolean isDocConstanciaLegalizada() { return docConstanciaLegalizada; }
    public void setDocConstanciaLegalizada(boolean v) { this.docConstanciaLegalizada = v; }

    public boolean isDocCertificadoSecundaria() { return docCertificadoSecundaria; }
    public void setDocCertificadoSecundaria(boolean v) { this.docCertificadoSecundaria = v; }

    public boolean isDocFotografias() { return docFotografias; }
    public void setDocFotografias(boolean v) { this.docFotografias = v; }

    public boolean isDocCartaResponsiva() { return docCartaResponsiva; }
    public void setDocCartaResponsiva(boolean v) { this.docCartaResponsiva = v; }

    public String getDocOtros() { return docOtros; }
    public void setDocOtros(String v) { this.docOtros = v; }

    public boolean isBecaBenitoJuarez() { return becaBenitoJuarez; }
    public void setBecaBenitoJuarez(boolean v) { this.becaBenitoJuarez = v; }

    public boolean isBecaExcelencia() { return becaExcelencia; }
    public void setBecaExcelencia(boolean v) { this.becaExcelencia = v; }

    public boolean isBecaRitaCetina() { return becaRitaCetina; }
    public void setBecaRitaCetina(boolean v) { this.becaRitaCetina = v; }

    public String getBecaOtra() { return becaOtra; }
    public void setBecaOtra(String v) { this.becaOtra = v; }

    public boolean isDiscAprendizaje() { return discAprendizaje; }
    public void setDiscAprendizaje(boolean v) { this.discAprendizaje = v; }

    public boolean isDiscLenguaje() { return discLenguaje; }
    public void setDiscLenguaje(boolean v) { this.discLenguaje = v; }

    public boolean isDiscConducta() { return discConducta; }
    public void setDiscConducta(boolean v) { this.discConducta = v; }

    public boolean isDiscIntelectual() { return discIntelectual; }
    public void setDiscIntelectual(boolean v) { this.discIntelectual = v; }

    public boolean isDiscMotriz() { return discMotriz; }
    public void setDiscMotriz(boolean v) { this.discMotriz = v; }

    public boolean isDiscVisual() { return discVisual; }
    public void setDiscVisual(boolean v) { this.discVisual = v; }

    public boolean isDiscAuditiva() { return discAuditiva; }
    public void setDiscAuditiva(boolean v) { this.discAuditiva = v; }

    public boolean isDiscPsicosocial() { return discPsicosocial; }
    public void setDiscPsicosocial(boolean v) { this.discPsicosocial = v; }

    public boolean isDiscTea() { return discTea; }
    public void setDiscTea(boolean v) { this.discTea = v; }

    public boolean isDiscTdah() { return discTdah; }
    public void setDiscTdah(boolean v) { this.discTdah = v; }

    public String getDiscOtra() { return discOtra; }
    public void setDiscOtra(String v) { this.discOtra = v; }

    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime v) { this.fechaRegistro = v; }

    public String getRegistradoPor() { return registradoPor; }
    public void setRegistradoPor(String v) { this.registradoPor = v; }
}
