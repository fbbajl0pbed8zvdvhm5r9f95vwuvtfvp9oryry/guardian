package net.minecraft.world.level.levelgen.blending;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.List;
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
        @Override
        public Blender.BlendingOutput blendOffsetAndFactor(int i, int j) {
            return new Blender.BlendingOutput(1.0, 0.0);
        }

        @Override
        public double blendDensity(DensityFunction.FunctionContext context, double value) {
            return value;
        }

        @Override
        public BiomeResolver getBiomeResolver(BiomeResolver biomeResolver) {
            return biomeResolver;
        }
    };
    private static final NormalNoise SHIFT_NOISE = NormalNoise.create(new XoroshiroRandomSource(42L), BuiltinRegistries.NOISE.getOrThrow(Noises.SHIFT));
    private static final int HEIGHT_BLENDING_RANGE_CELLS = QuartPos.fromSection(7) - 1;
    private static final int HEIGHT_BLENDING_RANGE_CHUNKS = QuartPos.toSection(HEIGHT_BLENDING_RANGE_CELLS + 3);
    private static final int DENSITY_BLENDING_RANGE_CELLS = 2;
    private static final int DENSITY_BLENDING_RANGE_CHUNKS = QuartPos.toSection(5);
    private static final double OLD_CHUNK_Y_RADIUS = BlendingData.AREA_WITH_OLD_GENERATION.getHeight() / 2.0;
    private static final double OLD_CHUNK_CENTER_Y = BlendingData.AREA_WITH_OLD_GENERATION.getMinBuildHeight() + OLD_CHUNK_Y_RADIUS;
    private static final double OLD_CHUNK_XZ_RADIUS = 8.0;
    private final Long2ObjectOpenHashMap<BlendingData> blendingData;
    private final Long2ObjectOpenHashMap<BlendingData> blendingDataForDensityBlending;

    public static Blender empty() {
        return EMPTY;
    }

    public static Blender of(@Nullable WorldGenRegion region) {
        if (region == null) {
            return EMPTY;
        }

        Long2ObjectOpenHashMap<BlendingData> long2ObjectOpenHashMap = new Long2ObjectOpenHashMap<>();
        Long2ObjectOpenHashMap<BlendingData> long2ObjectOpenHashMap2 = new Long2ObjectOpenHashMap<>();
        ChunkPos chunkPos = region.getCenter();

        for (int i = -HEIGHT_BLENDING_RANGE_CHUNKS; i <= HEIGHT_BLENDING_RANGE_CHUNKS; i++) {
            for (int j = -HEIGHT_BLENDING_RANGE_CHUNKS; j <= HEIGHT_BLENDING_RANGE_CHUNKS; j++) {
                int k = chunkPos.x + i;
                int l = chunkPos.z + j;
                BlendingData blendingData = BlendingData.getOrUpdateBlendingData(region, k, l);
                if (blendingData != null) {
                    long2ObjectOpenHashMap.put(ChunkPos.asLong(k, l), blendingData);
                    if (i >= -DENSITY_BLENDING_RANGE_CHUNKS
                        && i <= DENSITY_BLENDING_RANGE_CHUNKS
                        && j >= -DENSITY_BLENDING_RANGE_CHUNKS
                        && j <= DENSITY_BLENDING_RANGE_CHUNKS) {
                        long2ObjectOpenHashMap2.put(ChunkPos.asLong(k, l), blendingData);
                    }
                }
            }
        }

        return long2ObjectOpenHashMap.isEmpty() && long2ObjectOpenHashMap2.isEmpty() ? EMPTY : new Blender(long2ObjectOpenHashMap, long2ObjectOpenHashMap2);
    }

    Blender(Long2ObjectOpenHashMap<BlendingData> blendingData, Long2ObjectOpenHashMap<BlendingData> blendingDataForDensityBlending) {
        this.blendingData = blendingData;
        this.blendingDataForDensityBlending = blendingDataForDensityBlending;
    }

    public Blender.BlendingOutput blendOffsetAndFactor(int i, int j) {
        int k = QuartPos.fromBlock(i);
        int l = QuartPos.fromBlock(j);
        double d = this.getBlendingDataValue(k, 0, l, BlendingData::getHeight);
        if (d != Double.MAX_VALUE) {
            return new Blender.BlendingOutput(0.0, heightToOffset(d));
        }

        MutableDouble mutableDouble = new MutableDouble(0.0);
        MutableDouble mutableDouble2 = new MutableDouble(0.0);
        MutableDouble mutableDouble3 = new MutableDouble(Double.POSITIVE_INFINITY);
        this.blendingData
            .forEach(
                (long_, blendingData) -> blendingData.iterateHeights(
                    QuartPos.fromSection(ChunkPos.getX(long_)), QuartPos.fromSection(ChunkPos.getZ(long_)), (kx, lx, dx) -> {
                        double ex = Mth.length(k - kx, l - lx);
                        if (!(ex > HEIGHT_BLENDING_RANGE_CELLS)) {
                            if (ex < mutableDouble3.doubleValue()) {
                                mutableDouble3.setValue(ex);
                            }

                            double fx = 1.0 / (ex * ex * ex * ex);
                            mutableDouble2.add(dx * fx);
                            mutableDouble.add(fx);
                        }
                    }
                )
            );
        if (mutableDouble3.doubleValue() == Double.POSITIVE_INFINITY) {
            return new Blender.BlendingOutput(1.0, 0.0);
        }

        double e = mutableDouble2.doubleValue() / mutableDouble.doubleValue();
        double f = Mth.clamp(mutableDouble3.doubleValue() / (HEIGHT_BLENDING_RANGE_CELLS + 1), 0.0, 1.0);
        f = 3.0 * f * f - 2.0 * f * f * f;
        return new Blender.BlendingOutput(f, heightToOffset(e));
    }

    private static double heightToOffset(double height) {
        double d = 1.0;
        double e = height + 0.5;
        double f = Mth.positiveModulo(e, 8.0);
        return 1.0 * (32.0 * (e - 128.0) - 3.0 * (e - 120.0) * f + 3.0 * f * f) / (128.0 * (32.0 - 3.0 * f));
    }

    public double blendDensity(DensityFunction.FunctionContext context, double value) {
        int i = QuartPos.fromBlock(context.blockX());
        int j = context.blockY() / 8;
        int k = QuartPos.fromBlock(context.blockZ());
        double d = this.getBlendingDataValue(i, j, k, BlendingData::getDensity);
        if (d != Double.MAX_VALUE) {
            return d;
        }

        MutableDouble mutableDouble = new MutableDouble(0.0);
        MutableDouble mutableDouble2 = new MutableDouble(0.0);
        MutableDouble mutableDouble3 = new MutableDouble(Double.POSITIVE_INFINITY);
        this.blendingDataForDensityBlending
            .forEach(
                (long_, blendingData) -> blendingData.iterateDensities(
                    QuartPos.fromSection(ChunkPos.getX(long_)), QuartPos.fromSection(ChunkPos.getZ(long_)), j - 1, j + 1, (l, m, n, dx) -> {
                        double ex = Mth.length(i - l, (j - m) * 2, k - n);
                        if (!(ex > 2.0)) {
                            if (ex < mutableDouble3.doubleValue()) {
                                mutableDouble3.setValue(ex);
                            }

                            double fx = 1.0 / (ex * ex * ex * ex);
                            mutableDouble2.add(dx * fx);
                            mutableDouble.add(fx);
                        }
                    }
                )
            );
        if (mutableDouble3.doubleValue() == Double.POSITIVE_INFINITY) {
            return value;
        }

        double e = mutableDouble2.doubleValue() / mutableDouble.doubleValue();
        double f = Mth.clamp(mutableDouble3.doubleValue() / 3.0, 0.0, 1.0);
        return Mth.lerp(f, e, value);
    }

    private double getBlendingDataValue(int i, int j, int k, Blender.CellValueGetter cellValueGetter) {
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

    private double getBlendingDataValue(Blender.CellValueGetter cellValueGetter, int i, int j, int k, int l, int m) {
        BlendingData blendingData = this.blendingData.get(ChunkPos.asLong(i, j));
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
        double d = i + SHIFT_NOISE.getValue(i, 0.0, j) * 12.0;
        double e = j + SHIFT_NOISE.getValue(j, i, 0.0) * 12.0;
        MutableDouble mutableDouble = new MutableDouble(Double.POSITIVE_INFINITY);
        MutableObject<Holder<Biome>> mutableObject = new MutableObject<>();
        this.blendingData
            .forEach(
                (long_, blendingData) -> blendingData.iterateBiomes(
                    QuartPos.fromSection(ChunkPos.getX(long_)), QuartPos.fromSection(ChunkPos.getZ(long_)), (ix, jx, holder) -> {
                        double fx = Mth.length(d - ix, e - jx);
                        if (!(fx > HEIGHT_BLENDING_RANGE_CELLS)) {
                            if (fx < mutableDouble.doubleValue()) {
                                mutableObject.setValue(holder);
                                mutableDouble.setValue(fx);
                            }
                        }
                    }
                )
            );
        if (mutableDouble.doubleValue() == Double.POSITIVE_INFINITY) {
            return null;
        }

        double f = Mth.clamp(mutableDouble.doubleValue() / (HEIGHT_BLENDING_RANGE_CELLS + 1), 0.0, 1.0);
        return f > 0.5 ? null : mutableObject.getValue();
    }

    public static void generateBorderTicks(WorldGenRegion region, ChunkAccess chunk) {
        ChunkPos chunkPos = chunk.getPos();
        boolean bl = chunk.isOldNoiseGeneration();
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        BlockPos blockPos = new BlockPos(chunkPos.getMinBlockX(), 0, chunkPos.getMinBlockZ());
        int i = BlendingData.AREA_WITH_OLD_GENERATION.getMinBuildHeight();
        int j = BlendingData.AREA_WITH_OLD_GENERATION.getMaxBuildHeight() - 1;
        if (bl) {
            for (int k = 0; k < 16; k++) {
                for (int l = 0; l < 16; l++) {
                    generateBorderTick(chunk, mutableBlockPos.setWithOffset(blockPos, k, i - 1, l));
                    generateBorderTick(chunk, mutableBlockPos.setWithOffset(blockPos, k, i, l));
                    generateBorderTick(chunk, mutableBlockPos.setWithOffset(blockPos, k, j, l));
                    generateBorderTick(chunk, mutableBlockPos.setWithOffset(blockPos, k, j + 1, l));
                }
            }
        }

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (region.getChunk(chunkPos.x + direction.getStepX(), chunkPos.z + direction.getStepZ()).isOldNoiseGeneration() != bl) {
                int m = direction == Direction.EAST ? 15 : 0;
                int n = direction == Direction.WEST ? 0 : 15;
                int o = direction == Direction.SOUTH ? 15 : 0;
                int p = direction == Direction.NORTH ? 0 : 15;

                for (int q = m; q <= n; q++) {
                    for (int r = o; r <= p; r++) {
                        int s = Math.min(j, chunk.getHeight(Heightmap.Types.MOTION_BLOCKING, q, r)) + 1;

                        for (int t = i; t < s; t++) {
                            generateBorderTick(chunk, mutableBlockPos.setWithOffset(blockPos, q, t, r));
                        }
                    }
                }
            }
        }
    }

    private static void generateBorderTick(ChunkAccess chunk, BlockPos pos) {
        BlockState blockState = chunk.getBlockState(pos);
        if (blockState.is(BlockTags.LEAVES)) {
            chunk.markPosForPostprocessing(pos);
        }

        FluidState fluidState = chunk.getFluidState(pos);
        if (!fluidState.isEmpty()) {
            chunk.markPosForPostprocessing(pos);
        }
    }

    public static void addAroundOldChunksCarvingMaskFilter(WorldGenLevel level, ProtoChunk protoChunk) {
        ChunkPos chunkPos = protoChunk.getPos();
        Blender.DistanceGetter distanceGetter = makeOldChunkDistanceGetter(
            protoChunk.isOldNoiseGeneration(), BlendingData.sideByGenerationAge(level, chunkPos.x, chunkPos.z, true)
        );
        if (distanceGetter != null) {
            CarvingMask.Mask mask = (i, j, k) -> {
                double d = i + 0.5 + SHIFT_NOISE.getValue(i, j, k) * 4.0;
                double e = j + 0.5 + SHIFT_NOISE.getValue(j, k, i) * 4.0;
                double f = k + 0.5 + SHIFT_NOISE.getValue(k, i, j) * 4.0;
                return distanceGetter.getDistance(d, e, f) < 4.0;
            };
            Stream.of(GenerationStep.Carving.values()).map(protoChunk::getOrCreateCarvingMask).forEach(carvingMask -> carvingMask.setAdditionalMask(mask));
        }
    }

    @Nullable
    public static Blender.DistanceGetter makeOldChunkDistanceGetter(boolean bl, Set<Direction8> set) {
        if (!bl && set.isEmpty()) {
            return null;
        }

        List<Blender.DistanceGetter> list = Lists.newArrayList();
        if (bl) {
            list.add(makeOffsetOldChunkDistanceGetter(null));
        }

        set.forEach(direction8 -> list.add(makeOffsetOldChunkDistanceGetter(direction8)));
        return (d, e, f) -> {
            double g = Double.POSITIVE_INFINITY;

            for (Blender.DistanceGetter distanceGetter : list) {
                double h = distanceGetter.getDistance(d, e, f);
                if (h < g) {
                    g = h;
                }
            }

            return g;
        };
    }

    private static Blender.DistanceGetter makeOffsetOldChunkDistanceGetter(@Nullable Direction8 direction8) {
        double d = 0.0;
        double e = 0.0;
        if (direction8 != null) {
            for (Direction direction : direction8.getDirections()) {
                d += direction.getStepX() * 16;
                e += direction.getStepZ() * 16;
            }
        }

        double f = d;
        double g = e;
        return (fx, gx, h) -> distanceToCube(fx - 8.0 - f, gx - OLD_CHUNK_CENTER_Y, h - 8.0 - g, 8.0, OLD_CHUNK_Y_RADIUS, 8.0);
    }

    private static double distanceToCube(double d, double e, double f, double g, double h, double i) {
        double j = Math.abs(d) - g;
        double k = Math.abs(e) - h;
        double l = Math.abs(f) - i;
        return Mth.length(Math.max(0.0, j), Math.max(0.0, k), Math.max(0.0, l));
    }

    public record BlendingOutput(double alpha, double blendingOffset) {
    }

    interface CellValueGetter {
        double get(BlendingData blendingData, int i, int j, int k);
    }

    public interface DistanceGetter {
        double getDistance(double d, double e, double f);
    }
}

