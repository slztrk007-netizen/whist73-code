package whist.test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.Stream;
import whist.logic.HandResult;
import whist.logic.PlayResult;
import whist.logic.WhistGame;
import whist.model.Card;
import whist.model.Hand;
import whist.model.IllegalMoveException;
import whist.model.Partnership;
import whist.model.PlayContext;
import whist.model.Seat;
import whist.model.Suit;
import whist.model.Trick;
import whist.persistence.SaveFormatException;
import whist.persistence.TextGameStore;
import whist.player.BasicStrategy;
import whist.player.ComputerPlayer;
import whist.player.HumanPlayer;
import whist.player.PlayStrategy;
import whist.player.Player;
import whist.player.RandomStrategy;
import whist.rules.FollowSuitRule;
import whist.rules.LongWhistScoring;
import whist.rules.PlayRule;
import whist.rules.QuickWhistScoring;
import whist.rules.RuleCatalog;
import whist.rules.ScoringRule;
import whist.rules.ShortWhistScoring;
import whist.rules.TrickRanking;
import whist.rules.TrumpRanking;

/**
 * Dependency-free automated test runner (see README, "Running the tests").
 * Each test is a named method; the runner prints PASS/FAIL and exits with code 1 on any failure.
 */
public final class TestRunner {

    private interface Test { void run() throws Exception; }

    public static void main(String[] args) {
        Map<String, Test> tests = new LinkedHashMap<>();
        tests.put("AT01 card code round trip and invalid code", TestRunner::cardCodes);
        tests.put("AT02 hand rejects duplicates and returns read-only list", TestRunner::handEncapsulation);
        tests.put("AT03 follow-suit rule rejects a revoke", TestRunner::followSuitRejectsRevoke);
        tests.put("AT04 follow-suit rule allows any card when void", TestRunner::followSuitVoid);
        tests.put("AT05 highest trump wins the trick", TestRunner::trumpWins);
        tests.put("AT06 highest card of led suit wins without trump", TestRunner::ledSuitWins);
        tests.put("AT07 short and long scoring (boundaries 6, 7, 13)", TestRunner::scoringRules);
        tests.put("AT08 scoring rejects impossible trick counts", TestRunner::scoringInvalid);
        tests.put("AT09 deal: 13 cards each, 52 unique, trump in dealer hand", TestRunner::dealIsValid);
        tests.put("AT10 playing out of turn is rejected without changes", TestRunner::outOfTurnRejected);
        tests.put("AT11 illegal card is rejected without changes", TestRunner::illegalCardNoChange);
        tests.put("AT12 polymorphism: selectCard through Player reference", TestRunner::playerPolymorphism);
        tests.put("AT13 both strategies always return a legal card", TestRunner::strategiesLegal);
        tests.put("AT14 basic strategy does not overtake its partner", TestRunner::basicStrategyPartner);
        tests.put("AT15 full hand: 13 tricks, totals add up, score applied", TestRunner::fullHand);
        tests.put("AT16 repeated hands until the game is won", TestRunner::playUntilGameOver);
        tests.put("AT17 save/load round trip with Unicode name mid-hand", TestRunner::saveLoadRoundTrip);
        tests.put("AT18 malformed files are rejected with a message", TestRunner::malformedFiles);
        tests.put("AT19 missing file reported as NoSuchFileException", TestRunner::missingFile);
        tests.put("AT20 failed save keeps the previous file", TestRunner::failedSaveKeepsOldFile);
        tests.put("AT21 empty / too long player name rejected", TestRunner::nameValidation);
        tests.put("AT22 design change: quick whist rule scores, ends and saves", TestRunner::quickWhist);

        int passed = 0;
        List<String> failed = new ArrayList<>();
        for (Map.Entry<String, Test> e : tests.entrySet()) {
            try {
                e.getValue().run();
                passed++;
                System.out.println("PASS  " + e.getKey());
            } catch (Throwable t) {
                failed.add(e.getKey());
                System.out.println("FAIL  " + e.getKey() + "\n      " + t);
            }
        }
        System.out.println();
        System.out.println(passed + " passed, " + failed.size() + " failed, " + tests.size() + " total");
        if (!failed.isEmpty()) System.exit(1);
    }

    // ------------------------------------------------------------ helpers

    private static Card c(String code) { return Card.parse(code); }

    private static Hand hand(String... codes) {
        Hand h = new Hand();
        for (String s : codes) h.add(c(s));
        return h;
    }

    private static Trick trick(Seat leader, String... codes) {
        Trick t = new Trick(leader);
        Seat s = leader;
        for (String code : codes) { t.addPlay(s, c(code)); s = s.next(); }
        return t;
    }

    private static WhistGame newDealtGame(long seed, PlayStrategy strategy) {
        WhistGame g = WhistGame.create("Tester", new ShortWhistScoring(), strategy, new Random(seed));
        g.dealNewHand();
        return g;
    }

    /** Plays the human's lowest legal card, so the whole game can run without a GUI. */
    private static PlayResult autoPlay(WhistGame g) throws IllegalMoveException {
        if (g.getTurn() == WhistGame.HUMAN_SEAT) {
            g.getHuman().choose(g.legalCards(WhistGame.HUMAN_SEAT).get(0));
        }
        return g.playTurn();
    }

    // ------------------------------------------------------------ tests

    static void cardCodes() {
        Card ace = c("AS");
        Check.equal("AS", ace.code(), "code");
        Check.equal(c("TD"), Card.parse("td"), "lower-case accepted");
        Check.throwsType(IllegalArgumentException.class, () -> Card.parse("1X"), "bad code");
        Check.throwsType(IllegalArgumentException.class, () -> Card.parse(""), "empty code");
    }

    static void handEncapsulation() {
        Hand h = hand("2C", "AS");
        Check.throwsType(IllegalArgumentException.class, () -> h.add(c("AS")), "duplicate");
        Check.throwsType(UnsupportedOperationException.class, () -> h.getCards().add(c("3C")), "read-only");
        Check.throwsType(IllegalArgumentException.class, () -> h.remove(c("KH")), "remove missing");
        Check.equal(2, h.size(), "size unchanged");
    }

    static void followSuitRejectsRevoke() {
        PlayRule rule = new FollowSuitRule();
        Hand h = hand("3S", "KH");
        Trick t = trick(Seat.NORTH, "AS");
        Check.throwsType(IllegalMoveException.class, () -> rule.validate(h, t, c("KH")), "must follow");
        Check.equal(Arrays.asList(c("3S")), rule.legalCards(h, t), "only spade legal");
    }

    static void followSuitVoid() throws Exception {
        PlayRule rule = new FollowSuitRule();
        Hand h = hand("2H", "KD");
        Trick t = trick(Seat.NORTH, "AS");
        rule.validate(h, t, c("KD")); // no exception
        Check.equal(2, rule.legalCards(h, t).size(), "all cards legal when void");
    }

    static void trumpWins() {
        TrickRanking r = new TrumpRanking();
        Trick t = trick(Seat.NORTH, "AS", "2H", "KS", "3H");
        Check.equal(Seat.WEST, r.winnerOf(t, Suit.HEARTS), "3 of trumps beats 2 of trumps and the ace");
    }

    static void ledSuitWins() {
        TrickRanking r = new TrumpRanking();
        Trick t = trick(Seat.EAST, "9S", "AD", "KS", "JS"); // E, S, W, N
        Check.equal(Seat.WEST, r.winnerOf(t, Suit.HEARTS), "off-suit ace does not win");
    }

    static void scoringRules() {
        ScoringRule s = new ShortWhistScoring();
        ScoringRule l = new LongWhistScoring();
        Check.equal(0, s.pointsFor(6), "six tricks = 0");
        Check.equal(1, s.pointsFor(7), "seven tricks = 1");
        Check.equal(7, l.pointsFor(13), "grand slam = 7");
        Check.isTrue(s.isGameWon(5) && !s.isGameWon(4), "short target 5");
        Check.isTrue(l.isGameWon(10) && !l.isGameWon(9), "long target 10");
    }

    static void scoringInvalid() {
        Check.throwsType(IllegalArgumentException.class, () -> new ShortWhistScoring().pointsFor(14), "14");
        Check.throwsType(IllegalArgumentException.class, () -> new LongWhistScoring().pointsFor(-1), "-1");
    }

    static void dealIsValid() {
        WhistGame g = newDealtGame(1, new BasicStrategy());
        java.util.Set<Card> all = new java.util.HashSet<>();
        for (Seat s : Seat.values()) {
            Check.equal(13, g.getPlayer(s).getHand().size(), s + " hand size");
            all.addAll(g.getPlayer(s).getHand().getCards());
        }
        Check.equal(52, all.size(), "unique cards");
        Check.isTrue(g.getPlayer(g.getDealer()).getHand().contains(g.getTrumpCard()), "trump with dealer");
        Check.equal(g.getDealer().next(), g.getTurn(), "left of dealer leads");
    }

    static void outOfTurnRejected() {
        WhistGame g = newDealtGame(2, new BasicStrategy());
        Seat wrong = g.getTurn().next();
        Card card = g.getPlayer(wrong).getHand().getCards().get(0);
        Check.throwsType(IllegalMoveException.class, () -> g.playCard(wrong, card), "out of turn");
        Check.equal(13, g.getPlayer(wrong).getHand().size(), "hand unchanged");
        Check.isTrue(g.getCurrentTrick().isEmpty(), "trick unchanged");
    }

    static void illegalCardNoChange() throws Exception {
        // find a moment where the current player holds the led suit and another suit
        for (long seed = 0; seed < 200; seed++) {
            WhistGame g = newDealtGame(seed, new BasicStrategy());
            autoPlay(g); // lead
            Seat s = g.getTurn();
            Suit lead = g.getCurrentTrick().getLeadSuit();
            Hand h = g.getPlayer(s).getHand();
            Card offSuit = null;
            for (Card x : h.getCards()) if (x.getSuit() != lead) offSuit = x;
            if (!h.hasSuit(lead) || offSuit == null) continue;
            final Card bad = offSuit;
            int logBefore = g.getPlayLog().size();
            Check.throwsType(IllegalMoveException.class, () -> g.playCard(s, bad), "revoke");
            Check.equal(13, h.size(), "card not removed");
            Check.equal(s, g.getTurn(), "turn unchanged");
            Check.equal(logBefore, g.getPlayLog().size(), "log unchanged");
            return;
        }
        throw new AssertionError("No suitable deal found");
    }

    static void playerPolymorphism() throws Exception {
        PlayContext ctx = new PlayContext(Seat.SOUTH, Suit.HEARTS, null, Arrays.asList(c("2C"), c("AS")),
                new LinkedHashMap<>(), null, null);
        HumanPlayer human = new HumanPlayer("Ana", Seat.SOUTH);
        human.getHand().add(c("2C"));
        human.getHand().add(c("AS"));
        human.choose(c("2C"));
        List<Player> players = Arrays.asList(human, new ComputerPlayer("Bot", Seat.NORTH, new BasicStrategy()));
        Card humanCard = players.get(0).selectCard(ctx);
        Card botCard = players.get(1).selectCard(ctx);
        Check.equal(c("2C"), humanCard, "human returns clicked card");
        Check.equal(c("AS"), botCard, "basic strategy leads a non-trump ace");
        Check.isTrue(players.get(0).needsUserInput() && !players.get(1).needsUserInput(), "needsUserInput");
        Check.throwsType(IllegalStateException.class, () -> players.get(0).selectCard(ctx), "choice used once");
    }

    static void strategiesLegal() throws Exception {
        for (PlayStrategy strat : new PlayStrategy[] { new BasicStrategy(), new RandomStrategy(new Random(5)) }) {
            WhistGame g = newDealtGame(11, strat);
            while (g.isHandInProgress()) {
                if (g.getTurn() != WhistGame.HUMAN_SEAT) {
                    PlayContext ctx = g.createContext(g.getTurn());
                    Card chosen = strat.choose(ctx);
                    Check.isTrue(ctx.getLegalCards().contains(chosen), strat.getId() + " chose illegal " + chosen);
                }
                autoPlay(g);
            }
        }
    }

    static void basicStrategyPartner() {
        Map<Seat, Card> plays = new LinkedHashMap<>();
        plays.put(Seat.SOUTH, c("AS"));   // partner of North is winning
        plays.put(Seat.WEST, c("3S"));
        PlayContext ctx = new PlayContext(Seat.NORTH, Suit.HEARTS, Suit.SPADES,
                Arrays.asList(c("KS"), c("5S")), plays, Seat.SOUTH, c("AS"));
        Check.equal(c("5S"), new BasicStrategy().choose(ctx), "throws low card under partner's ace");
    }

    static void fullHand() throws Exception {
        WhistGame g = newDealtGame(3, new BasicStrategy());
        HandResult result = null;
        int plays = 0;
        while (g.isHandInProgress()) {
            PlayResult r = autoPlay(g);
            plays++;
            if (r.completedHand()) result = r.getHandResult();
        }
        Check.equal(52, plays, "52 cards played");
        Check.equal(13, g.getCompletedTricks().size(), "13 tricks");
        Check.isTrue(result != null, "hand result produced");
        Check.equal(13, result.getTricksNorthSouth() + result.getTricksEastWest(), "tricks sum to 13");
        int expected = Math.max(result.getTricksNorthSouth(), result.getTricksEastWest()) - 6;
        Check.equal(expected, g.getScore(result.getScoringPartnership()), "points = tricks above six");
        Check.equal(0, g.getScore(result.getScoringPartnership().opponent()), "opponents score 0");
    }

    static void playUntilGameOver() throws Exception {
        WhistGame g = newDealtGame(4, new BasicStrategy());
        int hands = 0;
        while (!g.isGameOver()) {
            while (g.isHandInProgress()) autoPlay(g);
            hands++;
            if (!g.isGameOver()) g.dealNewHand();
            Check.isTrue(hands < 50, "game should end");
        }
        Partnership w = g.getGameWinner();
        Check.isTrue(g.getScore(w) >= 5, "winner reached target");
        Check.equal(hands, g.getHandHistory().size(), "one history row per hand");
        Check.throwsType(IllegalStateException.class, g::dealNewHand, "no deal after game over");
    }

    static void saveLoadRoundTrip() throws Exception {
        WhistGame g = WhistGame.create("Ayşe Çoban é中", new LongWhistScoring(), new RandomStrategy(new Random(1)),
                new Random(9));
        g.dealNewHand();
        while (g.isHandInProgress()) autoPlay(g); // finish hand 1
        g.dealNewHand();
        for (int i = 0; i < 17; i++) autoPlay(g); // part-way through hand 2
        Path dir = Files.createTempDirectory("whist-test");
        Path f = dir.resolve("save.txt");
        TextGameStore store = new TextGameStore();
        store.save(g, f);
        WhistGame loaded = store.load(f);
        Check.equal(g.getHuman().getName(), loaded.getHuman().getName(), "Unicode name");
        Check.equal(g.getHandNumber(), loaded.getHandNumber(), "hand number");
        Check.equal(g.getTurn(), loaded.getTurn(), "turn");
        Check.equal(g.getTrumpCard(), loaded.getTrumpCard(), "trump");
        Check.equal(g.getScore(Partnership.NORTH_SOUTH), loaded.getScore(Partnership.NORTH_SOUTH), "score NS");
        Check.equal(g.getScore(Partnership.EAST_WEST), loaded.getScore(Partnership.EAST_WEST), "score EW");
        Check.equal("LONG", loaded.getScoringRule().getId(), "scoring rule");
        for (Seat s : Seat.values()) {
            Check.equal(g.getPlayer(s).getHand().getCards(), loaded.getPlayer(s).getHand().getCards(), s + " hand");
        }
        Check.equal(store.encode(g), store.encode(loaded), "identical re-encoding");
        try (Stream<Path> files = Files.list(dir)) {
            Check.equal(1L, files.count(), "no temporary files left");
        }
    }

    static void malformedFiles() throws Exception {
        TextGameStore store = new TextGameStore();
        WhistGame g = newDealtGame(6, new BasicStrategy());
        for (int i = 0; i < 5; i++) autoPlay(g);
        String good = store.encode(g);
        String[] bad = {
            "",                                                    // empty
            "hello world",                                         // no key=value
            good.replace("format=CS2001-WHIST", "format=OTHER"),   // wrong format
            good.replace("version=1", "version=99"),               // unsupported version
            good.replace("handNumber=1", "handNumber=abc"),        // not a number
            good.replaceFirst("deal\\.NORTH=(\\S\\S)", "deal.NORTH=$1 $1"), // duplicate card
            good + "plays=N:AS\n",                                 // duplicate key
            good + "colour=blue\n",                                // unknown key
            swapFirstPlay(good),                                   // illegal move order
        };
        for (int i = 0; i < bad.length; i++) {
            final String text = bad[i];
            SaveFormatException ex = Check.throwsType(SaveFormatException.class, () -> store.decode(text),
                    "malformed sample " + i);
            Check.isTrue(ex.getMessage() != null && !ex.getMessage().isEmpty(), "message for sample " + i);
        }
    }

    private static String swapFirstPlay(String text) {
        // replace the first play's seat with the next seat, i.e. someone plays out of turn
        int i = text.indexOf("plays=") + 6;
        char seat = text.charAt(i);
        char other = seat == 'N' ? 'E' : 'N';
        return text.substring(0, i) + other + text.substring(i + 1);
    }

    static void missingFile() throws Exception {
        Path f = Files.createTempDirectory("whist-test").resolve("nothing-here.txt");
        Check.throwsType(NoSuchFileException.class, () -> new TextGameStore().load(f), "missing file");
    }

    static void failedSaveKeepsOldFile() throws Exception {
        Path dir = Files.createTempDirectory("whist-test");
        Path f = dir.resolve("save.txt");
        Files.write(f, "previous valid content".getBytes(StandardCharsets.UTF_8));
        WhistGame notDealt = WhistGame.create("X", new ShortWhistScoring(), new BasicStrategy(), new Random());
        Check.throwsType(IOException.class, () -> new TextGameStore().save(notDealt, f), "nothing to save");
        Check.equal("previous valid content", new String(Files.readAllBytes(f), StandardCharsets.UTF_8),
                "old file untouched");
    }

    static void nameValidation() {
        Check.throwsType(IllegalArgumentException.class, () -> new HumanPlayer("   ", Seat.SOUTH), "blank");
        Check.throwsType(IllegalArgumentException.class,
                () -> new HumanPlayer("abcdefghijklmnopqrstuvwxyz", Seat.SOUTH), "too long");
        Check.equal("Bob", new HumanPlayer("  Bob ", Seat.SOUTH).getName(), "trimmed");
    }

    static void quickWhist() throws Exception {
        ScoringRule q = new QuickWhistScoring();
        Check.equal(1, q.pointsFor(7), "7 tricks = 1 point");
        Check.isTrue(q.isGameWon(3) && !q.isGameWon(2), "target 3");
        Check.equal("QUICK", RuleCatalog.scoringById("QUICK").getId(), "registered in catalog");
        WhistGame g = WhistGame.create("Q", q, new BasicStrategy(), new Random(8));
        g.dealNewHand();
        int hands = 0;
        while (!g.isGameOver()) {
            while (g.isHandInProgress()) autoPlay(g);
            hands++;
            if (!g.isGameOver()) g.dealNewHand();
            Check.isTrue(hands < 50, "quick game should end");
        }
        Check.isTrue(g.getScore(g.getGameWinner()) >= 3, "winner reached 3");
        TextGameStore store = new TextGameStore();
        WhistGame loaded = store.decode(store.encode(g));
        Check.equal("QUICK", loaded.getScoringRule().getId(), "rule survives save/load");
        Check.isTrue(loaded.isGameOver(), "finished game reloads as finished");
    }
}
