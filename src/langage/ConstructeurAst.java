package langage;

import java.util.ArrayList;
import java.util.List;

import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.TerminalNode;

import langage.antlr.CommandesBaseVisitor;
import langage.antlr.CommandesParser;
import langage.ast.Avancer;
import langage.ast.ChangerDeplacement;
import langage.ast.ChangerOrbite;
import langage.ast.Colorer;
import langage.ast.CreerBalise;
import langage.ast.CreerSatellite;
import langage.ast.Desequiper;
import langage.ast.Equiper;
import langage.ast.Instruction;
import langage.ast.Placer;
import langage.ast.Programme;
import langage.ast.Remonter;
import langage.ast.Repeter;
import langage.ast.Specification;
import langage.ast.Supprimer;
import langage.ast.Vider;

/**
 * Traduit l'arbre d'ANTLR (syntaxe concrete) en representation abstraite. C'est
 * le seul endroit, avec {@link Analyseur}, qui depend d'ANTLR.
 */
class ConstructeurAst extends CommandesBaseVisitor<Instruction> {

    Programme programme(CommandesParser.ProgrammeContext ctx) {
        return new Programme(instructions(ctx.instruction()));
    }

    private List<Instruction> instructions(List<CommandesParser.InstructionContext> contextes) {
        return contextes.stream().map(this::visit).toList();
    }

    @Override
    public Instruction visitCreerSatellite(CommandesParser.CreerSatelliteContext ctx) {
        Coordonnees c = new Coordonnees();
        Specification orbite = null;
        for (CommandesParser.ParamSatelliteContext p : ctx.paramSatellite()) {
            if (p.coordonnee() != null) {
                c.lire(p.coordonnee());
            } else {
                orbite = unique(orbite, specification(p.specification()), "orbite", p.getStart());
            }
        }
        return new CreerSatellite(ligne(ctx.getStart()), ctx.nom.getText(),
                c.longitude, c.altitude, orbite);
    }

    @Override
    public Instruction visitCreerBalise(CommandesParser.CreerBaliseContext ctx) {
        Coordonnees c = new Coordonnees();
        Integer memoire = null;
        Specification deplacement = null;
        for (CommandesParser.ParamBaliseContext p : ctx.paramBalise()) {
            if (p.coordonnee() != null) {
                c.lire(p.coordonnee());
            } else if (p.specification() != null) {
                deplacement = unique(deplacement, specification(p.specification()),
                        "deplacement", p.getStart());
            } else {
                memoire = unique(memoire, entier(p.NOMBRE()), "memoire", p.getStart());
            }
        }
        return new CreerBalise(ligne(ctx.getStart()), ctx.nom.getText(),
                c.longitude, c.altitude, memoire, deplacement);
    }

    @Override
    public Instruction visitSupprimer(CommandesParser.SupprimerContext ctx) {
        return new Supprimer(ligne(ctx.getStart()), ctx.nom.getText());
    }

    @Override
    public Instruction visitVider(CommandesParser.ViderContext ctx) {
        return new Vider(ligne(ctx.getStart()));
    }

    @Override
    public Instruction visitEquiper(CommandesParser.EquiperContext ctx) {
        return new Equiper(ligne(ctx.getStart()), ctx.nom.getText(), textes(ctx.instruments));
    }

    @Override
    public Instruction visitDesequiper(CommandesParser.DesequiperContext ctx) {
        return new Desequiper(ligne(ctx.getStart()), ctx.nom.getText(), textes(ctx.instruments));
    }

    @Override
    public Instruction visitChangerDeplacement(CommandesParser.ChangerDeplacementContext ctx) {
        return new ChangerDeplacement(ligne(ctx.getStart()), ctx.nom.getText(),
                specification(ctx.specification()));
    }

    @Override
    public Instruction visitChangerOrbite(CommandesParser.ChangerOrbiteContext ctx) {
        return new ChangerOrbite(ligne(ctx.getStart()), ctx.nom.getText(),
                specification(ctx.specification()));
    }

    @Override
    public Instruction visitPlacer(CommandesParser.PlacerContext ctx) {
        Coordonnees c = new Coordonnees();
        ctx.coordonnee().forEach(c::lire);
        return new Placer(ligne(ctx.getStart()), ctx.nom.getText(), c.longitude, c.altitude);
    }

    @Override
    public Instruction visitRemonter(CommandesParser.RemonterContext ctx) {
        return new Remonter(ligne(ctx.getStart()), ctx.nom.getText());
    }

    @Override
    public Instruction visitColorer(CommandesParser.ColorerContext ctx) {
        return new Colorer(ligne(ctx.getStart()), ctx.nom.getText(), ctx.couleur.getText());
    }

    @Override
    public Instruction visitAvancer(CommandesParser.AvancerContext ctx) {
        return new Avancer(ligne(ctx.getStart()), entier(ctx.NOMBRE()));
    }

    @Override
    public Instruction visitRepeter(CommandesParser.RepeterContext ctx) {
        return new Repeter(ligne(ctx.getStart()), entier(ctx.NOMBRE()),
                instructions(ctx.instruction()));
    }

    private static Specification specification(CommandesParser.SpecificationContext ctx) {
        List<Double> arguments = new ArrayList<>();
        for (TerminalNode n : ctx.NOMBRE()) {
            arguments.add(Double.valueOf(n.getText()));
        }
        return new Specification(ctx.ID().getText(), List.copyOf(arguments));
    }

    private static List<String> textes(List<Token> jetons) {
        return jetons.stream().map(Token::getText).toList();
    }

    private static int ligne(Token jeton) {
        return jeton.getLine();
    }

    private static int entier(TerminalNode n) {
        try {
            return Integer.parseInt(n.getText());
        } catch (NumberFormatException e) {
            throw new ErreurLangage(ligne(n.getSymbol()), "nombre entier attendu : " + n.getText());
        }
    }

    private static <T> T unique(T actuel, T nouveau, String nom, Token jeton) {
        if (actuel != null) {
            throw new ErreurLangage(ligne(jeton), "« " + nom + " » est donne deux fois");
        }
        return nouveau;
    }

    /** Longitude et altitude lues dans une instruction (null si absentes). */
    private static final class Coordonnees {
        private Double longitude;
        private Double altitude;

        void lire(CommandesParser.CoordonneeContext ctx) {
            Double valeur = Double.valueOf(ctx.NOMBRE().getText());
            if (ctx.axe.getText().equals("longitude")) {
                longitude = unique(longitude, valeur, "longitude", ctx.getStart());
            } else {
                altitude = unique(altitude, valeur, "altitude", ctx.getStart());
            }
        }
    }
}
