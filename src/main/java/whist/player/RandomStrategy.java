package whist.player;

import java.util.List;
import java.util.Objects;
import java.util.Random;
import whist.model.Card;
import whist.model.PlayContext;

/** Easy opponent: plays a random legal card. */
public final class RandomStrategy implements PlayStrategy {
    private final Random random;

    public RandomStrategy(Random random) { this.random = Objects.requireNonNull(random); }

    @Override public String getId() { return "RANDOM"; }
    @Override public String getDisplayName() { return "Easy"; }

    @Override
    public Card choose(PlayContext context) {
        List<Card> legal = context.getLegalCards();
        return legal.get(random.nextInt(legal.size()));
    }
}
