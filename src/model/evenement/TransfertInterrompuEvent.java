package model.evenement;

import eventHandler.AbstractEvent;
import model.Simulation;
import model.communication.Transfert;

/** La liaison a ete perdue avant la fin : la balise garde ses donnees. */
public class TransfertInterrompuEvent extends AbstractEvent {
	private static final long serialVersionUID = 1L;

	private final transient Transfert transfert;

	public TransfertInterrompuEvent(Simulation source, Transfert transfert) {
		super(source);
		this.transfert = transfert;
	}

	public Transfert getTransfert() {
		return transfert;
	}

	@Override
	public void sendTo(Object target) {
		((SimulationListener) target).transfertInterrompu(this);
	}
}
