package net.minecraft.world;

import net.minecraft.block.entity.BlockEntity;

public interface IBlockSource extends WorldPosition {
    @Override
    double getX();

    @Override
    double getY();

    @Override
    double getZ();

    int getBlockX();

    int getBlockY();

    int getBlockZ();

    int getBlockMetadata();

    <T extends BlockEntity> T getBlockEntity();
}

