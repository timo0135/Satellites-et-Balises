package app;

import java.util.List;

import langage.Afficheur;
import langage.Interpreteur;
import langage.ast.Avancer;
import langage.ast.CreerBalise;
import langage.ast.CreerSatellite;
import langage.ast.Equiper;
import langage.ast.Programme;
import langage.ast.Repeter;
import langage.ast.Specification;
import model.Simulation;

/**
 * La representation abstraite eprouvee sans aucune syntaxe : le programme est
 * construit en Java, affiche par un visiteur, puis execute par un autre.
 */
public class ExempleAbstrait {

    public static void main(String[] args) {
        Programme programme = new Programme(List.of(
                new CreerSatellite(0, "GEO", 100.0, null, null),
                new CreerBalise(0, "B1", 120.0, -50.0, 6,
                        new Specification("horizontal", List.of(0.5))),
                new Equiper(0, "B1", List.of("thermometre", "salinometre")),
                new Repeter(0, 3, List.of(new Avancer(0, 40)))));

        System.out.print(Afficheur.ecrire(programme));

        Simulation simulation = new Simulation();
        programme.accepter(new Interpreteur(simulation));
        System.out.println("-> t=" + simulation.getTempsCourant() + ", mesures recues par GEO : "
                + simulation.getSatellites().get(0).getDonneesRecues().size());
    }
}
