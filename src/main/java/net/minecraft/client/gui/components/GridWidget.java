package net.minecraft.client.gui.components;

import com.mojang.math.Divisor;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public class GridWidget extends AbstractContainerWidget {
    private final List<AbstractWidget> children = new ArrayList<>();
    private final List<GridWidget.CellInhabitant> cellInhabitants = new ArrayList<>();
    private final LayoutSettings defaultCellSettings = LayoutSettings.defaults();

    public GridWidget() {
        this(0, 0);
    }

    public GridWidget(int x, int y) {
        this(x, y, Component.empty());
    }

    public GridWidget(int x, int y, Component message) {
        super(x, y, 0, 0, message);
    }

    public void pack() {
        int i = 0;
        int j = 0;

        for (GridWidget.CellInhabitant cellInhabitant : this.cellInhabitants) {
            i = Math.max(cellInhabitant.getLastOccupiedRow(), i);
            j = Math.max(cellInhabitant.getLastOccupiedColumn(), j);
        }

        int[] is = new int[j + 1];
        int[] js = new int[i + 1];

        for (GridWidget.CellInhabitant cellInhabitant2 : this.cellInhabitants) {
            Divisor divisor = new Divisor(cellInhabitant2.getHeight(), cellInhabitant2.occupiedRows);

            for (int k = cellInhabitant2.row; k <= cellInhabitant2.getLastOccupiedRow(); k++) {
                js[k] = Math.max(js[k], divisor.nextInt());
            }

            Divisor divisor2 = new Divisor(cellInhabitant2.getWidth(), cellInhabitant2.occupiedColumns);

            for (int l = cellInhabitant2.column; l <= cellInhabitant2.getLastOccupiedColumn(); l++) {
                is[l] = Math.max(is[l], divisor2.nextInt());
            }
        }

        int[] ks = new int[j + 1];
        int[] ls = new int[i + 1];
        ks[0] = 0;

        for (int m = 1; m <= j; m++) {
            ks[m] = ks[m - 1] + is[m - 1];
        }

        ls[0] = 0;

        for (int n = 1; n <= i; n++) {
            ls[n] = ls[n - 1] + js[n - 1];
        }

        for (GridWidget.CellInhabitant cellInhabitant3 : this.cellInhabitants) {
            int o = 0;

            for (int p = cellInhabitant3.column; p <= cellInhabitant3.getLastOccupiedColumn(); p++) {
                o += is[p];
            }

            cellInhabitant3.setX(this.getX() + ks[cellInhabitant3.column], o);
            int q = 0;

            for (int r = cellInhabitant3.row; r <= cellInhabitant3.getLastOccupiedRow(); r++) {
                q += js[r];
            }

            cellInhabitant3.setY(this.getY() + ls[cellInhabitant3.row], q);
        }

        this.width = ks[j] + is[j];
        this.height = ls[i] + js[i];
    }

    public <T extends AbstractWidget> T addChild(T child, int row, int column) {
        return this.addChild(child, row, column, this.newCellSettings());
    }

    public <T extends AbstractWidget> T addChild(T child, int row, int column, LayoutSettings layoutSettings) {
        return this.addChild(child, row, column, 1, 1, layoutSettings);
    }

    public <T extends AbstractWidget> T addChild(T child, int row, int column, int occupiedRows, int occupiedColumns) {
        return this.addChild(child, row, column, occupiedRows, occupiedColumns, this.newCellSettings());
    }

    public <T extends AbstractWidget> T addChild(T child, int row, int column, int occupiedRows, int occupiedColumns, LayoutSettings layoutSettings) {
        if (occupiedRows < 1) {
            throw new IllegalArgumentException("Occupied rows must be at least 1");
        }

        if (occupiedColumns < 1) {
            throw new IllegalArgumentException("Occupied columns must be at least 1");
        }

        this.cellInhabitants.add(new GridWidget.CellInhabitant(child, row, column, occupiedRows, occupiedColumns, layoutSettings));
        this.children.add(child);
        return child;
    }

    @Override
    protected List<? extends AbstractWidget> getContainedChildren() {
        return this.children;
    }

    public LayoutSettings newCellSettings() {
        return this.defaultCellSettings.copy();
    }

    public LayoutSettings defaultCellSetting() {
        return this.defaultCellSettings;
    }

    public GridWidget.RowHelper createRowHelper(int columns) {
        return new GridWidget.RowHelper(columns);
    }

    @Environment(EnvType.CLIENT)
    static class CellInhabitant extends AbstractContainerWidget.AbstractChildWrapper {
        final int row;
        final int column;
        final int occupiedRows;
        final int occupiedColumns;

        CellInhabitant(AbstractWidget child, int row, int column, int occupiedRows, int occupiedColumns, LayoutSettings layoutSettings) {
            super(child, layoutSettings.getExposed());
            this.row = row;
            this.column = column;
            this.occupiedRows = occupiedRows;
            this.occupiedColumns = occupiedColumns;
        }

        public int getLastOccupiedRow() {
            return this.row + this.occupiedRows - 1;
        }

        public int getLastOccupiedColumn() {
            return this.column + this.occupiedColumns - 1;
        }
    }

    @Environment(EnvType.CLIENT)
    public final class RowHelper {
        private final int columns;
        private int index;

        RowHelper(int columns) {
            this.columns = columns;
        }

        public <T extends AbstractWidget> T addChild(T child) {
            return this.addChild(child, 1);
        }

        public <T extends AbstractWidget> T addChild(T child, int occupiedColumns) {
            return this.addChild(child, occupiedColumns, this.defaultCellSetting());
        }

        public <T extends AbstractWidget> T addChild(T child, LayoutSettings layoutSettings) {
            return this.addChild(child, 1, layoutSettings);
        }

        public <T extends AbstractWidget> T addChild(T child, int occupiedColumns, LayoutSettings layoutSettings) {
            int i = this.index / this.columns;
            int j = this.index % this.columns;
            if (j + occupiedColumns > this.columns) {
                i++;
                j = 0;
                this.index = Mth.roundToward(this.index, this.columns);
            }

            this.index += occupiedColumns;
            return GridWidget.this.addChild(child, i, j, 1, occupiedColumns, layoutSettings);
        }

        public LayoutSettings newCellSettings() {
            return GridWidget.this.newCellSettings();
        }

        public LayoutSettings defaultCellSetting() {
            return GridWidget.this.defaultCellSetting();
        }
    }
}

