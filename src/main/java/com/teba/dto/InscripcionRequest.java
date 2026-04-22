package com.teba.dto;

import com.teba.model.DatosFamiliares;
import com.teba.model.Inscripcion;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * DTO que recibe el formulario web y convierte a entidad Inscripcion.
 */
public class InscripcionRequest {

    // ─── ENCABEZADO ──────────────────────────────────────────────────
    private String  turno;
    private String  folioArancel;
    private String  folioArancelGeneral;
    private String  folioArancel2;
    private String  folioArancel3;
    private String  folioArancel4;
    private String  folioArancel5;
    private String  folioArancel6;

    @NotNull
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate fecha;

    private String  anioEscolar;

    // ─── DATOS DEL SOLICITANTE ────────────────────────────────────────
    @NotBlank(message = "El nombre es obligatorio")
    private String  nombres;

    @NotBlank(message = "El primer apellido es obligatorio")
    private String  primerApellido;

    private String  segundoApellido;
    private String  localidadNacimiento;
    private String  municipioNacimiento;
    private String  estadoNacimiento;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate fechaNacimiento;

    private String  nacionalidad   = "MEX";
    private String  sexo;
    private String  tipoSangre;
    private String  lenguaMaterna;

    @NotBlank(message = "La CURP es obligatoria")
    private String  curp;

    // Domicilio – CP se puede autocompletar
    private String  domicilio;
    private String  colonia;
    private String  localidadDomicilio;
    private String  municipioDomicilio;
    private String  codigoPostal;
    private String  telefono;
    private String  correoElectronico;

    // ─── DATOS DE SECUNDARIA ──────────────────────────────────────────
    private String    plantelSecundaria;
    private String    localidadSecundaria;
    private String    tipoAlumno;
    private String    modalidadSec;
    private String    turnoSec;
    private String    dependenciaSec;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate fechaConclusionSec;

    // ─── DATOS DE TELEBACHILLERATO ────────────────────────────────────
    private String    plantelProcedencia;
    private String    claveProcedencia;
    private String    localidadProcedencia;
    private String    numeroControl;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate fechaConclusionTele;

    // semestreACursar es opcional si se llenó el folio de arancel
    private Integer   semestreACursar;

    private Integer   grupoCffe;
    private String    grupo;
    private String    tipoAlumnoTele  = "REGULAR";
    private String    materiasIrregular;
    private String    materiasRepetidor;

    // ─── DATOS DE LA MADRE ───────────────────────────────────────────
    private String    madreNombre;
    private String    madreCurp;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate madreFechaNac;
    private String    madreSexo        = "FEM";
    private Boolean   madreEsTutor;
    private String    madreEstadoCivil;
    private String    madreDomicilio;
    private String    madreLocalidad;
    private String    madreMunicipio   = "Playa Vicente";
    private String    madreEntidad     = "Veracruz";
    private String    madreTelefono;
    private String    madreCp;
    private String    madreOcupacion;
    private String    madreNivelEstudios;
    private String    madreGrado;
    private Boolean   madreSabeLeer;

    // ─── DATOS DEL PADRE ─────────────────────────────────────────────
    private String    padreNombre;
    private String    padreCurp;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate padreFechaNac;
    private String    padreSexo        = "MASC";
    private Boolean   padreEsTutor;
    private String    padreEstadoCivil;
    private String    padreDomicilio;
    private String    padreLocalidad;
    private String    padreMunicipio   = "Playa Vicente";
    private String    padreEntidad     = "Veracruz";
    private String    padreTelefono;
    private String    padreCp;
    private String    padreOcupacion;
    private String    padreNivelEstudios;
    private String    padreGrado;
    private Boolean   padreSabeLeer;

    // ─── DATOS DEL TUTOR (si no es padre/madre) ───────────────────────
    private String    tutorNombre;
    private String    tutorCurp;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate tutorFechaNac;
    private String    tutorSexo;
    private Boolean   tutorEsTutor     = true;
    private String    tutorEstadoCivil;
    private String    tutorDomicilio;
    private String    tutorLocalidad;
    private String    tutorMunicipio   = "Playa Vicente";
    private String    tutorEntidad;
    private String    tutorTelefono;
    private String    tutorCp;
    private String    tutorOcupacion;
    private String    tutorNivelEstudios;
    private String    tutorGrado;
    private Boolean   tutorSabeLeer;

    // ─── DOCUMENTOS ──────────────────────────────────────────────────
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

    // ═══════════════════════════════════════════════════════════════
    //  Lógica de negocio: convertir DTO → Entidad
    // ═══════════════════════════════════════════════════════════════

    /**
     * Construye la entidad Inscripcion aplicando:
     *   1. Defaults del plantel
     *   2. Mapeo de CP automático
     *   3. Clonado de datos del padre/madre si es tutor
     * @param registradoPor usuario autenticado
     */
    /** Convierte a mayúsculas, null-safe */
    private String up(String s) { return s != null ? s.toUpperCase().trim() : null; }

    public Inscripcion toEntity(String registradoPor) {
        Inscripcion i = new Inscripcion();

        // ── Encabezado con defaults ──
        i.setNombrePlantel("TELEBACHILLERATO NUEVO IXCATLÁN");
        i.setClavePlantel("30ETH0473K");
        i.setLocalidadPlantel("NUEVO IXCATLÁN");
        i.setMunicipioPlantel("PLAYA VICENTE");
        i.setTurno(up(turno));
        i.setFolioArancel(up(folioArancel));
        i.setFolioArancelGeneral(up(folioArancelGeneral));
        i.setFolioArancel2(up(folioArancel2));
        i.setFolioArancel3(up(folioArancel3));
        i.setFolioArancel4(up(folioArancel4));
        i.setFolioArancel5(up(folioArancel5));
        i.setFolioArancel6(up(folioArancel6));
        i.setFecha(fecha != null ? fecha : LocalDate.now());
        i.setAnioEscolar(up(anioEscolar));

        // ── Solicitante ──
        i.setNombres(up(nombres));
        i.setPrimerApellido(up(primerApellido));
        i.setSegundoApellido(up(segundoApellido));
        i.setLocalidadNacimiento(up(localidadNacimiento));
        i.setMunicipioNacimiento(up(municipioNacimiento));
        i.setEstadoNacimiento(up(estadoNacimiento));
        i.setFechaNacimiento(fechaNacimiento);
        i.setNacionalidad(nacionalidad);
        i.setSexo(sexo);
        i.setTipoSangre(up(tipoSangre));
        i.setLenguaMaterna(up(lenguaMaterna));
        i.setCurp(curp != null ? curp.toUpperCase().trim() : null);

        // ── Domicilio con CP automático ──
        i.setDomicilio(up(domicilio));
        i.setColonia(up(colonia));
        i.setLocalidadDomicilio(up(localidadDomicilio));
        i.setMunicipioDomicilio(up(municipioDomicilio));
        i.setCodigoPostal(resolverCp(localidadDomicilio, codigoPostal));
        i.setTelefono(telefono);
        i.setCorreoElectronico(correoElectronico != null ? correoElectronico.trim() : null);

        // ── Secundaria ──
        i.setPlantelSecundaria(up(plantelSecundaria));
        i.setLocalidadSecundaria(up(localidadSecundaria));
        i.setTipoAlumno(tipoAlumno);
        i.setModalidadSec(modalidadSec);
        i.setTurnoSec(turnoSec);
        i.setDependenciaSec(dependenciaSec);
        i.setFechaConclusionSec(fechaConclusionSec);

        // ── Telebachillerato ──
        i.setPlantelProcedencia(up(plantelProcedencia));
        i.setClaveProcedencia(up(claveProcedencia));
        i.setLocalidadProcedencia(up(localidadProcedencia));
        i.setNumeroControl(up(numeroControl));
        i.setFechaConclusionTele(fechaConclusionTele);
        i.setSemestreACursar(semestreACursar);
        i.setGrupoCffe(grupoCffe);
        i.setGrupo(grupo);
        i.setTipoAlumnoTele(tipoAlumnoTele);
        i.setMateriasIrregular(up(materiasIrregular));
        i.setMateriasRepetidor(up(materiasRepetidor));

        // ── Madre ──
        DatosFamiliares madre = buildDatosFamiliares(
            madreNombre, madreCurp, madreFechaNac, madreSexo, madreEsTutor,
            madreEstadoCivil, madreDomicilio, madreLocalidad, madreMunicipio, madreEntidad,
            madreTelefono, madreCp, madreOcupacion, madreNivelEstudios, madreGrado, madreSabeLeer
        );
        i.setDatosMadre(madre);

        // ── Padre ──
        DatosFamiliares padre = buildDatosFamiliares(
            padreNombre, padreCurp, padreFechaNac, padreSexo, padreEsTutor,
            padreEstadoCivil, padreDomicilio, padreLocalidad, padreMunicipio, padreEntidad,
            padreTelefono, padreCp, padreOcupacion, padreNivelEstudios, padreGrado, padreSabeLeer
        );
        i.setDatosPadre(padre);

        // ── Tutor (clonar de madre/padre si está marcado como tutor) ──
        DatosFamiliares tutor;
        if (Boolean.TRUE.equals(madreEsTutor) && madre.tienesDatos()) {
            tutor = clonar(madre);
            tutor.setEsTutor(true);
        } else if (Boolean.TRUE.equals(padreEsTutor) && padre.tienesDatos()) {
            tutor = clonar(padre);
            tutor.setEsTutor(true);
        } else {
            tutor = buildDatosFamiliares(
                tutorNombre, tutorCurp, tutorFechaNac, tutorSexo, true,
                tutorEstadoCivil, tutorDomicilio, tutorLocalidad, tutorMunicipio, tutorEntidad,
                tutorTelefono, tutorCp, tutorOcupacion, tutorNivelEstudios, tutorGrado, tutorSabeLeer
            );
        }
        i.setDatosTutor(tutor);

        // ── Documentos ──
        i.setDocActaNacimiento(docActaNacimiento);
        i.setDocCartaBuenaConducta(docCartaBuenaConducta);
        i.setDocCurp(docCurp);
        i.setDocConstanciaLegalizada(docConstanciaLegalizada);
        i.setDocCertificadoSecundaria(docCertificadoSecundaria);
        i.setDocFotografias(docFotografias);
        i.setDocCartaResponsiva(docCartaResponsiva);
        i.setDocOtros(docOtros);

        // ── Becas ──
        i.setBecaBenitoJuarez(becaBenitoJuarez);
        i.setBecaExcelencia(becaExcelencia);
        i.setBecaRitaCetina(becaRitaCetina);
        i.setBecaOtra(becaOtra);

        // ── Discapacidades ──
        i.setDiscAprendizaje(discAprendizaje);
        i.setDiscLenguaje(discLenguaje);
        i.setDiscConducta(discConducta);
        i.setDiscIntelectual(discIntelectual);
        i.setDiscMotriz(discMotriz);
        i.setDiscVisual(discVisual);
        i.setDiscAuditiva(discAuditiva);
        i.setDiscPsicosocial(discPsicosocial);
        i.setDiscTea(discTea);
        i.setDiscTdah(discTdah);
        i.setDiscOtra(discOtra);

        i.setRegistradoPor(registradoPor);
        return i;
    }

    // ─── Helpers privados ─────────────────────────────────────────────

    /**
     * Mapeo automático de CP por localidad conocida.
     * Agrega más entradas según sea necesario.
     */
    private String resolverCp(String localidad, String cpManual) {
        if (cpManual != null && !cpManual.isBlank()) return cpManual;
        if (localidad == null) return "";
        return switch (localidad.trim().toLowerCase()) {
            case "nuevo ixcatlán", "raya caracol", "vega del joval", "arroyo león" -> "95628";
            case "andrés gómez alemán", "andres gomez aleman", "agua fría", "agua fria" -> "95629";
            default -> "";
        };
    }

    private DatosFamiliares buildDatosFamiliares(
            String nombre, String curp, LocalDate fechaNac, String sexo, Boolean esTutor,
            String estadoCivil, String domicilio, String localidad, String municipio, String entidad,
            String telefono, String cp, String ocupacion, String nivel, String grado,
            Boolean sabeLeer) {
        DatosFamiliares d = new DatosFamiliares();
        d.setNombre(up(nombre));
        d.setCurp(curp != null ? curp.toUpperCase().trim() : null);
        d.setFechaNacimiento(fechaNac);
        d.setSexo(sexo);
        d.setEsTutor(esTutor);
        d.setEstadoCivil(up(estadoCivil));
        d.setDomicilio(up(domicilio));
        d.setLocalidad(up(localidad));
        d.setMunicipio(municipio != null && !municipio.isBlank() ? municipio.toUpperCase().trim() : "PLAYA VICENTE");
        d.setEntidadFed(entidad != null ? entidad.toUpperCase().trim() : "VERACRUZ");
        d.setTelefono(telefono);
        d.setCodigoPostal(cp);
        d.setOcupacion(up(ocupacion));
        d.setNivelEstudios(up(nivel));
        d.setGrado(up(grado));
        d.setSabeLeerEscribir(sabeLeer);
        return d;
    }

    private DatosFamiliares clonar(DatosFamiliares src) {
        DatosFamiliares d = new DatosFamiliares();
        d.setNombre(src.getNombre());
        d.setCurp(src.getCurp());
        d.setFechaNacimiento(src.getFechaNacimiento());
        d.setSexo(src.getSexo());
        d.setEsTutor(true);
        d.setEstadoCivil(src.getEstadoCivil());
        d.setDomicilio(src.getDomicilio());
        d.setLocalidad(src.getLocalidad());
        d.setEntidadFed(src.getEntidadFed());
        d.setTelefono(src.getTelefono());
        d.setCodigoPostal(src.getCodigoPostal());
        d.setOcupacion(src.getOcupacion());
        d.setNivelEstudios(src.getNivelEstudios());
        d.setGrado(src.getGrado());
        d.setSabeLeerEscribir(src.getSabeLeerEscribir());
        return d;
    }

    // ─── GETTERS Y SETTERS ────────────────────────────────────────────
    public InscripcionRequest() {}

    public String getTurno() { return turno; }
    public void setTurno(String v) { this.turno = v; }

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

    public String getMadreNombre() { return madreNombre; }
    public void setMadreNombre(String v) { this.madreNombre = v; }

    public String getMadreCurp() { return madreCurp; }
    public void setMadreCurp(String v) { this.madreCurp = v; }

    public LocalDate getMadreFechaNac() { return madreFechaNac; }
    public void setMadreFechaNac(LocalDate v) { this.madreFechaNac = v; }

    public String getMadreSexo() { return madreSexo; }
    public void setMadreSexo(String v) { this.madreSexo = v; }

    public Boolean getMadreEsTutor() { return madreEsTutor; }
    public void setMadreEsTutor(Boolean v) { this.madreEsTutor = v; }

    public String getMadreEstadoCivil() { return madreEstadoCivil; }
    public void setMadreEstadoCivil(String v) { this.madreEstadoCivil = v; }

    public String getMadreDomicilio() { return madreDomicilio; }
    public void setMadreDomicilio(String v) { this.madreDomicilio = v; }

    public String getMadreLocalidad() { return madreLocalidad; }
    public void setMadreLocalidad(String v) { this.madreLocalidad = v; }

    public String getMadreMunicipio() { return madreMunicipio; }
    public void setMadreMunicipio(String v) { this.madreMunicipio = v; }

    public String getMadreEntidad() { return madreEntidad; }
    public void setMadreEntidad(String v) { this.madreEntidad = v; }

    public String getMadreTelefono() { return madreTelefono; }
    public void setMadreTelefono(String v) { this.madreTelefono = v; }

    public String getMadreCp() { return madreCp; }
    public void setMadreCp(String v) { this.madreCp = v; }

    public String getMadreOcupacion() { return madreOcupacion; }
    public void setMadreOcupacion(String v) { this.madreOcupacion = v; }

    public String getMadreNivelEstudios() { return madreNivelEstudios; }
    public void setMadreNivelEstudios(String v) { this.madreNivelEstudios = v; }

    public String getMadreGrado() { return madreGrado; }
    public void setMadreGrado(String v) { this.madreGrado = v; }

    public Boolean getMadreSabeLeer() { return madreSabeLeer; }
    public void setMadreSabeLeer(Boolean v) { this.madreSabeLeer = v; }

    public String getPadreNombre() { return padreNombre; }
    public void setPadreNombre(String v) { this.padreNombre = v; }

    public String getPadreCurp() { return padreCurp; }
    public void setPadreCurp(String v) { this.padreCurp = v; }

    public LocalDate getPadreFechaNac() { return padreFechaNac; }
    public void setPadreFechaNac(LocalDate v) { this.padreFechaNac = v; }

    public String getPadreSexo() { return padreSexo; }
    public void setPadreSexo(String v) { this.padreSexo = v; }

    public Boolean getPadreEsTutor() { return padreEsTutor; }
    public void setPadreEsTutor(Boolean v) { this.padreEsTutor = v; }

    public String getPadreEstadoCivil() { return padreEstadoCivil; }
    public void setPadreEstadoCivil(String v) { this.padreEstadoCivil = v; }

    public String getPadreDomicilio() { return padreDomicilio; }
    public void setPadreDomicilio(String v) { this.padreDomicilio = v; }

    public String getPadreLocalidad() { return padreLocalidad; }
    public void setPadreLocalidad(String v) { this.padreLocalidad = v; }

    public String getPadreMunicipio() { return padreMunicipio; }
    public void setPadreMunicipio(String v) { this.padreMunicipio = v; }

    public String getPadreEntidad() { return padreEntidad; }
    public void setPadreEntidad(String v) { this.padreEntidad = v; }

    public String getPadreTelefono() { return padreTelefono; }
    public void setPadreTelefono(String v) { this.padreTelefono = v; }

    public String getPadreCp() { return padreCp; }
    public void setPadreCp(String v) { this.padreCp = v; }

    public String getPadreOcupacion() { return padreOcupacion; }
    public void setPadreOcupacion(String v) { this.padreOcupacion = v; }

    public String getPadreNivelEstudios() { return padreNivelEstudios; }
    public void setPadreNivelEstudios(String v) { this.padreNivelEstudios = v; }

    public String getPadreGrado() { return padreGrado; }
    public void setPadreGrado(String v) { this.padreGrado = v; }

    public Boolean getPadreSabeLeer() { return padreSabeLeer; }
    public void setPadreSabeLeer(Boolean v) { this.padreSabeLeer = v; }

    public String getTutorNombre() { return tutorNombre; }
    public void setTutorNombre(String v) { this.tutorNombre = v; }

    public String getTutorCurp() { return tutorCurp; }
    public void setTutorCurp(String v) { this.tutorCurp = v; }

    public LocalDate getTutorFechaNac() { return tutorFechaNac; }
    public void setTutorFechaNac(LocalDate v) { this.tutorFechaNac = v; }

    public String getTutorSexo() { return tutorSexo; }
    public void setTutorSexo(String v) { this.tutorSexo = v; }

    public Boolean getTutorEsTutor() { return tutorEsTutor; }
    public void setTutorEsTutor(Boolean v) { this.tutorEsTutor = v; }

    public String getTutorEstadoCivil() { return tutorEstadoCivil; }
    public void setTutorEstadoCivil(String v) { this.tutorEstadoCivil = v; }

    public String getTutorDomicilio() { return tutorDomicilio; }
    public void setTutorDomicilio(String v) { this.tutorDomicilio = v; }

    public String getTutorLocalidad() { return tutorLocalidad; }
    public void setTutorLocalidad(String v) { this.tutorLocalidad = v; }

    public String getTutorMunicipio() { return tutorMunicipio; }
    public void setTutorMunicipio(String v) { this.tutorMunicipio = v; }

    public String getTutorEntidad() { return tutorEntidad; }
    public void setTutorEntidad(String v) { this.tutorEntidad = v; }

    public String getTutorTelefono() { return tutorTelefono; }
    public void setTutorTelefono(String v) { this.tutorTelefono = v; }

    public String getTutorCp() { return tutorCp; }
    public void setTutorCp(String v) { this.tutorCp = v; }

    public String getTutorOcupacion() { return tutorOcupacion; }
    public void setTutorOcupacion(String v) { this.tutorOcupacion = v; }

    public String getTutorNivelEstudios() { return tutorNivelEstudios; }
    public void setTutorNivelEstudios(String v) { this.tutorNivelEstudios = v; }

    public String getTutorGrado() { return tutorGrado; }
    public void setTutorGrado(String v) { this.tutorGrado = v; }

    public Boolean getTutorSabeLeer() { return tutorSabeLeer; }
    public void setTutorSabeLeer(Boolean v) { this.tutorSabeLeer = v; }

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
}

