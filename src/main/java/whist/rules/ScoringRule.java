package whist.rules;

/** Converts tricks won in a hand into points and decides when the game ends. */
public interface ScoringRule {
    /** Stable identifier written to save files. */
    String getId();

    String getDisplayName();

    int getTargetScore();

    /** Points earned by a partnership that won the given number of tricks (0..13). */
    int pointsFor(int tricksWon);

    default boolean isGameWon(int score) { return score >= getTargetScore(); }
}
