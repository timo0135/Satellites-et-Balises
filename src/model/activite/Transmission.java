package model.activite;

import model.balise.Balise;

/** La balise attend en surface que sa memoire soit videe par un transfert. */
public class Transmission implements Activite {
    private final double profondeurRetour;
    private final double vitesse;

    public Transmission(double profondeurRetour, double vitesse) {
        this.profondeurRetour = profondeurRetour;
        this.vitesse = vitesse;
    }

    @Override
    public void agir(Balise balise) {
        // attente passive en surface
    }

    @Override
    public Activite suivante(Balise balise) {
        if (balise.getMemoire().estVide()) {
            return new Collecte(profondeurRetour, vitesse);
        }
        return this;
    }

    public double getProfondeurRetour() {
        return profondeurRetour;
    }

    public double getVitesse() {
        return vitesse;
    }
}
