package whist.player;

import whist.model.Card;
import whist.model.PlayContext;

/** How a computer player chooses among its legal cards. */
public interface PlayStrategy {
    String getId();

    String getDisplayName();

    /** Must return one of {@code context.getLegalCards()}. */
    Card choose(PlayContext context);
}
