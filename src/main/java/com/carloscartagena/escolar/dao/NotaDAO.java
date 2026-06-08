package com.carloscartagena.escolar.dao;

import com.carloscartagena.escolar.config.DatabaseConfig;
import com.carloscartagena.escolar.model.Nota;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO para operaciones de Notas.
 */
public class NotaDAO {
    private static final Logger logger = LoggerFactory.getLogger(NotaDAO.class);
    private final DatabaseConfig db = DatabaseConfig.getInstance();

    /**
     * Registra notas para una inscripción.
     */
    public Nota registrar(Nota nota) throws SQLException {
        // Calcular nota final antes de guardar
        nota.calcularNotaFinal();

        String sql = """
            INSERT INTO notas (inscripcion_id, primer_parcial, segundo_parcial, 
                              examen_final, practicas, nota_final, aprobado, observaciones)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, nota.getInscripcionId());
            ps.setDouble(2, nota.getPrimerParcial());
            ps.setDouble(3, nota.getSegundoParcial());
            ps.setDouble(4, nota.getExamenFinal());
            ps.setDouble(5, nota.getPracticas());
            ps.setDouble(6, nota.getNotaFinal());
            ps.setBoolean(7, nota.isAprobado());
            ps.setString(8, nota.getObservaciones());

            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                nota.setId(rs.getInt(1));
            }

            logger.info("Notas registradas: Inscripción={}, Final={}, Aprobado={}",
                    nota.getInscripcionId(), nota.getNotaFinal(), nota.isAprobado());
            return nota;
        }
    }

    /**
     * Actualiza notas existentes.
     */
    public void update(Nota nota) throws SQLException {
        nota.calcularNotaFinal();

        String sql = """
            UPDATE notas 
            SET primer_parcial=?, segundo_parcial=?, examen_final=?, 
                practicas=?, nota_final=?, aprobado=?, observaciones=?
            WHERE id=?
            """;

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDouble(1, nota.getPrimerParcial());
            ps.setDouble(2, nota.getSegundoParcial());
            ps.setDouble(3, nota.getExamenFinal());
            ps.setDouble(4, nota.getPracticas());
            ps.setDouble(5, nota.getNotaFinal());
            ps.setBoolean(6, nota.isAprobado());
            ps.setString(7, nota.getObservaciones());
            ps.setInt(8, nota.getId());

            ps.executeUpdate();
            logger.info("Notas actualizadas: ID={}, Final={}", nota.getId(), nota.getNotaFinal());
        }
    }

    /**
     * Busca nota por inscripción ID.
     */
    public Optional<Nota> findByInscripcionId(int inscripcionId) throws SQLException {
        String sql = "SELECT * FROM notas WHERE inscripcion_id = ?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, inscripcionId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return Optional.of(mapResultSet(rs));
            }
            return Optional.empty();
        }
    }

    /**
     * Obtiene el boletín de notas de un estudiante para la gestión activa.
     */
    public List<Nota> getBoletin(int estudianteId) throws SQLException {
        String sql = """
            SELECT n.*, m.nombre as nombre_materia, m.codigo as codigo_materia,
                   CONCAT(e.nombre, ' ', e.apellido) as nombre_estudiante, e.codigo as codigo_estudiante
            FROM notas n
            JOIN inscripciones i ON n.inscripcion_id = i.id
            JOIN materias m ON i.materia_id = m.id
            JOIN estudiantes e ON i.estudiante_id = e.id
            JOIN gestiones g ON i.gestion_id = g.id
            WHERE i.estudiante_id = ? AND g.activa = TRUE
            ORDER BY m.nombre
            """;

        List<Nota> boletin = new ArrayList<>();

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, estudianteId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Nota nota = mapResultSet(rs);
                nota.setNombreMateria(rs.getString("nombre_materia"));
                nota.setCodigoMateria(rs.getString("codigo_materia"));
                nota.setNombreEstudiante(rs.getString("nombre_estudiante"));
                nota.setCodigoEstudiante(rs.getString("codigo_estudiante"));
                boletin.add(nota);
            }
        }
        return boletin;
    }

    /**
     * Obtiene el ranking de estudiantes por materia en la gestión activa.
     */
    public List<Nota> getRanking(int materiaId) throws SQLException {
        String sql = """
            SELECT n.*, m.nombre as nombre_materia, m.codigo as codigo_materia,
                   CONCAT(e.nombre, ' ', e.apellido) as nombre_estudiante, e.codigo as codigo_estudiante
            FROM notas n
            JOIN inscripciones i ON n.inscripcion_id = i.id
            JOIN materias m ON i.materia_id = m.id
            JOIN estudiantes e ON i.estudiante_id = e.id
            JOIN gestiones g ON i.gestion_id = g.id
            WHERE i.materia_id = ? AND g.activa = TRUE
            ORDER BY n.nota_final DESC
            """;

        List<Nota> ranking = new ArrayList<>();

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, materiaId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Nota nota = mapResultSet(rs);
                nota.setNombreMateria(rs.getString("nombre_materia"));
                nota.setCodigoMateria(rs.getString("codigo_materia"));
                nota.setNombreEstudiante(rs.getString("nombre_estudiante"));
                nota.setCodigoEstudiante(rs.getString("codigo_estudiante"));
                ranking.add(nota);
            }
        }
        return ranking;
    }

    /**
     * Obtiene el promedio general de un estudiante (todas las gestiones).
     */
    public double getPromedio(int estudianteId) throws SQLException {
        String sql = """
            SELECT AVG(n.nota_final) as promedio
            FROM notas n
            JOIN inscripciones i ON n.inscripcion_id = i.id
            WHERE i.estudiante_id = ? AND n.nota_final > 0
            """;

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, estudianteId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return Math.round(rs.getDouble("promedio") * 100.0) / 100.0;
            }
            return 0.0;
        }
    }

    /**
     * Cuenta aprobados y reprobados por materia.
     */
    public int[] getEstadisticasByMateria(int materiaId, int gestionId) throws SQLException {
        String sql = """
            SELECT 
                SUM(CASE WHEN n.aprobado = TRUE THEN 1 ELSE 0 END) as aprobados,
                SUM(CASE WHEN n.aprobado = FALSE THEN 1 ELSE 0 END) as reprobados
            FROM notas n
            JOIN inscripciones i ON n.inscripcion_id = i.id
            WHERE i.materia_id = ? AND i.gestion_id = ?
            """;

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, materiaId);
            ps.setInt(2, gestionId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new int[]{rs.getInt("aprobados"), rs.getInt("reprobados")};
            }
            return new int[]{0, 0};
        }
    }

    private Nota mapResultSet(ResultSet rs) throws SQLException {
        Nota n = new Nota();
        n.setId(rs.getInt("id"));
        n.setInscripcionId(rs.getInt("inscripcion_id"));
        n.setPrimerParcial(rs.getDouble("primer_parcial"));
        n.setSegundoParcial(rs.getDouble("segundo_parcial"));
        n.setExamenFinal(rs.getDouble("examen_final"));
        n.setPracticas(rs.getDouble("practicas"));
        n.setNotaFinal(rs.getDouble("nota_final"));
        n.setAprobado(rs.getBoolean("aprobado"));
        n.setObservaciones(rs.getString("observaciones"));
        return n;
    }
}
