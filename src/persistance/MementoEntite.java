package persistance;

import java.io.Serializable;

/** Etat d'une entite. */
public sealed interface MementoEntite extends Serializable permits MementoBalise, MementoSatellite {
    String id();
}
