package persistance;

import java.util.List;

/** Etat d'un satellite, y compris les donnees recues. */
public record MementoSatellite(String id, double longitude, double altitude, boolean disponible,
                               MementoObjet orbite, List<MementoObjet> donneesRecues)
        implements MementoEntite {
}
