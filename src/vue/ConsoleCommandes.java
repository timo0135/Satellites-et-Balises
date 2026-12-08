package vue;

import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.nio.file.Files;

import javax.swing.AbstractAction;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;

import langage.Analyseur;
import langage.ErreurLangage;
import langage.Interpreteur;
import langage.ast.Programme;
import nicellipse.component.NiRectangle;

/**
 * Saisie et execution de programmes du langage de commandes. Cmd/Ctrl + Entree
 * execute ; le message sous la saisie donne le resultat ou l'erreur.
 */
public class ConsoleCommandes extends NiRectangle {
    private static final long serialVersionUID = 1L;

    private static final int HAUTEUR_BOUTONS = 34;
    private static final int HAUTEUR_MESSAGE = 48;

    private final JTextArea saisie = new JTextArea();
    private final JTextArea message = new JTextArea("Tapez des commandes puis Exécuter.");
    private final transient Interpreteur interpreteur;
    private final transient Runnable apresExecution;

    public ConsoleCommandes(int largeur, int hauteur, Interpreteur interpreteur,
                            Runnable apresExecution) {
        this.interpreteur = interpreteur;
        this.apresExecution = apresExecution;
        this.setBounds(0, 0, largeur, hauteur);

        saisie.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        saisie.setLineWrap(true);
        saisie.setText("// exemple\ncreer balise N1 longitude 400 altitude -100\n"
                + "equiper N1 thermometre\ncolorer N1 jaune\n");
        JScrollPane defilement = new JScrollPane(saisie);
        defilement.setBounds(0, 0, largeur, hauteur - HAUTEUR_BOUTONS - HAUTEUR_MESSAGE);

        JButton executer = new JButton("Exécuter");
        executer.addActionListener(e -> executer(saisie.getText()));
        JButton charger = new JButton("Charger…");
        charger.addActionListener(e -> charger());
        JButton effacer = new JButton("Effacer");
        effacer.addActionListener(e -> saisie.setText(""));
        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        boutons.add(executer);
        boutons.add(charger);
        boutons.add(effacer);
        boutons.setBounds(0, hauteur - HAUTEUR_BOUTONS - HAUTEUR_MESSAGE, largeur, HAUTEUR_BOUTONS);

        message.setEditable(false);
        message.setLineWrap(true);
        message.setWrapStyleWord(true);
        message.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        JScrollPane zoneMessage = new JScrollPane(message);
        zoneMessage.setBounds(0, hauteur - HAUTEUR_MESSAGE, largeur, HAUTEUR_MESSAGE);

        int raccourci = java.awt.GraphicsEnvironment.isHeadless()
                ? KeyEvent.CTRL_DOWN_MASK
                : Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
        saisie.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, raccourci), "executer");
        saisie.getActionMap().put("executer", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                executer(saisie.getText());
            }
        });

        this.add(defilement);
        this.add(boutons);
        this.add(zoneMessage);
    }

    /** Analyse puis execute un texte, et affiche le resultat. */
    public void executer(String texte) {
        try {
            Programme programme = new Analyseur().analyser(texte);
            programme.accepter(interpreteur);
            message.setText("OK : " + programme.instructions().size() + " instruction(s).");
        } catch (ErreurLangage e) {
            message.setText("Erreur, " + e.getMessage());
        } finally {
            apresExecution.run();
        }
    }

    public String getMessage() {
        return message.getText();
    }

    private void charger() {
        JFileChooser choix = new JFileChooser("exemples");
        if (choix.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                saisie.setText(Files.readString(choix.getSelectedFile().toPath()));
                message.setText("Chargé : " + choix.getSelectedFile().getName());
            } catch (IOException e) {
                message.setText("Lecture impossible : " + e.getMessage());
            }
        }
    }
}
