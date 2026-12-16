package tests;

import model.Simulation;
import model.balise.Balise;
import model.deplacement.Deplacement;
import model.instrument.Instrument;
import model.satellite.OrbiteCirculaire;
import model.satellite.Satellite;

/** Raccourcis pour construire et faire avancer les simulations des tests. */
final class Monde {
    private Monde() {
    }

    /** Ajoute un satellite geostationnaire. */
    static Satellite geo(Simulation simulation, String nom, double longitude) {
        Satellite satellite = new Satellite(nom, longitude);
        simulation.ajouter(satellite);
        return satellite;
    }

    /** Ajoute un satellite en orbite circulaire. */
    static Satellite orbital(Simulation simulation, String nom, double longitude, double vitesse) {
        Satellite satellite = new Satellite(nom, longitude, Satellite.ALTITUDE_PAR_DEFAUT,
                new OrbiteCirculaire(1000, vitesse));
        simulation.ajouter(satellite);
        return satellite;
    }

    static Balise balise(Simulation simulation, String nom, double longitude, double altitude,
                         int memoire, Deplacement deplacement, Instrument... instruments) {
        Balise balise = new Balise(nom, longitude, altitude, memoire, deplacement);
        for (Instrument instrument : instruments) {
            balise.equiper(instrument);
        }
        simulation.ajouter(balise);
        return balise;
    }

    static void avancer(Simulation simulation, int pas) {
        for (int i = 0; i < pas; i++) {
            simulation.tick();
        }
    }
}
