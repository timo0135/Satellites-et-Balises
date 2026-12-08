package langage;

import java.util.List;
import java.util.stream.Collectors;

import langage.ast.Avancer;
import langage.ast.ChangerDeplacement;
import langage.ast.ChangerOrbite;
import langage.ast.Colorer;
import langage.ast.CreerBalise;
import langage.ast.CreerSatellite;
import langage.ast.Desequiper;
import langage.ast.Equiper;
import langage.ast.Placer;
import langage.ast.Programme;
import langage.ast.Remonter;
import langage.ast.Repeter;
import langage.ast.Specification;
import langage.ast.Supprimer;
import langage.ast.Vider;
import langage.ast.Visiteur;

/**
 * Second visiteur : reecrit une representation abstraite en syntaxe concrete.
 * Il montre qu'on ajoute une operation sans modifier les noeuds.
 */
public class Afficheur extends Visiteur {
    private final StringBuilder texte = new StringBuilder();
    private String retrait = "";

    public static String ecrire(Programme programme) {
        Afficheur afficheur = new Afficheur();
        programme.accepter(afficheur);
        return afficheur.texte.toString();
    }

    @Override
    public void visiterProgramme(Programme p) {
        p.instructions().forEach(i -> i.accepter(this));
    }

    @Override
    public void visiterCreerSatellite(CreerSatellite i) {
        ligne("creer satellite " + i.nom() + coordonnees(i.longitude(), i.altitude())
                + (i.orbite() == null ? "" : " orbite " + specification(i.orbite())));
    }

    @Override
    public void visiterCreerBalise(CreerBalise i) {
        ligne("creer balise " + i.nom() + coordonnees(i.longitude(), i.altitude())
                + (i.memoire() == null ? "" : " memoire " + i.memoire())
                + (i.deplacement() == null ? "" : " deplacement " + specification(i.deplacement())));
    }

    @Override
    public void visiterSupprimer(Supprimer i) {
        ligne("supprimer " + i.nom());
    }

    @Override
    public void visiterVider(Vider i) {
        ligne("vider");
    }

    @Override
    public void visiterEquiper(Equiper i) {
        ligne("equiper " + i.nom() + " " + String.join(", ", i.instruments()));
    }

    @Override
    public void visiterDesequiper(Desequiper i) {
        ligne("desequiper " + i.nom() + " " + String.join(", ", i.instruments()));
    }

    @Override
    public void visiterChangerDeplacement(ChangerDeplacement i) {
        ligne("changer " + i.nom() + " deplacement " + specification(i.deplacement()));
    }

    @Override
    public void visiterChangerOrbite(ChangerOrbite i) {
        ligne("changer " + i.nom() + " orbite " + specification(i.orbite()));
    }

    @Override
    public void visiterPlacer(Placer i) {
        ligne("placer " + i.nom() + coordonnees(i.longitude(), i.altitude()));
    }

    @Override
    public void visiterRemonter(Remonter i) {
        ligne("remonter " + i.nom());
    }

    @Override
    public void visiterColorer(Colorer i) {
        ligne("colorer " + i.nom() + " " + i.couleur());
    }

    @Override
    public void visiterAvancer(Avancer i) {
        ligne("avancer " + i.pas());
    }

    @Override
    public void visiterRepeter(Repeter i) {
        ligne("repeter " + i.fois() + " {");
        String avant = retrait;
        retrait += "    ";
        i.corps().forEach(n -> n.accepter(this));
        retrait = avant;
        ligne("}");
    }

    private void ligne(String contenu) {
        texte.append(retrait).append(contenu).append('\n');
    }

    private static String coordonnees(Double longitude, Double altitude) {
        return (longitude == null ? "" : " longitude " + nombre(longitude))
                + (altitude == null ? "" : " altitude " + nombre(altitude));
    }

    private static String specification(Specification s) {
        List<Double> a = s.arguments();
        return a.isEmpty() ? s.nom() : s.nom() + "("
                + a.stream().map(Afficheur::nombre).collect(Collectors.joining(", ")) + ")";
    }

    private static String nombre(double valeur) {
        return valeur == Math.rint(valeur) ? String.valueOf((long) valeur) : String.valueOf(valeur);
    }
}
