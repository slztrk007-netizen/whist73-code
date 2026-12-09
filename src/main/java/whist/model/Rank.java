package whist.model;

/** Card ranks from two (lowest) to ace (highest). */
public enum Rank {
    TWO(2, "2", '2'), THREE(3, "3", '3'), FOUR(4, "4", '4'), FIVE(5, "5", '5'),
    SIX(6, "6", '6'), SEVEN(7, "7", '7'), EIGHT(8, "8", '8'), NINE(9, "9", '9'),
    TEN(10, "10", 'T'), JACK(11, "J", 'J'), QUEEN(12, "Q", 'Q'), KING(13, "K", 'K'),
    ACE(14, "A", 'A');

    private final int value;
    private final String label;
    private final char code;

    Rank(int value, String label, char code) {
        this.value = value;
        this.label = label;
        this.code = code;
    }

    public int getValue() { return value; }
    public String getLabel() { return label; }
    public char getCode() { return code; }

    public static Rank fromCode(char code) {
        for (Rank r : values()) {
            if (r.code == Character.toUpperCase(code)) {
                return r;
            }
        }
        throw new IllegalArgumentException("Unknown rank code: '" + code + "'");
    }
}
