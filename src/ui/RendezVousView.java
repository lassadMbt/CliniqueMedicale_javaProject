package ui;

import exceptions.RendezVousException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import model.*;
import service.Clinique;

public class RendezVousView {

    private final Clinique clinique;
    private final VBox contentArea;
    private VBox listeBox;

    public RendezVousView(Clinique clinique, VBox contentArea) {
        this.clinique    = clinique;
        this.contentArea = contentArea;
    }

    public void afficher() {
        HBox topBar = new HBox(15);
        topBar.setAlignment(Pos.CENTER_LEFT);
        Label titre = App.creerTitrePage("📅 Gestion des rendez-vous");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button btnAjouter = App.creerBoutonPrimaire("➕  Nouveau RDV", App.VERT);
        btnAjouter.setOnAction(e -> ouvrirFormulaireAjout());
        topBar.getChildren().addAll(titre, spacer, btnAjouter);

        listeBox = new VBox(8);
        rafraichir();

        contentArea.getChildren().addAll(topBar, listeBox);
    }

    private void rafraichir() {
        listeBox.getChildren().clear();
        if (clinique.getRendezVous().isEmpty()) {
            Label vide = new Label("Aucun rendez-vous enregistré.");
            vide.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 14px;");
            listeBox.getChildren().add(vide);
            return;
        }
        for (RendezVous rdv : clinique.getRendezVous().values()) {
            HBox ligne = App.creerCarteRDV(rdv);

            // Bouton annuler si pas encore annulé/terminé
            if (rdv.getStatut() == RendezVous.StatutRDV.CONFIRME) {
                Button btnAnnuler = App.creerBoutonPrimaire("🚫 Annuler", App.ROUGE);
                btnAnnuler.setStyle(btnAnnuler.getStyle() + "-fx-font-size: 11px; -fx-padding: 5 12;");
                btnAnnuler.setOnAction(e -> {
                    try {
                        clinique.annulerRendezVous(rdv.getId());
                        rafraichir();
                    } catch (RendezVousException ex) {
                        App.afficherAlerte("Erreur", ex.getMessage(), Alert.AlertType.ERROR);
                    }
                });
                ligne.getChildren().add(btnAnnuler);
            }

            listeBox.getChildren().add(ligne);
        }
    }

    private void ouvrirFormulaireAjout() {
        if (clinique.getPatients().isEmpty() || clinique.getMedecins().isEmpty()) {
            App.afficherAlerte("Impossible", "Ajoutez d'abord des patients et des médecins.", Alert.AlertType.WARNING);
            return;
        }

        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Nouveau rendez-vous");
        dialog.setHeaderText("Planifier un rendez-vous");

        ButtonType btnSave = new ButtonType("Confirmer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnSave, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(10);
        grid.setPadding(new Insets(20));

        // Patient
        ObservableList<Patient> listePatients = FXCollections.observableArrayList(clinique.getPatients().values());
        ComboBox<Patient> cbPatient = new ComboBox<>(listePatients);
        cbPatient.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(Patient p, boolean empty) {
                super.updateItem(p, empty); setText(empty || p == null ? "" : p.getPrenom() + " " + p.getNom());
            }
        });
        cbPatient.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(Patient p, boolean empty) {
                super.updateItem(p, empty); setText(empty || p == null ? "" : p.getPrenom() + " " + p.getNom());
            }
        });
        cbPatient.setPrefWidth(220);

        // Médecin
        ObservableList<Medecin> listeMedecins = FXCollections.observableArrayList(clinique.getMedecins().values());
        ComboBox<Medecin> cbMedecin = new ComboBox<>(listeMedecins);
        cbMedecin.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(Medecin m, boolean empty) {
                super.updateItem(m, empty); setText(empty || m == null ? "" : "Dr. " + m.getNom() + " (" + m.getSpecialite() + ")");
            }
        });
        cbMedecin.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(Medecin m, boolean empty) {
                super.updateItem(m, empty); setText(empty || m == null ? "" : "Dr. " + m.getNom() + " (" + m.getSpecialite() + ")");
            }
        });
        cbMedecin.setPrefWidth(220);

        TextField fDate  = new TextField("15/06/2025");
        TextField fHeure = new TextField("09:00");
        TextField fMotif = new TextField();

        grid.add(new Label("Patient :"),  0, 0); grid.add(cbPatient, 1, 0);
        grid.add(new Label("Médecin :"),  0, 1); grid.add(cbMedecin, 1, 1);
        grid.add(new Label("Date (JJ/MM/AAAA) :"), 0, 2); grid.add(fDate, 1, 2);
        grid.add(new Label("Heure (HH:MM) :"),     0, 3); grid.add(fHeure, 1, 3);
        grid.add(new Label("Motif :"),    0, 4); grid.add(fMotif, 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == btnSave) {
                if (cbPatient.getValue() == null || cbMedecin.getValue() == null) {
                    App.afficherAlerte("Erreur", "Sélectionnez un patient et un médecin.", Alert.AlertType.ERROR);
                    return null;
                }
                try {
                    clinique.prendreRendezVous(
                            cbPatient.getValue().getId(),
                            cbMedecin.getValue().getId(),
                            fDate.getText().trim(),
                            fHeure.getText().trim(),
                            fMotif.getText().trim()
                    );
                    rafraichir();
                } catch (RendezVousException ex) {
                    App.afficherAlerte("Conflit horaire !", ex.getMessage(), Alert.AlertType.ERROR);
                }
            }
            return null;
        });

        dialog.showAndWait();
    }
}