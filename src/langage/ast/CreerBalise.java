package langage.ast;

/** Creation d'une balise ; une valeur null prend sa valeur par defaut. */
public record CreerBalise(int ligne, String nom, Double longitude, Double altitude, Integer memoire, Specification deplacement) implements Instruction {
    @Override
    public void accepter(Visiteur v) {
        v.visiterCreerBalise(this);
    }
}
