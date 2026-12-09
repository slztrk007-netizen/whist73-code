package whist.model;

/** The four French suits. Each suit has a one-letter code used in save files. */
public enum Suit {
    CLUBS('C', "♣", false),
    DIAMONDS('D', "♦", true),
    HEARTS('H', "♥", true),
    SPADES('S', "♠", false);

    private final char code;
    private final String symbol;
    private final boolean red;

    Suit(char code, String symbol, boolean red) {
        this.code = code;
        this.symbol = symbol;
        this.red = red;
    }

    public char getCode() { return code; }
    public String getSymbol() { return symbol; }
    public boolean isRed() { return red; }

    public String displayName() {
        String n = name().toLowerCase();
        return Character.toUpperCase(n.charAt(0)) + n.substring(1);
    }

    public static Suit fromCode(char code) {
        for (Suit s : values()) {
            if (s.code == Character.toUpperCase(code)) {
                return s;
            }
        }
        throw new IllegalArgumentException("Unknown suit code: '" + code + "'");
    }
}
