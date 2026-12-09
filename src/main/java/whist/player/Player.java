package whist.player;

import java.util.Objects;
import whist.model.Card;
import whist.model.Hand;
import whist.model.PlayContext;
import whist.model.Seat;

/**
 * A participant at the table. Subclasses decide HOW a card is chosen:
 * a human picks with the mouse, a computer asks its strategy.
 */
public abstract class Player {
    public static final int MAX_NAME_LENGTH = 20;

    private final String name;
    private final Seat seat;
    private final Hand hand = new Hand();

    protected Player(String name, Seat seat) {
        this.name = validateName(name);
        this.seat = Objects.requireNonNull(seat, "seat");
    }

    public static String validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Player name must not be empty.");
        }
        String n = name.trim();
        if (n.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException("Player name must be at most " + MAX_NAME_LENGTH + " characters.");
        }
        for (int i = 0; i < n.length(); i++) {
            if (Character.isISOControl(n.charAt(i))) {
                throw new IllegalArgumentException("Player name must not contain control characters.");
            }
        }
        return n;
    }

    public String getName() { return name; }
    public Seat getSeat() { return seat; }
    public Hand getHand() { return hand; }

    /** Chooses the next card to play. Called by the game through a Player reference. */
    public abstract Card selectCard(PlayContext context);

    /** True if this player's turn must wait for user input. */
    public abstract boolean needsUserInput();

    /** Short description shown in the GUI, e.g. "You" or "Computer (Basic)". */
    public abstract String getTypeLabel();

    @Override
    public String toString() { return name + " (" + seat.displayName() + ")"; }
}
