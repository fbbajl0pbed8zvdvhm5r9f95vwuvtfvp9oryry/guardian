package net.minecraft.world.gen.feature;

import java.util.BitSet;
import java.util.Random;
import net.minecraft.class_3798;
import net.minecraft.class_3804;
import net.minecraft.class_3844;
import net.minecraft.class_3875;
import net.minecraft.server.world.ChunkGenerator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.IWorld;

public class OreFeature extends class_3844<class_3875> {
    public boolean method_17392(IWorld iWorld, ChunkGenerator<? extends class_3798> chunkGenerator, Random random, BlockPos blockPos, class_3875 lvt5) {
        float f = random.nextFloat() * (float) Math.PI;
        float g = lvt5.field_19228 / 8.0F;
        int i = MathHelper.ceil((lvt5.field_19228 / 16.0F * 2.0F + 1.0F) / 2.0F);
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
                if (o <= iWorld.method_16372(class_3804.class_3805.OCEAN_FLOOR_WG, s, t)) {
                    return this.method_17393(iWorld, random, lvt5, d, e, h, j, l, m, n, o, p, q, r);
                }
            }
        }

        return false;
    }

    protected boolean method_17393(
        IWorld iWorld, Random random, class_3875 lvt3, double d, double e, double f, double g, double h, double i, int j, int k, int l, int m, int n
    ) {
        int o = 0;
        BitSet bitSet = new BitSet(m * n * m);
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        double[] ds = new double[lvt3.field_19228 * 4];

        for (int p = 0; p < lvt3.field_19228; p++) {
            float q = (float)p / lvt3.field_19228;
            double r = d + (e - d) * q;
            double s = h + (i - h) * q;
            double t = f + (g - f) * q;
            double u = random.nextDouble() * lvt3.field_19228 / 16.0;
            double v = ((MathHelper.sin((float) Math.PI * q) + 1.0F) * u + 1.0) / 2.0;
            ds[p * 4 + 0] = r;
            ds[p * 4 + 1] = s;
            ds[p * 4 + 2] = t;
            ds[p * 4 + 3] = v;
        }

        for (int w = 0; w < lvt3.field_19228 - 1; w++) {
            if (!(ds[w * 4 + 3] <= 0.0)) {
                for (int x = w + 1; x < lvt3.field_19228; x++) {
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

        for (int cb = 0; cb < lvt3.field_19228; cb++) {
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
                                            mutable.setPosition(nb, pb, rb);
                                            if (lvt3.field_19227.test(iWorld.getBlockState(mutable))) {
                                                iWorld.setBlockState(mutable, lvt3.field_19229, 2);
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

