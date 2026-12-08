package langage.ast;

import java.util.List;

/** Racine de la representation abstraite : la suite des instructions d'un programme. */
public record Programme(List<Instruction> instructions) {
    public void accepter(Visiteur v) {
        v.visiterProgramme(this);
    }
}
