package tests;

import langage.Analyseur;
import langage.Interpreteur;
import model.Simulation;
import model.balise.Balise;
import model.satellite.Satellite;

/** Raccourcis pour construire et faire avancer les simulations des tests. */
final class Monde {
    private Monde() {
    }

    static Simulation de(String programme) {
        Simulation simulation = new Simulation();
        executer(simulation, programme);
        return simulation;
    }

    static void executer(Simulation simulation, String programme) {
        new Analyseur().analyser(programme).accepter(new Interpreteur(simulation));
    }

    static void avancer(Simulation simulation, int pas) {
        for (int i = 0; i < pas; i++) {
            simulation.tick();
        }
    }

    static Balise balise(Simulation simulation, String nom) {
        return (Balise) simulation.getEntite(nom);
    }

    static Satellite satellite(Simulation simulation, String nom) {
        return (Satellite) simulation.getEntite(nom);
    }
}
