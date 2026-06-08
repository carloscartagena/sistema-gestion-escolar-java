package com.carloscartagena.escolar.model;

import java.time.LocalDateTime;

/**
 * Modelo que representa una Inscripción a materia.
 */
public class Inscripcion {
    private int id;
    private int estudianteId;
    private int materiaId;
    private int gestionId;
    private int docenteId;
    private String estado; // INSCRITO, APROBADO, REPROBADO, RETIRADO
    private LocalDateTime fechaInscripcion;

    // Campos auxiliares para display
    private String nombreEstudiante;
    private String nombreMateria;
    private String codigoMateria;
    private String nombreDocente;
    private String nombreGestion;

    public Inscripcion() {}

    public Inscripcion(int estudianteId, int materiaId, int gestionId, int docenteId) {
        this.estudianteId = estudianteId;
        this.materiaId = materiaId;
        this.gestionId = gestionId;
        this.docenteId = docenteId;
        this.estado = "INSCRITO";
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getEstudianteId() { return estudianteId; }
    public void setEstudianteId(int estudianteId) { this.estudianteId = estudianteId; }

    public int getMateriaId() { return materiaId; }
    public void setMateriaId(int materiaId) { this.materiaId = materiaId; }

    public int getGestionId() { return gestionId; }
    public void setGestionId(int gestionId) { this.gestionId = gestionId; }

    public int getDocenteId() { return docenteId; }
    public void setDocenteId(int docenteId) { this.docenteId = docenteId; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public LocalDateTime getFechaInscripcion() { return fechaInscripcion; }
    public void setFechaInscripcion(LocalDateTime fechaInscripcion) { this.fechaInscripcion = fechaInscripcion; }

    public String getNombreEstudiante() { return nombreEstudiante; }
    public void setNombreEstudiante(String nombreEstudiante) { this.nombreEstudiante = nombreEstudiante; }

    public String getNombreMateria() { return nombreMateria; }
    public void setNombreMateria(String nombreMateria) { this.nombreMateria = nombreMateria; }

    public String getCodigoMateria() { return codigoMateria; }
    public void setCodigoMateria(String codigoMateria) { this.codigoMateria = codigoMateria; }

    public String getNombreDocente() { return nombreDocente; }
    public void setNombreDocente(String nombreDocente) { this.nombreDocente = nombreDocente; }

    public String getNombreGestion() { return nombreGestion; }
    public void setNombreGestion(String nombreGestion) { this.nombreGestion = nombreGestion; }

    @Override
    public String toString() {
        return String.format("[%s] %s - Docente: %s | Estado: %s",
                codigoMateria != null ? codigoMateria : String.valueOf(materiaId),
                nombreMateria != null ? nombreMateria : "",
                nombreDocente != null ? nombreDocente : String.valueOf(docenteId),
                estado);
    }
}
