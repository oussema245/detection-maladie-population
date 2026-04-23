package com.sirsim;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.util.Random;

/**
 * Canvas animé représentant visuellement la population sous forme d'agents mobiles
 * Les agents changent de couleur selon leur état : S (bleu), I (rouge), R (vert)
 */
public class AgentCanvas extends Canvas {
    
    // Configuration des agents
    private static final int NB_AGENTS = 300;
    private static final double RAYON = 5.0;
    private static final double VITESSE = 1.5;
    
    // Palette de couleurs
    private static final Color COULEUR_S = Color.web("#378ADD");  // Bleu pour Susceptibles
    private static final Color COULEUR_I = Color.web("#D85A30");  // Rouge pour Infectés
    private static final Color COULEUR_R = Color.web("#1D9E75");  // Vert pour Rétablis
    private static final Color FOND = Color.web("#1a1a2e");       // Fond sombre
    
    // Positions et vélocités des agents
    private final double[] x = new double[NB_AGENTS];
    private final double[] y = new double[NB_AGENTS];
    private final double[] vx = new double[NB_AGENTS];
    private final double[] vy = new double[NB_AGENTS];
    
    private final Random rng = new Random();
    
    /**
     * Constructeur du canvas d'agents
     * @param width Largeur du canvas
     * @param height Hauteur du canvas
     */
    public AgentCanvas(double width, double height) {
        super(width, height);
        initialiserAgents();
    }
    
    /**
     * Initialise les positions et vélocités aléatoires des agents
     */
    private void initialiserAgents() {
        for (int i = 0; i < NB_AGENTS; i++) {
            // Position aléatoire dans le canvas
            x[i] = RAYON + rng.nextDouble() * (getWidth() - 2 * RAYON);
            y[i] = RAYON + rng.nextDouble() * (getHeight() - 2 * RAYON);
            
            // Vélocité aléatoire (direction uniforme)
            double angle = rng.nextDouble() * 2 * Math.PI;
            vx[i] = Math.cos(angle) * VITESSE;
            vy[i] = Math.sin(angle) * VITESSE;
        }
    }
    
    /**
     * Met à jour et redessine tous les agents selon les proportions S, I, R
     * @param ratioS Proportion de susceptibles [0.0, 1.0]
     * @param ratioI Proportion d'infectés [0.0, 1.0]
     * @param ratioR Proportion de rétablis [0.0, 1.0]
     */
    public void update(double ratioS, double ratioI, double ratioR) {
        GraphicsContext gc = getGraphicsContext2D();
        
        // Effacement du canvas
        gc.setFill(FOND);
        gc.fillRect(0, 0, getWidth(), getHeight());
        
        // Déplacement et rebond des agents
        for (int i = 0; i < NB_AGENTS; i++) {
            // Mise à jour de la position
            x[i] += vx[i];
            y[i] += vy[i];
            
            // Rebond sur les bords
            if (x[i] < RAYON || x[i] > getWidth() - RAYON) {
                vx[i] *= -1;
                x[i] = Math.max(RAYON, Math.min(getWidth() - RAYON, x[i]));
            }
            if (y[i] < RAYON || y[i] > getHeight() - RAYON) {
                vy[i] *= -1;
                y[i] = Math.max(RAYON, Math.min(getHeight() - RAYON, y[i]));
            }
        }
        
        // Calcul du nombre d'agents par catégorie
        int nbS = (int) Math.round(ratioS * NB_AGENTS);
        int nbI = (int) Math.round(ratioI * NB_AGENTS);
        
        // Dessin des agents avec couleurs selon leur état
        for (int i = 0; i < NB_AGENTS; i++) {
            Color couleur;
            if (i < nbS) {
                couleur = COULEUR_S;
            } else if (i < nbS + nbI) {
                couleur = COULEUR_I;
            } else {
                couleur = COULEUR_R;
            }
            
            gc.setFill(couleur);
            gc.fillOval(x[i] - RAYON, y[i] - RAYON, RAYON * 2, RAYON * 2);
        }
        
        // Affichage de la légende
        dessinerLegende(gc, nbS, nbI, NB_AGENTS - nbS - nbI);
    }
    
    /**
     * Dessine la légende au bas du canvas
     * @param gc Contexte graphique
     * @param s Nombre de susceptibles
     * @param i Nombre d'infectés
     * @param r Nombre de rétablis
     */
    private void dessinerLegende(GraphicsContext gc, int s, int i, int r) {
        double yBase = getHeight() - 20;
        gc.setFont(Font.font("Arial", 12));
        gc.setFill(Color.WHITE);
        
        // Légende S
        gc.setFill(COULEUR_S);
        gc.fillOval(10, yBase, 10, 10);
        gc.setFill(Color.WHITE);
        gc.fillText("S: " + s, 24, yBase + 9);
        
        // Légende I
        gc.setFill(COULEUR_I);
        gc.fillOval(80, yBase, 10, 10);
        gc.setFill(Color.WHITE);
        gc.fillText("I: " + i, 94, yBase + 9);
        
        // Légende R
        gc.setFill(COULEUR_R);
        gc.fillOval(150, yBase, 10, 10);
        gc.setFill(Color.WHITE);
        gc.fillText("R: " + r, 164, yBase + 9);
    }
    
    /**
     * Réinitialise le canvas
     */
    public void reset() {
        initialiserAgents();
        GraphicsContext gc = getGraphicsContext2D();
        gc.setFill(FOND);
        gc.fillRect(0, 0, getWidth(), getHeight());
    }
}
