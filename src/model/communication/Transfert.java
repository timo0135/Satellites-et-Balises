package model.communication;

import model.balise.Balise;
import model.satellite.Satellite;

public class Transfert {
    /** Nombre de mesures transferees par pas de temps. */
    public static final int DEBIT = 2;

    private final Balise balise;
    private final Satellite satellite;
    private final int nombreMesures;
    private final int pasNecessaires;
    private int pasEcoules;
    private EtatTransfert etat = EtatTransfert.EN_ATTENTE;

    public Transfert(Balise balise, Satellite satellite) {
        this.balise = balise;
        this.satellite = satellite;
        this.nombreMesures = balise.getMemoire().taille();
        this.pasNecessaires = pasNecessaires(nombreMesures);
        satellite.setDisponible(false);
    }

    /**
     * Reconstruit un transfert en cours. La disponibilite du satellite n'est
     * pas modifiee : elle est restauree avec le satellite.
     */
    public Transfert(Balise balise, Satellite satellite, int nombreMesures, int pasEcoules,
                     EtatTransfert etat) {
        this.balise = balise;
        this.satellite = satellite;
        this.nombreMesures = nombreMesures;
        this.pasNecessaires = pasNecessaires(nombreMesures);
        this.pasEcoules = pasEcoules;
        this.etat = etat;
    }

    private static int pasNecessaires(int nombreMesures) {
        return Math.max(1, (nombreMesures + DEBIT - 1) / DEBIT);
    }

    public void avancer() {
        if (etat == EtatTransfert.TERMINE) {
            return;
        }
        etat = EtatTransfert.EN_COURS;
        pasEcoules++;
        if (pasEcoules >= pasNecessaires) {
            satellite.recevoir(balise.getMemoire().vider());
            satellite.setDisponible(true);
            etat = EtatTransfert.TERMINE;
        }
    }

    public void interrompre() {
        if (etat != EtatTransfert.TERMINE) {
            satellite.setDisponible(true);
        }
    }

    public boolean estTermine() {
        return etat == EtatTransfert.TERMINE;
    }

    public Balise getBalise() {
        return balise;
    }

    public Satellite getSatellite() {
        return satellite;
    }

    public EtatTransfert getEtat() {
        return etat;
    }

    public int getNombreMesures() {
        return nombreMesures;
    }

    public int getPasEcoules() {
        return pasEcoules;
    }

    /** Avancement en pourcentage. */
    public int getProgression() {
        return Math.min(100, 100 * pasEcoules / pasNecessaires);
    }
}
