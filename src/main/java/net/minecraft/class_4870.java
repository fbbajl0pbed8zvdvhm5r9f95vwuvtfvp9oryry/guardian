package net.minecraft;

import java.util.Iterator;
import net.minecraft.util.math.BlockPos;

final class class_4870 implements Iterable {
    class_4870(BlockPos var1, BlockPos var2) {
        this.field_11435 = var1;
        this.field_11436 = var2;
    }

    @Override
    public Iterator iterator() {
        return new class_4871(this);
    }
}

