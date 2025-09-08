package se.ifmo.server;

import ch.qos.logback.classic.Logger;
import org.slf4j.LoggerFactory;
import se.ifmo.common.command.CommandRegistry;
import se.ifmo.server.collection.CollectionManager;
import se.ifmo.server.command.*;
import se.ifmo.server.config.DBConfig;
import se.ifmo.server.db.QueryManager;
import se.ifmo.server.net.Server;

public class Main {
    private static final Logger logger = (Logger) LoggerFactory.getLogger(Main.class.getSimpleName());

    public static void main(String[] args) {
        try {
            run(args);
        } catch (IllegalArgumentException e) {
            logger.error("Server shutdown: {}", e.getMessage());
        }
    }

    private static void run(String[] args) {
        if (args.length == 0) {
            logger.info("Provide first argument string of format <host>:<port>:<database_name>:<user>:<password>.");
            return;
        }
        init(args);

        int port;

        if (args.length > 1) {
            port = Integer.parseInt(args[1]);
        } else {
            port = 8080;
            logger.info("Using standard port 8080");
        }

        new Server(port).run();
    }

    private static void init(String[] args) {
        QueryManager.setDBConfig(new DBConfig(args[0]));
        CollectionManager.getInstance().load();
        registerCommands();
    }

    private static void registerCommands() {
        CommandRegistry registry = CommandRegistry.getInstance();

        registry.registerCommand(new Add());
        registry.registerCommand(new AddIfMax());
        registry.registerCommand(new Clear());
        registry.registerCommand(new GetMeta());
        registry.registerCommand(new Info());
        registry.registerCommand(new PrintAscendingGenre());
        registry.registerCommand(new PrintDescending());
        registry.registerCommand(new PrintDescendingLabel());
        registry.registerCommand(new Remove());
        registry.registerCommand(new RemoveLower());
        registry.registerCommand(new Show());
        registry.registerCommand(new Update());
    }
}
