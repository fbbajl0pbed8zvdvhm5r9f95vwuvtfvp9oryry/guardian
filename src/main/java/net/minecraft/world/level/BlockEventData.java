package net.minecraft.world.level;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;

public class BlockEventData {
    private final BlockPos pos;
    private final Block block;
    /**
     * Different for each blockID
     */
    private final int paramA;
    private final int paramB;

    public BlockEventData(BlockPos pos, Block block, int paramA, int paramB) {
        this.pos = pos;
        this.block = block;
        this.paramA = paramA;
        this.paramB = paramB;
    }

    public BlockPos getPos() {
        return this.pos;
    }

    public Block getBlock() {
        return this.block;
    }

    /**
     * Get the Event ID (different for each BlockID)
     */
    public int getParamA() {
        return this.paramA;
    }

    public int getParamB() {
        return this.paramB;
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof BlockEventData)) {
            return false;
        }

        BlockEventData blockEventData = (BlockEventData)other;
        return this.pos.equals(blockEventData.pos)
            && this.paramA == blockEventData.paramA
            && this.paramB == blockEventData.paramB
            && this.block == blockEventData.block;
    }

    @Override
    public int hashCode() {
        int i = this.pos.hashCode();
        i = 31 * i + this.block.hashCode();
        i = 31 * i + this.paramA;
        return 31 * i + this.paramB;
    }

    @Override
    public String toString() {
        return "TE(" + this.pos + ")," + this.paramA + "," + this.paramB + "," + this.block;
    }
}

