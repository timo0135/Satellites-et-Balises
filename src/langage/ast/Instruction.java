package langage.ast;

/** Noeud de la representation abstraite : une instruction d'un programme. */
public interface Instruction {
    void accepter(Visiteur v);

    /** Ligne du texte source (0 si le programme est construit en Java). */
    int ligne();
}
