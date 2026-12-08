package langage.ast;

/** Force une balise en collecte a remonter transmettre. */
public record Remonter(int ligne, String nom) implements Instruction {
    @Override
    public void accepter(Visiteur v) {
        v.visiterRemonter(this);
    }
}
