package langage.ast;

import java.util.List;

public record Programme(List<Instruction> instructions) {
    public void accepter(Visiteur v) {
        v.visiterProgramme(this);
    }
}
