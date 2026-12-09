package whist.rules;

/**
 * Quick whist: tricks above six score one point each, first to 3 points wins.
 * Added in the design-evaluation exercise (docs/DESIGN_EVALUATION.md) to show that a new
 * rule only needs a new class and one line in RuleCatalog.
 */
public final class QuickWhistScoring extends TricksOverSixScoring {
    @Override public String getId() { return "QUICK"; }
    @Override public String getDisplayName() { return "Quick whist (first to 3)"; }
    @Override public int getTargetScore() { return 3; }
}
