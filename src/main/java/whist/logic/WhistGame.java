package whist.logic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.Set;
import whist.model.Card;
import whist.model.Deck;
import whist.model.Hand;
import whist.model.IllegalMoveException;
import whist.model.Partnership;
import whist.model.Seat;
import whist.model.Suit;
import whist.player.ComputerPlayer;
import whist.player.HumanPlayer;
import whist.player.PlayStrategy;
import whist.player.Player;
import whist.rules.FollowSuitRule;
import whist.rules.ScoringRule;
import whist.rules.TrumpRanking;

/**
 * Classic four-player whist. The last card dealt (to the dealer) is turned up and
 * fixes trump. The player left of the dealer leads. A partnership scores one point
 * per trick above six; the scoring rule decides the target.
 */
public class WhistGame extends TrickGame {
    public static final Seat HUMAN_SEAT = Seat.SOUTH;
    public static final Seat FIRST_DEALER = Seat.WEST;
    private static final int TRICKS_PER_HAND = 13;

    private final ScoringRule scoringRule;
    private final PlayStrategy computerStrategy;
    private final Random random;
    private final Map<Seat, List<Card>> originalDeal = new EnumMap<>(Seat.class);
    private final List<HandResult> handHistory = new ArrayList<>();
    private Seat dealer;
    private Card trumpCard;
    private int handNumber;
    private Partnership gameWinner;

    protected WhistGame(List<Player> players, ScoringRule scoringRule, PlayStrategy strategy, Random random) {
        super(players, new FollowSuitRule(), new TrumpRanking());
        this.scoringRule = Objects.requireNonNull(scoringRule, "scoringRule");
        this.computerStrategy = Objects.requireNonNull(strategy, "strategy");
        this.random = Objects.requireNonNull(random, "random");
    }

    /** Creates a game with the user at South and three computer players. No cards are dealt yet. */
    public static WhistGame create(String humanName, ScoringRule scoring, PlayStrategy strategy, Random random) {
        List<Player> players = new ArrayList<>();
        players.add(new ComputerPlayer("North", Seat.NORTH, strategy));
        players.add(new ComputerPlayer("East", Seat.EAST, strategy));
        players.add(new HumanPlayer(humanName, HUMAN_SEAT));
        players.add(new ComputerPlayer("West", Seat.WEST, strategy));
        return new WhistGame(players, scoring, strategy, random);
    }

    /** Shuffles and deals 13 cards to each player; the last card dealt decides trump. */
    public void dealNewHand() {
        if (isGameOver()) throw new IllegalStateException("The game is over. Start a new game.");
        if (isHandInProgress()) throw new IllegalStateException("The current hand is not finished.");
        Seat nextDealer = (dealer == null) ? FIRST_DEALER : dealer.next();
        Deck deck = new Deck();
        deck.shuffle(random);
        Map<Seat, List<Card>> deal = new EnumMap<>(Seat.class);
        for (Seat s : Seat.values()) deal.put(s, new ArrayList<>());
        Seat receiver = nextDealer.next();
        Card last = null;
        while (deck.size() > 0) {
            last = deck.draw();
            deal.get(receiver).add(last);
            receiver = receiver.next();
        }
        startHand(handNumber + 1, nextDealer, deal, last);
    }

    /** Installs a deal after checking it; used by dealNewHand and by loading. */
    private void startHand(int number, Seat newDealer, Map<Seat, List<Card>> deal, Card trump) {
        validateDeal(deal, newDealer, trump);
        this.handNumber = number;
        this.dealer = newDealer;
        this.trumpCard = trump;
        originalDeal.clear();
        for (Seat s : Seat.values()) {
            Hand h = getPlayer(s).getHand();
            h.clear();
            List<Card> cards = new ArrayList<>(deal.get(s));
            Collections.sort(cards);
            for (Card c : cards) h.add(c);
            originalDeal.put(s, Collections.unmodifiableList(cards));
        }
        beginHand(newDealer.next());
    }

    static void validateDeal(Map<Seat, List<Card>> deal, Seat dealer, Card trump) {
        Set<Card> seen = new HashSet<>();
        for (Seat s : Seat.values()) {
            List<Card> cards = deal.get(s);
            if (cards == null || cards.size() != TRICKS_PER_HAND) {
                throw new IllegalArgumentException(s.displayName() + " must be dealt exactly 13 cards.");
            }
            for (Card c : cards) {
                if (!seen.add(c)) throw new IllegalArgumentException("Card dealt twice: " + c.code());
            }
        }
        if (trump == null || !deal.get(dealer).contains(trump)) {
            throw new IllegalArgumentException("The trump card must be in the dealer's hand.");
        }
    }

    @Override
    protected HandResult onHandCompleted() {
        int ns = tricksWonBy(Partnership.NORTH_SOUTH);
        int ew = tricksWonBy(Partnership.EAST_WEST);
        Partnership scorer = ns > ew ? Partnership.NORTH_SOUTH : Partnership.EAST_WEST;
        int points = scoringRule.pointsFor(Math.max(ns, ew));
        int scoreNs = getScore(Partnership.NORTH_SOUTH) + (scorer == Partnership.NORTH_SOUTH ? points : 0);
        int scoreEw = getScore(Partnership.EAST_WEST) + (scorer == Partnership.EAST_WEST ? points : 0);
        Partnership winner = null;
        if (scoringRule.isGameWon(scoreNs)) winner = Partnership.NORTH_SOUTH;
        else if (scoringRule.isGameWon(scoreEw)) winner = Partnership.EAST_WEST;
        HandResult r = new HandResult(handNumber, trumpCard.getSuit(), ns, ew, scorer, points, scoreNs, scoreEw, winner);
        handHistory.add(r);
        gameWinner = winner;
        return r;
    }

    /**
     * Rebuilds a game from saved data by replaying every move through the normal rules.
     * Any inconsistency throws IllegalArgumentException; the caller's current game is untouched
     * because a brand-new object is built.
     */
    public static WhistGame restore(String humanName, ScoringRule scoring, PlayStrategy strategy, Random random,
                                    List<int[]> previousHands, List<Suit> previousTrumps,
                                    int handNumber, Seat dealer, Card trump,
                                    Map<Seat, List<Card>> deal, List<PlayRecord> plays) {
        WhistGame g = create(humanName, scoring, strategy, random);
        if (previousHands.size() != previousTrumps.size()) {
            throw new IllegalArgumentException("Hand history is incomplete.");
        }
        if (handNumber != previousHands.size() + 1) {
            throw new IllegalArgumentException("Hand number " + handNumber + " does not match "
                    + previousHands.size() + " finished hands in the history.");
        }
        int ns = 0, ew = 0;
        for (int i = 0; i < previousHands.size(); i++) {
            int[] t = previousHands.get(i);
            if (t[0] < 0 || t[1] < 0 || t[0] + t[1] != TRICKS_PER_HAND) {
                throw new IllegalArgumentException("History hand " + (i + 1) + ": tricks must add up to 13.");
            }
            if (g.gameWinner != null) {
                throw new IllegalArgumentException("The history continues after the game was already won.");
            }
            Partnership scorer = t[0] > t[1] ? Partnership.NORTH_SOUTH : Partnership.EAST_WEST;
            int pts = scoring.pointsFor(Math.max(t[0], t[1]));
            if (scorer == Partnership.NORTH_SOUTH) ns += pts; else ew += pts;
            Partnership w = scoring.isGameWon(ns) ? Partnership.NORTH_SOUTH
                    : scoring.isGameWon(ew) ? Partnership.EAST_WEST : null;
            g.handHistory.add(new HandResult(i + 1, previousTrumps.get(i), t[0], t[1], scorer, pts, ns, ew, w));
            g.gameWinner = w;
        }
        if (g.gameWinner != null) {
            throw new IllegalArgumentException("The saved game was already finished before the current hand.");
        }
        g.startHand(handNumber, dealer, deal, trump);
        int moveNo = 0;
        for (PlayRecord p : plays) {
            moveNo++;
            try {
                g.playCard(p.getSeat(), p.getCard());
            } catch (IllegalMoveException e) {
                throw new IllegalArgumentException("Saved move " + moveNo + " (" + p + ") is illegal: " + e.getMessage());
            }
        }
        return g;
    }

    // ----- queries -----

    @Override public Suit getTrumpSuit() { return trumpCard == null ? null : trumpCard.getSuit(); }
    @Override protected int tricksPerHand() { return TRICKS_PER_HAND; }

    public Card getTrumpCard() { return trumpCard; }
    public Seat getDealer() { return dealer; }
    public int getHandNumber() { return handNumber; }
    public ScoringRule getScoringRule() { return scoringRule; }
    public PlayStrategy getComputerStrategy() { return computerStrategy; }
    public HumanPlayer getHuman() { return (HumanPlayer) getPlayer(HUMAN_SEAT); }
    public boolean isGameOver() { return gameWinner != null; }
    public Partnership getGameWinner() { return gameWinner; }
    public List<HandResult> getHandHistory() { return Collections.unmodifiableList(handHistory); }

    public int getScore(Partnership p) {
        if (handHistory.isEmpty()) return 0;
        HandResult last = handHistory.get(handHistory.size() - 1);
        return p == Partnership.NORTH_SOUTH ? last.getScoreNorthSouthAfter() : last.getScoreEastWestAfter();
    }

    /** Cards each seat held at the start of the current hand (read-only). */
    public Map<Seat, List<Card>> getOriginalDeal() { return Collections.unmodifiableMap(originalDeal); }
}
