package ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.*;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import model.Medecin;
import model.RendezVous;
import service.Clinique;
import java.util.*;

public class StatistiquesView {

    private final Clinique clinique;
    private final VBox contentArea;

    public StatistiquesView(Clinique clinique, VBox contentArea) {
        this.clinique    = clinique;
        this.contentArea = contentArea;
    }

    public void afficher() {
        Label titre = App.creerTitrePage("📊 Statistiques");

        // ── Cartes résumé ──
        long termines  = compter(RendezVous.StatutRDV.TERMINE);
        long confirmes = compter(RendezVous.StatutRDV.CONFIRME);
        long annules   = compter(RendezVous.StatutRDV.ANNULE);
        long total     = clinique.getRendezVous().size();

        HBox cartes = new HBox(15);
        cartes.setAlignment(Pos.CENTER_LEFT);
        cartes.getChildren().addAll(
                App.creerCarte("👥", "Patients",      String.valueOf(clinique.getPatients().size()), "#2980b9"),
                App.creerCarte("🩺", "Médecins",      String.valueOf(clinique.getMedecins().size()), "#27ae60"),
                App.creerCarte("📅", "Total RDV",     String.valueOf(total),     "#e67e22"),
                App.creerCarte("✅", "Terminés",      String.valueOf(termines),  "#8e44ad"),
                App.creerCarte("🚫", "Annulés",       String.valueOf(annules),   "#e74c3c")
        );

        // ── Graphique camembert RDV ──
        PieChart pieChart = new PieChart();
        pieChart.setTitle("Répartition des rendez-vous");
        if (total > 0) {
            if (confirmes > 0) pieChart.getData().add(new PieChart.Data("Confirmés (" + confirmes + ")", confirmes));
            if (termines  > 0) pieChart.getData().add(new PieChart.Data("Terminés ("  + termines  + ")", termines));
            if (annules   > 0) pieChart.getData().add(new PieChart.Data("Annulés ("   + annules   + ")", annules));
        } else {
            pieChart.getData().add(new PieChart.Data("Aucun RDV", 1));
        }
        pieChart.setPrefHeight(280);
        pieChart.setLegendVisible(true);
        pieChart.setStyle("-fx-background-color: white; -fx-background-radius: 12;");

        // ── Graphique barres : RDV par médecin ──
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis   yAxis = new NumberAxis();
        xAxis.setLabel("Médecin");
        yAxis.setLabel("Nombre de RDV");

        BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
        barChart.setTitle("Rendez-vous par médecin");
        barChart.setPrefHeight(280);
        barChart.setStyle("-fx-background-color: white; -fx-background-radius: 12;");
        barChart.setLegendVisible(false);

        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        serie.setName("RDV");

        Map<String, Integer> rdvParMedecin = new LinkedHashMap<>();
        for (Medecin m : clinique.getMedecins().values()) {
            rdvParMedecin.put("Dr. " + m.getNom(), m.getAgenda().size());
        }
        for (Map.Entry<String, Integer> entry : rdvParMedecin.entrySet()) {
            serie.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }
        barChart.getData().add(serie);

        // ── Layout graphiques ──
        HBox graphiques = new HBox(20);
        graphiques.getChildren().addAll(
                wrapChart(pieChart),
                wrapChart(barChart)
        );

        // ── Taux de complétion ──
        double taux = total > 0 ? (termines * 100.0 / total) : 0;
        Label lblTaux = new Label(String.format("📈 Taux de consultation : %.1f%%", taux));
        lblTaux.setStyle(
                "-fx-font-size: 15px; -fx-font-weight: bold;" +
                        "-fx-text-fill: white;" +
                        "-fx-background-color: #27ae60;" +
                        "-fx-padding: 12 20;" +
                        "-fx-background-radius: 10;"
        );

        contentArea.getChildren().addAll(titre, cartes, graphiques, lblTaux);
    }

    private VBox wrapChart(javafx.scene.Node chart) {
        VBox box = new VBox(chart);
        box.setStyle("-fx-background-color: white; -fx-background-radius: 12;" +
                "-fx-effect: dropshadow(gaussian,rgba(0,0,0,0.07),8,0,0,2);");
        box.setPadding(new Insets(10));
        HBox.setHgrow(box, Priority.ALWAYS);
        return box;
    }

    private long compter(RendezVous.StatutRDV statut) {
        return clinique.getRendezVous().values().stream()
                .filter(r -> r.getStatut() == statut).count();
    }
}