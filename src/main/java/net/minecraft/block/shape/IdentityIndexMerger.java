package net.minecraft.block.shape;

import it.unimi.dsi.fastutil.doubles.AbstractDoubleList;
import it.unimi.dsi.fastutil.doubles.DoubleList;

public class IdentityIndexMerger extends AbstractDoubleList implements IndexMerger {
    private final DoubleList merged;

    public IdentityIndexMerger(DoubleList doubleList) {
        this.merged = doubleList;
    }

    @Override
    public int size() {
        return this.merged.size();
    }

    @Override
    public boolean forMergedIndexes(IndexMerger.IndexConsumer indexConsumer) {
        for (int i = 0; i <= this.size(); i++) {
            if (!indexConsumer.merge(i, i, i)) {
                return false;
            }
        }

        return true;
    }

    @Override
    public double getDouble(int i) {
        return this.merged.getDouble(i);
    }
}

