package app;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.SwingUtilities;

import langage.Analyseur;
import langage.Interpreteur;
import langage.Personnalisation;
import langage.Registre;
import model.Entite;
import model.Simulation;
import model.balise.Balise;
import model.communication.GestionnaireCommunication;
import model.deplacement.Deplacement;
import model.deplacement.Horizontal;
import model.deplacement.Immobile;
import model.deplacement.ProfondeurFixe;
import model.deplacement.Sinusoidal;
import model.deplacement.Vertical;
import model.instrument.CapteurTurbidite;
import model.instrument.Courantometre;
import model.instrument.Instrument;
import model.instrument.Salinometre;
import model.instrument.Thermometre;
import model.satellite.Geostationnaire;
import model.satellite.OrbiteCirculaire;
import model.satellite.Satellite;
import persistance.Archiviste;
import persistance.MementoSimulation;
import persistance.Sauvegarde;
import vue.FenetreSimulation;
import vue.Repere;

public class Main {
    private static final double LARGEUR_MONDE = 1000;

    /**
     * Sans argument : la demonstration. Avec un fichier « .sauvegarde » : la
     * simulation reprend, en pause. Avec un autre fichier : elle est construite
     * par le programme de commandes qu'il contient.
     */
    public static void main(String[] args) throws IOException {
        if (args.length > 0 && args[0].endsWith(Sauvegarde.EXTENSION)) {
            MementoSimulation memento = new Sauvegarde().lire(Path.of(args[0]));
            ouvrir(new Archiviste().restaurer(memento), memento.couleurs(), false);
            return;
        }
        Map<Entite, Integer> choisies = new LinkedHashMap<>();
        Simulation depart = args.length == 0 ? creerSimulation()
                : charger(Path.of(args[0]), choisies::put);
        Map<String, Integer> couleurs = new LinkedHashMap<>();
        choisies.forEach((entite, rvb) -> {
            if (rvb != null && depart.getEntite(entite.getId()) == entite) {
                couleurs.put(entite.getId(), rvb);
            }
        });
        ouvrir(depart, couleurs, true);
    }

    private static void ouvrir(Simulation simulation, Map<String, Integer> couleurs,
                               boolean enMarche) {
        SwingUtilities.invokeLater(() -> {
            Repere repere = new Repere(LARGEUR_MONDE, -300, 300, 1000, 600);
            new FenetreSimulation(simulation, repere, couleurs, enMarche).ouvrir();
        });
    }

    static Simulation charger(Path fichier) throws IOException {
        return charger(fichier, (entite, rvb) -> { });
    }

    private static Simulation charger(Path fichier, Personnalisation personnalisation)
            throws IOException {
        Simulation simulation = new Simulation(new GestionnaireCommunication(100, LARGEUR_MONDE));
        new Analyseur().analyser(Files.readString(fichier))
                .accepter(new Interpreteur(simulation, new Registre(), personnalisation));
        return simulation;
    }

    static Simulation creerSimulation() {
        // portee de communication : 100 de part et d'autre de chaque satellite
        Simulation simulation = new Simulation(new GestionnaireCommunication(100, LARGEUR_MONDE));

        simulation.ajouter(new Satellite("S1", 0, 220, new OrbiteCirculaire(LARGEUR_MONDE, 3)));
        simulation.ajouter(new Satellite("S2", 500, 140, new OrbiteCirculaire(LARGEUR_MONDE, 1.5)));
        simulation.ajouter(new Satellite("GEO", 750, 260, new Geostationnaire()));

        // Des balises equipees differemment, avec des memoires de tailles
        // differentes : elles ne sont pas pleines (donc ne remontent) en meme temps.
        simulation.ajouter(balise("B1", 100, -60, 20, new Horizontal(0.8),
                new Thermometre(), new Salinometre()));
        simulation.ajouter(balise("B2", 300, -30, 30, new Vertical(2, -250, -30),
                new Thermometre(), new Courantometre(), new CapteurTurbidite()));
        simulation.ajouter(balise("B3", 500, -120, 12, new Sinusoidal(1.2, 40, 60, -120),
                new Courantometre()));
        // sous le satellite geostationnaire : elle transmet des qu'elle est en surface
        simulation.ajouter(balise("B4", 700, -200, 40, new Immobile(),
                new Thermometre(), new Salinometre(), new Courantometre(), new CapteurTurbidite()));
        simulation.ajouter(balise("B5", 850, 0, 16, new ProfondeurFixe(-220, 3),
                new Salinometre(), new Thermometre()));
        // sans instrument : rien a collecter, elle n'est jamais pleine
        simulation.ajouter(balise("B6", 950, -150, 10, new Horizontal(-1.5)));

        return simulation;
    }

    private static Balise balise(String id, double longitude, double altitude, int capacite,
                                 Deplacement deplacement, Instrument... instruments) {
        Balise balise = new Balise(id, longitude, altitude, capacite, deplacement);
        for (Instrument instrument : instruments) {
            balise.equiper(instrument);
        }
        return balise;
    }
}
