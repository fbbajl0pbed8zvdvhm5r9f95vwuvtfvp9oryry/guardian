package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class BonusChestFeature extends Feature {
    @Override
    public boolean place(World world, Random random, BlockPos blockPos) {
        for (BlockState blockState = world.getBlockState(blockPos);
            (blockState.getMaterial() == Material.AIR || blockState.getMaterial() == Material.LEAVES) && blockPos.getY() > 1;
            blockState = world.getBlockState(blockPos)
        ) {
            blockPos = blockPos.down();
        }

        if (blockPos.getY() < 1) {
            return false;
        }

        blockPos = blockPos.up();

        for (int i = 0; i < 4; i++) {
            BlockPos blockPos2 = blockPos.add(
                random.nextInt(4) - random.nextInt(4), random.nextInt(3) - random.nextInt(3), random.nextInt(4) - random.nextInt(4)
            );
            if (world.isAir(blockPos2) && world.getBlockState(blockPos2.down()).isFullBlock()) {
                world.setBlockState(blockPos2, Blocks.CHEST.defaultState(), 2);
                BlockEntity blockEntity = world.getBlockEntity(blockPos2);
                if (blockEntity instanceof ChestBlockEntity) {
                    ((ChestBlockEntity)blockEntity).setLootTable(BuiltInLootTables.SPAWN_BONUS_CHEST, random.nextLong());
                }

                BlockPos blockPos3 = blockPos2.east();
                BlockPos blockPos4 = blockPos2.west();
                BlockPos blockPos5 = blockPos2.north();
                BlockPos blockPos6 = blockPos2.south();
                if (world.isAir(blockPos4) && world.getBlockState(blockPos4.down()).isFullBlock()) {
                    world.setBlockState(blockPos4, Blocks.TORCH.defaultState(), 2);
                }

                if (world.isAir(blockPos3) && world.getBlockState(blockPos3.down()).isFullBlock()) {
                    world.setBlockState(blockPos3, Blocks.TORCH.defaultState(), 2);
                }

                if (world.isAir(blockPos5) && world.getBlockState(blockPos5.down()).isFullBlock()) {
                    world.setBlockState(blockPos5, Blocks.TORCH.defaultState(), 2);
                }

                if (world.isAir(blockPos6) && world.getBlockState(blockPos6.down()).isFullBlock()) {
                    world.setBlockState(blockPos6, Blocks.TORCH.defaultState(), 2);
                }

                return true;
            }
        }

        return false;
    }
}

