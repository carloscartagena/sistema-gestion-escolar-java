package com.carloscartagena.escolar.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Modelo que representa una Gestión académica (semestre).
 * En Bolivia se manejan gestiones semestrales: I (febrero-junio) y II (julio-diciembre).
 */
public class Gestion {
    private int id;
    private int anio;
    private String semestre; // I o II
    private boolean activa;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private LocalDateTime createdAt;

    public Gestion() {}

    public Gestion(int id, int anio, String semestre, boolean activa) {
        this.id = id;
        this.anio = anio;
        this.semestre = semestre;
        this.activa = activa;
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getAnio() { return anio; }
    public void setAnio(int anio) { this.anio = anio; }

    public String getSemestre() { return semestre; }
    public void setSemestre(String semestre) { this.semestre = semestre; }

    public boolean isActiva() { return activa; }
    public void setActiva(boolean activa) { this.activa = activa; }

    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }

    public LocalDate getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDate fechaFin) { this.fechaFin = fechaFin; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getNombreCompleto() {
        return String.format("Gestión %s/%d", semestre, anio);
    }

    @Override
    public String toString() {
        return String.format("Gestión %s/%d %s", semestre, anio, activa ? "(ACTIVA)" : "");
    }
}
