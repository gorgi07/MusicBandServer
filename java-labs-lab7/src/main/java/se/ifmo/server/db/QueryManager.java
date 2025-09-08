package se.ifmo.server.db;

import ch.qos.logback.classic.Logger;
import lombok.Setter;
import org.slf4j.LoggerFactory;
import se.ifmo.server.config.DBConfig;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class QueryManager {
    private static final Logger log = (Logger) LoggerFactory.getLogger(QueryManager.class);
    private static volatile QueryManager instance;

    @Setter
    private static DBConfig DBConfig;

    private Connection connection;

    private QueryManager() {
        try {
            connection = DriverManager.getConnection(
                    DBConfig.getUrl(),
                    DBConfig.getUser(),
                    DBConfig.getPassword()
            );
        } catch (SQLException e) {
            log.error("Failed to connect to database: {}", e.getMessage());
            System.exit(1);
        }
    }

    public static synchronized QueryManager getInstance() throws SQLException {
        if (instance == null || instance.connection.isClosed()) {
            synchronized (QueryManager.class) {
                if (instance == null || instance.connection.isClosed()) {
                    instance = new QueryManager();
                }
            }
        }
        return instance;
    }

    public synchronized PreparedStatement prepare(String sql) throws SQLException {
        return connection.prepareStatement(sql);
    }

    public synchronized PreparedStatement prepare(String sql, Object... params) throws SQLException {
        PreparedStatement preparedStatement = prepare(sql);
        for (int i = 0; i < params.length; i++) {
            preparedStatement.setObject(i + 1, params[i]);
        }
        return preparedStatement;
    }
}
