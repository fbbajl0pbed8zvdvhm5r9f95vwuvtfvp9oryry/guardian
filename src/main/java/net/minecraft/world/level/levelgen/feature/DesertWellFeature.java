package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import java.util.Iterator;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.predicate.BlockStatePredicate;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

public class DesertWellFeature extends Feature<NoneFeatureConfiguration> {
    private static final BlockStatePredicate IS_SAND;
    private final BlockState sand;
    private final BlockState sandSlab;
    private final BlockState sandstone;
    private final BlockState water;

    public DesertWellFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
        this.sand = Blocks.SAND.defaultBlockState();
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
            int k;
            int p;
            for(k = -2; k <= 2; ++k) {
                for(p = -2; p <= 2; ++p) {
                    if (worldGenLevel.isEmptyBlock(blockPos.offset(k, -1, p)) && worldGenLevel.isEmptyBlock(blockPos.offset(k, -2, p))) {
                        return false;
                    }
                }
            }

            int q;
            for(k = -2; k <= 0; ++k) {
                for(p = -2; p <= 2; ++p) {
                    for(q = -2; q <= 2; ++q) {
                        worldGenLevel.setBlock(blockPos.offset(p, k, q), this.sandstone, 2);
                    }
                }
            }

            worldGenLevel.setBlock(blockPos, this.water, 2);
            Iterator var8 = Direction.Plane.HORIZONTAL.iterator();

            while(var8.hasNext()) {
                Direction direction = (Direction)var8.next();
                worldGenLevel.setBlock(blockPos.relative(direction), this.water, 2);
            }

            BlockPos blockPos2 = blockPos.below();
            worldGenLevel.setBlock(blockPos2, this.sand, 2);
            Iterator var11 = Direction.Plane.HORIZONTAL.iterator();

            while(var11.hasNext()) {
                Direction direction2 = (Direction)var11.next();
                worldGenLevel.setBlock(blockPos2.relative(direction2), this.sand, 2);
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

            List<BlockPos> list = List.of(blockPos, blockPos.east(), blockPos.south(), blockPos.west(), blockPos.north());
            RandomSource randomSource = featurePlaceContext.random();
            placeSusSand(worldGenLevel, ((BlockPos)Util.getRandom(list, randomSource)).below(1));
            placeSusSand(worldGenLevel, ((BlockPos)Util.getRandom(list, randomSource)).below(2));
            return true;
        }
    }

    private static void placeSusSand(WorldGenLevel worldGenLevel, BlockPos blockPos) {
        worldGenLevel.setBlock(blockPos, Blocks.SUSPICIOUS_SAND.defaultBlockState(), 3);
        worldGenLevel.getBlockEntity(blockPos, BlockEntityType.BRUSHABLE_BLOCK).ifPresent((brushableBlockEntity) -> {
            brushableBlockEntity.setLootTable(BuiltInLootTables.DESERT_WELL_ARCHAEOLOGY, blockPos.asLong());
        });
    }

    static {
        IS_SAND = BlockStatePredicate.forBlock(Blocks.SAND);
    }
}

