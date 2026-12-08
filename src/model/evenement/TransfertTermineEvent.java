package model.evenement;

import eventHandler.AbstractEvent;
import model.Simulation;
import model.communication.Transfert;

/** Les donnees ont ete remises au satellite. */
public class TransfertTermineEvent extends AbstractEvent {
	private static final long serialVersionUID = 1L;

	private final transient Transfert transfert;

	public TransfertTermineEvent(Simulation source, Transfert transfert) {
		super(source);
		this.transfert = transfert;
	}

	public Transfert getTransfert() {
		return transfert;
	}

	@Override
	public void sendTo(Object target) {
		((SimulationListener) target).transfertTermine(this);
	}
}
