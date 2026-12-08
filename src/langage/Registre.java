package langage;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

import langage.ast.Specification;
import model.deplacement.Deplacement;
import model.deplacement.Horizontal;
import model.deplacement.Immobile;
import model.deplacement.ProfondeurFixe;
import model.deplacement.Sinusoidal;
import model.deplacement.Vertical;
import model.instrument.CapteurTurbidite;
import model.instrument.Courantometre;
import model.instrument.Instrument;
import model.instrument.Salinometre;
import model.instrument.Thermometre;
import model.satellite.Geostationnaire;
import model.satellite.Orbite;
import model.satellite.OrbiteCirculaire;

/**
 * Registre / fabrique : associe les noms du langage aux objets du modele.
 * Ajouter un comportement ou un instrument = un enregistrement, sans toucher a
 * la grammaire ni a l'interpreteur.
 */
public class Registre {

    private record Fabrique<T>(int arguments, BiFunction<List<Double>, Double, T> creer) {
    }

    private final Map<String, Fabrique<Deplacement>> deplacements = new LinkedHashMap<>();
    private final Map<String, Fabrique<Orbite>> orbites = new LinkedHashMap<>();
    private final Map<String, Supplier<Instrument>> instruments = new LinkedHashMap<>();
    private final Map<String, Integer> couleurs = new LinkedHashMap<>();

    public Registre() {
        enregistrerDeplacement("immobile", 0, a -> new Immobile());
        enregistrerDeplacement("horizontal", 1, a -> new Horizontal(a.get(0)));
        enregistrerDeplacement("vertical", 3, a -> new Vertical(a.get(0), a.get(1), a.get(2)));
        enregistrerDeplacement("sinusoidal", 4,
                a -> new Sinusoidal(a.get(0), a.get(1), a.get(2), a.get(3)));
        enregistrerDeplacement("profondeur", 2, a -> new ProfondeurFixe(a.get(0), a.get(1)));

        enregistrerOrbite("geostationnaire", 0, (a, circonference) -> new Geostationnaire());
        enregistrerOrbite("circulaire", 1,
                (a, circonference) -> new OrbiteCirculaire(circonference, a.get(0)));

        enregistrerInstrument("thermometre", Thermometre::new);
        enregistrerInstrument("salinometre", Salinometre::new);
        enregistrerInstrument("courantometre", Courantometre::new);
        enregistrerInstrument("turbidite", CapteurTurbidite::new);

        couleurs.put("rouge", 0xE53935);
        couleurs.put("vert", 0x43A047);
        couleurs.put("bleu", 0x1E88E5);
        couleurs.put("jaune", 0xFDD835);
        couleurs.put("orange", 0xFB8C00);
        couleurs.put("violet", 0x8E24AA);
        couleurs.put("rose", 0xEC407A);
        couleurs.put("blanc", 0xFFFFFF);
    }

    public void enregistrerDeplacement(String nom, int arguments,
                                       Function<List<Double>, Deplacement> creer) {
        deplacements.put(nom, new Fabrique<>(arguments, (a, c) -> creer.apply(a)));
    }

    public void enregistrerOrbite(String nom, int arguments,
                                  BiFunction<List<Double>, Double, Orbite> creer) {
        orbites.put(nom, new Fabrique<>(arguments, creer));
    }

    public void enregistrerInstrument(String nom, Supplier<Instrument> creer) {
        instruments.put(nom, creer);
    }

    /** @throws IllegalArgumentException si le nom ou les arguments sont invalides */
    public Deplacement deplacement(Specification s) {
        return creer(deplacements, s, 0.0, "deplacement");
    }

    public Orbite orbite(Specification s, double circonference) {
        return creer(orbites, s, circonference, "orbite");
    }

    public Instrument instrument(String nom) {
        Supplier<Instrument> fabrique = instruments.get(nom);
        if (fabrique == null) {
            throw inconnu("instrument", nom, instruments);
        }
        return fabrique.get();
    }

    /** Couleur RVB d'un nom ou d'un code #RRGGBB ; null pour « aucune ». */
    public Integer couleur(String nom) {
        if (nom.equals("aucune")) {
            return null;
        }
        if (nom.startsWith("#")) {
            return Integer.parseInt(nom.substring(1), 16);
        }
        Integer rvb = couleurs.get(nom);
        if (rvb == null) {
            throw inconnu("couleur", nom, couleurs);
        }
        return rvb;
    }

    private static <T> T creer(Map<String, Fabrique<T>> fabriques, Specification s,
                               double circonference, String genre) {
        Fabrique<T> fabrique = fabriques.get(s.nom());
        if (fabrique == null) {
            throw inconnu(genre, s.nom(), fabriques);
        }
        if (s.arguments().size() != fabrique.arguments()) {
            throw new IllegalArgumentException(s.nom() + " attend " + fabrique.arguments()
                    + " argument(s), " + s.arguments().size() + " donne(s)");
        }
        return fabrique.creer().apply(s.arguments(), circonference);
    }

    private static IllegalArgumentException inconnu(String genre, String nom, Map<String, ?> connus) {
        return new IllegalArgumentException(genre + " inconnu(e) : " + nom
                + " (connus : " + String.join(", ", connus.keySet()) + ")");
    }
}
