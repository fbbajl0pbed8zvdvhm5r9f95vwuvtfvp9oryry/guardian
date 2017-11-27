package net.minecraft.block.shape;

import it.unimi.dsi.fastutil.doubles.AbstractDoubleList;
import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import it.unimi.dsi.fastutil.ints.IntArrayList;

final class SimpleIndexMerger extends AbstractDoubleList implements IndexMerger {
    private final DoubleArrayList valueIndices;
    private final IntArrayList minValues;
    private final IntArrayList maxValues;

    SimpleIndexMerger(DoubleList doubleList, DoubleList doubleList2, boolean bl, boolean bl2) {
        int i = 0;
        int j = 0;
        double d = Double.NaN;
        int k = doubleList.size() + doubleList2.size();
        this.valueIndices = new DoubleArrayList(k);
        this.minValues = new IntArrayList(k);
        this.maxValues = new IntArrayList(k);

        while (true) {
            boolean bl3 = i < doubleList.size();
            boolean bl4 = j < doubleList2.size();
            if (!bl3 && !bl4) {
                return;
            }

            boolean bl5 = bl3 && (!bl4 || doubleList.getDouble(i) < doubleList2.getDouble(j) + 1.0E-7);
            double e = bl5 ? doubleList.getDouble(i++) : doubleList2.getDouble(j++);
            if ((i != 0 && bl3 || bl5 || bl2) && (j != 0 && bl4 || !bl5 || bl)) {
                if (!(d > e - 1.0E-7)) {
                    this.minValues.add(i - 1);
                    this.maxValues.add(j - 1);
                    this.valueIndices.add(e);
                    d = e;
                } else if (!this.valueIndices.isEmpty()) {
                    this.minValues.set(this.minValues.size() - 1, i - 1);
                    this.maxValues.set(this.maxValues.size() - 1, j - 1);
                }
            }
        }
    }

    @Override
    public boolean forMergedIndexes(IndexMerger.IndexConsumer indexConsumer) {
        for (int i = 0; i < this.valueIndices.size() - 1; i++) {
            if (!indexConsumer.merge(this.minValues.getInt(i), this.maxValues.getInt(i), i)) {
                return false;
            }
        }

        return true;
    }

    @Override
    public double getDouble(int i) {
        return this.valueIndices.getDouble(i);
    }

    @Override
    public int size() {
        return this.valueIndices.size();
    }
}

