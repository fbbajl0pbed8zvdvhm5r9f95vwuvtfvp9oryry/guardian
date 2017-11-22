package net.minecraft.block.shape;

import it.unimi.dsi.fastutil.doubles.DoubleList;

interface IndexMerger extends DoubleList {
    boolean forMergedIndexes(IndexMerger.IndexConsumer indexConsumer);

    interface IndexConsumer {
        boolean merge(int i, int j, int k);
    }
}

