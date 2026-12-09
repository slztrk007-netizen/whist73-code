package whist.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** A standard 52-card deck. */
public final class Deck {
    private final List<Card> cards = new ArrayList<>();

    public Deck() {
        for (Suit s : Suit.values()) {
            for (Rank r : Rank.values()) {
                cards.add(new Card(r, s));
            }
        }
    }

    public void shuffle(Random random) {
        Collections.shuffle(cards, random);
    }

    public int size() { return cards.size(); }

    /** Removes and returns the top card. */
    public Card draw() {
        if (cards.isEmpty()) {
            throw new IllegalStateException("The deck is empty");
        }
        return cards.remove(0);
    }

    public List<Card> getCards() { return Collections.unmodifiableList(cards); }
}
