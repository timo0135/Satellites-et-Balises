package langage.ast;

/** Instruction « colorer » : change la couleur d'une entite a l'ecran. */
public record Colorer(int ligne, String nom, String couleur) implements Instruction {
    @Override
    public void accepter(Visiteur v) {
        v.visiterColorer(this);
    }
}
