package com.sirsim;

/**
 * Modèle mathématique SIR (Susceptible-Infecté-Rétabli)
 * Moteur de simulation pure sans dépendances JavaFX
 */
public class SIRModel {
    
    // État de la population
    private double S;  // Susceptibles
    private double I;  // Infectés
    private double R;  // Rétablis (Recovered)
    private final double N;  // Population totale (constante)
    
    // Paramètres épidémiologiques
    private double beta;   // Taux de transmission [0.0, 1.0]
    private double gamma;  // Taux de guérison [0.0, 1.0]
    
    // Compteur de temps
    private int jour;
    
    /**
     * Constructeur du modèle SIR
     * @param population Population totale
     * @param infectesInitiaux Nombre initial d'infectés
     * @param beta Taux de transmission
     * @param gamma Taux de guérison
     */
    public SIRModel(int population, int infectesInitiaux, double beta, double gamma) {
        this.N = population;
        this.I = infectesInitiaux;
        this.S = population - infectesInitiaux;
        this.R = 0;
        this.beta = Math.max(0.0, Math.min(1.0, beta));
        this.gamma = Math.max(0.0, Math.min(1.0, gamma));
        this.jour = 0;
    }
    
    /**
     * Avance la simulation d'un pas de temps
     * Applique les équations différentielles du modèle SIR
     * @param dt Pas de temps
     */
    public void step(double dt) {
        // Calcul des nouveaux cas selon les équations SIR
        double newInfected = beta * S * I / N * dt;
        double newRecovered = gamma * I * dt;
        
        // Limitation pour éviter les valeurs négatives
        newInfected = Math.min(newInfected, S);
        newRecovered = Math.min(newRecovered, I);
        
        // Mise à jour des compartiments
        S -= newInfected;
        I += newInfected - newRecovered;
        R += newRecovered;
        
        jour++;
    }
    
    /**
     * Réinitialise le modèle aux conditions initiales
     * @param population Population totale
     * @param infectesInitiaux Nombre initial d'infectés
     */
    public void reset(int population, int infectesInitiaux) {
        this.S = population - infectesInitiaux;
        this.I = infectesInitiaux;
        this.R = 0;
        this.jour = 0;
    }
    
    /**
     * Applique une campagne de vaccination
     * Déplace une proportion de susceptibles vers rétablis
     * @param pct Pourcentage de la population susceptible à vacciner [0.0, 1.0]
     */
    public void vacciner(double pct) {
        double vaccinated = S * pct;
        S -= vaccinated;
        R += vaccinated;
    }
    
    /**
     * Calcule le taux de reproduction de base R₀
     * R₀ = β / γ
     * Si R₀ > 1 : l'épidémie se propage
     * Si R₀ ≤ 1 : l'épidémie est maîtrisée
     * @return Valeur de R₀
     */
    public double getR0() {
        return (gamma == 0) ? Double.MAX_VALUE : beta / gamma;
    }
    
    // Getters
    public double getS() { return S; }
    public double getI() { return I; }
    public double getR() { return R; }
    public double getN() { return N; }
    public int getJour() { return jour; }
    public double getBeta() { return beta; }
    public double getGamma() { return gamma; }
    
    // Setters avec validation
    public void setBeta(double beta) {
        this.beta = Math.max(0.0, Math.min(1.0, beta));
    }
    
    public void setGamma(double gamma) {
        this.gamma = Math.max(0.0, Math.min(1.0, gamma));
    }
}
