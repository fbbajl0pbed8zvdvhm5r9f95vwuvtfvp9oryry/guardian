package net.minecraft.world.chunk;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.nbt.NbtUtils;

public class WorldChunkSection {
    private static final Palette<BlockState> GLOBAL_PALETTE = new GlobalPalette<>(Block.STATE_REGISTRY, Blocks.AIR.defaultState());
    private final int offsetY;
    private int nonAirBlockCount;
    private int randomTickingBlockCount;
    private int randomTickingFluidCount;
    private final PalettedContainer<BlockState> blockStates;
    private ChunkNibbleStorage blockLight;
    private ChunkNibbleStorage skyLight;

    public WorldChunkSection(int i, boolean bl) {
        this.offsetY = i;
        this.blockStates = new PalettedContainer<>(
            GLOBAL_PALETTE, Block.STATE_REGISTRY, NbtUtils::readBlockState, NbtUtils::writeBlockState, Blocks.AIR.defaultState()
        );
        this.blockLight = new ChunkNibbleStorage();
        if (bl) {
            this.skyLight = new ChunkNibbleStorage();
        }
    }

    public BlockState getBlockState(int i, int j, int k) {
        return this.blockStates.get(i, j, k);
    }

    public FluidState getFluidState(int i, int j, int k) {
        return this.blockStates.get(i, j, k).getFluidState();
    }

    public void setBlockState(int i, int j, int k, BlockState blockState) {
        BlockState blockState2 = this.getBlockState(i, j, k);
        FluidState fluidState = this.getFluidState(i, j, k);
        FluidState fluidState2 = blockState.getFluidState();
        if (!blockState2.isAir()) {
            this.nonAirBlockCount--;
            if (blockState2.ticksRandomly()) {
                this.randomTickingBlockCount--;
            }
        }

        if (!fluidState.isEmpty()) {
            this.randomTickingFluidCount--;
        }

        if (!blockState.isAir()) {
            this.nonAirBlockCount++;
            if (blockState.ticksRandomly()) {
                this.randomTickingBlockCount++;
            }
        }

        if (!fluidState2.isEmpty()) {
            this.randomTickingFluidCount--;
        }

        this.blockStates.set(i, j, k, blockState);
    }

    public boolean isEmpty() {
        return this.nonAirBlockCount == 0;
    }

    public boolean isRandomlyTicking() {
        return this.hasRandomTickingBlocks() || this.hasRandomTickingFluids();
    }

    public boolean hasRandomTickingBlocks() {
        return this.randomTickingBlockCount > 0;
    }

    public boolean hasRandomTickingFluids() {
        return this.randomTickingFluidCount > 0;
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
        this.randomTickingFluidCount = 0;

        for (int i = 0; i < 16; i++) {
            for (int j = 0; j < 16; j++) {
                for (int k = 0; k < 16; k++) {
                    BlockState blockState = this.getBlockState(i, j, k);
                    FluidState fluidState = this.getFluidState(i, j, k);
                    if (!blockState.isAir()) {
                        this.nonAirBlockCount++;
                        if (blockState.ticksRandomly()) {
                            this.randomTickingBlockCount++;
                        }
                    }

                    if (!fluidState.isEmpty()) {
                        this.nonAirBlockCount++;
                        if (fluidState.ticksRandomly()) {
                            this.randomTickingFluidCount++;
                        }
                    }
                }
            }
        }
    }

    public PalettedContainer<BlockState> getBlockStateStorage() {
        return this.blockStates;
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

