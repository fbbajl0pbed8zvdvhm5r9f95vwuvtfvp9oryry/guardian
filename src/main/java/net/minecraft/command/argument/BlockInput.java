package net.minecraft.command.argument;

import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.pattern.BlockPointer;
import net.minecraft.block.state.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class BlockInput implements Predicate<BlockPointer> {
    private final BlockState state;
    @Nullable
    private final NbtCompound nbt;

    public BlockInput(BlockState blockState, @Nullable NbtCompound nbtCompound) {
        this.state = blockState;
        this.nbt = nbtCompound;
    }

    public BlockState getState() {
        return this.state;
    }

    public boolean test(BlockPointer blockPointer) {
        if (blockPointer.getState() != this.state) {
            return false;
        }

        if (this.nbt == null) {
            return true;
        }

        BlockEntity blockEntity = blockPointer.getBlockEntity();
        return blockEntity != null && NbtUtils.matches(this.nbt, blockEntity.writeNbt(new NbtCompound()), true);
    }

    public boolean m_22988025(ServerWorld serverWorld, BlockPos blockPos) {
        return this.test(new BlockPointer(serverWorld, blockPos, false));
    }

    public boolean set(ServerWorld serverWorld, BlockPos blockPos, int i) {
        if (!serverWorld.setBlockState(blockPos, this.state, i)) {
            return false;
        }

        if (this.nbt != null) {
            BlockEntity blockEntity = serverWorld.getBlockEntity(blockPos);
            if (blockEntity != null) {
                NbtCompound nbtCompound = this.nbt.copy();
                nbtCompound.putInt("x", blockPos.getX());
                nbtCompound.putInt("y", blockPos.getY());
                nbtCompound.putInt("z", blockPos.getZ());
                blockEntity.readNbt(nbtCompound);
            }
        }

        return true;
    }
}

