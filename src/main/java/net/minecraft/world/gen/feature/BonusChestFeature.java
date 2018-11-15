package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.LootInventoryBlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class BonusChestFeature extends Feature<FlowerConfiguration> {
    public BonusChestFeature(Function<Dynamic<?>, ? extends FlowerConfiguration> function) {
        super(function);
    }

    public boolean place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        FlowerConfiguration flowerConfiguration
    ) {
        for (BlockState blockState = worldAccess.getBlockState(blockPos);
            (blockState.isAir() || blockState.is(BlockTags.LEAVES)) && blockPos.getY() > 1;
            blockState = worldAccess.getBlockState(blockPos)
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
            BlockPos blockPos3 = blockPos2.down();
            if (worldAccess.isAir(blockPos2) && worldAccess.getBlockState(blockPos3).isFullBlock(worldAccess, blockPos3)) {
                worldAccess.setBlockState(blockPos2, Blocks.CHEST.defaultState(), 2);
                LootInventoryBlockEntity.setLootTable(worldAccess, random, blockPos2, BuiltInLootTables.SPAWN_BONUS_CHEST);
                BlockPos blockPos4 = blockPos2.east();
                BlockPos blockPos5 = blockPos2.west();
                BlockPos blockPos6 = blockPos2.north();
                BlockPos blockPos7 = blockPos2.south();
                BlockPos blockPos8 = blockPos5.down();
                if (worldAccess.isAir(blockPos5) && worldAccess.getBlockState(blockPos8).isFullBlock(worldAccess, blockPos8)) {
                    worldAccess.setBlockState(blockPos5, Blocks.TORCH.defaultState(), 2);
                }

                BlockPos blockPos9 = blockPos4.down();
                if (worldAccess.isAir(blockPos4) && worldAccess.getBlockState(blockPos9).isFullBlock(worldAccess, blockPos9)) {
                    worldAccess.setBlockState(blockPos4, Blocks.TORCH.defaultState(), 2);
                }

                BlockPos blockPos10 = blockPos6.down();
                if (worldAccess.isAir(blockPos6) && worldAccess.getBlockState(blockPos10).isFullBlock(worldAccess, blockPos10)) {
                    worldAccess.setBlockState(blockPos6, Blocks.TORCH.defaultState(), 2);
                }

                BlockPos blockPos11 = blockPos7.down();
                if (worldAccess.isAir(blockPos7) && worldAccess.getBlockState(blockPos11).isFullBlock(worldAccess, blockPos11)) {
                    worldAccess.setBlockState(blockPos7, Blocks.TORCH.defaultState(), 2);
                }

                return true;
            }
        }

        return false;
    }
}

