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

    public Optional<BlockPos> getProjectedOrigin(LevelSimulatedRW levelSimulatedRW, int i, int j, BlockPos blockPos, SmallTreeConfiguration smallTreeConfiguration) {
        BlockPos blockPos3;
        int m;
        int n;
        if (!smallTreeConfiguration.fromSapling) {
            m = levelSimulatedRW.getHeightmapPos(Heightmap.Types.OCEAN_FLOOR, blockPos).getY();
            n = levelSimulatedRW.getHeightmapPos(Heightmap.Types.WORLD_SURFACE, blockPos).getY();
            blockPos3 = new BlockPos(blockPos.getX(), m, blockPos.getZ());
            if (n - m > smallTreeConfiguration.maxWaterDepth) {
                return Optional.empty();
            }
        } else {
            blockPos3 = blockPos;
        }

        if (blockPos3.getY() >= 1 && blockPos3.getY() + i + 1 <= 256) {
            for(m = 0; m <= i + 1; ++m) {
                n = smallTreeConfiguration.foliagePlacer.getTreeRadiusForHeight(i, j, m);
                BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

                for(int o = -n; o <= n; ++o) {
                    int p = -n;

                    while(p <= n) {
                        if (m + blockPos3.getY() >= 0 && m + blockPos3.getY() < 256) {
                            mutableBlockPos.set(o + blockPos3.getX(), m + blockPos3.getY(), p + blockPos3.getZ());
                            if (isFree(levelSimulatedRW, mutableBlockPos) && (smallTreeConfiguration.ignoreVines || !isVine(levelSimulatedRW, mutableBlockPos))) {
                                ++p;
                                continue;
                            }

                            return Optional.empty();
                        }

                        return Optional.empty();
                    }
                }
            }

            if (isGrassOrDirtOrFarmland(levelSimulatedRW, blockPos3.below()) && blockPos3.getY() < 256 - i - 1) {
                return Optional.of(blockPos3);
            } else {
                return Optional.empty();
            }
        } else {
            return Optional.empty();
        }
    }
}

