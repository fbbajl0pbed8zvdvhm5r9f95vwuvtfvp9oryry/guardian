package net.minecraft.world.phys.shapes;

import it.unimi.dsi.fastutil.doubles.AbstractDoubleList;
import it.unimi.dsi.fastutil.doubles.DoubleList;

public class NonOverlappingMerger extends AbstractDoubleList implements IndexMerger {
    private final DoubleList lower;
    private final DoubleList upper;
    private final boolean swap;

    protected NonOverlappingMerger(DoubleList doubleList, DoubleList doubleList2, boolean bl) {
        this.lower = doubleList;
        this.upper = doubleList2;
        this.swap = bl;
    }

    public int size() {
        return this.lower.size() + this.upper.size();
    }

    public boolean forMergedIndexes(IndexMerger.IndexConsumer indexConsumer) {
        return this.swap ? this.forNonSwappedIndexes((i, j, k) -> {
            return indexConsumer.merge(j, i, k);
        }) : this.forNonSwappedIndexes(indexConsumer);
    }

    private boolean forNonSwappedIndexes(IndexMerger.IndexConsumer indexConsumer) {
        int i = this.lower.size();

        int k;
        for(k = 0; k < i; ++k) {
            if (!indexConsumer.merge(k, -1, k)) {
                return false;
            }
        }

        k = this.upper.size() - 1;

        for(int l = 0; l < k; ++l) {
            if (!indexConsumer.merge(i - 1, l, i + l)) {
                return false;
            }
        }

        return true;
    }

    public double getDouble(int i) {
        return i < this.lower.size() ? this.lower.getDouble(i) : this.upper.getDouble(i - this.lower.size());
    }

    public DoubleList getList() {
        return this;
    }
}

