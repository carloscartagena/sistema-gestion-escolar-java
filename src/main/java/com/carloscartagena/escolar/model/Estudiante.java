package com.carloscartagena.escolar.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Modelo que representa un Estudiante universitario.
 */
public class Estudiante {
    private int id;
    private String codigo;
    private String ci;
    private String nombre;
    private String apellido;
    private int carreraId;
    private int semestreActual;
    private String estado; // REGULAR, IRREGULAR, EGRESADO
    private String email;
    private String telefono;
    private LocalDate fechaIngreso;
    private boolean activo;
    private LocalDateTime createdAt;

    // Campos auxiliares
    private String nombreCarrera;

    public Estudiante() {}

    public Estudiante(int id, String codigo, String ci, String nombre, String apellido,
                      int carreraId, int semestreActual, String estado) {
        this.id = id;
        this.codigo = codigo;
        this.ci = ci;
        this.nombre = nombre;
        this.apellido = apellido;
        this.carreraId = carreraId;
        this.semestreActual = semestreActual;
        this.estado = estado;
    }

    /**
     * Retorna el nombre completo del estudiante.
     */
    public String getNombreCompleto() {
        return String.format("%s %s", nombre, apellido);
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getCi() { return ci; }
    public void setCi(String ci) { this.ci = ci; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }

    public int getCarreraId() { return carreraId; }
    public void setCarreraId(int carreraId) { this.carreraId = carreraId; }

    public int getSemestreActual() { return semestreActual; }
    public void setSemestreActual(int semestreActual) { this.semestreActual = semestreActual; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public LocalDate getFechaIngreso() { return fechaIngreso; }
    public void setFechaIngreso(LocalDate fechaIngreso) { this.fechaIngreso = fechaIngreso; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getNombreCarrera() { return nombreCarrera; }
    public void setNombreCarrera(String nombreCarrera) { this.nombreCarrera = nombreCarrera; }

    @Override
    public String toString() {
        return String.format("[%s] %s | CI: %s | Sem: %d | Estado: %s",
                codigo, getNombreCompleto(), ci, semestreActual, estado);
    }
}
