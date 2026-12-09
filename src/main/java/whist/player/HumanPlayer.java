package whist.player;

import whist.model.Card;
import whist.model.PlayContext;
import whist.model.Seat;

/** The user. The GUI stores the clicked card; the game then asks for it via selectCard. */
public final class HumanPlayer extends Player {
    private Card pendingChoice;

    public HumanPlayer(String name, Seat seat) {
        super(name, seat);
    }

    public void choose(Card card) {
        if (card == null) throw new IllegalArgumentException("No card selected.");
        if (!getHand().contains(card)) throw new IllegalArgumentException("You do not hold " + card + ".");
        pendingChoice = card;
    }

    public boolean hasPendingChoice() { return pendingChoice != null; }

    @Override
    public Card selectCard(PlayContext context) {
        if (pendingChoice == null) {
            throw new IllegalStateException("Waiting for " + getName() + " to choose a card.");
        }
        Card c = pendingChoice;
        pendingChoice = null; // a choice is used once, even if the game rejects it
        return c;
    }

    @Override public boolean needsUserInput() { return true; }
    @Override public String getTypeLabel() { return "You"; }
}
