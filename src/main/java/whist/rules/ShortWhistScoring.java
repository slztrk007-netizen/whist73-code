package whist.rules;

/** Short whist: tricks above six score one point each, first to 5 points wins. */
public final class ShortWhistScoring extends TricksOverSixScoring {
    @Override public String getId() { return "SHORT"; }
    @Override public String getDisplayName() { return "Short whist (first to 5)"; }
    @Override public int getTargetScore() { return 5; }
}
