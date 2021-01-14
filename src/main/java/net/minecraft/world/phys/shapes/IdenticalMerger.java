package net.minecraft.world.phys.shapes;

import it.unimi.dsi.fastutil.doubles.DoubleList;

public class IdenticalMerger implements IndexMerger {
    private final DoubleList coords;

    public IdenticalMerger(DoubleList coords) {
        this.coords = coords;
    }

    @Override
    public boolean forMergedIndexes(IndexMerger.IndexConsumer consumer) {
        for (int i = 0; i <= this.coords.size(); i++) {
            if (!consumer.merge(i, i, i)) {
                return false;
            }
        }

        return true;
    }

    @Override
    public DoubleList getList() {
        return this.coords;
    }
}

