package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.predicate.BlockStatePredicate;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;

public class DesertWellFeature extends Feature<FlowerConfiguration> {
    private static final BlockStatePredicate REPLACEABLE = BlockStatePredicate.of(Blocks.SAND);
    private final BlockState base = Blocks.SANDSTONE_SLAB.defaultState();
    private final BlockState slab = Blocks.SANDSTONE.defaultState();
    private final BlockState liquid = Blocks.WATER.defaultState();

    public DesertWellFeature(Function<Dynamic<?>, ? extends FlowerConfiguration> function) {
        super(function);
    }

    public boolean place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        FlowerConfiguration flowerConfiguration
    ) {
        blockPos = blockPos.up();

        while (worldAccess.isAir(blockPos) && blockPos.getY() > 2) {
            blockPos = blockPos.down();
        }

        if (!REPLACEABLE.test(worldAccess.getBlockState(blockPos))) {
            return false;
        }

        for (int i = -2; i <= 2; i++) {
            for (int j = -2; j <= 2; j++) {
                if (worldAccess.isAir(blockPos.add(i, -1, j)) && worldAccess.isAir(blockPos.add(i, -2, j))) {
                    return false;
                }
            }
        }

        for (int k = -1; k <= 0; k++) {
            for (int l = -2; l <= 2; l++) {
                for (int m = -2; m <= 2; m++) {
                    worldAccess.setBlockState(blockPos.add(l, k, m), this.slab, 2);
                }
            }
        }

        worldAccess.setBlockState(blockPos, this.liquid, 2);

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            worldAccess.setBlockState(blockPos.offset(direction), this.liquid, 2);
        }

        for (int n = -2; n <= 2; n++) {
            for (int o = -2; o <= 2; o++) {
                if (n == -2 || n == 2 || o == -2 || o == 2) {
                    worldAccess.setBlockState(blockPos.add(n, 1, o), this.slab, 2);
                }
            }
        }

        worldAccess.setBlockState(blockPos.add(2, 1, 0), this.base, 2);
        worldAccess.setBlockState(blockPos.add(-2, 1, 0), this.base, 2);
        worldAccess.setBlockState(blockPos.add(0, 1, 2), this.base, 2);
        worldAccess.setBlockState(blockPos.add(0, 1, -2), this.base, 2);

        for (int p = -1; p <= 1; p++) {
            for (int q = -1; q <= 1; q++) {
                if (p == 0 && q == 0) {
                    worldAccess.setBlockState(blockPos.add(p, 4, q), this.slab, 2);
                } else {
                    worldAccess.setBlockState(blockPos.add(p, 4, q), this.base, 2);
                }
            }
        }

        for (int r = 1; r <= 3; r++) {
            worldAccess.setBlockState(blockPos.add(-1, r, -1), this.slab, 2);
            worldAccess.setBlockState(blockPos.add(-1, r, 1), this.slab, 2);
            worldAccess.setBlockState(blockPos.add(1, r, -1), this.slab, 2);
            worldAccess.setBlockState(blockPos.add(1, r, 1), this.slab, 2);
        }

        return true;
    }
}

