package net.minecraft.block.shape;

import it.unimi.dsi.fastutil.doubles.DoubleList;

public class IdentityIndexMerger implements IndexMerger {
    private final DoubleList merged;

    public IdentityIndexMerger(DoubleList doubleList) {
        this.merged = doubleList;
    }

    @Override
    public boolean forMergedIndexes(IndexMerger.IndexConsumer indexConsumer) {
        for (int i = 0; i <= this.merged.size(); i++) {
            if (!indexConsumer.merge(i, i, i)) {
                return false;
            }
        }

        return true;
    }

    @Override
    public DoubleList getList() {
        return this.merged;
    }
}

