package persistance;

import java.io.Serializable;
import java.util.List;

/**
 * Etat complet d'une simulation a un instant donne (patron Memento). Il ne
 * contient que des donnees, aucune reference vers les objets vivants.
 */
public record MementoSimulation(int tempsCourant, double portee, double circonference,
                                List<MementoEntite> entites, List<MementoTransfert> transferts)
        implements Serializable {
}
