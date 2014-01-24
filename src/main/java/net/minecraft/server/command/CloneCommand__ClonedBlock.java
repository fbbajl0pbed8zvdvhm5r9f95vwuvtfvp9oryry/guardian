package net.minecraft.server.command;

import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;

class CloneCommand__ClonedBlock {
    public final BlockPos srcPos;
    public final BlockPos dstPos;
    public final Block block;
    public final int metadata;

    public CloneCommand__ClonedBlock(BlockPos var1, BlockPos var2, Block var3, int var4) {
        this.srcPos = var1;
        this.dstPos = var2;
        this.block = var3;
        this.metadata = var4;
    }
}

