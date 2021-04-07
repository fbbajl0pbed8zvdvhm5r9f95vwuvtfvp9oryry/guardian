package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import java.util.BitSet;
import java.util.Iterator;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.BulkSectionAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;

public class OreFeature extends Feature<OreConfiguration> {
    public OreFeature(Codec<OreConfiguration> codec) {
        super(codec);
    }

    public boolean place(FeaturePlaceContext<OreConfiguration> featurePlaceContext) {
        Random random = featurePlaceContext.random();
        BlockPos blockPos = featurePlaceContext.origin();
        WorldGenLevel worldGenLevel = featurePlaceContext.level();
        OreConfiguration oreConfiguration = (OreConfiguration)featurePlaceContext.config();
        float f = random.nextFloat() * 3.1415927F;
        float g = (float)oreConfiguration.size / 8.0F;
        int i = Mth.ceil(((float)oreConfiguration.size / 16.0F * 2.0F + 1.0F) / 2.0F);
        double d = (double)blockPos.getX() + Math.sin((double)f) * (double)g;
        double e = (double)blockPos.getX() - Math.sin((double)f) * (double)g;
        double h = (double)blockPos.getZ() + Math.cos((double)f) * (double)g;
        double j = (double)blockPos.getZ() - Math.cos((double)f) * (double)g;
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
                if (o <= worldGenLevel.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, s, t)) {
                    return this.doPlace(worldGenLevel, random, oreConfiguration, d, e, h, j, l, m, n, o, p, q, r);
                }
            }
        }

        return false;
    }

    protected boolean doPlace(LevelAccessor levelAccessor, Random random, OreConfiguration oreConfiguration, double d, double e, double f, double g, double h, double i, int j, int k, int l, int m, int n) {
        int o = 0;
        BitSet bitSet = new BitSet(m * n * m);
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        int p = oreConfiguration.size;
        double[] ds = new double[p * 4];

        int x;
        double z;
        double ab;
        double bb;
        double cb;
        for(x = 0; x < p; ++x) {
            float r = (float)x / (float)p;
            z = Mth.lerp((double)r, d, e);
            ab = Mth.lerp((double)r, h, i);
            bb = Mth.lerp((double)r, f, g);
            cb = random.nextDouble() * (double)p / 16.0;
            double w = ((double)(Mth.sin(3.1415927F * r) + 1.0F) * cb + 1.0) / 2.0;
            ds[x * 4 + 0] = z;
            ds[x * 4 + 1] = ab;
            ds[x * 4 + 2] = bb;
            ds[x * 4 + 3] = w;
        }

        for(x = 0; x < p - 1; ++x) {
            if (!(ds[x * 4 + 3] <= 0.0)) {
                for(int y = x + 1; y < p; ++y) {
                    if (!(ds[y * 4 + 3] <= 0.0)) {
                        z = ds[x * 4 + 0] - ds[y * 4 + 0];
                        ab = ds[x * 4 + 1] - ds[y * 4 + 1];
                        bb = ds[x * 4 + 2] - ds[y * 4 + 2];
                        cb = ds[x * 4 + 3] - ds[y * 4 + 3];
                        if (cb * cb > z * z + ab * ab + bb * bb) {
                            if (cb > 0.0) {
                                ds[y * 4 + 3] = -1.0;
                            } else {
                                ds[x * 4 + 3] = -1.0;
                            }
                        }
                    }
                }
            }
        }

        BulkSectionAccess bulkSectionAccess = new BulkSectionAccess(levelAccessor);
        Throwable var71 = null;

        try {
            for(int db = 0; db < p; ++db) {
                double eb = ds[db * 4 + 3];
                if (!(eb < 0.0)) {
                    double fb = ds[db * 4 + 0];
                    double gb = ds[db * 4 + 1];
                    double hb = ds[db * 4 + 2];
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
                                        if (pb * pb + rb * rb + tb * tb < 1.0 && !levelAccessor.isOutsideBuildHeight(qb)) {
                                            int ub = ob - j + (qb - k) * m + (sb - l) * m * n;
                                            if (!bitSet.get(ub)) {
                                                bitSet.set(ub);
                                                mutableBlockPos.set(ob, qb, sb);
                                                LevelChunkSection levelChunkSection = bulkSectionAccess.getSection(mutableBlockPos);
                                                if (levelChunkSection != LevelChunk.EMPTY_SECTION) {
                                                    int vb = SectionPos.sectionRelative(ob);
                                                    int wb = SectionPos.sectionRelative(qb);
                                                    int xb = SectionPos.sectionRelative(sb);
                                                    BlockState blockState = levelChunkSection.getBlockState(vb, wb, xb);
                                                    Iterator var58 = oreConfiguration.targetStates.iterator();

                                                    while(var58.hasNext()) {
                                                        OreConfiguration.TargetBlockState targetBlockState = (OreConfiguration.TargetBlockState)var58.next();
                                                        if (canPlaceOre(blockState, bulkSectionAccess::getBlockState, random, oreConfiguration, targetBlockState, mutableBlockPos)) {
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
        } catch (Throwable var67) {
            var71 = var67;
            throw var67;
        } finally {
            if (bulkSectionAccess != null) {
                if (var71 != null) {
                    try {
                        bulkSectionAccess.close();
                    } catch (Throwable var66) {
                        var71.addSuppressed(var66);
                    }
                } else {
                    bulkSectionAccess.close();
                }
            }

        }

        return o > 0;
    }

    public static boolean canPlaceOre(BlockState blockState, Function<BlockPos, BlockState> function, Random random, OreConfiguration oreConfiguration, OreConfiguration.TargetBlockState targetBlockState, BlockPos.MutableBlockPos mutableBlockPos) {
        if (!targetBlockState.target.test(blockState, random)) {
            return false;
        } else if (shouldSkipAirCheck(random, oreConfiguration.discardChanceOnAirExposure)) {
            return true;
        } else {
            return !isAdjacentToAir(function, mutableBlockPos);
        }
    }

    protected static boolean shouldSkipAirCheck(Random random, float f) {
        if (f <= 0.0F) {
            return true;
        } else if (f >= 1.0F) {
            return false;
        } else {
            return random.nextFloat() >= f;
        }
    }
}

