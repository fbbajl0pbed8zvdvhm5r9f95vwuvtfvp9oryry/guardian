package net.minecraft.world.chunk;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;

public class BlockStateStorage {
    private final short[] states = new short[65536];
    private final BlockState defaultState = Blocks.AIR.defaultState();

    public BlockState get(int var1, int var2, int var3) {
        int var4 = var1 << 12 | var3 << 8 | var2;
        return this.get(var4);
    }

    public BlockState get(int var1) {
        if (var1 >= 0 && var1 < this.states.length) {
            BlockState var2 = (BlockState)Block.STATE_REGISTRY.get(this.states[var1]);
            return var2 != null ? var2 : this.defaultState;
        } else {
            throw new IndexOutOfBoundsException("The coordinate is out of range");
        }
    }

    public void set(int var1, int var2, int var3, BlockState var4) {
        int var5 = var1 << 12 | var3 << 8 | var2;
        this.set(var5, var4);
    }

    public void set(int var1, BlockState var2) {
        if (var1 >= 0 && var1 < this.states.length) {
            this.states[var1] = (short)Block.STATE_REGISTRY.getId(var2);
        } else {
            throw new IndexOutOfBoundsException("The coordinate is out of range");
        }
    }

    public void set(int var1, Block var2) {
        if (var1 >= 0 && var1 < this.states.length) {
            this.states[var1] = (short)Block.STATE_REGISTRY.getId(var2 == null ? this.defaultState : var2.defaultState());
        } else {
            throw new IndexOutOfBoundsException("The coordinate is out of range");
        }
    }
}

