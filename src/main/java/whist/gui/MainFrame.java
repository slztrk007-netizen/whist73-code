package whist.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileNameExtensionFilter;
import whist.logic.HandResult;
import whist.logic.PlayResult;
import whist.logic.WhistGame;
import whist.model.Card;
import whist.model.IllegalMoveException;
import whist.model.Partnership;
import whist.model.Seat;
import whist.model.Trick;
import whist.persistence.GameStore;
import whist.persistence.SaveFormatException;
import whist.persistence.TextGameStore;
import whist.player.Player;

/** Main window. Event handlers only call game/persistence methods and refresh the views. */
public final class MainFrame extends JFrame {
    private static final String CMD_NEW = "new";
    private static final String CMD_OPEN = "open";
    private static final String CMD_SAVE = "save";
    private static final String CMD_SAVE_AS = "saveAs";
    private static final String CMD_EXIT = "exit";
    private static final String CMD_RULES = "rules";
    private static final String CMD_TRICK_DETAILS = "trickDetails";
    private static final int COMPUTER_DELAY_MS = Integer.getInteger("whist.computerDelayMs", 650);
    private static final int AFTER_TRICK_DELAY_MS = 2 * COMPUTER_DELAY_MS;

    public static final Path DEFAULT_SAVE =
            Paths.get(System.getProperty("user.home"), "CS2001Whist", "whist-save.txt");

    private final GameStore store = new TextGameStore();
    private final ActionHandler actions = new ActionHandler();
    private final TablePanel tablePanel = new TablePanel(this::onCardClicked);
    private final TrickTableModel trickModel = new TrickTableModel();
    private final ScoreTableModel scoreModel = new ScoreTableModel();
    private final JTable trickTable = new JTable(trickModel);
    private final JTable scoreTable = new JTable(scoreModel);
    private final JLabel statusLabel = new JLabel(" ");

    private final JLabel modeValue = new JLabel();
    private final JLabel scoringValue = new JLabel();
    private final JLabel levelValue = new JLabel();
    private final JLabel handValue = new JLabel();
    private final JLabel dealerValue = new JLabel();
    private final JLabel trumpValue = new JLabel();
    private final JLabel leaderValue = new JLabel();
    private final JLabel turnValue = new JLabel();
    private final JLabel tricksValue = new JLabel();
    private final JLabel scoreValue = new JLabel();

    private WhistGame game;
    private Path currentFile;
    private boolean dirty;
    private boolean computerThinking;
    private boolean trickJustFinished;
    private int generation;
    private SwingWorker<Void, Void> computerWorker;

    public MainFrame() {
        super("Whist");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                exitApplication();
            }
        });
        setJMenuBar(buildMenu());
        setLayout(new BorderLayout());
        add(buildHeader(), BorderLayout.NORTH);
        add(buildTabs(), BorderLayout.CENTER);
        add(new JScrollPane(buildSidePanel(), JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER), BorderLayout.EAST);
        add(buildStatusBar(), BorderLayout.SOUTH);
        setMinimumSize(new Dimension(900, 600));
        pack();
        setLocationRelativeTo(null);
        refreshViews();
    }

    // ------------------------------------------------------------------ layout

    private JMenuBar buildMenu() {
        JMenuBar bar = new JMenuBar();
        JMenu gameMenu = new JMenu("Game");
        gameMenu.setMnemonic(KeyEvent.VK_G);
        gameMenu.add(menuItem("New game...", CMD_NEW, KeyEvent.VK_N));
        gameMenu.add(menuItem("Open...", CMD_OPEN, KeyEvent.VK_O));
        gameMenu.add(menuItem("Save", CMD_SAVE, KeyEvent.VK_S));
        gameMenu.add(menuItem("Save as...", CMD_SAVE_AS, 0));
        gameMenu.addSeparator();
        gameMenu.add(menuItem("Exit", CMD_EXIT, KeyEvent.VK_Q));
        JMenu help = new JMenu("Help");
        help.add(menuItem("Rules and help", CMD_RULES, KeyEvent.VK_F1));
        bar.add(gameMenu);
        bar.add(help);
        return bar;
    }

    private JMenuItem menuItem(String text, String cmd, int key) {
        JMenuItem item = new JMenuItem(text);
        item.setActionCommand(cmd);
        item.addActionListener(actions);
        if (key == KeyEvent.VK_F1) {
            item.setAccelerator(KeyStroke.getKeyStroke(key, 0));
        } else if (key != 0) {
            item.setAccelerator(KeyStroke.getKeyStroke(key, Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx()));
        }
        return item;
    }

    private JComponent buildHeader() {
        JLabel title = new JLabel("  Whist  -  CS2001 Java Game Project");
        title.setOpaque(true);
        title.setBackground(new Color(28, 50, 66));
        title.setForeground(Color.WHITE);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 15f));
        title.setBorder(BorderFactory.createEmptyBorder(8, 6, 8, 6));
        return title;
    }

    private JComponent buildTabs() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Table", new JScrollPane(tablePanel));

        trickTable.setAutoCreateRowSorter(true);
        trickTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JButton details = button("Show selected trick", CMD_TRICK_DETAILS);
        JPanel trickPanel = new JPanel(new BorderLayout(6, 6));
        trickPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        trickPanel.add(new JScrollPane(trickTable), BorderLayout.CENTER);
        JPanel south = new JPanel(new BorderLayout());
        south.add(details, BorderLayout.EAST);
        south.add(new JLabel("Click a column header to sort."), BorderLayout.WEST);
        trickPanel.add(south, BorderLayout.SOUTH);
        tabs.addTab("Tricks this hand", trickPanel);

        scoreTable.setAutoCreateRowSorter(true);
        JPanel scorePanel = new JPanel(new BorderLayout());
        scorePanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        scorePanel.add(new JScrollPane(scoreTable), BorderLayout.CENTER);
        tabs.addTab("Score sheet", scorePanel);
        return tabs;
    }

    private JComponent buildSidePanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        p.setPreferredSize(new Dimension(250, 520));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(2, 0, 2, 0);

        JLabel heading = new JLabel("GAME CONTROLS");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 13f));
        heading.setForeground(new Color(38, 104, 90));
        p.add(heading, c);
        c.gridy++;
        c.insets = new Insets(8, 0, 0, 0);
        addInfo(p, c, "Mode", modeValue);
        addInfo(p, c, "Scoring", scoringValue);
        addInfo(p, c, "Computer level", levelValue);
        addInfo(p, c, "Hand", handValue);
        addInfo(p, c, "Dealer", dealerValue);
        addInfo(p, c, "Trump", trumpValue);
        addInfo(p, c, "Leader", leaderValue);
        addInfo(p, c, "Turn", turnValue);
        addInfo(p, c, "Tricks this hand", tricksValue);
        addInfo(p, c, "Score", scoreValue);

        c.insets = new Insets(14, 0, 4, 0);
        p.add(button("New game", CMD_NEW), c);
        c.gridy++;
        c.insets = new Insets(4, 0, 4, 0);
        p.add(button("Save game", CMD_SAVE), c);
        c.gridy++;
        p.add(button("Load game", CMD_OPEN), c);
        c.gridy++;
        p.add(button("Rules and help", CMD_RULES), c);
        c.gridy++;
        c.weighty = 1;
        p.add(new JLabel(" "), c); // pushes everything to the top
        return p;
    }

    private void addInfo(JPanel p, GridBagConstraints c, String label, JLabel value) {
        JLabel l = new JLabel(label);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 11f));
        p.add(l, c);
        c.gridy++;
        Insets old = c.insets;
        c.insets = new Insets(0, 0, 0, 0);
        p.add(value, c);
        c.insets = old;
        c.gridy++;
    }

    private JButton button(String text, String cmd) {
        JButton b = new JButton(text);
        b.setActionCommand(cmd);
        b.addActionListener(actions);
        return b;
    }

    private JComponent buildStatusBar() {
        statusLabel.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        return statusLabel;
    }

    // ------------------------------------------------------------------ startup

    /** Called once after the window is visible. */
    public void startup() {
        if (Files.exists(DEFAULT_SAVE)) {
            int choice = JOptionPane.showConfirmDialog(this,
                    "A saved game was found:\n" + DEFAULT_SAVE + "\n\nResume it?",
                    "Resume game", JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION && loadFrom(DEFAULT_SAVE)) {
                return;
            }
        }
        NewGameDialog.Settings s = new NewGameDialog(this, "Player").showDialog();
        if (s == null) {
            s = new NewGameDialog.Settings("Player", whist.rules.RuleCatalog.scoringRules().get(0),
                    whist.rules.RuleCatalog.strategies(new java.util.Random()).get(0), new java.util.Random());
        }
        startGame(s);
    }

    // ------------------------------------------------------------------ actions

    private void newGame() {
        if (!confirmUnsavedChanges("start a new game")) return;
        String defaultName = game != null ? game.getHuman().getName() : "Player";
        NewGameDialog.Settings s = new NewGameDialog(this, defaultName).showDialog();
        if (s == null) {
            setStatus("New game cancelled. The current game continues.", false);
            return;
        }
        startGame(s);
    }

    private void startGame(NewGameDialog.Settings s) {
        WhistGame g = WhistGame.create(s.name, s.scoring, s.strategy, s.random);
        g.dealNewHand();
        replaceGame(g, null, true);
        setStatus("New game started. Trump is " + describeTrump() + ".", false);
        continueComputerTurns();
    }

    private void replaceGame(WhistGame g, Path file, boolean unsaved) {
        generation++; // invalidates any running computer worker
        if (computerWorker != null) computerWorker.cancel(true);
        computerThinking = false;
        trickJustFinished = false;
        game = g;
        currentFile = file;
        dirty = unsaved;
        tablePanel.setGame(g);
        trickModel.setGame(g);
        scoreModel.setGame(g);
        refreshViews();
    }

    private void onCardClicked(Card card) {
        if (game == null || !game.isHandInProgress()) {
            setStatus("No hand is in progress. Start a new game.", true);
            return;
        }
        if (computerThinking || game.getTurn() != WhistGame.HUMAN_SEAT) {
            setStatus("Please wait - it is " + game.getCurrentPlayer().getName() + "'s turn.", true);
            return;
        }
        try {
            game.getHuman().choose(card);
            PlayResult r = game.playTurn();
            afterPlay(r);
        } catch (IllegalMoveException | IllegalArgumentException ex) {
            Toolkit.getDefaultToolkit().beep();
            setStatus("Illegal move: " + ex.getMessage(), true);
        }
    }

    private void afterPlay(PlayResult r) {
        dirty = true;
        trickJustFinished = r.completedTrick();
        refreshViews();
        if (r.completedTrick()) {
            Trick t = r.getCompletedTrick();
            setStatus(game.getPlayer(t.getWinner()).getName() + " won trick " + game.getCompletedTricks().size()
                    + " with " + t.cardOf(t.getWinner()) + ".", false);
        }
        if (r.completedHand()) {
            handleHandFinished(r.getHandResult());
        } else {
            continueComputerTurns();
        }
    }

    private void handleHandFinished(HandResult result) {
        JOptionPane.showMessageDialog(this, result.summary(), "Hand " + result.getHandNumber() + " finished",
                JOptionPane.INFORMATION_MESSAGE);
        if (result.endsGame()) {
            boolean weWon = result.getGameWinner() == WhistGame.HUMAN_SEAT.partnership();
            setStatus("Game over - " + result.getGameWinner().getLabel() + " wins.", false);
            int again = JOptionPane.showConfirmDialog(this,
                    (weWon ? "Congratulations! You and North won the game.\n" : "East-West won the game.\n")
                            + "Start a new game?", "Game over", JOptionPane.YES_NO_OPTION);
            if (again == JOptionPane.YES_OPTION) newGame();
            return;
        }
        game.dealNewHand();
        dirty = true;
        trickModel.refresh();
        refreshViews();
        setStatus("Hand " + game.getHandNumber() + " dealt by " + game.getDealer().displayName()
                + ". Trump is " + describeTrump() + ".", false);
        continueComputerTurns();
    }

    /** Lets computer players move one at a time, with a short pause, without freezing the GUI. */
    private void continueComputerTurns() {
        if (game == null || !game.isHandInProgress()) return;
        Player current = game.getCurrentPlayer();
        if (current.needsUserInput()) {
            computerThinking = false;
            refreshViews();
            if (!trickJustFinished || game.getCurrentTrick().isEmpty()) {
                setStatusKeep("Your turn - click a highlighted card.");
            }
            return;
        }
        final int myGeneration = generation;
        final int delay = trickJustFinished ? AFTER_TRICK_DELAY_MS : COMPUTER_DELAY_MS;
        computerThinking = true;
        refreshViews();
        computerWorker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                Thread.sleep(delay); // background thread: the window stays responsive
                return null;
            }

            @Override
            protected void done() { // runs on the event-dispatch thread
                if (isCancelled() || myGeneration != generation) return;
                computerThinking = false;
                try {
                    afterPlay(game.playTurn());
                } catch (IllegalMoveException | RuntimeException ex) {
                    showError("Computer move failed", ex.getMessage());
                }
            }
        };
        computerWorker.execute();
    }

    private void save(boolean askForFile) {
        if (game == null || game.getHandNumber() == 0) {
            showError("Nothing to save", "There is no game in progress.");
            return;
        }
        Path target = currentFile;
        if (askForFile || target == null) {
            target = chooseFile(true);
            if (target == null) {
                setStatus("Save cancelled.", false);
                return;
            }
        }
        saveTo(target);
    }

    /** @return true if the game was saved. */
    private boolean saveTo(Path target) {
        try {
            store.save(game, target);
            currentFile = target;
            dirty = false;
            refreshViews();
            setStatus("Game saved to " + target, false);
            return true;
        } catch (IOException ex) {
            showError("Save failed", "The game could not be saved to\n" + target + "\n\n" + ex.getMessage()
                    + "\n\nThe previous save file (if any) was not changed.");
            return false;
        }
    }

    private void open() {
        if (!confirmUnsavedChanges("open another game")) return;
        Path p = chooseFile(false);
        if (p == null) {
            setStatus("Open cancelled.", false);
            return;
        }
        loadFrom(p);
    }

    /** @return true if a game was loaded. On failure the current game stays unchanged. */
    private boolean loadFrom(Path p) {
        try {
            WhistGame loaded = store.load(p); // a NEW object; nothing replaced yet
            replaceGame(loaded, p, false);
            setStatus("Game loaded from " + p + " (hand " + loaded.getHandNumber() + ").", false);
            if (!loaded.isHandInProgress() && !loaded.isGameOver()) {
                loaded.dealNewHand(); // the saved hand was already finished
                dirty = true;
                refreshViews();
            }
            if (loaded.isGameOver()) {
                setStatus("Loaded a finished game. " + loaded.getGameWinner().getLabel() + " won.", false);
            } else {
                continueComputerTurns();
            }
            return true;
        } catch (NoSuchFileException ex) {
            showError("Open failed", "File not found:\n" + p);
        } catch (SaveFormatException ex) {
            showError("Open failed", "This file is not a valid whist save file.\n\n" + ex.getMessage()
                    + "\n\nYour current game was not changed.");
        } catch (IOException ex) {
            showError("Open failed", "The file could not be read:\n" + ex.getMessage());
        }
        return false;
    }

    private Path chooseFile(boolean forSave) {
        JFileChooser chooser = new JFileChooser(
                currentFile != null ? currentFile.getParent().toFile() : DEFAULT_SAVE.getParent().toFile());
        chooser.setFileFilter(new FileNameExtensionFilter("Whist save files (*.txt)", "txt"));
        if (forSave) chooser.setSelectedFile(DEFAULT_SAVE.getFileName().toFile());
        int r = forSave ? chooser.showSaveDialog(this) : chooser.showOpenDialog(this);
        if (r != JFileChooser.APPROVE_OPTION) return null;
        Path p = chooser.getSelectedFile().toPath();
        if (forSave && !p.getFileName().toString().contains(".")) {
            p = p.resolveSibling(p.getFileName() + ".txt");
        }
        if (forSave && Files.exists(p) && !p.equals(currentFile)) {
            int ok = JOptionPane.showConfirmDialog(this, p + "\nalready exists. Replace it?", "Confirm overwrite",
                    JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (ok != JOptionPane.YES_OPTION) return null;
        }
        return p;
    }

    /** Save / Discard / Cancel. Returns true if it is OK to continue. */
    private boolean confirmUnsavedChanges(String whatNext) {
        if (!dirty || game == null) return true;
        Object[] options = { "Save", "Discard", "Cancel" };
        int choice = JOptionPane.showOptionDialog(this,
                "The current game has unsaved changes.\nSave before you " + whatNext + "?",
                "Unsaved changes", JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE,
                null, options, options[0]);
        if (choice == 0) {
            Path target = currentFile != null ? currentFile : chooseFile(true);
            return target != null && saveTo(target);
        }
        return choice == 1;
    }

    private void exitApplication() {
        if (confirmUnsavedChanges("exit")) {
            dispose();
            System.exit(0);
        }
    }

    private void showSelectedTrick() {
        int viewRow = trickTable.getSelectedRow();
        if (viewRow < 0) {
            showError("No trick selected", "Select a trick in the table first.");
            return;
        }
        int modelRow = trickTable.convertRowIndexToModel(viewRow); // correct object even when sorted
        Trick t = trickModel.getTrickAt(modelRow);
        StringBuilder sb = new StringBuilder();
        sb.append("Trick ").append(modelRow + 1).append(" (trump ").append(describeTrump()).append(")\n\n");
        for (Map.Entry<Seat, Card> e : t.getPlays().entrySet()) {
            sb.append(game.getPlayer(e.getKey()).getName()).append(" (").append(e.getKey().displayName())
                    .append("): ").append(e.getValue()).append(e.getKey() == t.getLeader() ? "  - led" : "")
                    .append('\n');
        }
        sb.append("\nWinner: ").append(game.getPlayer(t.getWinner()).getName());
        JOptionPane.showMessageDialog(this, sb.toString(), "Trick details", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showRules() {
        JTextArea text = new JTextArea(RULES_TEXT, 18, 52);
        text.setEditable(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        JOptionPane.showMessageDialog(this, new JScrollPane(text), "Rules and help", JOptionPane.PLAIN_MESSAGE);
    }

    // ------------------------------------------------------------------ refresh

    private void refreshViews() {
        boolean has = game != null && game.getHandNumber() > 0;
        boolean humanTurn = has && game.isHandInProgress() && game.getTurn() == WhistGame.HUMAN_SEAT
                && !computerThinking;
        tablePanel.setInputEnabled(humanTurn);
        tablePanel.repaint();
        trickModel.refresh();
        scoreModel.refresh();
        modeValue.setText("4 players (you + 3 computer)");
        if (!has) {
            setTitle("Whist");
            return;
        }
        scoringValue.setText(game.getScoringRule().getDisplayName());
        levelValue.setText(game.getComputerStrategy().getDisplayName());
        handValue.setText(String.valueOf(game.getHandNumber()));
        dealerValue.setText(game.getPlayer(game.getDealer()).getName());
        trumpValue.setText(describeTrump() + "  (" + game.getTrumpCard() + " turned)");
        Trick cur = game.getCurrentTrick();
        leaderValue.setText(cur == null ? "-" : game.getPlayer(cur.getLeader()).getName());
        turnValue.setText(game.getCurrentPlayer() == null ? "-" : game.getCurrentPlayer().getName());
        tricksValue.setText("N-S " + game.tricksWonBy(Partnership.NORTH_SOUTH) + "   E-W "
                + game.tricksWonBy(Partnership.EAST_WEST));
        scoreValue.setText("N-S " + game.getScore(Partnership.NORTH_SOUTH) + "   E-W "
                + game.getScore(Partnership.EAST_WEST) + "   (target " + game.getScoringRule().getTargetScore() + ")");
        String file = currentFile == null ? "unsaved game" : currentFile.getFileName().toString();
        setTitle("Whist - " + file + (dirty ? " *" : ""));
    }

    private String describeTrump() {
        return game.getTrumpSuit().getSymbol() + " " + game.getTrumpSuit().displayName();
    }

    private void setStatus(String msg, boolean error) {
        statusLabel.setForeground(error ? new Color(170, 20, 20) : new Color(20, 90, 50));
        statusLabel.setText(msg);
    }

    private void setStatusKeep(String msg) {
        if (statusLabel.getForeground().equals(new Color(170, 20, 20))) return; // keep the error visible
        setStatus(msg, false);
    }

    private void showError(String title, String message) {
        setStatus(title + ".", true);
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }

    /** Private inner event handler for all menu items and buttons. */
    private final class ActionHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            switch (e.getActionCommand()) {
                case CMD_NEW: newGame(); break;
                case CMD_OPEN: open(); break;
                case CMD_SAVE: save(false); break;
                case CMD_SAVE_AS: save(true); break;
                case CMD_EXIT: exitApplication(); break;
                case CMD_RULES: showRules(); break;
                case CMD_TRICK_DETAILS: showSelectedTrick(); break;
                default: throw new IllegalArgumentException("Unknown command " + e.getActionCommand());
            }
        }
    }

    private static final String RULES_TEXT =
            "WHIST - classic four-player version\n\n"
            + "Teams: you (South) and North play against East and West.\n\n"
            + "Deal: 13 cards each. The last card dealt goes to the dealer and is turned up; its suit is trump "
            + "for the whole hand. The player to the dealer's left leads the first trick.\n\n"
            + "Play: you must follow the led suit if you can. If you cannot, you may play any card, "
            + "including a trump. The highest trump wins the trick; if no trump was played, the highest card "
            + "of the led suit wins. The winner leads the next trick.\n\n"
            + "Scoring: after 13 tricks, the team that won more than six tricks scores one point for each "
            + "trick above six. Short whist ends at 5 points, long whist at 10.\n\n"
            + "Using the program:\n"
            + "- Click a highlighted card in your hand to play it. Dimmed cards are not legal now.\n"
            + "- 'Tricks this hand' lists finished tricks; sort by any column and use 'Show selected trick'.\n"
            + "- 'Score sheet' shows each finished hand and the running totals.\n"
            + "- Game > Save writes a UTF-8 text file. The default location is " + DEFAULT_SAVE + ".\n";
}
