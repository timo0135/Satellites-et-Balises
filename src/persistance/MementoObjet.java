package persistance;

import java.io.Serializable;
import java.util.Map;

/**
 * Etat d'un objet remplacable de la simulation (deplacement, orbite, activite,
 * instrument ou mesure) : le nom de son type et ses valeurs, y compris celles
 * qui evoluent pendant la simulation.
 */
public record MementoObjet(String type, Map<String, Double> valeurs) implements Serializable {

    public double reel(String nom) {
        Double valeur = valeurs.get(nom);
        if (valeur == null) {
            throw new IllegalArgumentException("valeur absente pour " + type + " : " + nom);
        }
        return valeur;
    }

    public int entier(String nom) {
        return (int) reel(nom);
    }
}
