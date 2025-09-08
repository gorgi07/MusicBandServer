package se.ifmo.server.collection;

import ch.qos.logback.classic.Logger;
import lombok.Getter;
import org.slf4j.LoggerFactory;
import se.ifmo.common.model.MusicBand;
import se.ifmo.server.config.DBConfig;
import se.ifmo.server.db.service.BandService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Singleton class used for managing current collection.
 * <p>
 * Stores current collection in memory.
 * </p>
 */
public class CollectionManager {
    private static final Logger log = (Logger) LoggerFactory.getLogger(CollectionManager.class.getSimpleName());
    private static volatile CollectionManager instance;

    @Getter
    private final LocalDateTime initTime = LocalDateTime.now();
    private List<MusicBand> collection = Collections.synchronizedList(new ArrayList<>());

    private CollectionManager() {
    }

    /**
     * Method that returns instance of a class.
     * <p>
     * If instance is null it will create it. Otherwise, it'll return existing instance.
     * </p>
     *
     * @return {@code CollectionManager} representing current instance.
     * @throws IllegalStateException if config is not set.
     */
    public static synchronized CollectionManager getInstance() throws IllegalStateException {
        if (instance == null) {
            synchronized (CollectionManager.class) {
                if (instance == null) {
                    instance = new CollectionManager();
                }
            }
        }
        return instance;
    }

    public synchronized ArrayList<MusicBand> getCollection() {
        return new ArrayList<>(collection);
    }

    /**
     * Loads collection from file. File path is stored in provided {@link DBConfig}.
     */
    public synchronized void load() {
        this.collection = BandService.getInstance().getAll();
        log.info("Collection was successfully loaded with {} elements.", collection.size());
    }

    /**
     * Removes all elements from collection.
     */
    public synchronized void clear(Long ownerId) {
        BandService.getInstance().removeByOwner(ownerId);
        log.info("Collection was successfully cleared with {} elements.", collection.size());
        collection.removeIf(band -> band.getOwnerId().equals(ownerId));
    }

    /**
     * Adds new element to the collection.
     */
    public synchronized void add(MusicBand band) {
        MusicBand newBand = BandService.getInstance().insert(band);
        if (newBand != null) {
            collection.add(newBand);
        }
    }

    /**
     * Removes element from collection by its id.
     */
    public synchronized void remove(Long id) {
        boolean success = BandService.getInstance().removeById(id);
        if (success) {
            collection.removeIf(band -> band.getId().equals(id));
        }
    }

    /**
     * Updates element by its id.
     */
    public synchronized void update(long id, MusicBand band) {
        boolean success = BandService.getInstance().updateById(id, band);
        if (success) {
            collection.removeIf(elem -> elem.getId() == id);
            collection.add(BandService.getInstance().getById(id));
        }
    }
}
