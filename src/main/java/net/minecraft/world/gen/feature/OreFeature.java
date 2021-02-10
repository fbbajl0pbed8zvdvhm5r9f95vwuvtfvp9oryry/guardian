package net.minecraft.world.gen.feature;

import com.google.common.collect.Sets;
import com.mojang.serialization.Codec;
import java.util.BitSet;
import java.util.Random;
import java.util.Set;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.gen.feature.util.FeatureContext;

public class OreFeature extends Feature<OreFeatureConfig> {
    public OreFeature(Codec<OreFeatureConfig> codec) {
        super(codec);
    }

    @Override
    public boolean generate(FeatureContext<OreFeatureConfig> context) {
        Random random = context.getRandom();
        BlockPos blockPos = context.getPos();
        StructureWorldAccess structureWorldAccess = context.getWorld();
        OreFeatureConfig oreFeatureConfig = context.getConfig();
        float f = random.nextFloat() * (float) Math.PI;
        float g = oreFeatureConfig.size / 8.0F;
        int i = MathHelper.ceil((oreFeatureConfig.size / 16.0F * 2.0F + 1.0F) / 2.0F);
        double d = blockPos.getX() + Math.sin(f) * g;
        double e = blockPos.getX() - Math.sin(f) * g;
        double h = blockPos.getZ() + Math.cos(f) * g;
        double j = blockPos.getZ() - Math.cos(f) * g;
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
                if (o <= structureWorldAccess.getTopY(Heightmap.Type.OCEAN_FLOOR_WG, s, t)) {
                    return this.generateVeinPart(structureWorldAccess, random, oreFeatureConfig, d, e, h, j, l, m, n, o, p, q, r);
                }
            }
        }

        return false;
    }

    protected boolean generateVeinPart(
        WorldAccess world,
        Random random,
        OreFeatureConfig config,
        double startX,
        double endX,
        double startZ,
        double endZ,
        double startY,
        double endY,
        int x,
        int y,
        int z,
        int size,
        int i
    ) {
        int j = 0;
        BitSet bitSet = new BitSet(size * i * size);
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        int k = config.size;
        double[] ds = new double[k * 4];

        for (int l = 0; l < k; l++) {
            float f = (float)l / k;
            double d = MathHelper.lerp(f, startX, endX);
            double e = MathHelper.lerp(f, startY, endY);
            double g = MathHelper.lerp(f, startZ, endZ);
            double h = random.nextDouble() * k / 16.0;
            double m = ((MathHelper.sin((float) Math.PI * f) + 1.0F) * h + 1.0) / 2.0;
            ds[l * 4 + 0] = d;
            ds[l * 4 + 1] = e;
            ds[l * 4 + 2] = g;
            ds[l * 4 + 3] = m;
        }

        for (int n = 0; n < k - 1; n++) {
            if (!(ds[n * 4 + 3] <= 0.0)) {
                for (int o = n + 1; o < k; o++) {
                    if (!(ds[o * 4 + 3] <= 0.0)) {
                        double p = ds[n * 4 + 0] - ds[o * 4 + 0];
                        double q = ds[n * 4 + 1] - ds[o * 4 + 1];
                        double r = ds[n * 4 + 2] - ds[o * 4 + 2];
                        double s = ds[n * 4 + 3] - ds[o * 4 + 3];
                        if (s * s > p * p + q * q + r * r) {
                            if (s > 0.0) {
                                ds[o * 4 + 3] = -1.0;
                            } else {
                                ds[n * 4 + 3] = -1.0;
                            }
                        }
                    }
                }
            }
        }

        Set<ChunkSection> set = Sets.newHashSet();

        for (int t = 0; t < k; t++) {
            double u = ds[t * 4 + 3];
            if (!(u < 0.0)) {
                double v = ds[t * 4 + 0];
                double w = ds[t * 4 + 1];
                double ab = ds[t * 4 + 2];
                int bb = Math.max(MathHelper.floor(v - u), x);
                int cb = Math.max(MathHelper.floor(w - u), y);
                int db = Math.max(MathHelper.floor(ab - u), z);
                int eb = Math.max(MathHelper.floor(v + u), bb);
                int fb = Math.max(MathHelper.floor(w + u), cb);
                int gb = Math.max(MathHelper.floor(ab + u), db);

                for (int hb = bb; hb <= eb; hb++) {
                    double ib = (hb + 0.5 - v) / u;
                    if (ib * ib < 1.0) {
                        for (int jb = cb; jb <= fb; jb++) {
                            double kb = (jb + 0.5 - w) / u;
                            if (ib * ib + kb * kb < 1.0) {
                                for (int lb = db; lb <= gb; lb++) {
                                    double mb = (lb + 0.5 - ab) / u;
                                    if (ib * ib + kb * kb + mb * mb < 1.0 && !world.isOutOfHeightLimit(jb)) {
                                        int nb = hb - x + (jb - y) * size + (lb - z) * size * i;
                                        if (!bitSet.get(nb)) {
                                            bitSet.set(nb);
                                            mutable.set(hb, jb, lb);
                                            Chunk chunk = world.getChunk(ChunkSectionPos.getSectionCoord(hb), ChunkSectionPos.getSectionCoord(lb));
                                            ChunkSection chunkSection = chunk.getSection(chunk.getSectionIndex(jb));
                                            if (set.add(chunkSection)) {
                                                chunkSection.lock();
                                            }

                                            int ob = ChunkSectionPos.getLocalCoord(hb);
                                            int pb = ChunkSectionPos.getLocalCoord(jb);
                                            int qb = ChunkSectionPos.getLocalCoord(lb);
                                            if (config.target.test(chunkSection.getBlockState(ob, pb, qb), random)) {
                                                chunkSection.setBlockState(ob, pb, qb, config.state, false);
                                                j++;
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

        for (ChunkSection chunkSection2 : set) {
            chunkSection2.unlock();
        }

        return j > 0;
    }
}

