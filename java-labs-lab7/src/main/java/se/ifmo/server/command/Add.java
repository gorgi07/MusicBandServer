package se.ifmo.server.command;

import se.ifmo.common.api.Callback;
import se.ifmo.common.api.Request;
import se.ifmo.common.command.Command;
import se.ifmo.common.command.annotation.RequiredElem;
import se.ifmo.server.collection.CollectionManager;

/**
 * Command that adds new element to the collection.
 */
@RequiredElem
public class Add extends Command {
    public Add() {
        super("add", "Add a new element", "add");
    }

    /**
     * {@inheritDoc}
     * <p>
     * Adds all elements from {@code Request.Body} to the collection.
     */
    @Override
    public Callback run(Request.Body body) {
        CollectionManager.getInstance().add(body.getBands().getFirst());
        return new Callback("Successfully added new band");
    }
}
