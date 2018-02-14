package net.minecraft.world.gen.carver;

import com.google.common.collect.Sets;
import java.util.BitSet;
import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldAccess;

public class NetherCaveWorldCarver extends CaveWorldCarver {
    public NetherCaveWorldCarver() {
        this.replaceable = Sets.newHashSet(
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
        this.liquids = Sets.newHashSet(Blocks.FLOWING_LAVA, Blocks.LAVA);
    }

    @Override
    protected float m_64395731() {
        return 0.2F;
    }

    @Override
    public boolean m_51978137(WorldAccess worldAccess, Random random, int i, int j, int k, int l, BitSet bitSet) {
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
                this.carveRoom(worldAccess, k, l, d, e, f, h, 0.5, bitSet);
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
    protected boolean carve(WorldAccess worldAccess, int i, int j, double d, double e, double f, double g, double h, BitSet bitSet) {
        double k = i * 16 + 8;
        double l = j * 16 + 8;
        if (!(d < k - 16.0 - g * 2.0) && !(f < l - 16.0 - g * 2.0) && !(d > k + 16.0 + g * 2.0) && !(f > l + 16.0 + g * 2.0)) {
            int m = Math.max(MathHelper.floor(d - g) - i * 16 - 1, 0);
            int n = Math.min(MathHelper.floor(d + g) - i * 16 + 1, 16);
            int o = Math.max(MathHelper.floor(e - h) - 1, 1);
            int p = Math.min(MathHelper.floor(e + h) + 1, 120);
            int q = Math.max(MathHelper.floor(f - g) - j * 16 - 1, 0);
            int r = Math.min(MathHelper.floor(f + g) - j * 16 + 1, 16);
            if (this.hasLiquid(worldAccess, i, j, m, n, o, p, q, r)) {
                return false;
            }

            if (m <= n && o <= p && q <= r) {
                boolean bl = false;

                for (int s = m; s < n; s++) {
                    int t = s + i * 16;
                    double u = (t + 0.5 - d) / g;

                    for (int v = q; v < r; v++) {
                        int w = v + j * 16;
                        double x = (w + 0.5 - f) / g;

                        for (int y = p; y > o; y--) {
                            double z = (y - 1 + 0.5 - e) / h;
                            if (z > -0.7 && u * u + z * z + x * x < 1.0) {
                                int ab = s | v << 4 | y << 8;
                                if (!bitSet.get(ab)) {
                                    bitSet.set(ab);
                                    if (this.canReplace(worldAccess.getBlockState(new BlockPos(t, y, w)))) {
                                        if (y < 11) {
                                            worldAccess.setBlockState(new BlockPos(t, y, w), LAVA, 2);
                                        } else {
                                            worldAccess.setBlockState(new BlockPos(t, y, w), CAVE_AIR, 2);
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

