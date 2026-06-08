package com.carloscartagena.escolar.model;

import java.time.LocalDateTime;

/**
 * Modelo que representa una Materia del plan de estudios.
 */
public class Materia {
    private int id;
    private String codigo;
    private String nombre;
    private int carreraId;
    private int semestre;
    private int creditos;
    private int horasSemana;
    private Integer prerequisitoId;
    private boolean activa;
    private LocalDateTime createdAt;

    // Campos auxiliares para display
    private String nombreCarrera;

    public Materia() {}

    public Materia(int id, String codigo, String nombre, int carreraId, int semestre, int creditos, int horasSemana) {
        this.id = id;
        this.codigo = codigo;
        this.nombre = nombre;
        this.carreraId = carreraId;
        this.semestre = semestre;
        this.creditos = creditos;
        this.horasSemana = horasSemana;
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public int getCarreraId() { return carreraId; }
    public void setCarreraId(int carreraId) { this.carreraId = carreraId; }

    public int getSemestre() { return semestre; }
    public void setSemestre(int semestre) { this.semestre = semestre; }

    public int getCreditos() { return creditos; }
    public void setCreditos(int creditos) { this.creditos = creditos; }

    public int getHorasSemana() { return horasSemana; }
    public void setHorasSemana(int horasSemana) { this.horasSemana = horasSemana; }

    public Integer getPrerequisito() { return prerequisitoId; }
    public void setPrerequisito(Integer prerequisitoId) { this.prerequisitoId = prerequisitoId; }

    public boolean isActiva() { return activa; }
    public void setActiva(boolean activa) { this.activa = activa; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getNombreCarrera() { return nombreCarrera; }
    public void setNombreCarrera(String nombreCarrera) { this.nombreCarrera = nombreCarrera; }

    @Override
    public String toString() {
        return String.format("[%s] %s - Sem.%d (%d créditos, %d hrs/sem)",
                codigo, nombre, semestre, creditos, horasSemana);
    }
}
