package langage;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;

import langage.antlr.CommandesLexer;
import langage.antlr.CommandesParser;
import langage.ast.Programme;

/**
 * Analyse un texte avec le lexer et le parser generes par ANTLR, puis construit
 * la representation abstraite. Le programme est entierement analyse avant
 * d'etre execute : une faute de syntaxe n'a donc aucun effet.
 */
public class Analyseur {

    /** @throws ErreurLangage a la premiere erreur de syntaxe */
    public Programme analyser(String texte) {
        BaseErrorListener erreurs = new BaseErrorListener() {
            @Override
            public void syntaxError(Recognizer<?, ?> recognizer, Object symbole, int ligne,
                                    int colonne, String message, RecognitionException e) {
                throw new ErreurLangage(ligne, "syntaxe (colonne " + (colonne + 1) + ") : " + message);
            }
        };

        CommandesLexer lexer = new CommandesLexer(CharStreams.fromString(texte));
        lexer.removeErrorListeners();
        lexer.addErrorListener(erreurs);

        CommandesParser parser = new CommandesParser(new CommonTokenStream(lexer));
        parser.removeErrorListeners();
        parser.addErrorListener(erreurs);

        return new ConstructeurAst().programme(parser.programme());
    }
}
