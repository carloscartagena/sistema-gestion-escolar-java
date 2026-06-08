package com.carloscartagena.escolar.dao;

import com.carloscartagena.escolar.config.DatabaseConfig;
import com.carloscartagena.escolar.model.Estudiante;
import com.carloscartagena.escolar.model.Inscripcion;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO para operaciones CRUD de Estudiantes.
 */
public class EstudianteDAO {
    private static final Logger logger = LoggerFactory.getLogger(EstudianteDAO.class);
    private final DatabaseConfig db = DatabaseConfig.getInstance();

    /**
     * Registra un nuevo estudiante.
     */
    public Estudiante create(Estudiante estudiante) throws SQLException {
        String sql = """
            INSERT INTO estudiantes (codigo, ci, nombre, apellido, carrera_id, 
                                     semestre_actual, estado, email, telefono, fecha_ingreso)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, estudiante.getCodigo());
            ps.setString(2, estudiante.getCi());
            ps.setString(3, estudiante.getNombre());
            ps.setString(4, estudiante.getApellido());
            ps.setInt(5, estudiante.getCarreraId());
            ps.setInt(6, estudiante.getSemestreActual());
            ps.setString(7, estudiante.getEstado());
            ps.setString(8, estudiante.getEmail());
            ps.setString(9, estudiante.getTelefono());
            ps.setDate(10, estudiante.getFechaIngreso() != null ?
                    Date.valueOf(estudiante.getFechaIngreso()) : null);

            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                estudiante.setId(rs.getInt(1));
            }

            logger.info("Estudiante registrado: {}", estudiante.getCodigo());
            return estudiante;
        }
    }

    /**
     * Busca un estudiante por ID.
     */
    public Optional<Estudiante> findById(int id) throws SQLException {
        String sql = """
            SELECT e.*, c.nombre as nombre_carrera 
            FROM estudiantes e 
            JOIN carreras c ON e.carrera_id = c.id 
            WHERE e.id = ?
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
     * Busca un estudiante por código único.
     */
    public Optional<Estudiante> findByCodigo(String codigo) throws SQLException {
        String sql = """
            SELECT e.*, c.nombre as nombre_carrera 
            FROM estudiantes e 
            JOIN carreras c ON e.carrera_id = c.id 
            WHERE e.codigo = ?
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
     * Lista todos los estudiantes activos.
     */
    public List<Estudiante> findAll() throws SQLException {
        String sql = """
            SELECT e.*, c.nombre as nombre_carrera 
            FROM estudiantes e 
            JOIN carreras c ON e.carrera_id = c.id 
            WHERE e.activo = TRUE
            ORDER BY e.apellido, e.nombre
            """;

        List<Estudiante> estudiantes = new ArrayList<>();

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                estudiantes.add(mapResultSet(rs));
            }
        }
        return estudiantes;
    }

    /**
     * Lista estudiantes por carrera.
     */
    public List<Estudiante> findByCarrera(int carreraId) throws SQLException {
        String sql = """
            SELECT e.*, c.nombre as nombre_carrera 
            FROM estudiantes e 
            JOIN carreras c ON e.carrera_id = c.id 
            WHERE e.carrera_id = ? AND e.activo = TRUE
            ORDER BY e.semestre_actual, e.apellido
            """;

        List<Estudiante> estudiantes = new ArrayList<>();

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, carreraId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                estudiantes.add(mapResultSet(rs));
            }
        }
        return estudiantes;
    }

    /**
     * Actualiza datos de un estudiante.
     */
    public void update(Estudiante estudiante) throws SQLException {
        String sql = """
            UPDATE estudiantes 
            SET nombre=?, apellido=?, email=?, telefono=?, 
                semestre_actual=?, estado=?
            WHERE id=?
            """;

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, estudiante.getNombre());
            ps.setString(2, estudiante.getApellido());
            ps.setString(3, estudiante.getEmail());
            ps.setString(4, estudiante.getTelefono());
            ps.setInt(5, estudiante.getSemestreActual());
            ps.setString(6, estudiante.getEstado());
            ps.setInt(7, estudiante.getId());

            ps.executeUpdate();
            logger.info("Estudiante actualizado: {}", estudiante.getCodigo());
        }
    }

    /**
     * Elimina (desactiva) un estudiante.
     */
    public void delete(int id) throws SQLException {
        String sql = "UPDATE estudiantes SET activo = FALSE WHERE id = ?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
            logger.info("Estudiante desactivado: ID={}", id);
        }
    }

    /**
     * Obtiene el kárdex académico del estudiante (historial de inscripciones con notas).
     */
    public List<Inscripcion> getKardex(int estudianteId) throws SQLException {
        String sql = """
            SELECT i.*, m.nombre as nombre_materia, m.codigo as codigo_materia,
                   CONCAT(d.titulo, ' ', d.nombre, ' ', d.apellido) as nombre_docente,
                   CONCAT('Gestión ', g.semestre, '/', g.anio) as nombre_gestion
            FROM inscripciones i
            JOIN materias m ON i.materia_id = m.id
            JOIN docentes d ON i.docente_id = d.id
            JOIN gestiones g ON i.gestion_id = g.id
            WHERE i.estudiante_id = ?
            ORDER BY g.anio DESC, g.semestre DESC, m.nombre
            """;

        List<Inscripcion> kardex = new ArrayList<>();

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, estudianteId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Inscripcion insc = new Inscripcion();
                insc.setId(rs.getInt("id"));
                insc.setEstudianteId(rs.getInt("estudiante_id"));
                insc.setMateriaId(rs.getInt("materia_id"));
                insc.setGestionId(rs.getInt("gestion_id"));
                insc.setDocenteId(rs.getInt("docente_id"));
                insc.setEstado(rs.getString("estado"));
                insc.setNombreMateria(rs.getString("nombre_materia"));
                insc.setCodigoMateria(rs.getString("codigo_materia"));
                insc.setNombreDocente(rs.getString("nombre_docente"));
                insc.setNombreGestion(rs.getString("nombre_gestion"));
                kardex.add(insc);
            }
        }
        return kardex;
    }

    /**
     * Cuenta total de estudiantes por estado.
     */
    public int countByEstado(String estado) throws SQLException {
        String sql = "SELECT COUNT(*) FROM estudiantes WHERE estado = ? AND activo = TRUE";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, estado);
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1);
        }
    }

    private Estudiante mapResultSet(ResultSet rs) throws SQLException {
        Estudiante e = new Estudiante();
        e.setId(rs.getInt("id"));
        e.setCodigo(rs.getString("codigo"));
        e.setCi(rs.getString("ci"));
        e.setNombre(rs.getString("nombre"));
        e.setApellido(rs.getString("apellido"));
        e.setCarreraId(rs.getInt("carrera_id"));
        e.setSemestreActual(rs.getInt("semestre_actual"));
        e.setEstado(rs.getString("estado"));
        e.setEmail(rs.getString("email"));
        e.setTelefono(rs.getString("telefono"));
        Date fecha = rs.getDate("fecha_ingreso");
        if (fecha != null) e.setFechaIngreso(fecha.toLocalDate());
        e.setActivo(rs.getBoolean("activo"));
        e.setNombreCarrera(rs.getString("nombre_carrera"));
        return e;
    }
}
