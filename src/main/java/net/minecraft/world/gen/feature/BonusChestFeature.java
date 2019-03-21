package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.LootInventoryBlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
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
            if (worldAccess.isAir(blockPos2)) {
                worldAccess.setBlockState(blockPos2, Blocks.CHEST.defaultState(), 2);
                LootInventoryBlockEntity.setLootTable(worldAccess, random, blockPos2, BuiltInLootTables.SPAWN_BONUS_CHEST);
                BlockState blockState2 = Blocks.TORCH.defaultState();

                for (Direction direction : Direction.Plane.HORIZONTAL) {
                    BlockPos blockPos3 = blockPos2.offset(direction);
                    if (blockState2.canSurvive(worldAccess, blockPos3)) {
                        worldAccess.setBlockState(blockPos3, blockState2, 2);
                    }
                }

                return true;
            }
        }

        return false;
    }
}

