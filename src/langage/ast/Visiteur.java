package langage.ast;

/** Patron Visitor : une methode par noeud, vide par defaut. */
public class Visiteur {
    public void visiterProgramme(Programme p) {
    }

    public void visiterCreerSatellite(CreerSatellite i) {
    }

    public void visiterCreerBalise(CreerBalise i) {
    }

    public void visiterSupprimer(Supprimer i) {
    }

    public void visiterVider(Vider i) {
    }

    public void visiterEquiper(Equiper i) {
    }

    public void visiterDesequiper(Desequiper i) {
    }

    public void visiterChangerDeplacement(ChangerDeplacement i) {
    }

    public void visiterChangerOrbite(ChangerOrbite i) {
    }

    public void visiterPlacer(Placer i) {
    }

    public void visiterRemonter(Remonter i) {
    }

    public void visiterColorer(Colorer i) {
    }

    public void visiterAvancer(Avancer i) {
    }

    public void visiterRepeter(Repeter i) {
    }
}
