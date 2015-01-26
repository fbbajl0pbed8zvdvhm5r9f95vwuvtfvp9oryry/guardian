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

    public WorldChunkSection(int i, boolean bl) {
        this.offsetY = i;
        this.blockStates = new char[4096];
        this.blockLight = new ChunkNibbleStorage();
        if (bl) {
            this.skyLight = new ChunkNibbleStorage();
        }
    }

    public BlockState getBlockState(int i, int j, int k) {
        BlockState blockState = Block.STATE_REGISTRY.get(this.blockStates[j << 8 | k << 4 | i]);
        return blockState != null ? blockState : Blocks.AIR.defaultState();
    }

    public void setBlockState(int i, int j, int k, BlockState blockState) {
        BlockState blockState2 = this.getBlockState(i, j, k);
        Block block = blockState2.getBlock();
        Block block2 = blockState.getBlock();
        if (block != Blocks.AIR) {
            this.nonAirBlockCount--;
            if (block.ticksRandomly()) {
                this.randomTickingBlockCount--;
            }
        }

        if (block2 != Blocks.AIR) {
            this.nonAirBlockCount++;
            if (block2.ticksRandomly()) {
                this.randomTickingBlockCount++;
            }
        }

        this.blockStates[j << 8 | k << 4 | i] = (char)Block.STATE_REGISTRY.getId(blockState);
    }

    public Block getBlock(int i, int j, int k) {
        return this.getBlockState(i, j, k).getBlock();
    }

    public int getBlockMetadata(int i, int j, int k) {
        BlockState blockState = this.getBlockState(i, j, k);
        return blockState.getBlock().getMetadataFromState(blockState);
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

    public void setSkyLight(int i, int j, int k, int l) {
        this.skyLight.set(i, j, k, l);
    }

    public int getSkyLight(int i, int j, int k) {
        return this.skyLight.get(i, j, k);
    }

    public void setBlockLight(int i, int j, int k, int l) {
        this.blockLight.set(i, j, k, l);
    }

    public int getBlockLight(int i, int j, int k) {
        return this.blockLight.get(i, j, k);
    }

    public void validateBlockCounters() {
        this.nonAirBlockCount = 0;
        this.randomTickingBlockCount = 0;

        for (int i = 0; i < 16; i++) {
            for (int j = 0; j < 16; j++) {
                for (int k = 0; k < 16; k++) {
                    Block block = this.getBlock(i, j, k);
                    if (block != Blocks.AIR) {
                        this.nonAirBlockCount++;
                        if (block.ticksRandomly()) {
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

    public void setBlockStates(char[] cs) {
        this.blockStates = cs;
    }

    public ChunkNibbleStorage getBlockLightStorage() {
        return this.blockLight;
    }

    public ChunkNibbleStorage getSkyLightStorage() {
        return this.skyLight;
    }

    public void setBlockLightStorage(ChunkNibbleStorage chunkNibbleStorage) {
        this.blockLight = chunkNibbleStorage;
    }

    public void setSkyLightStorage(ChunkNibbleStorage chunkNibbleStorage) {
        this.skyLight = chunkNibbleStorage;
    }
}

