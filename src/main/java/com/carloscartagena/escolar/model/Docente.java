package com.carloscartagena.escolar.model;

import java.time.LocalDateTime;

/**
 * Modelo que representa un Docente universitario.
 */
public class Docente {
    private int id;
    private String ci;
    private String nombre;
    private String apellido;
    private String titulo; // Lic., Ing., MSc., PhD.
    private String especialidad;
    private String email;
    private String telefono;
    private boolean activo;
    private LocalDateTime createdAt;

    public Docente() {}

    public Docente(int id, String ci, String nombre, String apellido, String titulo, String especialidad) {
        this.id = id;
        this.ci = ci;
        this.nombre = nombre;
        this.apellido = apellido;
        this.titulo = titulo;
        this.especialidad = especialidad;
    }

    /**
     * Retorna el nombre completo con título académico.
     * Ejemplo: "Ing. Juan Carlos Mamani Quispe"
     */
    public String getNombreConTitulo() {
        return String.format("%s %s %s", titulo, nombre, apellido);
    }

    /**
     * Retorna el nombre completo sin título.
     */
    public String getNombreCompleto() {
        return String.format("%s %s", nombre, apellido);
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCi() { return ci; }
    public void setCi(String ci) { this.ci = ci; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getEspecialidad() { return especialidad; }
    public void setEspecialidad(String especialidad) { this.especialidad = especialidad; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return String.format("%s | CI: %s | %s", getNombreConTitulo(), ci, especialidad);
    }
}
