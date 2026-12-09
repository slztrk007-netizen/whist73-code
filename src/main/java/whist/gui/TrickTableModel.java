package whist.gui;

import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;
import whist.logic.WhistGame;
import whist.model.Card;
import whist.model.Seat;
import whist.model.Trick;

/** Rows = completed tricks of the current hand. */
final class TrickTableModel extends AbstractTableModel {
    private static final String[] COLUMNS = { "Trick", "Leader", "North", "East", "South", "West", "Winner" };
    private final List<Trick> rows = new ArrayList<>();
    private WhistGame game;

    void setGame(WhistGame game) {
        this.game = game;
        refresh();
    }

    void refresh() {
        rows.clear();
        if (game != null) rows.addAll(game.getCompletedTricks());
        fireTableDataChanged();
    }

    Trick getTrickAt(int modelRow) { return rows.get(modelRow); }

    @Override public int getRowCount() { return rows.size(); }
    @Override public int getColumnCount() { return COLUMNS.length; }
    @Override public String getColumnName(int c) { return COLUMNS[c]; }
    @Override public Class<?> getColumnClass(int c) { return c == 0 ? Integer.class : String.class; }

    @Override
    public Object getValueAt(int row, int col) {
        Trick t = rows.get(row);
        switch (col) {
            case 0: return row + 1;
            case 1: return t.getLeader().displayName();
            case 2: case 3: case 4: case 5:
                Card c = t.cardOf(Seat.values()[col - 2]);
                return c == null ? "" : c.toString();
            default: return game.getPlayer(t.getWinner()).getName();
        }
    }
}
