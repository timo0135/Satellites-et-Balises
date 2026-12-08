package langage;

import model.Entite;

/**
 * Ce que le langage peut demander a l'affichage. L'interpreteur ne connait pas
 * la vue : celle-ci implemente cette interface.
 */
public interface Personnalisation {
    /** @param rvb couleur 0xRRVVBB, ou null pour retirer la couleur */
    void colorer(Entite entite, Integer rvb);
}
