package ui;

import javafx.application.Platform;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.TextAlignment;
import javafx.stage.Popup;
import service.ApiService;

import java.util.List;

public class ApiView {

    private final VBox contentArea;
    private Thread threadSuggestions = null;
    private final Popup popup = new Popup();

    public ApiView(VBox contentArea) {
        this.contentArea = contentArea;
    }

    public void afficher() {
        Label titre = App.creerTitrePage("🌐 Services en ligne");
        Label sousTitre = new Label("Intégration d'APIs externes pour enrichir la prise en charge médicale");
        sousTitre.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 13px;");

        HBox sections = new HBox(20);
        sections.setAlignment(Pos.TOP_LEFT);
        sections.setFillHeight(false);

        VBox panelZen = creerPanelZenQuotes();
        VBox panelFDA = creerPanelOpenFDA();

        panelZen.setPrefWidth(400);
        panelZen.setMinWidth(350);
        panelFDA.setPrefWidth(500);
        panelFDA.setMinWidth(400);

        HBox.setHgrow(panelZen, Priority.ALWAYS);
        HBox.setHgrow(panelFDA, Priority.ALWAYS);
        sections.getChildren().addAll(panelZen, panelFDA);

        contentArea.getChildren().addAll(titre, sousTitre, sections);
    }

    // ─────────────────────────────────────────────
    //  PANEL ZENQUOTES
    // ─────────────────────────────────────────────
    private VBox creerPanelZenQuotes() {
        VBox panel = creerPanel();

        HBox header = creerHeader("🧠", "ZenQuotes — Bien-être mental", "#8e44ad");

        Label description = new Label(
                "Affiche une citation motivante pour encourager le patient après sa consultation.");
        description.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 12px;");
        description.setWrapText(true);

        Separator sep = new Separator();

        VBox zoneQuote = new VBox(14);
        zoneQuote.setAlignment(Pos.CENTER);
        zoneQuote.setPadding(new Insets(25, 20, 25, 20));
        zoneQuote.setMinHeight(160);
        // Pas de prefHeight fixe — s'adapte au contenu
        zoneQuote.setStyle("-fx-background-color: #f5f0fa; -fx-background-radius: 12;");

        Label iconeQuote = new Label("💬");
        iconeQuote.setStyle("-fx-font-size: 30px;");

        Label lblCitation = new Label("Cliquez sur le bouton ci-dessous\npour obtenir une citation...");
        lblCitation.setStyle("-fx-font-size: 14px; -fx-font-style: italic; -fx-text-fill: #6c3483; -fx-line-spacing: 4;");
        lblCitation.setTextAlignment(TextAlignment.CENTER);
        lblCitation.setWrapText(true);
        lblCitation.setAlignment(Pos.CENTER);
        lblCitation.setMaxWidth(Double.MAX_VALUE);
        VBox.setVgrow(lblCitation, Priority.ALWAYS);

        Label lblAuteur = new Label("");
        lblAuteur.setStyle("-fx-font-size: 13px; -fx-text-fill: #8e44ad; -fx-font-weight: bold;");
        lblAuteur.setAlignment(Pos.CENTER);

        Label lblStatut = new Label("");
        lblStatut.setStyle("-fx-font-size: 11px; -fx-text-fill: #aab7b8;");
        lblStatut.setAlignment(Pos.CENTER);

        zoneQuote.getChildren().addAll(iconeQuote, lblCitation, lblAuteur, lblStatut);

        Button btnCitation = App.creerBoutonPrimaire("✨  Nouvelle citation", "#8e44ad");
        btnCitation.setMaxWidth(Double.MAX_VALUE);
        btnCitation.setPrefHeight(40);

        btnCitation.setOnAction(e -> {
            btnCitation.setText("⏳  Chargement...");
            btnCitation.setDisable(true);
            lblCitation.setText("Connexion à ZenQuotes...");
            lblAuteur.setText(""); lblStatut.setText("");

            new Thread(() -> {
                ApiService.ZenQuoteResult result = ApiService.getCitationMotivante();
                Platform.runLater(() -> {
                    lblCitation.setText("«  " + result.citation + "  »");
                    lblAuteur.setText("— " + result.auteur);
                    lblStatut.setText(result.succes ? "✅ Source: zenquotes.io" : "⚠️ Mode hors ligne");
                    btnCitation.setText("✨  Nouvelle citation");
                    btnCitation.setDisable(false);
                });
            }).start();
        });

        Label conseil = new Label("💡 Affiché automatiquement après chaque consultation.");
        conseil.setStyle("-fx-text-fill: #aab7b8; -fx-font-size: 11px;");
        conseil.setWrapText(true);

        panel.getChildren().addAll(header, description, sep, zoneQuote, btnCitation, conseil);
        return panel;
    }

    // ─────────────────────────────────────────────
    //  PANEL OPENFDA avec Popup autocomplete
    // ─────────────────────────────────────────────
    private VBox creerPanelOpenFDA() {
        VBox panel = creerPanel();

        HBox header = creerHeader("💊", "OpenFDA — Médicaments", "#e67e22");

        Label description = new Label(
                "Recherchez un médicament — des suggestions apparaissent dès 2 lettres tapées.");
        description.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 12px;");
        description.setWrapText(true);

        Separator sep = new Separator();

        // ── Barre de recherche ──
        HBox searchBar = new HBox(10);
        searchBar.setAlignment(Pos.CENTER_LEFT);

        TextField champRecherche = new TextField();
        champRecherche.setPromptText("Tapez pour voir les suggestions (ex: peni, aspi...)");
        champRecherche.setPrefHeight(40);
        champRecherche.setStyle(
                "-fx-font-size: 13px;" +
                        "-fx-background-radius: 8;" +
                        "-fx-border-color: #e0e0e0;" +
                        "-fx-border-radius: 8;" +
                        "-fx-padding: 0 10;"
        );
        HBox.setHgrow(champRecherche, Priority.ALWAYS);

        Button btnRechercher = App.creerBoutonPrimaire("🔍  Rechercher", "#e67e22");
        btnRechercher.setPrefHeight(40);
        searchBar.getChildren().addAll(champRecherche, btnRechercher);

        // ── Contenu popup ──
        VBox popupContent = new VBox(0);
        popupContent.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #e0e0e0;" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 0 0 10 10;" +
                        "-fx-background-radius: 0 0 10 10;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 12, 0, 0, 6);"
        );
        popup.getContent().add(popupContent);
        popup.setAutoHide(true);
        popup.setAutoFix(false);

        // ── Zone résultats ──
        VBox zoneResultat = new VBox(12);
        zoneResultat.setPadding(new Insets(15));
        zoneResultat.setStyle("-fx-background-color: #fef9f0; -fx-background-radius: 10;");

        Label lblPlaceholder = new Label("💡  Tapez au moins 2 lettres — les suggestions apparaissent automatiquement.");
        lblPlaceholder.setStyle("-fx-text-fill: #aab7b8; -fx-font-size: 12px;");
        lblPlaceholder.setWrapText(true);
        zoneResultat.getChildren().add(lblPlaceholder);

        ScrollPane scroll = new ScrollPane(zoneResultat);
        scroll.setFitToWidth(true);
        scroll.setPrefHeight(270);
        scroll.setMinHeight(180);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        Label lblStatutFDA = new Label("");
        lblStatutFDA.setStyle("-fx-font-size: 11px;");

        // ── Action : recherche complète ──
        Runnable lancerRecherche = () -> {
            String terme = champRecherche.getText().trim();
            if (terme.isEmpty()) return;

            popup.hide();

            btnRechercher.setText("⏳");
            btnRechercher.setDisable(true);
            champRecherche.setDisable(true);
            zoneResultat.getChildren().clear();

            Label chargement = new Label("🔄  Recherche + traduction en cours ...");
            chargement.setStyle("-fx-text-fill: #e67e22; -fx-font-size: 13px;");
            zoneResultat.getChildren().add(chargement);

            new Thread(() -> {
                ApiService.MedicamentResult result = ApiService.rechercherMedicament(terme);
                Platform.runLater(() -> {
                    zoneResultat.getChildren().clear();
                    btnRechercher.setText("🔍  Rechercher");
                    btnRechercher.setDisable(false);
                    champRecherche.setDisable(false);

                    if (!result.succes) {
                        Label erreur = new Label(
                                "❌  Médicament introuvable : « " + terme + " »\n\n" +
                                        "Exemples valides :\n" +
                                        "aspirin · ibuprofen · amoxicillin\n" +
                                        "metformin · penicillin · omeprazole");
                        erreur.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 12px;");
                        erreur.setWrapText(true);
                        zoneResultat.getChildren().add(erreur);
                        lblStatutFDA.setStyle("-fx-font-size: 11px; -fx-text-fill: #e74c3c;");
                        lblStatutFDA.setText("⚠️  Aucun résultat");
                        return;
                    }

                    Label nomMed = new Label("💊  " + result.nom.toUpperCase());
                    nomMed.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #e67e22;");
                    zoneResultat.getChildren().addAll(nomMed, new Separator());

                    String indic = (result.indications != null && !result.indications.isBlank())
                            ? result.indications : "Données non disponibles.";
                    zoneResultat.getChildren().add(
                            creerSectionFDA("✅  Indications & Usage", indic, "#27ae60"));

                    String warn = (result.avertissements != null && !result.avertissements.isBlank())
                            ? result.avertissements : "Aucun avertissement spécifique disponible.";
                    zoneResultat.getChildren().add(
                            creerSectionFDA("⚠️  Avertissements", warn, "#e74c3c"));

                    lblStatutFDA.setStyle("-fx-font-size: 11px; -fx-text-fill: #27ae60;");
                    lblStatutFDA.setText("✅  Source: api.fda.gov — U.S. Food & Drug Administration");
                });
            }).start();
        };

        // ── Autocomplete : écouter la frappe avec debounce ──
        champRecherche.textProperty().addListener((obs, oldVal, newVal) -> {
            String terme = newVal.trim();

            if (threadSuggestions != null && threadSuggestions.isAlive())
                threadSuggestions.interrupt();

            if (terme.length() < 2) {
                popup.hide();
                return;
            }

            threadSuggestions = new Thread(() -> {
                try { Thread.sleep(350); } catch (InterruptedException e) { return; }

                List<String> suggestions = ApiService.chercherSuggestions(terme);

                Platform.runLater(() -> {
                    popupContent.getChildren().clear();

                    if (suggestions.isEmpty()) {
                        popup.hide();
                        return;
                    }

                    // En-tête
                    HBox entete = new HBox();
                    entete.setPadding(new Insets(8, 14, 6, 14));
                    entete.setStyle("-fx-background-color: #fff8f0;");
                    Label lblNb = new Label("💊  " + suggestions.size() + " suggestion(s) pour « " + terme + " »");
                    lblNb.setStyle("-fx-font-size: 11px; -fx-text-fill: #e67e22; -fx-font-weight: bold;");
                    entete.getChildren().add(lblNb);
                    popupContent.getChildren().add(entete);
                    popupContent.getChildren().add(new Separator());

                    // Une ligne par suggestion
                    for (String s : suggestions) {
                        Button btn = new Button("💊   " + s);
                        btn.setMaxWidth(Double.MAX_VALUE);
                        btn.setAlignment(Pos.CENTER_LEFT);
                        btn.setPrefHeight(38);
                        btn.setStyle(
                                "-fx-background-color: white;" +
                                        "-fx-text-fill: #2c3e50;" +
                                        "-fx-font-size: 13px;" +
                                        "-fx-padding: 0 16;" +
                                        "-fx-cursor: hand;" +
                                        "-fx-border-width: 0;" +
                                        "-fx-background-radius: 0;"
                        );
                        btn.setOnMouseEntered(e -> btn.setStyle(
                                "-fx-background-color: #fff3e0;" +
                                        "-fx-text-fill: #e67e22;" +
                                        "-fx-font-size: 13px;" +
                                        "-fx-font-weight: bold;" +
                                        "-fx-padding: 0 16;" +
                                        "-fx-cursor: hand;" +
                                        "-fx-background-radius: 0;"
                        ));
                        btn.setOnMouseExited(e -> btn.setStyle(
                                "-fx-background-color: white;" +
                                        "-fx-text-fill: #2c3e50;" +
                                        "-fx-font-size: 13px;" +
                                        "-fx-padding: 0 16;" +
                                        "-fx-cursor: hand;" +
                                        "-fx-background-radius: 0;"
                        ));
                        btn.setOnAction(e -> {
                            champRecherche.setText(s);
                            popup.hide();
                            lancerRecherche.run();
                        });
                        popupContent.getChildren().add(btn);
                    }

                    // Positionner le popup sous le champ de recherche
                    if (champRecherche.getScene() != null) {
                        Bounds bounds = champRecherche.localToScreen(champRecherche.getBoundsInLocal());
                        if (bounds != null) {
                            popupContent.setPrefWidth(bounds.getWidth());
                            popup.show(champRecherche,
                                    bounds.getMinX(),
                                    bounds.getMaxY());   // juste sous le TextField
                        }
                    }
                });
            });
            threadSuggestions.setDaemon(true);
            threadSuggestions.start();
        });

        btnRechercher.setOnAction(e -> lancerRecherche.run());
        champRecherche.setOnAction(e -> lancerRecherche.run());

        Label conseil = new Label("💡 Noms en anglais (base FDA américaine) · cliquez une suggestion pour la sélectionner.");
        conseil.setStyle("-fx-text-fill: #aab7b8; -fx-font-size: 11px;");
        conseil.setWrapText(true);

        panel.getChildren().addAll(header, description, sep, searchBar, scroll, lblStatutFDA, conseil);
        return panel;
    }

    // ─────────────────────────────────────────────
    //  COMPOSANTS UTILITAIRES
    // ─────────────────────────────────────────────

    private VBox creerPanel() {
        VBox panel = new VBox(14);
        panel.setPadding(new Insets(22));
        panel.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 14;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 10, 0, 0, 2);"
        );
        return panel;
    }

    private HBox creerHeader(String icon, String titreTexte, String couleur) {
        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);
        Label icone = new Label(icon);
        icone.setStyle("-fx-font-size: 26px;");
        VBox textes = new VBox(3);
        Label lblTitre = new Label(titreTexte);
        lblTitre.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + couleur + ";");
        Label badge = new Label("API Gratuite  •  Sans inscription");
        badge.setStyle(
                "-fx-background-color: " + couleur + "18;" +
                        "-fx-text-fill: " + couleur + ";" +
                        "-fx-padding: 2 10; -fx-background-radius: 20;" +
                        "-fx-font-size: 10px; -fx-font-weight: bold;"
        );
        textes.getChildren().addAll(lblTitre, badge);
        header.getChildren().addAll(icone, textes);
        return header;
    }

    private VBox creerSectionFDA(String titre, String contenu, String couleur) {
        VBox section = new VBox(7);
        section.setPadding(new Insets(12));
        section.setStyle(
                "-fx-background-color: " + couleur + "12;" +
                        "-fx-background-radius: 8;" +
                        "-fx-border-color: " + couleur + "55;" +
                        "-fx-border-radius: 8; -fx-border-width: 1;"
        );
        Label lbl = new Label(titre);
        lbl.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: " + couleur + ";");
        Label txt = new Label(contenu);
        txt.setStyle("-fx-font-size: 12px; -fx-text-fill: #2c3e50; -fx-line-spacing: 2;");
        txt.setWrapText(true);
        txt.setMaxWidth(Double.MAX_VALUE);
        section.getChildren().addAll(lbl, txt);
        return section;
    }
}