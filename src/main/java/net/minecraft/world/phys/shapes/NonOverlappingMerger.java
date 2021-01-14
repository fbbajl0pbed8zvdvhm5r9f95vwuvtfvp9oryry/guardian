package net.minecraft.world.phys.shapes;

import it.unimi.dsi.fastutil.doubles.AbstractDoubleList;
import it.unimi.dsi.fastutil.doubles.DoubleList;

public class NonOverlappingMerger extends AbstractDoubleList implements IndexMerger {
    private final DoubleList lower;
    private final DoubleList upper;
    private final boolean swap;

    public NonOverlappingMerger(DoubleList lower, DoubleList upper, boolean swap) {
        this.lower = lower;
        this.upper = upper;
        this.swap = swap;
    }

    @Override
    public int size() {
        return this.lower.size() + this.upper.size();
    }

    @Override
    public boolean forMergedIndexes(IndexMerger.IndexConsumer consumer) {
        return this.swap ? this.forNonSwappedIndexes((x, y, z) -> consumer.merge(y, x, z)) : this.forNonSwappedIndexes(consumer);
    }

    private boolean forNonSwappedIndexes(IndexMerger.IndexConsumer consumer) {
        int i = this.lower.size() - 1;

        for (int j = 0; j < i; j++) {
            if (!consumer.merge(j, -1, j)) {
                return false;
            }
        }

        if (!consumer.merge(i, -1, i)) {
            return false;
        }

        for (int k = 0; k < this.upper.size(); k++) {
            if (!consumer.merge(i, k, i + 1 + k)) {
                return false;
            }
        }

        return true;
    }

    @Override
    public double getDouble(int index) {
        return index < this.lower.size() ? this.lower.getDouble(index) : this.upper.getDouble(index - this.lower.size());
    }

    @Override
    public DoubleList getList() {
        return this;
    }
}

