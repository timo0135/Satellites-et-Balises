package tests;

import model.Simulation;
import model.balise.Balise;
import model.deplacement.Immobile;
import model.instrument.Salinometre;
import model.instrument.Thermometre;
import model.satellite.Satellite;
import vue.Repere;
import vue.VueBalise;
import vue.VueLog;
import vue.VueSatellite;
import vue.VueSimulation;

/** Les vues suivent le modele a travers les evenements (sans ouvrir de fenetre). */
final class TestVues {
    private TestVues() {
    }

    static void tout() {
        Simulation s = new Simulation();
        VueSimulation vue = new VueSimulation(new Repere(1000, -300, 300, 1000, 600));
        vue.enregistrer(Satellite.class, x -> new VueSatellite(x, 100));
        vue.enregistrer(Balise.class, VueBalise::new);
        vue.suivre(s);
        VueLog log = new VueLog(320, 360);
        log.suivre(s);

        Monde.geo(s, "GEO", 500);
        Monde.balise(s, "B", 500, -10, 2, new Immobile(), new Thermometre(), new Salinometre());
        Monde.avancer(s, 10);
        Verif.egal(2, vue.getComponentCount(), "une vue par entite");
        Verif.vrai(log.getContenu().contains("Collecte -> Remontee"), "journal : activite");
        Verif.vrai(log.getContenu().contains("transfert terminé"), "journal : transfert");
        s.supprimer("B");
        Verif.egal(1, vue.getComponentCount(), "la vue disparait avec l'entite");
    }
}
