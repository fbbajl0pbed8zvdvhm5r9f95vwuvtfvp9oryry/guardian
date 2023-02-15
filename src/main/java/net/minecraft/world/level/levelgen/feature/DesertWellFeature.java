package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Iterator;
import java.util.stream.Stream;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.data.loot.packs.UpdateOneTwentyBuiltInLootTables;
import net.minecraft.util.RandomSource;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.predicate.BlockStatePredicate;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import org.apache.commons.lang3.mutable.MutableInt;

public class DesertWellFeature extends Feature<NoneFeatureConfiguration> {
    private static final BlockStatePredicate IS_SAND;
    private final BlockState sandSlab;
    private final BlockState sandstone;
    private final BlockState water;

    public DesertWellFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
        this.sandSlab = Blocks.SANDSTONE_SLAB.defaultBlockState();
        this.sandstone = Blocks.SANDSTONE.defaultBlockState();
        this.water = Blocks.WATER.defaultBlockState();
    }

    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> featurePlaceContext) {
        WorldGenLevel worldGenLevel = featurePlaceContext.level();
        BlockPos blockPos = featurePlaceContext.origin();

        for(blockPos = blockPos.above(); worldGenLevel.isEmptyBlock(blockPos) && blockPos.getY() > worldGenLevel.getMinBuildHeight() + 2; blockPos = blockPos.below()) {
        }

        if (!IS_SAND.test(worldGenLevel.getBlockState(blockPos))) {
            return false;
        } else {
            int p;
            int q;
            for(p = -2; p <= 2; ++p) {
                for(q = -2; q <= 2; ++q) {
                    if (worldGenLevel.isEmptyBlock(blockPos.offset(p, -1, q)) && worldGenLevel.isEmptyBlock(blockPos.offset(p, -2, q))) {
                        return false;
                    }
                }
            }

            for(p = -1; p <= 0; ++p) {
                for(q = -2; q <= 2; ++q) {
                    for(int m = -2; m <= 2; ++m) {
                        worldGenLevel.setBlock(blockPos.offset(q, p, m), this.sandstone, 2);
                    }
                }
            }

            if (worldGenLevel.enabledFeatures().contains(FeatureFlags.UPDATE_1_20)) {
                placeSandFloor(worldGenLevel, blockPos, featurePlaceContext.random());
            }

            worldGenLevel.setBlock(blockPos, this.water, 2);
            Iterator var7 = Direction.Plane.HORIZONTAL.iterator();

            while(var7.hasNext()) {
                Direction direction = (Direction)var7.next();
                worldGenLevel.setBlock(blockPos.relative(direction), this.water, 2);
            }

            for(p = -2; p <= 2; ++p) {
                for(q = -2; q <= 2; ++q) {
                    if (p == -2 || p == 2 || q == -2 || q == 2) {
                        worldGenLevel.setBlock(blockPos.offset(p, 1, q), this.sandstone, 2);
                    }
                }
            }

            worldGenLevel.setBlock(blockPos.offset(2, 1, 0), this.sandSlab, 2);
            worldGenLevel.setBlock(blockPos.offset(-2, 1, 0), this.sandSlab, 2);
            worldGenLevel.setBlock(blockPos.offset(0, 1, 2), this.sandSlab, 2);
            worldGenLevel.setBlock(blockPos.offset(0, 1, -2), this.sandSlab, 2);

            for(p = -1; p <= 1; ++p) {
                for(q = -1; q <= 1; ++q) {
                    if (p == 0 && q == 0) {
                        worldGenLevel.setBlock(blockPos.offset(p, 4, q), this.sandstone, 2);
                    } else {
                        worldGenLevel.setBlock(blockPos.offset(p, 4, q), this.sandSlab, 2);
                    }
                }
            }

            for(p = 1; p <= 3; ++p) {
                worldGenLevel.setBlock(blockPos.offset(-1, p, -1), this.sandstone, 2);
                worldGenLevel.setBlock(blockPos.offset(-1, p, 1), this.sandstone, 2);
                worldGenLevel.setBlock(blockPos.offset(1, p, -1), this.sandstone, 2);
                worldGenLevel.setBlock(blockPos.offset(1, p, 1), this.sandstone, 2);
            }

            return true;
        }
    }

    private static void placeSandFloor(WorldGenLevel worldGenLevel, BlockPos blockPos, RandomSource randomSource) {
        BlockPos blockPos2 = blockPos.offset(0, -1, 0);
        ObjectArrayList<BlockPos> objectArrayList = (ObjectArrayList)Util.make(new ObjectArrayList(), (objectArrayListx) -> {
            objectArrayListx.add(blockPos2.east());
            objectArrayListx.add(blockPos2.south());
            objectArrayListx.add(blockPos2.west());
            objectArrayListx.add(blockPos2.north());
        });
        Util.shuffle(objectArrayList, randomSource);
        MutableInt mutableInt = new MutableInt(randomSource.nextInt(2, 4));
        Stream.concat(Stream.of(blockPos2), objectArrayList.stream()).forEach((blockPosx) -> {
            if (mutableInt.getAndDecrement() > 0) {
                worldGenLevel.setBlock(blockPosx, Blocks.SUSPICIOUS_SAND.defaultBlockState(), 3);
                worldGenLevel.getBlockEntity(blockPosx, BlockEntityType.SUSPICIOUS_SAND).ifPresent((suspiciousSandBlockEntity) -> {
                    suspiciousSandBlockEntity.setLootTable(UpdateOneTwentyBuiltInLootTables.DESERT_WELL_ARCHAEOLOGY, blockPosx.asLong());
                });
            } else {
                worldGenLevel.setBlock(blockPosx, Blocks.SAND.defaultBlockState(), 3);
            }

        });
    }

    static {
        IS_SAND = BlockStatePredicate.forBlock(Blocks.SAND);
    }
}

