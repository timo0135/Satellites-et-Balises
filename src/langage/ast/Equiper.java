package langage.ast;

import java.util.List;

/** Ajout d'instruments a une balise. */
public record Equiper(int ligne, String nom, List<String> instruments) implements Instruction {
    @Override
    public void accepter(Visiteur v) {
        v.visiterEquiper(this);
    }
}
