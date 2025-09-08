package se.ifmo.server.command;

import se.ifmo.common.api.Callback;
import se.ifmo.common.api.Request;
import se.ifmo.common.command.Command;
import se.ifmo.common.command.annotation.RequiredArgs;
import se.ifmo.common.command.annotation.RequiredElem;
import se.ifmo.common.model.MusicBand;
import se.ifmo.server.collection.CollectionManager;
import se.ifmo.server.db.service.BandService;

/**
 * Command that used for updating element by its id.
 */
@RequiredElem
@RequiredArgs
public class Update extends Command {
    public Update() {
        super("update", "Updates existing element according to provided id", "update 8");
    }

    /**
     * {@inheritDoc}
     * Tries to find element by id, and if element exists - replaces if with provided element.
     */
    @Override
    public Callback run(Request.Body body) {
        try {
            long id = Long.parseLong(body.getArgs()[0]);
            if (id < 1) return new Callback("Id must be greater than 0");

            MusicBand toUpdate = BandService.getInstance().getById(id);

            if (toUpdate == null) {
                return new Callback("Failed to find element with id " + id);
            }

            if (!toUpdate.getOwnerId().equals(body.getUser().getId())) {
                return new Callback("You can only update your own elements (your id is " + body.getUser().getId() + ")");
            }

            CollectionManager.getInstance().update(id, body.getBands().getFirst());

            return new Callback("Element with id " + id + " was updated");
        } catch (NumberFormatException e) {
            return new Callback("Provided argument is not a number");
        }
    }
}
