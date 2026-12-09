package whist.logic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import whist.model.Card;
import whist.model.IllegalMoveException;
import whist.model.Partnership;
import whist.model.PlayContext;
import whist.model.Seat;
import whist.model.Suit;
import whist.model.Trick;
import whist.player.Player;
import whist.rules.PlayRule;
import whist.rules.TrickRanking;

/**
 * General engine for four-player trick-taking games: turn order, rule checks,
 * trick completion and the play log. Subclasses decide the trump suit,
 * how many tricks form a hand and how a finished hand is scored.
 */
public abstract class TrickGame {
    private final Map<Seat, Player> players = new EnumMap<>(Seat.class);
    private final PlayRule playRule;
    private final TrickRanking ranking;
    private final List<Trick> completedTricks = new ArrayList<>();
    private final List<PlayRecord> playLog = new ArrayList<>();
    private Trick currentTrick;
    private Seat turn;
    private boolean handInProgress;

    protected TrickGame(List<Player> playerList, PlayRule playRule, TrickRanking ranking) {
        this.playRule = Objects.requireNonNull(playRule, "playRule");
        this.ranking = Objects.requireNonNull(ranking, "ranking");
        if (playerList == null || playerList.size() != 4) {
            throw new IllegalArgumentException("Exactly four players are required");
        }
        for (Player p : playerList) {
            if (players.put(p.getSeat(), p) != null) {
                throw new IllegalArgumentException("Two players share seat " + p.getSeat());
            }
        }
    }

    // ----- hooks for subclasses -----

    /** Trump suit of the hand in progress (may be null for no-trump games). */
    public abstract Suit getTrumpSuit();

    protected abstract int tricksPerHand();

    /** Called once, after the last trick of a hand. */
    protected abstract HandResult onHandCompleted();

    // ----- engine -----

    protected final void beginHand(Seat leader) {
        completedTricks.clear();
        playLog.clear();
        currentTrick = new Trick(leader);
        turn = leader;
        handInProgress = true;
    }

    /**
     * Plays a card. All checks are done first; if any fails an exception is thrown
     * and nothing (hand, trick, turn, scores) is changed.
     */
    public final PlayResult playCard(Seat seat, Card card) throws IllegalMoveException {
        if (!handInProgress) {
            throw new IllegalMoveException("No hand is in progress.");
        }
        if (seat == null || card == null) {
            throw new IllegalMoveException("A seat and a card are required.");
        }
        if (seat != turn) {
            throw new IllegalMoveException("It is " + players.get(turn).getName() + "'s turn, not "
                    + players.get(seat).getName() + "'s.");
        }
        Player player = players.get(seat);
        playRule.validate(player.getHand(), currentTrick, card);

        // validation passed: apply the change
        player.getHand().remove(card);
        currentTrick.addPlay(seat, card);
        playLog.add(new PlayRecord(seat, card));

        Trick finished = null;
        HandResult handResult = null;
        if (currentTrick.isComplete()) {
            Seat winner = ranking.winnerOf(currentTrick, getTrumpSuit());
            currentTrick.setWinner(winner);
            finished = currentTrick;
            completedTricks.add(finished);
            if (completedTricks.size() == tricksPerHand()) {
                handInProgress = false;
                currentTrick = null;
                turn = null;
                handResult = onHandCompleted();
            } else {
                currentTrick = new Trick(winner);
                turn = winner;
            }
        } else {
            turn = seat.next();
        }
        return new PlayResult(seat, card, finished, handResult);
    }

    /** Asks the player whose turn it is to choose a card (polymorphic call) and plays it. */
    public final PlayResult playTurn() throws IllegalMoveException {
        if (!handInProgress) {
            throw new IllegalMoveException("No hand is in progress.");
        }
        Player current = players.get(turn);
        Card chosen = current.selectCard(createContext(turn));
        return playCard(turn, chosen);
    }

    public PlayContext createContext(Seat seat) {
        Trick t = currentTrick != null ? currentTrick : new Trick(seat);
        Seat leaderNow = ranking.currentLeader(t, getTrumpSuit());
        return new PlayContext(seat, getTrumpSuit(), t.getLeadSuit(), legalCards(seat),
                t.getPlays(), leaderNow, leaderNow == null ? null : t.cardOf(leaderNow));
    }

    public List<Card> legalCards(Seat seat) {
        if (!handInProgress || seat != turn) return Collections.emptyList();
        return playRule.legalCards(players.get(seat).getHand(), currentTrick);
    }

    // ----- read-only access -----

    public Player getPlayer(Seat seat) { return players.get(seat); }

    public List<Player> getPlayers() { return Collections.unmodifiableList(new ArrayList<>(players.values())); }

    public Player getCurrentPlayer() { return turn == null ? null : players.get(turn); }

    public Seat getTurn() { return turn; }

    public boolean isHandInProgress() { return handInProgress; }

    public Trick getCurrentTrick() { return currentTrick; }

    public List<Trick> getCompletedTricks() { return Collections.unmodifiableList(completedTricks); }

    public Trick getLastCompletedTrick() {
        return completedTricks.isEmpty() ? null : completedTricks.get(completedTricks.size() - 1);
    }

    public List<PlayRecord> getPlayLog() { return Collections.unmodifiableList(playLog); }

    public int tricksWonBy(Partnership partnership) {
        int n = 0;
        for (Trick t : completedTricks) {
            if (t.getWinner().partnership() == partnership) n++;
        }
        return n;
    }
}
