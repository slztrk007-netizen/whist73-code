package whist.player;

import java.util.Comparator;
import java.util.List;
import whist.model.Card;
import whist.model.PlayContext;
import whist.model.Suit;

/**
 * Normal opponent with simple, explainable rules:
 * <ul>
 *   <li>Leading: an ace in a non-trump suit if held, otherwise the lowest card of the longest non-trump suit.</li>
 *   <li>Partner already winning: throw the lowest card (prefer non-trump).</li>
 *   <li>Otherwise: win with the cheapest card that takes the lead, or throw the lowest card.</li>
 * </ul>
 */
public final class BasicStrategy implements PlayStrategy {

    private static final Comparator<Card> BY_RANK = Comparator.comparing(Card::getRank);

    @Override public String getId() { return "BASIC"; }
    @Override public String getDisplayName() { return "Normal"; }

    @Override
    public Card choose(PlayContext ctx) {
        List<Card> legal = ctx.getLegalCards();
        Suit trump = ctx.getTrump();
        if (ctx.isLeading()) {
            return chooseLead(legal, trump);
        }
        if (ctx.partnerIsWinning()) {
            return lowestPreferNonTrump(legal, trump);
        }
        Card cheapestWinner = null;
        for (Card c : legal) {
            if (ctx.wouldWin(c) && (cheapestWinner == null || cheaper(c, cheapestWinner, trump))) {
                cheapestWinner = c;
            }
        }
        return cheapestWinner != null ? cheapestWinner : lowestPreferNonTrump(legal, trump);
    }

    private Card chooseLead(List<Card> legal, Suit trump) {
        for (Card c : legal) {
            if (c.getSuit() != trump && c.getRank() == whist.model.Rank.ACE) return c;
        }
        Suit longest = null;
        int longestCount = 0;
        for (Suit s : Suit.values()) {
            if (s == trump) continue;
            int n = 0;
            for (Card c : legal) if (c.getSuit() == s) n++;
            if (n > longestCount) { longest = s; longestCount = n; }
        }
        if (longest != null) {
            final Suit target = longest;
            return legal.stream().filter(c -> c.getSuit() == target).min(BY_RANK).get();
        }
        return legal.stream().min(BY_RANK).get(); // only trumps left
    }

    private Card lowestPreferNonTrump(List<Card> legal, Suit trump) {
        return legal.stream().filter(c -> c.getSuit() != trump).min(BY_RANK)
                .orElseGet(() -> legal.stream().min(BY_RANK).get());
    }

    /** A non-trump winner is cheaper than a trump winner; within the same group, lower rank is cheaper. */
    private boolean cheaper(Card a, Card b, Suit trump) {
        boolean aTrump = a.getSuit() == trump;
        boolean bTrump = b.getSuit() == trump;
        if (aTrump != bTrump) return !aTrump;
        return a.getRank().compareTo(b.getRank()) < 0;
    }
}
