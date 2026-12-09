package whist.gui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.JPanel;
import whist.logic.WhistGame;
import whist.model.Card;
import whist.model.Seat;
import whist.model.Trick;
import whist.player.Player;

/** Custom-painted card table: the trick in the middle, the user's hand along the bottom. */
final class TablePanel extends JPanel {
    private static final Color FELT = new Color(38, 104, 90);
    private static final int CARD_W = 62;
    private static final int CARD_H = 88;

    private WhistGame game;
    private boolean inputEnabled;
    private final Consumer<Card> cardClickHandler;
    private final List<Rectangle> handRects = new ArrayList<>();
    private final List<Card> handCards = new ArrayList<>();
    private Card hoverCard;

    TablePanel(Consumer<Card> cardClickHandler) {
        this.cardClickHandler = cardClickHandler;
        setPreferredSize(new Dimension(820, 560));
        setMinimumSize(new Dimension(640, 480));
        CardMouseHandler handler = new CardMouseHandler();
        addMouseListener(handler);
        addMouseMotionListener(handler);
        setToolTipText("");
    }

    void setGame(WhistGame game) {
        this.game = game;
        repaint();
    }

    void setInputEnabled(boolean enabled) {
        this.inputEnabled = enabled;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        g.setColor(FELT);
        g.fillRoundRect(8, 8, w - 16, h - 16, 24, 24);
        handRects.clear();
        handCards.clear();
        if (game == null || game.getHandNumber() == 0) {
            drawCentered(g, "Start a new game from the Game menu.", w / 2, h / 2, Color.WHITE, 16);
            g.dispose();
            return;
        }
        drawHeader(g, w);
        drawSeats(g, w, h);
        drawTrick(g, w, h);
        drawHumanHand(g, w, h);
        g.dispose();
    }

    private void drawHeader(Graphics2D g, int w) {
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        g.setColor(Color.WHITE);
        Trick cur = game.getCurrentTrick();
        String left = cur != null && !cur.isEmpty() ? "Current trick" : "Waiting for lead";
        g.drawString(left, 30, 38);
        Seat leader = cur != null ? cur.getLeader() : null;
        String right = leader == null ? "Hand finished" : "Leader: " + leader.displayName();
        FontMetrics fm = g.getFontMetrics();
        g.drawString(right, w - 30 - fm.stringWidth(right), 38);
        String trump = "Trump: " + game.getTrumpSuit().getSymbol() + " " + game.getTrumpSuit().displayName();
        g.setColor(new Color(255, 230, 150));
        g.drawString(trump, w - 30 - fm.stringWidth(trump), 58);
    }

    private void drawSeats(Graphics2D g, int w, int h) {
        int cx = w / 2, cy = (h - 140) / 2 + 20;
        for (Seat s : Seat.values()) {
            Player p = game.getPlayer(s);
            String label = p.getName() + (s == Seat.SOUTH ? "" : "  (" + p.getHand().size() + " cards)");
            if (s == game.getDealer()) label += "  [dealer]";
            int x, y;
            switch (s) {
                case NORTH: x = cx; y = cy - 150; break;
                case SOUTH: x = cx; y = cy + 150; break;
                case EAST: x = cx + 250; y = cy - 60; break;
                default: x = cx - 250; y = cy - 60; break;
            }
            Color c = s == game.getTurn() ? CardPainter.HIGHLIGHT : new Color(220, 235, 230);
            drawCentered(g, (s == game.getTurn() ? "▶ " : "") + label, x, y, c, 13);
            if (s == Seat.EAST || s == Seat.WEST) {
                if (p.getHand().size() > 0) CardPainter.paintBack(g, x - 15, y + 8, 30, 42);
            }
        }
    }

    private void drawTrick(Graphics2D g, int w, int h) {
        int cx = w / 2, cy = (h - 140) / 2 + 20;
        Trick shown = game.getCurrentTrick();
        boolean showingLast = false;
        if ((shown == null || shown.isEmpty()) && game.getLastCompletedTrick() != null) {
            shown = game.getLastCompletedTrick();
            showingLast = true;
        }
        if (shown == null) return;
        for (Seat s : Seat.values()) {
            Card c = shown.cardOf(s);
            if (c == null) continue;
            int x, y;
            switch (s) {
                case NORTH: x = cx - CARD_W / 2; y = cy - CARD_H - 30; break;
                case SOUTH: x = cx - CARD_W / 2; y = cy + 10; break;
                case EAST: x = cx + 70; y = cy - CARD_H / 2 - 10; break;
                default: x = cx - 70 - CARD_W; y = cy - CARD_H / 2 - 10; break;
            }
            CardPainter.paintCard(g, c, x, y, CARD_W, CARD_H, showingLast && s == shown.getWinner(), false);
        }
        if (showingLast) {
            String msg = "Last trick won by " + game.getPlayer(shown.getWinner()).getName();
            drawCentered(g, msg, cx, cy + CARD_H + 40, new Color(255, 230, 150), 13);
        }
    }

    private void drawHumanHand(Graphics2D g, int w, int h) {
        List<Card> cards = game.getHuman().getHand().getCards();
        if (cards.isEmpty()) return;
        List<Card> legal = game.legalCards(WhistGame.HUMAN_SEAT);
        int available = w - 60;
        int step = Math.min(CARD_W + 8, (available - CARD_W) / Math.max(1, cards.size() - 1));
        int total = step * (cards.size() - 1) + CARD_W;
        int x = (w - total) / 2;
        int baseY = h - CARD_H - 28;
        for (Card c : cards) {
            boolean playable = inputEnabled && legal.contains(c);
            int y = baseY - (playable && c.equals(hoverCard) ? 14 : 0);
            CardPainter.paintCard(g, c, x, y, CARD_W, CARD_H, playable && c.equals(hoverCard), inputEnabled && !playable);
            handRects.add(new Rectangle(x, y, (c == cards.get(cards.size() - 1)) ? CARD_W : step, CARD_H));
            handCards.add(c);
            x += step;
        }
    }

    private static void drawCentered(Graphics2D g, String s, int x, int y, Color c, int size) {
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, size));
        FontMetrics fm = g.getFontMetrics();
        g.setColor(c);
        g.drawString(s, x - fm.stringWidth(s) / 2, y);
    }

    private Card cardAt(int x, int y) {
        for (int i = handRects.size() - 1; i >= 0; i--) {
            if (handRects.get(i).contains(x, y)) return handCards.get(i);
        }
        return null;
    }

    @Override
    public String getToolTipText(MouseEvent e) {
        Card c = cardAt(e.getX(), e.getY());
        return c == null ? null : c.getRank().name().toLowerCase() + " of " + c.getSuit().displayName().toLowerCase();
    }

    /** Private inner handler: turns mouse clicks on the hand into card selections. */
    private final class CardMouseHandler extends MouseAdapter {
        @Override
        public void mouseClicked(MouseEvent e) {
            Card c = cardAt(e.getX(), e.getY());
            if (c != null) cardClickHandler.accept(c);
        }

        @Override
        public void mouseMoved(MouseEvent e) {
            Card c = cardAt(e.getX(), e.getY());
            if (c == null ? hoverCard != null : !c.equals(hoverCard)) {
                hoverCard = c;
                repaint();
            }
        }
    }
}
