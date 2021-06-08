package net.minecraft.world.level.levelgen.carver;

import com.google.common.collect.ImmutableSet;
import com.mojang.serialization.Codec;
import java.util.BitSet;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.levelgen.BaseStoneSource;
import net.minecraft.world.level.levelgen.SingleBaseStoneSource;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.apache.commons.lang3.mutable.MutableBoolean;

public abstract class WorldCarver<C extends CarverConfiguration> {
    public static final WorldCarver<CaveCarverConfiguration> CAVE = register("cave", new CaveWorldCarver(CaveCarverConfiguration.CODEC));
    public static final WorldCarver<CaveCarverConfiguration> NETHER_CAVE = register("nether_cave", new NetherWorldCarver(CaveCarverConfiguration.CODEC));
    public static final WorldCarver<CanyonCarverConfiguration> CANYON = register("canyon", new CanyonWorldCarver(CanyonCarverConfiguration.CODEC));
    public static final WorldCarver<CanyonCarverConfiguration> UNDERWATER_CANYON = register(
        "underwater_canyon", new UnderwaterCanyonWorldCarver(CanyonCarverConfiguration.CODEC)
    );
    public static final WorldCarver<CaveCarverConfiguration> UNDERWATER_CAVE = register(
        "underwater_cave", new UnderwaterCaveWorldCarver(CaveCarverConfiguration.CODEC)
    );
    protected static final BaseStoneSource STONE_SOURCE = new SingleBaseStoneSource(Blocks.STONE.defaultBlockState());
    protected static final BlockState AIR = Blocks.AIR.defaultBlockState();
    protected static final BlockState CAVE_AIR = Blocks.CAVE_AIR.defaultBlockState();
    protected static final FluidState WATER = Fluids.WATER.defaultFluidState();
    protected static final FluidState LAVA = Fluids.LAVA.defaultFluidState();
    protected Set<Block> replaceableBlocks = ImmutableSet.of(
        Blocks.STONE,
        Blocks.GRANITE,
        Blocks.DIORITE,
        Blocks.ANDESITE,
        Blocks.DIRT,
        Blocks.COARSE_DIRT,
        Blocks.PODZOL,
        Blocks.GRASS_BLOCK,
        Blocks.TERRACOTTA,
        Blocks.WHITE_TERRACOTTA,
        Blocks.ORANGE_TERRACOTTA,
        Blocks.MAGENTA_TERRACOTTA,
        Blocks.LIGHT_BLUE_TERRACOTTA,
        Blocks.YELLOW_TERRACOTTA,
        Blocks.LIME_TERRACOTTA,
        Blocks.PINK_TERRACOTTA,
        Blocks.GRAY_TERRACOTTA,
        Blocks.LIGHT_GRAY_TERRACOTTA,
        Blocks.CYAN_TERRACOTTA,
        Blocks.PURPLE_TERRACOTTA,
        Blocks.BLUE_TERRACOTTA,
        Blocks.BROWN_TERRACOTTA,
        Blocks.GREEN_TERRACOTTA,
        Blocks.RED_TERRACOTTA,
        Blocks.BLACK_TERRACOTTA,
        Blocks.SANDSTONE,
        Blocks.RED_SANDSTONE,
        Blocks.MYCELIUM,
        Blocks.SNOW,
        Blocks.PACKED_ICE,
        Blocks.DEEPSLATE,
        Blocks.TUFF,
        Blocks.GRANITE,
        Blocks.IRON_ORE,
        Blocks.DEEPSLATE_IRON_ORE,
        Blocks.RAW_IRON_BLOCK,
        Blocks.COPPER_ORE,
        Blocks.DEEPSLATE_COPPER_ORE,
        Blocks.RAW_COPPER_BLOCK
    );
    protected Set<Fluid> liquids = ImmutableSet.of(Fluids.WATER);
    private final Codec<ConfiguredWorldCarver<C>> configuredCodec;

    private static <C extends CarverConfiguration, F extends WorldCarver<C>> F register(String key, F carver) {
        return Registry.register(Registry.CARVER, key, carver);
    }

    public WorldCarver(Codec<C> codec) {
        this.configuredCodec = codec.fieldOf("config").xmap(this::configured, ConfiguredWorldCarver::config).codec();
    }

    public ConfiguredWorldCarver<C> configured(C config) {
        return new ConfiguredWorldCarver<>(this, config);
    }

    public Codec<ConfiguredWorldCarver<C>> configuredCodec() {
        return this.configuredCodec;
    }

    public int getRange() {
        return 4;
    }

    /**
     * Carves blocks in an ellipsoid (more accurately a spheroid), defined by a center (x, y, z) position, with a horizontal and vertical radius (the semi-axies)
     * 
     * @param skipChecker Used to skip certain blocks within the carved region.
     */
    protected boolean carveEllipsoid(
        CarvingContext context,
        C config,
        ChunkAccess chunk,
        Function<BlockPos, Biome> biomeAccessor,
        long seed,
        Aquifer aquifer,
        double x,
        double y,
        double z,
        double horizontalRadius,
        double verticalRadius,
        BitSet carvingMask,
        WorldCarver.CarveSkipChecker skipChecker
    ) {
        ChunkPos chunkPos = chunk.getPos();
        int i = chunkPos.x;
        int j = chunkPos.z;
        Random random = new Random(seed + i + j);
        double d = chunkPos.getMiddleBlockX();
        double e = chunkPos.getMiddleBlockZ();
        double f = 16.0 + horizontalRadius * 2.0;
        if (!(Math.abs(x - d) > f) && !(Math.abs(z - e) > f)) {
            int k = chunkPos.getMinBlockX();
            int l = chunkPos.getMinBlockZ();
            int m = Math.max(Mth.floor(x - horizontalRadius) - k - 1, 0);
            int n = Math.min(Mth.floor(x + horizontalRadius) - k, 15);
            int o = Math.max(Mth.floor(y - verticalRadius) - 1, context.getMinGenY() + 1);
            int p = Math.min(Mth.floor(y + verticalRadius) + 1, context.getMinGenY() + context.getGenDepth() - 8);
            int q = Math.max(Mth.floor(z - horizontalRadius) - l - 1, 0);
            int r = Math.min(Mth.floor(z + horizontalRadius) - l, 15);
            if (!config.aquifersEnabled && this.hasDisallowedLiquid(chunk, m, n, o, p, q, r)) {
                return false;
            }

            boolean bl = false;
            BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
            BlockPos.MutableBlockPos mutableBlockPos2 = new BlockPos.MutableBlockPos();

            for (int s = m; s <= n; s++) {
                int t = chunkPos.getBlockX(s);
                double g = (t + 0.5 - x) / horizontalRadius;

                for (int u = q; u <= r; u++) {
                    int v = chunkPos.getBlockZ(u);
                    double h = (v + 0.5 - z) / horizontalRadius;
                    if (!(g * g + h * h >= 1.0)) {
                        MutableBoolean mutableBoolean = new MutableBoolean(false);

                        for (int w = p; w > o; w--) {
                            double ab = (w - 0.5 - y) / verticalRadius;
                            if (!skipChecker.shouldSkip(context, g, ab, h, w)) {
                                int bb = w - context.getMinGenY();
                                int cb = s | u << 4 | bb << 8;
                                if (!carvingMask.get(cb) || isDebugEnabled(config)) {
                                    carvingMask.set(cb);
                                    mutableBlockPos.set(t, w, v);
                                    bl |= this.carveBlock(
                                        context, config, chunk, biomeAccessor, carvingMask, random, mutableBlockPos, mutableBlockPos2, aquifer, mutableBoolean
                                    );
                                }
                            }
                        }
                    }
                }
            }

            return bl;
        } else {
            return false;
        }
    }

    /**
     * Carves a single block, replacing it with the appropiate state if possible, and handles replacing exposed dirt with grass.
     * 
     * @param pos The position to carve at. The method does not mutate this position.
     * @param checkPos An additional mutable block position object to be used and modified by the method
     * @param reachedSurface Set to true if the block carved was the surface, which is checked as being either grass or mycelium
     */
    protected boolean carveBlock(
        CarvingContext context,
        C config,
        ChunkAccess chunk,
        Function<BlockPos, Biome> biomeAccessor,
        BitSet carvingMask,
        Random random,
        BlockPos.MutableBlockPos pos,
        BlockPos.MutableBlockPos checkPos,
        Aquifer aquifer,
        MutableBoolean reachedSurface
    ) {
        BlockState blockState = chunk.getBlockState(pos);
        BlockState blockState2 = chunk.getBlockState(checkPos.setWithOffset(pos, Direction.UP));
        if (blockState.is(Blocks.GRASS_BLOCK) || blockState.is(Blocks.MYCELIUM)) {
            reachedSurface.setTrue();
        }

        if (!this.canReplaceBlock(blockState, blockState2) && !isDebugEnabled(config)) {
            return false;
        }

        BlockState blockState3 = this.getCarveState(context, config, pos, aquifer);
        if (blockState3 == null) {
            return false;
        }

        chunk.setBlockState(pos, blockState3, false);
        if (reachedSurface.isTrue()) {
            checkPos.setWithOffset(pos, Direction.DOWN);
            if (chunk.getBlockState(checkPos).is(Blocks.DIRT)) {
                chunk.setBlockState(checkPos, biomeAccessor.apply(pos).getGenerationSettings().getSurfaceBuilderConfig().getTopMaterial(), false);
            }
        }

        return true;
    }

    @Nullable
    private BlockState getCarveState(CarvingContext context, C config, BlockPos pos, Aquifer aquifer) {
        if (pos.getY() <= config.lavaLevel.resolveY(context)) {
            return LAVA.createLegacyBlock();
        } else if (!config.aquifersEnabled) {
            return isDebugEnabled(config) ? getDebugState(config, AIR) : AIR;
        } else {
            BlockState blockState = aquifer.computeState(STONE_SOURCE, pos.getX(), pos.getY(), pos.getZ(), 0.0);
            if (blockState == Blocks.STONE.defaultBlockState()) {
                return isDebugEnabled(config) ? config.debugSettings.getBarrierState() : null;
            } else {
                return isDebugEnabled(config) ? getDebugState(config, blockState) : blockState;
            }
        }
    }

    private static BlockState getDebugState(CarverConfiguration config, BlockState state) {
        if (state.is(Blocks.AIR)) {
            return config.debugSettings.getAirState();
        } else if (state.is(Blocks.WATER)) {
            BlockState blockState = config.debugSettings.getWaterState();
            return blockState.hasProperty(BlockStateProperties.WATERLOGGED) ? blockState.setValue(BlockStateProperties.WATERLOGGED, true) : blockState;
        } else {
            return state.is(Blocks.LAVA) ? config.debugSettings.getLavaState() : state;
        }
    }

    /**
     * Carves the given chunk with caves that originate from the given {@code chunkPos}.
     * This method is invoked 289 times in order to generate each chunk (once for every position in an 8 chunk radius, or 17x17 chunk area, centered around the target chunk).
     * 
     * @see net.minecraft.world.level.chunk.ChunkGenerator#applyCarvers
     * 
     * @param chunk The chunk to be carved
     * @param chunkPos The chunk position this carver is being called from
     */
    public abstract boolean carve(
        CarvingContext context,
        C config,
        ChunkAccess chunk,
        Function<BlockPos, Biome> biomeAccessor,
        Random random,
        Aquifer aquifer,
        ChunkPos chunkPos,
        BitSet carvingMask
    );

    public abstract boolean isStartChunk(C config, Random random);

    protected boolean canReplaceBlock(BlockState state) {
        return this.replaceableBlocks.contains(state.getBlock());
    }

    protected boolean canReplaceBlock(BlockState state, BlockState aboveState) {
        return this.canReplaceBlock(state) || (state.is(Blocks.SAND) || state.is(Blocks.GRAVEL)) && !aboveState.getFluidState().is(FluidTags.WATER);
    }

    protected boolean hasDisallowedLiquid(ChunkAccess chunk, int minX, int maxX, int minY, int maxY, int minZ, int maxZ) {
        ChunkPos chunkPos = chunk.getPos();
        int i = chunkPos.getMinBlockX();
        int j = chunkPos.getMinBlockZ();
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

        for (int k = minX; k <= maxX; k++) {
            for (int l = minZ; l <= maxZ; l++) {
                for (int m = minY - 1; m <= maxY + 1; m++) {
                    mutableBlockPos.set(i + k, m, j + l);
                    if (this.liquids.contains(chunk.getFluidState(mutableBlockPos).getType())) {
                        return true;
                    }

                    if (m != maxY + 1 && !isEdge(k, l, minX, maxX, minZ, maxZ)) {
                        m = maxY;
                    }
                }
            }
        }

        return false;
    }

    private static boolean isEdge(int x, int z, int minX, int maxX, int minZ, int maxZ) {
        return x == minX || x == maxX || z == minZ || z == maxZ;
    }

    protected static boolean canReach(ChunkPos chunkPos, double x, double z, int branchIndex, int branchCount, float width) {
        double d = chunkPos.getMiddleBlockX();
        double e = chunkPos.getMiddleBlockZ();
        double f = x - d;
        double g = z - e;
        double h = branchCount - branchIndex;
        double i = width + 2.0F + 16.0F;
        return f * f + g * g - h * h <= i * i;
    }

    private static boolean isDebugEnabled(CarverConfiguration config) {
        return config.debugSettings.isDebugMode();
    }

    /**
     * Used to define certain positions to skip or ignore when carving.
     */
    public interface CarveSkipChecker {
        boolean shouldSkip(CarvingContext context, double relativeX, double relativeY, double relativeZ, int y);
    }
}

