package persistance;

import java.io.IOException;
import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Range les mementos dans des fichiers (le « gardien » du patron Memento) : il
 * les ecrit et les relit sans s'occuper de la simulation.
 */
public class Sauvegarde {
    public static final String EXTENSION = ".sauvegarde";

    /** Seules les donnees d'un memento peuvent etre relues, aucune autre classe. */
    private static final ObjectInputFilter FILTRE = ObjectInputFilter.Config
            .createFilter("persistance.*;model.communication.EtatTransfert;java.base/*;!*");

    /** Ecrit dans un fichier temporaire puis le renomme : jamais de sauvegarde a moitie. */
    public void ecrire(MementoSimulation memento, Path fichier) throws IOException {
        Path temporaire = fichier.resolveSibling(fichier.getFileName() + ".tmp");
        try (ObjectOutputStream sortie = new ObjectOutputStream(Files.newOutputStream(temporaire))) {
            sortie.writeObject(memento);
        }
        Files.move(temporaire, fichier, StandardCopyOption.REPLACE_EXISTING);
    }

    /** @throws IOException si le fichier est illisible ou n'est pas une sauvegarde */
    public MementoSimulation lire(Path fichier) throws IOException {
        try (ObjectInputStream entree = new ObjectInputStream(Files.newInputStream(fichier))) {
            entree.setObjectInputFilter(FILTRE);
            if (entree.readObject() instanceof MementoSimulation memento) {
                return memento;
            }
            throw new IOException("ce fichier n'est pas une sauvegarde de simulation");
        } catch (ClassNotFoundException e) {
            throw new IOException("sauvegarde incompatible : " + e.getMessage(), e);
        }
    }
}
