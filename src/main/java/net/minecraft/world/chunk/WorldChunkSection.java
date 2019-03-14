package net.minecraft.world.chunk;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.PacketByteBuf;

public class WorldChunkSection {
    private static final Palette<BlockState> GLOBAL_PALETTE = new GlobalPalette<>(Block.STATE_REGISTRY, Blocks.AIR.defaultState());
    private final int offsetY;
    private short nonAirBlockCount;
    private short randomTickingBlockCount;
    private short randomTickingFluidCount;
    private final PalettedContainer<BlockState> blockStates;

    public WorldChunkSection(int i) {
        this(i, (short)0, (short)0, (short)0);
    }

    public WorldChunkSection(int i, short s, short t, short u) {
        this.offsetY = i;
        this.nonAirBlockCount = s;
        this.randomTickingBlockCount = t;
        this.randomTickingFluidCount = u;
        this.blockStates = new PalettedContainer<>(
            GLOBAL_PALETTE, Block.STATE_REGISTRY, NbtUtils::readBlockState, NbtUtils::writeBlockState, Blocks.AIR.defaultState()
        );
    }

    public BlockState getBlockState(int i, int j, int k) {
        return this.blockStates.get(i, j, k);
    }

    public FluidState getFluidState(int i, int j, int k) {
        return this.blockStates.get(i, j, k).getFluidState();
    }

    public void m_16509431() {
        this.blockStates.acquire();
    }

    public void m_74073473() {
        this.blockStates.release();
    }

    public BlockState m_35240085(int i, int j, int k, BlockState blockState) {
        return this.setBlockState(i, j, k, blockState, true);
    }

    public BlockState setBlockState(int i, int j, int k, BlockState blockState, boolean bl) {
        BlockState blockState2;
        if (bl) {
            blockState2 = this.blockStates.set(i, j, k, blockState);
        } else {
            blockState2 = this.blockStates.m_12824698(i, j, k, blockState);
        }

        FluidState fluidState = blockState2.getFluidState();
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
            this.randomTickingFluidCount++;
        }

        return blockState2;
    }

    public boolean isEmpty() {
        return this.nonAirBlockCount == 0;
    }

    public static boolean m_16309603(@Nullable WorldChunkSection worldChunkSection) {
        return worldChunkSection == WorldChunk.EMPTY || worldChunkSection.isEmpty();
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

    @Environment(EnvType.CLIENT)
    public void m_29406691(PacketByteBuf packetByteBuf) {
        this.nonAirBlockCount = packetByteBuf.readShort();
        this.blockStates.read(packetByteBuf);
    }

    public void m_66170254(PacketByteBuf packetByteBuf) {
        packetByteBuf.writeShort(this.nonAirBlockCount);
        this.blockStates.write(packetByteBuf);
    }

    public int m_41053491() {
        return 2 + this.blockStates.getSerializedSize();
    }

    public boolean m_04787025(BlockState blockState) {
        return this.blockStates.m_01645882(blockState);
    }
}

