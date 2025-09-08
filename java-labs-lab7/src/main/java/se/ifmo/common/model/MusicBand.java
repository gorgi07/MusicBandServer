package se.ifmo.common.model;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serial;
import java.io.Serializable;

/**
 * Represents main collection element.
 * It doesn't have public constructor, so in order to create instance of a {@code MusicBand} {@link MusicBandBuilder}
 * must be used.
 */
@Getter
@Setter
@ToString
@EqualsAndHashCode
public class MusicBand implements Comparable<MusicBand>, Serializable {
    @Serial
    private static final long serialVersionUID = -8308774063105741231L;
    private java.time.LocalDateTime creationDate;
    private Long id;
    private Long ownerId;
    private String name;
    private Coordinates coordinates;
    private int numberOfParticipants;
    private Long singlesCount;
    private String description;
    private MusicGenre genre;
    private Label label;

    private MusicBand() {
        super();
    }

    private MusicBand(MusicBandBuilder builder) {
        id = builder.band.getId();
        ownerId = builder.band.getOwnerId();
        creationDate = builder.band.getCreationDate();
        name = builder.band.getName();
        coordinates = builder.band.getCoordinates();
        numberOfParticipants = builder.band.getNumberOfParticipants();
        singlesCount = builder.band.getSinglesCount();
        description = builder.band.getDescription();
        genre = builder.band.getGenre();
        label = builder.band.getLabel();
    }

    /**
     * Compare done by field {@code numberOfParticipants}
     */
    @Override
    public int compareTo(MusicBand other) {
        return Integer.compare(numberOfParticipants, other.numberOfParticipants);
    }

    /**
     * @throws IllegalArgumentException if name is null of empty.
     */
    public void setName(String name) throws IllegalArgumentException {
        if (name == null || name.trim().isEmpty())
            throw new IllegalArgumentException("Name cannot be null or empty.");
        this.name = name;
    }


    /**
     * @throws IllegalArgumentException if coordinates is null.
     */
    public void setCoordinates(Coordinates coordinates) throws IllegalArgumentException {
        if (coordinates == null)
            throw new IllegalArgumentException("Coordinates cannot be null.");
        this.coordinates = coordinates;
    }

    /**
     * @throws IllegalArgumentException if number of participants is < 0.
     */
    public void setNumberOfParticipants(int numberOfParticipants) throws IllegalArgumentException {
        if (numberOfParticipants < 0)
            throw new IllegalArgumentException("Number of participants cannot be negative.");
        this.numberOfParticipants = numberOfParticipants;
    }

    /**
     * @throws IllegalArgumentException if singles count is < 0.
     */
    public void setSinglesCount(Long singlesCount) throws IllegalArgumentException {
        if (singlesCount == null)
            throw new IllegalArgumentException("Singles count cannot be null.");
        if (singlesCount < 0)
            throw new IllegalArgumentException("Singles count cannot be negative.");
        this.singlesCount = singlesCount;
    }

    /**
     * @throws IllegalArgumentException if label is empty.
     */
    public void setLabel(Label label) throws IllegalArgumentException {
        if (label == null)
            throw new IllegalArgumentException("Label cannot be null.");
        this.label = label;
    }

    /**
     * {@code static} class which represents collection builder.
     * <p>
     * Using set methods must be filled all desired fields according to their constraints. In order to create
     * new instance of {@code MusicBand} {@link MusicBandBuilder#build()} need to be called.
     * </p>
     */
    public static class MusicBandBuilder {
        private final MusicBand band = new MusicBand();

        public MusicBandBuilder setId(Long id) {
            band.setId(id);
            return this;
        }

        public MusicBandBuilder setOwnerId(Long ownerId) {
            band.setOwnerId(ownerId);
            return this;
        }

        public MusicBandBuilder setCreationDate(java.time.LocalDateTime creationDate) {
            band.setCreationDate(creationDate);
            return this;
        }

        public MusicBandBuilder setName(String name) throws IllegalArgumentException {
            band.setName(name);
            return this;
        }

        public MusicBandBuilder setCoordinates(Coordinates coordinates) throws IllegalArgumentException {
            band.setCoordinates(coordinates);
            return this;
        }

        public MusicBandBuilder setNumberOfParticipants(int numberOfParticipants) throws IllegalArgumentException {
            band.setNumberOfParticipants(numberOfParticipants);
            return this;
        }

        public MusicBandBuilder setSinglesCount(Long singlesCount) {
            band.setSinglesCount(singlesCount);
            return this;
        }

        public MusicBandBuilder setDescription(String description) {
            band.setDescription(description);
            return this;
        }

        public MusicBandBuilder setGenre(MusicGenre genre) {
            band.setGenre(genre);
            return this;
        }

        public MusicBandBuilder setLabel(Label label) throws IllegalArgumentException {
            band.setLabel(label);
            return this;
        }

        /**
         * Creates new instance of {@code MusicBand} filling it with values that were set before.
         *
         * @return new instance of {@code MusicBand}.
         */
        public MusicBand build() {
            return new MusicBand(this);
        }
    }
}
