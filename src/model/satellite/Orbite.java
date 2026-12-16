package model.satellite;

/** Facon dont un satellite se deplace (patron Strategy). */
public interface Orbite {
    void avancer(Satellite satellite);
}
