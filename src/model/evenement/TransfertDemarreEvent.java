package model.evenement;

import eventHandler.AbstractEvent;
import model.Simulation;
import model.communication.Transfert;

/** Une liaison vient d'etre etablie entre une balise et un satellite. */
public class TransfertDemarreEvent extends AbstractEvent {
	private static final long serialVersionUID = 1L;

	private final transient Transfert transfert;

	public TransfertDemarreEvent(Simulation source, Transfert transfert) {
		super(source);
		this.transfert = transfert;
	}

	public Transfert getTransfert() {
		return transfert;
	}

	@Override
	public void sendTo(Object target) {
		((SimulationListener) target).transfertDemarre(this);
	}
}
