package persistance;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import model.Entite;
import model.Position;
import model.Simulation;
import model.activite.Activite;
import model.balise.Balise;
import model.communication.GestionnaireCommunication;
import model.communication.Transfert;
import model.deplacement.Deplacement;
import model.instrument.Instrument;
import model.mesure.Mesure;
import model.satellite.Orbite;
import model.satellite.Satellite;

/**
 * Traduit une simulation en memento, et inversement. La capture doit se faire
 * entre deux pas de temps : l'etat est alors coherent.
 */
public class Archiviste {
    private final Catalogue catalogue;

    public Archiviste() {
        this(Catalogue.standard());
    }

    public Archiviste(Catalogue catalogue) {
        this.catalogue = catalogue;
    }

    public MementoSimulation capturer(Simulation simulation, Map<String, Integer> couleurs) {
        List<MementoEntite> entites = new ArrayList<>();
        for (Entite entite : simulation.getEntites()) {
            entites.add(capturer(entite));
        }
        List<MementoTransfert> transferts = new ArrayList<>();
        for (Transfert t : simulation.getTransferts()) {
            transferts.add(new MementoTransfert(t.getBalise().getId(), t.getSatellite().getId(),
                    t.getNombreMesures(), t.getPasEcoules(), t.getEtat()));
        }
        GestionnaireCommunication gestionnaire = simulation.getGestionnaire();
        return new MementoSimulation(simulation.getTempsCourant(), gestionnaire.getPortee(),
                gestionnaire.getCirconference(), entites, transferts,
                new LinkedHashMap<>(couleurs));
    }

    /**
     * Reconstruit une nouvelle simulation : d'abord les entites, dans leur
     * ordre d'origine (il decide des priorites), puis les transferts qui les
     * relient.
     */
    public Simulation restaurer(MementoSimulation memento) {
        Simulation simulation = new Simulation(
                new GestionnaireCommunication(memento.portee(), memento.circonference()),
                memento.tempsCourant());
        for (MementoEntite entite : memento.entites()) {
            simulation.ajouter(restaurer(entite));
        }
        for (MementoTransfert t : memento.transferts()) {
            if (!(simulation.getEntite(t.idBalise()) instanceof Balise balise)
                    || !(simulation.getEntite(t.idSatellite()) instanceof Satellite satellite)) {
                throw new IllegalArgumentException("transfert entre des entites absentes : "
                        + t.idBalise() + " -> " + t.idSatellite());
            }
            simulation.demarrerTransfert(new Transfert(balise, satellite, t.nombreMesures(),
                    t.pasEcoules(), t.etat()));
        }
        return simulation;
    }

    private MementoEntite capturer(Entite entite) {
        Position p = entite.getPosition();
        if (entite instanceof Balise b) {
            return new MementoBalise(b.getId(), p.getLongitude(), p.getAltitude(),
                    b.getMemoire().getCapacite(),
                    catalogue.capturer(b.getDeplacementActuel()),
                    catalogue.capturer(b.getActivite()),
                    capturer(b.getInstruments()),
                    capturer(b.getMemoire().getMesures()));
        }
        if (entite instanceof Satellite s) {
            return new MementoSatellite(s.getId(), p.getLongitude(), p.getAltitude(),
                    s.estDisponible(), catalogue.capturer(s.getOrbite()),
                    capturer(s.getDonneesRecues()));
        }
        throw new IllegalArgumentException(
                "entite non sauvegardable : " + entite.getClass().getSimpleName());
    }

    private List<MementoObjet> capturer(List<?> objets) {
        List<MementoObjet> mementos = new ArrayList<>();
        for (Object objet : objets) {
            mementos.add(catalogue.capturer(objet));
        }
        return mementos;
    }

    private Entite restaurer(MementoEntite memento) {
        return switch (memento) {
            case MementoBalise m -> {
                Balise balise = new Balise(m.id(), m.longitude(), m.altitude(),
                        m.capaciteMemoire(),
                        catalogue.restaurer(m.deplacement(), Deplacement.class));
                balise.changerActivite(catalogue.restaurer(m.activite(), Activite.class));
                m.instruments().forEach(
                        i -> balise.equiper(catalogue.restaurer(i, Instrument.class)));
                m.memoire().forEach(
                        x -> balise.getMemoire().ajouter(catalogue.restaurer(x, Mesure.class)));
                yield balise;
            }
            case MementoSatellite m -> {
                Satellite satellite = new Satellite(m.id(), m.longitude(), m.altitude(),
                        catalogue.restaurer(m.orbite(), Orbite.class));
                satellite.setDisponible(m.disponible());
                satellite.recevoir(m.donneesRecues().stream()
                        .map(x -> catalogue.restaurer(x, Mesure.class)).toList());
                yield satellite;
            }
        };
    }
}
