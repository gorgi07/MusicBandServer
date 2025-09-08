package se.ifmo.server.config;

import lombok.Getter;

/**
 * Stores program config.
 * <p>
 * Stores collection path.
 * </p>
 */
@Getter
public class DBConfig {
    private String url;
    private String user;
    private String password;

    /**
     * Constructs new instance of {@code Config} with provided args.
     */
    public DBConfig(String arg) {
        parseArg(arg);
    }

    private void parseArg(String postgresLink) {
        if (postgresLink == null) {
            throw new IllegalArgumentException("No arguments given.");
        }

        String[] split = postgresLink.split(":");
        if (split.length != 5) {
            throw new IllegalArgumentException("Invalid postgres link. Provide link in format <host>:<port>:<database_name>:<user>:<password>");
        }
        url = "jdbc:postgresql://%s:%s/%s?ssl=false".formatted(
                split[0],
                split[1],
                split[2]
        );
        user = split[3];
        password = split[4];
    }
}
