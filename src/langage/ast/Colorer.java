package langage.ast;

public record Colorer(int ligne, String nom, String couleur) implements Instruction {
    @Override
    public void accepter(Visiteur v) {
        v.visiterColorer(this);
    }
}
