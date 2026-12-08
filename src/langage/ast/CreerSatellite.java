package langage.ast;

/** Creation d'un satellite ; une valeur null prend sa valeur par defaut. */
public record CreerSatellite(int ligne, String nom, Double longitude, Double altitude, Specification orbite) implements Instruction {
    @Override
    public void accepter(Visiteur v) {
        v.visiterCreerSatellite(this);
    }
}
