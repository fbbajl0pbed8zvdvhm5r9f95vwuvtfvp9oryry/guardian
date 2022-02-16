package net.minecraft.world.level.levelgen.blending;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction8;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.data.BuiltinRegistries;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.CarvingMask;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.Noises;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.minecraft.world.level.material.FluidState;
import org.apache.commons.lang3.mutable.MutableDouble;
import org.apache.commons.lang3.mutable.MutableObject;

public class Blender {
    private static final Blender EMPTY = new Blender(new Long2ObjectOpenHashMap(), new Long2ObjectOpenHashMap()) {
        public BlendingOutput blendOffsetAndFactor(int i, int j) {
            return new BlendingOutput(1.0, 0.0);
        }

        public double blendDensity(DensityFunction.FunctionContext functionContext, double d) {
            return d;
        }

        public BiomeResolver getBiomeResolver(BiomeResolver biomeResolver) {
            return biomeResolver;
        }
    };
    private static final NormalNoise SHIFT_NOISE;
    private static final int HEIGHT_BLENDING_RANGE_CELLS;
    private static final int HEIGHT_BLENDING_RANGE_CHUNKS;
    private static final int DENSITY_BLENDING_RANGE_CELLS = 2;
    private static final int DENSITY_BLENDING_RANGE_CHUNKS;
    private static final double OLD_CHUNK_Y_RADIUS;
    private static final double OLD_CHUNK_CENTER_Y;
    private static final double OLD_CHUNK_XZ_RADIUS = 8.0;
    private final Long2ObjectOpenHashMap<BlendingData> blendingData;
    private final Long2ObjectOpenHashMap<BlendingData> blendingDataForDensityBlending;

    public static Blender empty() {
        return EMPTY;
    }

    public static Blender of(@Nullable WorldGenRegion worldGenRegion) {
        if (worldGenRegion == null) {
            return EMPTY;
        } else {
            Long2ObjectOpenHashMap<BlendingData> long2ObjectOpenHashMap = new Long2ObjectOpenHashMap();
            Long2ObjectOpenHashMap<BlendingData> long2ObjectOpenHashMap2 = new Long2ObjectOpenHashMap();
            ChunkPos chunkPos = worldGenRegion.getCenter();

            for(int i = -HEIGHT_BLENDING_RANGE_CHUNKS; i <= HEIGHT_BLENDING_RANGE_CHUNKS; ++i) {
                for(int j = -HEIGHT_BLENDING_RANGE_CHUNKS; j <= HEIGHT_BLENDING_RANGE_CHUNKS; ++j) {
                    int k = chunkPos.x + i;
                    int l = chunkPos.z + j;
                    BlendingData blendingData = BlendingData.getOrUpdateBlendingData(worldGenRegion, k, l);
                    if (blendingData != null) {
                        long2ObjectOpenHashMap.put(ChunkPos.asLong(k, l), blendingData);
                        if (i >= -DENSITY_BLENDING_RANGE_CHUNKS && i <= DENSITY_BLENDING_RANGE_CHUNKS && j >= -DENSITY_BLENDING_RANGE_CHUNKS && j <= DENSITY_BLENDING_RANGE_CHUNKS) {
                            long2ObjectOpenHashMap2.put(ChunkPos.asLong(k, l), blendingData);
                        }
                    }
                }
            }

            if (long2ObjectOpenHashMap.isEmpty() && long2ObjectOpenHashMap2.isEmpty()) {
                return EMPTY;
            } else {
                return new Blender(long2ObjectOpenHashMap, long2ObjectOpenHashMap2);
            }
        }
    }

    Blender(Long2ObjectOpenHashMap<BlendingData> long2ObjectOpenHashMap, Long2ObjectOpenHashMap<BlendingData> long2ObjectOpenHashMap2) {
        this.blendingData = long2ObjectOpenHashMap;
        this.blendingDataForDensityBlending = long2ObjectOpenHashMap2;
    }

    public BlendingOutput blendOffsetAndFactor(int i, int j) {
        int k = QuartPos.fromBlock(i);
        int l = QuartPos.fromBlock(j);
        double d = this.getBlendingDataValue(k, 0, l, BlendingData::getHeight);
        if (d != Double.MAX_VALUE) {
            return new BlendingOutput(0.0, heightToOffset(d));
        } else {
            MutableDouble mutableDouble = new MutableDouble(0.0);
            MutableDouble mutableDouble2 = new MutableDouble(0.0);
            MutableDouble mutableDouble3 = new MutableDouble(Double.POSITIVE_INFINITY);
            this.blendingData.forEach((long_, blendingData) -> {
                blendingData.iterateHeights(QuartPos.fromSection(ChunkPos.getX(long_)), QuartPos.fromSection(ChunkPos.getZ(long_)), (kx, lx, d) -> {
                    double e = Mth.length((double)(k - kx), (double)(l - lx));
                    if (!(e > (double)HEIGHT_BLENDING_RANGE_CELLS)) {
                        if (e < mutableDouble3.doubleValue()) {
                            mutableDouble3.setValue(e);
                        }

                        double f = 1.0 / (e * e * e * e);
                        mutableDouble2.add(d * f);
                        mutableDouble.add(f);
                    }
                });
            });
            if (mutableDouble3.doubleValue() == Double.POSITIVE_INFINITY) {
                return new BlendingOutput(1.0, 0.0);
            } else {
                double e = mutableDouble2.doubleValue() / mutableDouble.doubleValue();
                double f = Mth.clamp(mutableDouble3.doubleValue() / (double)(HEIGHT_BLENDING_RANGE_CELLS + 1), 0.0, 1.0);
                f = 3.0 * f * f - 2.0 * f * f * f;
                return new BlendingOutput(f, heightToOffset(e));
            }
        }
    }

    private static double heightToOffset(double d) {
        double e = 1.0;
        double f = d + 0.5;
        double g = Mth.positiveModulo(f, 8.0);
        return 1.0 * (32.0 * (f - 128.0) - 3.0 * (f - 120.0) * g + 3.0 * g * g) / (128.0 * (32.0 - 3.0 * g));
    }

    public double blendDensity(DensityFunction.FunctionContext functionContext, double d) {
        int i = QuartPos.fromBlock(functionContext.blockX());
        int j = functionContext.blockY() / 8;
        int k = QuartPos.fromBlock(functionContext.blockZ());
        double e = this.getBlendingDataValue(i, j, k, BlendingData::getDensity);
        if (e != Double.MAX_VALUE) {
            return e;
        } else {
            MutableDouble mutableDouble = new MutableDouble(0.0);
            MutableDouble mutableDouble2 = new MutableDouble(0.0);
            MutableDouble mutableDouble3 = new MutableDouble(Double.POSITIVE_INFINITY);
            this.blendingDataForDensityBlending.forEach((long_, blendingData) -> {
                blendingData.iterateDensities(QuartPos.fromSection(ChunkPos.getX(long_)), QuartPos.fromSection(ChunkPos.getZ(long_)), j - 1, j + 1, (l, m, n, d) -> {
                    double e = Mth.length((double)(i - l), (double)((j - m) * 2), (double)(k - n));
                    if (!(e > 2.0)) {
                        if (e < mutableDouble3.doubleValue()) {
                            mutableDouble3.setValue(e);
                        }

                        double f = 1.0 / (e * e * e * e);
                        mutableDouble2.add(d * f);
                        mutableDouble.add(f);
                    }
                });
            });
            if (mutableDouble3.doubleValue() == Double.POSITIVE_INFINITY) {
                return d;
            } else {
                double f = mutableDouble2.doubleValue() / mutableDouble.doubleValue();
                double g = Mth.clamp(mutableDouble3.doubleValue() / 3.0, 0.0, 1.0);
                return Mth.lerp(g, f, d);
            }
        }
    }

    private double getBlendingDataValue(int i, int j, int k, CellValueGetter cellValueGetter) {
        int l = QuartPos.toSection(i);
        int m = QuartPos.toSection(k);
        boolean bl = (i & 3) == 0;
        boolean bl2 = (k & 3) == 0;
        double d = this.getBlendingDataValue(cellValueGetter, l, m, i, j, k);
        if (d == Double.MAX_VALUE) {
            if (bl && bl2) {
                d = this.getBlendingDataValue(cellValueGetter, l - 1, m - 1, i, j, k);
            }

            if (d == Double.MAX_VALUE) {
                if (bl) {
                    d = this.getBlendingDataValue(cellValueGetter, l - 1, m, i, j, k);
                }

                if (d == Double.MAX_VALUE && bl2) {
                    d = this.getBlendingDataValue(cellValueGetter, l, m - 1, i, j, k);
                }
            }
        }

        return d;
    }

    private double getBlendingDataValue(CellValueGetter cellValueGetter, int i, int j, int k, int l, int m) {
        BlendingData blendingData = (BlendingData)this.blendingData.get(ChunkPos.asLong(i, j));
        return blendingData != null ? cellValueGetter.get(blendingData, k - QuartPos.fromSection(i), l, m - QuartPos.fromSection(j)) : Double.MAX_VALUE;
    }

    public BiomeResolver getBiomeResolver(BiomeResolver biomeResolver) {
        return (i, j, k, sampler) -> {
            Holder<Biome> holder = this.blendBiome(i, k);
            return holder == null ? biomeResolver.getNoiseBiome(i, j, k, sampler) : holder;
        };
    }

    @Nullable
    private Holder<Biome> blendBiome(int i, int j) {
        double d = (double)i + SHIFT_NOISE.getValue((double)i, 0.0, (double)j) * 12.0;
        double e = (double)j + SHIFT_NOISE.getValue((double)j, (double)i, 0.0) * 12.0;
        MutableDouble mutableDouble = new MutableDouble(Double.POSITIVE_INFINITY);
        MutableObject<Holder<Biome>> mutableObject = new MutableObject();
        this.blendingData.forEach((long_, blendingData) -> {
            blendingData.iterateBiomes(QuartPos.fromSection(ChunkPos.getX(long_)), QuartPos.fromSection(ChunkPos.getZ(long_)), (i, j, holder) -> {
                double f = Mth.length(d - (double)i, e - (double)j);
                if (!(f > (double)HEIGHT_BLENDING_RANGE_CELLS)) {
                    if (f < mutableDouble.doubleValue()) {
                        mutableObject.setValue(holder);
                        mutableDouble.setValue(f);
                    }

                }
            });
        });
        if (mutableDouble.doubleValue() == Double.POSITIVE_INFINITY) {
            return null;
        } else {
            double f = Mth.clamp(mutableDouble.doubleValue() / (double)(HEIGHT_BLENDING_RANGE_CELLS + 1), 0.0, 1.0);
            return f > 0.5 ? null : (Holder)mutableObject.getValue();
        }
    }

    public static void generateBorderTicks(WorldGenRegion worldGenRegion, ChunkAccess chunkAccess) {
        ChunkPos chunkPos = chunkAccess.getPos();
        boolean bl = chunkAccess.isOldNoiseGeneration();
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        BlockPos blockPos = new BlockPos(chunkPos.getMinBlockX(), 0, chunkPos.getMinBlockZ());
        int i = BlendingData.AREA_WITH_OLD_GENERATION.getMinBuildHeight();
        int j = BlendingData.AREA_WITH_OLD_GENERATION.getMaxBuildHeight() - 1;
        if (bl) {
            for(int k = 0; k < 16; ++k) {
                for(int l = 0; l < 16; ++l) {
                    generateBorderTick(chunkAccess, mutableBlockPos.setWithOffset(blockPos, k, i - 1, l));
                    generateBorderTick(chunkAccess, mutableBlockPos.setWithOffset(blockPos, k, i, l));
                    generateBorderTick(chunkAccess, mutableBlockPos.setWithOffset(blockPos, k, j, l));
                    generateBorderTick(chunkAccess, mutableBlockPos.setWithOffset(blockPos, k, j + 1, l));
                }
            }
        }

        Iterator var18 = Direction.Plane.HORIZONTAL.iterator();

        while(true) {
            Direction direction;
            do {
                if (!var18.hasNext()) {
                    return;
                }

                direction = (Direction)var18.next();
            } while(worldGenRegion.getChunk(chunkPos.x + direction.getStepX(), chunkPos.z + direction.getStepZ()).isOldNoiseGeneration() == bl);

            int m = direction == Direction.EAST ? 15 : 0;
            int n = direction == Direction.WEST ? 0 : 15;
            int o = direction == Direction.SOUTH ? 15 : 0;
            int p = direction == Direction.NORTH ? 0 : 15;

            for(int q = m; q <= n; ++q) {
                for(int r = o; r <= p; ++r) {
                    int s = Math.min(j, chunkAccess.getHeight(Heightmap.Types.MOTION_BLOCKING, q, r)) + 1;

                    for(int t = i; t < s; ++t) {
                        generateBorderTick(chunkAccess, mutableBlockPos.setWithOffset(blockPos, q, t, r));
                    }
                }
            }
        }
    }

    private static void generateBorderTick(ChunkAccess chunkAccess, BlockPos blockPos) {
        BlockState blockState = chunkAccess.getBlockState(blockPos);
        if (blockState.is(BlockTags.LEAVES)) {
            chunkAccess.markPosForPostprocessing(blockPos);
        }

        FluidState fluidState = chunkAccess.getFluidState(blockPos);
        if (!fluidState.isEmpty()) {
            chunkAccess.markPosForPostprocessing(blockPos);
        }

    }

    public static void addAroundOldChunksCarvingMaskFilter(WorldGenLevel worldGenLevel, ProtoChunk protoChunk) {
        ChunkPos chunkPos = protoChunk.getPos();
        DistanceGetter distanceGetter = makeOldChunkDistanceGetter(protoChunk.isOldNoiseGeneration(), BlendingData.sideByGenerationAge(worldGenLevel, chunkPos.x, chunkPos.z, true));
        if (distanceGetter != null) {
            CarvingMask.Mask mask = (i, j, k) -> {
                double d = (double)i + 0.5 + SHIFT_NOISE.getValue((double)i, (double)j, (double)k) * 4.0;
                double e = (double)j + 0.5 + SHIFT_NOISE.getValue((double)j, (double)k, (double)i) * 4.0;
                double f = (double)k + 0.5 + SHIFT_NOISE.getValue((double)k, (double)i, (double)j) * 4.0;
                return distanceGetter.getDistance(d, e, f) < 4.0;
            };
            Stream var10000 = Stream.of(GenerationStep.Carving.values());
            Objects.requireNonNull(protoChunk);
            var10000.map(protoChunk::getOrCreateCarvingMask).forEach((carvingMask) -> {
                carvingMask.setAdditionalMask(mask);
            });
        }
    }

    @Nullable
    public static DistanceGetter makeOldChunkDistanceGetter(boolean bl, Set<Direction8> set) {
        if (!bl && set.isEmpty()) {
            return null;
        } else {
            List<DistanceGetter> list = Lists.newArrayList();
            if (bl) {
                list.add(makeOffsetOldChunkDistanceGetter((Direction8)null));
            }

            set.forEach((direction8) -> {
                list.add(makeOffsetOldChunkDistanceGetter(direction8));
            });
            return (d, e, f) -> {
                double g = Double.POSITIVE_INFINITY;
                Iterator var9 = list.iterator();

                while(var9.hasNext()) {
                    DistanceGetter distanceGetter = (DistanceGetter)var9.next();
                    double h = distanceGetter.getDistance(d, e, f);
                    if (h < g) {
                        g = h;
                    }
                }

                return g;
            };
        }
    }

    private static DistanceGetter makeOffsetOldChunkDistanceGetter(@Nullable Direction8 direction8) {
        double d = 0.0;
        double e = 0.0;
        Direction direction;
        if (direction8 != null) {
            for(Iterator var5 = direction8.getDirections().iterator(); var5.hasNext(); e += (double)(direction.getStepZ() * 16)) {
                direction = (Direction)var5.next();
                d += (double)(direction.getStepX() * 16);
            }
        }

        return (f, g, h) -> {
            return distanceToCube(f - 8.0 - d, g - OLD_CHUNK_CENTER_Y, h - 8.0 - e, 8.0, OLD_CHUNK_Y_RADIUS, 8.0);
        };
    }

    private static double distanceToCube(double d, double e, double f, double g, double h, double i) {
        double j = Math.abs(d) - g;
        double k = Math.abs(e) - h;
        double l = Math.abs(f) - i;
        return Mth.length(Math.max(0.0, j), Math.max(0.0, k), Math.max(0.0, l));
    }

    static {
        SHIFT_NOISE = NormalNoise.create(new XoroshiroRandomSource(42L), (NormalNoise.NoiseParameters)BuiltinRegistries.NOISE.getOrThrow(Noises.SHIFT));
        HEIGHT_BLENDING_RANGE_CELLS = QuartPos.fromSection(7) - 1;
        HEIGHT_BLENDING_RANGE_CHUNKS = QuartPos.toSection(HEIGHT_BLENDING_RANGE_CELLS + 3);
        DENSITY_BLENDING_RANGE_CHUNKS = QuartPos.toSection(5);
        OLD_CHUNK_Y_RADIUS = (double)BlendingData.AREA_WITH_OLD_GENERATION.getHeight() / 2.0;
        OLD_CHUNK_CENTER_Y = (double)BlendingData.AREA_WITH_OLD_GENERATION.getMinBuildHeight() + OLD_CHUNK_Y_RADIUS;
    }

    interface CellValueGetter {
        double get(BlendingData var1, int var2, int var3, int var4);
    }

    public static record BlendingOutput(double alpha, double blendingOffset) {
        public BlendingOutput(double d, double e) {
            this.alpha = d;
            this.blendingOffset = e;
        }

        public double alpha() {
            return this.alpha;
        }

        public double blendingOffset() {
            return this.blendingOffset;
        }
    }

    public interface DistanceGetter {
        double getDistance(double var1, double var3, double var5);
    }
}

