package langage.ast;

import java.util.List;

/** Bloc repete (patron Composite). */
public record Repeter(int ligne, int fois, List<Instruction> corps) implements Instruction {
    @Override
    public void accepter(Visiteur v) {
        v.visiterRepeter(this);
    }
}
