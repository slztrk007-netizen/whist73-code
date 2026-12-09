package whist.rules;

/** Long whist: tricks above six score one point each, first to 10 points wins. */
public final class LongWhistScoring extends TricksOverSixScoring {
    @Override public String getId() { return "LONG"; }
    @Override public String getDisplayName() { return "Long whist (first to 10)"; }
    @Override public int getTargetScore() { return 10; }
}
