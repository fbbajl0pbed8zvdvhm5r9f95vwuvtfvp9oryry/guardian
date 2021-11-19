package net.minecraft.world.level.levelgen.blending;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction8;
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
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.Noises;
import net.minecraft.world.level.levelgen.TerrainInfo;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.minecraft.world.level.material.FluidState;
import org.apache.commons.lang3.mutable.MutableDouble;
import org.apache.commons.lang3.mutable.MutableObject;

public class Blender {
    private static final Blender EMPTY = new Blender((WorldGenRegion)null, List.of(), List.of()) {
        public TerrainInfo blendOffsetAndFactor(int i, int j, TerrainInfo terrainInfo) {
            return terrainInfo;
        }

        public double blendDensity(int i, int j, int k, double d) {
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
    private static final double BLENDING_FACTOR = 10.0;
    private static final double BLENDING_JAGGEDNESS = 0.0;
    private static final double OLD_CHUNK_Y_RADIUS;
    private static final double OLD_CHUNK_CENTER_Y;
    private static final double OLD_CHUNK_XZ_RADIUS = 8.0;
    private final WorldGenRegion region;
    private final List<PositionedBlendingData> heightData;
    private final List<PositionedBlendingData> densityData;

    public static Blender empty() {
        return EMPTY;
    }

    public static Blender of(@Nullable WorldGenRegion worldGenRegion) {
        if (worldGenRegion == null) {
            return EMPTY;
        } else {
            List<PositionedBlendingData> list = Lists.newArrayList();
            List<PositionedBlendingData> list2 = Lists.newArrayList();
            ChunkPos chunkPos = worldGenRegion.getCenter();

            for(int i = -HEIGHT_BLENDING_RANGE_CHUNKS; i <= HEIGHT_BLENDING_RANGE_CHUNKS; ++i) {
                for(int j = -HEIGHT_BLENDING_RANGE_CHUNKS; j <= HEIGHT_BLENDING_RANGE_CHUNKS; ++j) {
                    int k = chunkPos.x + i;
                    int l = chunkPos.z + j;
                    BlendingData blendingData = BlendingData.getOrUpdateBlendingData(worldGenRegion, k, l);
                    if (blendingData != null) {
                        PositionedBlendingData positionedBlendingData = new PositionedBlendingData(k, l, blendingData);
                        list.add(positionedBlendingData);
                        if (i >= -DENSITY_BLENDING_RANGE_CHUNKS && i <= DENSITY_BLENDING_RANGE_CHUNKS && j >= -DENSITY_BLENDING_RANGE_CHUNKS && j <= DENSITY_BLENDING_RANGE_CHUNKS) {
                            list2.add(positionedBlendingData);
                        }
                    }
                }
            }

            if (list.isEmpty() && list2.isEmpty()) {
                return EMPTY;
            } else {
                return new Blender(worldGenRegion, list, list2);
            }
        }
    }

    Blender(WorldGenRegion worldGenRegion, List<PositionedBlendingData> list, List<PositionedBlendingData> list2) {
        this.region = worldGenRegion;
        this.heightData = list;
        this.densityData = list2;
    }

    public TerrainInfo blendOffsetAndFactor(int i, int j, TerrainInfo terrainInfo) {
        int k = QuartPos.fromBlock(i);
        int l = QuartPos.fromBlock(j);
        double d = this.getBlendingDataValue(k, 0, l, BlendingData::getHeight);
        if (d != Double.MAX_VALUE) {
            return new TerrainInfo(heightToOffset(d), 10.0, 0.0);
        } else {
            MutableDouble mutableDouble = new MutableDouble(0.0);
            MutableDouble mutableDouble2 = new MutableDouble(0.0);
            MutableDouble mutableDouble3 = new MutableDouble(Double.POSITIVE_INFINITY);
            Iterator var11 = this.heightData.iterator();

            while(var11.hasNext()) {
                PositionedBlendingData positionedBlendingData = (PositionedBlendingData)var11.next();
                positionedBlendingData.blendingData.iterateHeights(QuartPos.fromSection(positionedBlendingData.chunkX), QuartPos.fromSection(positionedBlendingData.chunkZ), (kx, lx, dx) -> {
                    double e = Mth.length((double)(k - kx), (double)(l - lx));
                    if (!(e > (double)HEIGHT_BLENDING_RANGE_CELLS)) {
                        if (e < mutableDouble3.doubleValue()) {
                            mutableDouble3.setValue(e);
                        }

                        double f = 1.0 / (e * e * e * e);
                        mutableDouble2.add(dx * f);
                        mutableDouble.add(f);
                    }
                });
            }

            if (mutableDouble3.doubleValue() == Double.POSITIVE_INFINITY) {
                return terrainInfo;
            } else {
                double e = mutableDouble2.doubleValue() / mutableDouble.doubleValue();
                double f = Mth.clamp(mutableDouble3.doubleValue() / (double)(HEIGHT_BLENDING_RANGE_CELLS + 1), 0.0, 1.0);
                f = 3.0 * f * f - 2.0 * f * f * f;
                double g = Mth.lerp(f, heightToOffset(e), terrainInfo.offset());
                double h = Mth.lerp(f, 10.0, terrainInfo.factor());
                double m = Mth.lerp(f, 0.0, terrainInfo.jaggedness());
                return new TerrainInfo(g, h, m);
            }
        }
    }

    private static double heightToOffset(double d) {
        double e = 1.0;
        double f = d + 0.5;
        double g = Mth.positiveModulo(f, 8.0);
        return 1.0 * (32.0 * (f - 128.0) - 3.0 * (f - 120.0) * g + 3.0 * g * g) / (128.0 * (32.0 - 3.0 * g));
    }

    public double blendDensity(int i, int j, int k, double d) {
        int l = QuartPos.fromBlock(i);
        int m = j / 8;
        int n = QuartPos.fromBlock(k);
        double e = this.getBlendingDataValue(l, m, n, BlendingData::getDensity);
        if (e != Double.MAX_VALUE) {
            return e;
        } else {
            MutableDouble mutableDouble = new MutableDouble(0.0);
            MutableDouble mutableDouble2 = new MutableDouble(0.0);
            MutableDouble mutableDouble3 = new MutableDouble(Double.POSITIVE_INFINITY);
            Iterator var14 = this.densityData.iterator();

            while(var14.hasNext()) {
                PositionedBlendingData positionedBlendingData = (PositionedBlendingData)var14.next();
                positionedBlendingData.blendingData.iterateDensities(QuartPos.fromSection(positionedBlendingData.chunkX), QuartPos.fromSection(positionedBlendingData.chunkZ), m - 1, m + 1, (lx, mx, nx, dx) -> {
                    double e = Mth.length((double)(l - lx), (double)((m - mx) * 2), (double)(n - nx));
                    if (!(e > 2.0)) {
                        if (e < mutableDouble3.doubleValue()) {
                            mutableDouble3.setValue(e);
                        }

                        double f = 1.0 / (e * e * e * e);
                        mutableDouble2.add(dx * f);
                        mutableDouble.add(f);
                    }
                });
            }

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
        BlendingData blendingData = BlendingData.getOrUpdateBlendingData(this.region, i, j);
        return blendingData != null ? cellValueGetter.get(blendingData, k - QuartPos.fromSection(i), l, m - QuartPos.fromSection(j)) : Double.MAX_VALUE;
    }

    public BiomeResolver getBiomeResolver(BiomeResolver biomeResolver) {
        return (i, j, k, sampler) -> {
            Biome biome = this.blendBiome(i, j, k);
            return biome == null ? biomeResolver.getNoiseBiome(i, j, k, sampler) : biome;
        };
    }

    @Nullable
    private Biome blendBiome(int i, int j, int k) {
        double d = (double)i + SHIFT_NOISE.getValue((double)i, 0.0, (double)k) * 12.0;
        double e = (double)k + SHIFT_NOISE.getValue((double)k, (double)i, 0.0) * 12.0;
        MutableDouble mutableDouble = new MutableDouble(Double.POSITIVE_INFINITY);
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        MutableObject<ChunkPos> mutableObject = new MutableObject();
        Iterator var11 = this.heightData.iterator();

        while(var11.hasNext()) {
            PositionedBlendingData positionedBlendingData = (PositionedBlendingData)var11.next();
            positionedBlendingData.blendingData.iterateHeights(QuartPos.fromSection(positionedBlendingData.chunkX), QuartPos.fromSection(positionedBlendingData.chunkZ), (ix, jx, fx) -> {
                double g = Mth.length(d - (double)ix, e - (double)jx);
                if (!(g > (double)HEIGHT_BLENDING_RANGE_CELLS)) {
                    if (g < mutableDouble.doubleValue()) {
                        mutableObject.setValue(new ChunkPos(positionedBlendingData.chunkX, positionedBlendingData.chunkZ));
                        mutableBlockPos.set(ix, QuartPos.fromBlock(Mth.floor(fx)), jx);
                        mutableDouble.setValue(g);
                    }

                }
            });
        }

        if (mutableDouble.doubleValue() == Double.POSITIVE_INFINITY) {
            return null;
        } else {
            double f = Mth.clamp(mutableDouble.doubleValue() / (double)(HEIGHT_BLENDING_RANGE_CELLS + 1), 0.0, 1.0);
            if (f > 0.5) {
                return null;
            } else {
                ChunkAccess chunkAccess = this.region.getChunk(((ChunkPos)mutableObject.getValue()).x, ((ChunkPos)mutableObject.getValue()).z);
                return chunkAccess.getNoiseBiome(Math.min(mutableBlockPos.getX() & 3, 3), mutableBlockPos.getY(), Math.min(mutableBlockPos.getZ() & 3, 3));
            }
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

    static record PositionedBlendingData(int chunkX, int chunkZ, BlendingData blendingData) {
        PositionedBlendingData(int i, int j, BlendingData blendingData) {
            this.chunkX = i;
            this.chunkZ = j;
            this.blendingData = blendingData;
        }

        public int chunkX() {
            return this.chunkX;
        }

        public int chunkZ() {
            return this.chunkZ;
        }

        public BlendingData blendingData() {
            return this.blendingData;
        }
    }

    interface CellValueGetter {
        double get(BlendingData var1, int var2, int var3, int var4);
    }

    public interface DistanceGetter {
        double getDistance(double var1, double var3, double var5);
    }
}

