package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.BitSet;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Heightmap;
import net.minecraft.world.IWorld;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.ChunkGeneratorConfig;

public class OreFeature extends Feature<OreFeatureConfig> {
    public OreFeature(Function<Dynamic<?>, ? extends OreFeatureConfig> function) {
        super(function);
    }

    public boolean method_13628(
        IWorld iWorld, ChunkGenerator<? extends ChunkGeneratorConfig> chunkGenerator, Random random, BlockPos blockPos, OreFeatureConfig oreFeatureConfig
    ) {
        float f = random.nextFloat() * (float) Math.PI;
        float g = oreFeatureConfig.size / 8.0F;
        int i = MathHelper.ceil((oreFeatureConfig.size / 16.0F * 2.0F + 1.0F) / 2.0F);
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
                if (o <= iWorld.getLightLevel(Heightmap.Type.OCEAN_FLOOR_WG, s, t)) {
                    return this.generateVeinPart(iWorld, random, oreFeatureConfig, d, e, h, j, l, m, n, o, p, q, r);
                }
            }
        }

        return false;
    }

    protected boolean generateVeinPart(
        IWorld iWorld,
        Random random,
        OreFeatureConfig oreFeatureConfig,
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
        double[] ds = new double[oreFeatureConfig.size * 4];

        for (int p = 0; p < oreFeatureConfig.size; p++) {
            float q = (float)p / oreFeatureConfig.size;
            double r = MathHelper.lerp(q, d, e);
            double s = MathHelper.lerp(q, h, i);
            double t = MathHelper.lerp(q, f, g);
            double u = random.nextDouble() * oreFeatureConfig.size / 16.0;
            double v = ((MathHelper.sin((float) Math.PI * q) + 1.0F) * u + 1.0) / 2.0;
            ds[p * 4 + 0] = r;
            ds[p * 4 + 1] = s;
            ds[p * 4 + 2] = t;
            ds[p * 4 + 3] = v;
        }

        for (int w = 0; w < oreFeatureConfig.size - 1; w++) {
            if (!(ds[w * 4 + 3] <= 0.0)) {
                for (int x = w + 1; x < oreFeatureConfig.size; x++) {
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

        for (int cb = 0; cb < oreFeatureConfig.size; cb++) {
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
                                            if (oreFeatureConfig.target.getCondition().test(iWorld.getBlockState(mutable))) {
                                                iWorld.setBlockState(mutable, oreFeatureConfig.state, 2);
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

