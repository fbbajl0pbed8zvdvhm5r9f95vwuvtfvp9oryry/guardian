package net.minecraft.client.gui.components;

import com.mojang.math.Divisor;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public class GridWidget extends AbstractContainerWidget {
    private final List<AbstractWidget> children;
    private final List<CellInhabitant> cellInhabitants;
    private final LayoutSettings defaultCellSettings;

    public GridWidget() {
        this(0, 0);
    }

    public GridWidget(int i, int j) {
        this(i, j, Component.empty());
    }

    public GridWidget(int i, int j, Component component) {
        super(i, j, 0, 0, component);
        this.children = new ArrayList();
        this.cellInhabitants = new ArrayList();
        this.defaultCellSettings = LayoutSettings.defaults();
    }

    public void pack() {
        int i = 0;
        int j = 0;

        CellInhabitant cellInhabitant;
        for(Iterator var3 = this.cellInhabitants.iterator(); var3.hasNext(); j = Math.max(cellInhabitant.getLastOccupiedColumn(), j)) {
            cellInhabitant = (CellInhabitant)var3.next();
            i = Math.max(cellInhabitant.getLastOccupiedRow(), i);
        }

        int[] is = new int[j + 1];
        int[] js = new int[i + 1];
        Iterator var5 = this.cellInhabitants.iterator();

        int o;
        while(var5.hasNext()) {
            CellInhabitant cellInhabitant2 = (CellInhabitant)var5.next();
            Divisor divisor = new Divisor(cellInhabitant2.getHeight(), cellInhabitant2.occupiedRows);

            for(int k = cellInhabitant2.row; k <= cellInhabitant2.getLastOccupiedRow(); ++k) {
                js[k] = Math.max(js[k], divisor.nextInt());
            }

            Divisor divisor2 = new Divisor(cellInhabitant2.getWidth(), cellInhabitant2.occupiedColumns);

            for(o = cellInhabitant2.column; o <= cellInhabitant2.getLastOccupiedColumn(); ++o) {
                is[o] = Math.max(is[o], divisor2.nextInt());
            }
        }

        int[] ks = new int[j + 1];
        int[] ls = new int[i + 1];
        ks[0] = 0;

        int n;
        for(n = 1; n <= j; ++n) {
            ks[n] = ks[n - 1] + is[n - 1];
        }

        ls[0] = 0;

        for(n = 1; n <= i; ++n) {
            ls[n] = ls[n - 1] + js[n - 1];
        }

        Iterator var18 = this.cellInhabitants.iterator();

        while(var18.hasNext()) {
            CellInhabitant cellInhabitant3 = (CellInhabitant)var18.next();
            o = 0;

            int q;
            for(q = cellInhabitant3.column; q <= cellInhabitant3.getLastOccupiedColumn(); ++q) {
                o += is[q];
            }

            cellInhabitant3.setX(this.getX() + ks[cellInhabitant3.column], o);
            q = 0;

            for(int r = cellInhabitant3.row; r <= cellInhabitant3.getLastOccupiedRow(); ++r) {
                q += js[r];
            }

            cellInhabitant3.setY(this.getY() + ls[cellInhabitant3.row], q);
        }

        this.width = ks[j] + is[j];
        this.height = ls[i] + js[i];
    }

    public <T extends AbstractWidget> T addChild(T abstractWidget, int i, int j) {
        return this.addChild(abstractWidget, i, j, this.newCellSettings());
    }

    public <T extends AbstractWidget> T addChild(T abstractWidget, int i, int j, LayoutSettings layoutSettings) {
        return this.addChild(abstractWidget, i, j, 1, 1, layoutSettings);
    }

    public <T extends AbstractWidget> T addChild(T abstractWidget, int i, int j, int k, int l) {
        return this.addChild(abstractWidget, i, j, k, l, this.newCellSettings());
    }

    public <T extends AbstractWidget> T addChild(T abstractWidget, int i, int j, int k, int l, LayoutSettings layoutSettings) {
        if (k < 1) {
            throw new IllegalArgumentException("Occupied rows must be at least 1");
        } else if (l < 1) {
            throw new IllegalArgumentException("Occupied columns must be at least 1");
        } else {
            this.cellInhabitants.add(new CellInhabitant(abstractWidget, i, j, k, l, layoutSettings));
            this.children.add(abstractWidget);
            return abstractWidget;
        }
    }

    protected List<? extends AbstractWidget> getContainedChildren() {
        return this.children;
    }

    public LayoutSettings newCellSettings() {
        return this.defaultCellSettings.copy();
    }

    public LayoutSettings defaultCellSetting() {
        return this.defaultCellSettings;
    }

    public RowHelper createRowHelper(int i) {
        return new RowHelper(i);
    }

    @Environment(EnvType.CLIENT)
    private static class CellInhabitant extends AbstractContainerWidget.AbstractChildWrapper {
        final int row;
        final int column;
        final int occupiedRows;
        final int occupiedColumns;

        CellInhabitant(AbstractWidget abstractWidget, int i, int j, int k, int l, LayoutSettings layoutSettings) {
            super(abstractWidget, layoutSettings.getExposed());
            this.row = i;
            this.column = j;
            this.occupiedRows = k;
            this.occupiedColumns = l;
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

        RowHelper(int i) {
            this.columns = i;
        }

        public <T extends AbstractWidget> T addChild(T abstractWidget) {
            return this.addChild(abstractWidget, 1);
        }

        public <T extends AbstractWidget> T addChild(T abstractWidget, int i) {
            return this.addChild(abstractWidget, i, this.defaultCellSetting());
        }

        public <T extends AbstractWidget> T addChild(T abstractWidget, LayoutSettings layoutSettings) {
            return this.addChild(abstractWidget, 1, layoutSettings);
        }

        public <T extends AbstractWidget> T addChild(T abstractWidget, int i, LayoutSettings layoutSettings) {
            int j = this.index / this.columns;
            int k = this.index % this.columns;
            if (k + i > this.columns) {
                ++j;
                k = 0;
                this.index = Mth.roundToward(this.index, this.columns);
            }

            this.index += i;
            return GridWidget.this.addChild(abstractWidget, j, k, 1, i, layoutSettings);
        }

        public LayoutSettings newCellSettings() {
            return GridWidget.this.newCellSettings();
        }

        public LayoutSettings defaultCellSetting() {
            return GridWidget.this.defaultCellSetting();
        }
    }
}

