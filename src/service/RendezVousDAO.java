package service;

import model.Medecin;
import model.Patient;
import model.RendezVous;

import java.sql.*;
import java.util.*;

/**
 * DAO pour les rendez-vous.
 */
public class RendezVousDAO {

    private final Connection conn;

    public RendezVousDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    // ─────────────────────────────────────────────
    //  INSERT
    // ─────────────────────────────────────────────

    public boolean ajouter(RendezVous rdv) {
        String sql = """
            INSERT OR REPLACE INTO rendez_vous
            (id, id_patient, id_medecin, date, heure, motif, statut)
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, rdv.getId());
            ps.setString(2, rdv.getPatient().getId());
            ps.setString(3, rdv.getMedecin().getId());
            ps.setString(4, rdv.getDate());
            ps.setString(5, rdv.getHeure());
            ps.setString(6, rdv.getMotif());
            ps.setString(7, rdv.getStatut().name());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("❌ Erreur ajout RDV : " + e.getMessage());
            return false;
        }
    }

    // ─────────────────────────────────────────────
    //  UPDATE STATUT
    // ─────────────────────────────────────────────

    public boolean mettreAJourStatut(String idRDV, RendezVous.StatutRDV statut) {
        String sql = "UPDATE rendez_vous SET statut = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statut.name());
            ps.setString(2, idRDV);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("❌ Erreur MAJ statut RDV : " + e.getMessage());
            return false;
        }
    }

    // ─────────────────────────────────────────────
    //  SELECT
    // ─────────────────────────────────────────────

    public Map<String, RendezVous> chargerTous(
            Map<String, Patient> patients,
            Map<String, Medecin> medecins) {

        Map<String, RendezVous> map = new LinkedHashMap<>();
        String sql = "SELECT * FROM rendez_vous ORDER BY date, heure";

        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                String idPatient = rs.getString("id_patient");
                String idMedecin = rs.getString("id_medecin");

                Patient p = patients.get(idPatient);
                Medecin m = medecins.get(idMedecin);

                if (p == null || m == null) continue; // données orphelines

                RendezVous rdv = new RendezVous(
                        rs.getString("id"), p, m,
                        rs.getString("date"),
                        rs.getString("heure"),
                        rs.getString("motif")
                );

                // Restaurer le statut
                String statutStr = rs.getString("statut");
                switch (statutStr) {
                    case "CONFIRME"  -> rdv.confirmer();
                    case "ANNULE"    -> rdv.annuler();
                    case "TERMINE"   -> rdv.terminer();
                }

                map.put(rdv.getId(), rdv);
            }
        } catch (SQLException e) {
            System.out.println("❌ Erreur chargement RDV : " + e.getMessage());
        }
        return map;
    }

    // ─────────────────────────────────────────────
    //  DELETE
    // ─────────────────────────────────────────────

    public boolean supprimer(String id) {
        String sql = "DELETE FROM rendez_vous WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("❌ Erreur suppression RDV : " + e.getMessage());
            return false;
        }
    }

    // ─────────────────────────────────────────────
    //  VÉRIFIER CONFLIT HORAIRE
    // ─────────────────────────────────────────────

    public boolean conflitExiste(String idMedecin, String date,
                                 String heure, String idRdvExclu) {
        String sql = """
            SELECT COUNT(*) FROM rendez_vous
            WHERE id_medecin = ? AND date = ? AND heure = ?
            AND statut != 'ANNULE' AND id != ?
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idMedecin);
            ps.setString(2, date);
            ps.setString(3, heure);
            ps.setString(4, idRdvExclu != null ? idRdvExclu : "");
            ResultSet rs = ps.executeQuery();
            return rs.getInt(1) > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    // ─────────────────────────────────────────────
    //  PROCHAIN ID RDV
    // ─────────────────────────────────────────────

    public int compterTotal() {
        String sql = "SELECT COUNT(*) FROM rendez_vous";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.getInt(1);
        } catch (SQLException e) {
            return 0;
        }
    }
}