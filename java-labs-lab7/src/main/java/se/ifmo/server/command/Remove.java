package se.ifmo.server.command;

import se.ifmo.common.api.Callback;
import se.ifmo.common.api.Request;
import se.ifmo.common.command.Command;
import se.ifmo.common.command.annotation.RequiredArgs;
import se.ifmo.common.model.MusicBand;
import se.ifmo.server.collection.CollectionManager;
import se.ifmo.server.db.service.BandService;

/**
 * Command that used for removing elements by its id.
 */
@RequiredArgs
public class Remove extends Command {
    public Remove() {
        super("remove_by_id", "Removes element from collection by its id", "remove 3");
    }


    /**
     * {@inheritDoc}
     * <p>
     * Tries to delete element by its id and tells whether deletion was successful.
     */
    @Override
    public Callback run(Request.Body body) {
        try {
            long id = Long.parseLong(body.getArgs()[0]);
            if (id < 1) return new Callback("Id must be greater than 0");

            MusicBand toRemove = BandService.getInstance().getById(id);

            if (toRemove == null) {
                return new Callback("Failed to find element with id " + id);
            }

            if (!toRemove.getOwnerId().equals(body.getUser().getId())) {
                return new Callback("You can only delete your own elements (your id is " + body.getUser().getId() + ")");
            }

            CollectionManager.getInstance().remove(id);

            return new Callback("Successfully removed element with id " + id);
        } catch (NumberFormatException e) {
            return new Callback("Provided argument is not a number");
        }
    }
}
