package whist.gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import whist.model.Card;

/** Draws cards with Java2D only, so the program needs no image files. */
final class CardPainter {
    static final Color CARD_FACE = new Color(252, 250, 242);
    static final Color RED = new Color(190, 40, 50);
    static final Color BLACK = new Color(25, 25, 30);
    static final Color HIGHLIGHT = new Color(255, 205, 60);

    private CardPainter() { }

    static void paintCard(Graphics2D g, Card card, int x, int y, int w, int h, boolean highlighted, boolean dimmed) {
        int arc = Math.max(6, w / 6);
        g.setColor(new Color(0, 0, 0, 60));
        g.fillRoundRect(x + 2, y + 3, w, h, arc, arc);
        g.setColor(CARD_FACE);
        g.fillRoundRect(x, y, w, h, arc, arc);
        g.setStroke(new BasicStroke(highlighted ? 3f : 1f));
        g.setColor(highlighted ? HIGHLIGHT : new Color(160, 160, 150));
        g.drawRoundRect(x, y, w, h, arc, arc);

        Color ink = card.getSuit().isRed() ? RED : BLACK;
        g.setColor(ink);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, Math.max(11, w / 4)));
        g.drawString(card.getRank().getLabel(), x + w / 9, y + w / 4 + 6);

        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, Math.max(16, w / 2)));
        FontMetrics fm = g.getFontMetrics();
        String sym = card.getSuit().getSymbol();
        g.drawString(sym, x + (w - fm.stringWidth(sym)) / 2, y + h / 2 + fm.getAscent() / 3 + 4);

        if (dimmed) {
            g.setColor(new Color(40, 40, 40, 90));
            g.fillRoundRect(x, y, w, h, arc, arc);
        }
    }

    static void paintBack(Graphics2D g, int x, int y, int w, int h) {
        int arc = Math.max(6, w / 6);
        g.setColor(new Color(40, 60, 110));
        g.fillRoundRect(x, y, w, h, arc, arc);
        g.setColor(new Color(230, 230, 240));
        g.setStroke(new BasicStroke(1f));
        g.drawRoundRect(x + 3, y + 3, w - 6, h - 6, arc, arc);
    }
}
