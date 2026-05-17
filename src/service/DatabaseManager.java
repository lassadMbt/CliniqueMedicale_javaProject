package service;

import java.sql.*;

/**
 * Gestionnaire de la base de données SQLite.
 * Crée la connexion et initialise le schéma au premier lancement.
 * Pattern Singleton — une seule connexion partagée.
 */
public class DatabaseManager {

    private static final String DB_FILE = "clinique.db";
    private static final String URL     = "jdbc:sqlite:" + DB_FILE;

    private static DatabaseManager instance;
    private Connection connection;

    // ─────────────────────────────────────────────
    //  SINGLETON
    // ─────────────────────────────────────────────

    private DatabaseManager() {
        initialiser();
    }

    public static DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }

    // ─────────────────────────────────────────────
    //  INITIALISATION
    // ─────────────────────────────────────────────

    private void initialiser() {
        try {
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection(URL);
            connection.createStatement().execute("PRAGMA foreign_keys = ON");
            System.out.println("✅ Base de données SQLite connectée : " + DB_FILE);
            creerTables();
        } catch (Exception e) {
            System.out.println("❌ Erreur connexion SQLite : " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    // ─────────────────────────────────────────────
    //  CRÉATION DES TABLES
    // ─────────────────────────────────────────────

    private void creerTables() throws SQLException {
        Statement stmt = connection.createStatement();

        // Table PATIENTS
        stmt.execute("""
            CREATE TABLE IF NOT EXISTS patients (
                id               TEXT PRIMARY KEY,
                nom              TEXT NOT NULL,
                prenom           TEXT NOT NULL,
                telephone        TEXT,
                email            TEXT,
                age              INTEGER,
                groupe_sanguin   TEXT,
                maladie_chronique TEXT DEFAULT ''
            )
        """);

        // Table MEDECINS
        stmt.execute("""
            CREATE TABLE IF NOT EXISTS medecins (
                id               TEXT PRIMARY KEY,
                nom              TEXT NOT NULL,
                prenom           TEXT NOT NULL,
                telephone        TEXT,
                email            TEXT,
                numero_ordre     TEXT,
                tarif            REAL,
                type             TEXT NOT NULL,
                specialite       TEXT DEFAULT '',
                annees_experience INTEGER DEFAULT 0
            )
        """);

        // Table RENDEZ_VOUS
        stmt.execute("""
            CREATE TABLE IF NOT EXISTS rendez_vous (
                id          TEXT PRIMARY KEY,
                id_patient  TEXT NOT NULL,
                id_medecin  TEXT NOT NULL,
                date        TEXT NOT NULL,
                heure       TEXT NOT NULL,
                motif       TEXT,
                statut      TEXT DEFAULT 'CONFIRME',
                FOREIGN KEY (id_patient) REFERENCES patients(id),
                FOREIGN KEY (id_medecin) REFERENCES medecins(id)
            )
        """);

        // Table HISTORIQUE_MEDICAL
        stmt.execute("""
            CREATE TABLE IF NOT EXISTS historique_medical (
                id          INTEGER PRIMARY KEY AUTOINCREMENT,
                id_patient  TEXT NOT NULL,
                note        TEXT NOT NULL,
                FOREIGN KEY (id_patient) REFERENCES patients(id)
            )
        """);

        stmt.close();
        System.out.println("✅ Tables SQLite initialisées.");
    }

    // ─────────────────────────────────────────────
    //  RESET — Vider toutes les tables
    // ─────────────────────────────────────────────

    public void viderToutesLesTables() {
        try {
            Statement stmt = connection.createStatement();
            stmt.execute("DELETE FROM rendez_vous");
            stmt.execute("DELETE FROM historique_medical");
            stmt.execute("DELETE FROM patients");
            stmt.execute("DELETE FROM medecins");
            stmt.close();
            System.out.println("🧹 Base de données vidée.");
        } catch (SQLException e) {
            System.out.println("❌ Erreur reset DB : " + e.getMessage());
        }
    }

    // ─────────────────────────────────────────────
    //  FERMETURE
    // ─────────────────────────────────────────────

    public void fermer() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("🔒 Connexion SQLite fermée.");
            }
        } catch (SQLException e) {
            System.out.println("❌ Erreur fermeture : " + e.getMessage());
        }
    }
}