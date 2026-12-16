package persistance;

import java.io.Serializable;

import model.communication.EtatTransfert;

/** Un transfert en cours. Les deux entites liees sont designees par leur identifiant. */
public record MementoTransfert(String idBalise, String idSatellite, int nombreMesures,
                               int pasEcoules, EtatTransfert etat) implements Serializable {
}
