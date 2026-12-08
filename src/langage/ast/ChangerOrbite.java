package langage.ast;

/** Nouvelle orbite d'un satellite. */
public record ChangerOrbite(int ligne, String nom, Specification orbite) implements Instruction {
    @Override
    public void accepter(Visiteur v) {
        v.visiterChangerOrbite(this);
    }
}
