package persistance;

import java.util.List;

/** Etat d'une balise, y compris le contenu de sa memoire. */
public record MementoBalise(String id, double longitude, double altitude, int capaciteMemoire,
                            MementoObjet deplacement, MementoObjet activite,
                            List<MementoObjet> instruments, List<MementoObjet> memoire)
        implements MementoEntite {
}
