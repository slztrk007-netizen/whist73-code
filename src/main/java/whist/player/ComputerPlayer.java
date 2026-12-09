package whist.player;

import java.util.Objects;
import whist.model.Card;
import whist.model.PlayContext;
import whist.model.Seat;

/** A computer-controlled player that delegates the decision to a PlayStrategy. */
public final class ComputerPlayer extends Player {
    private final PlayStrategy strategy;

    public ComputerPlayer(String name, Seat seat, PlayStrategy strategy) {
        super(name, seat);
        this.strategy = Objects.requireNonNull(strategy, "strategy");
    }

    public PlayStrategy getStrategy() { return strategy; }

    @Override
    public Card selectCard(PlayContext context) {
        if (context.getLegalCards().isEmpty()) {
            throw new IllegalStateException(getName() + " has no legal card to play.");
        }
        Card c = strategy.choose(context);
        if (!context.getLegalCards().contains(c)) {
            throw new IllegalStateException("Strategy " + strategy.getId() + " chose an illegal card " + c);
        }
        return c;
    }

    @Override public boolean needsUserInput() { return false; }
    @Override public String getTypeLabel() { return "Computer (" + strategy.getDisplayName() + ")"; }
}
