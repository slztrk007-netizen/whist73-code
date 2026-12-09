package whist.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** Cards held by one player. The list is private; callers only receive read-only copies. */
public final class Hand {
    public static final int MAX_CARDS = 13;
    private final List<Card> cards = new ArrayList<>();

    public void add(Card card) {
        Objects.requireNonNull(card, "card");
        if (cards.contains(card)) {
            throw new IllegalArgumentException("Duplicate card in hand: " + card);
        }
        if (cards.size() >= MAX_CARDS) {
            throw new IllegalStateException("A hand cannot hold more than " + MAX_CARDS + " cards");
        }
        cards.add(card);
        Collections.sort(cards);
    }

    public void remove(Card card) {
        if (!cards.remove(card)) {
            throw new IllegalArgumentException("Card not in hand: " + card);
        }
    }

    public void clear() { cards.clear(); }
    public boolean contains(Card card) { return cards.contains(card); }
    public int size() { return cards.size(); }
    public boolean isEmpty() { return cards.isEmpty(); }

    public boolean hasSuit(Suit suit) {
        for (Card c : cards) {
            if (c.getSuit() == suit) return true;
        }
        return false;
    }

    public List<Card> cardsOfSuit(Suit suit) {
        List<Card> result = new ArrayList<>();
        for (Card c : cards) {
            if (c.getSuit() == suit) result.add(c);
        }
        return result;
    }

    /** Read-only, sorted view of the cards. */
    public List<Card> getCards() { return Collections.unmodifiableList(new ArrayList<>(cards)); }
}
