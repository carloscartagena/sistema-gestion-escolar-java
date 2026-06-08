package com.carloscartagena.escolar.model;

import java.time.LocalDateTime;

/**
 * Modelo que representa las Notas de un estudiante.
 * Sistema de calificación boliviano: nota mínima de aprobación 51/100.
 * Ponderación: Primer Parcial 25% + Segundo Parcial 25% + Examen Final 30% + Prácticas 20%
 */
public class Nota {
    private int id;
    private int inscripcionId;
    private double primerParcial;
    private double segundoParcial;
    private double examenFinal;
    private double practicas;
    private double notaFinal;
    private boolean aprobado;
    private String observaciones;
    private LocalDateTime fechaRegistro;

    // Campos auxiliares para display
    private String nombreEstudiante;
    private String codigoEstudiante;
    private String nombreMateria;
    private String codigoMateria;

    // Constantes del sistema de calificación boliviano
    public static final double PESO_PRIMER_PARCIAL = 0.25;
    public static final double PESO_SEGUNDO_PARCIAL = 0.25;
    public static final double PESO_EXAMEN_FINAL = 0.30;
    public static final double PESO_PRACTICAS = 0.20;
    public static final double NOTA_MINIMA_APROBACION = 51.0;

    public Nota() {}

    public Nota(int inscripcionId, double primerParcial, double segundoParcial,
                double examenFinal, double practicas) {
        this.inscripcionId = inscripcionId;
        this.primerParcial = primerParcial;
        this.segundoParcial = segundoParcial;
        this.examenFinal = examenFinal;
        this.practicas = practicas;
        calcularNotaFinal();
    }

    /**
     * Calcula la nota final según la ponderación del sistema boliviano:
     * 25% Primer Parcial + 25% Segundo Parcial + 30% Examen Final + 20% Prácticas
     */
    public void calcularNotaFinal() {
        this.notaFinal = (primerParcial * PESO_PRIMER_PARCIAL)
                + (segundoParcial * PESO_SEGUNDO_PARCIAL)
                + (examenFinal * PESO_EXAMEN_FINAL)
                + (practicas * PESO_PRACTICAS);
        this.notaFinal = Math.round(this.notaFinal * 100.0) / 100.0;
        this.aprobado = isAprobado();
    }

    /**
     * Determina si el estudiante aprobó la materia.
     * En Bolivia, la nota mínima de aprobación es 51/100.
     */
    public boolean isAprobado() {
        return this.notaFinal >= NOTA_MINIMA_APROBACION;
    }

    /**
     * Retorna la calificación literal según la nota.
     */
    public String getCalificacionLiteral() {
        if (notaFinal >= 90) return "EXCELENTE";
        if (notaFinal >= 80) return "MUY BUENO";
        if (notaFinal >= 70) return "BUENO";
        if (notaFinal >= 60) return "SUFICIENTE";
        if (notaFinal >= 51) return "APROBADO";
        return "REPROBADO";
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getInscripcionId() { return inscripcionId; }
    public void setInscripcionId(int inscripcionId) { this.inscripcionId = inscripcionId; }

    public double getPrimerParcial() { return primerParcial; }
    public void setPrimerParcial(double primerParcial) { this.primerParcial = primerParcial; }

    public double getSegundoParcial() { return segundoParcial; }
    public void setSegundoParcial(double segundoParcial) { this.segundoParcial = segundoParcial; }

    public double getExamenFinal() { return examenFinal; }
    public void setExamenFinal(double examenFinal) { this.examenFinal = examenFinal; }

    public double getPracticas() { return practicas; }
    public void setPracticas(double practicas) { this.practicas = practicas; }

    public double getNotaFinal() { return notaFinal; }
    public void setNotaFinal(double notaFinal) { this.notaFinal = notaFinal; }

    public void setAprobado(boolean aprobado) { this.aprobado = aprobado; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }

    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    public String getNombreEstudiante() { return nombreEstudiante; }
    public void setNombreEstudiante(String nombreEstudiante) { this.nombreEstudiante = nombreEstudiante; }

    public String getCodigoEstudiante() { return codigoEstudiante; }
    public void setCodigoEstudiante(String codigoEstudiante) { this.codigoEstudiante = codigoEstudiante; }

    public String getNombreMateria() { return nombreMateria; }
    public void setNombreMateria(String nombreMateria) { this.nombreMateria = nombreMateria; }

    public String getCodigoMateria() { return codigoMateria; }
    public void setCodigoMateria(String codigoMateria) { this.codigoMateria = codigoMateria; }

    @Override
    public String toString() {
        return String.format("P1:%.1f | P2:%.1f | EF:%.1f | Pr:%.1f | Final:%.2f | %s",
                primerParcial, segundoParcial, examenFinal, practicas, notaFinal,
                isAprobado() ? "APROBADO" : "REPROBADO");
    }
}
