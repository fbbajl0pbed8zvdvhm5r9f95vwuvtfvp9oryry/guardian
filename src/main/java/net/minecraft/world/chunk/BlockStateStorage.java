package net.minecraft.world.chunk;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;

public class BlockStateStorage {
    private static final BlockState DEFAULT_STATE = Blocks.AIR.defaultState();
    private final char[] states = new char[65536];

    public BlockState get(int i, int j, int k) {
        BlockState blockState = Block.STATE_REGISTRY.get(this.states[index(i, j, k)]);
        return blockState == null ? DEFAULT_STATE : blockState;
    }

    public void set(int i, int j, int k, BlockState blockState) {
        this.states[index(i, j, k)] = (char)Block.STATE_REGISTRY.getId(blockState);
    }

    private static int index(int i, int j, int k) {
        return i << 12 | k << 8 | j;
    }

    public int getTop(int i, int j) {
        int k = (i << 12 | j << 8) + 256 - 1;

        for (int l = 255; l >= 0; l--) {
            BlockState blockState = Block.STATE_REGISTRY.get(this.states[k + l]);
            if (blockState != null && blockState != DEFAULT_STATE) {
                return l;
            }
        }

        return 0;
    }
}

