package se.ifmo.common.api;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serial;
import java.io.Serializable;

/**
 * Class which used as DTO for user instance.
 * <p>
 * Doesn't implement hashing by default.
 * </p>
 */
@Getter
@Setter
@ToString
public final class User implements Serializable {
    @Serial
    private static final long serialVersionUID = -2906333710480303646L;

    private Long id;

    private String login;

    private String password;

    private transient String salt;

    /**
     * @param id       the unique identifier of the user.
     * @param login    the username of the user.
     * @param password the password of the user.
     */
    public User(Long id, String login, String password, String salt) {
        this.id = id;
        this.login = login;
        this.password = password;
        this.salt = salt;
    }

    /**
     * @param login    the username of the user.
     * @param password the password of the user.
     */
    public User(String login, String password) {
        this.login = login;
        this.password = password;
    }
}
