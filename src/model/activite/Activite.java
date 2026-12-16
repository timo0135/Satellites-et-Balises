package model.activite;

import model.balise.Balise;


/** Etat d'une balise (patron State) : ce qu'elle fait pendant un pas, puis l'activite suivante. */
public interface Activite {
    double VITESSE_VERTICALE_PAR_DEFAUT = 5.0;

    void agir(Balise balise);

    Activite suivante(Balise balise);
}
