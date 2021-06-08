package net.minecraft.world.level.levelgen;

import net.minecraft.world.level.block.state.BlockState;

public class SingleBaseStoneSource implements BaseStoneSource {
    private final BlockState state;

    public SingleBaseStoneSource(BlockState state) {
        this.state = state;
    }

    @Override
    public BlockState getBaseBlock(int x, int y, int z) {
        return this.state;
    }
}

