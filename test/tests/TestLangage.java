package tests;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import langage.Afficheur;
import langage.Analyseur;
import langage.ErreurLangage;
import langage.Interpreteur;
import langage.Registre;
import langage.ast.Programme;
import model.Simulation;
import model.activite.Remontee;
import model.instrument.Thermometre;

final class TestLangage {
    private TestLangage() {
    }

    static void tout() throws IOException {
        creationEtModification();
        erreurs();
        extension();
        exemples();
    }

    private static void creationEtModification() {
        Simulation s = Monde.de("""
                creer satellite S longitude 10 orbite circulaire(3)
                creer balise B memoire 8 altitude -60 longitude 100
                equiper B thermometre, salinometre
                """);
        Verif.egal(2, s.getEntites().size(), "creation");
        Monde.executer(s, """
                desequiper B salinometre
                changer S orbite geostationnaire
                placer B altitude -90
                remonter B
                """);
        Verif.egal(1, Monde.balise(s, "B").getInstruments().size(), "desequiper");
        Verif.proche(-90, Monde.balise(s, "B").getPosition().getAltitude(), "placer");
        Verif.vrai(Monde.balise(s, "B").getActivite() instanceof Remontee, "remonter");
        Monde.executer(s, "repeter 3 { repeter 2 { avancer 5 } }");
        Verif.egal(30, s.getTempsCourant(), "repetitions imbriquees");
        Monde.executer(s, "supprimer B");
        Verif.egal(1, s.getEntites().size(), "supprimer");
        Monde.executer(s, "vider");
        Verif.egal(0, s.getEntites().size(), "vider");
    }

    private static void erreurs() {
        erreurLigne("creer balise B\ncreer balise", 2);
        erreurLigne("\n\nsupprimer X", 3);
        erreurLigne("avancer 1.5", 1);
        erreurLigne("creer balise B altitude 5", 1);
        erreurLigne("creer balise B memoire 0", 1);
        erreurLigne("creer balise B deplacement zigzag", 1);
        erreurLigne("creer satellite S\nequiper S thermometre", 2);
        erreurLigne("creer balise B\ncreer balise B", 2);

        Simulation s = new Simulation();
        Verif.refuse(ErreurLangage.class,
                () -> Monde.executer(s, "creer balise A\ncreer balise"), "faute de syntaxe");
        Verif.egal(0, s.getEntites().size(), "faute de syntaxe : rien n'est execute");
    }

    private static void erreurLigne(String programme, int ligne) {
        try {
            Monde.de(programme);
            Verif.vrai(false, "erreur attendue : " + programme);
        } catch (ErreurLangage e) {
            Verif.egal(ligne, e.getLigne(), "ligne de l'erreur : " + e.getMessage());
        }
    }

    private static void extension() {
        Registre registre = new Registre();
        registre.enregistrerInstrument("sonde", Thermometre::new);
        Simulation s = new Simulation();
        new Analyseur().analyser("creer balise A\nequiper A sonde")
                .accepter(new Interpreteur(s, registre, (e, c) -> { }));
        Verif.egal(1, Monde.balise(s, "A").getInstruments().size(), "nouveau nom sans changer la grammaire");
    }

    private static void exemples() throws IOException {
        List<Path> fichiers;
        try (Stream<Path> liste = Files.list(Path.of("exemples"))) {
            fichiers = liste.sorted().toList();
        }
        Verif.vrai(fichiers.size() >= 4, "programmes d'exemple presents");
        for (Path fichier : fichiers) {
            Programme programme = new Analyseur().analyser(Files.readString(fichier));
            String texte = Afficheur.ecrire(programme);
            Verif.egal(texte, Afficheur.ecrire(new Analyseur().analyser(texte)),
                    fichier + " : texte -> arbre -> texte");
            programme.accepter(new Interpreteur(new Simulation()));
        }
    }
}
