package whist.rules;

/** Shared logic: one point for every trick above six (the "book"). */
abstract class TricksOverSixScoring implements ScoringRule {
    public static final int BOOK = 6;

    @Override
    public int pointsFor(int tricksWon) {
        if (tricksWon < 0 || tricksWon > 13) {
            throw new IllegalArgumentException("Tricks won must be between 0 and 13: " + tricksWon);
        }
        return Math.max(0, tricksWon - BOOK);
    }
}
