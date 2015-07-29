package net.minecraft.world.chunk;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;

public class BlockStateStorage {
    private final short[] states = new short[65536];
    private final BlockState defaultState = Blocks.AIR.defaultState();

    public BlockState get(int i, int j, int k) {
        int l = i << 12 | k << 8 | j;
        return this.get(l);
    }

    public BlockState get(int i) {
        if (i >= 0 && i < this.states.length) {
            BlockState blockState = Block.STATE_REGISTRY.get(this.states[i]);
            return blockState != null ? blockState : this.defaultState;
        } else {
            throw new IndexOutOfBoundsException("The coordinate is out of range");
        }
    }

    public void set(int i, int j, int k, BlockState blockState) {
        int l = i << 12 | k << 8 | j;
        this.set(l, blockState);
    }

    public void set(int i, BlockState blockState) {
        if (i >= 0 && i < this.states.length) {
            this.states[i] = (short)Block.STATE_REGISTRY.getId(blockState);
        } else {
            throw new IndexOutOfBoundsException("The coordinate is out of range");
        }
    }

    public int getTop(int i, int j) {
        int k = (i << 12 | j << 8) + 256 - 1;

        for (int l = 255; l >= 0; l--) {
            BlockState blockState = Block.STATE_REGISTRY.get(this.states[k + l]);
            if (blockState != null && blockState != this.defaultState) {
                return l;
            }
        }

        return 0;
    }
}

