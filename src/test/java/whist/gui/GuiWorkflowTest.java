package whist.gui;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.WindowEvent;
import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicReference;
import javax.imageio.ImageIO;
import javax.swing.AbstractButton;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.RowSorter;
import javax.swing.SortOrder;
import javax.swing.SwingUtilities;
import javax.swing.text.JTextComponent;
import whist.logic.WhistGame;
import whist.model.Card;
import whist.model.Seat;
import whist.model.Suit;
import whist.model.Trick;

/**
 * Automated GUI workflow tests GT01-GT13. Drives the real MainFrame: presses its buttons,
 * reads its dialogs and status bar. Needs a display (desktop or Xvfb). Usage:
 *   java -Duser.home=<empty temp dir> -Dwhist.computerDelayMs=60 -cp build/classes:build/test-classes
 *        whist.gui.GuiWorkflowTest <sample-data dir> <screenshot dir>
 * Private fields are read with reflection only for checking results.
 */
public final class GuiWorkflowTest {
    private static final List<String> results = new ArrayList<>();
    private static int failures;
    private static Path samples;
    private static Path shots;

    public static void main(String[] args) throws Exception {
        samples = Paths.get(args[0]).toAbsolutePath();
        shots = Paths.get(args[1]).toAbsolutePath();
        Files.createDirectories(shots);
        Path home = Paths.get(System.getProperty("user.home"));
        if (Files.exists(MainFrame.DEFAULT_SAVE)) throw new IllegalStateException("Use an empty user.home");

        // GT01 first start, no save file -> new-game dialog, no error
        AtomicReference<MainFrame> ref = new AtomicReference<>();
        SwingUtilities.invokeLater(() -> {
            MainFrame f = new MainFrame();
            ref.set(f);
            f.setVisible(true);
            f.startup();
        });
        JDialog d = waitDialog("New game");
        record("GT01", "Start with no save file", "New-game dialog, no error",
                d != null ? "Dialog '" + d.getTitle() + "' shown" : "no dialog", d != null);
        MainFrame frame = ref.get();

        // GT02 empty name
        JTextField name = find(d, JTextField.class);
        onEdt(() -> { name.setText("   "); return null; });
        click(button(d, "Start game"));
        sleep(300);
        String err = onEdt(() -> errorLabel(d));
        record("GT02", "Empty name, Start game", "Red message 'Player name must not be empty.'",
                "Label: '" + err + "', dialog still open: " + d.isShowing(),
                err.contains("must not be empty") && d.isShowing());
        onEdt(() -> { name.setText("Ayşe Test"); return null; });
        click(button(d, "Start game"));
        sleep(500);

        // GT04 click while a computer is to play: play a legal card, then immediately click another one
        WhistGame g = game(frame);
        waitHumanTurn(frame, g);
        Method click = MainFrame.class.getDeclaredMethod("onCardClicked", Card.class);
        click.setAccessible(true);
        String[] st4 = new String[1];
        int[] sizes = new int[2];
        onEdt(() -> {
            click.invoke(frame, g.legalCards(Seat.SOUTH).get(0)); // legal play -> computer's turn starts
            sizes[0] = g.getHuman().getHand().size();
            click.invoke(frame, g.getHuman().getHand().getCards().get(0)); // second click during computer turn
            sizes[1] = g.getHuman().getHand().size();
            st4[0] = ((JLabel) field(frame, "statusLabel")).getText();
            return null;
        });
        record("GT04", "Click a card while a computer is to play", "Status 'Please wait - it is X's turn.'",
                "Status: '" + st4[0] + "'; hand " + sizes[0] + " -> " + sizes[1],
                st4[0].startsWith("Please wait") && sizes[0] == sizes[1]);
        screenshot("gt04_table.png");

        // GT03 illegal card (revoke)
        boolean gt03Done = false;
        while (!gt03Done && onEdt(g::isHandInProgress)) {
            waitHumanTurn(frame, g);
            Card illegal = onEdt(() -> findRevoke(g));
            if (illegal != null) {
                int before = onEdt(() -> g.getHuman().getHand().size());
                invoke(frame, "onCardClicked", illegal);
                String s = status(frame);
                int after = onEdt(() -> g.getHuman().getHand().size());
                record("GT03", "Click " + illegal + " when able to follow suit",
                        "Status 'Illegal move: You must follow suit...'; card stays",
                        "Status: '" + s + "'; hand " + before + " -> " + after,
                        s.startsWith("Illegal move: You must follow suit") && before == after);
                screenshot("gt03_illegal_move.png");
                gt03Done = true;
            } else {
                playHumanLegal(frame, g);
            }
        }
        if (!gt03Done) record("GT03", "Revoke attempt", "rejected", "no revoke opportunity in this hand", false);

        // GT05 show selected trick with no selection
        while (onEdt(() -> g.getCompletedTricks().size()) < 3) { waitHumanTurn(frame, g); playHumanLegal(frame, g); }
        JTable trickTable = (JTable) field(frame, "trickTable");
        onEdt(() -> { trickTable.clearSelection(); return null; });
        clickLater(button(frame, "Show selected trick"));
        JDialog e5 = waitDialog("No trick selected");
        String m5 = dialogText(e5);
        closeDialog(e5, "OK");
        record("GT05", "'Show selected trick' with no row selected", "Error 'Select a trick in the table first.'",
                "Dialog: '" + m5.trim() + "'", m5.contains("Select a trick"));

        // GT06 sorted table -> correct underlying trick
        onEdt(() -> {
            List<RowSorter.SortKey> keys = new ArrayList<>();
            keys.add(new RowSorter.SortKey(6, SortOrder.DESCENDING)); // Winner column
            trickTable.getRowSorter().setSortKeys(keys);
            trickTable.setRowSelectionInterval(0, 0);
            return null;
        });
        int modelRow = onEdt(() -> trickTable.convertRowIndexToModel(0));
        Trick expected = onEdt(() -> g.getCompletedTricks().get(modelRow));
        clickLater(button(frame, "Show selected trick"));
        JDialog d6 = waitDialog("Trick details");
        String m6 = dialogText(d6);
        closeDialog(d6, "OK");
        boolean ok6 = m6.contains("Trick " + (modelRow + 1) + " ");
        for (Card c : expected.getPlays().values()) ok6 &= m6.contains(c.toString());
        record("GT06", "Sort by Winner, select first view row, show details",
                "Details of the trick in that row (model row " + (modelRow + 1) + ")",
                "View row 0 -> trick " + (modelRow + 1) + "; all 4 cards shown: " + ok6, ok6);

        // GT07 save, restart, resume
        waitHumanTurn(frame, g);
        Path saveFile = MainFrame.DEFAULT_SAVE;
        Files.createDirectories(saveFile.getParent());
        clickLater(button(frame, "Save game"));
        JDialog chooser = waitDialog(null);
        approveChooser(chooser, saveFile.toFile());
        sleep(400);
        String st7 = status(frame);
        List<Card> handBefore = onEdt(() -> g.getHuman().getHand().getCards());
        AtomicReference<MainFrame> ref2 = new AtomicReference<>();
        SwingUtilities.invokeLater(() -> {
            MainFrame f2 = new MainFrame();
            ref2.set(f2);
            f2.setVisible(true);
            f2.startup();
        });
        JDialog resume = waitDialog("Resume game");
        closeDialog(resume, "Yes");
        sleep(600);
        MainFrame frame2 = ref2.get();
        WhistGame g2 = game(frame2);
        List<Card> handAfter = onEdt(() -> g2.getHuman().getHand().getCards());
        boolean ok7 = st7.startsWith("Game saved") && handBefore.equals(handAfter)
                && onEdt(() -> g2.getTurn() == Seat.SOUTH) && Files.exists(saveFile);
        record("GT07", "Save, start program again, answer Yes", "Same hand, turn and score",
                "Status '" + st7 + "'; restored hand equal: " + handBefore.equals(handAfter), ok7);
        onEdt(() -> { frame.dispose(); return null; });
        final MainFrame f = frame2;

        // GT08 unsaved changes on close -> Cancel
        playHumanLegal(f, g2);
        SwingUtilities.invokeLater(() -> f.dispatchEvent(new WindowEvent(f, WindowEvent.WINDOW_CLOSING)));
        JDialog d8 = waitDialog("Unsaved changes");
        String m8 = dialogText(d8);
        closeDialog(d8, "Cancel");
        sleep(300);
        record("GT08", "Play a card, close window, choose Cancel", "Save/Discard/Cancel dialog; window stays open",
                "Dialog: '" + m8.replace('\n', ' ').trim() + "'; window open: " + f.isDisplayable(),
                m8.contains("unsaved changes") && f.isDisplayable());

        // GT10 open -> cancel (first answer Discard to unsaved-changes)
        clickLater(button(f, "Load game"));
        closeDialog(waitDialog("Unsaved changes"), "Discard");
        JDialog ch10 = waitDialog(null);
        cancelChooser(ch10);
        sleep(300);
        String st10 = status(f);
        record("GT10", "Load game, press Cancel in file dialog", "Status 'Open cancelled.'; game unchanged",
                "Status: '" + st10 + "'; same game object: " + (game(f) == g2),
                st10.equals("Open cancelled.") && game(f) == g2);

        // GT09 malformed file -> error, game unchanged
        waitHumanTurn(f, g2);
        List<Card> h9 = onEdt(() -> g2.getHuman().getHand().getCards());
        // save first so no unsaved-changes prompt interferes
        clickLater(button(f, "Save game"));
        sleep(500);
        clickLater(button(f, "Load game"));
        approveChooser(waitDialog(null), samples.resolve("malformed_duplicate_card.txt").toFile());
        JDialog d9 = waitDialog("Open failed");
        String m9 = dialogText(d9);
        screenshot("gt09_malformed_file.png");
        closeDialog(d9, "OK");
        boolean ok9 = m9.contains("Card dealt twice") && m9.contains("not changed") && game(f) == g2
                && h9.equals(onEdt(() -> g2.getHuman().getHand().getCards()));
        record("GT09", "Open sample-data/malformed_duplicate_card.txt", "Error dialog; current game unchanged",
                "Dialog: '" + firstLines(m9) + "'; game unchanged: " + ok9, ok9);

        // GT11 finish a hand
        int handNo = onEdt(g2::getHandNumber);
        JDialog d11 = null;
        while (d11 == null) {
            d11 = findDialog("Hand " + handNo + " finished");
            if (d11 != null) break;
            if (onEdt(() -> g2.getTurn() == Seat.SOUTH && !(Boolean) field(f, "computerThinking"))) {
                playHumanLegal(f, g2);
            }
            sleep(50);
        }
        String m11 = dialogText(d11);
        screenshot("gt11_hand_finished.png");
        closeDialog(d11, "OK");
        sleep(500);
        // A big score can end the game in the first hand: answer "No", and no new hand is dealt.
        JDialog gameOver = findDialog("Game over");
        if (gameOver != null) closeDialog(gameOver, "No");
        int expectedHand = gameOver == null ? handNo + 1 : handNo;
        int rows = onEdt(() -> ((JTable) field(f, "scoreTable")).getRowCount());
        int newHand = onEdt(g2::getHandNumber);
        Seat newDealer = onEdt(g2::getDealer);
        record("GT11", "Play to the end of hand " + handNo, "Summary dialog; score row added; next dealer deals",
                "'" + m11.trim() + "' ; score rows " + rows + "; now hand " + newHand + " dealt by " + newDealer,
                m11.contains("tricks") && rows == handNo && newHand == expectedHand);

        // GT12 minimum size
        onEdt(() -> { f.setSize(f.getMinimumSize()); f.validate(); return null; });
        sleep(500);
        screenshot("gt12_minimum_size.png");
        boolean ok12 = true;
        StringBuilder vis = new StringBuilder();
        for (String b : new String[] { "New game", "Save game", "Load game", "Rules and help" }) {
            JButton btn = button(f, b);
            boolean shown = onEdt(() -> btn.isShowing() && btn.getWidth() > 20);
            ok12 &= shown;
            vis.append(b).append('=').append(shown).append(' ');
        }
        Dimension sz = onEdt(f::getSize);
        record("GT12", "Resize window to minimum (" + sz.width + "x" + sz.height + ")",
                "Buttons and tabs remain visible/usable", vis.toString().trim(), ok12);

        // GT13 open sample_hand3
        clickLater(button(f, "Load game"));
        JDialog maybe = waitAnyDialog();
        if ("Unsaved changes".equals(maybe.getTitle())) { closeDialog(maybe, "Discard"); maybe = waitDialog(null); }
        approveChooser(maybe, samples.resolve("sample_hand3.txt").toFile());
        sleep(700);
        String hand = onEdt(() -> ((JLabel) field(f, "handValue")).getText());
        String score = onEdt(() -> ((JLabel) field(f, "scoreValue")).getText());
        screenshot("gt13_sample_loaded.png");
        record("GT13", "Open sample-data/sample_hand3.txt", "Hand 3, score N-S 0 / E-W 3, your turn",
                "Hand '" + hand + "', score '" + score + "', turn " + game(f).getTurn(),
                hand.equals("3") && score.startsWith("N-S 0   E-W 3") && game(f).getTurn() == Seat.SOUTH);

        System.out.println();
        for (String r : results) System.out.println(r);
        System.out.println();
        System.out.println((results.size() - failures) + " passed, " + failures + " failed, " + results.size() + " total");
        System.exit(failures == 0 ? 0 : 1);
    }

    // ---------------------------------------------------------------- helpers

    private static void record(String id, String input, String expected, String actual, boolean pass) {
        if (!pass) failures++;
        String line = String.join(" | ", id, input, expected, actual, pass ? "PASS" : "FAIL");
        results.add(line);
        System.out.println(line);
    }

    private static Card findRevoke(WhistGame g) {
        Trick t = g.getCurrentTrick();
        if (t == null || t.isEmpty()) return null;
        Suit lead = t.getLeadSuit();
        if (!g.getHuman().getHand().hasSuit(lead)) return null;
        for (Card c : g.getHuman().getHand().getCards()) if (c.getSuit() != lead) return c;
        return null;
    }

    private static void playHumanLegal(MainFrame f, WhistGame g) throws Exception {
        waitHumanTurn(f, g);
        Card c = onEdt(() -> g.legalCards(Seat.SOUTH).isEmpty() ? null : g.legalCards(Seat.SOUTH).get(0));
        if (c != null) invoke(f, "onCardClicked", c);
    }

    private static void waitHumanTurn(MainFrame f, WhistGame g) throws Exception {
        for (int i = 0; i < 600; i++) {
            if (findDialog(null) != null) return; // a dialog needs attention first
            if (onEdt(() -> !g.isHandInProgress()
                    || (g.getTurn() == Seat.SOUTH && !(Boolean) field(f, "computerThinking")))) return;
            sleep(50);
        }
        throw new IllegalStateException("Timed out waiting for the human turn");
    }

    private static WhistGame game(MainFrame f) throws Exception { return onEdt(() -> (WhistGame) field(f, "game")); }

    private static String status(MainFrame f) throws Exception {
        return onEdt(() -> ((JLabel) field(f, "statusLabel")).getText());
    }

    private static Object field(Object o, String name) throws Exception {
        Field fl = o.getClass().getDeclaredField(name);
        fl.setAccessible(true);
        return fl.get(o);
    }

    private static void invoke(MainFrame f, String method, Card c) throws Exception {
        Method m = MainFrame.class.getDeclaredMethod(method, Card.class);
        m.setAccessible(true);
        // invokeLater: the last card of a hand opens a modal dialog, which would block invokeAndWait.
        SwingUtilities.invokeLater(() -> {
            try { m.invoke(f, c); } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
        });
        sleep(150);
    }

    private static <T> T onEdt(Callable<T> c) throws Exception {
        AtomicReference<T> r = new AtomicReference<>();
        AtomicReference<Exception> ex = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> {
            try { r.set(c.call()); } catch (Exception e) { ex.set(e); }
        });
        if (ex.get() != null) throw ex.get();
        return r.get();
    }

    private static JDialog findDialog(String title) {
        for (Window w : Window.getWindows()) {
            if (w instanceof JDialog && w.isShowing()) {
                JDialog d = (JDialog) w;
                if (title == null ? find(d, JFileChooser.class) != null : title.equals(d.getTitle())) return d;
            }
        }
        return null;
    }

    private static JDialog waitDialog(String title) throws Exception {
        for (int i = 0; i < 400; i++) {
            JDialog d = findDialog(title);
            if (d != null) { sleep(150); return d; }
            sleep(50);
        }
        throw new IllegalStateException("Dialog did not appear: " + (title == null ? "file chooser" : title));
    }

    private static JDialog waitAnyDialog() throws Exception {
        for (int i = 0; i < 400; i++) {
            for (Window w : Window.getWindows()) {
                if (w instanceof JDialog && w.isShowing()) { sleep(150); return (JDialog) w; }
            }
            sleep(50);
        }
        throw new IllegalStateException("No dialog appeared");
    }

    private static String dialogText(JDialog d) throws Exception {
        return onEdt(() -> {
            StringBuilder sb = new StringBuilder();
            collectText(d.getContentPane(), sb);
            return sb.toString();
        });
    }

    private static void collectText(Component c, StringBuilder sb) {
        if (c instanceof JLabel && ((JLabel) c).getText() != null) sb.append(((JLabel) c).getText()).append('\n');
        if (c instanceof JTextArea) sb.append(((JTextComponent) c).getText()).append('\n');
        if (c instanceof Container) for (Component k : ((Container) c).getComponents()) collectText(k, sb);
    }

    private static String errorLabel(JDialog d) {
        List<JLabel> labels = new ArrayList<>();
        collect(d.getContentPane(), JLabel.class, labels);
        return labels.get(labels.size() - 1).getText();
    }

    private static void closeDialog(JDialog d, String buttonText) throws Exception { click(button(d, buttonText)); sleep(200); }

    private static JButton button(Container root, String text) {
        List<JButton> all = new ArrayList<>();
        collect(root instanceof JDialog ? ((JDialog) root).getContentPane()
                : root instanceof MainFrame ? ((MainFrame) root).getContentPane() : root, JButton.class, all);
        for (JButton b : all) if (text.equals(b.getText())) return b;
        throw new IllegalStateException("Button not found: " + text);
    }

    private static void click(AbstractButton b) throws Exception { onEdt(() -> { b.doClick(); return null; }); }

    private static void clickLater(AbstractButton b) { SwingUtilities.invokeLater(b::doClick); }

    private static void approveChooser(JDialog d, File file) throws Exception {
        JFileChooser fc = find(d, JFileChooser.class);
        onEdt(() -> { fc.setSelectedFile(file); fc.approveSelection(); return null; });
        sleep(300);
    }

    private static void cancelChooser(JDialog d) throws Exception {
        JFileChooser fc = find(d, JFileChooser.class);
        onEdt(() -> { fc.cancelSelection(); return null; });
    }

    private static <T extends Component> T find(Container root, Class<T> type) {
        List<T> list = new ArrayList<>();
        collect(root, type, list);
        return list.isEmpty() ? null : list.get(0);
    }

    private static <T extends Component> void collect(Component c, Class<T> type, List<T> out) {
        if (type.isInstance(c)) out.add(type.cast(c));
        if (c instanceof Container) for (Component k : ((Container) c).getComponents()) collect(k, type, out);
    }

    private static String firstLines(String s) {
        String[] l = s.trim().split("\n");
        return l.length > 1 ? l[0] + " " + l[1] : l[0];
    }

    private static void screenshot(String name) throws Exception {
        sleep(300);
        Robot r = new Robot();
        Rectangle screen = new Rectangle(Toolkit.getDefaultToolkit().getScreenSize());
        ImageIO.write(r.createScreenCapture(screen), "png", shots.resolve(name).toFile());
    }

    private static void sleep(long ms) throws InterruptedException { Thread.sleep(ms); }
}
