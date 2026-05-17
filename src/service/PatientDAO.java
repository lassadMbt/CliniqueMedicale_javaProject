package service;

import model.Patient;

import java.sql.*;
import java.util.*;

/**
 * DAO (Data Access Object) pour les patients.
 * Toutes les opérations base de données sur la table patients.
 */
public class PatientDAO {

    private final Connection conn;

    public PatientDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    // ─────────────────────────────────────────────
    //  INSERT
    // ─────────────────────────────────────────────

    public boolean ajouter(Patient p) {
        String sql = """
            INSERT OR REPLACE INTO patients
            (id, nom, prenom, telephone, email, age, groupe_sanguin, maladie_chronique)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getId());
            ps.setString(2, p.getNom());
            ps.setString(3, p.getPrenom());
            ps.setString(4, p.getTelephone());
            ps.setString(5, p.getEmail());
            ps.setInt   (6, p.getAge());
            ps.setString(7, p.getGroupeSanguin());
            ps.setString(8, p.getMaladieChronique() != null ? p.getMaladieChronique() : "");
            ps.executeUpdate();

            // Sauvegarder l'historique médical
            sauvegarderHistorique(p);
            return true;
        } catch (SQLException e) {
            System.out.println("❌ Erreur ajout patient : " + e.getMessage());
            return false;
        }
    }

    // ─────────────────────────────────────────────
    //  SELECT
    // ─────────────────────────────────────────────

    public Map<String, Patient> chargerTous() {
        Map<String, Patient> map = new LinkedHashMap<>();
        String sql = "SELECT * FROM patients ORDER BY nom, prenom";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Patient p = fromResultSet(rs);
                chargerHistorique(p);
                map.put(p.getId(), p);
            }
        } catch (SQLException e) {
            System.out.println("❌ Erreur chargement patients : " + e.getMessage());
        }
        return map;
    }

    public Optional<Patient> chercherParId(String id) {
        String sql = "SELECT * FROM patients WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Patient p = fromResultSet(rs);
                chargerHistorique(p);
                return Optional.of(p);
            }
        } catch (SQLException e) {
            System.out.println("❌ Erreur recherche patient : " + e.getMessage());
        }
        return Optional.empty();
    }

    // ─────────────────────────────────────────────
    //  DELETE
    // ─────────────────────────────────────────────

    public boolean supprimer(String id) {
        try {
            // Supprimer l'historique d'abord (FK)
            try (PreparedStatement ps = conn.prepareStatement(
                    "DELETE FROM historique_medical WHERE id_patient = ?")) {
                ps.setString(1, id);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "DELETE FROM patients WHERE id = ?")) {
                ps.setString(1, id);
                int rows = ps.executeUpdate();
                return rows > 0;
            }
        } catch (SQLException e) {
            System.out.println("❌ Erreur suppression patient : " + e.getMessage());
            return false;
        }
    }

    // ─────────────────────────────────────────────
    //  HISTORIQUE MÉDICAL
    // ─────────────────────────────────────────────

    public void ajouterNoteHistorique(String idPatient, String note) {
        String sql = "INSERT INTO historique_medical (id_patient, note) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idPatient);
            ps.setString(2, note);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("❌ Erreur historique : " + e.getMessage());
        }
    }

    private void chargerHistorique(Patient p) {
        String sql = "SELECT note FROM historique_medical WHERE id_patient = ? ORDER BY id";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getId());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                p.ajouterHistorique(rs.getString("note"));
            }
        } catch (SQLException e) {
            System.out.println("❌ Erreur chargement historique : " + e.getMessage());
        }
    }

    private void sauvegarderHistorique(Patient p) {
        if (p.getHistoriqueMedical().isEmpty()) return;
        // Effacer et réinsérer pour éviter les doublons
        try (PreparedStatement del = conn.prepareStatement(
                "DELETE FROM historique_medical WHERE id_patient = ?")) {
            del.setString(1, p.getId());
            del.executeUpdate();
        } catch (SQLException e) { /* ignore */ }

        for (String note : p.getHistoriqueMedical()) {
            ajouterNoteHistorique(p.getId(), note);
        }
    }

    // ─────────────────────────────────────────────
    //  MAPPER
    // ─────────────────────────────────────────────

    private Patient fromResultSet(ResultSet rs) throws SQLException {
        return new Patient(
                rs.getString("id"),
                rs.getString("nom"),
                rs.getString("prenom"),
                rs.getString("telephone"),
                rs.getString("email"),
                rs.getInt   ("age"),
                rs.getString("groupe_sanguin"),
                rs.getString("maladie_chronique")
        );
    }
}