package model;

public class RendezVous {
    private String id;
    private Patient patient;
    private Medecin medecin;
    private String date;      // format: "DD/MM/YYYY"
    private String heure;     // format: "HH:MM"
    private String motif;
    private StatutRDV statut;

    public enum StatutRDV {
        EN_ATTENTE, CONFIRME, ANNULE, TERMINE
    }

    public RendezVous(String id, Patient patient, Medecin medecin,
                      String date, String heure, String motif) {
        this.id = id;
        this.patient = patient;
        this.medecin = medecin;
        this.date = date;
        this.heure = heure;
        this.motif = motif;
        this.statut = StatutRDV.EN_ATTENTE;
    }

    public void confirmer() { this.statut = StatutRDV.CONFIRME; }
    public void annuler()   { this.statut = StatutRDV.ANNULE; }
    public void terminer()  { this.statut = StatutRDV.TERMINE; }

    // Getters
    public String getId()       { return id; }
    public Patient getPatient() { return patient; }
    public Medecin getMedecin() { return medecin; }
    public String getDate()     { return date; }
    public String getHeure()    { return heure; }
    public String getMotif()    { return motif; }
    public StatutRDV getStatut(){ return statut; }

    @Override
    public String toString() {
        return "RDV[" + id + "] " + date + " à " + heure +
                " | Patient: " + patient.getPrenom() + " " + patient.getNom() +
                " | Dr. " + medecin.getNom() +
                " | Motif: " + motif +
                " | Statut: " + statut;
    }
}