package se.ifmo.server.db.service;

import ch.qos.logback.classic.Logger;
import org.slf4j.LoggerFactory;
import se.ifmo.common.model.Coordinates;
import se.ifmo.common.model.Label;
import se.ifmo.common.model.MusicBand;
import se.ifmo.common.model.MusicGenre;
import se.ifmo.server.db.QueryManager;
import se.ifmo.server.db.query.BandQuery;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BandService {
    private static final Logger log = (Logger) LoggerFactory.getLogger(BandService.class);
    private static volatile BandService instance;

    private BandService() {

    }

    public static synchronized BandService getInstance() {
        if (instance == null) {
            synchronized (BandService.class) {
                if (instance == null) {
                    instance = new BandService();
                }
            }
        }
        return instance;
    }

    public synchronized List<MusicBand> getAll() {
        List<MusicBand> bands = new ArrayList<>();
        try (PreparedStatement query = QueryManager.getInstance().prepare(BandQuery.SELECT_ALL.getQuery())) {
            ResultSet res = query.executeQuery();
            while (res.next()) {
                MusicBand band = map(res);
                if (band != null)
                    bands.add(band);
            }
        } catch (SQLException e) {
            log.error("Error retrieving collection from database: {}\n", e.getMessage());
        }
        return bands;
    }

    public synchronized MusicBand getById(Long id) {
        try (PreparedStatement query = QueryManager.getInstance().prepare(BandQuery.SELECT_BY_ID.getQuery())) {
            query.setLong(1, id);
            ResultSet res = query.executeQuery();
            if (res.next()) {
                return map(res);
            }
            return null;
        } catch (SQLException e) {
            log.error("Error retrieving element by its id from database: {}\n", e.getMessage());
            return null;
        }
    }

    public synchronized MusicBand insert(MusicBand band) {
        try (PreparedStatement query = QueryManager.getInstance().prepare(BandQuery.INSERT.getQuery())) {
            query.setLong(1, band.getOwnerId());
            query.setString(2, band.getName());
            query.setFloat(3, band.getCoordinates().getX());
            query.setDouble(4, band.getCoordinates().getY());
            query.setInt(5, band.getNumberOfParticipants());
            query.setLong(6, band.getSinglesCount());
            query.setString(7, band.getDescription());
            query.setString(8, band.getGenre() == null ? null : band.getGenre().name());
            query.setInt(9, band.getLabel().getBands());

            try (ResultSet res = query.executeQuery()) {
                if (res.next()) {
                    band.setId(res.getLong("id"));
                    band.setCreationDate(res.getTimestamp("creation_date").toLocalDateTime());
                } else throw new SQLException("Band creation failed, can't retrieve id and creation date.");
            }
            log.info("Band created: {}.", band);
            return band;
        } catch (SQLException e) {
            log.error("Error saving new element to database: {}\n", e.getMessage());
            return null;
        }
    }

    public synchronized boolean updateById(Long id, MusicBand band) {
        try (PreparedStatement query = QueryManager.getInstance().prepare(BandQuery.UPDATE_BY_ID.getQuery())) {
            query.setString(1, band.getName());
            query.setFloat(2, band.getCoordinates().getX());
            query.setDouble(3, band.getCoordinates().getY());
            query.setInt(4, band.getNumberOfParticipants());
            query.setLong(5, band.getSinglesCount());
            query.setString(6, band.getDescription());
            query.setString(7, band.getGenre() == null ? null : band.getGenre().name());
            query.setInt(8, band.getLabel().getBands());

            query.setLong(9, id);

            query.executeUpdate();
            return true;
        } catch (SQLException e) {
            log.error("Error updating element in database: {}\n", e.getMessage());
            return false;
        }
    }

    public synchronized boolean removeById(long id) {
        try (PreparedStatement query = QueryManager.getInstance().prepare(BandQuery.REMOVE_BY_ID.getQuery())) {
            query.setLong(1, id);
            query.executeUpdate();
            return true;
        } catch (SQLException e) {
            log.error("Error deleting element by it's from database: {}\n", e.getMessage());
            return false;
        }
    }

    public synchronized void removeByOwner(Long ownerId) {
        try (PreparedStatement query = QueryManager.getInstance().prepare(BandQuery.REMOVE_BY_UID.getQuery())) {
            query.setLong(1, ownerId);
            query.executeUpdate();
        } catch (SQLException e) {
            log.error("Error deleting elements by owner id from database: {}\n", e.getMessage());
        }
    }

    private MusicBand map(ResultSet res) throws SQLException {
        if (res == null) return null;
        return new MusicBand.MusicBandBuilder().
                setId(res.getLong("id")).
                setOwnerId(res.getLong("uid")).
                setCreationDate(res.getTimestamp("creation_date").toLocalDateTime()).
                setName(res.getString("name")).
                setCoordinates(
                        new Coordinates(res.getFloat("x"), res.getDouble("y"))
                ).
                setNumberOfParticipants(res.getInt("number_of_participants")).
                setSinglesCount(res.getLong("singles_count")).
                setGenre(res.getString("genre") == null ? null :
                        MusicGenre.valueOf(res.getString("genre"))).
                setLabel(new Label(res.getInt("label"))).
                build();
    }
}
