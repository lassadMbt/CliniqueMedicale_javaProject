package model;

public abstract class Personne {
    private String id;
    private String nom;
    private String prenom;
    private String telephone;
    private String email;

    public Personne(String id, String nom, String prenom, String telephone, String email) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.telephone = telephone;
        this.email = email;
    }

    // Méthode abstraite : chaque personne se présente différemment
    public abstract String sePresenter();

    // Getters & Setters
    public String getId() { return id; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public String getTelephone() { return telephone; }
    public String getEmail() { return email; }

    public void setNom(String nom) { this.nom = nom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public void setEmail(String email) { this.email = email; }

    @Override
    public String toString() {
        return "[" + id + "] " + prenom + " " + nom;
    }
}