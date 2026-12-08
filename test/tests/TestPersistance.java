package tests;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import model.Simulation;
import persistance.Archiviste;
import persistance.MementoSimulation;
import persistance.Sauvegarde;

/** Contient aussi le « second lancement » utilise par le test d'arret complet. */
public final class TestPersistance {
    private static final String SCENARIO = """
            creer satellite S longitude 0 altitude 220 orbite circulaire(3)
            creer satellite GEO longitude 750
            creer balise V longitude 100 altitude -30 memoire 12 deplacement vertical(2, -250, -30)
            equiper V thermometre, salinometre
            creer balise W longitude 300 altitude -120 memoire 6 deplacement sinusoidal(1, 40, 60, -120)
            equiper W courantometre, turbidite
            creer balise G longitude 740 altitude -40 memoire 16 deplacement profondeur(-40, 3)
            equiper G thermometre
            creer balise H longitude 500 altitude -60 deplacement horizontal(1)
            """;

    private TestPersistance() {
    }

    static void tout() throws Exception {
        repriseATousLesInstants();
        arretComplet();
        fichiersInvalides();
    }

    private static void repriseATousLesInstants() {
        Simulation temoin = Monde.de(SCENARIO);
        boolean transfertVu = false;
        for (int t = 0; t < 400; t++) {
            Archiviste archiviste = new Archiviste();
            Simulation reprise = archiviste.restaurer(etat(temoin));
            transfertVu |= !reprise.getTransferts().isEmpty();
            Simulation copie = archiviste.restaurer(etat(temoin));
            Monde.avancer(copie, 1);
            temoin.tick();
            if (!etat(temoin).equals(etat(copie))) {
                Verif.vrai(false, "la reprise a t=" + t + " ne donne pas la meme suite");
                return;
            }
        }
        Verif.vrai(true, "400 reprises identiques");
        Verif.vrai(transfertVu, "au moins une reprise pendant un transfert");
    }

    /** Sauvegarde ici, reprise dans une autre machine virtuelle. */
    private static void arretComplet() throws Exception {
        Path dossier = Files.createTempDirectory("balises");
        Path depart = dossier.resolve("depart" + Sauvegarde.EXTENSION);
        Path arrivee = dossier.resolve("arrivee" + Sauvegarde.EXTENSION);
        Simulation temoin = Monde.de(SCENARIO);
        Monde.avancer(temoin, 120);
        new Sauvegarde().ecrire(
                new Archiviste().capturer(temoin, Map.of("V", 0xFF0000)), depart);

        Process autre = new ProcessBuilder(
                Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-cp", System.getProperty("java.class.path"),
                TestPersistance.class.getName(), depart.toString(), arrivee.toString())
                .inheritIO().start();
        Verif.egal(0, autre.waitFor(), "le second lancement se termine bien");

        Monde.avancer(temoin, 80);
        MementoSimulation obtenu = new Sauvegarde().lire(arrivee);
        Verif.egal(new Archiviste().capturer(temoin, Map.of("V", 0xFF0000)), obtenu,
                "meme etat qu'une simulation jamais arretee");
        Files.delete(depart);
        Files.delete(arrivee);
        Files.delete(dossier);
    }

    /** Second lancement : reprend, avance de 80 pas, enregistre. */
    public static void main(String[] args) throws IOException {
        MementoSimulation memento = new Sauvegarde().lire(Path.of(args[0]));
        Simulation simulation = new Archiviste().restaurer(memento);
        Monde.avancer(simulation, 80);
        new Sauvegarde().ecrire(
                new Archiviste().capturer(simulation, memento.couleurs()), Path.of(args[1]));
    }

    private static void fichiersInvalides() throws IOException {
        Path faux = Files.createTempFile("faux", Sauvegarde.EXTENSION);
        Files.writeString(faux, "bonjour");
        Verif.refuse(IOException.class, () -> new Sauvegarde().lire(faux), "fichier texte");
        Files.delete(faux);
    }

    private static MementoSimulation etat(Simulation simulation) {
        return new Archiviste().capturer(simulation, Map.of());
    }
}
