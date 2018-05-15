package net.minecraft.world.gen.feature;

import java.util.BitSet;
import java.util.Random;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;

public class VeinFeature extends Feature<VeinConfiguration> {
    public boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        VeinConfiguration veinConfiguration
    ) {
        float f = random.nextFloat() * (float) Math.PI;
        int i = veinConfiguration.size / 8;
        int j = MathHelper.ceil((veinConfiguration.size / 16.0F * 2.0F + 1.0F) / 2.0F);
        double d = blockPos.getX() + MathHelper.sin(f) * i;
        double e = blockPos.getX() - MathHelper.sin(f) * i;
        double g = blockPos.getZ() + MathHelper.cos(f) * i;
        double h = blockPos.getZ() - MathHelper.cos(f) * i;
        int k = 2;
        double l = blockPos.getY() + random.nextInt(3) - 2;
        double m = blockPos.getY() + random.nextInt(3) - 2;
        int n = blockPos.getX() - i - j;
        int o = blockPos.getY() - 2 - j;
        int p = blockPos.getZ() - i - j;
        int q = 2 * (i + j);
        int r = 2 * (2 + j);

        for (int s = n; s <= n + q; s++) {
            for (int t = p; t <= p + q; t++) {
                if (o <= worldAccess.getHeight(HeightMap.Type.OCEAN_FLOOR_WORLDGEN, s, t)) {
                    return this.placeVein(worldAccess, random, blockPos, veinConfiguration, d, e, g, h, l, m, n, o, p, q, r);
                }
            }
        }

        return false;
    }

    protected boolean placeVein(
        WorldAccess worldAccess,
        Random random,
        BlockPos blockPos,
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

        for (int p = 0; p < veinConfiguration.size; p++) {
            float q = (float)p / veinConfiguration.size;
            double r = d + (e - d) * q;
            double s = h + (i - h) * q;
            double t = f + (g - f) * q;
            double u = random.nextDouble() * veinConfiguration.size / 16.0;
            double v = ((MathHelper.sin((float) Math.PI * q) + 1.0F) * u + 1.0) / 2.0;
            int w = Math.max(MathHelper.floor(r - v), j);
            int x = Math.max(MathHelper.floor(s - v), k);
            int y = Math.max(MathHelper.floor(t - v), l);
            int z = Math.max(MathHelper.floor(r + v), w);
            int ab = Math.max(MathHelper.floor(s + v), x);
            int bb = Math.max(MathHelper.floor(t + v), y);

            for (int cb = w; cb <= z; cb++) {
                double db = (cb + 0.5 - r) / v;
                if (db * db < 1.0) {
                    for (int eb = x; eb <= ab; eb++) {
                        double fb = (eb + 0.5 - s) / v;
                        if (db * db + fb * fb < 1.0) {
                            for (int gb = y; gb <= bb; gb++) {
                                double hb = (gb + 0.5 - t) / v;
                                if (db * db + fb * fb + hb * hb < 1.0) {
                                    int ib = cb - j + (eb - k) * m + (gb - l) * m * n;
                                    if (!bitSet.get(ib)) {
                                        bitSet.set(ib);
                                        mutable.set(cb, eb, gb);
                                        if (veinConfiguration.replaceable.test(worldAccess.getBlockState(mutable))) {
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

        return o > 0;
    }
}

