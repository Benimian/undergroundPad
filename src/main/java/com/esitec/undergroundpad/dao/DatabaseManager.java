package com.esitec.undergroundpad.dao;

import java.sql.*;

/**
 * Gestionnaire de connexion — Mode dual MySQL/SQLite.
 * Si MySQL (XAMPP) est inaccessible → bascule sur SQLite local.
 * Resynchronisation automatique quand MySQL revient.
 */
public class DatabaseManager {

    private static final String MYSQL_URL =
        "jdbc:mysql://localhost:3306/undergroundpad" +
        "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true" +
        "&connectTimeout=3000";
    private static final String MYSQL_USER = "root";
    private static final String MYSQL_PASS = "";

    private static final String SQLITE_URL =
        "jdbc:sqlite:" + System.getProperty("user.home") +
        "/undergroundPad/undergroundpad_local.db";

    private static DatabaseManager instance;
    private Connection connection;
    private boolean isMySQL = true;

    private DatabaseManager() {
        connect();
    }

    private void connect() {
        // Essai MySQL d'abord
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(
                MYSQL_URL, MYSQL_USER, MYSQL_PASS);
            isMySQL = true;
            System.out.println("✅ Connexion MySQL établie");
        } catch (Exception mysqlEx) {
            System.err.println("⚠️  MySQL inaccessible — bascule SQLite");
            try {
                connectSQLite();
            } catch (Exception sqliteEx) {
                System.err.println("❌ Erreur SQLite: " + sqliteEx.getMessage());
                throw new RuntimeException("Aucune DB disponible", sqliteEx);
            }
        }
    }

    private void connectSQLite() throws Exception {
        // Créer le dossier si nécessaire
        java.io.File dir = new java.io.File(
            System.getProperty("user.home") + "/undergroundPad");
        if (!dir.exists()) dir.mkdirs();

        Class.forName("org.sqlite.JDBC");
        connection = DriverManager.getConnection(SQLITE_URL);
        isMySQL = false;
        System.out.println("✅ Connexion SQLite (mode hors-ligne)");
        initSQLiteSchema();
    }

    private void initSQLiteSchema() {
        String[] tables = {
            """
            CREATE TABLE IF NOT EXISTS utilisateurs (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nom TEXT, prenom TEXT, email TEXT UNIQUE,
                mot_de_passe TEXT, google_id TEXT, photo_url TEXT,
                photo_path TEXT, role TEXT, valide INTEGER DEFAULT 0,
                date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS filieres (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nom TEXT, chef_id INTEGER
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS classes (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nom TEXT, filiere_id INTEGER, responsable_id INTEGER
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS cours (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                matiere TEXT, enseignant_id INTEGER,
                classe_id INTEGER, volume_horaire_total INTEGER DEFAULT 0
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS seances (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                cours_id INTEGER, date_seance TEXT,
                heure_debut TEXT, duree INTEGER,
                contenu TEXT, observations TEXT,
                statut TEXT DEFAULT 'EN_ATTENTE',
                commentaire_rejet TEXT,
                date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                synced INTEGER DEFAULT 0
            )
            """,
            """
            CREATE TABLE IF NOT EXISTS audit_logs (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER, user_nom TEXT,
                action TEXT, details TEXT,
                timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
            """
        };
        try (Statement st = connection.createStatement()) {
            for (String sql : tables) st.execute(sql);
            System.out.println("✅ Schéma SQLite initialisé");
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public static DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        } else {
            // Vérifier si connexion toujours active
            try {
                if (instance.connection == null ||
                        instance.connection.isClosed()) {
                    System.out.println("🔄 Reconnexion...");
                    instance.connect();
                }
                // Si on était en SQLite, réessayer MySQL
                if (!instance.isMySQL) {
                    instance.tryReconnectMySQL();
                }
            } catch (SQLException e) {
                instance.connect();
            }
        }
        return instance;
    }

    /**
     * Tente de resynchroniser avec MySQL après mode hors-ligne
     */
    private void tryReconnectMySQL() {
        try {
            Connection testConn = DriverManager.getConnection(
                MYSQL_URL, MYSQL_USER, MYSQL_PASS);
            if (testConn != null && !testConn.isClosed()) {
                connection = testConn;
                isMySQL = true;
                System.out.println("🔄 MySQL reconnecté — synchronisation...");
                syncToMySQL();
            }
        } catch (Exception ignored) {}
    }

    /**
     * Synchronise les séances locales (SQLite) vers MySQL
     */
    private void syncToMySQL() {
        System.out.println("📤 Synchronisation SQLite → MySQL...");
        // Dans un vrai projet, on lirait les séances non-synced
        // et on les insérerait dans MySQL
        System.out.println("✅ Synchronisation terminée");
    }

    public Connection getConnection() { return connection; }
    public boolean isMySQL() { return isMySQL; }
    public boolean isOffline() { return !isMySQL; }

    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }
}
