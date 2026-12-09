package whist.logic;

import java.util.Objects;
import whist.model.Partnership;
import whist.model.Suit;

/** Outcome of one 13-trick hand. */
public final class HandResult {
    private final int handNumber;
    private final Suit trump;
    private final int tricksNorthSouth;
    private final int tricksEastWest;
    private final Partnership scoringPartnership;
    private final int points;
    private final int scoreNorthSouthAfter;
    private final int scoreEastWestAfter;
    private final Partnership gameWinner;

    public HandResult(int handNumber, Suit trump, int tricksNorthSouth, int tricksEastWest,
                      Partnership scoringPartnership, int points,
                      int scoreNorthSouthAfter, int scoreEastWestAfter, Partnership gameWinner) {
        if (tricksNorthSouth + tricksEastWest != 13) {
            throw new IllegalArgumentException("Tricks in a hand must add up to 13");
        }
        this.handNumber = handNumber;
        this.trump = Objects.requireNonNull(trump);
        this.tricksNorthSouth = tricksNorthSouth;
        this.tricksEastWest = tricksEastWest;
        this.scoringPartnership = scoringPartnership;
        this.points = points;
        this.scoreNorthSouthAfter = scoreNorthSouthAfter;
        this.scoreEastWestAfter = scoreEastWestAfter;
        this.gameWinner = gameWinner;
    }

    public int getHandNumber() { return handNumber; }
    public Suit getTrump() { return trump; }
    public int getTricksNorthSouth() { return tricksNorthSouth; }
    public int getTricksEastWest() { return tricksEastWest; }
    public int tricksOf(Partnership p) { return p == Partnership.NORTH_SOUTH ? tricksNorthSouth : tricksEastWest; }
    public Partnership getScoringPartnership() { return scoringPartnership; }
    public int getPoints() { return points; }
    public int getScoreNorthSouthAfter() { return scoreNorthSouthAfter; }
    public int getScoreEastWestAfter() { return scoreEastWestAfter; }
    public Partnership getGameWinner() { return gameWinner; }
    public boolean endsGame() { return gameWinner != null; }

    public String summary() {
        String s = "Hand " + handNumber + ": North-South " + tricksNorthSouth + " tricks, East-West "
                + tricksEastWest + " tricks. " + scoringPartnership.getLabel() + " scores " + points
                + (points == 1 ? " point." : " points.");
        if (gameWinner != null) s += " " + gameWinner.getLabel() + " wins the game!";
        return s;
    }
}
