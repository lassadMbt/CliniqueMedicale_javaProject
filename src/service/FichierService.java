package service;

import model.*;

import java.io.*;
import java.util.Map;

/**
 * Service de sauvegarde / chargement des données en CSV.
 * → Innovation (+2 pts) : manipulation de fichiers
 */
public class FichierService {

    private static final String DOSSIER     = "data/";
    private static final String PATIENTS_CSV = DOSSIER + "patients.csv";
    private static final String MEDECINS_CSV = DOSSIER + "medecins.csv";
    private static final String RDV_CSV      = DOSSIER + "rendez_vous.csv";

    // ─────────────────────────────────────────────
    //  SAUVEGARDE
    // ─────────────────────────────────────────────

    public static void sauvegarderPatients(Map<String, Patient> patients) {
        creerDossier();
        try (PrintWriter pw = new PrintWriter(new FileWriter(PATIENTS_CSV))) {
            pw.println("id,nom,prenom,telephone,email,age,groupeSanguin,maladieChronique");
            for (Patient p : patients.values()) {
                pw.printf("%s,%s,%s,%s,%s,%d,%s,%s%n",
                        p.getId(), p.getNom(), p.getPrenom(),
                        p.getTelephone(), p.getEmail(),
                        p.getAge(), p.getGroupeSanguin(),
                        p.getMaladieChronique() != null ? p.getMaladieChronique() : "");
            }
            System.out.println("💾 Patients sauvegardés → " + PATIENTS_CSV);
        } catch (IOException e) {
            System.out.println("❌ Erreur sauvegarde patients: " + e.getMessage());
        }
    }

    public static void sauvegarderMedecins(Map<String, Medecin> medecins) {
        creerDossier();
        try (PrintWriter pw = new PrintWriter(new FileWriter(MEDECINS_CSV))) {
            pw.println("id,nom,prenom,telephone,email,numeroOrdre,tarif,type,specialite,experience");
            for (Medecin m : medecins.values()) {
                if (m instanceof MedecinSpecialiste ms) {
                    pw.printf("%s,%s,%s,%s,%s,%s,%.2f,Specialiste,%s,%d%n",
                            ms.getId(), ms.getNom(), ms.getPrenom(),
                            ms.getTelephone(), ms.getEmail(),
                            ms.getNumeroOrdre(), ms.getTarifConsultation(),
                            ms.getDomaineSpecialite(), ms.getAnneesExperience());
                } else {
                    pw.printf("%s,%s,%s,%s,%s,%s,%.2f,Generaliste,,%d%n",
                            m.getId(), m.getNom(), m.getPrenom(),
                            m.getTelephone(), m.getEmail(),
                            m.getNumeroOrdre(), m.getTarifConsultation(), 0);
                }
            }
            System.out.println("💾 Médecins sauvegardés → " + MEDECINS_CSV);
        } catch (IOException e) {
            System.out.println("❌ Erreur sauvegarde médecins: " + e.getMessage());
        }
    }

    public static void sauvegarderRendezVous(Map<String, RendezVous> rdvMap) {
        creerDossier();
        try (PrintWriter pw = new PrintWriter(new FileWriter(RDV_CSV))) {
            pw.println("id,idPatient,idMedecin,date,heure,motif,statut");
            for (RendezVous rdv : rdvMap.values()) {
                pw.printf("%s,%s,%s,%s,%s,%s,%s%n",
                        rdv.getId(),
                        rdv.getPatient().getId(),
                        rdv.getMedecin().getId(),
                        rdv.getDate(), rdv.getHeure(),
                        rdv.getMotif(), rdv.getStatut());
            }
            System.out.println("💾 Rendez-vous sauvegardés → " + RDV_CSV);
        } catch (IOException e) {
            System.out.println("❌ Erreur sauvegarde RDV: " + e.getMessage());
        }
    }

    public static void sauvegarderTout(Clinique clinique) {
        System.out.println("\n💾 Sauvegarde en cours...");
        sauvegarderPatients(clinique.getPatients());
        sauvegarderMedecins(clinique.getMedecins());
        sauvegarderRendezVous(clinique.getRendezVous());
        System.out.println("✅ Sauvegarde terminée !");
    }

    // ─────────────────────────────────────────────
    //  LECTURE (affichage CSV brut)
    // ─────────────────────────────────────────────

    public static void afficherFichierCSV(String fichier) {
        System.out.println("\n📄 Contenu de " + fichier + ":");
        try (BufferedReader br = new BufferedReader(new FileReader(fichier))) {
            String ligne;
            int num = 0;
            while ((ligne = br.readLine()) != null) {
                System.out.println("  " + (num == 0 ? "[EN-TÊTE] " : num + ". ") + ligne);
                num++;
            }
        } catch (IOException e) {
            System.out.println("❌ Fichier introuvable: " + fichier);
        }
    }

    // ─────────────────────────────────────────────
    //  UTILITAIRE
    // ─────────────────────────────────────────────

    private static void creerDossier() {
        File dossier = new File(DOSSIER);
        if (!dossier.exists()) dossier.mkdirs();
    }
}