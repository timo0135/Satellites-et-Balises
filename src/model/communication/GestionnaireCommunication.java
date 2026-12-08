package model.communication;

import java.util.ArrayList;

import model.Simulation;
import model.balise.Balise;
import model.satellite.Satellite;

/** Mediateur entre balises et satellites : demarre un transfert quand les conditions sont reunies et l'interrompt quand elles ne le sont plus. */
public class GestionnaireCommunication {
    public static final double PORTEE_PAR_DEFAUT = 100;
    public static final double CIRCONFERENCE_PAR_DEFAUT = 1000;

    private final double portee;
    private final double circonference;

    public GestionnaireCommunication() {
        this(PORTEE_PAR_DEFAUT, CIRCONFERENCE_PAR_DEFAUT);
    }

    public GestionnaireCommunication(double portee, double circonference) {
        if (portee <= 0 || circonference <= 0) {
            throw new IllegalArgumentException("Portee et circonference doivent etre positives");
        }
        this.portee = portee;
        this.circonference = circonference;
    }

    public void detecter(Simulation simulation) {
        for (Transfert t : new ArrayList<>(simulation.getTransferts())) {
            if (!peutCommuniquer(t.getBalise(), t.getSatellite())) {
                simulation.interrompreTransfert(t);
            }
        }
        for (Balise balise : simulation.getBalises()) {
            if (!balise.enAttenteDeTransmission() || simulation.aUnTransfert(balise)) {
                continue;
            }
            for (Satellite satellite : simulation.getSatellites()) {
                if (satellite.estDisponible() && peutCommuniquer(balise, satellite)) {
                    simulation.demarrerTransfert(new Transfert(balise, satellite));
                    break;
                }
            }
        }
    }

    public boolean peutCommuniquer(Balise balise, Satellite satellite) {
        double ecart = Math.abs(balise.getPosition().getLongitude()
                - satellite.getPosition().getLongitude()) % circonference;
        double distance = Math.min(ecart, circonference - ecart);
        return balise.getPosition().getAltitude() >= 0 && distance <= portee;
    }

    public double getCirconference() {
        return circonference;
    }

    public double getPortee() {
        return portee;
    }
}
