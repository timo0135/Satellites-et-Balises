package langage.ast;

/** Suppression d'une entite. */
public record Supprimer(int ligne, String nom) implements Instruction {
    @Override
    public void accepter(Visiteur v) {
        v.visiterSupprimer(this);
    }
}
