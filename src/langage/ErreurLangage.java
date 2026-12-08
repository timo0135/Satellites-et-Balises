package langage;

/** Erreur de syntaxe ou d'execution d'un programme, avec sa ligne. */
public class ErreurLangage extends RuntimeException {
    private static final long serialVersionUID = 1L;

    private final int ligne;

    public ErreurLangage(int ligne, String message) {
        super("ligne " + ligne + " : " + message);
        this.ligne = ligne;
    }

    public int getLigne() {
        return ligne;
    }
}
