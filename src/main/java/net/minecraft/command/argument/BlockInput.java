package net.minecraft.command.argument;

import java.util.Set;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.pattern.BlockPointer;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.Property;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public class BlockInput implements Predicate<BlockPointer> {
    private final BlockState state;
    private final Set<Property<?>> properties;
    @Nullable
    private final NbtCompound nbt;

    public BlockInput(BlockState blockState, Set<Property<?>> set, @Nullable NbtCompound nbtCompound) {
        this.state = blockState;
        this.properties = set;
        this.nbt = nbtCompound;
    }

    public BlockState getState() {
        return this.state;
    }

    public boolean test(BlockPointer blockPointer) {
        BlockState blockState = blockPointer.getState();
        if (blockState.getBlock() != this.state.getBlock()) {
            return false;
        }

        for (Property<?> property : this.properties) {
            if (blockState.get(property) != this.state.get(property)) {
                return false;
            }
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

