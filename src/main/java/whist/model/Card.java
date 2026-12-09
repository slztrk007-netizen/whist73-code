package whist.model;

import java.util.Objects;

/** Immutable playing card. Two cards are equal when suit and rank are equal. */
public final class Card implements Comparable<Card> {
    private final Suit suit;
    private final Rank rank;

    public Card(Rank rank, Suit suit) {
        this.rank = Objects.requireNonNull(rank, "rank");
        this.suit = Objects.requireNonNull(suit, "suit");
    }

    public Suit getSuit() { return suit; }
    public Rank getRank() { return rank; }

    /** Two-character code such as "AS" (ace of spades) or "TD" (ten of diamonds). */
    public String code() {
        return "" + rank.getCode() + suit.getCode();
    }

    /** Parses a code produced by {@link #code()}. */
    public static Card parse(String code) {
        if (code == null || code.trim().length() != 2) {
            throw new IllegalArgumentException("Card code must have 2 characters: '" + code + "'");
        }
        String c = code.trim();
        return new Card(Rank.fromCode(c.charAt(0)), Suit.fromCode(c.charAt(1)));
    }

    @Override
    public int compareTo(Card other) {
        int bySuit = suit.compareTo(other.suit);
        return bySuit != 0 ? bySuit : rank.compareTo(other.rank);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Card)) return false;
        Card c = (Card) o;
        return suit == c.suit && rank == c.rank;
    }

    @Override
    public int hashCode() { return Objects.hash(suit, rank); }

    @Override
    public String toString() { return rank.getLabel() + suit.getSymbol(); }
}
