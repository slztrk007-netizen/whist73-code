package whist.rules;

import java.util.Map;
import whist.model.Card;
import whist.model.Seat;
import whist.model.Suit;
import whist.model.Trick;

/** Highest trump wins; if no trump was played, the highest card of the led suit wins. */
public final class TrumpRanking implements TrickRanking {

    @Override
    public Seat winnerOf(Trick trick, Suit trump) {
        if (!trick.isComplete()) {
            throw new IllegalArgumentException("Trick is not complete");
        }
        return currentLeader(trick, trump);
    }

    @Override
    public Seat currentLeader(Trick trick, Suit trump) {
        Suit lead = trick.getLeadSuit();
        Seat best = null;
        Card bestCard = null;
        for (Map.Entry<Seat, Card> e : trick.getPlays().entrySet()) {
            Card c = e.getValue();
            if (bestCard == null || beats(c, bestCard, lead, trump)) {
                best = e.getKey();
                bestCard = c;
            }
        }
        return best;
    }

    static boolean beats(Card c, Card best, Suit lead, Suit trump) {
        boolean cTrump = c.getSuit() == trump;
        boolean bestTrump = best.getSuit() == trump;
        if (cTrump != bestTrump) return cTrump;
        if (c.getSuit() != best.getSuit()) return false; // off-suit discard never wins
        return c.getRank().compareTo(best.getRank()) > 0;
    }
}
