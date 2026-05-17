package ui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import model.Medecin;
import model.MedecinGeneraliste;
import model.MedecinSpecialiste;
import service.Clinique;

public class MedecinsView {

    private final Clinique clinique;
    private final VBox contentArea;
    private TableView<Medecin> table;

    public MedecinsView(Clinique clinique, VBox contentArea) {
        this.clinique     = clinique;
        this.contentArea  = contentArea;
    }

    public void afficher() {
        HBox topBar = new HBox(15);
        topBar.setAlignment(Pos.CENTER_LEFT);
        Label titre = App.creerTitrePage("🩺 Gestion des médecins");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button btnAjouter = App.creerBoutonPrimaire("➕  Nouveau médecin", App.VERT);
        btnAjouter.setOnAction(e -> ouvrirFormulaireAjout());
        topBar.getChildren().addAll(titre, spacer, btnAjouter);

        table = new TableView<>();
        table.setStyle("-fx-background-color: white;");
        table.setPrefHeight(420);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Medecin, String> colId      = new TableColumn<>("ID");
        TableColumn<Medecin, String> colNom     = new TableColumn<>("Nom");
        TableColumn<Medecin, String> colPrenom  = new TableColumn<>("Prénom");
        TableColumn<Medecin, String> colSpec    = new TableColumn<>("Spécialité");
        TableColumn<Medecin, Double> colTarif   = new TableColumn<>("Tarif (DT)");
        TableColumn<Medecin, String> colOrdre   = new TableColumn<>("N° Ordre");
        TableColumn<Medecin, String> colTel     = new TableColumn<>("Téléphone");

        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colSpec.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getSpecialite()));
        colTarif.setCellValueFactory(new PropertyValueFactory<>("tarifConsultation"));
        colOrdre.setCellValueFactory(new PropertyValueFactory<>("numeroOrdre"));
        colTel.setCellValueFactory(new PropertyValueFactory<>("telephone"));

        // Colonne Actions
        TableColumn<Medecin, Void> colActions = new TableColumn<>("Actions");
        colActions.setCellFactory(col -> new TableCell<>() {
            private final Button btnAgenda = App.creerBoutonPrimaire("📅 Agenda", App.BLEU_CLAIR);
            private final Button btnSupp   = App.creerBoutonPrimaire("🗑", App.ROUGE);
            private final HBox box = new HBox(5, btnAgenda, btnSupp);
            {
                box.setAlignment(Pos.CENTER);
                btnAgenda.setStyle(btnAgenda.getStyle() + "-fx-font-size: 11px; -fx-padding: 5 10;");
                btnSupp.setStyle(btnSupp.getStyle() + "-fx-font-size: 11px; -fx-padding: 5 10;");
                btnAgenda.setOnAction(e -> {
                    Medecin m = getTableView().getItems().get(getIndex());
                    afficherAgenda(m);
                });
                btnSupp.setOnAction(e -> {
                    Medecin m = getTableView().getItems().get(getIndex());
                    clinique.getMedecins().remove(m.getId());
                    rafraichir();
                });
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : box);
            }
        });

        table.getColumns().addAll(colId, colNom, colPrenom, colSpec, colTarif, colOrdre, colTel, colActions);
        rafraichir();

        contentArea.getChildren().addAll(topBar, table);
    }

    private void rafraichir() {
        ObservableList<Medecin> data = FXCollections.observableArrayList(clinique.getMedecins().values());
        table.setItems(data);
    }

    private void afficherAgenda(Medecin m) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Agenda");
        alert.setHeaderText("📅 Agenda de Dr. " + m.getPrenom() + " " + m.getNom());
        if (m.getAgenda().isEmpty()) {
            alert.setContentText("Aucun rendez-vous.");
        } else {
            StringBuilder sb = new StringBuilder();
            for (var rdv : m.getAgenda()) {
                sb.append("• ").append(rdv.getDate()).append(" ").append(rdv.getHeure())
                        .append(" — ").append(rdv.getPatient().getPrenom()).append(" ").append(rdv.getPatient().getNom())
                        .append(" [").append(rdv.getStatut()).append("]\n");
            }
            alert.setContentText(sb.toString());
        }
        alert.showAndWait();
    }

    private void ouvrirFormulaireAjout() {
        Dialog<Medecin> dialog = new Dialog<>();
        dialog.setTitle("Nouveau médecin");
        dialog.setHeaderText("Enregistrer un nouveau médecin");

        ButtonType btnSave = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnSave, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField fId     = new TextField("M00" + (clinique.getMedecins().size() + 1));
        TextField fNom    = new TextField();
        TextField fPrenom = new TextField();
        TextField fTel    = new TextField();
        TextField fEmail  = new TextField();
        TextField fOrdre  = new TextField();
        TextField fTarif  = new TextField();
        ComboBox<String> fType = new ComboBox<>(FXCollections.observableArrayList("Généraliste", "Spécialiste"));
        fType.setValue("Généraliste");
        TextField fSpec   = new TextField();
        TextField fExp    = new TextField("0");
        fSpec.setDisable(true); fExp.setDisable(true);

        fType.setOnAction(e -> {
            boolean spec = fType.getValue().equals("Spécialiste");
            fSpec.setDisable(!spec);
            fExp.setDisable(!spec);
        });

        int row = 0;
        addRow(grid, "ID :",            fId,    row++);
        addRow(grid, "Nom :",           fNom,   row++);
        addRow(grid, "Prénom :",        fPrenom,row++);
        addRow(grid, "Téléphone :",     fTel,   row++);
        addRow(grid, "Email :",         fEmail, row++);
        addRow(grid, "N° Ordre :",      fOrdre, row++);
        addRow(grid, "Tarif (DT) :",    fTarif, row++);
        grid.add(new Label("Type :"),   0, row); grid.add(fType, 1, row++);
        addRow(grid, "Spécialité :",    fSpec,  row++);
        addRow(grid, "Expérience (ans):", fExp, row);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == btnSave) {
                try {
                    double tarif = Double.parseDouble(fTarif.getText().trim());
                    if (fType.getValue().equals("Généraliste")) {
                        return new MedecinGeneraliste(
                                fId.getText().trim(), fNom.getText().trim(), fPrenom.getText().trim(),
                                fTel.getText().trim(), fEmail.getText().trim(),
                                fOrdre.getText().trim(), tarif);
                    } else {
                        return new MedecinSpecialiste(
                                fId.getText().trim(), fNom.getText().trim(), fPrenom.getText().trim(),
                                fTel.getText().trim(), fEmail.getText().trim(),
                                fOrdre.getText().trim(), tarif,
                                fSpec.getText().trim(),
                                Integer.parseInt(fExp.getText().trim()));
                    }
                } catch (NumberFormatException ex) {
                    App.afficherAlerte("Erreur", "Vérifiez le tarif et les années d'expérience.", Alert.AlertType.ERROR);
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(m -> {
            clinique.ajouterMedecin(m);
            rafraichir();
        });
    }

    private void addRow(GridPane g, String lbl, TextField f, int row) {
        g.add(new Label(lbl), 0, row);
        g.add(f, 1, row);
        f.setPrefWidth(220);
    }
}