package net.minecraft.world.level.levelgen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelSimulatedRW;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.configurations.SmallTreeConfiguration;

public abstract class AbstractSmallTreeFeature<T extends SmallTreeConfiguration> extends AbstractTreeFeature<T> {
    public AbstractSmallTreeFeature(Function<Dynamic<?>, ? extends T> function) {
        super(function);
    }

    public Optional<BlockPos> getProjectedOrigin(
        LevelSimulatedRW levelSimulatedRW, int i, int j, BlockPos blockPos, SmallTreeConfiguration smallTreeConfiguration
    ) {
        BlockPos blockPos2;
        if (!smallTreeConfiguration.fromSapling) {
            int k = levelSimulatedRW.getHeightmapPos(Heightmap.Types.OCEAN_FLOOR, blockPos).getY();
            int l = levelSimulatedRW.getHeightmapPos(Heightmap.Types.WORLD_SURFACE, blockPos).getY();
            blockPos2 = new BlockPos(blockPos.getX(), k, blockPos.getZ());
            if (l - k > smallTreeConfiguration.maxWaterDepth) {
                return Optional.empty();
            }
        } else {
            blockPos2 = blockPos;
        }

        if (blockPos2.getY() >= 1 && blockPos2.getY() + i + 1 <= 256) {
            for (int m = 0; m <= i + 1; m++) {
                int n = smallTreeConfiguration.foliagePlacer.getTreeRadiusForHeight(i, j, m);
                BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

                for (int o = -n; o <= n; o++) {
                    int p = -n;

                    while (p <= n) {
                        if (m + blockPos2.getY() >= 0 && m + blockPos2.getY() < 256) {
                            mutableBlockPos.set(o + blockPos2.getX(), m + blockPos2.getY(), p + blockPos2.getZ());
                            if (isFree(levelSimulatedRW, mutableBlockPos) && (smallTreeConfiguration.ignoreVines || !isVine(levelSimulatedRW, mutableBlockPos))
                                )
                             {
                                p++;
                                continue;
                            }

                            return Optional.empty();
                        }

                        return Optional.empty();
                    }
                }
            }

            return isGrassOrDirtOrFarmland(levelSimulatedRW, blockPos2.below()) && blockPos2.getY() < 256 - i - 1 ? Optional.of(blockPos2) : Optional.empty();
        } else {
            return Optional.empty();
        }
    }
}

