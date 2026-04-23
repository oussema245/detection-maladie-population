package com.sirsim;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Classe principale de l'application - Point d'entrée
 * Simulateur d'épidémie basé sur le modèle SIR (Susceptible-Infecté-Rétabli)
 * 
 * @author Projet Java - Modèle SIR
 * @version 1.0
 */
public class MainApp extends Application {
    
    @Override
    public void start(Stage stage) {
        // Création des composants de l'interface
        ControlPanel controlPanel = new ControlPanel();
        ChartView chartView = new ChartView(10_000);
        AgentCanvas agentCanvas = new AgentCanvas(740, 320);
        
        // Assemblage de la zone centrale (canvas + graphique)
        VBox centre = new VBox(8, agentCanvas, chartView);
        
        // Layout principal
        BorderPane root = new BorderPane();
        root.setLeft(controlPanel);
        root.setCenter(centre);
        root.setStyle("-fx-background-color: #ffffff;");
        
        // Initialisation du contrôleur de simulation
        new SimulationController(chartView, agentCanvas, controlPanel);
        
        // Configuration de la scène et de la fenêtre
        Scene scene = new Scene(root, 1000, 680);
        stage.setTitle("Simulateur d'épidémie — Modèle SIR");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }
    
    /**
     * Point d'entrée de l'application
     */
    public static void main(String[] args) {
        launch(args);
    }
}
