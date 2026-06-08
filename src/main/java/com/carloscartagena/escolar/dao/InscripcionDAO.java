package com.carloscartagena.escolar.dao;

import com.carloscartagena.escolar.config.DatabaseConfig;
import com.carloscartagena.escolar.model.Inscripcion;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO para operaciones de Inscripciones.
 */
public class InscripcionDAO {
    private static final Logger logger = LoggerFactory.getLogger(InscripcionDAO.class);
    private final DatabaseConfig db = DatabaseConfig.getInstance();

    /**
     * Inscribe un estudiante en una materia con validación de duplicados.
     */
    public Inscripcion inscribir(Inscripcion inscripcion) throws SQLException {
        // Verificar si ya está inscrito
        if (existeInscripcion(inscripcion.getEstudianteId(),
                inscripcion.getMateriaId(), inscripcion.getGestionId())) {
            throw new SQLException("El estudiante ya está inscrito en esta materia para la gestión actual");
        }

        String sql = """
            INSERT INTO inscripciones (estudiante_id, materia_id, gestion_id, docente_id, estado)
            VALUES (?, ?, ?, ?, 'INSCRITO')
            """;

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, inscripcion.getEstudianteId());
            ps.setInt(2, inscripcion.getMateriaId());
            ps.setInt(3, inscripcion.getGestionId());
            ps.setInt(4, inscripcion.getDocenteId());

            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                inscripcion.setId(rs.getInt(1));
            }
            inscripcion.setEstado("INSCRITO");

            logger.info("Inscripción registrada: Estudiante={}, Materia={}",
                    inscripcion.getEstudianteId(), inscripcion.getMateriaId());
            return inscripcion;
        }
    }

    /**
     * Verifica si ya existe una inscripción.
     */
    public boolean existeInscripcion(int estudianteId, int materiaId, int gestionId) throws SQLException {
        String sql = """
            SELECT COUNT(*) FROM inscripciones 
            WHERE estudiante_id = ? AND materia_id = ? AND gestion_id = ?
            """;

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, estudianteId);
            ps.setInt(2, materiaId);
            ps.setInt(3, gestionId);

            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1) > 0;
        }
    }

    /**
     * Busca inscripción por ID.
     */
    public Optional<Inscripcion> findById(int id) throws SQLException {
        String sql = """
            SELECT i.*, m.nombre as nombre_materia, m.codigo as codigo_materia,
                   CONCAT(d.titulo, ' ', d.nombre, ' ', d.apellido) as nombre_docente,
                   CONCAT('Gestión ', g.semestre, '/', g.anio) as nombre_gestion
            FROM inscripciones i
            JOIN materias m ON i.materia_id = m.id
            JOIN docentes d ON i.docente_id = d.id
            JOIN gestiones g ON i.gestion_id = g.id
            WHERE i.id = ?
            """;

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return Optional.of(mapResultSet(rs));
            }
            return Optional.empty();
        }
    }

    /**
     * Lista inscripciones por estudiante en la gestión activa.
     */
    public List<Inscripcion> findByEstudiante(int estudianteId) throws SQLException {
        String sql = """
            SELECT i.*, m.nombre as nombre_materia, m.codigo as codigo_materia,
                   CONCAT(d.titulo, ' ', d.nombre, ' ', d.apellido) as nombre_docente,
                   CONCAT('Gestión ', g.semestre, '/', g.anio) as nombre_gestion
            FROM inscripciones i
            JOIN materias m ON i.materia_id = m.id
            JOIN docentes d ON i.docente_id = d.id
            JOIN gestiones g ON i.gestion_id = g.id
            WHERE i.estudiante_id = ? AND g.activa = TRUE
            ORDER BY m.nombre
            """;

        List<Inscripcion> inscripciones = new ArrayList<>();

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, estudianteId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                inscripciones.add(mapResultSet(rs));
            }
        }
        return inscripciones;
    }

    /**
     * Lista inscripciones por materia y gestión.
     */
    public List<Inscripcion> findByMateriaGestion(int materiaId, int gestionId) throws SQLException {
        String sql = """
            SELECT i.*, m.nombre as nombre_materia, m.codigo as codigo_materia,
                   CONCAT(d.titulo, ' ', d.nombre, ' ', d.apellido) as nombre_docente,
                   CONCAT('Gestión ', g.semestre, '/', g.anio) as nombre_gestion,
                   CONCAT(e.nombre, ' ', e.apellido) as nombre_estudiante
            FROM inscripciones i
            JOIN materias m ON i.materia_id = m.id
            JOIN docentes d ON i.docente_id = d.id
            JOIN gestiones g ON i.gestion_id = g.id
            JOIN estudiantes e ON i.estudiante_id = e.id
            WHERE i.materia_id = ? AND i.gestion_id = ?
            ORDER BY e.apellido, e.nombre
            """;

        List<Inscripcion> inscripciones = new ArrayList<>();

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, materiaId);
            ps.setInt(2, gestionId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Inscripcion insc = mapResultSet(rs);
                insc.setNombreEstudiante(rs.getString("nombre_estudiante"));
                inscripciones.add(insc);
            }
        }
        return inscripciones;
    }

    /**
     * Actualiza el estado de una inscripción.
     */
    public void updateEstado(int inscripcionId, String estado) throws SQLException {
        String sql = "UPDATE inscripciones SET estado = ? WHERE id = ?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, estado);
            ps.setInt(2, inscripcionId);
            ps.executeUpdate();
        }
    }

    /**
     * Obtiene la gestión activa.
     */
    public int getGestionActivaId() throws SQLException {
        String sql = "SELECT id FROM gestiones WHERE activa = TRUE LIMIT 1";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt("id");
            }
            throw new SQLException("No hay gestión activa configurada");
        }
    }

    private Inscripcion mapResultSet(ResultSet rs) throws SQLException {
        Inscripcion i = new Inscripcion();
        i.setId(rs.getInt("id"));
        i.setEstudianteId(rs.getInt("estudiante_id"));
        i.setMateriaId(rs.getInt("materia_id"));
        i.setGestionId(rs.getInt("gestion_id"));
        i.setDocenteId(rs.getInt("docente_id"));
        i.setEstado(rs.getString("estado"));
        i.setNombreMateria(rs.getString("nombre_materia"));
        i.setCodigoMateria(rs.getString("codigo_materia"));
        i.setNombreDocente(rs.getString("nombre_docente"));
        i.setNombreGestion(rs.getString("nombre_gestion"));
        return i;
    }
}
