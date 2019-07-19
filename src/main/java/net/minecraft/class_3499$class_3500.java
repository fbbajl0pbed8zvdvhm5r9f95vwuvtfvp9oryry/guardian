package net.minecraft;

import java.util.Iterator;
import javax.annotation.Nullable;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.IdList;

class class_3499$class_3500 implements Iterable<BlockState> {
    public static final BlockState field_15590 = Blocks.AIR.getDefaultState();
    private final IdList<BlockState> field_15591 = new IdList<>(16);
    private int field_15592;

    private class_3499$class_3500() {
    }

    public int method_15187(BlockState blockState) {
        int i = this.field_15591.getId(blockState);
        if (i == -1) {
            i = this.field_15592++;
            this.field_15591.set(blockState, i);
        }

        return i;
    }

    @Nullable
    public BlockState method_15185(int i) {
        BlockState blockState = this.field_15591.get(i);
        return blockState == null ? field_15590 : blockState;
    }

    @Override
    public Iterator<BlockState> iterator() {
        return this.field_15591.iterator();
    }

    public void method_15186(BlockState blockState, int i) {
        this.field_15591.set(blockState, i);
    }
}

