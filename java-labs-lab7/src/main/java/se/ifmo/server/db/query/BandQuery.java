package se.ifmo.server.db.query;

import lombok.Getter;

@Getter
public enum BandQuery {
    SELECT_ALL("SELECT id, uid, creation_date, name, x, y, number_of_participants, singles_count, description, genre, label FROM music_band"),
    SELECT_BY_ID("SELECT id, uid, creation_date, name, x, y, number_of_participants, singles_count, description, genre, label FROM music_band WHERE id = ?"),
    INSERT("INSERT INTO music_band (uid, name, x, y, number_of_participants, singles_count, description, genre, label)" +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) returning id, creation_date"),
    REMOVE_BY_ID("DELETE FROM music_band WHERE id = ?"),
    REMOVE_BY_UID("DELETE FROM music_band WHERE uid = ?"),
    UPDATE_BY_ID("UPDATE music_band SET name = ?, x = ?, y = ?, number_of_participants = ?, singles_count = ?, " +
            "description = ?, genre = ?, label = ? WHERE id = ?");

    private final String query;

    BandQuery(String query) {
        this.query = query;
    }
}
