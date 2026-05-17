package model;

import java.util.ArrayList;
import java.util.List;

public class Patient extends Personne {
    private int age;
    private String groupeSanguin;
    private String maladieChronique;
    private List<String> historiqueMedical;

    public Patient(String id, String nom, String prenom, String telephone,
                   String email, int age, String groupeSanguin, String maladieChronique) {
        super(id, nom, prenom, telephone, email);
        this.age = age;
        this.groupeSanguin = groupeSanguin;
        this.maladieChronique = maladieChronique;
        this.historiqueMedical = new ArrayList<>();
    }

    @Override
    public String sePresenter() {
        return "Patient: " + getPrenom() + " " + getNom() +
                " | Age: " + age +
                " | Groupe sanguin: " + groupeSanguin +
                (maladieChronique != null && !maladieChronique.isEmpty()
                        ? " | Maladie chronique: " + maladieChronique : "");
    }

    public void ajouterHistorique(String note) {
        historiqueMedical.add(note);
    }

    public void afficherHistorique() {
        if (historiqueMedical.isEmpty()) {
            System.out.println("  Aucun historique médical.");
        } else {
            System.out.println("  Historique médical de " + getPrenom() + " " + getNom() + ":");
            for (int i = 0; i < historiqueMedical.size(); i++) {
                System.out.println("    " + (i + 1) + ". " + historiqueMedical.get(i));
            }
        }
    }

    // Getters & Setters
    public int getAge() { return age; }
    public String getGroupeSanguin() { return groupeSanguin; }
    public String getMaladieChronique() { return maladieChronique; }
    public List<String> getHistoriqueMedical() { return historiqueMedical; }

    public void setAge(int age) { this.age = age; }
    public void setMaladieChronique(String maladieChronique) { this.maladieChronique = maladieChronique; }
}