package service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Service d'appel aux APIs externes :
 *  - ZenQuotes API   → citations motivantes pour les patients
 *  - OpenFDA API     → informations sur les médicaments (en anglais)
 *  - MyMemory API    → traduction anglais → français des résultats FDA
 */
public class ApiService {

    private static final String ZENQUOTES_URL  = "https://zenquotes.io/api/random";
    private static final String OPENFDA_URL    = "https://api.fda.gov/drug/label.json?search=";
    private static final String MYMEMORY_URL   = "https://api.mymemory.translated.net/get?langpair=en|fr&q=";

    // ─────────────────────────────────────────────
    //  ZENQUOTES — Citation motivante
    // ─────────────────────────────────────────────

    /**
     * Retourne un objet ZenQuoteResult avec la citation et l'auteur.
     */
    public static ZenQuoteResult getCitationMotivante() {
        try {
            String json = appelHTTP(ZENQUOTES_URL);
            if (json == null || json.isEmpty()) return erreurZen();

            // Parse : [{"q":"...","a":"...","h":"..."}]
            // extraireValeurLong gère les guillemets échappés (\") dans le texte
            String quote  = extraireValeurLong(json, "\"q\":\"");
            String auteur = extraireValeurLong(json, "\"a\":\"");

            if (quote == null || quote.isEmpty()) return erreurZen();

            quote  = decoderHTML(decoderUnicode(quote));
            auteur = decoderHTML(decoderUnicode(auteur != null ? auteur : ""));

            return new ZenQuoteResult(quote, auteur, true);

        } catch (Exception e) {
            return erreurZen();
        }
    }

    private static ZenQuoteResult erreurZen() {
        return new ZenQuoteResult(
                "La santé est la première richesse.",
                "Proverbe",
                false
        );
    }

    // ─────────────────────────────────────────────
    //  OPENFDA — Suggestions (autocomplete)
    // ─────────────────────────────────────────────

    // Liste locale de médicaments courants — fallback garanti sans réseau
    private static final String[] MEDICAMENTS_LOCAUX = {
            "ASPIRIN", "ASPIRIN LOW DOSE", "ASPIRIN CARDIO",
            "AMOXICILLIN", "AMOXICILLIN CLAVULANATE",
            "IBUPROFEN", "IBUPROFEN PM",
            "PARACETAMOL", "ACETAMINOPHEN",
            "PENICILLIN", "PENICILLIN V POTASSIUM", "PENICILLIN G",
            "METFORMIN", "METFORMIN HCL",
            "OMEPRAZOLE", "OMEPRAZOLE MAGNESIUM",
            "LISINOPRIL", "ATORVASTATIN", "AMLODIPINE",
            "CIPROFLOXACIN", "AZITHROMYCIN", "DOXYCYCLINE",
            "LORATADINE", "CETIRIZINE", "DIPHENHYDRAMINE",
            "METRONIDAZOLE", "FLUCONAZOLE", "CLINDAMYCIN",
            "PREDNISONE", "PREDNISOLONE", "DEXAMETHASONE",
            "INSULIN", "INSULIN GLARGINE", "INSULIN LISPRO",
            "SALBUTAMOL", "ALBUTEROL", "BUDESONIDE",
            "SIMVASTATIN", "ROSUVASTATIN",
            "HYDROCHLOROTHIAZIDE", "FUROSEMIDE",
            "WARFARIN", "CLOPIDOGREL",
            "DIAZEPAM", "ALPRAZOLAM", "SERTRALINE",
            "MORPHINE", "CODEINE", "TRAMADOL"
    };

    /**
     * Retourne des suggestions pour l'autocomplete.
     * Cherche d'abord via OpenFDA, puis utilise la liste locale comme fallback.
     */
    public static java.util.List<String> chercherSuggestions(String terme) {
        java.util.List<String> suggestions = new java.util.ArrayList<>();
        if (terme == null || terme.trim().length() < 2) return suggestions;

        String termUpper = terme.trim().toUpperCase();

        // ── 1. Recherche via OpenFDA ──
        try {
            // Format correct : search=aspirin&limit=8 (recherche générale)
            String encoded = URLEncoder.encode(terme.trim(), StandardCharsets.UTF_8);
            String url = "https://api.fda.gov/drug/label.json?search=" + encoded + "&limit=8";
            String json = appelHTTP(url);

            if (json != null && !json.contains("\"error\"")) {
                String j = json.replaceAll("\\s+", " ");
                java.util.Set<String> vus = new java.util.LinkedHashSet<>();

                // Extraire toutes les occurrences de brand_name et generic_name
                for (String key : new String[]{"brand_name", "generic_name"}) {
                    int pos = 0;
                    while (vus.size() < 8) {
                        // Chercher le prochain tableau [" pour cette clé
                        String p1 = "\"" + key + "\": [\"";
                        String p2 = "\"" + key + "\":[\"";
                        int idx = j.indexOf(p1, pos);
                        if (idx == -1) idx = j.indexOf(p2, pos);
                        if (idx == -1) break;

                        int startArr = j.indexOf("[\"", idx);
                        if (startArr == -1) break;
                        int startVal = startArr + 2;
                        int endVal   = j.indexOf("\"", startVal);
                        if (endVal <= startVal) { pos = idx + 1; continue; }

                        String nom = decoderUnicode(j.substring(startVal, endVal).trim());
                        if (!nom.isEmpty() && nom.toUpperCase().contains(termUpper)) {
                            vus.add(nom.toUpperCase());
                        }
                        pos = endVal + 1;
                    }
                }
                suggestions.addAll(vus);
            }
        } catch (Exception ignored) {}

        // ── 2. Compléter avec la liste locale si < 3 résultats ──
        if (suggestions.size() < 3) {
            for (String med : MEDICAMENTS_LOCAUX) {
                if (med.contains(termUpper) && !suggestions.contains(med)) {
                    suggestions.add(med);
                    if (suggestions.size() >= 8) break;
                }
            }
        }

        return suggestions;
    }

    // ─────────────────────────────────────────────
    //  OPENFDA — Informations médicament
    // ─────────────────────────────────────────────

    /**
     * Cherche un médicament sur OpenFDA et retourne ses infos principales.
     */
    public static MedicamentResult rechercherMedicament(String nomMedicament) {
        try {
            String encoded = URLEncoder.encode(nomMedicament, StandardCharsets.UTF_8);
            String url     = OPENFDA_URL + encoded + "&limit=1";
            String json    = appelHTTP(url);

            if (json == null || json.contains("\"error\"")) {
                return new MedicamentResult(nomMedicament, null, null, null, null, false);
            }

            // Normaliser les espaces pour un parsing fiable
            String j = json.replaceAll("\\s+", " ");

            // Extraire les champs — cherche dans openfda{} et racine
            String brandName   = extraireFlex(j, "brand_name");
            String genericName = extraireFlex(j, "generic_name");
            String indications = extraireFlex(j, "indications_and_usage");
            String warnings    = extraireFlex(j, "warnings");
            String purpose     = extraireFlex(j, "purpose");

            // Fallback nom : brand > generic > recherche
            String nomFinal = brandName != null ? brandName
                    : genericName != null ? genericName
                    : nomMedicament.toUpperCase();

            // Tronquer les textes longs
            indications = tronquer(indications, 400);
            warnings    = tronquer(warnings,    400);
            purpose     = tronquer(purpose,     200);

            // Construire indications complètes (purpose + indications)
            String indicationsFull = null;
            if (purpose != null && indications != null)
                indicationsFull = "🎯 " + purpose + "\n\n" + indications;
            else if (indications != null)
                indicationsFull = indications;
            else if (purpose != null)
                indicationsFull = purpose;

            // ── Traduction EN → FR via MyMemory API ──
            if (indicationsFull != null)
                indicationsFull = traduire(indicationsFull);
            if (warnings != null)
                warnings = traduire(warnings);

            return new MedicamentResult(nomFinal, indicationsFull, warnings, nomMedicament, true);

        } catch (Exception e) {
            return new MedicamentResult(nomMedicament, null, null, nomMedicament, false);
        }
    }

    // ─────────────────────────────────────────────
    //  UTILITAIRES
    // ─────────────────────────────────────────────

    private static String appelHTTP(String urlStr) throws Exception {
        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(5000);
        conn.setRequestProperty("Accept", "application/json");
        conn.setRequestProperty("User-Agent", "CliniqueMedicale/1.0");

        int code = conn.getResponseCode();
        if (code != 200) return null;

        BufferedReader br = new BufferedReader(
                new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        String ligne;
        while ((ligne = br.readLine()) != null) sb.append(ligne);
        br.close();
        return sb.toString();
    }

    private static String extraireValeur(String json, String debut, String fin) {
        int start = json.indexOf(debut);
        if (start == -1) return null;
        start += debut.length();
        int end = json.indexOf(fin, start);
        if (end == -1) return null;
        return json.substring(start, end);
    }

    /**
     * Extrait une valeur JSON en gérant les guillemets échappés (\").
     * Nécessaire pour les citations longues qui contiennent des apostrophes/guillemets.
     */
    private static String extraireValeurLong(String json, String cle) {
        int start = json.indexOf(cle);
        if (start == -1) return null;
        start += cle.length();
        StringBuilder sb = new StringBuilder();
        int i = start;
        while (i < json.length()) {
            char c = json.charAt(i);
            if (c == '\\' && i + 1 < json.length()) {
                char next = json.charAt(i + 1);
                if (next == '"') { sb.append('"'); i += 2; continue; }
                if (next == 'n') { sb.append('\n'); i += 2; continue; }
                if (next == 't') { sb.append('\t'); i += 2; continue; }
                if (next == '\\') { sb.append('\\'); i += 2; continue; }
            }
            if (c == '"') break; // fin de la valeur
            sb.append(c);
            i++;
        }
        return sb.toString();
    }

    /**
     * Parser flexible : gère "key":["val"] et "key": ["val"] (avec espaces).
     * Cherche la première occurrence de la clé dans le JSON normalisé.
     */
    private static String extraireFlex(String json, String key) {
        // Patterns possibles dans le JSON FDA (avec ou sans espaces)
        String[] patterns = {
                "\"" + key + "\": [\"",
                "\"" + key + "\":[\"",
                "\"" + key + "\" : [\"",
                "\"" + key + "\": [ \"",
        };
        for (String pattern : patterns) {
            int start = json.indexOf(pattern);
            if (start != -1) {
                start += pattern.length();
                // Trouver la fermeture du string JSON (prochain " non échappé)
                int end = start;
                while (end < json.length()) {
                    if (json.charAt(end) == '"' && json.charAt(end - 1) != '\\') break;
                    end++;
                }
                if (end > start) return json.substring(start, end).trim();
            }
        }
        return null;
    }

    private static String tronquer(String texte, int max) {
        if (texte == null) return null;
        // Nettoyer les séquences d'échappement et décoder unicode
        texte = decoderUnicode(texte);
        texte = texte.replace("\\n", " ").replace("\\t", " ").replaceAll(" +", " ").trim();
        if (texte.length() > max) return texte.substring(0, max) + "...";
        return texte;
    }

    /**
     * Decode les sequences unicode (backslash+uXXXX) en vrais caracteres.
     * Exemple : backslash+u00e9 devient e accent aigu
     */
    private static String decoderUnicode(String texte) {
        if (texte == null || !texte.contains("\\u")) return texte;
        StringBuilder sb = new StringBuilder();
        int i = 0;
        while (i < texte.length()) {
            if (i + 5 < texte.length()
                    && texte.charAt(i) == '\\'
                    && texte.charAt(i + 1) == 'u') {
                try {
                    int code = Integer.parseInt(texte.substring(i + 2, i + 6), 16);
                    sb.append((char) code);
                    i += 6;
                } catch (NumberFormatException e) {
                    sb.append(texte.charAt(i));
                    i++;
                }
            } else {
                sb.append(texte.charAt(i));
                i++;
            }
        }
        return sb.toString();
    }

    // ─────────────────────────────────────────────
    //  TRADUCTION — MyMemory API (EN → FR)
    // ─────────────────────────────────────────────

    /**
     * Traduit un texte anglais en français via MyMemory (gratuit, sans clé).
     * MyMemory supporte jusqu'à 500 caractères par requête — on découpe si nécessaire.
     * En cas d'échec réseau, retourne le texte original en anglais.
     */
    public static String traduire(String texteAnglais) {
        if (texteAnglais == null || texteAnglais.isBlank()) return texteAnglais;
        try {
            // MyMemory limite à ~500 chars par requête — on traduit par morceaux
            if (texteAnglais.length() <= 500) {
                return traduireSegment(texteAnglais);
            }
            // Découper en phrases pour rester sous 500 chars
            StringBuilder resultat = new StringBuilder();
            String[] phrases = texteAnglais.split("(?<=[.!?])\\s+");
            StringBuilder segment = new StringBuilder();

            for (String phrase : phrases) {
                if (segment.length() + phrase.length() > 480) {
                    // Traduire le segment courant
                    if (segment.length() > 0) {
                        resultat.append(traduireSegment(segment.toString().trim())).append(" ");
                        segment.setLength(0);
                    }
                }
                segment.append(phrase).append(" ");
            }
            // Dernier segment
            if (segment.length() > 0)
                resultat.append(traduireSegment(segment.toString().trim()));

            return resultat.toString().trim();

        } catch (Exception e) {
            return texteAnglais; // Fallback : texte original
        }
    }

    private static String traduireSegment(String texte) throws Exception {
        String encoded = URLEncoder.encode(texte, StandardCharsets.UTF_8);
        String urlStr  = MYMEMORY_URL + encoded;
        String json    = appelHTTP(urlStr);
        if (json == null) return texte;

        // Parser la réponse : {"responseData":{"translatedText":"..."},...}
        String traduit = extraireValeur(json, "\"translatedText\":\"", "\"");
        if (traduit == null || traduit.isBlank()) return texte;

        // Décoder unicode (\u00e9 → é) puis entités HTML
        traduit = decoderUnicode(traduit);
        traduit = decoderHTML(traduit);

        // Si MyMemory retourne une erreur intégrée dans le texte
        if (traduit.toUpperCase().startsWith("PLEASE SELECT")) return texte;

        return traduit;
    }

    private static String decoderHTML(String texte) {
        if (texte == null) return "";
        return texte
                .replace("&amp;",  "&")
                .replace("&quot;", "\"")
                .replace("&#039;", "'")
                .replace("&lt;",   "<")
                .replace("&gt;",   ">")
                .replace("\\n",    "\n");
    }

    // ─────────────────────────────────────────────
    //  DATA CLASSES
    // ─────────────────────────────────────────────

    public static class ZenQuoteResult {
        public final String  citation;
        public final String  auteur;
        public final boolean succes;

        public ZenQuoteResult(String citation, String auteur, boolean succes) {
            this.citation = citation;
            this.auteur   = auteur;
            this.succes   = succes;
        }
    }

    public static class MedicamentResult {
        public final String  nom;
        public final String  indications;
        public final String  avertissements;
        public final String  recherche;
        public final boolean succes;

        // Constructeur 6 params (appelé depuis le nouveau code)
        public MedicamentResult(String nom, String indications,
                                String avertissements, String recherche,
                                Object ignored, boolean succes) {
            this.nom            = nom;
            this.indications    = indications;
            this.avertissements = avertissements;
            this.recherche      = recherche;
            this.succes         = succes;
        }

        // Constructeur 5 params (rétrocompatibilité)
        public MedicamentResult(String nom, String indications,
                                String avertissements, String recherche, boolean succes) {
            this.nom            = nom;
            this.indications    = indications;
            this.avertissements = avertissements;
            this.recherche      = recherche;
            this.succes         = succes;
        }
    }
}