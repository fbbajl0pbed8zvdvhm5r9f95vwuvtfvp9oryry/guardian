package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import java.util.BitSet;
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

    @Override
    public boolean place(FeaturePlaceContext<OreConfiguration> featurePlaceContext) {
        RandomSource randomSource = featurePlaceContext.random();
        BlockPos blockPos = featurePlaceContext.origin();
        WorldGenLevel worldGenLevel = featurePlaceContext.level();
        OreConfiguration oreConfiguration = featurePlaceContext.config();
        float f = randomSource.nextFloat() * (float) Math.PI;
        float g = oreConfiguration.size / 8.0F;
        int i = Mth.ceil((oreConfiguration.size / 16.0F * 2.0F + 1.0F) / 2.0F);
        double d = blockPos.getX() + Math.sin(f) * g;
        double e = blockPos.getX() - Math.sin(f) * g;
        double h = blockPos.getZ() + Math.cos(f) * g;
        double j = blockPos.getZ() - Math.cos(f) * g;
        int k = 2;
        double l = blockPos.getY() + randomSource.nextInt(3) - 2;
        double m = blockPos.getY() + randomSource.nextInt(3) - 2;
        int n = blockPos.getX() - Mth.ceil(g) - i;
        int o = blockPos.getY() - 2 - i;
        int p = blockPos.getZ() - Mth.ceil(g) - i;
        int q = 2 * (Mth.ceil(g) + i);
        int r = 2 * (2 + i);

        for (int s = n; s <= n + q; s++) {
            for (int t = p; t <= p + q; t++) {
                if (o <= worldGenLevel.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, s, t)) {
                    return this.doPlace(worldGenLevel, randomSource, oreConfiguration, d, e, h, j, l, m, n, o, p, q, r);
                }
            }
        }

        return false;
    }

    protected boolean doPlace(
        WorldGenLevel worldGenLevel,
        RandomSource randomSource,
        OreConfiguration oreConfiguration,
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
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        int p = oreConfiguration.size;
        double[] ds = new double[p * 4];

        for (int q = 0; q < p; q++) {
            float r = (float)q / p;
            double s = Mth.lerp(r, d, e);
            double t = Mth.lerp(r, h, i);
            double u = Mth.lerp(r, f, g);
            double v = randomSource.nextDouble() * p / 16.0;
            double w = ((Mth.sin((float) Math.PI * r) + 1.0F) * v + 1.0) / 2.0;
            ds[q * 4 + 0] = s;
            ds[q * 4 + 1] = t;
            ds[q * 4 + 2] = u;
            ds[q * 4 + 3] = w;
        }

        for (int x = 0; x < p - 1; x++) {
            if (!(ds[x * 4 + 3] <= 0.0)) {
                for (int y = x + 1; y < p; y++) {
                    if (!(ds[y * 4 + 3] <= 0.0)) {
                        double z = ds[x * 4 + 0] - ds[y * 4 + 0];
                        double ab = ds[x * 4 + 1] - ds[y * 4 + 1];
                        double bb = ds[x * 4 + 2] - ds[y * 4 + 2];
                        double cb = ds[x * 4 + 3] - ds[y * 4 + 3];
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

        try (BulkSectionAccess bulkSectionAccess = new BulkSectionAccess(worldGenLevel)) {
            for (int db = 0; db < p; db++) {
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

                    for (int ob = ib; ob <= lb; ob++) {
                        double pb = (ob + 0.5 - fb) / eb;
                        if (pb * pb < 1.0) {
                            for (int qb = jb; qb <= mb; qb++) {
                                double rb = (qb + 0.5 - gb) / eb;
                                if (pb * pb + rb * rb < 1.0) {
                                    for (int sb = kb; sb <= nb; sb++) {
                                        double tb = (sb + 0.5 - hb) / eb;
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

                                                        for (OreConfiguration.TargetBlockState targetBlockState : oreConfiguration.targetStates) {
                                                            if (canPlaceOre(
                                                                blockState,
                                                                bulkSectionAccess::getBlockState,
                                                                randomSource,
                                                                oreConfiguration,
                                                                targetBlockState,
                                                                mutableBlockPos
                                                            )) {
                                                                levelChunkSection.setBlockState(vb, wb, xb, targetBlockState.state, false);
                                                                o++;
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
        }

        return o > 0;
    }

    public static boolean canPlaceOre(
        BlockState blockState,
        Function<BlockPos, BlockState> function,
        RandomSource randomSource,
        OreConfiguration oreConfiguration,
        OreConfiguration.TargetBlockState targetBlockState,
        BlockPos.MutableBlockPos mutableBlockPos
    ) {
        if (!targetBlockState.target.test(blockState, randomSource)) {
            return false;
        } else {
            return shouldSkipAirCheck(randomSource, oreConfiguration.discardChanceOnAirExposure) ? true : !isAdjacentToAir(function, mutableBlockPos);
        }
    }

    protected static boolean shouldSkipAirCheck(RandomSource randomSource, float f) {
        if (f <= 0.0F) {
            return true;
        } else {
            return f >= 1.0F ? false : randomSource.nextFloat() >= f;
        }
    }
}

