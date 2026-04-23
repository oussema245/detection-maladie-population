package com.sirsim;

import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;

/**
 * Graphique en temps réel affichant l'évolution des compartiments S, I, R
 */
public class ChartView extends LineChart<Number, Number> {
    
    private final XYChart.Series<Number, Number> serieS;
    private final XYChart.Series<Number, Number> serieI;
    private final XYChart.Series<Number, Number> serieR;
    
    private static final int MAX_POINTS = 300;
    
    /**
     * Constructeur du graphique
     * @param populationMax Population maximale pour l'échelle Y
     */
    public ChartView(double populationMax) {
        super(createXAxis(), createYAxis(populationMax));
        
        // Initialisation des séries de données
        serieS = new XYChart.Series<>();
        serieS.setName("Susceptibles (S)");
        
        serieI = new XYChart.Series<>();
        serieI.setName("Infectés (I)");
        
        serieR = new XYChart.Series<>();
        serieR.setName("Remis (R)");
        
        // Ajout des séries au graphique
        getData().addAll(serieS, serieI, serieR);
        
        // Configuration du graphique
        setTitle("Évolution de l'épidémie — Modèle SIR");
        setAnimated(false);  // Désactivation de l'animation pour meilleures performances
        setCreateSymbols(false);  // Pas de symboles, juste des lignes
        setPrefHeight(300);
        
        // Style CSS personnalisé pour les courbes
        setStyle(
            ".default-color0.chart-series-line { -fx-stroke: #378ADD; -fx-stroke-width: 2.5px; }" +
            ".default-color1.chart-series-line { -fx-stroke: #D85A30; -fx-stroke-width: 2.5px; }" +
            ".default-color2.chart-series-line { -fx-stroke: #1D9E75; -fx-stroke-width: 2.5px; }"
        );
    }
    
    /**
     * Crée l'axe X (jours)
     */
    private static NumberAxis createXAxis() {
        NumberAxis xAxis = new NumberAxis();
        xAxis.setLabel("Jours");
        return xAxis;
    }
    
    /**
     * Crée l'axe Y (nombre de personnes)
     */
    private static NumberAxis createYAxis(double populationMax) {
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Personnes");
        yAxis.setAutoRanging(false);
        yAxis.setUpperBound(populationMax);
        yAxis.setLowerBound(0);
        return yAxis;
    }
    
    /**
     * Ajoute un nouveau point de données aux trois courbes
     * @param jour Jour actuel
     * @param s Nombre de susceptibles
     * @param i Nombre d'infectés
     * @param r Nombre de rétablis
     */
    public void ajouterPoint(int jour, double s, double i, double r) {
        serieS.getData().add(new XYChart.Data<>(jour, s));
        serieI.getData().add(new XYChart.Data<>(jour, i));
        serieR.getData().add(new XYChart.Data<>(jour, r));
        
        // Limitation du nombre de points pour éviter la surcharge mémoire
        if (serieS.getData().size() > MAX_POINTS) {
            serieS.getData().remove(0);
            serieI.getData().remove(0);
            serieR.getData().remove(0);
        }
    }
    
    /**
     * Efface toutes les données du graphique
     */
    public void reset() {
        serieS.getData().clear();
        serieI.getData().clear();
        serieR.getData().clear();
    }
}
