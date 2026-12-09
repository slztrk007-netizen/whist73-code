package whist.rules;

import java.util.List;
import whist.model.Card;
import whist.model.Hand;
import whist.model.IllegalMoveException;
import whist.model.Trick;

/** Decides which cards a player may legally play into a trick. */
public interface PlayRule {
    void validate(Hand hand, Trick trick, Card card) throws IllegalMoveException;

    List<Card> legalCards(Hand hand, Trick trick);
}
