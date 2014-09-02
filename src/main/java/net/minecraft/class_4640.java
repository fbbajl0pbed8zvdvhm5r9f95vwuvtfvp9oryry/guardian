package net.minecraft;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.StoneBlock;

enum class_4640 {
    class_4640(int var3, String var4) {
    }

    @Override
    public BlockState method_8830() {
        return Blocks.STONE.getDefaultState().with(StoneBlock.VARIANT, class_2217.STONE);
    }
}

