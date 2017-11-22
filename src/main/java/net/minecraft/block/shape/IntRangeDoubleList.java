package net.minecraft.block.shape;

import it.unimi.dsi.fastutil.doubles.AbstractDoubleList;

public class IntRangeDoubleList extends AbstractDoubleList {
    private final int max;
    private final int offset;

    IntRangeDoubleList(int i, int j) {
        this.max = i;
        this.offset = j;
    }

    @Override
    public double getDouble(int i) {
        return this.offset + i;
    }

    @Override
    public int size() {
        return this.max + 1;
    }
}

