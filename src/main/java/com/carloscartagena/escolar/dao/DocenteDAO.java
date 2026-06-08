package com.carloscartagena.escolar.dao;

import com.carloscartagena.escolar.config.DatabaseConfig;
import com.carloscartagena.escolar.model.Docente;
import com.carloscartagena.escolar.model.Materia;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO para operaciones CRUD de Docentes.
 */
public class DocenteDAO {
    private static final Logger logger = LoggerFactory.getLogger(DocenteDAO.class);
    private final DatabaseConfig db = DatabaseConfig.getInstance();

    /**
     * Registra un nuevo docente.
     */
    public Docente create(Docente docente) throws SQLException {
        String sql = """
            INSERT INTO docentes (ci, nombre, apellido, titulo, especialidad, email, telefono)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, docente.getCi());
            ps.setString(2, docente.getNombre());
            ps.setString(3, docente.getApellido());
            ps.setString(4, docente.getTitulo());
            ps.setString(5, docente.getEspecialidad());
            ps.setString(6, docente.getEmail());
            ps.setString(7, docente.getTelefono());

            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                docente.setId(rs.getInt(1));
            }

            logger.info("Docente registrado: {}", docente.getNombreConTitulo());
            return docente;
        }
    }

    /**
     * Busca un docente por ID.
     */
    public Optional<Docente> findById(int id) throws SQLException {
        String sql = "SELECT * FROM docentes WHERE id = ?";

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
     * Busca un docente por CI.
     */
    public Optional<Docente> findByCi(String ci) throws SQLException {
        String sql = "SELECT * FROM docentes WHERE ci = ?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, ci);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return Optional.of(mapResultSet(rs));
            }
            return Optional.empty();
        }
    }

    /**
     * Lista todos los docentes activos.
     */
    public List<Docente> findAll() throws SQLException {
        String sql = "SELECT * FROM docentes WHERE activo = TRUE ORDER BY apellido, nombre";
        List<Docente> docentes = new ArrayList<>();

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                docentes.add(mapResultSet(rs));
            }
        }
        return docentes;
    }

    /**
     * Actualiza datos de un docente.
     */
    public void update(Docente docente) throws SQLException {
        String sql = """
            UPDATE docentes 
            SET nombre=?, apellido=?, titulo=?, especialidad=?, email=?, telefono=?
            WHERE id=?
            """;

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, docente.getNombre());
            ps.setString(2, docente.getApellido());
            ps.setString(3, docente.getTitulo());
            ps.setString(4, docente.getEspecialidad());
            ps.setString(5, docente.getEmail());
            ps.setString(6, docente.getTelefono());
            ps.setInt(7, docente.getId());

            ps.executeUpdate();
            logger.info("Docente actualizado: {}", docente.getNombreConTitulo());
        }
    }

    /**
     * Elimina (desactiva) un docente.
     */
    public void delete(int id) throws SQLException {
        String sql = "UPDATE docentes SET activo = FALSE WHERE id = ?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
            logger.info("Docente desactivado: ID={}", id);
        }
    }

    /**
     * Obtiene las materias asignadas a un docente en la gestión activa.
     */
    public List<Materia> getMaterias(int docenteId) throws SQLException {
        String sql = """
            SELECT DISTINCT m.* 
            FROM materias m
            JOIN inscripciones i ON m.id = i.materia_id
            JOIN gestiones g ON i.gestion_id = g.id
            WHERE i.docente_id = ? AND g.activa = TRUE
            ORDER BY m.semestre, m.nombre
            """;

        List<Materia> materias = new ArrayList<>();

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, docenteId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Materia m = new Materia();
                m.setId(rs.getInt("id"));
                m.setCodigo(rs.getString("codigo"));
                m.setNombre(rs.getString("nombre"));
                m.setCarreraId(rs.getInt("carrera_id"));
                m.setSemestre(rs.getInt("semestre"));
                m.setCreditos(rs.getInt("creditos"));
                m.setHorasSemana(rs.getInt("horas_semana"));
                materias.add(m);
            }
        }
        return materias;
    }

    private Docente mapResultSet(ResultSet rs) throws SQLException {
        Docente d = new Docente();
        d.setId(rs.getInt("id"));
        d.setCi(rs.getString("ci"));
        d.setNombre(rs.getString("nombre"));
        d.setApellido(rs.getString("apellido"));
        d.setTitulo(rs.getString("titulo"));
        d.setEspecialidad(rs.getString("especialidad"));
        d.setEmail(rs.getString("email"));
        d.setTelefono(rs.getString("telefono"));
        d.setActivo(rs.getBoolean("activo"));
        return d;
    }
}
