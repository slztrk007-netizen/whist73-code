package whist.rules;

import java.util.List;
import whist.model.Card;
import whist.model.Hand;
import whist.model.IllegalMoveException;
import whist.model.Suit;
import whist.model.Trick;

/** Players must follow the led suit when they can; otherwise any card may be played. */
public final class FollowSuitRule implements PlayRule {

    @Override
    public void validate(Hand hand, Trick trick, Card card) throws IllegalMoveException {
        if (!hand.contains(card)) {
            throw new IllegalMoveException("You do not hold " + card + ".");
        }
        Suit lead = trick.getLeadSuit();
        if (lead != null && card.getSuit() != lead && hand.hasSuit(lead)) {
            throw new IllegalMoveException("You must follow suit: play a " + lead.displayName().toLowerCase()
                    + " card (" + lead.getSymbol() + ").");
        }
    }

    @Override
    public List<Card> legalCards(Hand hand, Trick trick) {
        Suit lead = trick.getLeadSuit();
        if (lead != null && hand.hasSuit(lead)) {
            return hand.cardsOfSuit(lead);
        }
        return hand.getCards();
    }
}
