package net.minecraft.client.gui.layouts;

import com.mojang.math.Divisor;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.util.Mth;

@Environment(EnvType.CLIENT)
public class GridLayout extends AbstractLayout {
    private final List<LayoutElement> children;
    private final List<CellInhabitant> cellInhabitants;
    private final LayoutSettings defaultCellSettings;
    private int rowSpacing;
    private int columnSpacing;

    public GridLayout() {
        this(0, 0);
    }

    public GridLayout(int i, int j) {
        super(i, j, 0, 0);
        this.children = new ArrayList();
        this.cellInhabitants = new ArrayList();
        this.defaultCellSettings = LayoutSettings.defaults();
        this.rowSpacing = 0;
        this.columnSpacing = 0;
    }

    public void arrangeElements() {
        super.arrangeElements();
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

        int p;
        int q;
        int t;
        while(var5.hasNext()) {
            CellInhabitant cellInhabitant2 = (CellInhabitant)var5.next();
            p = cellInhabitant2.getHeight() - (cellInhabitant2.occupiedRows - 1) * this.rowSpacing;
            Divisor divisor = new Divisor(p, cellInhabitant2.occupiedRows);

            for(q = cellInhabitant2.row; q <= cellInhabitant2.getLastOccupiedRow(); ++q) {
                js[q] = Math.max(js[q], divisor.nextInt());
            }

            q = cellInhabitant2.getWidth() - (cellInhabitant2.occupiedColumns - 1) * this.columnSpacing;
            Divisor divisor2 = new Divisor(q, cellInhabitant2.occupiedColumns);

            for(t = cellInhabitant2.column; t <= cellInhabitant2.getLastOccupiedColumn(); ++t) {
                is[t] = Math.max(is[t], divisor2.nextInt());
            }
        }

        int[] ks = new int[j + 1];
        int[] ls = new int[i + 1];
        ks[0] = 0;

        for(p = 1; p <= j; ++p) {
            ks[p] = ks[p - 1] + is[p - 1] + this.columnSpacing;
        }

        ls[0] = 0;

        for(p = 1; p <= i; ++p) {
            ls[p] = ls[p - 1] + js[p - 1] + this.rowSpacing;
        }

        Iterator var17 = this.cellInhabitants.iterator();

        while(var17.hasNext()) {
            CellInhabitant cellInhabitant3 = (CellInhabitant)var17.next();
            q = 0;

            int s;
            for(s = cellInhabitant3.column; s <= cellInhabitant3.getLastOccupiedColumn(); ++s) {
                q += is[s];
            }

            q += this.columnSpacing * (cellInhabitant3.occupiedColumns - 1);
            cellInhabitant3.setX(this.getX() + ks[cellInhabitant3.column], q);
            s = 0;

            for(t = cellInhabitant3.row; t <= cellInhabitant3.getLastOccupiedRow(); ++t) {
                s += js[t];
            }

            s += this.rowSpacing * (cellInhabitant3.occupiedRows - 1);
            cellInhabitant3.setY(this.getY() + ls[cellInhabitant3.row], s);
        }

        this.width = ks[j] + is[j];
        this.height = ls[i] + js[i];
    }

    public <T extends LayoutElement> T addChild(T layoutElement, int i, int j) {
        return this.addChild(layoutElement, i, j, this.newCellSettings());
    }

    public <T extends LayoutElement> T addChild(T layoutElement, int i, int j, LayoutSettings layoutSettings) {
        return this.addChild(layoutElement, i, j, 1, 1, (LayoutSettings)layoutSettings);
    }

    public <T extends LayoutElement> T addChild(T layoutElement, int i, int j, Consumer<LayoutSettings> consumer) {
        return this.addChild(layoutElement, i, j, 1, 1, (LayoutSettings)((LayoutSettings)Util.make(this.newCellSettings(), consumer)));
    }

    public <T extends LayoutElement> T addChild(T layoutElement, int i, int j, int k, int l) {
        return this.addChild(layoutElement, i, j, k, l, this.newCellSettings());
    }

    public <T extends LayoutElement> T addChild(T layoutElement, int i, int j, int k, int l, LayoutSettings layoutSettings) {
        if (k < 1) {
            throw new IllegalArgumentException("Occupied rows must be at least 1");
        } else if (l < 1) {
            throw new IllegalArgumentException("Occupied columns must be at least 1");
        } else {
            this.cellInhabitants.add(new CellInhabitant(layoutElement, i, j, k, l, layoutSettings));
            this.children.add(layoutElement);
            return layoutElement;
        }
    }

    public <T extends LayoutElement> T addChild(T layoutElement, int i, int j, int k, int l, Consumer<LayoutSettings> consumer) {
        return this.addChild(layoutElement, i, j, k, l, (LayoutSettings)Util.make(this.newCellSettings(), consumer));
    }

    public GridLayout columnSpacing(int i) {
        this.columnSpacing = i;
        return this;
    }

    public GridLayout rowSpacing(int i) {
        this.rowSpacing = i;
        return this;
    }

    public GridLayout spacing(int i) {
        return this.columnSpacing(i).rowSpacing(i);
    }

    public void visitChildren(Consumer<LayoutElement> consumer) {
        this.children.forEach(consumer);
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
    static class CellInhabitant extends AbstractLayout.AbstractChildWrapper {
        final int row;
        final int column;
        final int occupiedRows;
        final int occupiedColumns;

        CellInhabitant(LayoutElement layoutElement, int i, int j, int k, int l, LayoutSettings layoutSettings) {
            super(layoutElement, layoutSettings.getExposed());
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

        public <T extends LayoutElement> T addChild(T layoutElement) {
            return this.addChild(layoutElement, 1);
        }

        public <T extends LayoutElement> T addChild(T layoutElement, int i) {
            return this.addChild(layoutElement, i, this.defaultCellSetting());
        }

        public <T extends LayoutElement> T addChild(T layoutElement, LayoutSettings layoutSettings) {
            return this.addChild(layoutElement, 1, layoutSettings);
        }

        public <T extends LayoutElement> T addChild(T layoutElement, int i, LayoutSettings layoutSettings) {
            int j = this.index / this.columns;
            int k = this.index % this.columns;
            if (k + i > this.columns) {
                ++j;
                k = 0;
                this.index = Mth.roundToward(this.index, this.columns);
            }

            this.index += i;
            return GridLayout.this.addChild(layoutElement, j, k, 1, i, (LayoutSettings)layoutSettings);
        }

        public GridLayout getGrid() {
            return GridLayout.this;
        }

        public LayoutSettings newCellSettings() {
            return GridLayout.this.newCellSettings();
        }

        public LayoutSettings defaultCellSetting() {
            return GridLayout.this.defaultCellSetting();
        }
    }
}

