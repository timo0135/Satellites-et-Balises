package persistance;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

import model.Position;
import model.activite.Collecte;
import model.activite.Remontee;
import model.activite.Transmission;
import model.deplacement.Horizontal;
import model.deplacement.Immobile;
import model.deplacement.ProfondeurFixe;
import model.deplacement.Sinusoidal;
import model.deplacement.Vertical;
import model.instrument.CapteurTurbidite;
import model.instrument.Courantometre;
import model.instrument.Salinometre;
import model.instrument.Thermometre;
import model.mesure.Mesure;
import model.mesure.MesureCourant;
import model.mesure.MesureSalinite;
import model.mesure.MesureTemperature;
import model.mesure.MesureTurbidite;
import model.satellite.Geostationnaire;
import model.satellite.OrbiteCirculaire;

/**
 * Registre des types sauvegardables : pour chacun, comment lire ses valeurs et
 * comment le reconstruire. Un nouveau comportement, instrument ou type de
 * mesure s'ajoute par un appel a {@link #enregistrer}.
 */
public class Catalogue {

    private record Fiche(String nom, Function<Object, Map<String, Double>> lire,
                         Function<MementoObjet, Object> creer) {
    }

    private final Map<Class<?>, Fiche> parClasse = new HashMap<>();
    private final Map<String, Fiche> parNom = new HashMap<>();

    public <T> void enregistrer(Class<T> classe, String nom,
                                Function<T, Map<String, Double>> lire,
                                Function<MementoObjet, T> creer) {
        Fiche fiche = new Fiche(nom, o -> lire.apply(classe.cast(o)), creer::apply);
        parClasse.put(classe, fiche);
        parNom.put(nom, fiche);
    }

    /** @throws IllegalArgumentException si le type de l'objet n'est pas enregistre */
    public MementoObjet capturer(Object objet) {
        Fiche fiche = parClasse.get(objet.getClass());
        if (fiche == null) {
            throw new IllegalArgumentException(
                    "type non sauvegardable : " + objet.getClass().getSimpleName());
        }
        return new MementoObjet(fiche.nom(), new LinkedHashMap<>(fiche.lire().apply(objet)));
    }

    /** @throws IllegalArgumentException si le nom est inconnu ou n'est pas du type attendu */
    public <T> T restaurer(MementoObjet memento, Class<T> attendu) {
        Fiche fiche = parNom.get(memento.type());
        if (fiche == null) {
            throw new IllegalArgumentException("type inconnu : " + memento.type());
        }
        return attendu.cast(fiche.creer().apply(memento));
    }

    /** Le catalogue de tous les types fournis avec l'application. */
    public static Catalogue standard() {
        Catalogue c = new Catalogue();
        enregistrerDeplacements(c);
        enregistrerOrbites(c);
        enregistrerActivites(c);
        enregistrerInstruments(c);
        enregistrerMesures(c);
        return c;
    }

    private static void enregistrerDeplacements(Catalogue c) {
        c.enregistrer(Immobile.class, "immobile", d -> Map.of(), m -> new Immobile());
        c.enregistrer(Horizontal.class, "horizontal",
                d -> Map.of("dx", d.getDx()),
                m -> new Horizontal(m.reel("dx")));
        c.enregistrer(Vertical.class, "vertical",
                d -> Map.of("vitesse", d.getVitesse(), "min", d.getAltitudeMin(),
                        "max", d.getAltitudeMax(), "sens", (double) d.getSens()),
                m -> new Vertical(m.reel("vitesse"), m.reel("min"), m.reel("max"),
                        m.entier("sens")));
        c.enregistrer(Sinusoidal.class, "sinusoidal",
                d -> Map.of("vitesse", d.getVitesseX(), "amplitude", d.getAmplitude(),
                        "periode", d.getPeriode(), "centre", d.getAltitudeCentre(),
                        "pas", (double) d.getPas()),
                m -> new Sinusoidal(m.reel("vitesse"), m.reel("amplitude"), m.reel("periode"),
                        m.reel("centre"), m.entier("pas")));
        c.enregistrer(ProfondeurFixe.class, "profondeur",
                d -> Map.of("profondeur", d.getProfondeur(), "vitesse", d.getVitesse()),
                m -> new ProfondeurFixe(m.reel("profondeur"), m.reel("vitesse")));
    }

    private static void enregistrerOrbites(Catalogue c) {
        c.enregistrer(Geostationnaire.class, "geostationnaire",
                o -> Map.of(), m -> new Geostationnaire());
        c.enregistrer(OrbiteCirculaire.class, "circulaire",
                o -> Map.of("circonference", o.getCirconference(), "vitesse", o.getVitesse()),
                m -> new OrbiteCirculaire(m.reel("circonference"), m.reel("vitesse")));
    }

    private static void enregistrerActivites(Catalogue c) {
        c.enregistrer(Collecte.class, "collecte",
                a -> Map.of("periode", (double) a.getPeriode(), "pas", (double) a.getPas(),
                        "cible", a.getProfondeurCible(), "vitesse", a.getVitesseDescente(),
                        "descente", a.estEnDescente() ? 1.0 : 0.0),
                m -> new Collecte(m.entier("periode"), m.entier("pas"), m.reel("cible"),
                        m.reel("vitesse"), m.entier("descente") == 1));
        c.enregistrer(Remontee.class, "remontee",
                a -> Map.of("retour", a.getProfondeurRetour(), "vitesse", a.getVitesse()),
                m -> new Remontee(m.reel("retour"), m.reel("vitesse")));
        c.enregistrer(Transmission.class, "transmission",
                a -> Map.of("retour", a.getProfondeurRetour(), "vitesse", a.getVitesse()),
                m -> new Transmission(m.reel("retour"), m.reel("vitesse")));
    }

    private static void enregistrerInstruments(Catalogue c) {
        c.enregistrer(Thermometre.class, "thermometre", i -> Map.of(), m -> new Thermometre());
        c.enregistrer(Salinometre.class, "salinometre", i -> Map.of(), m -> new Salinometre());
        c.enregistrer(Courantometre.class, "courantometre",
                i -> Map.of(), m -> new Courantometre());
        c.enregistrer(CapteurTurbidite.class, "turbidite",
                i -> Map.of(), m -> new CapteurTurbidite());
    }

    private static void enregistrerMesures(Catalogue c) {
        c.enregistrer(MesureTemperature.class, "mesureTemperature",
                x -> mesure(x, Map.of("temperature", x.getTemperature())),
                m -> new MesureTemperature(m.reel("instant"), lieu(m), m.reel("temperature")));
        c.enregistrer(MesureSalinite.class, "mesureSalinite",
                x -> mesure(x, Map.of("salinite", x.getSalinite())),
                m -> new MesureSalinite(m.reel("instant"), lieu(m), m.reel("salinite")));
        c.enregistrer(MesureCourant.class, "mesureCourant",
                x -> mesure(x, Map.of("vitesse", x.getVitesse(), "direction", x.getDirection())),
                m -> new MesureCourant(m.reel("instant"), lieu(m), m.reel("vitesse"),
                        m.reel("direction")));
        c.enregistrer(MesureTurbidite.class, "mesureTurbidite",
                x -> mesure(x, Map.of("turbidite", x.getTurbidite())),
                m -> new MesureTurbidite(m.reel("instant"), lieu(m), m.reel("turbidite")));
    }

    /** Les valeurs propres a un type de mesure, plus la date et le lieu communs. */
    private static Map<String, Double> mesure(Mesure mesure, Map<String, Double> propres) {
        Map<String, Double> valeurs = new HashMap<>(propres);
        valeurs.put("instant", mesure.getInstant());
        valeurs.put("longitude", mesure.getLieu().getLongitude());
        valeurs.put("altitude", mesure.getLieu().getAltitude());
        return valeurs;
    }

    private static Position lieu(MementoObjet m) {
        return new Position(m.reel("longitude"), m.reel("altitude"));
    }
}
