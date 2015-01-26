package net.minecraft.util.math;

import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;

public interface BlockPointer extends WorldPositionPointer {
    @Override
    double getX();

    @Override
    double getY();

    @Override
    double getZ();

    BlockPos getBlockPos();

    Block method_21796();

    int getBlockStateData();

    <T extends BlockEntity> T getBlockEntity();
}

