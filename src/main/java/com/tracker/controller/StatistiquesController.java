package com.tracker.controller;

import com.tracker.model.Statistiques;
import com.tracker.service.ApiService;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;

import java.sql.SQLException;
import java.util.Map;

/**
 * Controller pour l'affichage des statistiques
 */
public class StatistiquesController {

    @FXML private Label totalContenusLabel;
    @FXML private Label totalFilmsLabel;
    @FXML private Label totalSeriesLabel;
    @FXML private Label contenusVusLabel;
    @FXML private Label contenusEnCoursLabel;
    @FXML private Label contenusAVoirLabel;
    @FXML private Label watchlistLabel;
    @FXML private Label noteMoyenneLabel;
    
    @FXML private ProgressBar vusProgressBar;
    @FXML private ProgressBar enCoursProgressBar;
    @FXML private ProgressBar aVoirProgressBar;
    @FXML private Label vusPercentLabel;
    @FXML private Label enCoursPercentLabel;
    @FXML private Label aVoirPercentLabel;
    
    @FXML private PieChart statutPieChart;
    @FXML private BarChart<String, Number> genreBarChart;

    private ApiService apiService;

    @FXML
    public void initialize() {
        apiService = new ApiService();
        chargerStatistiques();
    }

    /**
     * Charge et affiche toutes les statistiques
     */
    private void chargerStatistiques() {
        try {
            Statistiques stats = apiService.getStatistiques();
            
            // Statistiques générales
            totalContenusLabel.setText(String.valueOf(stats.getTotalContenus()));
            totalFilmsLabel.setText(String.valueOf(stats.getTotalFilms()));
            totalSeriesLabel.setText(String.valueOf(stats.getTotalSeries()));
            contenusVusLabel.setText(String.valueOf(stats.getContenusVus()));
            contenusEnCoursLabel.setText(String.valueOf(stats.getContenusEnCours()));
            contenusAVoirLabel.setText(String.valueOf(stats.getContenusAVoir()));
            watchlistLabel.setText(String.valueOf(stats.getContenusWatchlist()));
            noteMoyenneLabel.setText(String.format("%.1f / 5 ⭐", stats.getNoteMoyenne()));
            
            // Barres de progression
            double totalContenus = stats.getTotalContenus();
            if (totalContenus > 0) {
                double vusPercent = stats.getContenusVus() / totalContenus;
                double enCoursPercent = stats.getContenusEnCours() / totalContenus;
                double aVoirPercent = stats.getContenusAVoir() / totalContenus;
                
                vusProgressBar.setProgress(vusPercent);
                enCoursProgressBar.setProgress(enCoursPercent);
                aVoirProgressBar.setProgress(aVoirPercent);
                
                vusPercentLabel.setText(String.format("%.0f%%", vusPercent * 100));
                enCoursPercentLabel.setText(String.format("%.0f%%", enCoursPercent * 100));
                aVoirPercentLabel.setText(String.format("%.0f%%", aVoirPercent * 100));
            }
            
            // Graphique en camembert (statuts)
            afficherGraphiqueStatuts(stats);
            
            // Graphique en barres (genres)
            afficherGraphiqueGenres(stats);
            
        } catch (SQLException e) {
            System.err.println("Erreur de chargement des statistiques: " + e.getMessage());
        }
    }

    /**
     * Affiche le graphique des statuts
     */
    private void afficherGraphiqueStatuts(Statistiques stats) {
        statutPieChart.getData().clear();
        
        if (stats.getContenusVus() > 0) {
            statutPieChart.getData().add(
                new PieChart.Data("Vus (" + stats.getContenusVus() + ")", stats.getContenusVus())
            );
        }
        
        if (stats.getContenusEnCours() > 0) {
            statutPieChart.getData().add(
                new PieChart.Data("En cours (" + stats.getContenusEnCours() + ")", stats.getContenusEnCours())
            );
        }
        
        if (stats.getContenusAVoir() > 0) {
            statutPieChart.getData().add(
                new PieChart.Data("À voir (" + stats.getContenusAVoir() + ")", stats.getContenusAVoir())
            );
        }
        
        statutPieChart.setLegendVisible(true);
    }

    /**
     * Affiche le graphique des genres
     */
    private void afficherGraphiqueGenres(Statistiques stats) {
        genreBarChart.getData().clear();
        
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Nombre de contenus par genre");
        
        Map<String, Integer> repartition = stats.getRepartitionParGenre();
        
        // Trier par nombre de contenus (décroissant)
        repartition.entrySet().stream()
            .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue()))
            .limit(10) // Limiter aux 10 premiers
            .forEach(entry -> {
                series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
            });
        
        genreBarChart.getData().add(series);
        genreBarChart.setLegendVisible(false);
    }

    /**
     * Rafraîchit les statistiques
     */
    @FXML
    private void rafraichir() {
        chargerStatistiques();
    }
}
