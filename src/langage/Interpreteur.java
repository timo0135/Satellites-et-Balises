package langage;

import java.util.ArrayList;

import langage.ast.Avancer;
import langage.ast.ChangerDeplacement;
import langage.ast.ChangerOrbite;
import langage.ast.Colorer;
import langage.ast.CreerBalise;
import langage.ast.CreerSatellite;
import langage.ast.Desequiper;
import langage.ast.Equiper;
import langage.ast.Instruction;
import langage.ast.Placer;
import langage.ast.Programme;
import langage.ast.Remonter;
import langage.ast.Repeter;
import langage.ast.Specification;
import langage.ast.Supprimer;
import langage.ast.Vider;
import langage.ast.Visiteur;
import model.Entite;
import model.Simulation;
import model.activite.Activite;
import model.activite.Collecte;
import model.activite.Remontee;
import model.balise.Balise;
import model.evenement.ActiviteChangeeEvent;
import model.evenement.EntiteDeplaceeEvent;
import model.instrument.Instrument;
import model.satellite.Satellite;

/**
 * Execute la representation abstraite sur une simulation (patron Visitor).
 * Les instructions s'executent dans l'ordre ; a la premiere erreur l'execution
 * s'arrete, et ce qui a deja ete fait reste.
 */
public class Interpreteur extends Visiteur {
    private static final int MEMOIRE_PAR_DEFAUT = 20;
    private static final int PAS_MAXIMUM = 100_000;

    private final Simulation simulation;
    private final Registre registre;
    private final Personnalisation personnalisation;

    public Interpreteur(Simulation simulation, Registre registre, Personnalisation personnalisation) {
        this.simulation = simulation;
        this.registre = registre;
        this.personnalisation = personnalisation;
    }

    /** Interpreteur sans affichage : « colorer » n'a pas d'effet visible. */
    public Interpreteur(Simulation simulation) {
        this(simulation, new Registre(), (entite, rvb) -> { });
    }

    @Override
    public void visiterProgramme(Programme p) {
        p.instructions().forEach(this::executer);
    }

    private void executer(Instruction instruction) {
        try {
            instruction.accepter(this);
        } catch (ErreurLangage e) {
            throw e;
        } catch (IllegalArgumentException e) {
            throw new ErreurLangage(instruction.ligne(), e.getMessage());
        }
    }

    @Override
    public void visiterCreerSatellite(CreerSatellite i) {
        double altitude = valeur(i.altitude(), Satellite.ALTITUDE_PAR_DEFAUT);
        verifierAltitudeSatellite(altitude);
        Specification orbite = i.orbite() != null ? i.orbite()
                : new Specification("geostationnaire", java.util.List.of());
        simulation.ajouter(new Satellite(i.nom(), valeur(i.longitude(), 0), altitude,
                registre.orbite(orbite, circonference())));
    }

    @Override
    public void visiterCreerBalise(CreerBalise i) {
        double altitude = valeur(i.altitude(), 0);
        verifierAltitudeBalise(altitude);
        Specification deplacement = i.deplacement() != null ? i.deplacement()
                : new Specification("immobile", java.util.List.of());
        simulation.ajouter(new Balise(i.nom(), valeur(i.longitude(), 0), altitude,
                i.memoire() != null ? i.memoire() : MEMOIRE_PAR_DEFAUT,
                registre.deplacement(deplacement)));
    }

    @Override
    public void visiterSupprimer(Supprimer i) {
        simulation.supprimer(i.nom());
    }

    @Override
    public void visiterVider(Vider i) {
        for (Entite e : new ArrayList<>(simulation.getEntites())) {
            simulation.supprimer(e.getId());
        }
    }

    @Override
    public void visiterEquiper(Equiper i) {
        Balise balise = balise(i.nom());
        // tout est verifie avant d'equiper : pas d'equipement a moitie
        i.instruments().stream().map(registre::instrument).toList().forEach(balise::equiper);
    }

    @Override
    public void visiterDesequiper(Desequiper i) {
        Balise balise = balise(i.nom());
        for (String nom : i.instruments()) {
            Class<?> type = registre.instrument(nom).getClass();
            Instrument porte = balise.getInstruments().stream()
                    .filter(type::isInstance).findFirst()
                    .orElseThrow(() -> new IllegalArgumentException(
                            i.nom() + " n'a pas d'instrument " + nom));
            balise.desequiper(porte);
        }
    }

    @Override
    public void visiterChangerDeplacement(ChangerDeplacement i) {
        balise(i.nom()).changerDeplacement(registre.deplacement(i.deplacement()));
    }

    @Override
    public void visiterChangerOrbite(ChangerOrbite i) {
        satellite(i.nom()).setOrbite(registre.orbite(i.orbite(), circonference()));
    }

    @Override
    public void visiterPlacer(Placer i) {
        Entite entite = entite(i.nom());
        double altitude = valeur(i.altitude(), entite.getPosition().getAltitude());
        if (entite instanceof Balise) {
            verifierAltitudeBalise(altitude);
        } else {
            verifierAltitudeSatellite(altitude);
        }
        entite.getPosition().setLongitude(valeur(i.longitude(), entite.getPosition().getLongitude()));
        entite.getPosition().setAltitude(altitude);
        simulation.getEventHandler().send(new EntiteDeplaceeEvent(simulation, entite));
    }

    @Override
    public void visiterRemonter(Remonter i) {
        Balise balise = balise(i.nom());
        Activite ancienne = balise.getActivite();
        if (!(ancienne instanceof Collecte)) {
            throw new IllegalArgumentException(i.nom() + " n'est pas en collecte");
        }
        Activite remontee = new Remontee(balise.getPosition().getAltitude());
        balise.changerActivite(remontee);
        simulation.getEventHandler()
                .send(new ActiviteChangeeEvent(simulation, balise, ancienne, remontee));
    }

    @Override
    public void visiterColorer(Colorer i) {
        personnalisation.colorer(entite(i.nom()), registre.couleur(i.couleur()));
    }

    @Override
    public void visiterAvancer(Avancer i) {
        if (i.pas() < 0 || i.pas() > PAS_MAXIMUM) {
            throw new IllegalArgumentException("nombre de pas entre 0 et " + PAS_MAXIMUM);
        }
        for (int n = 0; n < i.pas(); n++) {
            simulation.tick();
        }
    }

    @Override
    public void visiterRepeter(Repeter i) {
        if (i.fois() < 0 || i.fois() > PAS_MAXIMUM) {
            throw new IllegalArgumentException("nombre de repetitions entre 0 et " + PAS_MAXIMUM);
        }
        for (int n = 0; n < i.fois(); n++) {
            i.corps().forEach(this::executer);
        }
    }

    private Entite entite(String nom) {
        Entite entite = simulation.getEntite(nom);
        if (entite == null) {
            throw new IllegalArgumentException("entite inconnue : " + nom);
        }
        return entite;
    }

    private Balise balise(String nom) {
        if (entite(nom) instanceof Balise balise) {
            return balise;
        }
        throw new IllegalArgumentException(nom + " n'est pas une balise");
    }

    private Satellite satellite(String nom) {
        if (entite(nom) instanceof Satellite satellite) {
            return satellite;
        }
        throw new IllegalArgumentException(nom + " n'est pas un satellite");
    }

    private double circonference() {
        return simulation.getGestionnaire().getCirconference();
    }

    private static double valeur(Double donnee, double parDefaut) {
        return donnee != null ? donnee : parDefaut;
    }

    private static void verifierAltitudeBalise(double altitude) {
        if (altitude > 0) {
            throw new IllegalArgumentException("une balise ne peut pas etre au-dessus de la mer");
        }
    }

    private static void verifierAltitudeSatellite(double altitude) {
        if (altitude <= 0) {
            throw new IllegalArgumentException("un satellite doit etre au-dessus de la mer");
        }
    }
}
