package net.minecraft.block.shape;

import it.unimi.dsi.fastutil.doubles.AbstractDoubleList;
import it.unimi.dsi.fastutil.doubles.DoubleList;

public class DisjointIndexMerger extends AbstractDoubleList implements IndexMerger {
    private final DoubleList first;
    private final DoubleList second;
    private final boolean inverted;

    public DisjointIndexMerger(DoubleList doubleList, DoubleList doubleList2, boolean bl) {
        this.first = doubleList;
        this.second = doubleList2;
        this.inverted = bl;
    }

    @Override
    public int size() {
        return this.first.size() + this.second.size();
    }

    @Override
    public boolean forMergedIndexes(IndexMerger.IndexConsumer indexConsumer) {
        return this.inverted ? this.iterateSections((i, j, k) -> indexConsumer.merge(j, i, k)) : this.iterateSections(indexConsumer);
    }

    private boolean iterateSections(IndexMerger.IndexConsumer indexConsumer) {
        int i = this.first.size() - 1;

        for (int j = 0; j < i; j++) {
            if (!indexConsumer.merge(j, -1, j)) {
                return false;
            }
        }

        if (!indexConsumer.merge(i, -1, i)) {
            return false;
        }

        for (int k = 0; k < this.second.size(); k++) {
            if (!indexConsumer.merge(i, k, i + 1 + k)) {
                return false;
            }
        }

        return true;
    }

    @Override
    public double getDouble(int i) {
        return i < this.first.size() ? this.first.getDouble(i) : this.second.getDouble(i - this.first.size());
    }

    @Override
    public DoubleList getList() {
        return this;
    }
}

