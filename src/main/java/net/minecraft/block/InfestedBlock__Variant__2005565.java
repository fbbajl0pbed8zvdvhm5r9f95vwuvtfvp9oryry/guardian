package net.minecraft.block;

import net.minecraft.block.state.BlockState;

enum InfestedBlock__Variant__2005565 {
    InfestedBlock__Variant__2005565(int var3, String var4) {
    }

    @Override
    public BlockState getHostState() {
        return Blocks.STONE.defaultState().set(StoneBlock.VARIANT, StoneBlock__Variant.STONE);
    }
}

