package vue;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

import eventHandler.EventHandler;
import langage.Personnalisation;
import model.Entite;
import model.Simulation;
import model.communication.Transfert;
import model.evenement.EntiteAjouteeEvent;
import model.evenement.EntiteDeplaceeEvent;
import model.evenement.EntiteSupprimeeEvent;
import model.evenement.PasDeTempsEvent;
import model.evenement.SimulationListener;
import model.evenement.TransfertDemarreEvent;
import model.evenement.TransfertInterrompuEvent;
import model.evenement.TransfertTermineEvent;
import nicellipse.component.NiRectangle;

/**
 * Vue de la simulation : un rectangle Nicellipse dont le fond est un decor
 * ({@link FondMonde}) et qui contient une {@link VueEntite} par entite.
 * <p>
 * Ordre de dessin : le decor, le decor propre a chaque entite (traines,
 * faisceaux, traits de profondeur), les liaisons des transferts en cours, puis
 * les entites par-dessus.
 * <p>
 * C'est un {@link SimulationListener} : elle reagit aux evenements. Le choix de
 * la vue d'une entite passe par un registre type -&gt; fabrique.
 */
public class VueSimulation extends NiRectangle implements SimulationListener, Personnalisation {
    private static final long serialVersionUID = 1L;

    private final transient Repere repere;
    private final transient FondMonde fond;
    private final transient Map<Entite, VueEntite> vues = new LinkedHashMap<>();
    private final transient Map<Class<? extends Entite>, Function<Entite, VueEntite>> fabriques =
            new HashMap<>();
    private final transient Set<Transfert> liaisons = new LinkedHashSet<>();
    private int temps;

    public VueSimulation(Repere repere) {
        this.repere = repere;
        this.fond = new FondMonde(repere);
        this.setBounds(0, 0, repere.getLargeurPx(), repere.getHauteurPx());
    }

    /** Declare quelle vue utiliser pour un type d'entite. */
    public <T extends Entite> void enregistrer(Class<T> type,
                                               Function<? super T, ? extends VueEntite> fabrique) {
        fabriques.put(type, entite -> fabrique.apply(type.cast(entite)));
    }

    /**
     * Commence a suivre une simulation : affiche les entites et les transferts
     * deja la, puis s'enregistre aupres de son gestionnaire d'evenements.
     */
    public void suivre(Simulation simulation) {
        temps = simulation.getTempsCourant();
        for (Entite entite : simulation.getEntites()) {
            ajouterVue(entite);
        }
        liaisons.addAll(simulation.getTransferts());
        EventHandler eventHandler = simulation.getEventHandler();
        eventHandler.registerListener(EntiteAjouteeEvent.class, this);
        eventHandler.registerListener(EntiteSupprimeeEvent.class, this);
        eventHandler.registerListener(EntiteDeplaceeEvent.class, this);
        eventHandler.registerListener(TransfertDemarreEvent.class, this);
        eventHandler.registerListener(TransfertTermineEvent.class, this);
        eventHandler.registerListener(TransfertInterrompuEvent.class, this);
        eventHandler.registerListener(PasDeTempsEvent.class, this);
    }

    @Override
    public void colorer(Entite entite, Integer rvb) {
        VueEntite vue = vues.get(entite);
        if (vue != null) {
            vue.setTeinte(rvb == null ? null : new Color(rvb));
            this.repaint();
        }
    }

    /** Les couleurs choisies, par identifiant d'entite (pour la sauvegarde). */
    public Map<String, Integer> getCouleurs() {
        Map<String, Integer> couleurs = new LinkedHashMap<>();
        vues.forEach((entite, vue) -> {
            if (vue.getTeinte() != null) {
                couleurs.put(entite.getId(), vue.getTeinte().getRGB() & 0xFFFFFF);
            }
        });
        return couleurs;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        fond.dessiner(g);
        for (VueEntite vue : vues.values()) {
            vue.dessinerDecor(g, repere);
        }
        for (Transfert transfert : liaisons) {
            dessinerLiaison(g, transfert);
        }
        g.dispose();
    }

    /** Relie la balise au satellite, par le plus court chemin du monde circulaire. */
    private void dessinerLiaison(Graphics2D g, Transfert transfert) {
        VueEntite balise = vues.get(transfert.getBalise());
        VueEntite satellite = vues.get(transfert.getSatellite());
        if (balise == null || satellite == null) {
            return;
        }
        Point de = balise.ancre();
        Point vers = satellite.ancre();
        int largeur = repere.getLargeurPx();
        if (vers.x - de.x > largeur / 2) {
            vers.x -= largeur;
        } else if (de.x - vers.x > largeur / 2) {
            vers.x += largeur;
        }
        trait(g, de, vers, transfert.getProgression());
        if (vers.x < 0 || vers.x > largeur) { // l'autre moitie, de l'autre cote
            int decalage = vers.x < 0 ? largeur : -largeur;
            trait(g, new Point(de.x + decalage, de.y), new Point(vers.x + decalage, vers.y),
                    transfert.getProgression());
        }
    }

    /** Faisceau pointille, paquets de donnees qui montent et pourcentage. */
    private void trait(Graphics2D g, Point de, Point vers, int progression) {
        g.setColor(new Color(130, 220, 255, 70));
        g.setStroke(new BasicStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(de.x, de.y, vers.x, vers.y);
        g.setColor(new Color(220, 248, 255));
        g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f,
                new float[] {6f, 5f}, 11 - (temps * 3) % 11));
        g.drawLine(de.x, de.y, vers.x, vers.y);
        for (int i = 0; i < 3; i++) {
            double t = (temps * 0.06 + i / 3.0) % 1;
            int x = (int) Math.round(de.x + t * (vers.x - de.x));
            int y = (int) Math.round(de.y + t * (vers.y - de.y));
            g.fillOval(x - 3, y - 3, 6, 6);
        }
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
        g.setColor(Color.WHITE);
        g.drawString(progression + " %", (de.x + vers.x) / 2 + 8, (de.y + vers.y) / 2);
    }

    @Override
    public void entiteAjoutee(EntiteAjouteeEvent e) {
        ajouterVue(e.getEntite());
    }

    @Override
    public void entiteSupprimee(EntiteSupprimeeEvent e) {
        VueEntite vue = vues.remove(e.getEntite());
        if (vue != null) {
            this.remove(vue);
            this.repaint();
        }
    }

    @Override
    public void entiteDeplacee(EntiteDeplaceeEvent e) {
        VueEntite vue = vues.get(e.getEntite());
        if (vue != null) {
            vue.synchroniser(repere);
        }
    }

    @Override
    public void transfertDemarre(TransfertDemarreEvent e) {
        liaisons.add(e.getTransfert());
    }

    @Override
    public void transfertTermine(TransfertTermineEvent e) {
        liaisons.remove(e.getTransfert());
    }

    @Override
    public void transfertInterrompu(TransfertInterrompuEvent e) {
        liaisons.remove(e.getTransfert());
        this.repaint();
    }

    @Override
    public void pasDeTempsEcoule(PasDeTempsEvent e) {
        temps = e.getTempsCourant();
        this.repaint();
    }

    private void ajouterVue(Entite entite) {
        Function<Entite, VueEntite> fabrique = fabriques.get(entite.getClass());
        if (fabrique == null) {
            return; // type d'entite sans representation : on l'ignore
        }
        VueEntite vue = fabrique.apply(entite);
        vue.synchroniser(repere);
        vues.put(entite, vue);
        this.add(vue, 0); // index 0 : peint au-dessus du decor
        this.repaint();
    }
}
