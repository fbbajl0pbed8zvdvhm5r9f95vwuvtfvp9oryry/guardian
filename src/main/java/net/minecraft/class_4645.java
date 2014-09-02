package net.minecraft;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.StoneBrickBlock;

enum class_4645 {
    class_4645(int var3, String var4, String var5) {
    }

    @Override
    public BlockState method_8830() {
        return Blocks.STONE_BRICKS.getDefaultState().with(StoneBrickBlock.VARIANT, class_2218.CHISELED);
    }
}

