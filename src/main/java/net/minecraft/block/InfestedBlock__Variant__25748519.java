package net.minecraft.block;

import net.minecraft.block.state.BlockState;

enum InfestedBlock__Variant__25748519 {
    InfestedBlock__Variant__25748519(int var3, String var4, String var5) {
    }

    @Override
    public BlockState getHostState() {
        return Blocks.STONE_BRICKS.defaultState().set(StonebrickBlock.VARIANT, StonebrickBlock__Variant.DEFAULT);
    }
}

