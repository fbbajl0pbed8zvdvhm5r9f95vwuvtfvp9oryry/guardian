package net.minecraft.world.level.levelgen.blending;

import com.google.common.primitives.Doubles;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.DoubleStream;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction8;
import net.minecraft.core.QuartPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;

public class BlendingData {
    private static final double BLENDING_DENSITY_FACTOR = 0.1;
    protected static final LevelHeightAccessor AREA_WITH_OLD_GENERATION = new LevelHeightAccessor() {
        public int getHeight() {
            return 256;
        }

        public int getMinBuildHeight() {
            return 0;
        }
    };
    protected static final int CELL_WIDTH = 4;
    protected static final int CELL_HEIGHT = 8;
    protected static final int CELL_RATIO = 2;
    private static final int CELLS_PER_SECTION_Y = 2;
    private static final int QUARTS_PER_SECTION = QuartPos.fromBlock(16);
    private static final int CELL_HORIZONTAL_MAX_INDEX_INSIDE;
    private static final int CELL_HORIZONTAL_MAX_INDEX_OUTSIDE;
    private static final int CELL_COLUMN_INSIDE_COUNT;
    private static final int CELL_COLUMN_OUTSIDE_COUNT;
    private static final int CELL_COLUMN_COUNT;
    private static final int CELL_HORIZONTAL_FLOOR_COUNT;
    private static final List<Block> SURFACE_BLOCKS;
    protected static final double NO_VALUE = Double.MAX_VALUE;
    private final boolean oldNoise;
    private boolean hasCalculatedData;
    private final boolean hasSavedHeights;
    private final double[] heights;
    private final transient double[][] densities;
    private final transient double[] floorDensities;
    private static final Codec<double[]> DOUBLE_ARRAY_CODEC;
    public static final Codec<BlendingData> CODEC;

    private static DataResult<BlendingData> validateArraySize(BlendingData blendingData) {
        return blendingData.heights.length != CELL_COLUMN_COUNT ? DataResult.error("heights has to be of length " + CELL_COLUMN_COUNT) : DataResult.success(blendingData);
    }

    private BlendingData(boolean bl, Optional<double[]> optional) {
        this.oldNoise = bl;
        this.heights = (double[])optional.orElse((double[])Util.make(new double[CELL_COLUMN_COUNT], (ds) -> {
            Arrays.fill(ds, Double.MAX_VALUE);
        }));
        this.hasSavedHeights = optional.isPresent();
        this.densities = new double[CELL_COLUMN_COUNT][];
        this.floorDensities = new double[CELL_HORIZONTAL_FLOOR_COUNT * CELL_HORIZONTAL_FLOOR_COUNT];
    }

    public boolean oldNoise() {
        return this.oldNoise;
    }

    @Nullable
    public static BlendingData getOrUpdateBlendingData(WorldGenRegion worldGenRegion, int i, int j) {
        ChunkAccess chunkAccess = worldGenRegion.getChunk(i, j);
        BlendingData blendingData = chunkAccess.getBlendingData();
        if (blendingData != null && blendingData.oldNoise()) {
            blendingData.calculateData(chunkAccess, sideByGenerationAge(worldGenRegion, i, j, false));
            return blendingData;
        } else {
            return null;
        }
    }

    public static Set<Direction8> sideByGenerationAge(WorldGenLevel worldGenLevel, int i, int j, boolean bl) {
        Set<Direction8> set = EnumSet.noneOf(Direction8.class);
        Direction8[] var5 = Direction8.values();
        int var6 = var5.length;

        for(int var7 = 0; var7 < var6; ++var7) {
            Direction8 direction8 = var5[var7];
            int k = i;
            int l = j;

            Direction direction;
            for(Iterator var11 = direction8.getDirections().iterator(); var11.hasNext(); l += direction.getStepZ()) {
                direction = (Direction)var11.next();
                k += direction.getStepX();
            }

            if (worldGenLevel.getChunk(k, l).isOldNoiseGeneration() == bl) {
                set.add(direction8);
            }
        }

        return set;
    }

    private void calculateData(ChunkAccess chunkAccess, Set<Direction8> set) {
        if (!this.hasCalculatedData) {
            BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos(0, AREA_WITH_OLD_GENERATION.getMinBuildHeight(), 0);

            int m;
            for(m = 0; m < this.floorDensities.length; ++m) {
                mutableBlockPos.setX(Math.max(QuartPos.toBlock(this.getFloorX(m)), 15));
                mutableBlockPos.setZ(Math.max(QuartPos.toBlock(this.getFloorZ(m)), 15));
                this.floorDensities[m] = isGround(chunkAccess, mutableBlockPos) ? 1.0 : -1.0;
            }

            if (set.contains(Direction8.NORTH) || set.contains(Direction8.WEST) || set.contains(Direction8.NORTH_WEST)) {
                this.addValuesForColumn(getInsideIndex(0, 0), chunkAccess, 0, 0);
            }

            if (set.contains(Direction8.NORTH)) {
                for(m = 1; m < QUARTS_PER_SECTION; ++m) {
                    this.addValuesForColumn(getInsideIndex(m, 0), chunkAccess, 4 * m, 0);
                }
            }

            if (set.contains(Direction8.WEST)) {
                for(m = 1; m < QUARTS_PER_SECTION; ++m) {
                    this.addValuesForColumn(getInsideIndex(0, m), chunkAccess, 0, 4 * m);
                }
            }

            if (set.contains(Direction8.EAST)) {
                for(m = 1; m < QUARTS_PER_SECTION; ++m) {
                    this.addValuesForColumn(getOutsideIndex(CELL_HORIZONTAL_MAX_INDEX_OUTSIDE, m), chunkAccess, 15, 4 * m);
                }
            }

            if (set.contains(Direction8.SOUTH)) {
                for(m = 0; m < QUARTS_PER_SECTION; ++m) {
                    this.addValuesForColumn(getOutsideIndex(m, CELL_HORIZONTAL_MAX_INDEX_OUTSIDE), chunkAccess, 4 * m, 15);
                }
            }

            if (set.contains(Direction8.EAST) && set.contains(Direction8.NORTH_EAST)) {
                this.addValuesForColumn(getOutsideIndex(CELL_HORIZONTAL_MAX_INDEX_OUTSIDE, 0), chunkAccess, 15, 0);
            }

            if (set.contains(Direction8.EAST) && set.contains(Direction8.SOUTH) && set.contains(Direction8.SOUTH_EAST)) {
                this.addValuesForColumn(getOutsideIndex(CELL_HORIZONTAL_MAX_INDEX_OUTSIDE, CELL_HORIZONTAL_MAX_INDEX_OUTSIDE), chunkAccess, 15, 15);
            }

            this.hasCalculatedData = true;
        }
    }

    private void addValuesForColumn(int i, ChunkAccess chunkAccess, int j, int k) {
        if (!this.hasSavedHeights) {
            this.heights[i] = (double)getHeightAtXZ(chunkAccess, j, k);
        }

        this.densities[i] = getDensityColumn(chunkAccess, j, k, Mth.floor(this.heights[i]));
    }

    private static int getHeightAtXZ(ChunkAccess chunkAccess, int i, int j) {
        int l;
        if (chunkAccess.hasPrimedHeightmap(Heightmap.Types.WORLD_SURFACE_WG)) {
            l = Math.min(chunkAccess.getHeight(Heightmap.Types.WORLD_SURFACE_WG, i, j) + 1, AREA_WITH_OLD_GENERATION.getMaxBuildHeight());
        } else {
            l = AREA_WITH_OLD_GENERATION.getMaxBuildHeight();
        }

        int m = AREA_WITH_OLD_GENERATION.getMinBuildHeight();
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos(i, l, j);

        do {
            if (mutableBlockPos.getY() <= m) {
                return m;
            }

            mutableBlockPos.move(Direction.DOWN);
        } while(!SURFACE_BLOCKS.contains(chunkAccess.getBlockState(mutableBlockPos).getBlock()));

        return mutableBlockPos.getY();
    }

    private static double read1(ChunkAccess chunkAccess, BlockPos.MutableBlockPos mutableBlockPos) {
        return isGround(chunkAccess, mutableBlockPos.move(Direction.DOWN)) ? 1.0 : -1.0;
    }

    private static double read7(ChunkAccess chunkAccess, BlockPos.MutableBlockPos mutableBlockPos) {
        double d = 0.0;

        for(int i = 0; i < 7; ++i) {
            d += read1(chunkAccess, mutableBlockPos);
        }

        return d;
    }

    private static double[] getDensityColumn(ChunkAccess chunkAccess, int i, int j, int k) {
        double[] ds = new double[cellCountPerColumn()];
        Arrays.fill(ds, -1.0);
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos(i, AREA_WITH_OLD_GENERATION.getMaxBuildHeight(), j);
        double d = read7(chunkAccess, mutableBlockPos);

        int m;
        double g;
        double h;
        for(m = ds.length - 2; m >= 0; --m) {
            g = read1(chunkAccess, mutableBlockPos);
            h = read7(chunkAccess, mutableBlockPos);
            ds[m] = (d + g + h) / 15.0;
            d = h;
        }

        m = Mth.intFloorDiv(k, 8);
        if (m >= 1) {
            g = ((double)k + 0.5) % 8.0 / 8.0;
            h = (1.0 - g) / g;
            double n = Math.max(h, 1.0) * 0.25;
            ds[m] = -h / n;
            ds[m - 1] = 1.0 / n;
        }

        return ds;
    }

    private static boolean isGround(ChunkAccess chunkAccess, BlockPos blockPos) {
        BlockState blockState = chunkAccess.getBlockState(blockPos);
        if (blockState.isAir()) {
            return false;
        } else if (blockState.is(BlockTags.LEAVES)) {
            return false;
        } else if (blockState.is(BlockTags.LOGS)) {
            return false;
        } else if (!blockState.is(Blocks.BROWN_MUSHROOM_BLOCK) && !blockState.is(Blocks.RED_MUSHROOM_BLOCK)) {
            return !blockState.getCollisionShape(chunkAccess, blockPos).isEmpty();
        } else {
            return false;
        }
    }

    protected double getHeight(int i, int j, int k) {
        if (i != CELL_HORIZONTAL_MAX_INDEX_OUTSIDE && k != CELL_HORIZONTAL_MAX_INDEX_OUTSIDE) {
            return i != 0 && k != 0 ? Double.MAX_VALUE : this.heights[getInsideIndex(i, k)];
        } else {
            return this.heights[getOutsideIndex(i, k)];
        }
    }

    private static double getDensity(@Nullable double[] ds, int i) {
        if (ds == null) {
            return Double.MAX_VALUE;
        } else {
            int j = i - getColumnMinY();
            return j >= 0 && j < ds.length ? ds[j] * 0.1 : Double.MAX_VALUE;
        }
    }

    protected double getDensity(int i, int j, int k) {
        if (j == getMinY()) {
            return this.floorDensities[this.getFloorIndex(i, k)] * 0.1;
        } else if (i != CELL_HORIZONTAL_MAX_INDEX_OUTSIDE && k != CELL_HORIZONTAL_MAX_INDEX_OUTSIDE) {
            return i != 0 && k != 0 ? Double.MAX_VALUE : getDensity(this.densities[getInsideIndex(i, k)], j);
        } else {
            return getDensity(this.densities[getOutsideIndex(i, k)], j);
        }
    }

    protected void iterateHeights(int i, int j, HeightConsumer heightConsumer) {
        for(int k = 0; k < this.densities.length; ++k) {
            double d = this.heights[k];
            if (d != Double.MAX_VALUE) {
                heightConsumer.consume(i + getX(k), j + getZ(k), d);
            }
        }

    }

    protected void iterateDensities(int i, int j, int k, int l, DensityConsumer densityConsumer) {
        int m = getColumnMinY();
        int n = Math.max(0, k - m);
        int o = Math.min(cellCountPerColumn(), l - m);

        int t;
        int q;
        for(t = 0; t < this.densities.length; ++t) {
            double[] ds = this.densities[t];
            if (ds != null) {
                q = i + getX(t);
                int r = j + getZ(t);

                for(int s = n; s < o; ++s) {
                    densityConsumer.consume(q, s + m, r, ds[s] * 0.1);
                }
            }
        }

        if (m >= k && m <= l) {
            for(t = 0; t < this.floorDensities.length; ++t) {
                int u = this.getFloorX(t);
                q = this.getFloorZ(t);
                densityConsumer.consume(u, m, q, this.floorDensities[t] * 0.1);
            }
        }

    }

    private int getFloorIndex(int i, int j) {
        return i * CELL_HORIZONTAL_FLOOR_COUNT + j;
    }

    private int getFloorX(int i) {
        return i / CELL_HORIZONTAL_FLOOR_COUNT;
    }

    private int getFloorZ(int i) {
        return i % CELL_HORIZONTAL_FLOOR_COUNT;
    }

    private static int cellCountPerColumn() {
        return AREA_WITH_OLD_GENERATION.getSectionsCount() * 2;
    }

    private static int getColumnMinY() {
        return getMinY() + 1;
    }

    private static int getMinY() {
        return AREA_WITH_OLD_GENERATION.getMinSection() * 2;
    }

    private static int getInsideIndex(int i, int j) {
        return CELL_HORIZONTAL_MAX_INDEX_INSIDE - i + j;
    }

    private static int getOutsideIndex(int i, int j) {
        return CELL_COLUMN_INSIDE_COUNT + i + CELL_HORIZONTAL_MAX_INDEX_OUTSIDE - j;
    }

    private static int getX(int i) {
        if (i < CELL_COLUMN_INSIDE_COUNT) {
            return zeroIfNegative(CELL_HORIZONTAL_MAX_INDEX_INSIDE - i);
        } else {
            int j = i - CELL_COLUMN_INSIDE_COUNT;
            return CELL_HORIZONTAL_MAX_INDEX_OUTSIDE - zeroIfNegative(CELL_HORIZONTAL_MAX_INDEX_OUTSIDE - j);
        }
    }

    private static int getZ(int i) {
        if (i < CELL_COLUMN_INSIDE_COUNT) {
            return zeroIfNegative(i - CELL_HORIZONTAL_MAX_INDEX_INSIDE);
        } else {
            int j = i - CELL_COLUMN_INSIDE_COUNT;
            return CELL_HORIZONTAL_MAX_INDEX_OUTSIDE - zeroIfNegative(j - CELL_HORIZONTAL_MAX_INDEX_OUTSIDE);
        }
    }

    private static int zeroIfNegative(int i) {
        return i & ~(i >> 31);
    }

    static {
        CELL_HORIZONTAL_MAX_INDEX_INSIDE = QUARTS_PER_SECTION - 1;
        CELL_HORIZONTAL_MAX_INDEX_OUTSIDE = QUARTS_PER_SECTION;
        CELL_COLUMN_INSIDE_COUNT = 2 * CELL_HORIZONTAL_MAX_INDEX_INSIDE + 1;
        CELL_COLUMN_OUTSIDE_COUNT = 2 * CELL_HORIZONTAL_MAX_INDEX_OUTSIDE + 1;
        CELL_COLUMN_COUNT = CELL_COLUMN_INSIDE_COUNT + CELL_COLUMN_OUTSIDE_COUNT;
        CELL_HORIZONTAL_FLOOR_COUNT = QUARTS_PER_SECTION + 1;
        SURFACE_BLOCKS = List.of(Blocks.PODZOL, Blocks.GRAVEL, Blocks.GRASS_BLOCK, Blocks.STONE, Blocks.COARSE_DIRT, Blocks.SAND, Blocks.RED_SAND, Blocks.MYCELIUM, Blocks.SNOW_BLOCK, Blocks.TERRACOTTA, Blocks.DIRT);
        DOUBLE_ARRAY_CODEC = Codec.DOUBLE.listOf().xmap(Doubles::toArray, Doubles::asList);
        CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(Codec.BOOL.fieldOf("old_noise").forGetter(BlendingData::oldNoise), DOUBLE_ARRAY_CODEC.optionalFieldOf("heights").forGetter((blendingData) -> {
                return DoubleStream.of(blendingData.heights).anyMatch((d) -> {
                    return d != Double.MAX_VALUE;
                }) ? Optional.of(blendingData.heights) : Optional.empty();
            })).apply(instance, (BiFunction)(BlendingData::new));
        }).comapFlatMap(BlendingData::validateArraySize, Function.identity());
    }

    protected interface HeightConsumer {
        void consume(int var1, int var2, double var3);
    }

    protected interface DensityConsumer {
        void consume(int var1, int var2, int var3, double var4);
    }
}

