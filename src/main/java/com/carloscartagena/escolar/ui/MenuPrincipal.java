package com.carloscartagena.escolar.ui;

import com.carloscartagena.escolar.model.*;
import com.carloscartagena.escolar.service.EscolarService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * Interfaz de usuario por consola - Menú principal del sistema.
 */
public class MenuPrincipal {
    private static final Logger logger = LoggerFactory.getLogger(MenuPrincipal.class);
    private final EscolarService service;
    private final Scanner scanner;

    public MenuPrincipal() {
        this.service = new EscolarService();
        this.scanner = new Scanner(System.in);
    }

    /**
     * Inicia el menú principal del sistema.
     */
    public void iniciar() {
        int opcion;
        do {
            mostrarMenuPrincipal();
            opcion = leerEntero("Seleccione una opción: ");

            switch (opcion) {
                case 1 -> menuEstudiantes();
                case 2 -> menuDocentes();
                case 3 -> menuMaterias();
                case 4 -> menuInscripciones();
                case 5 -> menuNotas();
                case 6 -> menuReportes();
                case 0 -> {
                    System.out.println("\n  ¡Hasta pronto! Sistema cerrado correctamente.");
                    System.out.println("  =============================================\n");
                }
                default -> System.out.println("\n  [!] Opción no válida. Intente nuevamente.\n");
            }
        } while (opcion != 0);
    }

    private void mostrarMenuPrincipal() {
        System.out.println("\n  ╔══════════════════════════════════════════════╗");
        System.out.println("  ║      SISTEMA DE GESTIÓN ESCOLAR              ║");
        System.out.println("  ╠══════════════════════════════════════════════╣");
        System.out.println("  ║  1. Estudiantes                             ║");
        System.out.println("  ║  2. Docentes                                ║");
        System.out.println("  ║  3. Materias                                ║");
        System.out.println("  ║  4. Inscripciones                           ║");
        System.out.println("  ║  5. Notas                                   ║");
        System.out.println("  ║  6. Reportes                                ║");
        System.out.println("  ║  0. Salir                                   ║");
        System.out.println("  ╚══════════════════════════════════════════════╝");
    }

    // ========================================
    // MENÚ ESTUDIANTES
    // ========================================
    private void menuEstudiantes() {
        int opcion;
        do {
            System.out.println("\n  ┌──────────────────────────────────────────┐");
            System.out.println("  │          GESTIÓN DE ESTUDIANTES           │");
            System.out.println("  ├──────────────────────────────────────────┤");
            System.out.println("  │  1. Listar estudiantes                   │");
            System.out.println("  │  2. Buscar por código                    │");
            System.out.println("  │  3. Registrar nuevo estudiante           │");
            System.out.println("  │  4. Actualizar estudiante                │");
            System.out.println("  │  5. Ver kárdex académico                 │");
            System.out.println("  │  6. Promover de semestre                 │");
            System.out.println("  │  0. Volver al menú principal             │");
            System.out.println("  └──────────────────────────────────────────┘");

            opcion = leerEntero("  Opción: ");

            try {
                switch (opcion) {
                    case 1 -> listarEstudiantes();
                    case 2 -> buscarEstudiante();
                    case 3 -> registrarEstudiante();
                    case 4 -> actualizarEstudiante();
                    case 5 -> verKardex();
                    case 6 -> promoverSemestre();
                    case 0 -> {}
                    default -> System.out.println("  [!] Opción no válida");
                }
            } catch (SQLException e) {
                System.out.println("  [ERROR] " + e.getMessage());
                logger.error("Error en menú estudiantes", e);
            }
        } while (opcion != 0);
    }

    private void listarEstudiantes() throws SQLException {
        List<Estudiante> estudiantes = service.listarEstudiantes();
        System.out.println("\n  === LISTA DE ESTUDIANTES ===");
        System.out.printf("  %-15s %-25s %-10s %-20s %-5s %-10s%n",
                "CÓDIGO", "NOMBRE", "CI", "CARRERA", "SEM", "ESTADO");
        System.out.println("  " + "-".repeat(90));

        for (Estudiante e : estudiantes) {
            System.out.printf("  %-15s %-25s %-10s %-20s %-5d %-10s%n",
                    e.getCodigo(), e.getNombreCompleto(), e.getCi(),
                    e.getNombreCarrera(), e.getSemestreActual(), e.getEstado());
        }
        System.out.println("  Total: " + estudiantes.size() + " estudiantes");
    }

    private void buscarEstudiante() throws SQLException {
        String codigo = leerTexto("  Código del estudiante: ");
        Optional<Estudiante> opt = service.buscarEstudiantePorCodigo(codigo);

        if (opt.isPresent()) {
            Estudiante e = opt.get();
            System.out.println("\n  === DATOS DEL ESTUDIANTE ===");
            System.out.println("  Código:   " + e.getCodigo());
            System.out.println("  Nombre:   " + e.getNombreCompleto());
            System.out.println("  CI:       " + e.getCi());
            System.out.println("  Carrera:  " + e.getNombreCarrera());
            System.out.println("  Semestre: " + e.getSemestreActual());
            System.out.println("  Estado:   " + e.getEstado());
            System.out.println("  Email:    " + (e.getEmail() != null ? e.getEmail() : "N/A"));
            System.out.println("  Ingreso:  " + (e.getFechaIngreso() != null ? e.getFechaIngreso() : "N/A"));

            // Mostrar promedio
            double promedio = service.getPromedioEstudiante(e.getId());
            System.out.printf("  Promedio General: %.2f%n", promedio);
        } else {
            System.out.println("  [!] Estudiante no encontrado");
        }
    }

    private void registrarEstudiante() throws SQLException {
        System.out.println("\n  === REGISTRAR NUEVO ESTUDIANTE ===");
        Estudiante est = new Estudiante();
        est.setCodigo(leerTexto("  Código: "));
        est.setCi(leerTexto("  CI: "));
        est.setNombre(leerTexto("  Nombre: "));
        est.setApellido(leerTexto("  Apellido: "));
        est.setCarreraId(leerEntero("  ID Carrera (1=Sistemas, 2=Derecho, 3=Administración): "));
        est.setEmail(leerTexto("  Email: "));
        est.setFechaIngreso(LocalDate.now());
        est.setEstado("REGULAR");
        est.setSemestreActual(1);

        service.inscribirEstudiante(est);
        System.out.println("  [OK] Estudiante registrado exitosamente: " + est.getCodigo());
    }

    private void actualizarEstudiante() throws SQLException {
        String codigo = leerTexto("  Código del estudiante a actualizar: ");
        Optional<Estudiante> opt = service.buscarEstudiantePorCodigo(codigo);

        if (opt.isPresent()) {
            Estudiante e = opt.get();
            System.out.println("  Estudiante actual: " + e.getNombreCompleto());

            String nombre = leerTexto("  Nuevo nombre (Enter para mantener): ");
            if (!nombre.isEmpty()) e.setNombre(nombre);

            String apellido = leerTexto("  Nuevo apellido (Enter para mantener): ");
            if (!apellido.isEmpty()) e.setApellido(apellido);

            String email = leerTexto("  Nuevo email (Enter para mantener): ");
            if (!email.isEmpty()) e.setEmail(email);

            service.actualizarEstudiante(e);
            System.out.println("  [OK] Estudiante actualizado");
        } else {
            System.out.println("  [!] Estudiante no encontrado");
        }
    }

    private void verKardex() throws SQLException {
        int estudianteId = leerEntero("  ID del estudiante: ");
        Optional<Estudiante> estOpt = service.buscarEstudiantePorId(estudianteId);

        if (estOpt.isEmpty()) {
            System.out.println("  [!] Estudiante no encontrado");
            return;
        }

        Estudiante est = estOpt.get();
        List<Inscripcion> kardex = service.getKardex(estudianteId);

        System.out.println("\n  ╔══════════════════════════════════════════════════════════════╗");
        System.out.println("  ║                   KÁRDEX ACADÉMICO                          ║");
        System.out.println("  ╠══════════════════════════════════════════════════════════════╣");
        System.out.printf("  ║  Estudiante: %-47s ║%n", est.getNombreCompleto());
        System.out.printf("  ║  Código: %-51s ║%n", est.getCodigo());
        System.out.printf("  ║  Carrera: %-50s ║%n", est.getNombreCarrera());
        System.out.println("  ╠══════════════════════════════════════════════════════════════╣");

        System.out.printf("  ║  %-10s %-25s %-12s %-10s ║%n", "CÓDIGO", "MATERIA", "GESTIÓN", "ESTADO");
        System.out.println("  ║  " + "-".repeat(58) + " ║");

        for (Inscripcion insc : kardex) {
            System.out.printf("  ║  %-10s %-25s %-12s %-10s ║%n",
                    insc.getCodigoMateria(),
                    truncar(insc.getNombreMateria(), 25),
                    insc.getNombreGestion(),
                    insc.getEstado());
        }

        System.out.println("  ╚══════════════════════════════════════════════════════════════╝");
        double promedio = service.getPromedioEstudiante(estudianteId);
        System.out.printf("  Promedio General: %.2f%n", promedio);
    }

    private void promoverSemestre() throws SQLException {
        int estudianteId = leerEntero("  ID del estudiante a promover: ");

        boolean promovido = service.promoverSemestre(estudianteId);
        if (promovido) {
            System.out.println("  [OK] Estudiante promovido al siguiente semestre exitosamente");
        } else {
            System.out.println("  [!] No se puede promover: tiene materias pendientes o reprobadas");
        }
    }

    // ========================================
    // MENÚ DOCENTES
    // ========================================
    private void menuDocentes() {
        int opcion;
        do {
            System.out.println("\n  ┌──────────────────────────────────────────┐");
            System.out.println("  │            GESTIÓN DE DOCENTES            │");
            System.out.println("  ├──────────────────────────────────────────┤");
            System.out.println("  │  1. Listar docentes                      │");
            System.out.println("  │  2. Registrar nuevo docente              │");
            System.out.println("  │  3. Ver materias asignadas               │");
            System.out.println("  │  4. Actualizar docente                   │");
            System.out.println("  │  0. Volver al menú principal             │");
            System.out.println("  └──────────────────────────────────────────┘");

            opcion = leerEntero("  Opción: ");

            try {
                switch (opcion) {
                    case 1 -> listarDocentes();
                    case 2 -> registrarDocente();
                    case 3 -> verMateriasDocente();
                    case 4 -> actualizarDocente();
                    case 0 -> {}
                    default -> System.out.println("  [!] Opción no válida");
                }
            } catch (SQLException e) {
                System.out.println("  [ERROR] " + e.getMessage());
                logger.error("Error en menú docentes", e);
            }
        } while (opcion != 0);
    }

    private void listarDocentes() throws SQLException {
        List<Docente> docentes = service.listarDocentes();
        System.out.println("\n  === LISTA DE DOCENTES ===");
        System.out.printf("  %-4s %-35s %-10s %-25s%n", "ID", "NOMBRE CON TÍTULO", "CI", "ESPECIALIDAD");
        System.out.println("  " + "-".repeat(80));

        for (Docente d : docentes) {
            System.out.printf("  %-4d %-35s %-10s %-25s%n",
                    d.getId(), d.getNombreConTitulo(), d.getCi(), d.getEspecialidad());
        }
    }

    private void registrarDocente() throws SQLException {
        System.out.println("\n  === REGISTRAR NUEVO DOCENTE ===");
        Docente doc = new Docente();
        doc.setCi(leerTexto("  CI: "));
        doc.setNombre(leerTexto("  Nombre: "));
        doc.setApellido(leerTexto("  Apellido: "));
        doc.setTitulo(leerTexto("  Título (Lic./Ing./MSc./PhD.): "));
        doc.setEspecialidad(leerTexto("  Especialidad: "));
        doc.setEmail(leerTexto("  Email: "));
        doc.setTelefono(leerTexto("  Teléfono: "));

        service.registrarDocente(doc);
        System.out.println("  [OK] Docente registrado: " + doc.getNombreConTitulo());
    }

    private void verMateriasDocente() throws SQLException {
        int docenteId = leerEntero("  ID del docente: ");
        Optional<Docente> docOpt = service.buscarDocentePorId(docenteId);

        if (docOpt.isEmpty()) {
            System.out.println("  [!] Docente no encontrado");
            return;
        }

        Docente doc = docOpt.get();
        List<Materia> materias = service.getMateriasDocente(docenteId);

        System.out.println("\n  Docente: " + doc.getNombreConTitulo());
        System.out.println("  Materias asignadas (gestión activa):");
        System.out.println("  " + "-".repeat(50));

        if (materias.isEmpty()) {
            System.out.println("  No tiene materias asignadas en la gestión activa");
        } else {
            for (Materia m : materias) {
                System.out.printf("  - [%s] %s (Sem.%d, %d créditos)%n",
                        m.getCodigo(), m.getNombre(), m.getSemestre(), m.getCreditos());
            }
        }
    }

    private void actualizarDocente() throws SQLException {
        int docenteId = leerEntero("  ID del docente: ");
        Optional<Docente> opt = service.buscarDocentePorId(docenteId);

        if (opt.isPresent()) {
            Docente d = opt.get();
            System.out.println("  Docente: " + d.getNombreConTitulo());

            String email = leerTexto("  Nuevo email (Enter para mantener): ");
            if (!email.isEmpty()) d.setEmail(email);

            String telefono = leerTexto("  Nuevo teléfono (Enter para mantener): ");
            if (!telefono.isEmpty()) d.setTelefono(telefono);

            String especialidad = leerTexto("  Nueva especialidad (Enter para mantener): ");
            if (!especialidad.isEmpty()) d.setEspecialidad(especialidad);

            service.actualizarDocente(d);
            System.out.println("  [OK] Docente actualizado");
        } else {
            System.out.println("  [!] Docente no encontrado");
        }
    }

    // ========================================
    // MENÚ MATERIAS
    // ========================================
    private void menuMaterias() {
        int opcion;
        do {
            System.out.println("\n  ┌──────────────────────────────────────────┐");
            System.out.println("  │            GESTIÓN DE MATERIAS            │");
            System.out.println("  ├──────────────────────────────────────────┤");
            System.out.println("  │  1. Listar todas las materias            │");
            System.out.println("  │  2. Listar por carrera                   │");
            System.out.println("  │  3. Listar por semestre                  │");
            System.out.println("  │  4. Registrar nueva materia              │");
            System.out.println("  │  0. Volver al menú principal             │");
            System.out.println("  └──────────────────────────────────────────┘");

            opcion = leerEntero("  Opción: ");

            try {
                switch (opcion) {
                    case 1 -> listarMaterias();
                    case 2 -> listarMateriasPorCarrera();
                    case 3 -> listarMateriasPorSemestre();
                    case 4 -> registrarMateria();
                    case 0 -> {}
                    default -> System.out.println("  [!] Opción no válida");
                }
            } catch (SQLException e) {
                System.out.println("  [ERROR] " + e.getMessage());
                logger.error("Error en menú materias", e);
            }
        } while (opcion != 0);
    }

    private void listarMaterias() throws SQLException {
        List<Materia> materias = service.listarMaterias();
        System.out.println("\n  === PLAN DE ESTUDIOS ===");
        System.out.printf("  %-10s %-30s %-25s %-5s %-8s %-8s%n",
                "CÓDIGO", "MATERIA", "CARRERA", "SEM", "CRÉD", "HRS/SEM");
        System.out.println("  " + "-".repeat(90));

        for (Materia m : materias) {
            System.out.printf("  %-10s %-30s %-25s %-5d %-8d %-8d%n",
                    m.getCodigo(), m.getNombre(), m.getNombreCarrera(),
                    m.getSemestre(), m.getCreditos(), m.getHorasSemana());
        }
    }

    private void listarMateriasPorCarrera() throws SQLException {
        int carreraId = leerEntero("  ID Carrera (1=Sistemas, 2=Derecho, 3=Administración): ");
        List<Materia> materias = service.listarMateriasPorCarrera(carreraId);

        System.out.println("\n  === MATERIAS POR CARRERA ===");
        for (Materia m : materias) {
            System.out.printf("  Sem.%d - [%s] %s (%d créditos)%n",
                    m.getSemestre(), m.getCodigo(), m.getNombre(), m.getCreditos());
        }
    }

    private void listarMateriasPorSemestre() throws SQLException {
        int carreraId = leerEntero("  ID Carrera: ");
        int semestre = leerEntero("  Semestre: ");
        List<Materia> materias = service.listarMateriasPorSemestre(carreraId, semestre);

        System.out.printf("%n  === MATERIAS - SEMESTRE %d ===%n", semestre);
        for (Materia m : materias) {
            System.out.printf("  [%s] %s (%d créditos, %d hrs/sem)%n",
                    m.getCodigo(), m.getNombre(), m.getCreditos(), m.getHorasSemana());
        }
    }

    private void registrarMateria() throws SQLException {
        System.out.println("\n  === REGISTRAR NUEVA MATERIA ===");
        Materia mat = new Materia();
        mat.setCodigo(leerTexto("  Código: "));
        mat.setNombre(leerTexto("  Nombre: "));
        mat.setCarreraId(leerEntero("  ID Carrera: "));
        mat.setSemestre(leerEntero("  Semestre: "));
        mat.setCreditos(leerEntero("  Créditos: "));
        mat.setHorasSemana(leerEntero("  Horas/semana: "));

        service.registrarMateria(mat);
        System.out.println("  [OK] Materia registrada: " + mat.getCodigo());
    }

    // ========================================
    // MENÚ INSCRIPCIONES
    // ========================================
    private void menuInscripciones() {
        int opcion;
        do {
            System.out.println("\n  ┌──────────────────────────────────────────┐");
            System.out.println("  │          GESTIÓN DE INSCRIPCIONES         │");
            System.out.println("  ├──────────────────────────────────────────┤");
            System.out.println("  │  1. Inscribir estudiante en materia      │");
            System.out.println("  │  2. Ver inscripciones de estudiante      │");
            System.out.println("  │  3. Ver inscritos en materia             │");
            System.out.println("  │  0. Volver al menú principal             │");
            System.out.println("  └──────────────────────────────────────────┘");

            opcion = leerEntero("  Opción: ");

            try {
                switch (opcion) {
                    case 1 -> inscribirEstudiante();
                    case 2 -> verInscripcionesEstudiante();
                    case 3 -> verInscritosMateria();
                    case 0 -> {}
                    default -> System.out.println("  [!] Opción no válida");
                }
            } catch (SQLException e) {
                System.out.println("  [ERROR] " + e.getMessage());
                logger.error("Error en menú inscripciones", e);
            }
        } while (opcion != 0);
    }

    private void inscribirEstudiante() throws SQLException {
        System.out.println("\n  === INSCRIBIR EN MATERIA ===");
        int estudianteId = leerEntero("  ID Estudiante: ");
        int materiaId = leerEntero("  ID Materia: ");
        int docenteId = leerEntero("  ID Docente: ");

        Inscripcion insc = service.registrarInscripcionMateria(estudianteId, materiaId, docenteId);
        System.out.println("  [OK] Inscripción registrada exitosamente (ID: " + insc.getId() + ")");
    }

    private void verInscripcionesEstudiante() throws SQLException {
        int estudianteId = leerEntero("  ID Estudiante: ");
        List<Inscripcion> inscripciones = service.listarInscripcionesEstudiante(estudianteId);

        System.out.println("\n  === INSCRIPCIONES (GESTIÓN ACTIVA) ===");
        if (inscripciones.isEmpty()) {
            System.out.println("  Sin inscripciones en la gestión activa");
        } else {
            for (Inscripcion i : inscripciones) {
                System.out.printf("  [%s] %s - %s | Estado: %s%n",
                        i.getCodigoMateria(), i.getNombreMateria(),
                        i.getNombreDocente(), i.getEstado());
            }
        }
    }

    private void verInscritosMateria() throws SQLException {
        int materiaId = leerEntero("  ID Materia: ");
        int gestionId = service.getGestionActivaId();
        List<Inscripcion> inscripciones = service.listarInscripcionesMateria(materiaId, gestionId);

        System.out.println("\n  === ESTUDIANTES INSCRITOS ===");
        if (inscripciones.isEmpty()) {
            System.out.println("  Sin estudiantes inscritos");
        } else {
            System.out.printf("  Materia: %s%n", inscripciones.get(0).getNombreMateria());
            System.out.println("  " + "-".repeat(50));
            int num = 1;
            for (Inscripcion i : inscripciones) {
                System.out.printf("  %d. %s - Estado: %s%n",
                        num++, i.getNombreEstudiante(), i.getEstado());
            }
        }
    }

    // ========================================
    // MENÚ NOTAS
    // ========================================
    private void menuNotas() {
        int opcion;
        do {
            System.out.println("\n  ┌──────────────────────────────────────────┐");
            System.out.println("  │            GESTIÓN DE NOTAS               │");
            System.out.println("  ├──────────────────────────────────────────┤");
            System.out.println("  │  1. Registrar notas                      │");
            System.out.println("  │  2. Ver boletín de estudiante            │");
            System.out.println("  │  3. Ver ranking por materia              │");
            System.out.println("  │  4. Ver promedio de estudiante           │");
            System.out.println("  │  0. Volver al menú principal             │");
            System.out.println("  └──────────────────────────────────────────┘");

            opcion = leerEntero("  Opción: ");

            try {
                switch (opcion) {
                    case 1 -> registrarNotas();
                    case 2 -> verBoletin();
                    case 3 -> verRanking();
                    case 4 -> verPromedio();
                    case 0 -> {}
                    default -> System.out.println("  [!] Opción no válida");
                }
            } catch (SQLException e) {
                System.out.println("  [ERROR] " + e.getMessage());
                logger.error("Error en menú notas", e);
            }
        } while (opcion != 0);
    }

    private void registrarNotas() throws SQLException {
        System.out.println("\n  === REGISTRAR NOTAS ===");
        System.out.println("  Ponderación: P1(25%) + P2(25%) + EF(30%) + Pr(20%)");
        System.out.println("  Nota mínima de aprobación: 51/100");
        System.out.println();

        int inscripcionId = leerEntero("  ID Inscripción: ");
        double p1 = leerDouble("  Primer Parcial (0-100): ");
        double p2 = leerDouble("  Segundo Parcial (0-100): ");
        double ef = leerDouble("  Examen Final (0-100): ");
        double pr = leerDouble("  Prácticas (0-100): ");

        Nota nota = service.registrarNotas(inscripcionId, p1, p2, ef, pr);

        System.out.println("\n  ┌─── RESULTADO ───┐");
        System.out.printf("  │ Nota Final: %6.2f │%n", nota.getNotaFinal());
        System.out.printf("  │ Estado: %-10s │%n", nota.isAprobado() ? "APROBADO" : "REPROBADO");
        System.out.printf("  │ Calif: %-10s │%n", nota.getCalificacionLiteral());
        System.out.println("  └──────────────────┘");
    }

    private void verBoletin() throws SQLException {
        int estudianteId = leerEntero("  ID Estudiante: ");
        List<Nota> boletin = service.getBoletin(estudianteId);

        if (boletin.isEmpty()) {
            System.out.println("  [!] No hay notas registradas para la gestión activa");
            return;
        }

        System.out.println("\n  ╔══════════════════════════════════════════════════════════════════════════╗");
        System.out.println("  ║                        BOLETÍN DE CALIFICACIONES                       ║");
        System.out.println("  ╠══════════════════════════════════════════════════════════════════════════╣");
        System.out.printf("  ║  Estudiante: %-60s║%n",
                boletin.get(0).getNombreEstudiante() + " (" + boletin.get(0).getCodigoEstudiante() + ")");
        System.out.println("  ╠══════════════════════════════════════════════════════════════════════════╣");
        System.out.printf("  ║  %-10s %-22s %6s %6s %6s %6s %7s %-10s║%n",
                "CÓDIGO", "MATERIA", "P1", "P2", "EF", "PR", "FINAL", "ESTADO");
        System.out.println("  ║  " + "-".repeat(72) + "║");

        double sumaNotas = 0;
        int cantMaterias = 0;

        for (Nota n : boletin) {
            System.out.printf("  ║  %-10s %-22s %6.1f %6.1f %6.1f %6.1f %7.2f %-10s║%n",
                    n.getCodigoMateria(),
                    truncar(n.getNombreMateria(), 22),
                    n.getPrimerParcial(), n.getSegundoParcial(),
                    n.getExamenFinal(), n.getPracticas(),
                    n.getNotaFinal(),
                    n.isAprobado() ? "APROBADO" : "REPROBADO");
            sumaNotas += n.getNotaFinal();
            cantMaterias++;
        }

        System.out.println("  ╠══════════════════════════════════════════════════════════════════════════╣");
        double promedioGestion = cantMaterias > 0 ? sumaNotas / cantMaterias : 0;
        System.out.printf("  ║  Promedio de la gestión: %.2f                                          ║%n", promedioGestion);
        System.out.println("  ╚══════════════════════════════════════════════════════════════════════════╝");
    }

    private void verRanking() throws SQLException {
        int materiaId = leerEntero("  ID Materia: ");
        List<Nota> ranking = service.getRanking(materiaId);

        if (ranking.isEmpty()) {
            System.out.println("  [!] No hay notas registradas para esta materia");
            return;
        }

        System.out.println("\n  === RANKING POR MATERIA: " + ranking.get(0).getNombreMateria() + " ===");
        System.out.printf("  %-5s %-25s %-15s %8s %-12s%n",
                "POS", "ESTUDIANTE", "CÓDIGO", "FINAL", "ESTADO");
        System.out.println("  " + "-".repeat(70));

        int pos = 1;
        for (Nota n : ranking) {
            System.out.printf("  %-5d %-25s %-15s %8.2f %-12s%n",
                    pos++, n.getNombreEstudiante(), n.getCodigoEstudiante(),
                    n.getNotaFinal(), n.getCalificacionLiteral());
        }
    }

    private void verPromedio() throws SQLException {
        int estudianteId = leerEntero("  ID Estudiante: ");
        Optional<Estudiante> estOpt = service.buscarEstudiantePorId(estudianteId);

        if (estOpt.isPresent()) {
            Estudiante est = estOpt.get();
            double promedio = service.getPromedioEstudiante(estudianteId);
            System.out.printf("%n  Estudiante: %s%n", est.getNombreCompleto());
            System.out.printf("  Promedio General: %.2f%n", promedio);
        } else {
            System.out.println("  [!] Estudiante no encontrado");
        }
    }

    // ========================================
    // MENÚ REPORTES
    // ========================================
    private void menuReportes() {
        int opcion;
        do {
            System.out.println("\n  ┌──────────────────────────────────────────┐");
            System.out.println("  │              REPORTES                     │");
            System.out.println("  ├──────────────────────────────────────────┤");
            System.out.println("  │  1. Estadísticas generales               │");
            System.out.println("  │  2. Aprobados/Reprobados por materia     │");
            System.out.println("  │  3. Estudiantes por carrera              │");
            System.out.println("  │  0. Volver al menú principal             │");
            System.out.println("  └──────────────────────────────────────────┘");

            opcion = leerEntero("  Opción: ");

            try {
                switch (opcion) {
                    case 1 -> reporteEstadisticasGenerales();
                    case 2 -> reporteAprobadosReprobados();
                    case 3 -> reporteEstudiantesCarrera();
                    case 0 -> {}
                    default -> System.out.println("  [!] Opción no válida");
                }
            } catch (SQLException e) {
                System.out.println("  [ERROR] " + e.getMessage());
                logger.error("Error en menú reportes", e);
            }
        } while (opcion != 0);
    }

    private void reporteEstadisticasGenerales() throws SQLException {
        System.out.println("\n  ╔══════════════════════════════════════════════╗");
        System.out.println("  ║          ESTADÍSTICAS GENERALES             ║");
        System.out.println("  ╠══════════════════════════════════════════════╣");

        List<Estudiante> todos = service.listarEstudiantes();
        List<Docente> docentes = service.listarDocentes();
        List<Materia> materias = service.listarMaterias();

        System.out.printf("  ║  Total Estudiantes: %-24d ║%n", todos.size());
        System.out.printf("  ║  Total Docentes: %-27d ║%n", docentes.size());
        System.out.printf("  ║  Total Materias: %-27d ║%n", materias.size());
        System.out.println("  ╠══════════════════════════════════════════════╣");
        System.out.println("  ║  Estudiantes por estado:                    ║");

        long regulares = todos.stream().filter(e -> "REGULAR".equals(e.getEstado())).count();
        long irregulares = todos.stream().filter(e -> "IRREGULAR".equals(e.getEstado())).count();
        long egresados = todos.stream().filter(e -> "EGRESADO".equals(e.getEstado())).count();

        System.out.printf("  ║    - Regulares: %-28d ║%n", regulares);
        System.out.printf("  ║    - Irregulares: %-26d ║%n", irregulares);
        System.out.printf("  ║    - Egresados: %-28d ║%n", egresados);
        System.out.println("  ╚══════════════════════════════════════════════╝");
    }

    private void reporteAprobadosReprobados() throws SQLException {
        int materiaId = leerEntero("  ID Materia: ");
        int gestionId = service.getGestionActivaId();

        Optional<Materia> matOpt = service.buscarMateriaPorId(materiaId);
        if (matOpt.isEmpty()) {
            System.out.println("  [!] Materia no encontrada");
            return;
        }

        int[] stats = service.getEstadisticasMateria(materiaId, gestionId);

        System.out.println("\n  === REPORTE APROBADOS/REPROBADOS ===");
        System.out.println("  Materia: " + matOpt.get().getNombre());
        System.out.println("  " + "-".repeat(35));
        System.out.printf("  Aprobados:   %d%n", stats[0]);
        System.out.printf("  Reprobados:  %d%n", stats[1]);
        int total = stats[0] + stats[1];
        if (total > 0) {
            System.out.printf("  %% Aprobación: %.1f%%%n", (stats[0] * 100.0) / total);
            System.out.printf("  %% Reprobación: %.1f%%%n", (stats[1] * 100.0) / total);
        }
    }

    private void reporteEstudiantesCarrera() throws SQLException {
        int carreraId = leerEntero("  ID Carrera (1=Sistemas, 2=Derecho, 3=Administración): ");
        List<Estudiante> estudiantes = service.listarEstudiantesPorCarrera(carreraId);

        System.out.println("\n  === ESTUDIANTES POR CARRERA ===");
        System.out.printf("  %-15s %-25s %-5s %-10s%n", "CÓDIGO", "NOMBRE", "SEM", "ESTADO");
        System.out.println("  " + "-".repeat(60));

        for (Estudiante e : estudiantes) {
            System.out.printf("  %-15s %-25s %-5d %-10s%n",
                    e.getCodigo(), e.getNombreCompleto(), e.getSemestreActual(), e.getEstado());
        }
        System.out.println("  Total: " + estudiantes.size());
    }

    // ========================================
    // UTILIDADES
    // ========================================
    private int leerEntero(String mensaje) {
        System.out.print(mensaje);
        while (!scanner.hasNextInt()) {
            scanner.next();
            System.out.print("  [!] Ingrese un número válido: ");
        }
        int valor = scanner.nextInt();
        scanner.nextLine(); // Limpiar buffer
        return valor;
    }

    private double leerDouble(String mensaje) {
        System.out.print(mensaje);
        while (!scanner.hasNextDouble()) {
            scanner.next();
            System.out.print("  [!] Ingrese un número válido: ");
        }
        double valor = scanner.nextDouble();
        scanner.nextLine();
        return valor;
    }

    private String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return scanner.nextLine().trim();
    }

    private String truncar(String texto, int maxLength) {
        if (texto == null) return "";
        return texto.length() > maxLength ? texto.substring(0, maxLength - 2) + ".." : texto;
    }
}
