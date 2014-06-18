package net.minecraft.server.command;

import net.minecraft.block.state.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;

class CloneCommand__ClonedBlock {
    public final BlockPos dstPos;
    public final BlockState state;
    public final NbtCompound nbt;

    public CloneCommand__ClonedBlock(BlockPos var1, BlockState var2, NbtCompound var3) {
        this.dstPos = var1;
        this.state = var2;
        this.nbt = var3;
    }
}

