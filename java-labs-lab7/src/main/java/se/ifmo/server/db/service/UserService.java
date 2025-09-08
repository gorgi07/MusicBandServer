package se.ifmo.server.db.service;

import ch.qos.logback.classic.Logger;
import org.slf4j.LoggerFactory;
import se.ifmo.common.api.User;
import se.ifmo.common.crypto.MD2Hash;
import se.ifmo.server.db.QueryManager;
import se.ifmo.server.db.query.UserQuery;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserService {
    private static final Logger log = (Logger) LoggerFactory.getLogger(UserService.class);
    private static volatile UserService instance;

    private UserService() {

    }

    public static UserService getInstance() {
        if (instance == null) {
            synchronized (UserService.class) {
                if (instance == null) {
                    instance = new UserService();
                }
            }
        }
        return instance;
    }

    public synchronized User insert(User user, String salt) {
        try (PreparedStatement query = QueryManager.getInstance().prepare(UserQuery.INSERT.getQuery())) {
            query.setString(1, user.getLogin());
            query.setString(2, MD2Hash.hash(user.getPassword() + salt));
            query.setString(3, salt);

            try (ResultSet res = query.executeQuery()) {
                if (res.next()) {
                    user.setId(res.getLong("id"));
                } else throw new SQLException("User creation failed, can't retrieve id.");
            }
            log.info("User created: {}", user);
            return user;
        } catch (SQLException e) {
            log.error("Error while inserting user: {}", e.getMessage());
            return null;
        }
    }

    public synchronized boolean isValidPassword(String login, String password) {
        User user = getByLogin(login);
        if (user == null) {
            return false;
        }

        return user.getPassword().equals(MD2Hash.hash(password+user.getSalt()));
    }

    public synchronized boolean existsByLogin(String login) {
        try (PreparedStatement query = QueryManager.getInstance().prepare(UserQuery.COUNT_BY_LOGIN.getQuery())) {
            query.setString(1, login);
            try (ResultSet res = query.executeQuery()) {
                return res.next() && res.getInt(1) > 0;
            }
        } catch (SQLException e) {
            log.error("Error checking existence of a user by id: {}\n", e.getMessage());
            return false;
        }
    }

    public synchronized User getByLogin(String login) {
        try (PreparedStatement query = QueryManager.getInstance().prepare(UserQuery.SELECT_BY_ID.getQuery())) {
            query.setString(1, login);

            try (ResultSet res = query.executeQuery()) {
                if (res.next()) {
                    return map(res);
                }
            }
        } catch (SQLException e) {
            log.error("Error while getting user by login: {}\n", e.getMessage());
            return null;
        }
        return null;
    }

    private User map(ResultSet res) throws SQLException {
        if (res == null) return null;
        return new User(res.getLong("id"), res.getString("login"), res.getString("password"), res.getString("salt"));
    }
}
