package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.ModifiableTestableWorld;

public abstract class BranchedTreeFeature<T extends BranchedTreeFeatureConfig> extends AbstractTreeFeature<T> {
    public BranchedTreeFeature(Function<Dynamic<?>, ? extends T> function) {
        super(function);
    }

    public Optional<BlockPos> findPositionToGenerate(
        ModifiableTestableWorld world, int trunkHeight, int baseHeight, BlockPos pos, BranchedTreeFeatureConfig config
    ) {
        BlockPos blockPos;
        if (!config.skipFluidCheck) {
            int i = world.getTopPosition(Heightmap.Type.OCEAN_FLOOR, pos).getY();
            int j = world.getTopPosition(Heightmap.Type.WORLD_SURFACE, pos).getY();
            blockPos = new BlockPos(pos.getX(), i, pos.getZ());
            if (j - i > config.maxFluidDepth) {
                return Optional.empty();
            }
        } else {
            blockPos = pos;
        }

        if (blockPos.getY() >= 1 && blockPos.getY() + trunkHeight + 1 <= 256) {
            for (int k = 0; k <= trunkHeight + 1; k++) {
                int l = config.foliagePlacer.getRadiusForPlacement(trunkHeight, baseHeight, k);
                BlockPos.Mutable mutable = new BlockPos.Mutable();

                for (int m = -l; m <= l; m++) {
                    int n = -l;

                    while (n <= l) {
                        if (k + blockPos.getY() >= 0 && k + blockPos.getY() < 256) {
                            mutable.set(m + blockPos.getX(), k + blockPos.getY(), n + blockPos.getZ());
                            if (canTreeReplace(world, mutable) && (config.noVines || !isVine(world, mutable))) {
                                n++;
                                continue;
                            }

                            return Optional.empty();
                        }

                        return Optional.empty();
                    }
                }
            }

            return isDirtOrGrass(world, blockPos.down()) && blockPos.getY() < 256 - trunkHeight - 1 ? Optional.of(blockPos) : Optional.empty();
        } else {
            return Optional.empty();
        }
    }
}

