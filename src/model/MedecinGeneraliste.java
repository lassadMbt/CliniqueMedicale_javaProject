package model;

public class MedecinGeneraliste extends Medecin {

    public MedecinGeneraliste(String id, String nom, String prenom, String telephone,
                              String email, String numeroOrdre, double tarifConsultation) {
        super(id, nom, prenom, telephone, email, numeroOrdre, tarifConsultation);
    }

    @Override
    public String getSpecialite() {
        return "Médecine Générale";
    }

    @Override
    public String sePresenter() {
        return "Dr. " + getPrenom() + " " + getNom() +
                " | Spécialité: " + getSpecialite() +
                " | Tarif: " + getTarifConsultation() + " DT";
    }

    @Override
    public String consulter(Patient patient) {
        String note = "Consultation générale avec Dr. " + getNom() +
                " — Tarif: " + getTarifConsultation() + " DT";
        patient.ajouterHistorique(note);
        return "✔ Consultation générale effectuée pour " + patient.getPrenom() +
                " " + patient.getNom() + ". Tarif: " + getTarifConsultation() + " DT";
    }

    @Override
    public String etablirOrdonnance(Patient patient, String medicaments) {
        return "📋 Ordonnance pour " + patient.getPrenom() + " " + patient.getNom() +
                ":\n   Médicaments: " + medicaments +
                "\n   Prescrit par Dr. " + getNom() + " (Généraliste)";
    }
}