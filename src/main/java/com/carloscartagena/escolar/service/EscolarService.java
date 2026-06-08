package com.carloscartagena.escolar.service;

import com.carloscartagena.escolar.dao.*;
import com.carloscartagena.escolar.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Servicio principal del sistema escolar.
 * Contiene la lógica de negocio para inscripciones, notas y gestión académica.
 */
public class EscolarService {
    private static final Logger logger = LoggerFactory.getLogger(EscolarService.class);

    private final EstudianteDAO estudianteDAO;
    private final DocenteDAO docenteDAO;
    private final MateriaDAO materiaDAO;
    private final InscripcionDAO inscripcionDAO;
    private final NotaDAO notaDAO;

    public EscolarService() {
        this.estudianteDAO = new EstudianteDAO();
        this.docenteDAO = new DocenteDAO();
        this.materiaDAO = new MateriaDAO();
        this.inscripcionDAO = new InscripcionDAO();
        this.notaDAO = new NotaDAO();
    }

    // ========================
    // ESTUDIANTES
    // ========================

    /**
     * Inscribe un nuevo estudiante al sistema.
     */
    public Estudiante inscribirEstudiante(Estudiante estudiante) throws SQLException {
        // Generar código automáticamente si no tiene
        if (estudiante.getCodigo() == null || estudiante.getCodigo().isEmpty()) {
            String codigoCarrera = "EST";
            Optional<Materia> materia = materiaDAO.findById(1);
            estudiante.setCodigo(String.format("%s-%d-%03d",
                    codigoCarrera, LocalDate.now().getYear(), estudiante.getId()));
        }

        if (estudiante.getEstado() == null) {
            estudiante.setEstado("REGULAR");
        }
        if (estudiante.getSemestreActual() == 0) {
            estudiante.setSemestreActual(1);
        }
        if (estudiante.getFechaIngreso() == null) {
            estudiante.setFechaIngreso(LocalDate.now());
        }

        return estudianteDAO.create(estudiante);
    }

    public List<Estudiante> listarEstudiantes() throws SQLException {
        return estudianteDAO.findAll();
    }

    public Optional<Estudiante> buscarEstudiantePorCodigo(String codigo) throws SQLException {
        return estudianteDAO.findByCodigo(codigo);
    }

    public Optional<Estudiante> buscarEstudiantePorId(int id) throws SQLException {
        return estudianteDAO.findById(id);
    }

    public List<Estudiante> listarEstudiantesPorCarrera(int carreraId) throws SQLException {
        return estudianteDAO.findByCarrera(carreraId);
    }

    public void actualizarEstudiante(Estudiante estudiante) throws SQLException {
        estudianteDAO.update(estudiante);
    }

    public void eliminarEstudiante(int id) throws SQLException {
        estudianteDAO.delete(id);
    }

    // ========================
    // DOCENTES
    // ========================

    public Docente registrarDocente(Docente docente) throws SQLException {
        return docenteDAO.create(docente);
    }

    public List<Docente> listarDocentes() throws SQLException {
        return docenteDAO.findAll();
    }

    public Optional<Docente> buscarDocentePorId(int id) throws SQLException {
        return docenteDAO.findById(id);
    }

    public List<Materia> getMateriasDocente(int docenteId) throws SQLException {
        return docenteDAO.getMaterias(docenteId);
    }

    public void actualizarDocente(Docente docente) throws SQLException {
        docenteDAO.update(docente);
    }

    public void eliminarDocente(int id) throws SQLException {
        docenteDAO.delete(id);
    }

    // ========================
    // MATERIAS
    // ========================

    public Materia registrarMateria(Materia materia) throws SQLException {
        return materiaDAO.create(materia);
    }

    public List<Materia> listarMaterias() throws SQLException {
        return materiaDAO.findAll();
    }

    public List<Materia> listarMateriasPorCarrera(int carreraId) throws SQLException {
        return materiaDAO.findByCarrera(carreraId);
    }

    public List<Materia> listarMateriasPorSemestre(int carreraId, int semestre) throws SQLException {
        return materiaDAO.findBySemestre(carreraId, semestre);
    }

    public Optional<Materia> buscarMateriaPorId(int id) throws SQLException {
        return materiaDAO.findById(id);
    }

    // ========================
    // INSCRIPCIONES
    // ========================

    /**
     * Registra la inscripción de un estudiante a una materia.
     * Valida que la materia corresponda al semestre del estudiante.
     */
    public Inscripcion registrarInscripcionMateria(int estudianteId, int materiaId, int docenteId) throws SQLException {
        // Validar estudiante existe
        Optional<Estudiante> estOpt = estudianteDAO.findById(estudianteId);
        if (estOpt.isEmpty()) {
            throw new SQLException("Estudiante no encontrado");
        }

        // Validar materia existe
        Optional<Materia> matOpt = materiaDAO.findById(materiaId);
        if (matOpt.isEmpty()) {
            throw new SQLException("Materia no encontrada");
        }

        Estudiante estudiante = estOpt.get();
        Materia materia = matOpt.get();

        // Validar que la materia pertenece a la carrera del estudiante
        if (materia.getCarreraId() != estudiante.getCarreraId()) {
            throw new SQLException("La materia no pertenece a la carrera del estudiante");
        }

        // Validar que la materia corresponde al semestre actual o inferior
        if (materia.getSemestre() > estudiante.getSemestreActual()) {
            throw new SQLException(String.format(
                    "No puede inscribirse en materia de semestre %d (estudiante en semestre %d)",
                    materia.getSemestre(), estudiante.getSemestreActual()));
        }

        // Obtener gestión activa
        int gestionId = inscripcionDAO.getGestionActivaId();

        Inscripcion inscripcion = new Inscripcion(estudianteId, materiaId, gestionId, docenteId);
        return inscripcionDAO.inscribir(inscripcion);
    }

    public List<Inscripcion> listarInscripcionesEstudiante(int estudianteId) throws SQLException {
        return inscripcionDAO.findByEstudiante(estudianteId);
    }

    public List<Inscripcion> listarInscripcionesMateria(int materiaId, int gestionId) throws SQLException {
        return inscripcionDAO.findByMateriaGestion(materiaId, gestionId);
    }

    // ========================
    // NOTAS
    // ========================

    /**
     * Registra notas para una inscripción.
     * Calcula automáticamente la nota final (25%+25%+30%+20%) y determina si aprobó (>=51).
     */
    public Nota registrarNotas(int inscripcionId, double primerParcial, double segundoParcial,
                               double examenFinal, double practicas) throws SQLException {

        // Validar que la inscripción existe
        Optional<Inscripcion> inscOpt = inscripcionDAO.findById(inscripcionId);
        if (inscOpt.isEmpty()) {
            throw new SQLException("Inscripción no encontrada");
        }

        // Validar rangos de notas (0-100)
        if (primerParcial < 0 || primerParcial > 100 ||
            segundoParcial < 0 || segundoParcial > 100 ||
            examenFinal < 0 || examenFinal > 100 ||
            practicas < 0 || practicas > 100) {
            throw new SQLException("Las notas deben estar entre 0 y 100");
        }

        // Verificar si ya tiene notas
        Optional<Nota> existente = notaDAO.findByInscripcionId(inscripcionId);
        if (existente.isPresent()) {
            // Actualizar notas existentes
            Nota nota = existente.get();
            nota.setPrimerParcial(primerParcial);
            nota.setSegundoParcial(segundoParcial);
            nota.setExamenFinal(examenFinal);
            nota.setPracticas(practicas);
            nota.calcularNotaFinal();
            notaDAO.update(nota);

            // Actualizar estado de inscripción
            actualizarEstadoInscripcion(inscripcionId, nota.isAprobado());
            return nota;
        }

        // Crear nuevas notas
        Nota nota = new Nota(inscripcionId, primerParcial, segundoParcial, examenFinal, practicas);
        nota = notaDAO.registrar(nota);

        // Actualizar estado de inscripción
        actualizarEstadoInscripcion(inscripcionId, nota.isAprobado());

        return nota;
    }

    /**
     * Actualiza el estado de la inscripción basado en la nota.
     */
    private void actualizarEstadoInscripcion(int inscripcionId, boolean aprobado) throws SQLException {
        inscripcionDAO.updateEstado(inscripcionId, aprobado ? "APROBADO" : "REPROBADO");
    }

    /**
     * Obtiene el kárdex académico de un estudiante.
     */
    public List<Inscripcion> getKardex(int estudianteId) throws SQLException {
        return estudianteDAO.getKardex(estudianteId);
    }

    /**
     * Obtiene el boletín de notas del estudiante (gestión activa).
     */
    public List<Nota> getBoletin(int estudianteId) throws SQLException {
        return notaDAO.getBoletin(estudianteId);
    }

    /**
     * Obtiene el ranking de notas por materia.
     */
    public List<Nota> getRanking(int materiaId) throws SQLException {
        return notaDAO.getRanking(materiaId);
    }

    /**
     * Obtiene el promedio general del estudiante.
     */
    public double getPromedioEstudiante(int estudianteId) throws SQLException {
        return notaDAO.getPromedio(estudianteId);
    }

    /**
     * Promueve al estudiante al siguiente semestre si aprobó todas sus materias.
     */
    public boolean promoverSemestre(int estudianteId) throws SQLException {
        Optional<Estudiante> estOpt = estudianteDAO.findById(estudianteId);
        if (estOpt.isEmpty()) {
            throw new SQLException("Estudiante no encontrado");
        }

        Estudiante estudiante = estOpt.get();

        // Verificar inscripciones en la gestión activa
        List<Inscripcion> inscripciones = inscripcionDAO.findByEstudiante(estudianteId);

        if (inscripciones.isEmpty()) {
            throw new SQLException("El estudiante no tiene inscripciones en la gestión activa");
        }

        // Verificar que todas las materias estén aprobadas
        boolean todasAprobadas = inscripciones.stream()
                .allMatch(i -> "APROBADO".equals(i.getEstado()));

        if (todasAprobadas) {
            estudiante.setSemestreActual(estudiante.getSemestreActual() + 1);
            estudiante.setEstado("REGULAR");
            estudianteDAO.update(estudiante);
            logger.info("Estudiante {} promovido al semestre {}",
                    estudiante.getCodigo(), estudiante.getSemestreActual());
            return true;
        } else {
            // Marcar como irregular si tiene materias reprobadas
            long reprobadas = inscripciones.stream()
                    .filter(i -> "REPROBADO".equals(i.getEstado()))
                    .count();

            if (reprobadas > 0) {
                estudiante.setEstado("IRREGULAR");
                estudianteDAO.update(estudiante);
                logger.info("Estudiante {} marcado como IRREGULAR ({} materias reprobadas)",
                        estudiante.getCodigo(), reprobadas);
            }
            return false;
        }
    }

    /**
     * Obtiene estadísticas de aprobados/reprobados por materia.
     */
    public int[] getEstadisticasMateria(int materiaId, int gestionId) throws SQLException {
        return notaDAO.getEstadisticasByMateria(materiaId, gestionId);
    }

    /**
     * Obtiene el ID de la gestión activa.
     */
    public int getGestionActivaId() throws SQLException {
        return inscripcionDAO.getGestionActivaId();
    }
}
