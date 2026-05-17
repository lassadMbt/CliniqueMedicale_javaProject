package ui;

import exceptions.RendezVousException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import model.Patient;
import service.Clinique;

public class PatientsView {

    private final Clinique clinique;
    private final VBox contentArea;
    private TableView<Patient> table;
    private ObservableList<Patient> data;

    public PatientsView(Clinique clinique, VBox contentArea) {
        this.clinique    = clinique;
        this.contentArea = contentArea;
    }

    public void afficher() {
        // Titre + bouton
        HBox topBar = new HBox(15);
        topBar.setAlignment(Pos.CENTER_LEFT);
        Label titre = App.creerTitrePage("👥 Gestion des patients");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button btnAjouter = App.creerBoutonPrimaire("➕  Nouveau patient", App.VERT);
        btnAjouter.setOnAction(e -> ouvrirFormulaireAjout());
        topBar.getChildren().addAll(titre, spacer, btnAjouter);

        // Tableau
        table = new TableView<>();
        table.setStyle("-fx-background-color: white; -fx-background-radius: 12;");
        table.setPrefHeight(420);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Patient, String> colId     = new TableColumn<>("ID");
        TableColumn<Patient, String> colNom    = new TableColumn<>("Nom");
        TableColumn<Patient, String> colPrenom = new TableColumn<>("Prénom");
        TableColumn<Patient, Integer> colAge   = new TableColumn<>("Âge");
        TableColumn<Patient, String> colSang   = new TableColumn<>("Groupe sanguin");
        TableColumn<Patient, String> colMalade = new TableColumn<>("Maladie chronique");
        TableColumn<Patient, String> colTel    = new TableColumn<>("Téléphone");

        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colAge.setCellValueFactory(new PropertyValueFactory<>("age"));
        colSang.setCellValueFactory(new PropertyValueFactory<>("groupeSanguin"));
        colMalade.setCellValueFactory(new PropertyValueFactory<>("maladieChronique"));
        colTel.setCellValueFactory(new PropertyValueFactory<>("telephone"));

        // Colonne Actions
        TableColumn<Patient, Void> colActions = new TableColumn<>("Actions");
        colActions.setCellFactory(col -> new TableCell<>() {
            private final Button btnVoir = App.creerBoutonPrimaire("📋 Historique", App.BLEU_CLAIR);
            private final Button btnSupp = App.creerBoutonPrimaire("🗑", App.ROUGE);
            private final HBox box = new HBox(5, btnVoir, btnSupp);
            {
                box.setAlignment(Pos.CENTER);
                btnVoir.setStyle(btnVoir.getStyle() + "-fx-font-size: 11px; -fx-padding: 5 10;");
                btnSupp.setStyle(btnSupp.getStyle() + "-fx-font-size: 11px; -fx-padding: 5 10;");
                btnVoir.setOnAction(e -> {
                    Patient p = getTableView().getItems().get(getIndex());
                    afficherHistorique(p);
                });
                btnSupp.setOnAction(e -> {
                    Patient p = getTableView().getItems().get(getIndex());
                    clinique.getPatients().remove(p.getId());
                    rafraichir();
                });
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : box);
            }
        });

        table.getColumns().addAll(colId, colNom, colPrenom, colAge, colSang, colMalade, colTel, colActions);
        rafraichir();

        contentArea.getChildren().addAll(topBar, table);
    }

    private void rafraichir() {
        data = FXCollections.observableArrayList(clinique.getPatients().values());
        table.setItems(data);
    }

    private void ouvrirFormulaireAjout() {
        Dialog<Patient> dialog = new Dialog<>();
        dialog.setTitle("Nouveau patient");
        dialog.setHeaderText("Enregistrer un nouveau patient");

        ButtonType btnSauvegarder = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnSauvegarder, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField fId     = new TextField("P00" + (clinique.getPatients().size() + 1));
        TextField fNom    = new TextField();
        TextField fPrenom = new TextField();
        TextField fTel    = new TextField();
        TextField fEmail  = new TextField();
        TextField fAge    = new TextField();
        ComboBox<String> fSang = new ComboBox<>(FXCollections.observableArrayList(
                "A+","A-","B+","B-","AB+","AB-","O+","O-"));
        fSang.setValue("A+");
        TextField fMalade = new TextField();

        ajouterChamp(grid, "ID :",             fId,     0);
        ajouterChamp(grid, "Nom :",            fNom,    1);
        ajouterChamp(grid, "Prénom :",         fPrenom, 2);
        ajouterChamp(grid, "Téléphone :",      fTel,    3);
        ajouterChamp(grid, "Email :",          fEmail,  4);
        ajouterChamp(grid, "Âge :",            fAge,    5);
        grid.add(new Label("Groupe sanguin :"), 0, 6);
        grid.add(fSang, 1, 6);
        ajouterChamp(grid, "Maladie chronique :", fMalade, 7);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == btnSauvegarder) {
                try {
                    return new Patient(
                            fId.getText().trim(), fNom.getText().trim(), fPrenom.getText().trim(),
                            fTel.getText().trim(), fEmail.getText().trim(),
                            Integer.parseInt(fAge.getText().trim()),
                            fSang.getValue(), fMalade.getText().trim()
                    );
                } catch (NumberFormatException ex) {
                    App.afficherAlerte("Erreur", "L'âge doit être un nombre entier.", Alert.AlertType.ERROR);
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(p -> {
            clinique.ajouterPatient(p);
            rafraichir();
        });
    }

    private void afficherHistorique(Patient p) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Historique médical");
        alert.setHeaderText("👤 " + p.getPrenom() + " " + p.getNom());
        if (p.getHistoriqueMedical().isEmpty()) {
            alert.setContentText("Aucun historique médical.");
        } else {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < p.getHistoriqueMedical().size(); i++) {
                sb.append((i + 1)).append(". ").append(p.getHistoriqueMedical().get(i)).append("\n");
            }
            alert.setContentText(sb.toString());
        }
        alert.showAndWait();
    }

    private void ajouterChamp(GridPane grid, String label, TextField field, int row) {
        grid.add(new Label(label), 0, row);
        grid.add(field, 1, row);
        field.setPrefWidth(220);
    }
}