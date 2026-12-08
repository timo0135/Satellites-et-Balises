package tests;

import java.util.List;

import model.Simulation;
import model.activite.Collecte;
import model.activite.Remontee;
import model.balise.Balise;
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
        Simulation s = Monde.de("""
                creer balise B longitude 7 altitude 0
                equiper B thermometre, salinometre, courantometre, turbidite
                """);
        s.tick();
        List<Mesure> m = Monde.balise(s, "B").getMemoire().getMesures();
        Verif.egal(4, m.size(), "une mesure par instrument");
        Verif.proche(26, ((MesureTemperature) m.get(0)).getTemperature(), "temperature en surface");
        Verif.proche(34.5, ((MesureSalinite) m.get(1)).getSalinite(), "salinite en surface");
        Verif.proche(1.5, ((MesureCourant) m.get(2)).getVitesse(), "courant en surface");
        Verif.proche(5.5, ((MesureTurbidite) m.get(3)).getTurbidite(), "turbidite en surface");
        Verif.proche(0, m.get(0).getInstant(), "instant de la mesure");
        Verif.proche(7, m.get(0).getLieu().getLongitude(), "lieu de la mesure");

        Monde.executer(s, "desequiper B salinometre");
        Verif.egal(3, Monde.balise(s, "B").getInstruments().size(), "instrument retire");
    }

    private static void periodeEtCapacite() {
        Simulation s = Monde.de("""
                creer balise B altitude -20 memoire 5
                equiper B thermometre, salinometre
                """);
        Balise b = Monde.balise(s, "B");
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
        Simulation s = Monde.de("creer balise B altitude -100 memoire 1");
        Monde.avancer(s, 50);
        Verif.vrai(Monde.balise(s, "B").getActivite() instanceof Collecte, "sans instrument : reste en collecte");
    }
}
