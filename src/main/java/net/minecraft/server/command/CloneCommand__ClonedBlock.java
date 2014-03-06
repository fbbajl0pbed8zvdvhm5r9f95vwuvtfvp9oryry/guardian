package net.minecraft.server.command;

import net.minecraft.block.Block;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;

class CloneCommand__ClonedBlock {
    public final BlockPos dstPos;
    public final Block block;
    public final int metadata;
    public final NbtCompound nbt;

    public CloneCommand__ClonedBlock(BlockPos var1, Block var2, int var3, NbtCompound var4) {
        this.dstPos = var1;
        this.block = var2;
        this.metadata = var3;
        this.nbt = var4;
    }
}

