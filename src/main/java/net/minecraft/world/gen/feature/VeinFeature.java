package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.BitSet;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;

public class VeinFeature extends Feature<VeinConfiguration> {
    public VeinFeature(Function<Dynamic<?>, ? extends VeinConfiguration> function) {
        super(function);
    }

    public boolean place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        VeinConfiguration veinConfiguration
    ) {
        float f = random.nextFloat() * (float) Math.PI;
        float g = veinConfiguration.size / 8.0F;
        int i = MathHelper.ceil((veinConfiguration.size / 16.0F * 2.0F + 1.0F) / 2.0F);
        double d = blockPos.getX() + MathHelper.sin(f) * g;
        double e = blockPos.getX() - MathHelper.sin(f) * g;
        double h = blockPos.getZ() + MathHelper.cos(f) * g;
        double j = blockPos.getZ() - MathHelper.cos(f) * g;
        int k = 2;
        double l = blockPos.getY() + random.nextInt(3) - 2;
        double m = blockPos.getY() + random.nextInt(3) - 2;
        int n = blockPos.getX() - MathHelper.ceil(g) - i;
        int o = blockPos.getY() - 2 - i;
        int p = blockPos.getZ() - MathHelper.ceil(g) - i;
        int q = 2 * (MathHelper.ceil(g) + i);
        int r = 2 * (2 + i);

        for (int s = n; s <= n + q; s++) {
            for (int t = p; t <= p + q; t++) {
                if (o <= worldAccess.getHeight(HeightMap.Type.OCEAN_FLOOR_WORLDGEN, s, t)) {
                    return this.placeVein(worldAccess, random, veinConfiguration, d, e, h, j, l, m, n, o, p, q, r);
                }
            }
        }

        return false;
    }

    protected boolean placeVein(
        WorldAccess worldAccess,
        Random random,
        VeinConfiguration veinConfiguration,
        double d,
        double e,
        double f,
        double g,
        double h,
        double i,
        int j,
        int k,
        int l,
        int m,
        int n
    ) {
        int o = 0;
        BitSet bitSet = new BitSet(m * n * m);
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        double[] ds = new double[veinConfiguration.size * 4];

        for (int p = 0; p < veinConfiguration.size; p++) {
            float q = (float)p / veinConfiguration.size;
            double r = MathHelper.m_23874002(q, d, e);
            double s = MathHelper.m_23874002(q, h, i);
            double t = MathHelper.m_23874002(q, f, g);
            double u = random.nextDouble() * veinConfiguration.size / 16.0;
            double v = ((MathHelper.sin((float) Math.PI * q) + 1.0F) * u + 1.0) / 2.0;
            ds[p * 4 + 0] = r;
            ds[p * 4 + 1] = s;
            ds[p * 4 + 2] = t;
            ds[p * 4 + 3] = v;
        }

        for (int w = 0; w < veinConfiguration.size - 1; w++) {
            if (!(ds[w * 4 + 3] <= 0.0)) {
                for (int x = w + 1; x < veinConfiguration.size; x++) {
                    if (!(ds[x * 4 + 3] <= 0.0)) {
                        double y = ds[w * 4 + 0] - ds[x * 4 + 0];
                        double z = ds[w * 4 + 1] - ds[x * 4 + 1];
                        double ab = ds[w * 4 + 2] - ds[x * 4 + 2];
                        double bb = ds[w * 4 + 3] - ds[x * 4 + 3];
                        if (bb * bb > y * y + z * z + ab * ab) {
                            if (bb > 0.0) {
                                ds[x * 4 + 3] = -1.0;
                            } else {
                                ds[w * 4 + 3] = -1.0;
                            }
                        }
                    }
                }
            }
        }

        for (int cb = 0; cb < veinConfiguration.size; cb++) {
            double db = ds[cb * 4 + 3];
            if (!(db < 0.0)) {
                double eb = ds[cb * 4 + 0];
                double fb = ds[cb * 4 + 1];
                double gb = ds[cb * 4 + 2];
                int hb = Math.max(MathHelper.floor(eb - db), j);
                int ib = Math.max(MathHelper.floor(fb - db), k);
                int jb = Math.max(MathHelper.floor(gb - db), l);
                int kb = Math.max(MathHelper.floor(eb + db), hb);
                int lb = Math.max(MathHelper.floor(fb + db), ib);
                int mb = Math.max(MathHelper.floor(gb + db), jb);

                for (int nb = hb; nb <= kb; nb++) {
                    double ob = (nb + 0.5 - eb) / db;
                    if (ob * ob < 1.0) {
                        for (int pb = ib; pb <= lb; pb++) {
                            double qb = (pb + 0.5 - fb) / db;
                            if (ob * ob + qb * qb < 1.0) {
                                for (int rb = jb; rb <= mb; rb++) {
                                    double sb = (rb + 0.5 - gb) / db;
                                    if (ob * ob + qb * qb + sb * sb < 1.0) {
                                        int tb = nb - j + (pb - k) * m + (rb - l) * m * n;
                                        if (!bitSet.get(tb)) {
                                            bitSet.set(tb);
                                            mutable.set(nb, pb, rb);
                                            if (veinConfiguration.replaceable.m_19439186().test(worldAccess.getBlockState(mutable))) {
                                                worldAccess.setBlockState(mutable, veinConfiguration.state, 2);
                                                o++;
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        return o > 0;
    }
}

