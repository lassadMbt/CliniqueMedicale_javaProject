package ui;

import exceptions.RendezVousException;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import model.*;
import service.Clinique;

public class ConsultationsView {

    private final Clinique clinique;
    private final VBox contentArea;
    private VBox listeBox;

    public ConsultationsView(Clinique clinique, VBox contentArea) {
        this.clinique    = clinique;
        this.contentArea = contentArea;
    }

    public void afficher() {
        Label titre = App.creerTitrePage("💊 Consultations");

        Label sousTitre = new Label("Rendez-vous confirmés — prêts pour consultation");
        sousTitre.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 13px;");

        listeBox = new VBox(10);
        rafraichir();

        contentArea.getChildren().addAll(titre, sousTitre, listeBox);
    }

    private void rafraichir() {
        listeBox.getChildren().clear();

        long confirmes = clinique.getRendezVous().values().stream()
                .filter(r -> r.getStatut() == RendezVous.StatutRDV.CONFIRME).count();

        if (confirmes == 0) {
            Label vide = new Label("✅ Aucune consultation en attente.");
            vide.setStyle("-fx-text-fill: #27ae60; -fx-font-size: 14px;");
            listeBox.getChildren().add(vide);
        }

        for (RendezVous rdv : clinique.getRendezVous().values()) {
            if (rdv.getStatut() != RendezVous.StatutRDV.CONFIRME) continue;

            VBox carte = new VBox(10);
            carte.setPadding(new Insets(16));
            carte.setStyle(
                    "-fx-background-color: white;" +
                            "-fx-background-radius: 12;" +
                            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.07), 8, 0, 0, 2);"
            );

            // Infos patient + médecin
            HBox infos = new HBox(30);
            infos.setAlignment(Pos.CENTER_LEFT);

            VBox colPatient = creerColInfo("👤 Patient",
                    rdv.getPatient().getPrenom() + " " + rdv.getPatient().getNom(),
                    "Âge: " + rdv.getPatient().getAge() + " | " + rdv.getPatient().getGroupeSanguin());

            VBox colMedecin = creerColInfo("🩺 Médecin",
                    "Dr. " + rdv.getMedecin().getPrenom() + " " + rdv.getMedecin().getNom(),
                    rdv.getMedecin().getSpecialite());

            VBox colRDV = creerColInfo("📅 Rendez-vous",
                    rdv.getDate() + " à " + rdv.getHeure(),
                    "Motif: " + rdv.getMotif());

            infos.getChildren().addAll(colPatient, new Separator(javafx.geometry.Orientation.VERTICAL),
                    colMedecin, new Separator(javafx.geometry.Orientation.VERTICAL), colRDV);

            // Champ ordonnance
            Label lblOrdo = new Label("📋 Médicaments à prescrire :");
            lblOrdo.setStyle("-fx-font-weight: bold; -fx-font-size: 12px;");
            TextField champMedicaments = new TextField();
            champMedicaments.setPromptText("Ex: Paracétamol 500mg, Amoxicilline 1g ...");
            champMedicaments.setPrefWidth(400);

            // Boutons
            HBox boutons = new HBox(10);
            boutons.setAlignment(Pos.CENTER_RIGHT);

            Button btnConsulter = App.creerBoutonPrimaire("✅ Effectuer la consultation", App.VERT);
            Button btnOrdonnance = App.creerBoutonPrimaire("📋 Générer ordonnance", App.BLEU_CLAIR);

            btnConsulter.setOnAction(e -> {
                try {
                    clinique.effectuerConsultation(rdv.getId());
                    rafraichir();
                    // Citation ZenQuotes dans un thread séparé
                    btnConsulter.setText("⏳ Chargement citation...");
                    btnConsulter.setDisable(true);
                    new Thread(() -> {
                        service.ApiService.ZenQuoteResult quote =
                                service.ApiService.getCitationMotivante();
                        javafx.application.Platform.runLater(() -> {
                            Alert alert = new Alert(Alert.AlertType.INFORMATION);
                            alert.setTitle("✅ Consultation effectuée");
                            alert.setHeaderText("Consultation terminée pour " +
                                    rdv.getPatient().getPrenom() + " " + rdv.getPatient().getNom());
                            alert.setContentText(
                                    "💰 Tarif : " + rdv.getMedecin().getTarifConsultation() + " DT\n\n" +
                                            "─────────────────────────────────\n" +
                                            "🧠 Message du jour pour le patient :\n\n" +
                                            "« " + quote.citation + " »\n" +
                                            "  — " + quote.auteur + "\n\n" +
                                            (quote.succes ? "✅ Source : zenquotes.io" : "⚠️ Mode hors ligne")
                            );
                            alert.showAndWait();
                        });
                    }).start();
                } catch (RendezVousException ex) {
                    App.afficherAlerte("Erreur", ex.getMessage(), Alert.AlertType.ERROR);
                }
            });

            btnOrdonnance.setOnAction(e -> {
                String meds = champMedicaments.getText().trim();
                if (meds.isEmpty()) {
                    App.afficherAlerte("Champ vide", "Entrez les médicaments à prescrire.", Alert.AlertType.WARNING);
                    return;
                }
                String ordonnance = rdv.getMedecin().etablirOrdonnance(rdv.getPatient(), meds);
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Ordonnance");
                alert.setHeaderText("Ordonnance générée");
                TextArea ta = new TextArea(ordonnance);
                ta.setEditable(false);
                ta.setPrefRowCount(5);
                alert.getDialogPane().setContent(ta);
                alert.showAndWait();
            });

            boutons.getChildren().addAll(champMedicaments, btnOrdonnance, btnConsulter);

            carte.getChildren().addAll(infos, new Separator(), lblOrdo, boutons);
            listeBox.getChildren().add(carte);
        }
    }

    private VBox creerColInfo(String label, String valeur, String detail) {
        VBox col = new VBox(3);
        col.setMinWidth(180);
        Label lbl = new Label(label);
        lbl.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 11px;");
        Label val = new Label(valeur);
        val.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
        Label det = new Label(detail);
        det.setStyle("-fx-text-fill: #95a5a6; -fx-font-size: 11px;");
        col.getChildren().addAll(lbl, val, det);
        return col;
    }
}