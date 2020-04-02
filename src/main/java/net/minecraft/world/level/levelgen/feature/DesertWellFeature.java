package net.minecraft.world.level.levelgen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.StructureFeatureManager;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.predicate.BlockStatePredicate;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.ChunkGeneratorSettings;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class DesertWellFeature extends Feature<NoneFeatureConfiguration> {
    private static final BlockStatePredicate IS_SAND = BlockStatePredicate.forBlock(Blocks.SAND);
    private final BlockState sandSlab = Blocks.SANDSTONE_SLAB.defaultBlockState();
    private final BlockState sandstone = Blocks.SANDSTONE.defaultBlockState();
    private final BlockState water = Blocks.WATER.defaultBlockState();

    public DesertWellFeature(Function<Dynamic<?>, ? extends NoneFeatureConfiguration> function) {
        super(function);
    }

    public boolean place(
        LevelAccessor levelAccessor,
        StructureFeatureManager structureFeatureManager,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        NoneFeatureConfiguration noneFeatureConfiguration
    ) {
        blockPos = blockPos.above();

        while (levelAccessor.isEmptyBlock(blockPos) && blockPos.getY() > 2) {
            blockPos = blockPos.below();
        }

        if (!IS_SAND.test(levelAccessor.getBlockState(blockPos))) {
            return false;
        }

        for (int i = -2; i <= 2; i++) {
            for (int j = -2; j <= 2; j++) {
                if (levelAccessor.isEmptyBlock(blockPos.offset(i, -1, j)) && levelAccessor.isEmptyBlock(blockPos.offset(i, -2, j))) {
                    return false;
                }
            }
        }

        for (int k = -1; k <= 0; k++) {
            for (int l = -2; l <= 2; l++) {
                for (int m = -2; m <= 2; m++) {
                    levelAccessor.setBlock(blockPos.offset(l, k, m), this.sandstone, 2);
                }
            }
        }

        levelAccessor.setBlock(blockPos, this.water, 2);

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            levelAccessor.setBlock(blockPos.relative(direction), this.water, 2);
        }

        for (int n = -2; n <= 2; n++) {
            for (int o = -2; o <= 2; o++) {
                if (n == -2 || n == 2 || o == -2 || o == 2) {
                    levelAccessor.setBlock(blockPos.offset(n, 1, o), this.sandstone, 2);
                }
            }
        }

        levelAccessor.setBlock(blockPos.offset(2, 1, 0), this.sandSlab, 2);
        levelAccessor.setBlock(blockPos.offset(-2, 1, 0), this.sandSlab, 2);
        levelAccessor.setBlock(blockPos.offset(0, 1, 2), this.sandSlab, 2);
        levelAccessor.setBlock(blockPos.offset(0, 1, -2), this.sandSlab, 2);

        for (int p = -1; p <= 1; p++) {
            for (int q = -1; q <= 1; q++) {
                if (p == 0 && q == 0) {
                    levelAccessor.setBlock(blockPos.offset(p, 4, q), this.sandstone, 2);
                } else {
                    levelAccessor.setBlock(blockPos.offset(p, 4, q), this.sandSlab, 2);
                }
            }
        }

        for (int r = 1; r <= 3; r++) {
            levelAccessor.setBlock(blockPos.offset(-1, r, -1), this.sandstone, 2);
            levelAccessor.setBlock(blockPos.offset(-1, r, 1), this.sandstone, 2);
            levelAccessor.setBlock(blockPos.offset(1, r, -1), this.sandstone, 2);
            levelAccessor.setBlock(blockPos.offset(1, r, 1), this.sandstone, 2);
        }

        return true;
    }
}

