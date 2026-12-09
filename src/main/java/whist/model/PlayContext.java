package whist.model;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/** Read-only information a player may use to choose a card. */
public final class PlayContext {
    private final Seat seat;
    private final Suit trump;
    private final Suit leadSuit;
    private final List<Card> legalCards;
    private final Map<Seat, Card> playsSoFar;
    private final Seat currentWinner;
    private final Card currentWinningCard;

    public PlayContext(Seat seat, Suit trump, Suit leadSuit, List<Card> legalCards,
                       Map<Seat, Card> playsSoFar, Seat currentWinner, Card currentWinningCard) {
        this.seat = seat;
        this.trump = trump;
        this.leadSuit = leadSuit;
        this.legalCards = Collections.unmodifiableList(legalCards);
        this.playsSoFar = Collections.unmodifiableMap(playsSoFar);
        this.currentWinner = currentWinner;
        this.currentWinningCard = currentWinningCard;
    }

    public Seat getSeat() { return seat; }
    public Suit getTrump() { return trump; }
    public Suit getLeadSuit() { return leadSuit; }
    public List<Card> getLegalCards() { return legalCards; }
    public Map<Seat, Card> getPlaysSoFar() { return playsSoFar; }
    public Seat getCurrentWinner() { return currentWinner; }
    public Card getCurrentWinningCard() { return currentWinningCard; }
    public boolean isLeading() { return playsSoFar.isEmpty(); }
    public boolean isLastToPlay() { return playsSoFar.size() == 3; }
    public boolean partnerIsWinning() { return currentWinner != null && currentWinner == seat.partner(); }

    /** True if the candidate would take the lead in the trick as it stands now. */
    public boolean wouldWin(Card candidate) {
        if (currentWinningCard == null) return true;
        if (candidate.getSuit() == currentWinningCard.getSuit()) {
            return candidate.getRank().compareTo(currentWinningCard.getRank()) > 0;
        }
        return candidate.getSuit() == trump;
    }
}
