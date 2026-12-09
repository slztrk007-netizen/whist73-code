package whist.logic;

import java.util.Objects;
import whist.model.Card;
import whist.model.Seat;

/** One card played by one seat, in the order it happened. */
public final class PlayRecord {
    private final Seat seat;
    private final Card card;

    public PlayRecord(Seat seat, Card card) {
        this.seat = Objects.requireNonNull(seat);
        this.card = Objects.requireNonNull(card);
    }

    public Seat getSeat() { return seat; }
    public Card getCard() { return card; }

    @Override public String toString() { return seat.getCode() + ":" + card.code(); }
}
