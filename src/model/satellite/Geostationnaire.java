package model.satellite;

/** Le satellite reste au-dessus du meme point. */
public class Geostationnaire implements Orbite {

    @Override
    public void avancer(Satellite satellite) {
        // Immobile par rapport a la Terre : rien a faire.
    }
}
