package whist.logic;

import whist.model.Card;
import whist.model.Seat;
import whist.model.Trick;

/** What happened after one successful play. */
public final class PlayResult {
    private final Seat seat;
    private final Card card;
    private final Trick completedTrick;
    private final HandResult handResult;

    public PlayResult(Seat seat, Card card, Trick completedTrick, HandResult handResult) {
        this.seat = seat;
        this.card = card;
        this.completedTrick = completedTrick;
        this.handResult = handResult;
    }

    public Seat getSeat() { return seat; }
    public Card getCard() { return card; }
    /** The trick this card completed, or null. */
    public Trick getCompletedTrick() { return completedTrick; }
    /** The hand result if this card ended the hand, or null. */
    public HandResult getHandResult() { return handResult; }
    public boolean completedTrick() { return completedTrick != null; }
    public boolean completedHand() { return handResult != null; }
}
