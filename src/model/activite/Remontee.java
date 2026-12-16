package model.activite;

import model.Position;
import model.balise.Balise;

/** La balise monte vers la surface, puis passe en transmission. */
public class Remontee implements Activite {
    private final double profondeurRetour;
    private final double vitesse;

    public Remontee(double profondeurRetour) {
        this(profondeurRetour, VITESSE_VERTICALE_PAR_DEFAUT);
    }

    public Remontee(double profondeurRetour, double vitesse) {
        if (vitesse <= 0) {
            throw new IllegalArgumentException("La vitesse doit etre positive");
        }
        this.profondeurRetour = profondeurRetour;
        this.vitesse = vitesse;
    }

    @Override
    public void agir(Balise balise) {
        Position p = balise.getPosition();
        p.setAltitude(Math.min(0, p.getAltitude() + vitesse));
    }

    @Override
    public Activite suivante(Balise balise) {
        if (balise.getPosition().getAltitude() >= 0) {
            return new Transmission(profondeurRetour, vitesse);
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
