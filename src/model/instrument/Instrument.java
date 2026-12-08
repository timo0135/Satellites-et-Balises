package model.instrument;

import model.mesure.Mesure;

/** Un capteur : produit une mesure a partir du contexte. */
public interface Instrument {
    Mesure mesurer(Contexte contexte);
}
