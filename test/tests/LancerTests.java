package tests;

/** Lance toute la serie ; le code de retour vaut 1 si un test echoue. */
public class LancerTests {
    public static void main(String[] args) throws Exception {
        lancer("deplacements et entites", TestDeplacements::tout);
        lancer("instruments, mesures, memoire", TestMesures::tout);
        lancer("communication et transfert", TestCommunication::tout);
        lancer("langage de commandes", TestLangage::tout);
        lancer("sauvegarde et reprise", TestPersistance::tout);
        lancer("vues et evenements", TestVues::tout);
        System.out.println(Verif.total() + " verifications, " + Verif.echecs() + " echec(s)");
        System.exit(Verif.echecs() == 0 ? 0 : 1);
    }

    private static void lancer(String nom, Verif.Action serie) {
        System.out.println("- " + nom);
        try {
            serie.executer();
        } catch (Exception e) {
            Verif.vrai(false, "exception inattendue : " + e);
            e.printStackTrace();
        }
    }
}
