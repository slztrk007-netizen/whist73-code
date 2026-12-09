package whist.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import java.util.Random;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTextField;
import whist.player.PlayStrategy;
import whist.player.Player;
import whist.rules.RuleCatalog;
import whist.rules.ScoringRule;

/** Collects the settings for a new game and validates them before closing. */
final class NewGameDialog extends JDialog {

    /** Validated settings, or null if the user cancelled. */
    static final class Settings {
        final String name;
        final ScoringRule scoring;
        final PlayStrategy strategy;
        final Random random;

        Settings(String name, ScoringRule scoring, PlayStrategy strategy, Random random) {
            this.name = name;
            this.scoring = scoring;
            this.strategy = strategy;
            this.random = random;
        }
    }

    private final JTextField nameField = new JTextField(18);
    private final JComboBox<ScoringRule> scoringBox;
    private final JComboBox<PlayStrategy> strategyBox;
    private final JLabel errorLabel = new JLabel(" ");
    private final Random random = new Random();
    private Settings result;

    NewGameDialog(Frame owner, String defaultName) {
        super(owner, "New game", true);
        List<ScoringRule> rules = RuleCatalog.scoringRules();
        List<PlayStrategy> strategies = RuleCatalog.strategies(random);
        scoringBox = new JComboBox<>(rules.toArray(new ScoringRule[0]));
        strategyBox = new JComboBox<>(strategies.toArray(new PlayStrategy[0]));
        scoringBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                return super.getListCellRendererComponent(l, ((ScoringRule) v).getDisplayName(), i, s, f);
            }
        });
        strategyBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                return super.getListCellRendererComponent(l, ((PlayStrategy) v).getDisplayName(), i, s, f);
            }
        });
        nameField.setText(defaultName);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 4, 12));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;
        addRow(form, c, 0, "Your name (South):", nameField);
        addRow(form, c, 1, "Scoring:", scoringBox);
        addRow(form, c, 2, "Computer level:", strategyBox);
        c.gridx = 0; c.gridy = 3; c.gridwidth = 2;
        errorLabel.setForeground(new Color(170, 20, 20));
        form.add(errorLabel, c);

        JButton ok = new JButton("Start game");
        JButton cancel = new JButton("Cancel");
        ok.addActionListener(e -> onOk());
        cancel.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(cancel);
        buttons.add(ok);
        getRootPane().setDefaultButton(ok);

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(owner);
    }

    private static void addRow(JPanel p, GridBagConstraints c, int row, String label, java.awt.Component field) {
        c.gridx = 0; c.gridy = row; c.gridwidth = 1; c.fill = GridBagConstraints.NONE; c.weightx = 0;
        p.add(new JLabel(label), c);
        c.gridx = 1; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1;
        p.add(field, c);
    }

    private void onOk() {
        try {
            String name = Player.validateName(nameField.getText());
            result = new Settings(name, (ScoringRule) scoringBox.getSelectedItem(),
                    (PlayStrategy) strategyBox.getSelectedItem(), random);
            dispose();
        } catch (IllegalArgumentException ex) {
            errorLabel.setText(ex.getMessage());
            nameField.requestFocusInWindow();
            pack();
        }
    }

    /** Shows the dialog and returns the settings, or null if cancelled. */
    Settings showDialog() {
        setVisible(true);
        return result;
    }
}
