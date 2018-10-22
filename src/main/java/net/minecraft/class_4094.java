package net.minecraft;

import it.unimi.dsi.fastutil.doubles.AbstractDoubleList;
import it.unimi.dsi.fastutil.doubles.DoubleList;

public class class_4094 extends AbstractDoubleList implements class_4090 {
    private final DoubleList field_19844;
    private final DoubleList field_19845;
    private final boolean field_19846;

    public class_4094(DoubleList doubleList, DoubleList doubleList2, boolean bl) {
        this.field_19844 = doubleList;
        this.field_19845 = doubleList2;
        this.field_19846 = bl;
    }

    @Override
    public int size() {
        return this.field_19844.size() + this.field_19845.size();
    }

    @Override
    public boolean method_18041(class_4090.class_4091 lvt1) {
        return this.field_19846 ? this.method_18043((i, j, k) -> lvt1.merge(j, i, k)) : this.method_18043(lvt1);
    }

    private boolean method_18043(class_4090.class_4091 lvt1) {
        int i = this.field_19844.size() - 1;

        for (int j = 0; j < i; j++) {
            if (!lvt1.merge(j, -1, j)) {
                return false;
            }
        }

        if (!lvt1.merge(i, -1, i)) {
            return false;
        }

        for (int k = 0; k < this.field_19845.size(); k++) {
            if (!lvt1.merge(i, k, i + 1 + k)) {
                return false;
            }
        }

        return true;
    }

    @Override
    public double getDouble(int i) {
        return i < this.field_19844.size() ? this.field_19844.getDouble(i) : this.field_19845.getDouble(i - this.field_19844.size());
    }

    @Override
    public DoubleList method_18040() {
        return this;
    }
}

