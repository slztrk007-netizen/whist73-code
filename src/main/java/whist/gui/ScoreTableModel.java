package whist.gui;

import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;
import whist.logic.HandResult;
import whist.logic.WhistGame;

/** Rows = finished hands with running totals. */
final class ScoreTableModel extends AbstractTableModel {
    private static final String[] COLUMNS = { "Hand", "Trump", "N-S tricks", "E-W tricks", "Scored by", "Points",
            "N-S total", "E-W total" };
    private final List<HandResult> rows = new ArrayList<>();
    private WhistGame game;

    void setGame(WhistGame game) {
        this.game = game;
        refresh();
    }

    void refresh() {
        rows.clear();
        if (game != null) rows.addAll(game.getHandHistory());
        fireTableDataChanged();
    }

    @Override public int getRowCount() { return rows.size(); }
    @Override public int getColumnCount() { return COLUMNS.length; }
    @Override public String getColumnName(int c) { return COLUMNS[c]; }

    @Override
    public Class<?> getColumnClass(int c) {
        return (c == 1 || c == 4) ? String.class : Integer.class;
    }

    @Override
    public Object getValueAt(int row, int col) {
        HandResult r = rows.get(row);
        switch (col) {
            case 0: return r.getHandNumber();
            case 1: return r.getTrump().getSymbol() + " " + r.getTrump().displayName();
            case 2: return r.getTricksNorthSouth();
            case 3: return r.getTricksEastWest();
            case 4: return r.getScoringPartnership().getLabel();
            case 5: return r.getPoints();
            case 6: return r.getScoreNorthSouthAfter();
            default: return r.getScoreEastWestAfter();
        }
    }
}
