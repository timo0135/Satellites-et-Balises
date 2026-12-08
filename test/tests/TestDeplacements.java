package tests;

import model.Simulation;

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
        Simulation s = Monde.de("""
                creer satellite S1 longitude 0 orbite circulaire(3)
                creer satellite S2 longitude 100 orbite circulaire(1.5)
                creer satellite G longitude 500
                creer balise H longitude 100 altitude -60 deplacement horizontal(2)
                creer balise I longitude 200 altitude -80
                """);
        Monde.avancer(s, 10);
        Verif.egal(2, s.getBalises().size(), "deux balises");
        Verif.egal(3, s.getSatellites().size(), "trois satellites");
        Verif.proche(30, Monde.satellite(s, "S1").getPosition().getLongitude(), "orbite rapide");
        Verif.proche(115, Monde.satellite(s, "S2").getPosition().getLongitude(), "orbite lente");
        Verif.proche(500, Monde.satellite(s, "G").getPosition().getLongitude(), "geostationnaire");
        Verif.proche(120, Monde.balise(s, "H").getPosition().getLongitude(), "horizontal");
        Verif.proche(-60, Monde.balise(s, "H").getPosition().getAltitude(), "profondeur gardee");
        Verif.proche(200, Monde.balise(s, "I").getPosition().getLongitude(), "immobile");
    }

    private static void vertical() {
        Simulation s = Monde.de("creer balise V altitude -30 deplacement vertical(10, -50, -30)");
        double[] attendu = {-40, -50, -40, -30, -40};
        for (int i = 0; i < attendu.length; i++) {
            s.tick();
            Verif.proche(attendu[i], Monde.balise(s, "V").getPosition().getAltitude(), "vertical, pas " + (i + 1));
        }
    }

    private static void sinusoidal() {
        Simulation s = Monde.de("creer balise W altitude -100 deplacement sinusoidal(1, 40, 4, -100)");
        double[] attendu = {-60, -100, -140, -100};
        for (int i = 0; i < attendu.length; i++) {
            s.tick();
            Verif.proche(attendu[i], Monde.balise(s, "W").getPosition().getAltitude(), "sinusoide, pas " + (i + 1));
        }
        Verif.proche(4, Monde.balise(s, "W").getPosition().getLongitude(), "sinusoide : avance");
    }

    private static void profondeurFixe() {
        Simulation s = Monde.de("creer balise P deplacement profondeur(-50, 20)");
        double[] attendu = {-20, -40, -50, -50};
        for (int i = 0; i < attendu.length; i++) {
            s.tick();
            Verif.proche(attendu[i], Monde.balise(s, "P").getPosition().getAltitude(), "profondeur, pas " + (i + 1));
        }
    }

    private static void orbites() {
        Simulation s = Monde.de("creer satellite S longitude 999 orbite circulaire(3)");
        s.tick();
        Verif.proche(2, Monde.satellite(s, "S").getPosition().getLongitude(), "le monde est circulaire");
        Verif.refuse(IllegalArgumentException.class,
                () -> new model.satellite.OrbiteCirculaire(1000, -1), "orbite a l'envers");
    }

    private static void changementEnCoursDeRoute() {
        Simulation s = Monde.de("creer balise B altitude -60 deplacement horizontal(2)");
        Monde.avancer(s, 5);
        Monde.executer(s, "changer B deplacement immobile");
        Monde.avancer(s, 5);
        Verif.proche(10, Monde.balise(s, "B").getPosition().getLongitude(), "nouveau deplacement pris en compte");
    }
}
