package whist.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * One trick: up to four cards played in clockwise order starting with the leader.
 * The winner is set once, by the game, after the fourth card.
 */
public final class Trick {
    public static final int PLAYERS = 4;

    private final Seat leader;
    private final Map<Seat, Card> plays = new LinkedHashMap<>();
    private Seat winner;

    public Trick(Seat leader) {
        this.leader = Objects.requireNonNull(leader, "leader");
    }

    public Seat getLeader() { return leader; }

    /** Seat expected to play next, or null when the trick is complete. */
    public Seat nextSeat() {
        if (isComplete()) return null;
        Seat s = leader;
        for (int i = 0; i < plays.size(); i++) s = s.next();
        return s;
    }

    public void addPlay(Seat seat, Card card) {
        Objects.requireNonNull(card, "card");
        if (isComplete()) {
            throw new IllegalStateException("The trick already has four cards");
        }
        if (seat != nextSeat()) {
            throw new IllegalStateException("Expected " + nextSeat() + " to play, not " + seat);
        }
        plays.put(seat, card);
    }

    public boolean isEmpty() { return plays.isEmpty(); }
    public boolean isComplete() { return plays.size() == PLAYERS; }
    public int size() { return plays.size(); }

    /** Suit of the first card, or null if no card has been played. */
    public Suit getLeadSuit() {
        Card lead = plays.get(leader);
        return lead == null ? null : lead.getSuit();
    }

    public Card cardOf(Seat seat) { return plays.get(seat); }

    /** Plays in the order they were made. */
    public Map<Seat, Card> getPlays() { return Collections.unmodifiableMap(new LinkedHashMap<>(plays)); }

    public Seat getWinner() { return winner; }

    public void setWinner(Seat winner) {
        if (!isComplete()) throw new IllegalStateException("Cannot set the winner of an unfinished trick");
        if (this.winner != null) throw new IllegalStateException("The winner is already set");
        this.winner = Objects.requireNonNull(winner, "winner");
    }
}
