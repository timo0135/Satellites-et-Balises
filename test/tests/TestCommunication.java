package tests;

import model.Position;
import model.Simulation;
import model.activite.Collecte;
import model.activite.Transmission;
import model.balise.Balise;
import model.communication.GestionnaireCommunication;
import model.mesure.MesureTemperature;
import model.satellite.Satellite;

final class TestCommunication {
    private TestCommunication() {
    }

    static void tout() {
        conditions();
        transfertComplet();
        unSeulTransfertParSatellite();
        sortieDePortee();
        suppression();
        cycleEntier();
    }

    private static void conditions() {
        GestionnaireCommunication g = new GestionnaireCommunication(100, 1000);
        Satellite s = new Satellite("S", 950);
        Verif.vrai(g.peutCommuniquer(balise("a", 850, 0), s), "a la limite de portee");
        Verif.vrai(!g.peutCommuniquer(balise("b", 849, 0), s), "hors de portee");
        Verif.vrai(g.peutCommuniquer(balise("c", 10, 0), s), "portee a travers le bord du monde");
        Verif.vrai(!g.peutCommuniquer(balise("d", 950, -1), s), "sous l'eau");
    }

    private static void transfertComplet() {
        Simulation s = Monde.de("creer satellite G longitude 100");
        Balise b = pleine(s, "B", 100, 8);
        s.tick();
        Verif.egal(1, s.getTransferts().size(), "transfert demarre");
        Verif.vrai(!Monde.satellite(s, "G").estDisponible(), "satellite occupe");
        Monde.avancer(s, 2);
        Verif.egal(8, b.getMemoire().taille(), "les donnees restent jusqu'a la fin");
        Verif.egal(75, s.getTransferts().get(0).getProgression(), "progression");
        s.tick();
        Verif.egal(0, s.getTransferts().size(), "8 mesures a 2 par pas : 4 pas");
        Verif.egal(0, b.getMemoire().taille(), "memoire videe");
        Verif.egal(8, Monde.satellite(s, "G").getDonneesRecues().size(), "donnees recues");
        Verif.vrai(Monde.satellite(s, "G").estDisponible(), "satellite libre");
        s.tick();
        Verif.vrai(b.getActivite() instanceof Collecte, "la balise reprend la collecte");
    }

    private static void unSeulTransfertParSatellite() {
        Simulation s = Monde.de("creer satellite G longitude 100");
        pleine(s, "B1", 100, 4);
        pleine(s, "B2", 110, 4);
        s.tick();
        Verif.egal(1, s.getTransferts().size(), "un seul a la fois");
        Verif.egal("B1", s.getTransferts().get(0).getBalise().getId(), "la premiere creee d'abord");
        Monde.avancer(s, 4);
        Verif.egal(8, Monde.satellite(s, "G").getDonneesRecues().size(), "la seconde passe ensuite");
    }

    private static void sortieDePortee() {
        Simulation s = Monde.de("creer satellite S longitude 195 orbite circulaire(10)");
        Balise b = pleine(s, "B", 100, 20);
        s.tick(); // le satellite est en 205 : trop loin
        Verif.egal(0, s.getTransferts().size(), "pas encore a portee");
        Monde.executer(s, "placer S longitude 180");
        s.tick();
        Verif.egal(1, s.getTransferts().size(), "a portee");
        s.tick();
        s.tick();
        Verif.egal(0, s.getTransferts().size(), "interrompu quand le satellite s'eloigne");
        Verif.egal(20, b.getMemoire().taille(), "rien n'est perdu");
        Verif.vrai(Monde.satellite(s, "S").estDisponible(), "satellite libere");
    }

    private static void suppression() {
        Simulation s = Monde.de("creer satellite G longitude 100");
        pleine(s, "B", 100, 20);
        s.tick();
        s.supprimer("B");
        Verif.egal(0, s.getTransferts().size(), "transfert arrete avec la balise");
        Verif.vrai(Monde.satellite(s, "G").estDisponible(), "satellite libere");
    }

    private static void cycleEntier() {
        Simulation s = Monde.de("""
                creer satellite GEO longitude 500
                creer balise B longitude 520 altitude -50 memoire 4
                equiper B thermometre, salinometre
                """);
        Monde.avancer(s, 60);
        Verif.vrai(Monde.satellite(s, "GEO").getDonneesRecues().size() >= 4, "collecte puis transmission");
        Verif.vrai(Monde.balise(s, "B").getPosition().getAltitude() < 0, "la balise est redescendue");
    }

    private static Balise balise(String nom, double longitude, double altitude) {
        return new Balise(nom, longitude, altitude, 20, new model.deplacement.Immobile());
    }

    /** Une balise deja en surface avec n mesures a transmettre. */
    private static Balise pleine(Simulation s, String nom, double longitude, int n) {
        Balise b = balise(nom, longitude, 0);
        for (int i = 0; i < n; i++) {
            b.getMemoire().ajouter(new MesureTemperature(0, new Position(longitude, 0), 10));
        }
        b.changerActivite(new Transmission(-50, 5));
        s.ajouter(b);
        return b;
    }
}
