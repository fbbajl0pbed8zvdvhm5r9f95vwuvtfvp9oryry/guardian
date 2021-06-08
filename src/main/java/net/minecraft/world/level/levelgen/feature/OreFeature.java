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

    @Override
    public boolean place(FeaturePlaceContext<OreConfiguration> featurePlaceContext) {
        Random random = featurePlaceContext.random();
        BlockPos blockPos = featurePlaceContext.origin();
        WorldGenLevel worldGenLevel = featurePlaceContext.level();
        OreConfiguration oreConfiguration = featurePlaceContext.config();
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
        int i,
        int j,
        int k,
        int l,
        int m
    ) {
        int n = 0;
        BitSet bitSet = new BitSet(l * m * l);
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        int o = config.size;
        double[] ds = new double[o * 4];

        for (int p = 0; p < o; p++) {
            float f = (float)p / o;
            double d = Mth.lerp(f, minX, maxX);
            double e = Mth.lerp(f, minY, maxY);
            double g = Mth.lerp(f, minZ, maxZ);
            double h = random.nextDouble() * o / 16.0;
            double q = ((Mth.sin((float) Math.PI * f) + 1.0F) * h + 1.0) / 2.0;
            ds[p * 4 + 0] = d;
            ds[p * 4 + 1] = e;
            ds[p * 4 + 2] = g;
            ds[p * 4 + 3] = q;
        }

        for (int r = 0; r < o - 1; r++) {
            if (!(ds[r * 4 + 3] <= 0.0)) {
                for (int s = r + 1; s < o; s++) {
                    if (!(ds[s * 4 + 3] <= 0.0)) {
                        double t = ds[r * 4 + 0] - ds[s * 4 + 0];
                        double u = ds[r * 4 + 1] - ds[s * 4 + 1];
                        double v = ds[r * 4 + 2] - ds[s * 4 + 2];
                        double w = ds[r * 4 + 3] - ds[s * 4 + 3];
                        if (w * w > t * t + u * u + v * v) {
                            if (w > 0.0) {
                                ds[s * 4 + 3] = -1.0;
                            } else {
                                ds[r * 4 + 3] = -1.0;
                            }
                        }
                    }
                }
            }
        }

        try (BulkSectionAccess bulkSectionAccess = new BulkSectionAccess(level)) {
            for (int x = 0; x < o; x++) {
                double y = ds[x * 4 + 3];
                if (!(y < 0.0)) {
                    double z = ds[x * 4 + 0];
                    double ab = ds[x * 4 + 1];
                    double bb = ds[x * 4 + 2];
                    int cb = Math.max(Mth.floor(z - y), i);
                    int db = Math.max(Mth.floor(ab - y), j);
                    int eb = Math.max(Mth.floor(bb - y), k);
                    int fb = Math.max(Mth.floor(z + y), cb);
                    int gb = Math.max(Mth.floor(ab + y), db);
                    int hb = Math.max(Mth.floor(bb + y), eb);

                    for (int ib = cb; ib <= fb; ib++) {
                        double jb = (ib + 0.5 - z) / y;
                        if (jb * jb < 1.0) {
                            for (int kb = db; kb <= gb; kb++) {
                                double lb = (kb + 0.5 - ab) / y;
                                if (jb * jb + lb * lb < 1.0) {
                                    for (int mb = eb; mb <= hb; mb++) {
                                        double nb = (mb + 0.5 - bb) / y;
                                        if (jb * jb + lb * lb + nb * nb < 1.0 && !level.isOutsideBuildHeight(kb)) {
                                            int ob = ib - i + (kb - j) * l + (mb - k) * l * m;
                                            if (!bitSet.get(ob)) {
                                                bitSet.set(ob);
                                                mutableBlockPos.set(ib, kb, mb);
                                                if (level.ensureCanWrite(mutableBlockPos)) {
                                                    LevelChunkSection levelChunkSection = bulkSectionAccess.getSection(mutableBlockPos);
                                                    if (levelChunkSection != LevelChunk.EMPTY_SECTION) {
                                                        int pb = SectionPos.sectionRelative(ib);
                                                        int qb = SectionPos.sectionRelative(kb);
                                                        int rb = SectionPos.sectionRelative(mb);
                                                        BlockState blockState = levelChunkSection.getBlockState(pb, qb, rb);

                                                        for (OreConfiguration.TargetBlockState targetBlockState : config.targetStates) {
                                                            if (canPlaceOre(
                                                                blockState, bulkSectionAccess::getBlockState, random, config, targetBlockState, mutableBlockPos
                                                            )) {
                                                                levelChunkSection.setBlockState(pb, qb, rb, targetBlockState.state, false);
                                                                n++;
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

        return n > 0;
    }

    public static boolean canPlaceOre(
        BlockState state,
        Function<BlockPos, BlockState> function,
        Random random,
        OreConfiguration config,
        OreConfiguration.TargetBlockState targetState,
        BlockPos.MutableBlockPos matablePos
    ) {
        if (!targetState.target.test(state, random)) {
            return false;
        } else {
            return shouldSkipAirCheck(random, config.discardChanceOnAirExposure) ? true : !isAdjacentToAir(function, matablePos);
        }
    }

    protected static boolean shouldSkipAirCheck(Random random, float f) {
        if (f <= 0.0F) {
            return true;
        } else {
            return f >= 1.0F ? false : random.nextFloat() >= f;
        }
    }
}

