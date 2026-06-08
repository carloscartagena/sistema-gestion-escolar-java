-- ============================================
-- Sistema de Gestión Escolar - Bolivia
-- Base de Datos: gestion_escolar_db
-- Autor: Carlos Cartagena
-- ============================================

CREATE DATABASE IF NOT EXISTS gestion_escolar_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE gestion_escolar_db;

-- ============================================
-- Tabla: gestiones (Períodos académicos)
-- En Bolivia se manejan gestiones semestrales I y II
-- ============================================
CREATE TABLE IF NOT EXISTS gestiones (
    id INT AUTO_INCREMENT PRIMARY KEY,
    anio INT NOT NULL,
    semestre ENUM('I', 'II') NOT NULL,
    activa BOOLEAN DEFAULT FALSE,
    fecha_inicio DATE,
    fecha_fin DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_gestion (anio, semestre)
) ENGINE=InnoDB;

-- ============================================
-- Tabla: carreras
-- ============================================
CREATE TABLE IF NOT EXISTS carreras (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    codigo VARCHAR(10) NOT NULL UNIQUE,
    duracion_semestres INT NOT NULL DEFAULT 10,
    descripcion TEXT,
    activa BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ============================================
-- Tabla: materias
-- ============================================
CREATE TABLE IF NOT EXISTS materias (
    id INT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(15) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    carrera_id INT NOT NULL,
    semestre INT NOT NULL,
    creditos INT NOT NULL DEFAULT 3,
    horas_semana INT NOT NULL DEFAULT 4,
    prerequisito_id INT DEFAULT NULL,
    activa BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (carrera_id) REFERENCES carreras(id),
    FOREIGN KEY (prerequisito_id) REFERENCES materias(id)
) ENGINE=InnoDB;

-- ============================================
-- Tabla: docentes
-- ============================================
CREATE TABLE IF NOT EXISTS docentes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    ci VARCHAR(15) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    apellido VARCHAR(100) NOT NULL,
    titulo ENUM('Lic.', 'Ing.', 'MSc.', 'PhD.') NOT NULL,
    especialidad VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    telefono VARCHAR(20),
    activo BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ============================================
-- Tabla: estudiantes
-- ============================================
CREATE TABLE IF NOT EXISTS estudiantes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(20) NOT NULL UNIQUE,
    ci VARCHAR(15) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    apellido VARCHAR(100) NOT NULL,
    carrera_id INT NOT NULL,
    semestre_actual INT NOT NULL DEFAULT 1,
    estado ENUM('REGULAR', 'IRREGULAR', 'EGRESADO') NOT NULL DEFAULT 'REGULAR',
    email VARCHAR(100),
    telefono VARCHAR(20),
    fecha_ingreso DATE,
    activo BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (carrera_id) REFERENCES carreras(id)
) ENGINE=InnoDB;

-- ============================================
-- Tabla: inscripciones
-- ============================================
CREATE TABLE IF NOT EXISTS inscripciones (
    id INT AUTO_INCREMENT PRIMARY KEY,
    estudiante_id INT NOT NULL,
    materia_id INT NOT NULL,
    gestion_id INT NOT NULL,
    docente_id INT NOT NULL,
    estado ENUM('INSCRITO', 'APROBADO', 'REPROBADO', 'RETIRADO') NOT NULL DEFAULT 'INSCRITO',
    fecha_inscripcion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (estudiante_id) REFERENCES estudiantes(id),
    FOREIGN KEY (materia_id) REFERENCES materias(id),
    FOREIGN KEY (gestion_id) REFERENCES gestiones(id),
    FOREIGN KEY (docente_id) REFERENCES docentes(id),
    UNIQUE KEY uk_inscripcion (estudiante_id, materia_id, gestion_id)
) ENGINE=InnoDB;

-- ============================================
-- Tabla: notas
-- Nota mínima de aprobación en Bolivia: 51/100
-- ============================================
CREATE TABLE IF NOT EXISTS notas (
    id INT AUTO_INCREMENT PRIMARY KEY,
    inscripcion_id INT NOT NULL UNIQUE,
    primer_parcial DECIMAL(5,2) DEFAULT 0,
    segundo_parcial DECIMAL(5,2) DEFAULT 0,
    examen_final DECIMAL(5,2) DEFAULT 0,
    practicas DECIMAL(5,2) DEFAULT 0,
    nota_final DECIMAL(5,2) DEFAULT 0,
    aprobado BOOLEAN DEFAULT FALSE,
    observaciones TEXT,
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (inscripcion_id) REFERENCES inscripciones(id)
) ENGINE=InnoDB;

-- ============================================
-- DATOS INICIALES
-- ============================================

-- Gestiones
INSERT INTO gestiones (anio, semestre, activa, fecha_inicio, fecha_fin) VALUES
(2024, 'I', FALSE, '2024-02-05', '2024-06-28'),
(2024, 'II', TRUE, '2024-07-29', '2024-12-13');

-- Carreras
INSERT INTO carreras (nombre, codigo, duracion_semestres, descripcion) VALUES
('Ingeniería de Sistemas', 'SIS', 10, 'Carrera enfocada en el desarrollo de software y sistemas informáticos'),
('Derecho', 'DER', 10, 'Carrera de ciencias jurídicas y sociales'),
('Administración de Empresas', 'ADM', 8, 'Carrera de ciencias empresariales y gestión organizacional');

-- Materias - Ingeniería de Sistemas
INSERT INTO materias (codigo, nombre, carrera_id, semestre, creditos, horas_semana) VALUES
('SIS-101', 'Introducción a la Programación', 1, 1, 4, 6),
('SIS-102', 'Matemáticas I', 1, 1, 4, 6),
('SIS-201', 'Estructura de Datos', 1, 2, 4, 6),
('SIS-202', 'Matemáticas II', 1, 2, 4, 6),
('SIS-301', 'Base de Datos I', 1, 3, 4, 5),
('SIS-302', 'Programación Orientada a Objetos', 1, 3, 4, 6),
('SIS-401', 'Ingeniería de Software', 1, 4, 3, 4),
('SIS-402', 'Redes de Computadoras', 1, 4, 3, 4);

-- Materias - Derecho
INSERT INTO materias (codigo, nombre, carrera_id, semestre, creditos, horas_semana) VALUES
('DER-101', 'Introducción al Derecho', 2, 1, 4, 5),
('DER-102', 'Derecho Romano', 2, 1, 3, 4),
('DER-201', 'Derecho Civil I', 2, 2, 4, 5),
('DER-202', 'Derecho Constitucional', 2, 2, 4, 5);

-- Materias - Administración
INSERT INTO materias (codigo, nombre, carrera_id, semestre, creditos, horas_semana) VALUES
('ADM-101', 'Administración General', 3, 1, 3, 4),
('ADM-102', 'Contabilidad Básica', 3, 1, 4, 5),
('ADM-201', 'Marketing I', 3, 2, 3, 4);

-- Docentes
INSERT INTO docentes (ci, nombre, apellido, titulo, especialidad, email, telefono) VALUES
('4567891', 'Juan Carlos', 'Mamani Quispe', 'Ing.', 'Ingeniería de Software', 'jmamani@universidad.edu.bo', '71234567'),
('5678912', 'María Elena', 'Condori Flores', 'MSc.', 'Base de Datos y Sistemas', 'mcondori@universidad.edu.bo', '72345678'),
('6789123', 'Roberto', 'Fernández Gutiérrez', 'PhD.', 'Derecho Constitucional', 'rfernandez@universidad.edu.bo', '73456789'),
('7891234', 'Ana Patricia', 'Vargas Mendoza', 'Lic.', 'Administración y Finanzas', 'avargas@universidad.edu.bo', '74567891');

-- Estudiantes
INSERT INTO estudiantes (codigo, ci, nombre, apellido, carrera_id, semestre_actual, estado, email, fecha_ingreso) VALUES
('SIS-2024-001', '9876543', 'Pedro', 'Quispe Huanca', 1, 3, 'REGULAR', 'pquispe@est.universidad.edu.bo', '2023-02-05'),
('SIS-2024-002', '8765432', 'María', 'Choque Limachi', 1, 3, 'REGULAR', 'mchoque@est.universidad.edu.bo', '2023-02-05'),
('SIS-2024-003', '7654321', 'Carlos', 'Apaza Mamani', 1, 1, 'REGULAR', 'capaza@est.universidad.edu.bo', '2024-07-29'),
('SIS-2024-004', '6543219', 'Laura', 'Flores Calle', 1, 2, 'REGULAR', 'lflores@est.universidad.edu.bo', '2024-02-05'),
('DER-2024-001', '5432198', 'José', 'Condori Poma', 2, 2, 'REGULAR', 'jcondori@est.universidad.edu.bo', '2024-02-05'),
('DER-2024-002', '4321987', 'Daniela', 'Villca Ticona', 2, 1, 'REGULAR', 'dvillca@est.universidad.edu.bo', '2024-07-29'),
('DER-2024-003', '3219876', 'Miguel', 'Patzi Aruquipa', 2, 2, 'IRREGULAR', 'mpatzi@est.universidad.edu.bo', '2024-02-05'),
('ADM-2024-001', '2198765', 'Sofía', 'Gutierrez Rojas', 3, 1, 'REGULAR', 'sgutierrez@est.universidad.edu.bo', '2024-07-29'),
('ADM-2024-002', '1987654', 'Diego', 'Torrez Machaca', 3, 2, 'REGULAR', 'dtorrez@est.universidad.edu.bo', '2024-02-05'),
('SIS-2024-005', '9871234', 'Andrea', 'Limachi Cruz', 1, 4, 'REGULAR', 'alimachi@est.universidad.edu.bo', '2022-07-29');

-- Inscripciones (Gestión II-2024 activa)
INSERT INTO inscripciones (estudiante_id, materia_id, gestion_id, docente_id, estado) VALUES
-- Pedro Quispe - 3er semestre Sistemas
(1, 5, 2, 2, 'INSCRITO'),
(1, 6, 2, 1, 'INSCRITO'),
-- María Choque - 3er semestre Sistemas
(2, 5, 2, 2, 'INSCRITO'),
(2, 6, 2, 1, 'INSCRITO'),
-- Carlos Apaza - 1er semestre Sistemas
(3, 1, 2, 1, 'INSCRITO'),
(3, 2, 2, 2, 'INSCRITO'),
-- Laura Flores - 2do semestre Sistemas
(4, 3, 2, 1, 'INSCRITO'),
(4, 4, 2, 2, 'INSCRITO'),
-- José Condori - 2do semestre Derecho
(5, 11, 2, 3, 'INSCRITO'),
(5, 12, 2, 3, 'INSCRITO'),
-- Daniela Villca - 1er semestre Derecho
(6, 9, 2, 3, 'INSCRITO'),
(6, 10, 2, 3, 'INSCRITO'),
-- Sofía Gutierrez - 1er semestre Administración
(8, 13, 2, 4, 'INSCRITO'),
(8, 14, 2, 4, 'INSCRITO'),
-- Diego Torrez - 2do semestre Administración
(9, 15, 2, 4, 'INSCRITO'),
-- Andrea Limachi - 4to semestre Sistemas
(10, 7, 2, 1, 'INSCRITO'),
(10, 8, 2, 2, 'INSCRITO');

-- Notas de ejemplo (algunos estudiantes con notas completas)
INSERT INTO notas (inscripcion_id, primer_parcial, segundo_parcial, examen_final, practicas, nota_final, aprobado) VALUES
-- Pedro Quispe - Base de Datos I
(1, 72, 68, 75, 80, 73.50, TRUE),
-- Pedro Quispe - POO
(2, 85, 90, 88, 92, 88.50, TRUE),
-- María Choque - Base de Datos I
(3, 45, 50, 48, 60, 50.00, FALSE),
-- María Choque - POO
(4, 78, 82, 80, 85, 81.00, TRUE),
-- Carlos Apaza - Intro Programación
(5, 90, 88, 92, 95, 91.25, TRUE),
-- Carlos Apaza - Matemáticas I
(6, 55, 60, 52, 65, 56.75, TRUE),
-- Laura Flores - Estructura de Datos
(7, 70, 75, 72, 78, 73.25, TRUE),
-- José Condori - Derecho Civil I
(9, 60, 58, 62, 70, 62.00, TRUE),
-- Daniela Villca - Intro Derecho
(11, 80, 85, 82, 88, 83.25, TRUE),
-- Sofía Gutierrez - Administración General
(13, 40, 45, 38, 55, 43.25, FALSE);

-- Actualizar estados de inscripciones con notas
UPDATE inscripciones SET estado = 'APROBADO' WHERE id IN (1, 2, 4, 5, 6, 7, 9, 11);
UPDATE inscripciones SET estado = 'REPROBADO' WHERE id IN (3, 13);
