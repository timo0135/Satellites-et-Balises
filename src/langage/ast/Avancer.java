package langage.ast;

/** Fait avancer la simulation de plusieurs pas. */
public record Avancer(int ligne, int pas) implements Instruction {
    @Override
    public void accepter(Visiteur v) {
        v.visiterAvancer(this);
    }
}
