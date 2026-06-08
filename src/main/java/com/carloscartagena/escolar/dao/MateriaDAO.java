package com.carloscartagena.escolar.dao;

import com.carloscartagena.escolar.config.DatabaseConfig;
import com.carloscartagena.escolar.model.Materia;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO para operaciones CRUD de Materias.
 */
public class MateriaDAO {
    private static final Logger logger = LoggerFactory.getLogger(MateriaDAO.class);
    private final DatabaseConfig db = DatabaseConfig.getInstance();

    /**
     * Crea una nueva materia.
     */
    public Materia create(Materia materia) throws SQLException {
        String sql = """
            INSERT INTO materias (codigo, nombre, carrera_id, semestre, creditos, horas_semana, prerequisito_id)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, materia.getCodigo());
            ps.setString(2, materia.getNombre());
            ps.setInt(3, materia.getCarreraId());
            ps.setInt(4, materia.getSemestre());
            ps.setInt(5, materia.getCreditos());
            ps.setInt(6, materia.getHorasSemana());
            if (materia.getPrerequisito() != null) {
                ps.setInt(7, materia.getPrerequisito());
            } else {
                ps.setNull(7, Types.INTEGER);
            }

            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                materia.setId(rs.getInt(1));
            }

            logger.info("Materia creada: {}", materia.getCodigo());
            return materia;
        }
    }

    /**
     * Busca materia por ID.
     */
    public Optional<Materia> findById(int id) throws SQLException {
        String sql = """
            SELECT m.*, c.nombre as nombre_carrera 
            FROM materias m 
            JOIN carreras c ON m.carrera_id = c.id 
            WHERE m.id = ?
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
     * Busca materia por código.
     */
    public Optional<Materia> findByCodigo(String codigo) throws SQLException {
        String sql = """
            SELECT m.*, c.nombre as nombre_carrera 
            FROM materias m 
            JOIN carreras c ON m.carrera_id = c.id 
            WHERE m.codigo = ?
            """;

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return Optional.of(mapResultSet(rs));
            }
            return Optional.empty();
        }
    }

    /**
     * Lista todas las materias activas.
     */
    public List<Materia> findAll() throws SQLException {
        String sql = """
            SELECT m.*, c.nombre as nombre_carrera 
            FROM materias m 
            JOIN carreras c ON m.carrera_id = c.id 
            WHERE m.activa = TRUE
            ORDER BY c.nombre, m.semestre, m.nombre
            """;

        List<Materia> materias = new ArrayList<>();

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                materias.add(mapResultSet(rs));
            }
        }
        return materias;
    }

    /**
     * Lista materias por carrera.
     */
    public List<Materia> findByCarrera(int carreraId) throws SQLException {
        String sql = """
            SELECT m.*, c.nombre as nombre_carrera 
            FROM materias m 
            JOIN carreras c ON m.carrera_id = c.id 
            WHERE m.carrera_id = ? AND m.activa = TRUE
            ORDER BY m.semestre, m.nombre
            """;

        List<Materia> materias = new ArrayList<>();

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, carreraId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                materias.add(mapResultSet(rs));
            }
        }
        return materias;
    }

    /**
     * Lista materias por semestre y carrera.
     */
    public List<Materia> findBySemestre(int carreraId, int semestre) throws SQLException {
        String sql = """
            SELECT m.*, c.nombre as nombre_carrera 
            FROM materias m 
            JOIN carreras c ON m.carrera_id = c.id 
            WHERE m.carrera_id = ? AND m.semestre = ? AND m.activa = TRUE
            ORDER BY m.nombre
            """;

        List<Materia> materias = new ArrayList<>();

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, carreraId);
            ps.setInt(2, semestre);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                materias.add(mapResultSet(rs));
            }
        }
        return materias;
    }

    /**
     * Actualiza una materia.
     */
    public void update(Materia materia) throws SQLException {
        String sql = """
            UPDATE materias 
            SET nombre=?, creditos=?, horas_semana=?, prerequisito_id=?
            WHERE id=?
            """;

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, materia.getNombre());
            ps.setInt(2, materia.getCreditos());
            ps.setInt(3, materia.getHorasSemana());
            if (materia.getPrerequisito() != null) {
                ps.setInt(4, materia.getPrerequisito());
            } else {
                ps.setNull(4, Types.INTEGER);
            }
            ps.setInt(5, materia.getId());

            ps.executeUpdate();
            logger.info("Materia actualizada: {}", materia.getCodigo());
        }
    }

    /**
     * Elimina (desactiva) una materia.
     */
    public void delete(int id) throws SQLException {
        String sql = "UPDATE materias SET activa = FALSE WHERE id = ?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
            logger.info("Materia desactivada: ID={}", id);
        }
    }

    private Materia mapResultSet(ResultSet rs) throws SQLException {
        Materia m = new Materia();
        m.setId(rs.getInt("id"));
        m.setCodigo(rs.getString("codigo"));
        m.setNombre(rs.getString("nombre"));
        m.setCarreraId(rs.getInt("carrera_id"));
        m.setSemestre(rs.getInt("semestre"));
        m.setCreditos(rs.getInt("creditos"));
        m.setHorasSemana(rs.getInt("horas_semana"));
        int prereq = rs.getInt("prerequisito_id");
        if (!rs.wasNull()) {
            m.setPrerequisito(prereq);
        }
        m.setActiva(rs.getBoolean("activa"));
        m.setNombreCarrera(rs.getString("nombre_carrera"));
        return m;
    }
}
