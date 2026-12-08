package langage.ast;

import java.util.List;

/** Retrait d'instruments d'une balise. */
public record Desequiper(int ligne, String nom, List<String> instruments) implements Instruction {
    @Override
    public void accepter(Visiteur v) {
        v.visiterDesequiper(this);
    }
}
