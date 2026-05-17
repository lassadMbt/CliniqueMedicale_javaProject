package main;

import exceptions.RendezVousException;
import model.*;
import service.Clinique;
import service.FichierService;

public class Main {

    public static void main(String[] args) {

        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║      🏥  CLINIQUE MÉDICALE EL AMAL       ║");
        System.out.println("╚══════════════════════════════════════════╝\n");

        Clinique clinique = new Clinique("Clinique El Amal");

        // ─────────────────────────────────────────
        //  1. AJOUT DES MÉDECINS
        // ─────────────────────────────────────────
        System.out.println("═══ Enregistrement des médecins ═══");

        Medecin m1 = new MedecinGeneraliste(
                "M001", "Ben Ali", "Karim", "71000001",
                "karim.benali@clinique.tn", "ORD-001", 30.0);

        Medecin m2 = new MedecinSpecialiste(
                "M002", "Trabelsi", "Sonia", "71000002",
                "sonia.trabelsi@clinique.tn", "ORD-002", 60.0,
                "Cardiologie", 12);

        Medecin m3 = new MedecinSpecialiste(
                "M003", "Mansouri", "Tarek", "71000003",
                "tarek.mansouri@clinique.tn", "ORD-003", 55.0,
                "Neurologie", 8);

        clinique.ajouterMedecin(m1);
        clinique.ajouterMedecin(m2);
        clinique.ajouterMedecin(m3);

        // ─────────────────────────────────────────
        //  2. AJOUT DES PATIENTS
        // ─────────────────────────────────────────
        System.out.println("\n═══ Enregistrement des patients ═══");

        Patient p1 = new Patient("P001", "Gharbi", "Ahmed",
                "22111001", "ahmed.gharbi@mail.tn", 45, "A+", "Diabète");

        Patient p2 = new Patient("P002", "Chaabane", "Fatma",
                "22111002", "fatma@mail.tn", 32, "O-", "");

        Patient p3 = new Patient("P003", "Jebali", "Mohamed",
                "22111003", "jebali@mail.tn", 60, "B+", "Hypertension");

        clinique.ajouterPatient(p1);
        clinique.ajouterPatient(p2);
        clinique.ajouterPatient(p3);

        // ─────────────────────────────────────────
        //  3. PRISE DE RENDEZ-VOUS
        // ─────────────────────────────────────────
        System.out.println("\n═══ Prise de rendez-vous ═══");

        try {
            clinique.prendreRendezVous("P001", "M001", "15/06/2025", "09:00", "Contrôle diabète");
            clinique.prendreRendezVous("P002", "M002", "15/06/2025", "10:00", "Palpitations cardiaques");
            clinique.prendreRendezVous("P003", "M003", "16/06/2025", "11:00", "Maux de tête chroniques");
            clinique.prendreRendezVous("P001", "M002", "16/06/2025", "14:00", "Bilan cardiaque");

            // Test conflit horaire (même médecin, même créneau)
            System.out.println("\n⚠️  Test conflit horaire...");
            clinique.prendreRendezVous("P003", "M002", "15/06/2025", "10:00", "Bilan");

        } catch (RendezVousException e) {
            System.out.println(e);
        }

        // ─────────────────────────────────────────
        //  4. AFFICHAGE
        // ─────────────────────────────────────────
        clinique.afficherTousLesPatients();
        clinique.afficherTousLesMedecins();
        clinique.afficherTousLesRDV();

        // ─────────────────────────────────────────
        //  5. CONSULTATION
        // ─────────────────────────────────────────
        System.out.println("\n═══ Consultations ═══");
        try {
            clinique.effectuerConsultation("RDV001");
            clinique.effectuerConsultation("RDV002");

            // Ordonnance — polymorphisme en action
            System.out.println("\n" + m1.etablirOrdonnance(p1, "Metformine 500mg, Glibenclamide 5mg"));
            System.out.println("\n" + m2.etablirOrdonnance(p2, "Bisoprolol 5mg, Aspégic 100mg"));

            // Historique patient
            System.out.println("\n📋 Historique médical:");
            p1.afficherHistorique();
            p2.afficherHistorique();

        } catch (RendezVousException e) {
            System.out.println(e);
        }

        // ─────────────────────────────────────────
        //  6. ANNULATION D'UN RDV
        // ─────────────────────────────────────────
        System.out.println("\n═══ Annulation de RDV ═══");
        try {
            clinique.annulerRendezVous("RDV003");
        } catch (RendezVousException e) {
            System.out.println(e);
        }

        // ─────────────────────────────────────────
        //  7. AGENDA D'UN MÉDECIN
        // ─────────────────────────────────────────
        System.out.println("\n═══ Agenda Dr. Trabelsi ═══");
        try {
            clinique.afficherRDVParMedecin("M002");
        } catch (RendezVousException e) {
            System.out.println(e);
        }

        // ─────────────────────────────────────────
        //  8. STATISTIQUES
        // ─────────────────────────────────────────
        clinique.afficherStatistiques();

        // ─────────────────────────────────────────
        //  9. SAUVEGARDE CSV (Innovation +2 pts)
        // ─────────────────────────────────────────
        System.out.println("\n═══ Sauvegarde CSV (Innovation) ═══");
        FichierService.sauvegarderTout(clinique);
        FichierService.afficherFichierCSV("data/patients.csv");
        FichierService.afficherFichierCSV("data/rendez_vous.csv");

        System.out.println("\n╔══════════════════════════════════════════╗");
        System.out.println("║         ✅  Programme terminé !           ║");
        System.out.println("╚══════════════════════════════════════════╝");
    }
}   