package service;

import model.Medecin;
import model.MedecinGeneraliste;
import model.MedecinSpecialiste;

import java.sql.*;
import java.util.*;

/**
 * DAO pour les médecins.
 */
public class MedecinDAO {

    private final Connection conn;

    public MedecinDAO() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    // ─────────────────────────────────────────────
    //  INSERT
    // ─────────────────────────────────────────────

    public boolean ajouter(Medecin m) {
        String sql = """
            INSERT OR REPLACE INTO medecins
            (id, nom, prenom, telephone, email, numero_ordre, tarif,
             type, specialite, annees_experience)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getId());
            ps.setString(2, m.getNom());
            ps.setString(3, m.getPrenom());
            ps.setString(4, m.getTelephone());
            ps.setString(5, m.getEmail());
            ps.setString(6, m.getNumeroOrdre());
            ps.setDouble(7, m.getTarifConsultation());

            if (m instanceof MedecinSpecialiste ms) {
                ps.setString(8, "Specialiste");
                ps.setString(9, ms.getDomaineSpecialite());
                ps.setInt   (10, ms.getAnneesExperience());
            } else {
                ps.setString(8, "Generaliste");
                ps.setString(9, "");
                ps.setInt   (10, 0);
            }
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("❌ Erreur ajout médecin : " + e.getMessage());
            return false;
        }
    }

    // ─────────────────────────────────────────────
    //  SELECT
    // ─────────────────────────────────────────────

    public Map<String, Medecin> chargerTous() {
        Map<String, Medecin> map = new LinkedHashMap<>();
        String sql = "SELECT * FROM medecins ORDER BY nom, prenom";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Medecin m = fromResultSet(rs);
                map.put(m.getId(), m);
            }
        } catch (SQLException e) {
            System.out.println("❌ Erreur chargement médecins : " + e.getMessage());
        }
        return map;
    }

    public Optional<Medecin> chercherParId(String id) {
        String sql = "SELECT * FROM medecins WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(fromResultSet(rs));
        } catch (SQLException e) {
            System.out.println("❌ Erreur recherche médecin : " + e.getMessage());
        }
        return Optional.empty();
    }

    // ─────────────────────────────────────────────
    //  DELETE
    // ─────────────────────────────────────────────

    public boolean supprimer(String id) {
        String sql = "DELETE FROM medecins WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("❌ Erreur suppression médecin : " + e.getMessage());
            return false;
        }
    }

    // ─────────────────────────────────────────────
    //  MAPPER
    // ─────────────────────────────────────────────

    private Medecin fromResultSet(ResultSet rs) throws SQLException {
        String type = rs.getString("type");
        if ("Specialiste".equals(type)) {
            return new MedecinSpecialiste(
                    rs.getString("id"),
                    rs.getString("nom"),
                    rs.getString("prenom"),
                    rs.getString("telephone"),
                    rs.getString("email"),
                    rs.getString("numero_ordre"),
                    rs.getDouble("tarif"),
                    rs.getString("specialite"),
                    rs.getInt   ("annees_experience")
            );
        } else {
            return new MedecinGeneraliste(
                    rs.getString("id"),
                    rs.getString("nom"),
                    rs.getString("prenom"),
                    rs.getString("telephone"),
                    rs.getString("email"),
                    rs.getString("numero_ordre"),
                    rs.getDouble("tarif")
            );
        }
    }
}