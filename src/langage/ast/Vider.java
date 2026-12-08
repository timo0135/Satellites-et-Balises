package langage.ast;

/** Suppression de toutes les entites. */
public record Vider(int ligne) implements Instruction {
    @Override
    public void accepter(Visiteur v) {
        v.visiterVider(this);
    }
}
