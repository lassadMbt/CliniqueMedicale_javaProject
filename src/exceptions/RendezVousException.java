package exceptions;

public class RendezVousException extends Exception {

    public enum TypeErreur {
        CONFLIT_HORAIRE,
        PATIENT_INTROUVABLE,
        MEDECIN_INTROUVABLE,
        RDV_INTROUVABLE,
        DATE_INVALIDE
    }

    private TypeErreur typeErreur;

    public RendezVousException(String message, TypeErreur typeErreur) {
        super(message);
        this.typeErreur = typeErreur;
    }

    public TypeErreur getTypeErreur() {
        return typeErreur;
    }

    @Override
    public String toString() {
        return "❌ [" + typeErreur + "] " + getMessage();
    }
}