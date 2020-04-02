package net.minecraft.world.level.levelgen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.BitSet;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.StructureFeatureManager;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.ChunkGeneratorSettings;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;

public class OreFeature extends Feature<OreConfiguration> {
    public OreFeature(Function<Dynamic<?>, ? extends OreConfiguration> function) {
        super(function);
    }

    public boolean place(LevelAccessor levelAccessor, StructureFeatureManager structureFeatureManager, ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator, Random random, BlockPos blockPos, OreConfiguration oreConfiguration) {
        float f = random.nextFloat() * 3.1415927F;
        float g = (float)oreConfiguration.size / 8.0F;
        int i = Mth.ceil(((float)oreConfiguration.size / 16.0F * 2.0F + 1.0F) / 2.0F);
        double d = (double)((float)blockPos.getX() + Mth.sin(f) * g);
        double e = (double)((float)blockPos.getX() - Mth.sin(f) * g);
        double h = (double)((float)blockPos.getZ() + Mth.cos(f) * g);
        double j = (double)((float)blockPos.getZ() - Mth.cos(f) * g);
        int k = true;
        double l = (double)(blockPos.getY() + random.nextInt(3) - 2);
        double m = (double)(blockPos.getY() + random.nextInt(3) - 2);
        int n = blockPos.getX() - Mth.ceil(g) - i;
        int o = blockPos.getY() - 2 - i;
        int p = blockPos.getZ() - Mth.ceil(g) - i;
        int q = 2 * (Mth.ceil(g) + i);
        int r = 2 * (2 + i);

        for(int s = n; s <= n + q; ++s) {
            for(int t = p; t <= p + q; ++t) {
                if (o <= levelAccessor.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, s, t)) {
                    return this.doPlace(levelAccessor, random, oreConfiguration, d, e, h, j, l, m, n, o, p, q, r);
                }
            }
        }

        return false;
    }

    protected boolean doPlace(LevelAccessor levelAccessor, Random random, OreConfiguration oreConfiguration, double d, double e, double f, double g, double h, double i, int j, int k, int l, int m, int n) {
        int o = 0;
        BitSet bitSet = new BitSet(m * n * m);
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        double[] ds = new double[oreConfiguration.size * 4];

        int w;
        double y;
        double z;
        double ab;
        double bb;
        for(w = 0; w < oreConfiguration.size; ++w) {
            float q = (float)w / (float)oreConfiguration.size;
            y = Mth.lerp((double)q, d, e);
            z = Mth.lerp((double)q, h, i);
            ab = Mth.lerp((double)q, f, g);
            bb = random.nextDouble() * (double)oreConfiguration.size / 16.0;
            double v = ((double)(Mth.sin(3.1415927F * q) + 1.0F) * bb + 1.0) / 2.0;
            ds[w * 4 + 0] = y;
            ds[w * 4 + 1] = z;
            ds[w * 4 + 2] = ab;
            ds[w * 4 + 3] = v;
        }

        for(w = 0; w < oreConfiguration.size - 1; ++w) {
            if (!(ds[w * 4 + 3] <= 0.0)) {
                for(int x = w + 1; x < oreConfiguration.size; ++x) {
                    if (!(ds[x * 4 + 3] <= 0.0)) {
                        y = ds[w * 4 + 0] - ds[x * 4 + 0];
                        z = ds[w * 4 + 1] - ds[x * 4 + 1];
                        ab = ds[w * 4 + 2] - ds[x * 4 + 2];
                        bb = ds[w * 4 + 3] - ds[x * 4 + 3];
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

        for(w = 0; w < oreConfiguration.size; ++w) {
            double db = ds[w * 4 + 3];
            if (!(db < 0.0)) {
                double eb = ds[w * 4 + 0];
                double fb = ds[w * 4 + 1];
                double gb = ds[w * 4 + 2];
                int hb = Math.max(Mth.floor(eb - db), j);
                int ib = Math.max(Mth.floor(fb - db), k);
                int jb = Math.max(Mth.floor(gb - db), l);
                int kb = Math.max(Mth.floor(eb + db), hb);
                int lb = Math.max(Mth.floor(fb + db), ib);
                int mb = Math.max(Mth.floor(gb + db), jb);

                for(int nb = hb; nb <= kb; ++nb) {
                    double ob = ((double)nb + 0.5 - eb) / db;
                    if (ob * ob < 1.0) {
                        for(int pb = ib; pb <= lb; ++pb) {
                            double qb = ((double)pb + 0.5 - fb) / db;
                            if (ob * ob + qb * qb < 1.0) {
                                for(int rb = jb; rb <= mb; ++rb) {
                                    double sb = ((double)rb + 0.5 - gb) / db;
                                    if (ob * ob + qb * qb + sb * sb < 1.0) {
                                        int tb = nb - j + (pb - k) * m + (rb - l) * m * n;
                                        if (!bitSet.get(tb)) {
                                            bitSet.set(tb);
                                            mutableBlockPos.set(nb, pb, rb);
                                            if (oreConfiguration.target.getPredicate().test(levelAccessor.getBlockState(mutableBlockPos))) {
                                                levelAccessor.setBlock(mutableBlockPos, oreConfiguration.state, 2);
                                                ++o;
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

