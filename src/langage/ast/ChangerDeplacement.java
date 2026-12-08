package langage.ast;

/** Nouveau comportement d'une balise. */
public record ChangerDeplacement(int ligne, String nom, Specification deplacement) implements Instruction {
    @Override
    public void accepter(Visiteur v) {
        v.visiterChangerDeplacement(this);
    }
}
