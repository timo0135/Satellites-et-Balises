package model.activite;

import model.Position;
import model.balise.Balise;
import model.balise.Memoire;
import model.instrument.Instrument;

/**
 * La balise se deplace et fait des releves tous les {@code periode} pas.
 * Apres une transmission, elle redescend d'abord a la profondeur qu'elle avait
 * quittee, sans mesurer pendant la descente.
 */
public class Collecte implements Activite {

    public static final int PERIODE_PAR_DEFAUT = 10;

    private final int periode;
    private int pas;
    private final double profondeurCible;
    private final double vitesseDescente;
    private boolean enDescente;

    public Collecte() {
        this(PERIODE_PAR_DEFAUT);
    }

    public Collecte(int periode) {
        if (periode <= 0) {
            throw new IllegalArgumentException("La periode doit etre positive");
        }
        this.periode = periode;
        this.profondeurCible = 0;
        this.vitesseDescente = VITESSE_VERTICALE_PAR_DEFAUT;
    }

    public Collecte(double profondeurCible, double vitesseDescente) {
        this.periode = PERIODE_PAR_DEFAUT;
        this.profondeurCible = profondeurCible;
        this.vitesseDescente = vitesseDescente;
        this.enDescente = true;
    }

    /** Reconstruit une collecte dans l'etat ou elle avait ete sauvegardee. */
    public Collecte(int periode, int pas, double profondeurCible, double vitesseDescente,
                    boolean enDescente) {
        this.periode = periode;
        this.pas = pas;
        this.profondeurCible = profondeurCible;
        this.vitesseDescente = vitesseDescente;
        this.enDescente = enDescente;
    }

    @Override
    public void agir(Balise balise) {
        if (enDescente) {
            descendre(balise.getPosition());
            return;
        }
        balise.getDeplacementActuel().deplacer(balise);

        boolean releve = pas % periode == 0; // un releve des le premier pas
        pas++;
        if (!releve) {
            return;
        }
        Memoire memoire = balise.getMemoire();
        for (Instrument instrument : balise.getInstruments()) {
            if (memoire.estPleine()) {
                break;
            }
            memoire.ajouter(instrument.mesurer(balise.creerContexte()));
        }
    }

    private void descendre(Position p) {
        if (p.getAltitude() > profondeurCible) {
            p.setAltitude(Math.max(profondeurCible, p.getAltitude() - vitesseDescente));
        }
        enDescente = p.getAltitude() > profondeurCible;
    }

    @Override
    public Activite suivante(Balise balise) {
        if (balise.getMemoire().estPleine()) {
            return new Remontee(balise.getPosition().getAltitude());
        }
        return this;
    }

    public int getPeriode() {
        return periode;
    }

    public int getPas() {
        return pas;
    }

    public double getProfondeurCible() {
        return profondeurCible;
    }

    public double getVitesseDescente() {
        return vitesseDescente;
    }

    public boolean estEnDescente() {
        return enDescente;
    }
}
