package com.sirsim;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.Slider;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Panneau de contrôle latéral contenant tous les paramètres, boutons et statistiques
 */
public class ControlPanel extends VBox {
    
    // Sliders de paramètres
    public final Slider sliderBeta;
    public final Slider sliderGamma;
    public final Slider sliderVaccin;
    
    // Boutons de contrôle
    public final Button btnDemarrer;
    public final Button btnPause;
    public final Button btnReset;
    public final Button btnVacciner;
    
    // Labels de statistiques
    private final Label lblJour;
    private final Label lblS;
    private final Label lblI;
    private final Label lblR;
    private final Label lblR0;
    
    /**
     * Constructeur du panneau de contrôle
     */
    public ControlPanel() {
        super(14);
        setPadding(new Insets(16));
        setStyle("-fx-background-color: #f5f5f5; -fx-border-color: #cccccc; -fx-border-width: 0 1 0 0;");
        setPrefWidth(280);
        
        // ═══════════════════════════════════════════════════════════
        // SECTION PARAMÈTRES
        // ═══════════════════════════════════════════════════════════
        getChildren().add(sectionLabel("PARAMÈTRES"));
        
        // Slider Beta (taux de transmission)
        Label lblBetaVal = new Label("β = 0.30");
        sliderBeta = creerSlider(0, 1, 0.30);
        sliderBeta.valueProperty().addListener((obs, oldVal, newVal) -> 
            lblBetaVal.setText(String.format("β = %.2f", newVal.doubleValue()))
        );
        getChildren().add(paramBox("Taux de transmission (β)", sliderBeta, lblBetaVal));
        
        // Slider Gamma (taux de guérison)
        Label lblGammaVal = new Label("γ = 0.10");
        sliderGamma = creerSlider(0, 1, 0.10);
        sliderGamma.valueProperty().addListener((obs, oldVal, newVal) -> 
            lblGammaVal.setText(String.format("γ = %.2f", newVal.doubleValue()))
        );
        getChildren().add(paramBox("Taux de guérison (γ)", sliderGamma, lblGammaVal));
        
        getChildren().add(new Separator());
        
        // ═══════════════════════════════════════════════════════════
        // SECTION VACCINATION
        // ═══════════════════════════════════════════════════════════
        getChildren().add(sectionLabel("VACCINATION"));
        
        Label lblVaccinVal = new Label("30% de la population");
        sliderVaccin = creerSlider(0, 1, 0.30);
        sliderVaccin.valueProperty().addListener((obs, oldVal, newVal) -> 
            lblVaccinVal.setText(String.format("%.0f%% de la population", newVal.doubleValue() * 100))
        );
        getChildren().add(paramBox("Part vaccinée", sliderVaccin, lblVaccinVal));
        
        btnVacciner = boutonStyled("Vacciner maintenant", "#1D9E75");
        btnVacciner.setMaxWidth(Double.MAX_VALUE);
        getChildren().add(btnVacciner);
        
        getChildren().add(new Separator());
        
        // ═══════════════════════════════════════════════════════════
        // SECTION CONTRÔLE
        // ═══════════════════════════════════════════════════════════
        getChildren().add(sectionLabel("CONTRÔLE"));
        
        btnDemarrer = boutonStyled("Démarrer", "#378ADD");
        btnPause = boutonStyled("Pause", "#BA7517");
        btnPause.setDisable(true);
        
        HBox hboxControls = new HBox(8, btnDemarrer, btnPause);
        HBox.setHgrow(btnDemarrer, Priority.ALWAYS);
        HBox.setHgrow(btnPause, Priority.ALWAYS);
        btnDemarrer.setMaxWidth(Double.MAX_VALUE);
        btnPause.setMaxWidth(Double.MAX_VALUE);
        getChildren().add(hboxControls);
        
        btnReset = boutonStyled("Réinitialiser", "#888780");
        btnReset.setMaxWidth(Double.MAX_VALUE);
        getChildren().add(btnReset);
        
        getChildren().add(new Separator());
        
        // ═══════════════════════════════════════════════════════════
        // SECTION STATISTIQUES
        // ═══════════════════════════════════════════════════════════
        getChildren().add(sectionLabel("STATISTIQUES"));
        
        lblJour = statLabel("Jour 0");
        lblS = statLabel("S : 0");
        lblS.setTextFill(Color.web("#185FA5"));
        
        lblI = statLabel("I : 0");
        lblI.setTextFill(Color.web("#993C1D"));
        
        lblR = statLabel("R : 0");
        lblR.setTextFill(Color.web("#0F6E56"));
        
        lblR0 = statLabel("R₀ : —");
        
        getChildren().addAll(lblJour, lblS, lblI, lblR, lblR0);
    }
    
    /**
     * Met à jour l'affichage des statistiques
     * @param jour Jour actuel
     * @param s Nombre de susceptibles
     * @param i Nombre d'infectés
     * @param r Nombre de rétablis
     * @param r0 Valeur de R₀
     */
    public void majStats(int jour, double s, double i, double r, double r0) {
        lblJour.setText("Jour " + jour);
        lblS.setText(String.format("S : %,.0f", s));
        lblI.setText(String.format("I : %,.0f", i));
        lblR.setText(String.format("R : %,.0f", r));
        
        String etatEpidemie = r0 > 1 ? "→ épidémie active" : "→ épidémie maîtrisée";
        lblR0.setText(String.format("R₀ = %.2f  %s", r0, etatEpidemie));
        lblR0.setTextFill(r0 > 1 ? Color.web("#993C1D") : Color.web("#0F6E56"));
    }
    
    /**
     * Crée un slider avec les paramètres par défaut
     */
    private Slider creerSlider(double min, double max, double val) {
        Slider slider = new Slider(min, max, val);
        slider.setShowTickMarks(false);
        slider.setMaxWidth(Double.MAX_VALUE);
        return slider;
    }
    
    /**
     * Crée une boîte de paramètre avec nom, slider et valeur
     */
    private VBox paramBox(String nom, Slider slider, Label valLabel) {
        Label lblNom = new Label(nom);
        lblNom.setFont(Font.font("System", 11));
        
        valLabel.setFont(Font.font("System", FontWeight.BOLD, 11));
        valLabel.setStyle("-fx-text-fill: #555555;");
        valLabel.setMinWidth(80);
        valLabel.setAlignment(Pos.CENTER_RIGHT);
        
        HBox hbox = new HBox(8, slider, valLabel);
        HBox.setHgrow(slider, Priority.ALWAYS);
        
        VBox vbox = new VBox(4, lblNom, hbox);
        return vbox;
    }
    
    /**
     * Crée un label de section
     */
    private Label sectionLabel(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("System", FontWeight.BOLD, 10));
        label.setTextFill(Color.web("#888780"));
        return label;
    }
    
    /**
     * Crée un label de statistique
     */
    private Label statLabel(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("System", FontWeight.BOLD, 13));
        return label;
    }
    
    /**
     * Crée un bouton stylisé avec couleur personnalisée
     */
    private Button boutonStyled(String text, String hexColor) {
        Button btn = new Button(text);
        btn.setStyle(String.format(
            "-fx-background-color: %s; " +
            "-fx-text-fill: white; " +
            "-fx-font-weight: bold; " +
            "-fx-padding: 8 16 8 16; " +
            "-fx-cursor: hand; " +
            "-fx-background-radius: 6; " +
            "-fx-border-radius: 6;",
            hexColor
        ));
        return btn;
    }
}
