package com.carloscartagena.escolar;

import com.carloscartagena.escolar.config.DatabaseConfig;
import com.carloscartagena.escolar.ui.MenuPrincipal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Punto de entrada principal del Sistema de Gestión Escolar.
 * Universidad Boliviana - Sistema Académico
 *
 * @author Carlos Cartagena
 * @version 1.0.0
 */
public class Main {
    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        mostrarBanner();

        try {
            // Verificar conexión a base de datos
            System.out.println("  Conectando a base de datos...");
            DatabaseConfig dbConfig = DatabaseConfig.getInstance();

            if (dbConfig.testConnection()) {
                System.out.println("  [OK] Conexión establecida con gestion_escolar_db");
                System.out.println();
                mostrarGestionActiva();

                // Iniciar menú principal
                MenuPrincipal menu = new MenuPrincipal();
                menu.iniciar();

                // Cerrar pool al salir
                dbConfig.closePool();
            } else {
                System.out.println("  [ERROR] No se pudo conectar a la base de datos");
                System.out.println("  Verifique la configuración en database.properties");
                System.out.println("  Asegúrese de que MySQL esté ejecutándose");
            }

        } catch (Exception e) {
            logger.error("Error fatal en el sistema", e);
            System.out.println("\n  [ERROR FATAL] " + e.getMessage());
            System.out.println("  Revise los logs para más detalles.");
        }
    }

    private static void mostrarBanner() {
        System.out.println();
        System.out.println("  ╔══════════════════════════════════════════════════════════════╗");
        System.out.println("  ║                                                            ║");
        System.out.println("  ║   ███████╗ ██████╗ ███████╗                                ║");
        System.out.println("  ║   ██╔════╝██╔════╝ ██╔════╝                                ║");
        System.out.println("  ║   ███████╗██║  ███╗█████╗                                  ║");
        System.out.println("  ║   ╚════██║██║   ██║██╔══╝                                  ║");
        System.out.println("  ║   ███████║╚██████╔╝███████╗                                ║");
        System.out.println("  ║   ╚══════╝ ╚═════╝ ╚══════╝                                ║");
        System.out.println("  ║                                                            ║");
        System.out.println("  ║   SISTEMA DE GESTIÓN ESCOLAR                               ║");
        System.out.println("  ║   Universidad Boliviana - Gestión Académica                ║");
        System.out.println("  ║                                                            ║");
        System.out.println("  ║   Versión: 1.0.0                                           ║");
        System.out.println("  ║   Autor: Carlos Cartagena                                  ║");
        System.out.println("  ║   Java 17 | MySQL | JDBC | HikariCP                        ║");
        System.out.println("  ║                                                            ║");
        System.out.println("  ╚══════════════════════════════════════════════════════════════╝");
        System.out.println();
    }

    private static void mostrarGestionActiva() {
        try {
            var conn = DatabaseConfig.getInstance().getConnection();
            var ps = conn.prepareStatement(
                    "SELECT anio, semestre FROM gestiones WHERE activa = TRUE LIMIT 1");
            var rs = ps.executeQuery();

            if (rs.next()) {
                int anio = rs.getInt("anio");
                String semestre = rs.getString("semestre");
                System.out.println("  ┌─────────────────────────────────────────┐");
                System.out.printf("  │  Gestión Activa: %s/%d                  │%n", semestre, anio);
                System.out.println("  └─────────────────────────────────────────┘");
                System.out.println();
            }

            rs.close();
            ps.close();
            conn.close();
        } catch (Exception e) {
            logger.warn("No se pudo obtener la gestión activa: {}", e.getMessage());
        }
    }
}
