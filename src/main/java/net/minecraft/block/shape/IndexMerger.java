package net.minecraft.block.shape;

import it.unimi.dsi.fastutil.doubles.DoubleList;

interface IndexMerger {
    DoubleList getList();

    boolean forMergedIndexes(IndexMerger.IndexConsumer indexConsumer);

    interface IndexConsumer {
        boolean merge(int i, int j, int k);
    }
}

