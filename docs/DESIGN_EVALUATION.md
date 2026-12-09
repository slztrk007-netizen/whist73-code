# Design-evaluation exercise

**Goal:** add a new scoring rule through the existing `ScoringRule` abstraction without touching the
game engine or the GUI.

**Suggested change:** "Quick whist – first to 3 points".

1. Create `src/main/java/whist/rules/QuickWhistScoring.java`:
   ```java
   package whist.rules;
   public final class QuickWhistScoring extends TricksOverSixScoring {
       @Override public String getId() { return "QUICK"; }
       @Override public String getDisplayName() { return "Quick whist (first to 3)"; }
       @Override public int getTargetScore() { return 3; }
   }
   ```
2. Add one line in `RuleCatalog.scoringRules()`: `list.add(new QuickWhistScoring());`
3. Add a test (e.g. AT22: `pointsFor(7) == 1`, `isGameWon(3)`), save/load a QUICK game.
4. Rerun `./build.sh` and record the output.

**Classes changed:** 1 new class + `RuleCatalog` (+ test). `WhistGame`, `TrickGame`, the save format
and every GUI class are unchanged, because they only use the `ScoringRule` interface, and the
new-game combo box and the save file use `RuleCatalog`/`getId()`.

_Alternative:_ a new `PlayStrategy` (e.g. `CautiousStrategy`) – same two-file change.

## Result (carried out 9 Dec 2026)

| | Before | After |
|---|---|---|
| Automated core tests | 21 passed, 0 failed | 22 passed, 0 failed (new AT22) |
| GUI workflow tests | – | 13 passed, 0 failed |
| Files changed | – | `QuickWhistScoring.java` (new, 11 lines), `RuleCatalog.java` (+1 line), `TestRunner.java` (+AT22) |
| Files **not** changed | – | `TrickGame`, `WhistGame`, `TextGameStore`, all `gui` classes |

Raw output: `docs/evidence/tests_before_design_change.txt`, `docs/evidence/tests_after_design_change.txt`.

**Observations.** The new rule appeared automatically in the New-game dialog (the combo box is filled
from `RuleCatalog`), and a QUICK game saved and reloaded correctly because the file stores only
`getId()`. No `instanceof` checks or `switch` on rule types had to be edited, which confirms that the
engine depends on the `ScoringRule` abstraction rather than on concrete classes.
**Limitation found:** an old program version cannot open a QUICK save file; it reports
"Unsupported scoring rule: QUICK" instead of crashing, which is the intended behaviour.
