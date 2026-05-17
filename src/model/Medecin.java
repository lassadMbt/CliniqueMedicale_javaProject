package model;

import interfaces.Consultable;
import java.util.ArrayList;
import java.util.List;

public abstract class Medecin extends Personne implements Consultable {
    private String numeroOrdre;
    private double tarifConsultation;
    private List<RendezVous> agenda;

    public Medecin(String id, String nom, String prenom, String telephone,
                   String email, String numeroOrdre, double tarifConsultation) {
        super(id, nom, prenom, telephone, email);
        this.numeroOrdre = numeroOrdre;
        this.tarifConsultation = tarifConsultation;
        this.agenda = new ArrayList<>();
    }

    public abstract String getSpecialite();

    public void ajouterRendezVous(RendezVous rdv) {
        agenda.add(rdv);
    }

    public void afficherAgenda() {
        System.out.println("  Agenda du Dr. " + getPrenom() + " " + getNom() + " (" + getSpecialite() + "):");
        if (agenda.isEmpty()) {
            System.out.println("    Aucun rendez-vous.");
        } else {
            for (RendezVous rdv : agenda) {
                System.out.println("    - " + rdv);
            }
        }
    }

    // Getters & Setters
    public String getNumeroOrdre() { return numeroOrdre; }
    public double getTarifConsultation() { return tarifConsultation; }
    public List<RendezVous> getAgenda() { return agenda; }
    public void setTarifConsultation(double tarif) { this.tarifConsultation = tarif; }
}