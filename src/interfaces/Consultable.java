package interfaces;

import model.Patient;

public interface Consultable {
    /**
     * Effectue une consultation pour un patient.
     * @param patient Le patient à consulter
     * @return Un message résumant la consultation
     */
    String consulter(Patient patient);

    /**
     * Établit une ordonnance pour un patient.
     * @param patient     Le patient concerné
     * @param medicaments La liste des médicaments prescrits
     * @return L'ordonnance sous forme de texte
     */
    String etablirOrdonnance(Patient patient, String medicaments);
}