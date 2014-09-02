package net.minecraft;

import java.util.Iterator;
import net.minecraft.util.math.BlockPos;

final class class_4872 implements Iterable {
    class_4872(BlockPos var1, BlockPos var2) {
        this.field_11439 = var1;
        this.field_11440 = var2;
    }

    @Override
    public Iterator iterator() {
        return new class_4873(this);
    }
}

