package net.minecraft.util.math;

import net.minecraft.block.entity.BlockEntity;

public interface BlockPointer extends WorldPositionPointer {
    @Override
    double getX();

    @Override
    double getY();

    @Override
    double getZ();

    int getBlockX();

    int getBlockY();

    int getBlockZ();

    int getBlockStateData();

    BlockEntity getBlockEntity();
}

