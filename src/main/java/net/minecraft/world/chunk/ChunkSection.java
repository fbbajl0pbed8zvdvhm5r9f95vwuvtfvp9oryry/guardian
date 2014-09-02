package net.minecraft.world.chunk;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;

public class ChunkSection {
    private int yOffset;
    private int containedBlockCount;
    private int tickableBlockCount;
    private char[] blockStates;
    private ChunkNibbleArray blockLight;
    private ChunkNibbleArray skyLight;

    public ChunkSection(int var1, boolean var2) {
        this.yOffset = var1;
        this.blockStates = new char[4096];
        this.blockLight = new ChunkNibbleArray();
        if (var2) {
            this.skyLight = new ChunkNibbleArray();
        }
    }

    public BlockState getBlockState(int var1, int var2, int var3) {
        BlockState var4 = (BlockState)Block.BLOCK_STATES.fromId(this.blockStates[var2 << 8 | var3 << 4 | var1]);
        return var4 != null ? var4 : Blocks.AIR.getDefaultState();
    }

    public void setBlockState(int var1, int var2, int var3, BlockState var4) {
        BlockState var5 = this.getBlockState(var1, var2, var3);
        Block var6 = var5.getBlock();
        Block var7 = var4.getBlock();
        if (var6 != Blocks.AIR) {
            this.containedBlockCount--;
            if (var6.ticksRandomly()) {
                this.tickableBlockCount--;
            }
        }

        if (var7 != Blocks.AIR) {
            this.containedBlockCount++;
            if (var7.ticksRandomly()) {
                this.tickableBlockCount++;
            }
        }

        this.blockStates[var2 << 8 | var3 << 4 | var1] = (char)Block.BLOCK_STATES.getId(var4);
    }

    public Block getBlock(int var1, int var2, int var3) {
        return this.getBlockState(var1, var2, var3).getBlock();
    }

    public int getBlockData(int var1, int var2, int var3) {
        BlockState var4 = this.getBlockState(var1, var2, var3);
        return var4.getBlock().getData(var4);
    }

    public boolean isEmpty() {
        return this.containedBlockCount == 0;
    }

    public boolean hasTickableBlocks() {
        return this.tickableBlockCount > 0;
    }

    public int getYOffset() {
        return this.yOffset;
    }

    public void setSkyLight(int var1, int var2, int var3, int var4) {
        this.skyLight.set(var1, var2, var3, var4);
    }

    public int getSkyLight(int var1, int var2, int var3) {
        return this.skyLight.get(var1, var2, var3);
    }

    public void setBlockLight(int var1, int var2, int var3, int var4) {
        this.blockLight.set(var1, var2, var3, var4);
    }

    public int getBlockLight(int var1, int var2, int var3) {
        return this.blockLight.get(var1, var2, var3);
    }

    public void calculateCounts() {
        this.containedBlockCount = 0;
        this.tickableBlockCount = 0;

        for (int var1 = 0; var1 < 16; var1++) {
            for (int var2 = 0; var2 < 16; var2++) {
                for (int var3 = 0; var3 < 16; var3++) {
                    Block var4 = this.getBlock(var1, var2, var3);
                    if (var4 != Blocks.AIR) {
                        this.containedBlockCount++;
                        if (var4.ticksRandomly()) {
                            this.tickableBlockCount++;
                        }
                    }
                }
            }
        }
    }

    public char[] getBlockStates() {
        return this.blockStates;
    }

    public void setBlockStates(char[] var1) {
        this.blockStates = var1;
    }

    public ChunkNibbleArray getBlockLight() {
        return this.blockLight;
    }

    public ChunkNibbleArray getSkyLight() {
        return this.skyLight;
    }

    public void setBlockLight(ChunkNibbleArray var1) {
        this.blockLight = var1;
    }

    public void setSkyLight(ChunkNibbleArray var1) {
        this.skyLight = var1;
    }
}

