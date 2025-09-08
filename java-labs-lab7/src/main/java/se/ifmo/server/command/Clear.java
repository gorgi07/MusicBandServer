package se.ifmo.server.command;

import se.ifmo.common.api.Callback;
import se.ifmo.common.api.Request;
import se.ifmo.common.command.Command;
import se.ifmo.server.collection.CollectionManager;

/**
 * Command that clears current collection.
 */
public class Clear extends Command {
    public Clear() {
        super("clear", "Removes all elements from the collection", "clear");
    }

    /**
     * {@inheritDoc}
     * <p>
     * Clears current collection.
     */
    @Override
    public Callback run(Request.Body body) {
        System.out.println("Ask to clear with id " + body.getUser().getId());
        CollectionManager.getInstance().clear(body.getUser().getId());
        return new Callback("Your elements were cleared");
    }
}
