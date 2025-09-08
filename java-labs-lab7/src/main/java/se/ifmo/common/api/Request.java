package se.ifmo.common.api;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import se.ifmo.common.model.MusicBand;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * {@code Record} which used as DTO for transferring arguments to a command.
 *
 * <p>
 * Has two separate parts: command name and body, so command can receive only {@code Request.Body} with only
 * useful information.
 * </p>
 */
@Getter
@ToString
public final class Request implements Serializable {
    @Serial
    private static final long serialVersionUID = 4097077704128027294L;

    private final String command;
    private final Body body;

    public Request(String command, Body body) {
        this.command = command;
        this.body = body;
    }

    /**
     * {@code Class} which used as DTO for storing request meta information.
     */
    @Getter
    public static final class Body implements Serializable {
        private final String[] args;
        private final List<MusicBand> bands;
        @Setter
        private User user;

        public Body(String[] args, List<MusicBand> bands, User user) {
            this.args = args;
            this.bands = bands;
            this.user = user;
        }
    }
}
