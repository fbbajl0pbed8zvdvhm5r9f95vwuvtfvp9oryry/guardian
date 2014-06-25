package net.minecraft.world.chunk;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;

public class WorldChunkSection {
    private int offsetY;
    private int nonAirBlockCount;
    private int randomTickingBlockCount;
    private char[] blockStates;
    private ChunkNibbleStorage blockLight;
    private ChunkNibbleStorage skyLight;

    public WorldChunkSection(int var1, boolean var2) {
        this.offsetY = var1;
        this.blockStates = new char[4096];
        this.blockLight = new ChunkNibbleStorage(this.blockStates.length, 4);
        if (var2) {
            this.skyLight = new ChunkNibbleStorage(this.blockStates.length, 4);
        }
    }

    public BlockState getBlockState(int var1, int var2, int var3) {
        BlockState var4 = (BlockState)Block.STATE_REGISTRY.get(this.blockStates[var2 << 8 | var3 << 4 | var1]);
        return var4 != null ? var4 : Blocks.AIR.defaultState();
    }

    public void setBlockState(int var1, int var2, int var3, BlockState var4) {
        BlockState var5 = this.getBlockState(var1, var2, var3);
        Block var6 = var5.getBlock();
        Block var7 = var4.getBlock();
        if (var6 != Blocks.AIR) {
            this.nonAirBlockCount--;
            if (var6.ticksRandomly()) {
                this.randomTickingBlockCount--;
            }
        }

        if (var7 != Blocks.AIR) {
            this.nonAirBlockCount++;
            if (var7.ticksRandomly()) {
                this.randomTickingBlockCount++;
            }
        }

        this.blockStates[var2 << 8 | var3 << 4 | var1] = (char)Block.STATE_REGISTRY.getId(var4);
    }

    public Block getBlock(int var1, int var2, int var3) {
        return this.getBlockState(var1, var2, var3).getBlock();
    }

    public void setBlock(int var1, int var2, int var3, Block var4) {
        this.setBlockState(var1, var2, var3, var4.defaultState());
    }

    public int getBlockMetadata(int var1, int var2, int var3) {
        BlockState var4 = this.getBlockState(var1, var2, var3);
        return var4.getBlock().getMetadataFromState(var4);
    }

    public boolean isEmpty() {
        return this.nonAirBlockCount == 0;
    }

    public boolean hasRandomTickingBlocks() {
        return this.randomTickingBlockCount > 0;
    }

    public int getOffsetY() {
        return this.offsetY;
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

    public void validateBlockCounters() {
        this.nonAirBlockCount = 0;
        this.randomTickingBlockCount = 0;

        for (int var1 = 0; var1 < 16; var1++) {
            for (int var2 = 0; var2 < 16; var2++) {
                for (int var3 = 0; var3 < 16; var3++) {
                    Block var4 = this.getBlock(var1, var2, var3);
                    if (var4 != Blocks.AIR) {
                        this.nonAirBlockCount++;
                        if (var4.ticksRandomly()) {
                            this.randomTickingBlockCount++;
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

    public ChunkNibbleStorage getBlockLightStorage() {
        return this.blockLight;
    }

    public ChunkNibbleStorage getSkyLightStorage() {
        return this.skyLight;
    }

    public void setBlockLightStorage(ChunkNibbleStorage var1) {
        this.blockLight = var1;
    }

    public void setSkyLightStorage(ChunkNibbleStorage var1) {
        this.skyLight = var1;
    }
}

