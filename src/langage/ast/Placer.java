package langage.ast;

/** Deplacement immediat ; une coordonnee null est conservee. */
public record Placer(int ligne, String nom, Double longitude, Double altitude) implements Instruction {
    @Override
    public void accepter(Visiteur v) {
        v.visiterPlacer(this);
    }
}
