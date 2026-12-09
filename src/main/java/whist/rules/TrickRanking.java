package whist.rules;

import whist.model.Seat;
import whist.model.Suit;
import whist.model.Trick;

/** Decides who wins a completed trick. */
public interface TrickRanking {
    /** Winner of a complete trick. */
    Seat winnerOf(Trick trick, Suit trump);

    /** Seat currently winning a trick that may still be incomplete, or null if it is empty. */
    Seat currentLeader(Trick trick, Suit trump);
}
