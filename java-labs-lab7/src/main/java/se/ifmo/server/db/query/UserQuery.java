package se.ifmo.server.db.query;

import lombok.Getter;

@Getter
public enum UserQuery {
    SELECT_BY_ID("SELECT id, login, password, salt FROM server_user WHERE login = ?"),
    INSERT("INSERT INTO server_user (login, password, salt) VALUES (?, ?, ?) returning id"),
    COUNT_BY_LOGIN("SELECT COUNT(*) FROM server_user WHERE login = ?"),;

    private final String query;

    UserQuery(String query) {
        this.query = query;
    }
}
