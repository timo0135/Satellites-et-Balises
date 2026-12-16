package tests;

import model.Simulation;
import model.balise.Balise;
import model.deplacement.Deplacement;
import model.deplacement.Horizontal;
import model.deplacement.Immobile;
import model.deplacement.ProfondeurFixe;
import model.deplacement.Sinusoidal;
import model.deplacement.Vertical;
import model.satellite.Satellite;

final class TestDeplacements {
    private TestDeplacements() {
    }

    static void tout() {
        plusieursEntitesEnsemble();
        vertical();
        sinusoidal();
        profondeurFixe();
        orbites();
        changementEnCoursDeRoute();
    }

    private static void plusieursEntitesEnsemble() {
        Simulation s = new Simulation();
        Satellite rapide = Monde.orbital(s, "S1", 0, 3);
        Satellite lent = Monde.orbital(s, "S2", 100, 1.5);
        Satellite fixe = Monde.geo(s, "G", 500);
        Balise h = Monde.balise(s, "H", 100, -60, 20, new Horizontal(2));
        Balise i = Monde.balise(s, "I", 200, -80, 20, new Immobile());
        Monde.avancer(s, 10);
        Verif.egal(2, s.getBalises().size(), "deux balises");
        Verif.egal(3, s.getSatellites().size(), "trois satellites");
        Verif.proche(30, rapide.getPosition().getLongitude(), "orbite rapide");
        Verif.proche(115, lent.getPosition().getLongitude(), "orbite lente");
        Verif.proche(500, fixe.getPosition().getLongitude(), "geostationnaire");
        Verif.proche(120, h.getPosition().getLongitude(), "horizontal");
        Verif.proche(-60, h.getPosition().getAltitude(), "profondeur gardee");
        Verif.proche(200, i.getPosition().getLongitude(), "immobile");
    }

    private static void vertical() {
        suivre(-30, new Vertical(10, -50, -30), "vertical", -40, -50, -40, -30, -40);
    }

    private static void sinusoidal() {
        Balise b = suivre(-100, new Sinusoidal(1, 40, 4, -100), "sinusoide", -60, -100, -140, -100);
        Verif.proche(4, b.getPosition().getLongitude(), "sinusoide : avance");
    }

    private static void profondeurFixe() {
        suivre(0, new ProfondeurFixe(-50, 20), "profondeur", -20, -40, -50, -50);
    }

    /** Verifie l'altitude d'une balise apres chacun des premiers pas. */
    private static Balise suivre(double depart, Deplacement deplacement, String nom,
                                 double... altitudes) {
        Simulation s = new Simulation();
        Balise b = Monde.balise(s, "B", 0, depart, 20, deplacement);
        for (int i = 0; i < altitudes.length; i++) {
            s.tick();
            Verif.proche(altitudes[i], b.getPosition().getAltitude(), nom + ", pas " + (i + 1));
        }
        return b;
    }

    private static void orbites() {
        Simulation s = new Simulation();
        Satellite satellite = Monde.orbital(s, "S", 999, 3);
        s.tick();
        Verif.proche(2, satellite.getPosition().getLongitude(), "le monde est circulaire");
        Verif.refuse(IllegalArgumentException.class,
                () -> new model.satellite.OrbiteCirculaire(1000, -1), "orbite a l'envers");
    }

    private static void changementEnCoursDeRoute() {
        Simulation s = new Simulation();
        Balise b = Monde.balise(s, "B", 0, -60, 20, new Horizontal(2));
        Monde.avancer(s, 5);
        b.changerDeplacement(new Immobile());
        Monde.avancer(s, 5);
        Verif.proche(10, b.getPosition().getLongitude(), "nouveau deplacement pris en compte");
        s.supprimer("B");
        Verif.egal(0, s.getEntites().size(), "suppression en cours de simulation");
    }
}
