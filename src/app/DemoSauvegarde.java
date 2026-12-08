package app;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;

import model.Simulation;
import model.balise.Balise;
import model.communication.Transfert;
import model.satellite.Satellite;
import persistance.Archiviste;
import persistance.Sauvegarde;

/**
 * Demonstration de la reprise, en deux lancements separes de la machine
 * virtuelle : « sauver » avance jusqu'a un transfert en cours, enregistre et
 * quitte ; « reprendre » relit le fichier et poursuit la simulation.
 */
public class DemoSauvegarde {
    private static final int PAS_APRES_REPRISE = 100;

    public static void main(String[] args) throws IOException {
        String action = args.length > 0 ? args[0] : "";
        Path fichier = Path.of(args.length > 1 ? args[1] : "demo" + Sauvegarde.EXTENSION);
        switch (action) {
            case "sauver" -> sauver(fichier);
            case "reprendre" -> reprendre(fichier);
            default -> System.out.println("usage : DemoSauvegarde sauver|reprendre [fichier]");
        }
    }

    private static void sauver(Path fichier) throws IOException {
        Simulation simulation = Main.creerSimulation();
        // au moins 100 pas, puis jusqu'a ce qu'un transfert soit a mi-chemin
        while (simulation.getTempsCourant() < 100
                || simulation.getTransferts().stream().noneMatch(t -> t.getPasEcoules() >= 2)) {
            simulation.tick();
        }
        new Sauvegarde().ecrire(new Archiviste().capturer(simulation, Map.of()), fichier);
        decrire("Etat enregistre dans " + fichier, simulation);
    }

    private static void reprendre(Path fichier) throws IOException {
        Simulation simulation = new Archiviste().restaurer(new Sauvegarde().lire(fichier));
        decrire("Etat relu depuis " + fichier, simulation);
        for (int i = 0; i < PAS_APRES_REPRISE; i++) {
            simulation.tick();
        }
        decrire("Apres " + PAS_APRES_REPRISE + " pas de plus", simulation);
    }

    private static void decrire(String titre, Simulation simulation) {
        System.out.println("== " + titre + " (t=" + simulation.getTempsCourant() + ") ==");
        for (Satellite s : simulation.getSatellites()) {
            System.out.printf("  %-4s longitude %6.1f  %s  %d mesure(s) recue(s)%n", s.getId(),
                    s.getPosition().getLongitude(),
                    s.estDisponible() ? "disponible" : "occupe    ", s.getDonneesRecues().size());
        }
        for (Balise b : simulation.getBalises()) {
            System.out.printf("  %-4s (%6.1f, %6.1f)  %-12s memoire %d/%d%n", b.getId(),
                    b.getPosition().getLongitude(), b.getPosition().getAltitude(),
                    b.getActivite().getClass().getSimpleName(),
                    b.getMemoire().taille(), b.getMemoire().getCapacite());
        }
        for (Transfert t : simulation.getTransferts()) {
            System.out.println("  transfert " + t.getBalise().getId() + " -> "
                    + t.getSatellite().getId() + " : " + t.getProgression() + " %");
        }
    }
}
