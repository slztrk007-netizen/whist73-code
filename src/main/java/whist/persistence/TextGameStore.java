package whist.persistence;

import java.io.IOException;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import whist.logic.HandResult;
import whist.logic.PlayRecord;
import whist.logic.WhistGame;
import whist.model.Card;
import whist.model.Seat;
import whist.model.Suit;
import whist.player.PlayStrategy;
import whist.rules.RuleCatalog;
import whist.rules.ScoringRule;

/**
 * Plain-text, UTF-8, one "key=value" per line. Lines starting with '#' are comments.
 * See docs/SAVE_FORMAT.md for the full specification.
 */
public final class TextGameStore implements GameStore {
    public static final String FORMAT_ID = "CS2001-WHIST";
    public static final int VERSION = 1;
    private static final long MAX_FILE_BYTES = 64 * 1024;

    // ---------------- saving ----------------

    @Override
    public void save(WhistGame game, Path file) throws IOException {
        if (game.getHandNumber() == 0) {
            throw new IOException("There is no dealt hand to save.");
        }
        String text = encode(game);
        Path target = file.toAbsolutePath();
        Path dir = target.getParent();
        if (dir != null) Files.createDirectories(dir);
        Path tmp = Files.createTempFile(dir, "whist-", ".tmp");
        try {
            Files.write(tmp, text.getBytes(StandardCharsets.UTF_8));
            try {
                Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(tmp); // only exists if something failed
        }
    }

    public String encode(WhistGame game) {
        StringBuilder sb = new StringBuilder();
        sb.append("# Whist save file - UTF-8 - do not edit by hand\n");
        line(sb, "format", FORMAT_ID);
        line(sb, "version", String.valueOf(VERSION));
        line(sb, "humanName", escape(game.getHuman().getName()));
        line(sb, "scoring", game.getScoringRule().getId());
        line(sb, "strategy", game.getComputerStrategy().getId());
        for (HandResult r : game.getHandHistory()) {
            if (r.getHandNumber() >= game.getHandNumber()) continue; // current hand is replayed
            line(sb, "history." + r.getHandNumber(),
                    r.getTrump().getCode() + "," + r.getTricksNorthSouth() + "," + r.getTricksEastWest());
        }
        line(sb, "handNumber", String.valueOf(game.getHandNumber()));
        line(sb, "dealer", game.getDealer().name());
        line(sb, "trump", game.getTrumpCard().code());
        for (Seat s : Seat.values()) {
            line(sb, "deal." + s.name(), joinCards(game.getOriginalDeal().get(s)));
        }
        StringBuilder plays = new StringBuilder();
        for (PlayRecord p : game.getPlayLog()) {
            if (plays.length() > 0) plays.append(' ');
            plays.append(p.getSeat().getCode()).append(':').append(p.getCard().code());
        }
        line(sb, "plays", plays.toString());
        return sb.toString();
    }

    private static void line(StringBuilder sb, String key, String value) {
        sb.append(key).append('=').append(value).append('\n');
    }

    private static String joinCards(List<Card> cards) {
        StringBuilder sb = new StringBuilder();
        for (Card c : cards) {
            if (sb.length() > 0) sb.append(' ');
            sb.append(c.code());
        }
        return sb.toString();
    }

    /** Backslash escapes so that any Unicode name fits on one line. */
    static String escape(String s) {
        StringBuilder sb = new StringBuilder();
        for (char ch : s.toCharArray()) {
            switch (ch) {
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default: sb.append(ch);
            }
        }
        return sb.toString();
    }

    static String unescape(String s) throws SaveFormatException {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch != '\\') { sb.append(ch); continue; }
            if (++i >= s.length()) throw new SaveFormatException("Unfinished escape sequence in '" + s + "'");
            char e = s.charAt(i);
            switch (e) {
                case '\\': sb.append('\\'); break;
                case 'n': sb.append('\n'); break;
                case 'r': sb.append('\r'); break;
                case 't': sb.append('\t'); break;
                default: throw new SaveFormatException("Unsupported escape sequence \\" + e);
            }
        }
        return sb.toString();
    }

    // ---------------- loading ----------------

    @Override
    public WhistGame load(Path file) throws IOException, SaveFormatException {
        if (!Files.exists(file)) {
            throw new NoSuchFileException(file.toString(), null, "File not found");
        }
        if (Files.size(file) > MAX_FILE_BYTES) {
            throw new SaveFormatException("File is too large to be a whist save file.");
        }
        byte[] bytes = Files.readAllBytes(file);
        String text;
        try {
            text = StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(java.nio.ByteBuffer.wrap(bytes)).toString();
        } catch (CharacterCodingException e) {
            throw new SaveFormatException("File is not valid UTF-8 text.", e);
        }
        return decode(text);
    }

    public WhistGame decode(String text) throws SaveFormatException {
        Map<String, String> kv = parseLines(text);
        try {
            require(kv, "format", FORMAT_ID);
            String version = get(kv, "version");
            if (!String.valueOf(VERSION).equals(version)) {
                throw new SaveFormatException("Unsupported save version " + version + " (expected " + VERSION + ").");
            }
            String name = unescape(get(kv, "humanName"));
            ScoringRule scoring = RuleCatalog.scoringById(get(kv, "scoring"));
            Random random = new Random();
            PlayStrategy strategy = RuleCatalog.strategyById(get(kv, "strategy"), random);
            int handNumber = parseInt(get(kv, "handNumber"), "handNumber");
            if (handNumber < 1) throw new SaveFormatException("handNumber must be at least 1.");

            List<int[]> history = new ArrayList<>();
            List<Suit> trumps = new ArrayList<>();
            for (int i = 1; i < handNumber; i++) {
                String h = kv.remove("history." + i);
                if (h == null) throw new SaveFormatException("Missing history." + i);
                String[] parts = h.split(",");
                if (parts.length != 3 || parts[0].length() != 1) {
                    throw new SaveFormatException("history." + i + " must look like 'H,8,5'");
                }
                trumps.add(Suit.fromCode(parts[0].charAt(0)));
                history.add(new int[] { parseInt(parts[1], "history." + i), parseInt(parts[2], "history." + i) });
            }

            Seat dealer = Seat.valueOf(get(kv, "dealer"));
            Card trump = Card.parse(get(kv, "trump"));
            Map<Seat, List<Card>> deal = new EnumMap<>(Seat.class);
            for (Seat s : Seat.values()) {
                deal.put(s, parseCards(get(kv, "deal." + s.name())));
            }
            List<PlayRecord> plays = parsePlays(kv.containsKey("plays") ? kv.remove("plays") : "");

            if (!kv.isEmpty()) {
                throw new SaveFormatException("Unsupported key(s): " + kv.keySet());
            }
            return WhistGame.restore(name, scoring, strategy, random, history, trumps,
                    handNumber, dealer, trump, deal, plays);
        } catch (IllegalArgumentException e) {
            throw new SaveFormatException("Invalid save data: " + e.getMessage(), e);
        }
    }

    private static Map<String, String> parseLines(String text) throws SaveFormatException {
        Map<String, String> kv = new LinkedHashMap<>();
        String[] lines = text.split("\\r?\\n", -1);
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            if (i == 0 && line.startsWith("﻿")) line = line.substring(1); // byte-order mark
            if (line.trim().isEmpty() || line.startsWith("#")) continue;
            int eq = line.indexOf('=');
            if (eq <= 0) throw new SaveFormatException("Line " + (i + 1) + ": expected key=value");
            String key = line.substring(0, eq).trim();
            if (kv.put(key, line.substring(eq + 1)) != null) {
                throw new SaveFormatException("Line " + (i + 1) + ": duplicate key '" + key + "'");
            }
        }
        if (kv.isEmpty()) throw new SaveFormatException("The file is empty.");
        return kv;
    }

    private static String get(Map<String, String> kv, String key) throws SaveFormatException {
        String v = kv.remove(key);
        if (v == null) throw new SaveFormatException("Missing required key '" + key + "'.");
        if (v.trim().isEmpty()) throw new SaveFormatException("Key '" + key + "' has an empty value.");
        return v.trim();
    }

    private static void require(Map<String, String> kv, String key, String expected) throws SaveFormatException {
        String v = get(kv, key);
        if (!expected.equals(v)) throw new SaveFormatException("Not a whist save file (format='" + v + "').");
    }

    private static int parseInt(String s, String key) throws SaveFormatException {
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            throw new SaveFormatException("'" + s + "' is not a whole number (" + key + ").");
        }
    }

    private static List<Card> parseCards(String s) {
        List<Card> cards = new ArrayList<>();
        for (String code : s.trim().split("\\s+")) {
            if (!code.isEmpty()) cards.add(Card.parse(code));
        }
        return cards;
    }

    private static List<PlayRecord> parsePlays(String s) throws SaveFormatException {
        List<PlayRecord> list = new ArrayList<>();
        for (String token : s.trim().split("\\s+")) {
            if (token.isEmpty()) continue;
            if (token.length() != 4 || token.charAt(1) != ':') {
                throw new SaveFormatException("Bad play '" + token + "' (expected e.g. N:AS).");
            }
            Seat seat = null;
            for (Seat st : Seat.values()) if (st.getCode() == token.charAt(0)) seat = st;
            if (seat == null) throw new SaveFormatException("Unknown seat in play '" + token + "'.");
            list.add(new PlayRecord(seat, Card.parse(token.substring(2))));
        }
        return list;
    }
}
