package model.deplacement;

import model.balise.Balise;

/** Facon de se deplacer d'une balise (patron Strategy), interchangeable pendant la simulation. */
public interface Deplacement {
    void deplacer(Balise balise);
}
