package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import java.util.BitSet;
import java.util.Iterator;
import java.util.Objects;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.BulkSectionAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;

public class OreFeature extends Feature<OreConfiguration> {
    public OreFeature(Codec<OreConfiguration> codec) {
        super(codec);
    }

    public boolean place(FeaturePlaceContext<OreConfiguration> featurePlaceContext) {
        RandomSource randomSource = featurePlaceContext.random();
        BlockPos blockPos = featurePlaceContext.origin();
        WorldGenLevel worldGenLevel = featurePlaceContext.level();
        OreConfiguration oreConfiguration = (OreConfiguration)featurePlaceContext.config();
        float f = randomSource.nextFloat() * 3.1415927F;
        float g = (float)oreConfiguration.size / 8.0F;
        int i = Mth.ceil(((float)oreConfiguration.size / 16.0F * 2.0F + 1.0F) / 2.0F);
        double d = (double)blockPos.getX() + Math.sin((double)f) * (double)g;
        double e = (double)blockPos.getX() - Math.sin((double)f) * (double)g;
        double h = (double)blockPos.getZ() + Math.cos((double)f) * (double)g;
        double j = (double)blockPos.getZ() - Math.cos((double)f) * (double)g;
        int k = true;
        double l = (double)(blockPos.getY() + randomSource.nextInt(3) - 2);
        double m = (double)(blockPos.getY() + randomSource.nextInt(3) - 2);
        int n = blockPos.getX() - Mth.ceil(g) - i;
        int o = blockPos.getY() - 2 - i;
        int p = blockPos.getZ() - Mth.ceil(g) - i;
        int q = 2 * (Mth.ceil(g) + i);
        int r = 2 * (2 + i);

        for(int s = n; s <= n + q; ++s) {
            for(int t = p; t <= p + q; ++t) {
                if (o <= worldGenLevel.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, s, t)) {
                    return this.doPlace(worldGenLevel, randomSource, oreConfiguration, d, e, h, j, l, m, n, o, p, q, r);
                }
            }
        }

        return false;
    }

    protected boolean doPlace(WorldGenLevel worldGenLevel, RandomSource randomSource, OreConfiguration oreConfiguration, double d, double e, double f, double g, double h, double i, int j, int k, int l, int m, int n) {
        int o = 0;
        BitSet bitSet = new BitSet(m * n * m);
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        int p = oreConfiguration.size;
        double[] ds = new double[p * 4];

        int x;
        double eb;
        double fb;
        double gb;
        double hb;
        for(x = 0; x < p; ++x) {
            float r = (float)x / (float)p;
            eb = Mth.lerp((double)r, d, e);
            fb = Mth.lerp((double)r, h, i);
            gb = Mth.lerp((double)r, f, g);
            hb = randomSource.nextDouble() * (double)p / 16.0;
            double w = ((double)(Mth.sin(3.1415927F * r) + 1.0F) * hb + 1.0) / 2.0;
            ds[x * 4 + 0] = eb;
            ds[x * 4 + 1] = fb;
            ds[x * 4 + 2] = gb;
            ds[x * 4 + 3] = w;
        }

        int y;
        for(x = 0; x < p - 1; ++x) {
            if (!(ds[x * 4 + 3] <= 0.0)) {
                for(y = x + 1; y < p; ++y) {
                    if (!(ds[y * 4 + 3] <= 0.0)) {
                        eb = ds[x * 4 + 0] - ds[y * 4 + 0];
                        fb = ds[x * 4 + 1] - ds[y * 4 + 1];
                        gb = ds[x * 4 + 2] - ds[y * 4 + 2];
                        hb = ds[x * 4 + 3] - ds[y * 4 + 3];
                        if (hb * hb > eb * eb + fb * fb + gb * gb) {
                            if (hb > 0.0) {
                                ds[y * 4 + 3] = -1.0;
                            } else {
                                ds[x * 4 + 3] = -1.0;
                            }
                        }
                    }
                }
            }
        }

        BulkSectionAccess bulkSectionAccess = new BulkSectionAccess(worldGenLevel);

        try {
            for(y = 0; y < p; ++y) {
                eb = ds[y * 4 + 3];
                if (!(eb < 0.0)) {
                    fb = ds[y * 4 + 0];
                    gb = ds[y * 4 + 1];
                    hb = ds[y * 4 + 2];
                    int ib = Math.max(Mth.floor(fb - eb), j);
                    int jb = Math.max(Mth.floor(gb - eb), k);
                    int kb = Math.max(Mth.floor(hb - eb), l);
                    int lb = Math.max(Mth.floor(fb + eb), ib);
                    int mb = Math.max(Mth.floor(gb + eb), jb);
                    int nb = Math.max(Mth.floor(hb + eb), kb);

                    for(int ob = ib; ob <= lb; ++ob) {
                        double pb = ((double)ob + 0.5 - fb) / eb;
                        if (pb * pb < 1.0) {
                            for(int qb = jb; qb <= mb; ++qb) {
                                double rb = ((double)qb + 0.5 - gb) / eb;
                                if (pb * pb + rb * rb < 1.0) {
                                    for(int sb = kb; sb <= nb; ++sb) {
                                        double tb = ((double)sb + 0.5 - hb) / eb;
                                        if (pb * pb + rb * rb + tb * tb < 1.0 && !worldGenLevel.isOutsideBuildHeight(qb)) {
                                            int ub = ob - j + (qb - k) * m + (sb - l) * m * n;
                                            if (!bitSet.get(ub)) {
                                                bitSet.set(ub);
                                                mutableBlockPos.set(ob, qb, sb);
                                                if (worldGenLevel.ensureCanWrite(mutableBlockPos)) {
                                                    LevelChunkSection levelChunkSection = bulkSectionAccess.getSection(mutableBlockPos);
                                                    if (levelChunkSection != null) {
                                                        int vb = SectionPos.sectionRelative(ob);
                                                        int wb = SectionPos.sectionRelative(qb);
                                                        int xb = SectionPos.sectionRelative(sb);
                                                        BlockState blockState = levelChunkSection.getBlockState(vb, wb, xb);
                                                        Iterator var57 = oreConfiguration.targetStates.iterator();

                                                        while(var57.hasNext()) {
                                                            OreConfiguration.TargetBlockState targetBlockState = (OreConfiguration.TargetBlockState)var57.next();
                                                            Objects.requireNonNull(bulkSectionAccess);
                                                            if (canPlaceOre(blockState, bulkSectionAccess::getBlockState, randomSource, oreConfiguration, targetBlockState, mutableBlockPos)) {
                                                                levelChunkSection.setBlockState(vb, wb, xb, targetBlockState.state, false);
                                                                ++o;
                                                                break;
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
                    }
                }
            }
        } catch (Throwable var60) {
            try {
                bulkSectionAccess.close();
            } catch (Throwable var59) {
                var60.addSuppressed(var59);
            }

            throw var60;
        }

        bulkSectionAccess.close();
        return o > 0;
    }

    public static boolean canPlaceOre(BlockState blockState, Function<BlockPos, BlockState> function, RandomSource randomSource, OreConfiguration oreConfiguration, OreConfiguration.TargetBlockState targetBlockState, BlockPos.MutableBlockPos mutableBlockPos) {
        if (!targetBlockState.target.test(blockState, randomSource)) {
            return false;
        } else if (shouldSkipAirCheck(randomSource, oreConfiguration.discardChanceOnAirExposure)) {
            return true;
        } else {
            return !isAdjacentToAir(function, mutableBlockPos);
        }
    }

    protected static boolean shouldSkipAirCheck(RandomSource randomSource, float f) {
        if (f <= 0.0F) {
            return true;
        } else if (f >= 1.0F) {
            return false;
        } else {
            return randomSource.nextFloat() >= f;
        }
    }
}

