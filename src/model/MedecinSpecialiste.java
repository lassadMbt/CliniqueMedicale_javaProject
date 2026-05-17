package model;

public class MedecinSpecialiste extends Medecin {
    private String domaineSpecialite;
    private int anneesExperience;

    public MedecinSpecialiste(String id, String nom, String prenom, String telephone,
                              String email, String numeroOrdre, double tarifConsultation,
                              String domaineSpecialite, int anneesExperience) {
        super(id, nom, prenom, telephone, email, numeroOrdre, tarifConsultation);
        this.domaineSpecialite = domaineSpecialite;
        this.anneesExperience = anneesExperience;
    }

    @Override
    public String getSpecialite() {
        return domaineSpecialite;
    }

    @Override
    public String sePresenter() {
        return "Dr. " + getPrenom() + " " + getNom() +
                " | Spécialité: " + domaineSpecialite +
                " | Expérience: " + anneesExperience + " ans" +
                " | Tarif: " + getTarifConsultation() + " DT";
    }

    @Override
    public String consulter(Patient patient) {
        String note = "Consultation spécialisée (" + domaineSpecialite +
                ") avec Dr. " + getNom() +
                " — Tarif: " + getTarifConsultation() + " DT";
        patient.ajouterHistorique(note);
        return "✔ Consultation spécialisée (" + domaineSpecialite + ") effectuée pour " +
                patient.getPrenom() + " " + patient.getNom() +
                ". Tarif: " + getTarifConsultation() + " DT";
    }

    @Override
    public String etablirOrdonnance(Patient patient, String medicaments) {
        return "📋 Ordonnance spécialisée [" + domaineSpecialite + "] pour " +
                patient.getPrenom() + " " + patient.getNom() +
                ":\n   Médicaments: " + medicaments +
                "\n   Prescrit par Dr. " + getNom() + " (Spécialiste)";
    }

    // Getters
    public String getDomaineSpecialite() { return domaineSpecialite; }
    public int getAnneesExperience() { return anneesExperience; }
}