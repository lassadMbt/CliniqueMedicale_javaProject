package ui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import javafx.stage.Stage;
import model.*;
import service.Clinique;
import service.FichierService;

public class App extends Application {

    private Clinique clinique = new Clinique("Clinique El Amal");
    private BorderPane root;
    private VBox contentArea;

    // Couleurs du thème médical
    static final String BLEU_FONCE  = "#1a3c5e";
    static final String BLEU_CLAIR  = "#2980b9";
    static final String VERT        = "#27ae60";
    static final String ROUGE       = "#e74c3c";
    static final String GRIS_FOND   = "#f0f4f8";
    static final String BLANC       = "#ffffff";
    static final String TEXTE_GRIS  = "#7f8c8d";

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("🏥 Clinique El Amal — Système de gestion");
        primaryStage.setMinWidth(1100);
        primaryStage.setMinHeight(700);

        root = new BorderPane();
        root.setStyle("-fx-background-color: " + GRIS_FOND + ";");

        // En-tête
        root.setTop(creerEntete());

        // Menu latéral
        root.setLeft(creerMenuLateral(primaryStage));

        // Zone de contenu principale
        contentArea = new VBox();
        contentArea.setPadding(new Insets(25));
        contentArea.setSpacing(15);
        ScrollPane scrollPane = new ScrollPane(contentArea);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        root.setCenter(scrollPane);

        // Afficher le tableau de bord par défaut
        afficherDashboard();

        Scene scene = new Scene(root, 1150, 720);
        primaryStage.setScene(scene);
        primaryStage.setOnCloseRequest(e -> {
            service.DatabaseManager.getInstance().fermer();
        });
        primaryStage.show();
    }

    // ─────────────────────────────────────────────
    //  EN-TÊTE
    // ─────────────────────────────────────────────
    private HBox creerEntete() {
        HBox header = new HBox();
        header.setStyle("-fx-background-color: " + BLEU_FONCE + ";");
        header.setPadding(new Insets(15, 25, 15, 25));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setSpacing(15);

        Label logo = new Label("🏥");
        logo.setStyle("-fx-font-size: 28px;");

        VBox titreBox = new VBox(2);
        Label titre = new Label("Clinique El Amal");
        titre.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: white;");
        Label sousTitre = new Label("Système de Gestion Médicale");
        sousTitre.setStyle("-fx-font-size: 12px; -fx-text-fill: #aec6e8;");
        titreBox.getChildren().addAll(titre, sousTitre);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label date = new Label("📅 " + java.time.LocalDate.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        date.setStyle("-fx-text-fill: #aec6e8; -fx-font-size: 13px;");

        header.getChildren().addAll(logo, titreBox, spacer, date);
        return header;
    }

    // ─────────────────────────────────────────────
    //  MENU LATÉRAL
    // ─────────────────────────────────────────────
    private VBox creerMenuLateral(Stage stage) {
        VBox menu = new VBox(5);
        menu.setPrefWidth(200);
        menu.setPadding(new Insets(20, 10, 20, 10));
        menu.setStyle("-fx-background-color: " + BLEU_FONCE + ";");

        String[][] items = {
                {"🏠", "Tableau de bord"},
                {"👥", "Patients"},
                {"🩺", "Médecins"},
                {"📅", "Rendez-vous"},
                {"💊", "Consultations"},
                {"📊", "Statistiques"},
                {"🌐", "Services en ligne"},
                {"📤", "Exporter CSV"},
        };

        for (String[] item : items) {
            Button btn = creerBoutonMenu(item[0], item[1]);
            btn.setOnAction(e -> naviguer(item[1], stage));
            menu.getChildren().add(btn);
        }

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        menu.getChildren().add(spacer);

        Label version = new Label("v1.0 — JavaFX");
        version.setStyle("-fx-text-fill: #4a6fa5; -fx-font-size: 11px;");
        version.setPadding(new Insets(10));
        menu.getChildren().add(version);

        return menu;
    }

    private Button creerBoutonMenu(String icon, String texte) {
        Button btn = new Button(icon + "  " + texte);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: #aec6e8;" +
                        "-fx-font-size: 13px;" +
                        "-fx-padding: 10 15;" +
                        "-fx-cursor: hand;" +
                        "-fx-border-radius: 8;" +
                        "-fx-background-radius: 8;"
        );
        btn.setOnMouseEntered(e -> btn.setStyle(
                "-fx-background-color: #2c5282;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 13px;" +
                        "-fx-padding: 10 15;" +
                        "-fx-cursor: hand;" +
                        "-fx-background-radius: 8;"
        ));
        btn.setOnMouseExited(e -> btn.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: #aec6e8;" +
                        "-fx-font-size: 13px;" +
                        "-fx-padding: 10 15;" +
                        "-fx-cursor: hand;" +
                        "-fx-background-radius: 8;"
        ));
        return btn;
    }

    // ─────────────────────────────────────────────
    //  NAVIGATION
    // ─────────────────────────────────────────────
    private void naviguer(String section, Stage stage) {
        contentArea.getChildren().clear();
        switch (section) {
            case "Tableau de bord" -> afficherDashboard();
            case "Patients"        -> new PatientsView(clinique, contentArea).afficher();
            case "Médecins"        -> new MedecinsView(clinique, contentArea).afficher();
            case "Rendez-vous"     -> new RendezVousView(clinique, contentArea).afficher();
            case "Consultations"   -> new ConsultationsView(clinique, contentArea).afficher();
            case "Statistiques"    -> new StatistiquesView(clinique, contentArea).afficher();
            case "Services en ligne" -> new ApiView(contentArea).afficher();
            case "Exporter CSV"  -> {
                FichierService.sauvegarderTout(clinique);
                afficherAlerte("✅ Export terminé !", "Fichiers CSV exportés dans le dossier data/.", Alert.AlertType.INFORMATION);
                afficherDashboard();
            }
        }
    }

    // ─────────────────────────────────────────────
    //  TABLEAU DE BORD
    // ─────────────────────────────────────────────
    private void afficherDashboard() {
        contentArea.getChildren().clear();

        Label titre = new Label("Tableau de bord");
        titre.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: " + BLEU_FONCE + ";");

        // Cartes statistiques
        HBox cartes = new HBox(15);
        cartes.setAlignment(Pos.CENTER_LEFT);

        long rdvTermines  = clinique.getRendezVous().values().stream()
                .filter(r -> r.getStatut() == RendezVous.StatutRDV.TERMINE).count();
        long rdvAnnules   = clinique.getRendezVous().values().stream()
                .filter(r -> r.getStatut() == RendezVous.StatutRDV.ANNULE).count();
        long rdvConfirmes = clinique.getRendezVous().values().stream()
                .filter(r -> r.getStatut() == RendezVous.StatutRDV.CONFIRME).count();

        cartes.getChildren().addAll(
                creerCarte("👥", "Patients",    String.valueOf(clinique.getPatients().size()),  BLEU_CLAIR),
                creerCarte("🩺", "Médecins",    String.valueOf(clinique.getMedecins().size()),  VERT),
                creerCarte("📅", "RDV Confirmés", String.valueOf(rdvConfirmes), "#e67e22"),
                creerCarte("✅", "Consultations", String.valueOf(rdvTermines),  "#8e44ad"),
                creerCarte("🚫", "RDV Annulés",  String.valueOf(rdvAnnules),   ROUGE)
        );

        // Derniers RDV
        Label titreRDV = new Label("📋 Derniers rendez-vous");
        titreRDV.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + BLEU_FONCE + ";");

        VBox listeRDV = new VBox(8);
        clinique.getRendezVous().values().stream()
                .limit(5)
                .forEach(rdv -> listeRDV.getChildren().add(creerCarteRDV(rdv)));

        if (clinique.getRendezVous().isEmpty()) {
            Label vide = new Label("Aucun rendez-vous enregistré.");
            vide.setStyle("-fx-text-fill: " + TEXTE_GRIS + ";");
            listeRDV.getChildren().add(vide);
        }

        contentArea.getChildren().addAll(titre, cartes, titreRDV, listeRDV);
    }

    // ─────────────────────────────────────────────
    //  COMPOSANTS PARTAGÉS
    // ─────────────────────────────────────────────
    static VBox creerCarte(String icon, String label, String valeur, String couleur) {
        VBox carte = new VBox(5);
        carte.setPadding(new Insets(18, 25, 18, 25));
        carte.setAlignment(Pos.CENTER);
        carte.setPrefWidth(160);
        carte.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 12;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 2);"
        );

        Label icone = new Label(icon);
        icone.setStyle("-fx-font-size: 26px;");

        Label val = new Label(valeur);
        val.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: " + couleur + ";");

        Label lbl = new Label(label);
        lbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #7f8c8d;");

        carte.getChildren().addAll(icone, val, lbl);
        return carte;
    }

    static HBox creerCarteRDV(RendezVous rdv) {
        HBox ligne = new HBox(15);
        ligne.setPadding(new Insets(12, 18, 12, 18));
        ligne.setAlignment(Pos.CENTER_LEFT);
        ligne.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 10;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 6, 0, 0, 1);"
        );

        String couleurStatut = switch (rdv.getStatut()) {
            case CONFIRME  -> "#e67e22";
            case TERMINE   -> "#27ae60";
            case ANNULE    -> "#e74c3c";
            default        -> "#95a5a6";
        };

        VBox pastille = new VBox();
        pastille.setPrefWidth(4);
        pastille.setMinHeight(40);
        pastille.setStyle("-fx-background-color: " + couleurStatut + "; -fx-background-radius: 4;");

        VBox info = new VBox(3);
        Label nomPatient = new Label("👤 " + rdv.getPatient().getPrenom() + " " + rdv.getPatient().getNom());
        nomPatient.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");
        Label details = new Label("🩺 Dr. " + rdv.getMedecin().getNom() +
                "  •  📅 " + rdv.getDate() + " à " + rdv.getHeure() +
                "  •  " + rdv.getMotif());
        details.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 11px;");
        info.getChildren().addAll(nomPatient, details);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label statut = new Label(rdv.getStatut().toString());
        statut.setStyle(
                "-fx-background-color: " + couleurStatut + "22;" +
                        "-fx-text-fill: " + couleurStatut + ";" +
                        "-fx-padding: 4 10;" +
                        "-fx-background-radius: 20;" +
                        "-fx-font-size: 11px; -fx-font-weight: bold;"
        );

        ligne.getChildren().addAll(pastille, info, spacer, statut);
        return ligne;
    }

    static Button creerBoutonPrimaire(String texte, String couleur) {
        Button btn = new Button(texte);
        btn.setStyle(
                "-fx-background-color: " + couleur + ";" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 13px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-padding: 10 20;" +
                        "-fx-background-radius: 8;" +
                        "-fx-cursor: hand;"
        );
        return btn;
    }

    static Label creerTitrePage(String texte) {
        Label l = new Label(texte);
        l.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #1a3c5e;");
        return l;
    }

    static void afficherAlerte(String titre, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}