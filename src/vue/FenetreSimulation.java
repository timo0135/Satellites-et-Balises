package vue;

import java.awt.Dimension;
import java.awt.Window;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.SwingUtilities;

import langage.Interpreteur;
import langage.Registre;
import model.Entite;
import model.Simulation;
import model.balise.Balise;
import model.satellite.Satellite;
import nicellipse.component.NiSpace;
import persistance.Archiviste;
import persistance.MementoSimulation;
import persistance.Sauvegarde;

/**
 * Fenetre principale : la vue graphique de la simulation, une barre de
 * commandes (pause/lecture, vitesse, sauvegarde, ouverture) et, a droite, le
 * journal des evenements et la console.
 */
public class FenetreSimulation {
    private static final int HAUTEUR_BARRE = 40;
    private static final int LARGEUR_LOG = 320;
    private static final int HAUTEUR_CONSOLE = 280;
    private static final int IMAGES_PAR_SECONDE_INITIALES = 20;

    private final NiSpace espace;
    private final Simulation simulation;
    private final Repere repere;
    private final VueSimulation vue;
    private final Animation animation;
    private final JButton lecture = new JButton();

    public FenetreSimulation(Simulation simulation, Repere repere) {
        this(simulation, repere, Map.of(), true);
    }

    /**
     * @param couleurs couleurs a appliquer, par identifiant d'entite
     * @param enMarche faux pour ouvrir en pause (reprise d'une sauvegarde)
     */
    public FenetreSimulation(Simulation simulation, Repere repere,
                             Map<String, Integer> couleurs, boolean enMarche) {
        this.simulation = simulation;
        this.repere = repere;
        vue = new VueSimulation(repere);
        double portee = simulation.getGestionnaire().getPortee();
        vue.enregistrer(Satellite.class, satellite -> new VueSatellite(satellite, portee));
        vue.enregistrer(Balise.class, VueBalise::new);
        vue.setLocation(0, HAUTEUR_BARRE);
        vue.suivre(simulation);
        couleurs.forEach((id, rvb) -> {
            Entite entite = simulation.getEntite(id);
            if (entite != null) {
                vue.colorer(entite, rvb);
            }
        });

        int hauteurTotale = repere.getHauteurPx() + HAUTEUR_BARRE;
        VueLog log = new VueLog(LARGEUR_LOG, hauteurTotale - HAUTEUR_CONSOLE);
        log.setLocation(repere.getLargeurPx(), 0);
        log.suivre(simulation);

        ConsoleCommandes console = new ConsoleCommandes(LARGEUR_LOG, HAUTEUR_CONSOLE,
                new Interpreteur(simulation, new Registre(), vue), vue::repaint);
        console.setLocation(repere.getLargeurPx(), hauteurTotale - HAUTEUR_CONSOLE);

        animation = new Animation(simulation, 1000 / IMAGES_PAR_SECONDE_INITIALES);

        lecture.setText(enMarche ? "Pause" : "Lecture");
        lecture.addActionListener(e -> {
            if (animation.estEnMarche()) {
                animation.arreter();
                lecture.setText("Lecture");
            } else {
                animation.demarrer();
                lecture.setText("Pause");
            }
        });

        JSlider vitesse = new JSlider(JSlider.HORIZONTAL, 1, 60, IMAGES_PAR_SECONDE_INITIALES);
        vitesse.addChangeListener(e -> animation.setDelai(1000 / vitesse.getValue()));

        JPanel barre = new JPanel();
        barre.add(lecture);
        barre.add(new JLabel("Vitesse :"));
        barre.add(vitesse);
        JButton sauver = new JButton("Sauvegarder…");
        sauver.addActionListener(e -> choisirEtSauvegarder());
        barre.add(sauver);
        JButton rouvrir = new JButton("Ouvrir…");
        rouvrir.addActionListener(e -> choisirEtOuvrir());
        barre.add(rouvrir);
        barre.setBounds(0, 0, repere.getLargeurPx(), HAUTEUR_BARRE);

        espace = new NiSpace("Satellites et balises",
                new Dimension(repere.getLargeurPx() + LARGEUR_LOG, hauteurTotale));
        espace.add(barre);
        espace.add(vue);
        espace.add(log);
        espace.add(console);

        if (enMarche) {
            animation.demarrer();
        }
    }

    public void ouvrir() {
        espace.openInWindow();
    }

    /**
     * La simulation est mise en pause pendant le choix du fichier : ce qui est
     * enregistre est ce qui est affiche, pris entre deux pas de temps.
     */
    private void choisirEtSauvegarder() {
        boolean enMarche = animation.estEnMarche();
        animation.arreter();
        JFileChooser choix = new JFileChooser(".");
        choix.setSelectedFile(new File("simulation" + Sauvegarde.EXTENSION));
        if (choix.showSaveDialog(espace) == JFileChooser.APPROVE_OPTION) {
            Path fichier = choix.getSelectedFile().toPath();
            if (!fichier.toString().endsWith(Sauvegarde.EXTENSION)) {
                fichier = Path.of(fichier + Sauvegarde.EXTENSION);
            }
            try {
                new Sauvegarde().ecrire(
                        new Archiviste().capturer(simulation, vue.getCouleurs()), fichier);
            } catch (IOException | IllegalArgumentException e) {
                signaler("Sauvegarde impossible : " + e.getMessage());
            }
        }
        if (enMarche) {
            animation.demarrer();
        }
    }

    /** Remplace la fenetre par une nouvelle, sur la simulation relue, en pause. */
    private void choisirEtOuvrir() {
        boolean enMarche = animation.estEnMarche();
        animation.arreter();
        JFileChooser choix = new JFileChooser(".");
        if (choix.showOpenDialog(espace) == JFileChooser.APPROVE_OPTION) {
            try {
                MementoSimulation memento =
                        new Sauvegarde().lire(choix.getSelectedFile().toPath());
                Simulation reprise = new Archiviste().restaurer(memento);
                Window ancienne = SwingUtilities.getWindowAncestor(espace);
                new FenetreSimulation(reprise, repere, memento.couleurs(), false).ouvrir();
                ancienne.dispose();
                return;
            } catch (IOException | IllegalArgumentException | ClassCastException e) {
                signaler("Ouverture impossible : " + e.getMessage());
            }
        }
        if (enMarche) {
            animation.demarrer();
        }
    }

    private void signaler(String message) {
        JOptionPane.showMessageDialog(espace, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}
