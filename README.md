# Sistema de Gestión Escolar - Java

![Java](https://img.shields.io/badge/Java-17-orange?style=for-the-badge&logo=openjdk&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8.0-blue?style=for-the-badge&logo=mysql&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-3.9-red?style=for-the-badge&logo=apache-maven&logoColor=white)
![HikariCP](https://img.shields.io/badge/HikariCP-5.1.0-green?style=for-the-badge)
![License](https://img.shields.io/badge/License-MIT-yellow?style=for-the-badge)

## Descripción

Sistema de gestión académica universitaria desarrollado en Java, diseñado para el contexto educativo **boliviano**. Permite administrar estudiantes, docentes, materias, inscripciones y calificaciones siguiendo las normativas del sistema universitario de Bolivia.

## Contexto Educativo Boliviano

Este sistema está adaptado al sistema educativo universitario de Bolivia:

- **Nota mínima de aprobación:** 51/100
- **Gestiones semestrales:** Gestión I (febrero-junio) y Gestión II (julio-diciembre)
- **Ponderación de notas:** Primer Parcial (25%) + Segundo Parcial (25%) + Examen Final (30%) + Prácticas (20%)
- **Estados estudiantiles:** Regular, Irregular, Egresado
- **Títulos docentes:** Lic., Ing., MSc., PhD.
- **Sistema de créditos** por materia
- **Kárdex académico** histórico por estudiante

## Características

- **Gestión de Estudiantes:** CRUD completo, búsqueda por código, kárdex académico
- **Gestión de Docentes:** Registro con título académico, asignación de materias
- **Plan de Estudios:** Materias organizadas por carrera y semestre con créditos y horas
- **Inscripciones:** Validación de semestre, control de duplicados, gestión activa
- **Calificaciones:** Cálculo automático de nota final, detección de aprobación/reprobación
- **Boletín de Notas:** Calificaciones detalladas por gestión
- **Ranking:** Clasificación de estudiantes por materia
- **Promoción de Semestre:** Verificación automática de requisitos
- **Reportes:** Estadísticas generales, aprobados/reprobados, por carrera

## Tecnologías

| Tecnología | Versión | Uso |
|------------|---------|-----|
| Java | 17 | Lenguaje principal |
| MySQL | 8.0+ | Base de datos |
| mysql-connector-j | 8.2.0 | Driver JDBC |
| HikariCP | 5.1.0 | Pool de conexiones |
| Logback | 1.4.14 | Sistema de logs |
| JUnit | 5.10.1 | Testing |
| Maven | 3.9+ | Build & dependencias |

## Estructura del Proyecto

```
sistema-gestion-escolar-java/
├── pom.xml
├── README.md
├── .gitignore
└── src/
    └── main/
        ├── java/com/carloscartagena/escolar/
        │   ├── Main.java
        │   ├── config/
        │   │   └── DatabaseConfig.java       # Singleton HikariCP
        │   ├── model/
        │   │   ├── Estudiante.java
        │   │   ├── Docente.java
        │   │   ├── Materia.java
        │   │   ├── Carrera.java
        │   │   ├── Gestion.java
        │   │   ├── Inscripcion.java
        │   │   └── Nota.java
        │   ├── dao/
        │   │   ├── EstudianteDAO.java
        │   │   ├── DocenteDAO.java
        │   │   ├── MateriaDAO.java
        │   │   ├── InscripcionDAO.java
        │   │   └── NotaDAO.java
        │   ├── service/
        │   │   └── EscolarService.java
        │   └── ui/
        │       └── MenuPrincipal.java
        └── resources/
            ├── database.properties
            ├── schema.sql
            └── logback.xml
```

## Instalación y Configuración

### Requisitos Previos

- Java 17 o superior
- MySQL 8.0 o superior
- Maven 3.9 o superior

### Pasos de Instalación

1. **Clonar el repositorio:**
```bash
git clone https://github.com/carloscartagena/sistema-gestion-escolar-java.git
cd sistema-gestion-escolar-java
```

2. **Configurar la base de datos:**
```bash
mysql -u root -p < src/main/resources/schema.sql
```

3. **Configurar conexión** en `src/main/resources/database.properties`:
```properties
db.url=jdbc:mysql://localhost:3306/gestion_escolar_db
db.username=root
db.password=tu_password
```

4. **Compilar el proyecto:**
```bash
mvn clean compile
```

5. **Ejecutar:**
```bash
mvn exec:java -Dexec.mainClass="com.carloscartagena.escolar.Main"
```

## Menú del Sistema

```
╔══════════════════════════════════════════════╗
║      SISTEMA DE GESTIÓN ESCOLAR              ║
╠══════════════════════════════════════════════╣
║  1. Estudiantes                             ║
║  2. Docentes                                ║
║  3. Materias                                ║
║  4. Inscripciones                           ║
║  5. Notas                                   ║
║  6. Reportes                                ║
║  0. Salir                                   ║
╚══════════════════════════════════════════════╝
```

## Datos de Prueba Incluidos

El script `schema.sql` incluye datos de ejemplo:

- **3 Carreras:** Ingeniería de Sistemas, Derecho, Administración de Empresas
- **15 Materias** distribuidas por carrera y semestre
- **4 Docentes** con diferentes títulos académicos
- **10 Estudiantes** en diferentes semestres y estados
- **Gestión activa:** II/2024
- **Inscripciones y notas** de ejemplo

## Cálculo de Notas

```
Nota Final = (Primer Parcial × 0.25) + (Segundo Parcial × 0.25) 
           + (Examen Final × 0.30) + (Prácticas × 0.20)

Aprobado: Nota Final >= 51
```

### Escala de Calificaciones

| Rango | Calificación |
|-------|-------------|
| 90-100 | EXCELENTE |
| 80-89 | MUY BUENO |
| 70-79 | BUENO |
| 60-69 | SUFICIENTE |
| 51-59 | APROBADO |
| 0-50 | REPROBADO |

## Patrones de Diseño

- **DAO Pattern:** Separación de lógica de acceso a datos
- **Singleton:** Pool de conexiones (DatabaseConfig)
- **Service Layer:** Lógica de negocio centralizada
- **MVC:** Separación Model-View-Controller

## Autor

**Carlos Cartagena**

- GitHub: [@carloscartagena](https://github.com/carloscartagena)

## Licencia

Este proyecto está bajo la Licencia MIT.

---

*Desarrollado con Java 17 para el sistema educativo universitario boliviano.*
