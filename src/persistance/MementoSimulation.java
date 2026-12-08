package persistance;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * Etat complet d'une simulation a un instant donne (patron Memento). Il ne
 * contient que des donnees, aucune reference vers les objets vivants. Les
 * couleurs choisies par l'utilisateur sont rangees par identifiant d'entite.
 */
public record MementoSimulation(int tempsCourant, double portee, double circonference,
                                List<MementoEntite> entites, List<MementoTransfert> transferts,
                                Map<String, Integer> couleurs) implements Serializable {
}
