package net.minecraft.world.level.levelgen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Iterator;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.StructureFeatureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.predicate.BlockStatePredicate;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class DesertWellFeature extends Feature<NoneFeatureConfiguration> {
    private static final BlockStatePredicate IS_SAND;
    private final BlockState sandSlab;
    private final BlockState sandstone;
    private final BlockState water;

    public DesertWellFeature(Function<Dynamic<?>, ? extends NoneFeatureConfiguration> function) {
        super(function);
        this.sandSlab = Blocks.SANDSTONE_SLAB.defaultBlockState();
        this.sandstone = Blocks.SANDSTONE.defaultBlockState();
        this.water = Blocks.WATER.defaultBlockState();
    }

    public boolean place(WorldGenLevel worldGenLevel, StructureFeatureManager structureFeatureManager, ChunkGenerator chunkGenerator, Random random, BlockPos blockPos, NoneFeatureConfiguration noneFeatureConfiguration) {
        for(blockPos = blockPos.above(); worldGenLevel.isEmptyBlock(blockPos) && blockPos.getY() > 2; blockPos = blockPos.below()) {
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

            worldGenLevel.setBlock(blockPos, this.water, 2);
            Iterator var10 = Direction.Plane.HORIZONTAL.iterator();

            while(var10.hasNext()) {
                Direction direction = (Direction)var10.next();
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

    static {
        IS_SAND = BlockStatePredicate.forBlock(Blocks.SAND);
    }
}

