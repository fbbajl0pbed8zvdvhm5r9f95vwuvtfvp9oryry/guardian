package net.minecraft.world.level.levelgen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureFeatureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

public class BonusChestFeature extends Feature<NoneFeatureConfiguration> {
    public BonusChestFeature(Function<Dynamic<?>, ? extends NoneFeatureConfiguration> function) {
        super(function);
    }

    public boolean place(WorldGenLevel worldGenLevel, StructureFeatureManager structureFeatureManager, ChunkGenerator chunkGenerator, Random random, BlockPos blockPos, NoneFeatureConfiguration noneFeatureConfiguration) {
        ChunkPos chunkPos = new ChunkPos(blockPos);
        List<Integer> list = (List)IntStream.rangeClosed(chunkPos.getMinBlockX(), chunkPos.getMaxBlockX()).boxed().collect(Collectors.toList());
        Collections.shuffle(list, random);
        List<Integer> list2 = (List)IntStream.rangeClosed(chunkPos.getMinBlockZ(), chunkPos.getMaxBlockZ()).boxed().collect(Collectors.toList());
        Collections.shuffle(list2, random);
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        Iterator var11 = list.iterator();

        while(var11.hasNext()) {
            Integer integer = (Integer)var11.next();
            Iterator var13 = list2.iterator();

            while(var13.hasNext()) {
                Integer integer2 = (Integer)var13.next();
                mutableBlockPos.set(integer, 0, integer2);
                BlockPos blockPos2 = worldGenLevel.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, mutableBlockPos);
                if (worldGenLevel.isEmptyBlock(blockPos2) || worldGenLevel.getBlockState(blockPos2).getCollisionShape(worldGenLevel, blockPos2).isEmpty()) {
                    worldGenLevel.setBlock(blockPos2, Blocks.CHEST.defaultBlockState(), 2);
                    RandomizableContainerBlockEntity.setLootTable(worldGenLevel, random, blockPos2, BuiltInLootTables.SPAWN_BONUS_CHEST);
                    BlockState blockState = Blocks.TORCH.defaultBlockState();
                    Iterator var17 = Direction.Plane.HORIZONTAL.iterator();

                    while(var17.hasNext()) {
                        Direction direction = (Direction)var17.next();
                        BlockPos blockPos3 = blockPos2.relative(direction);
                        if (blockState.canSurvive(worldGenLevel, blockPos3)) {
                            worldGenLevel.setBlock(blockPos3, blockState, 2);
                        }
                    }

                    return true;
                }
            }
        }

        return false;
    }
}

