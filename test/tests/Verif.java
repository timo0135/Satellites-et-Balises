package tests;

import java.util.Objects;

/** Petites verifications, sans bibliothèque externe. */
final class Verif {
    private static int total;
    private static int echecs;

    private Verif() {
    }

    static void vrai(boolean condition, String quoi) {
        total++;
        if (!condition) {
            echecs++;
            System.out.println("  ECHEC : " + quoi);
        }
    }

    static void egal(Object attendu, Object obtenu, String quoi) {
        vrai(Objects.equals(attendu, obtenu), quoi + " (attendu " + attendu + ", obtenu " + obtenu + ")");
    }

    static void proche(double attendu, double obtenu, String quoi) {
        vrai(Math.abs(attendu - obtenu) < 1e-9, quoi + " (attendu " + attendu + ", obtenu " + obtenu + ")");
    }

    static void refuse(Class<? extends Throwable> type, Action action, String quoi) {
        try {
            action.executer();
            vrai(false, quoi + " : une erreur etait attendue");
        } catch (Throwable t) {
            vrai(type.isInstance(t), quoi + " : " + t);
        }
    }

    interface Action {
        void executer() throws Exception;
    }

    static int total() {
        return total;
    }

    static int echecs() {
        return echecs;
    }
}
