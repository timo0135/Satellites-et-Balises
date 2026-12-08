package tests;

import model.Simulation;
import model.balise.Balise;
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

        Monde.executer(s, """
                creer satellite GEO longitude 500
                creer balise B longitude 500 altitude -10 memoire 2
                equiper B thermometre, salinometre
                avancer 10
                """);
        Verif.egal(2, vue.getComponentCount(), "une vue par entite");
        Verif.vrai(log.getContenu().contains("Collecte -> Remontee"), "journal : activite");
        Verif.vrai(log.getContenu().contains("transfert terminé"), "journal : transfert");
        Monde.executer(s, "supprimer B");
        Verif.egal(1, vue.getComponentCount(), "la vue disparait avec l'entite");
    }
}
