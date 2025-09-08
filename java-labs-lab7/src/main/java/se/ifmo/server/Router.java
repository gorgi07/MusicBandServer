package se.ifmo.server;

import ch.qos.logback.classic.Logger;
import org.apache.commons.lang3.RandomStringUtils;
import org.slf4j.LoggerFactory;
import se.ifmo.common.api.Callback;
import se.ifmo.common.api.Request;
import se.ifmo.common.api.User;
import se.ifmo.common.command.Command;
import se.ifmo.common.command.CommandRegistry;
import se.ifmo.server.db.service.UserService;

import javax.security.auth.login.CredentialException;

/**
 * Singleton class for routing requests on server side.
 */
public class Router {
    private static Logger log = (Logger) LoggerFactory.getLogger(Router.class);
    private static Router instance;

    private Router() {
    }

    /**
     * Method that returns instance of a class.
     * <p>
     * If instance is null it will create it. Otherwise, it'll return existing instance.
     * </p>
     *
     * @return {@code Router} representing current instance.
     */
    public static Router getInstance() {
        return instance == null ? instance = new Router() : instance;
    }

    /**
     * The {@code route(Request)} is responsible for routing requests to their {@link Command} based on command name.
     *
     * @param req the request to be sent.
     * @return {@link Callback} representing the result of this operation.
     */
    public Callback route(Request req) {
        Command command = CommandRegistry.getInstance().getCommand(req.getCommand());

        if (command == null) {
            return Callback.unknownCommand();
        }

        try {
            User user = authenticate(req.getBody());
            req.getBody().setUser(user);

            req.getBody().getBands().forEach(band -> band.setOwnerId(user.getId()));

            return command.run(req.getBody());
        } catch (CredentialException e) {
            log.info("Client tried to login and failed: {}", e.getMessage());
            return new Callback(e.getMessage());
        } catch (RuntimeException e) {
            log.error("Routing error: ", e);
            return new Callback("Error executing command.");
        }
    }

    private User authenticate(Request.Body body) throws CredentialException {
        if (body.getUser() == null)
            throw new CredentialException("You must provide credentials. Authorization failed.");
        if (body.getUser().getLogin().isBlank())
            throw new CredentialException("Username cannot be empty. Authorization failed.");
        if (body.getUser().getPassword().isBlank())
            throw new CredentialException("Password cannot be empty. Authorization failed.");
        User user = UserService.getInstance().getByLogin(body.getUser().getLogin());

        if (user == null) {
            String salt = RandomStringUtils.secure().next(6, true, true);
            user = UserService.getInstance().insert(body.getUser(), salt);
        }

        if (user == null)
            throw new CredentialException("Server internal error. Authorization failed.");

        if (!UserService.getInstance().isValidPassword(user.getLogin(), body.getUser().getPassword()))
            throw new CredentialException("Incorrect password. Authorization failed.");

        return user;
    }
}
