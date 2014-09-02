package net.minecraft.world.chunk;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;

public class ChunkBlockStateStorage {
    private final short[] blockStates = new short[65536];
    private final BlockState AIR = Blocks.AIR.getDefaultState();

    public BlockState get(int var1, int var2, int var3) {
        int var4 = var1 << 12 | var3 << 8 | var2;
        return this.get(var4);
    }

    public BlockState get(int var1) {
        if (var1 >= 0 && var1 < this.blockStates.length) {
            BlockState var2 = (BlockState)Block.BLOCK_STATES.fromId(this.blockStates[var1]);
            return var2 != null ? var2 : this.AIR;
        } else {
            throw new IndexOutOfBoundsException("The coordinate is out of range");
        }
    }

    public void set(int var1, int var2, int var3, BlockState var4) {
        int var5 = var1 << 12 | var3 << 8 | var2;
        this.set(var5, var4);
    }

    public void set(int var1, BlockState var2) {
        if (var1 >= 0 && var1 < this.blockStates.length) {
            this.blockStates[var1] = (short)Block.BLOCK_STATES.getId(var2);
        } else {
            throw new IndexOutOfBoundsException("The coordinate is out of range");
        }
    }
}

