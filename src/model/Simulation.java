package model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import eventHandler.EventHandler;
import model.balise.Balise;
import model.communication.GestionnaireCommunication;
import model.communication.Transfert;
import model.evenement.EntiteAjouteeEvent;
import model.evenement.EntiteDeplaceeEvent;
import model.evenement.EntiteSupprimeeEvent;
import model.evenement.PasDeTempsEvent;
import model.evenement.TransfertDemarreEvent;
import model.evenement.TransfertInterrompuEvent;
import model.evenement.TransfertTermineEvent;
import model.satellite.Satellite;

/**
 * Le coeur de la simulation : contient les entites et les transferts en cours,
 * et fait avancer le temps par pas discrets.
 * <p>
 * Elle ne connait pas la vue : elle envoie des evenements a ceux qui se sont
 * enregistres aupres de son {@link EventHandler}.
 */
public class Simulation {
    private int tempsCourant;
    private final Map<String, Entite> entites = new LinkedHashMap<>();
    private final List<Transfert> transferts = new ArrayList<>();
    private final EventHandler eventHandler = new EventHandler();
    private final GestionnaireCommunication gestionnaire;

    public Simulation() {
        this(new GestionnaireCommunication());
    }

    public Simulation(GestionnaireCommunication gestionnaire) {
        this.gestionnaire = gestionnaire;
    }

    /** Simulation reprise a un instant donne (voir le package persistance). */
    public Simulation(GestionnaireCommunication gestionnaire, int tempsCourant) {
        this(gestionnaire);
        this.tempsCourant = tempsCourant;
    }

    /**
     * Un pas de temps : les entites se mettent a jour, les communications sont
     * detectees, les transferts avancent, puis la fin du pas est annoncee.
     */
    public void tick() {
        for (Entite e : new ArrayList<>(entites.values())) {
            double longitude = e.getPosition().getLongitude();
            double altitude = e.getPosition().getAltitude();
            e.mettreAJour(this);
            if (longitude != e.getPosition().getLongitude()
                    || altitude != e.getPosition().getAltitude()) {
                eventHandler.send(new EntiteDeplaceeEvent(this, e));
            }
        }
        gestionnaire.detecter(this);
        for (Transfert t : new ArrayList<>(transferts)) {
            t.avancer();
            if (t.estTermine()) {
                transferts.remove(t);
                eventHandler.send(new TransfertTermineEvent(this, t));
            }
        }
        tempsCourant++;
        eventHandler.send(new PasDeTempsEvent(this, tempsCourant));
    }

    /** @throws IllegalArgumentException si l'identifiant est deja utilise */
    public void ajouter(Entite entite) {
        if (entites.containsKey(entite.getId())) {
            throw new IllegalArgumentException("Identifiant deja utilise : " + entite.getId());
        }
        entites.put(entite.getId(), entite);
        eventHandler.send(new EntiteAjouteeEvent(this, entite));
    }

    /**
     * Supprime l'entite et interrompt les transferts qui la concernent.
     *
     * @throws IllegalArgumentException si l'identifiant est inconnu
     */
    public void supprimer(String id) {
        Entite entite = entites.remove(id);
        if (entite == null) {
            throw new IllegalArgumentException("Entite inconnue : " + id);
        }
        for (Transfert t : new ArrayList<>(transferts)) {
            if (t.getBalise() == entite || t.getSatellite() == entite) {
                interrompreTransfert(t);
            }
        }
        eventHandler.send(new EntiteSupprimeeEvent(this, entite));
    }

    public void demarrerTransfert(Transfert transfert) {
        transferts.add(transfert);
        eventHandler.send(new TransfertDemarreEvent(this, transfert));
    }

    public void interrompreTransfert(Transfert transfert) {
        if (transferts.remove(transfert)) {
            transfert.interrompre();
            eventHandler.send(new TransfertInterrompuEvent(this, transfert));
        }
    }

    public boolean aUnTransfert(Balise balise) {
        return transferts.stream().anyMatch(t -> t.getBalise() == balise);
    }

    public List<Transfert> getTransferts() {
        return Collections.unmodifiableList(transferts);
    }

    public GestionnaireCommunication getGestionnaire() {
        return gestionnaire;
    }

    public EventHandler getEventHandler() {
        return eventHandler;
    }

    public int getTempsCourant() {
        return tempsCourant;
    }

    public Entite getEntite(String id) {
        return entites.get(id);
    }

    public Collection<Entite> getEntites() {
        return Collections.unmodifiableCollection(entites.values());
    }

    public List<Balise> getBalises() {
        return entites.values().stream()
                .filter(Balise.class::isInstance).map(Balise.class::cast).toList();
    }

    public List<Satellite> getSatellites() {
        return entites.values().stream()
                .filter(Satellite.class::isInstance).map(Satellite.class::cast).toList();
    }
}
