package com.carloscartagena.escolar.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Configuración de conexión a la base de datos usando HikariCP (Singleton).
 * Pool de conexiones optimizado para el sistema escolar.
 */
public class DatabaseConfig {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseConfig.class);
    private static DatabaseConfig instance;
    private HikariDataSource dataSource;

    private DatabaseConfig() {
        try {
            Properties props = new Properties();
            InputStream input = getClass().getClassLoader()
                    .getResourceAsStream("database.properties");

            if (input == null) {
                throw new RuntimeException("No se encontró database.properties");
            }

            props.load(input);
            input.close();

            HikariConfig config = new HikariConfig();
            config.setJdbcUrl(props.getProperty("db.url"));
            config.setUsername(props.getProperty("db.username"));
            config.setPassword(props.getProperty("db.password"));
            config.setDriverClassName(props.getProperty("db.driver"));

            // Pool configuration
            config.setMaximumPoolSize(Integer.parseInt(
                    props.getProperty("db.pool.size", "10")));
            config.setConnectionTimeout(Long.parseLong(
                    props.getProperty("db.pool.timeout", "30000")));
            config.setIdleTimeout(Long.parseLong(
                    props.getProperty("db.pool.idle.timeout", "600000")));
            config.setMaxLifetime(Long.parseLong(
                    props.getProperty("db.pool.max.lifetime", "1800000")));

            // Optimizaciones MySQL
            config.addDataSourceProperty("cachePrepStmts", "true");
            config.addDataSourceProperty("prepStmtCacheSize", "250");
            config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
            config.addDataSourceProperty("useServerPrepStmts", "true");

            config.setPoolName("EscolarPool");

            dataSource = new HikariDataSource(config);
            logger.info("Pool de conexiones HikariCP inicializado correctamente");

        } catch (IOException e) {
            logger.error("Error al cargar configuración de base de datos", e);
            throw new RuntimeException("Error de configuración de BD", e);
        }
    }

    /**
     * Obtiene la instancia única de DatabaseConfig (Singleton).
     */
    public static synchronized DatabaseConfig getInstance() {
        if (instance == null) {
            instance = new DatabaseConfig();
        }
        return instance;
    }

    /**
     * Obtiene una conexión del pool.
     */
    public Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    /**
     * Cierra el pool de conexiones.
     */
    public void closePool() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            logger.info("Pool de conexiones cerrado");
        }
    }

    /**
     * Verifica si la conexión está activa.
     */
    public boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn.isValid(5);
        } catch (SQLException e) {
            logger.error("Error al verificar conexión", e);
            return false;
        }
    }
}
