package whist.rules;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import whist.player.BasicStrategy;
import whist.player.PlayStrategy;
import whist.player.RandomStrategy;

/**
 * Single place that lists the available scoring rules and computer strategies.
 * Adding a new rule or strategy only requires a new class and one line here.
 */
public final class RuleCatalog {
    private RuleCatalog() { }

    public static List<ScoringRule> scoringRules() {
        List<ScoringRule> list = new ArrayList<>();
        list.add(new ShortWhistScoring());
        list.add(new LongWhistScoring());
        list.add(new QuickWhistScoring()); // design-evaluation exercise
        return Collections.unmodifiableList(list);
    }

    public static List<PlayStrategy> strategies(Random random) {
        List<PlayStrategy> list = new ArrayList<>();
        list.add(new BasicStrategy());
        list.add(new RandomStrategy(random));
        return Collections.unmodifiableList(list);
    }

    public static ScoringRule scoringById(String id) {
        for (ScoringRule r : scoringRules()) {
            if (r.getId().equals(id)) return r;
        }
        throw new IllegalArgumentException("Unsupported scoring rule: " + id);
    }

    public static PlayStrategy strategyById(String id, Random random) {
        for (PlayStrategy s : strategies(random)) {
            if (s.getId().equals(id)) return s;
        }
        throw new IllegalArgumentException("Unsupported computer strategy: " + id);
    }
}
