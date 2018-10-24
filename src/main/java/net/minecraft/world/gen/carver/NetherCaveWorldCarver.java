package net.minecraft.world.gen.carver;

import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.Dynamic;
import java.util.BitSet;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.Blocks;
import net.minecraft.fluid.Fluids;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.feature.ProbabilityFeatureConfiguration;

public class NetherCaveWorldCarver extends CaveWorldCarver {
    public NetherCaveWorldCarver(Function<Dynamic<?>, ? extends ProbabilityFeatureConfiguration> function) {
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
            Blocks.NETHERRACK
        );
        this.liquids = ImmutableSet.of(Fluids.LAVA, Fluids.WATER);
    }

    @Override
    public boolean m_14921591(BlockView blockView, Random random, int i, int j, ProbabilityFeatureConfiguration probabilityFeatureConfiguration) {
        return random.nextFloat() <= probabilityFeatureConfiguration.probability;
    }

    @Override
    public boolean m_51978137(
        WorldAccess worldAccess, Random random, int i, int j, int k, int l, BitSet bitSet, ProbabilityFeatureConfiguration probabilityFeatureConfiguration
    ) {
        int m = (this.getRange() * 2 - 1) * 16;
        int n = random.nextInt(random.nextInt(random.nextInt(10) + 1) + 1);

        for (int o = 0; o < n; o++) {
            double d = i * 16 + random.nextInt(16);
            double e = random.nextInt(128);
            double f = j * 16 + random.nextInt(16);
            int p = 1;
            if (random.nextInt(4) == 0) {
                double g = 0.5;
                float h = 1.0F + random.nextFloat() * 6.0F;
                this.carveRoom(worldAccess, random.nextLong(), k, l, d, e, f, h, 0.5, bitSet);
                p += random.nextInt(4);
            }

            for (int q = 0; q < p; q++) {
                float r = random.nextFloat() * (float) (Math.PI * 2);
                float s = (random.nextFloat() - 0.5F) * 2.0F / 8.0F;
                double t = 5.0;
                float u = (random.nextFloat() * 2.0F + random.nextFloat()) * 2.0F;
                int v = m - random.nextInt(m / 4);
                int w = 0;
                this.carveTunnel(worldAccess, random.nextLong(), k, l, d, e, f, u, r, s, 0, v, 5.0, bitSet);
            }
        }

        return true;
    }

    @Override
    protected boolean carve(WorldAccess worldAccess, long l, int i, int j, double d, double e, double f, double g, double h, BitSet bitSet) {
        double k = i * 16 + 8;
        double m = j * 16 + 8;
        if (!(d < k - 16.0 - g * 2.0) && !(f < m - 16.0 - g * 2.0) && !(d > k + 16.0 + g * 2.0) && !(f > m + 16.0 + g * 2.0)) {
            int n = Math.max(MathHelper.floor(d - g) - i * 16 - 1, 0);
            int o = Math.min(MathHelper.floor(d + g) - i * 16 + 1, 16);
            int p = Math.max(MathHelper.floor(e - h) - 1, 1);
            int q = Math.min(MathHelper.floor(e + h) + 1, 120);
            int r = Math.max(MathHelper.floor(f - g) - j * 16 - 1, 0);
            int s = Math.min(MathHelper.floor(f + g) - j * 16 + 1, 16);
            if (this.hasLiquid(worldAccess, i, j, n, o, p, q, r, s)) {
                return false;
            }

            if (n <= o && p <= q && r <= s) {
                boolean bl = false;

                for (int t = n; t < o; t++) {
                    int u = t + i * 16;
                    double v = (u + 0.5 - d) / g;

                    for (int w = r; w < s; w++) {
                        int x = w + j * 16;
                        double y = (x + 0.5 - f) / g;

                        for (int z = q; z > p; z--) {
                            double ab = (z - 1 + 0.5 - e) / h;
                            if (ab > -0.7 && v * v + ab * ab + y * y < 1.0) {
                                int bb = t | w << 4 | z << 8;
                                if (!bitSet.get(bb)) {
                                    bitSet.set(bb);
                                    if (this.canReplace(worldAccess.getBlockState(new BlockPos(u, z, x)))) {
                                        if (z <= 31) {
                                            worldAccess.setBlockState(new BlockPos(u, z, x), LAVA.getLegacyBlockState(), 2);
                                        } else {
                                            worldAccess.setBlockState(new BlockPos(u, z, x), CAVE_AIR, 2);
                                        }

                                        bl = true;
                                    }
                                }
                            }
                        }
                    }
                }

                return bl;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }
}

