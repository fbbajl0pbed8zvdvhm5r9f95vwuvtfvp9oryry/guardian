package net.minecraft.world.gen.feature;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.LootEntry;

public class BonusChestFeature extends Feature {
    private final List<LootEntry> lootEntries;
    private final int amountOfLoot;

    public BonusChestFeature(List<LootEntry> list, int i) {
        this.lootEntries = list;
        this.amountOfLoot = i;
    }

    @Override
    public boolean place(World world, Random random, BlockPos blockPos) {
        BlockState blockState;
        while (
            ((blockState = world.getBlockState(blockPos)).getMaterial() == Material.AIR || blockState.getMaterial() == Material.LEAVES) && blockPos.getY() > 1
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
            if (world.isAir(blockPos2) && World.hasSolidTop(world, blockPos2.down())) {
                world.setBlockState(blockPos2, Blocks.CHEST.defaultState(), 2);
                BlockEntity blockEntity = world.getBlockEntity(blockPos2);
                if (blockEntity instanceof ChestBlockEntity) {
                    LootEntry.addLoot(random, this.lootEntries, (ChestBlockEntity)blockEntity, this.amountOfLoot);
                }

                BlockPos blockPos3 = blockPos2.east();
                BlockPos blockPos4 = blockPos2.west();
                BlockPos blockPos5 = blockPos2.north();
                BlockPos blockPos6 = blockPos2.south();
                if (world.isAir(blockPos4) && World.hasSolidTop(world, blockPos4.down())) {
                    world.setBlockState(blockPos4, Blocks.TORCH.defaultState(), 2);
                }

                if (world.isAir(blockPos3) && World.hasSolidTop(world, blockPos3.down())) {
                    world.setBlockState(blockPos3, Blocks.TORCH.defaultState(), 2);
                }

                if (world.isAir(blockPos5) && World.hasSolidTop(world, blockPos5.down())) {
                    world.setBlockState(blockPos5, Blocks.TORCH.defaultState(), 2);
                }

                if (world.isAir(blockPos6) && World.hasSolidTop(world, blockPos6.down())) {
                    world.setBlockState(blockPos6, Blocks.TORCH.defaultState(), 2);
                }

                return true;
            }
        }

        return false;
    }
}

