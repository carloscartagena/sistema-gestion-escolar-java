package com.carloscartagena.escolar.model;

import java.time.LocalDateTime;

/**
 * Modelo que representa una Carrera universitaria.
 */
public class Carrera {
    private int id;
    private String nombre;
    private String codigo;
    private int duracionSemestres;
    private String descripcion;
    private boolean activa;
    private LocalDateTime createdAt;

    public Carrera() {}

    public Carrera(int id, String nombre, String codigo, int duracionSemestres) {
        this.id = id;
        this.nombre = nombre;
        this.codigo = codigo;
        this.duracionSemestres = duracionSemestres;
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public int getDuracionSemestres() { return duracionSemestres; }
    public void setDuracionSemestres(int duracionSemestres) { this.duracionSemestres = duracionSemestres; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public boolean isActiva() { return activa; }
    public void setActiva(boolean activa) { this.activa = activa; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return String.format("[%s] %s (%d semestres)", codigo, nombre, duracionSemestres);
    }
}
