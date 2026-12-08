package eventHandler;

import java.util.EventObject;

/** Base des evenements (repris du TP) : chaque evenement sait quelle methode appeler chez l'ecouteur. */
public abstract class AbstractEvent extends EventObject {
	private static final long serialVersionUID = 1L;

	public AbstractEvent(Object source) {
		super(source);
	}

	public abstract void sendTo(Object target);
}
