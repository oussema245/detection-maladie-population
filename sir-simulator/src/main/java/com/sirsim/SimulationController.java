package com.sirsim;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

/**
 * Contrôleur principal qui coordonne tous les composants de la simulation
 * Gère la boucle d'animation et les interactions utilisateur
 */
public class SimulationController {
    
    // Configuration de la simulation
    private static final int POPULATION = 10_000;
    private static final int INFECTES_INITIAL = 10;
    private static final double DT = 0.5;  // Pas de temps par frame
    
    // Composants
    private final SIRModel model;
    private final ChartView chartView;
    private final AgentCanvas agentCanvas;
    private final ControlPanel controlPanel;
    private Timeline timeline;
    
    /**
     * Constructeur du contrôleur
     * @param chartView Vue graphique
     * @param agentCanvas Canvas d'agents
     * @param controlPanel Panneau de contrôle
     */
    public SimulationController(ChartView chartView, AgentCanvas agentCanvas, ControlPanel controlPanel) {
        this.chartView = chartView;
        this.agentCanvas = agentCanvas;
        this.controlPanel = controlPanel;
        
        // Initialisation du modèle
        this.model = new SIRModel(
            POPULATION,
            INFECTES_INITIAL,
            controlPanel.sliderBeta.getValue(),
            controlPanel.sliderGamma.getValue()
        );
        
        // Configuration de la timeline d'animation
        configurerTimeline();
        
        // Configuration des événements
        configurerEvenements();
        
        // Affichage des statistiques initiales
        controlPanel.majStats(0, POPULATION - INFECTES_INITIAL, INFECTES_INITIAL, 0, model.getR0());
    }
    
    /**
     * Configure la timeline d'animation (30 FPS)
     */
    private void configurerTimeline() {
        timeline = new Timeline(new KeyFrame(Duration.millis(33), e -> tick()));
        timeline.setCycleCount(Animation.INDEFINITE);
    }
    
    /**
     * Exécute un pas de simulation (appelé à chaque frame)
     */
    private void tick() {
        // Mise à jour des paramètres depuis les sliders
        model.setBeta(controlPanel.sliderBeta.getValue());
        model.setGamma(controlPanel.sliderGamma.getValue());
        
        // Avancement du modèle
        model.step(DT);
        
        // Récupération des valeurs
        double s = model.getS();
        double i = model.getI();
        double r = model.getR();
        double n = model.getN();
        
        // Mise à jour des vues
        chartView.ajouterPoint(model.getJour(), s, i, r);
        agentCanvas.update(s / n, i / n, r / n);
        controlPanel.majStats(model.getJour(), s, i, r, model.getR0());
        
        // Arrêt automatique si l'épidémie est terminée
        if (model.getI() < 1.0) {
            timeline.stop();
            controlPanel.btnDemarrer.setDisable(false);
            controlPanel.btnPause.setDisable(true);
        }
    }
    
    /**
     * Configure les gestionnaires d'événements des boutons
     */
    private void configurerEvenements() {
        
        // Bouton Démarrer
        controlPanel.btnDemarrer.setOnAction(e -> {
            timeline.play();
            controlPanel.btnDemarrer.setDisable(true);
            controlPanel.btnPause.setDisable(false);
        });
        
        // Bouton Pause / Reprendre
        controlPanel.btnPause.setOnAction(e -> {
            if (timeline.getStatus() == Animation.Status.RUNNING) {
                timeline.pause();
                controlPanel.btnPause.setText("Reprendre");
            } else {
                timeline.play();
                controlPanel.btnPause.setText("Pause");
            }
        });
        
        // Bouton Réinitialiser
        controlPanel.btnReset.setOnAction(e -> {
            timeline.stop();
            model.reset(POPULATION, INFECTES_INITIAL);
            chartView.reset();
            agentCanvas.reset();
            controlPanel.majStats(0, POPULATION - INFECTES_INITIAL, INFECTES_INITIAL, 0, model.getR0());
            controlPanel.btnDemarrer.setDisable(false);
            controlPanel.btnPause.setDisable(true);
            controlPanel.btnPause.setText("Pause");
        });
        
        // Bouton Vacciner
        controlPanel.btnVacciner.setOnAction(e -> {
            model.vacciner(controlPanel.sliderVaccin.getValue());
        });
    }
}
