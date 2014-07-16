package net.minecraft.block;

import net.minecraft.block.state.BlockState;

enum InfestedBlock__Variant__5814032 {
    InfestedBlock__Variant__5814032(int var3, String var4, String var5) {
    }

    @Override
    public BlockState getHostState() {
        return Blocks.STONE_BRICKS.defaultState().set(StonebrickBlock.VARIANT, StonebrickBlock__Variant.MOSSY);
    }
}

