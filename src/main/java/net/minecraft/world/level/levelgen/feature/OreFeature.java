package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import java.util.BitSet;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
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

    /**
     * Places the given feature at the given location.
     * During world generation, features are provided with a 3x3 region of chunks, centered on the chunk being generated, that they can safely generate into.
     * 
     * @param context A context object with a reference to the level and the position the feature is being placed at
     */
    @Override
    public boolean place(FeaturePlaceContext<OreConfiguration> context) {
        Random random = context.random();
        BlockPos blockPos = context.origin();
        WorldGenLevel worldGenLevel = context.level();
        OreConfiguration oreConfiguration = context.config();
        float f = random.nextFloat() * (float) Math.PI;
        float g = oreConfiguration.size / 8.0F;
        int i = Mth.ceil((oreConfiguration.size / 16.0F * 2.0F + 1.0F) / 2.0F);
        double d = blockPos.getX() + Math.sin(f) * g;
        double e = blockPos.getX() - Math.sin(f) * g;
        double h = blockPos.getZ() + Math.cos(f) * g;
        double j = blockPos.getZ() - Math.cos(f) * g;
        int k = 2;
        double l = blockPos.getY() + random.nextInt(3) - 2;
        double m = blockPos.getY() + random.nextInt(3) - 2;
        int n = blockPos.getX() - Mth.ceil(g) - i;
        int o = blockPos.getY() - 2 - i;
        int p = blockPos.getZ() - Mth.ceil(g) - i;
        int q = 2 * (Mth.ceil(g) + i);
        int r = 2 * (2 + i);

        for (int s = n; s <= n + q; s++) {
            for (int t = p; t <= p + q; t++) {
                if (o <= worldGenLevel.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, s, t)) {
                    return this.doPlace(worldGenLevel, random, oreConfiguration, d, e, h, j, l, m, n, o, p, q, r);
                }
            }
        }

        return false;
    }

    protected boolean doPlace(
        WorldGenLevel level,
        Random random,
        OreConfiguration config,
        double minX,
        double maxX,
        double minZ,
        double maxZ,
        double minY,
        double maxY,
        int x,
        int y,
        int z,
        int width,
        int height
    ) {
        int i = 0;
        BitSet bitSet = new BitSet(width * height * width);
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        int j = config.size;
        double[] ds = new double[j * 4];

        for (int k = 0; k < j; k++) {
            float f = (float)k / j;
            double d = Mth.lerp(f, minX, maxX);
            double e = Mth.lerp(f, minY, maxY);
            double g = Mth.lerp(f, minZ, maxZ);
            double h = random.nextDouble() * j / 16.0;
            double l = ((Mth.sin((float) Math.PI * f) + 1.0F) * h + 1.0) / 2.0;
            ds[k * 4 + 0] = d;
            ds[k * 4 + 1] = e;
            ds[k * 4 + 2] = g;
            ds[k * 4 + 3] = l;
        }

        for (int m = 0; m < j - 1; m++) {
            if (!(ds[m * 4 + 3] <= 0.0)) {
                for (int n = m + 1; n < j; n++) {
                    if (!(ds[n * 4 + 3] <= 0.0)) {
                        double o = ds[m * 4 + 0] - ds[n * 4 + 0];
                        double p = ds[m * 4 + 1] - ds[n * 4 + 1];
                        double q = ds[m * 4 + 2] - ds[n * 4 + 2];
                        double r = ds[m * 4 + 3] - ds[n * 4 + 3];
                        if (r * r > o * o + p * p + q * q) {
                            if (r > 0.0) {
                                ds[n * 4 + 3] = -1.0;
                            } else {
                                ds[m * 4 + 3] = -1.0;
                            }
                        }
                    }
                }
            }
        }

        try (BulkSectionAccess bulkSectionAccess = new BulkSectionAccess(level)) {
            for (int s = 0; s < j; s++) {
                double t = ds[s * 4 + 3];
                if (!(t < 0.0)) {
                    double u = ds[s * 4 + 0];
                    double v = ds[s * 4 + 1];
                    double w = ds[s * 4 + 2];
                    int ab = Math.max(Mth.floor(u - t), x);
                    int bb = Math.max(Mth.floor(v - t), y);
                    int cb = Math.max(Mth.floor(w - t), z);
                    int db = Math.max(Mth.floor(u + t), ab);
                    int eb = Math.max(Mth.floor(v + t), bb);
                    int fb = Math.max(Mth.floor(w + t), cb);

                    for (int gb = ab; gb <= db; gb++) {
                        double hb = (gb + 0.5 - u) / t;
                        if (hb * hb < 1.0) {
                            for (int ib = bb; ib <= eb; ib++) {
                                double jb = (ib + 0.5 - v) / t;
                                if (hb * hb + jb * jb < 1.0) {
                                    for (int kb = cb; kb <= fb; kb++) {
                                        double lb = (kb + 0.5 - w) / t;
                                        if (hb * hb + jb * jb + lb * lb < 1.0 && !level.isOutsideBuildHeight(ib)) {
                                            int mb = gb - x + (ib - y) * width + (kb - z) * width * height;
                                            if (!bitSet.get(mb)) {
                                                bitSet.set(mb);
                                                mutableBlockPos.set(gb, ib, kb);
                                                if (level.ensureCanWrite(mutableBlockPos)) {
                                                    LevelChunkSection levelChunkSection = bulkSectionAccess.getSection(mutableBlockPos);
                                                    if (levelChunkSection != LevelChunk.EMPTY_SECTION) {
                                                        int nb = SectionPos.sectionRelative(gb);
                                                        int ob = SectionPos.sectionRelative(ib);
                                                        int pb = SectionPos.sectionRelative(kb);
                                                        BlockState blockState = levelChunkSection.getBlockState(nb, ob, pb);

                                                        for (OreConfiguration.TargetBlockState targetBlockState : config.targetStates) {
                                                            if (canPlaceOre(
                                                                blockState, bulkSectionAccess::getBlockState, random, config, targetBlockState, mutableBlockPos
                                                            )) {
                                                                levelChunkSection.setBlockState(nb, ob, pb, targetBlockState.state, false);
                                                                i++;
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

        return i > 0;
    }

    public static boolean canPlaceOre(
        BlockState state,
        Function<BlockPos, BlockState> adjacentStateAccessor,
        Random random,
        OreConfiguration config,
        OreConfiguration.TargetBlockState targetState,
        BlockPos.MutableBlockPos matablePos
    ) {
        if (!targetState.target.test(state, random)) {
            return false;
        } else {
            return shouldSkipAirCheck(random, config.discardChanceOnAirExposure) ? true : !isAdjacentToAir(adjacentStateAccessor, matablePos);
        }
    }

    protected static boolean shouldSkipAirCheck(Random random, float chance) {
        if (chance <= 0.0F) {
            return true;
        } else {
            return chance >= 1.0F ? false : random.nextFloat() >= chance;
        }
    }
}

