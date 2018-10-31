package net.minecraft.world.gen.carver;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.Dynamic;
import java.util.BitSet;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.feature.ProbabilityFeatureConfiguration;

public class UnderwaterCaveWorldCarver extends CaveWorldCarver {
    public UnderwaterCaveWorldCarver(Function<Dynamic<?>, ? extends ProbabilityFeatureConfiguration> function) {
        super(function);
        this.replaceable = ImmutableSet.of(
            Blocks.STONE,
            Blocks.GRANITE,
            Blocks.DIORITE,
            Blocks.ANDESITE,
            Blocks.DIRT,
            Blocks.COARSE_DIRT,
            Blocks.PODZOL,
            Blocks.GRASS_BLOCK,
            Blocks.HARDENED_CLAY,
            Blocks.WHITE_TERRACOTTA,
            Blocks.ORANGE_TERRACOTTA,
            Blocks.MAGENTA_TERRACOTTA,
            Blocks.LIGHT_BLUE_TERRACOTTA,
            Blocks.YELLOW_TERRACOTTA,
            Blocks.LIME_TERRACOTTA,
            Blocks.PINK_TERRACOTTA,
            Blocks.GRAY_TERRACOTTA,
            Blocks.LIGHT_GRAY_TERRACOTTA,
            Blocks.CYAN_TERRACOTTA,
            Blocks.PURPLE_TERRACOTTA,
            Blocks.BLUE_TERRACOTTA,
            Blocks.BROWN_TERRACOTTA,
            Blocks.GREEN_TERRACOTTA,
            Blocks.RED_TERRACOTTA,
            Blocks.BLACK_TERRACOTTA,
            Blocks.SANDSTONE,
            Blocks.RED_SANDSTONE,
            Blocks.MYCELIUM,
            Blocks.SNOW_LAYER,
            Blocks.SAND,
            Blocks.GRAVEL,
            Blocks.WATER,
            Blocks.LAVA,
            Blocks.OBSIDIAN,
            Blocks.AIR,
            Blocks.CAVE_AIR,
            Blocks.PACKED_ICE
        );
    }

    @Override
    public boolean m_14921591(BlockView blockView, Random random, int i, int j, ProbabilityFeatureConfiguration probabilityFeatureConfiguration) {
        return random.nextFloat() <= probabilityFeatureConfiguration.probability;
    }

    @Override
    protected boolean carve(WorldAccess worldAccess, long l, int i, int j, double d, double e, double f, double g, double h, BitSet bitSet) {
        Random random = new Random(l + i + j);
        double k = i * 16 + 8;
        double m = j * 16 + 8;
        if (!(d < k - 16.0 - g * 2.0) && !(f < m - 16.0 - g * 2.0) && !(d > k + 16.0 + g * 2.0) && !(f > m + 16.0 + g * 2.0)) {
            int n = Math.max(MathHelper.floor(d - g) - i * 16 - 1, 0);
            int o = Math.min(MathHelper.floor(d + g) - i * 16 + 1, 16);
            int p = Math.max(MathHelper.floor(e - h) - 1, 1);
            int q = Math.min(MathHelper.floor(e + h) + 1, 248);
            int r = Math.max(MathHelper.floor(f - g) - j * 16 - 1, 0);
            int s = Math.min(MathHelper.floor(f + g) - j * 16 + 1, 16);
            boolean bl = false;
            BlockPos.Mutable mutable = new BlockPos.Mutable();

            for (int t = n; t < o; t++) {
                int u = t + i * 16;
                double v = (u + 0.5 - d) / g;

                for (int w = r; w < s; w++) {
                    int x = w + j * 16;
                    double y = (x + 0.5 - f) / g;
                    if (!(v * v + y * y >= 1.0)) {
                        for (int z = q; z > p; z--) {
                            double ab = (z - 0.5 - e) / h;
                            if (!(ab <= -0.7) && !(v * v + ab * ab + y * y >= 1.0)) {
                                bl |= m_77296065(this, worldAccess, i, j, bitSet, random, mutable, t, u, w, x, z);
                            }
                        }
                    }
                }
            }

            return bl;
        } else {
            return false;
        }
    }

    protected static boolean m_77296065(
        AbstractWorldCarver<?> abstractWorldCarver,
        WorldAccess worldAccess,
        int i,
        int j,
        BitSet bitSet,
        Random random,
        BlockPos.Mutable mutable,
        int k,
        int l,
        int m,
        int n,
        int o
    ) {
        if (o >= worldAccess.getSeaLevel()) {
            return false;
        }

        int p = k | m << 4 | o << 8;
        if (bitSet.get(p)) {
            return false;
        }

        bitSet.set(p);
        mutable.set(l, o, n);
        BlockState blockState = worldAccess.getBlockState(mutable);
        if (!abstractWorldCarver.canReplace(blockState)) {
            return false;
        }

        if (o == 10) {
            float f = random.nextFloat();
            if (f < 0.25) {
                worldAccess.setBlockState(mutable, Blocks.MAGMA.defaultState(), 2);
                worldAccess.getBlockTicks().scheduleTick(mutable, Blocks.MAGMA, 0);
            } else {
                worldAccess.setBlockState(mutable, Blocks.OBSIDIAN.defaultState(), 2);
            }

            return true;
        } else {
            if (o < 10) {
                worldAccess.setBlockState(mutable, Blocks.LAVA.defaultState(), 2);
                return false;
            }

            boolean bl = false;

            for (Direction direction : Direction.Plane.HORIZONTAL) {
                int q = l + direction.getOffsetX();
                int r = n + direction.getOffsetZ();
                if (q >> 4 != i || r >> 4 != j || worldAccess.getBlockState(mutable.set(q, o, r)).isAir()) {
                    worldAccess.setBlockState(mutable, WATER.getLegacyBlockState(), 2);
                    worldAccess.getFluidTicks().scheduleTick(mutable, WATER.getFluid(), 0);
                    bl = true;
                    break;
                }
            }

            mutable.set(l, o, n);
            if (!bl) {
                worldAccess.setBlockState(mutable, WATER.getLegacyBlockState(), 2);
                return true;
            } else {
                return true;
            }
        }
    }
}

