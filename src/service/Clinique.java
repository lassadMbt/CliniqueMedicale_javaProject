package service;

import exceptions.RendezVousException;
import model.*;

import java.util.*;

/**
 * Service principal — utilise SQLite via les DAOs.
 * FichierService (CSV) est conservé comme export optionnel.
 */
public class Clinique {

    private final String nomClinique;

    // DAOs
    private final PatientDAO    patientDAO;
    private final MedecinDAO    medecinDAO;
    private final RendezVousDAO rendezVousDAO;

    // Cache en mémoire (synchronisé avec la DB)
    private final Map<String, Patient>    patients;
    private final Map<String, Medecin>    medecins;
    private final Map<String, RendezVous> rendezVous;

    private int compteurRDV;

    public Clinique(String nomClinique) {
        this.nomClinique   = nomClinique;
        this.patientDAO    = new PatientDAO();
        this.medecinDAO    = new MedecinDAO();
        this.rendezVousDAO = new RendezVousDAO();

        // Charger les données depuis SQLite au démarrage
        this.patients   = patientDAO.chargerTous();
        this.medecins   = medecinDAO.chargerTous();
        this.rendezVous = rendezVousDAO.chargerTous(patients, medecins);
        this.compteurRDV = rendezVousDAO.compterTotal() + 1;

        System.out.println("✅ Clinique chargée depuis SQLite : " +
                patients.size() + " patients, " +
                medecins.size() + " médecins, " +
                rendezVous.size() + " RDV");
    }

    // ─────────────────────────────────────────────
    //  PATIENTS
    // ─────────────────────────────────────────────

    public void ajouterPatient(Patient p) {
        patientDAO.ajouter(p);
        patients.put(p.getId(), p);
        System.out.println("✅ Patient ajouté : " + p.sePresenter());
    }

    public Patient rechercherPatient(String id) throws RendezVousException {
        Patient p = patients.get(id);
        if (p == null)
            throw new RendezVousException(
                    "Patient introuvable avec l'ID: " + id,
                    RendezVousException.TypeErreur.PATIENT_INTROUVABLE);
        return p;
    }

    public void supprimerPatient(String id) {
        patientDAO.supprimer(id);
        patients.remove(id);
    }

    public void afficherTousLesPatients() {
        System.out.println("\n👥 Patients (" + patients.size() + ") :");
        patients.values().forEach(p -> System.out.println("  - " + p.sePresenter()));
    }

    // ─────────────────────────────────────────────
    //  MÉDECINS
    // ─────────────────────────────────────────────

    public void ajouterMedecin(Medecin m) {
        medecinDAO.ajouter(m);
        medecins.put(m.getId(), m);
        System.out.println("✅ Médecin ajouté : " + m.sePresenter());
    }

    public Medecin rechercherMedecin(String id) throws RendezVousException {
        Medecin m = medecins.get(id);
        if (m == null)
            throw new RendezVousException(
                    "Médecin introuvable avec l'ID: " + id,
                    RendezVousException.TypeErreur.MEDECIN_INTROUVABLE);
        return m;
    }

    public void supprimerMedecin(String id) {
        medecinDAO.supprimer(id);
        medecins.remove(id);
    }

    public void afficherTousLesMedecins() {
        System.out.println("\n🩺 Médecins (" + medecins.size() + ") :");
        medecins.values().forEach(m -> System.out.println("  - " + m.sePresenter()));
    }

    // ─────────────────────────────────────────────
    //  RENDEZ-VOUS
    // ─────────────────────────────────────────────

    public RendezVous prendreRendezVous(String idPatient, String idMedecin,
                                        String date, String heure, String motif)
            throws RendezVousException {

        Patient patient = rechercherPatient(idPatient);
        Medecin medecin = rechercherMedecin(idMedecin);

        // Vérifier conflit via SQLite
        String idTemp = "RDV" + String.format("%03d", compteurRDV);
        if (rendezVousDAO.conflitExiste(idMedecin, date, heure, idTemp)) {
            throw new RendezVousException(
                    "Dr. " + medecin.getNom() + " a déjà un RDV le " + date + " à " + heure,
                    RendezVousException.TypeErreur.CONFLIT_HORAIRE);
        }

        String idRDV = "RDV" + String.format("%03d", compteurRDV++);
        RendezVous rdv = new RendezVous(idRDV, patient, medecin, date, heure, motif);
        rdv.confirmer();

        rendezVousDAO.ajouter(rdv);
        rendezVous.put(idRDV, rdv);
        medecin.ajouterRendezVous(rdv);

        System.out.println("✅ RDV confirmé : " + rdv);
        return rdv;
    }

    public void annulerRendezVous(String idRDV) throws RendezVousException {
        RendezVous rdv = rendezVous.get(idRDV);
        if (rdv == null)
            throw new RendezVousException(
                    "RDV introuvable : " + idRDV,
                    RendezVousException.TypeErreur.RDV_INTROUVABLE);
        rdv.annuler();
        rendezVousDAO.mettreAJourStatut(idRDV, RendezVous.StatutRDV.ANNULE);
        System.out.println("🚫 RDV annulé : " + idRDV);
    }

    public void effectuerConsultation(String idRDV) throws RendezVousException {
        RendezVous rdv = rendezVous.get(idRDV);
        if (rdv == null)
            throw new RendezVousException(
                    "RDV introuvable : " + idRDV,
                    RendezVousException.TypeErreur.RDV_INTROUVABLE);

        String resultat = rdv.getMedecin().consulter(rdv.getPatient());
        rdv.terminer();
        rendezVousDAO.mettreAJourStatut(idRDV, RendezVous.StatutRDV.TERMINE);

        // Persister la note d'historique
        String note = rdv.getPatient().getHistoriqueMedical()
                .get(rdv.getPatient().getHistoriqueMedical().size() - 1);
        patientDAO.ajouterNoteHistorique(rdv.getPatient().getId(), note);

        System.out.println(resultat);
    }

    public void afficherTousLesRDV() {
        System.out.println("\n📅 Rendez-vous (" + rendezVous.size() + ") :");
        rendezVous.values().forEach(rdv -> System.out.println("  " + rdv));
    }

    public void afficherRDVParMedecin(String idMedecin) throws RendezVousException {
        rechercherMedecin(idMedecin).afficherAgenda();
    }

    // ─────────────────────────────────────────────
    //  STATISTIQUES
    // ─────────────────────────────────────────────

    public void afficherStatistiques() {
        long termines  = rendezVous.values().stream()
                .filter(r -> r.getStatut() == RendezVous.StatutRDV.TERMINE).count();
        long annules   = rendezVous.values().stream()
                .filter(r -> r.getStatut() == RendezVous.StatutRDV.ANNULE).count();
        long confirmes = rendezVous.values().stream()
                .filter(r -> r.getStatut() == RendezVous.StatutRDV.CONFIRME).count();

        System.out.println("\n📊 Statistiques — " + nomClinique);
        System.out.println("  Patients  : " + patients.size());
        System.out.println("  Médecins  : " + medecins.size());
        System.out.println("  RDV total : " + rendezVous.size());
        System.out.println("  ├ Confirmés : " + confirmes);
        System.out.println("  ├ Terminés  : " + termines);
        System.out.println("  └ Annulés   : " + annules);
    }

    // ─────────────────────────────────────────────
    //  GETTERS (pour les vues JavaFX)
    // ─────────────────────────────────────────────

    public Map<String, Patient>    getPatients()    { return patients; }
    public Map<String, Medecin>    getMedecins()    { return medecins; }
    public Map<String, RendezVous> getRendezVous()  { return rendezVous; }
    public String getNomClinique()                  { return nomClinique; }
}