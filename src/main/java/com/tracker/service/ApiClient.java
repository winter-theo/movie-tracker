package com.tracker.service;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Classe gérant la connexion à la base de données Neon PostgreSQL
 * Utilise HikariCP pour le pool de connexions
 */
public class ApiClient {
    private static ApiClient instance;
    private HikariDataSource dataSource;

    // Configuration de la base de données Neon
    private static final String DB_URL = "jdbc:postgresql://ep-patient-moon-aizi2y1m-pooler.c-4.us-east-1.aws.neon.tech:5432/neondb";
    private static final String DB_USER = "neondb_owner";
    private static final String DB_PASSWORD = "npg_Ff3H1CeXbsWx";

    /**
     * Constructeur privé pour le pattern Singleton
     */
    private ApiClient() {
        initializeDataSource();
    }

    /**
     * Retourne l'instance unique de ApiClient (Singleton)
     */
    public static synchronized ApiClient getInstance() {
        if (instance == null) {
            instance = new ApiClient();
        }
        return instance;
    }

    /**
     * Initialise le pool de connexions HikariCP
     */
    private void initializeDataSource() {
        try {
            HikariConfig config = new HikariConfig();
            config.setJdbcUrl(DB_URL);
            config.setUsername(DB_USER);
            config.setPassword(DB_PASSWORD);

            // Configuration SSL pour Neon
            config.addDataSourceProperty("ssl", "true");
            config.addDataSourceProperty("sslmode", "require");

            // Configuration du pool
            config.setMaximumPoolSize(10);
            config.setMinimumIdle(2);
            config.setConnectionTimeout(30000);
            config.setIdleTimeout(600000);
            config.setMaxLifetime(1800000);

            // Validation de connexion
            config.setConnectionTestQuery("SELECT 1");

            dataSource = new HikariDataSource(config);
            System.out.println("✓ Connexion à Neon PostgreSQL établie avec succès");
        } catch (Exception e) {
            System.err.println("✗ Erreur lors de l'initialisation de la connexion: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Retourne une connexion depuis le pool
     * @return Connection à la base de données
     * @throws SQLException si la connexion échoue
     */
    public Connection getConnexion() throws SQLException {
        if (dataSource == null) {
            throw new SQLException("Le pool de connexions n'est pas initialisé");
        }
        return dataSource.getConnection();
    }

    /**
     * Teste la connexion à la base de données
     * @return true si la connexion est réussie, false sinon
     */
    public boolean testerConnexion() {
        try (Connection conn = getConnexion()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("Erreur lors du test de connexion: " + e.getMessage());
            return false;
        }
    }

    /**
     * Ferme le pool de connexions
     */
    public void fermerConnexion() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            System.out.println("Pool de connexions fermé");
        }
    }

    /**
     * Retourne les statistiques du pool de connexions
     */
    public String getPoolStats() {
        if (dataSource != null) {
            return String.format("Connexions actives: %d, Connexions inactives: %d, Connexions totales: %d",
                    dataSource.getHikariPoolMXBean().getActiveConnections(),
                    dataSource.getHikariPoolMXBean().getIdleConnections(),
                    dataSource.getHikariPoolMXBean().getTotalConnections());
        }
        return "Pool non initialisé";
    }
}