package tests;

import java.util.List;

import model.Simulation;
import model.activite.Collecte;
import model.activite.Remontee;
import model.balise.Balise;
import model.deplacement.Immobile;
import model.instrument.CapteurTurbidite;
import model.instrument.Courantometre;
import model.instrument.Instrument;
import model.instrument.Salinometre;
import model.instrument.Thermometre;
import model.mesure.Mesure;
import model.mesure.MesureCourant;
import model.mesure.MesureSalinite;
import model.mesure.MesureTemperature;
import model.mesure.MesureTurbidite;

final class TestMesures {
    private TestMesures() {
    }

    static void tout() {
        quatreInstruments();
        periodeEtCapacite();
        sansInstrument();
    }

    private static void quatreInstruments() {
        Simulation s = new Simulation();
        Instrument salinometre = new Salinometre();
        Balise b = Monde.balise(s, "B", 7, 0, 20, new Immobile(), new Thermometre(),
                salinometre, new Courantometre(), new CapteurTurbidite());
        s.tick();
        List<Mesure> m = b.getMemoire().getMesures();
        Verif.egal(4, m.size(), "une mesure par instrument");
        Verif.proche(26, ((MesureTemperature) m.get(0)).getTemperature(), "temperature en surface");
        Verif.proche(34.5, ((MesureSalinite) m.get(1)).getSalinite(), "salinite en surface");
        Verif.proche(1.5, ((MesureCourant) m.get(2)).getVitesse(), "courant en surface");
        Verif.proche(5.5, ((MesureTurbidite) m.get(3)).getTurbidite(), "turbidite en surface");
        Verif.proche(0, m.get(0).getInstant(), "instant de la mesure");
        Verif.proche(7, m.get(0).getLieu().getLongitude(), "lieu de la mesure");

        b.desequiper(salinometre);
        Verif.egal(3, b.getInstruments().size(), "instrument retire");
    }

    private static void periodeEtCapacite() {
        Simulation s = new Simulation();
        Balise b = Monde.balise(s, "B", 0, -20, 5, new Immobile(),
                new Thermometre(), new Salinometre());
        s.tick();
        Verif.egal(2, b.getMemoire().taille(), "releve des le premier pas");
        Monde.avancer(s, 9);
        Verif.egal(2, b.getMemoire().taille(), "rien entre deux releves");
        s.tick();
        Verif.egal(4, b.getMemoire().taille(), "releve tous les 10 pas");
        Monde.avancer(s, 10);
        Verif.egal(5, b.getMemoire().taille(), "la capacite n'est jamais depassee");
        Verif.vrai(b.getActivite() instanceof Remontee, "memoire pleine : remontee");
        Verif.refuse(IllegalStateException.class,
                () -> b.getMemoire().ajouter(b.getMemoire().getMesures().get(0)), "memoire pleine");
    }

    private static void sansInstrument() {
        Simulation s = new Simulation();
        Balise b = Monde.balise(s, "B", 0, -100, 1, new Immobile());
        Monde.avancer(s, 50);
        Verif.vrai(b.getActivite() instanceof Collecte, "sans instrument : reste en collecte");
    }
}
