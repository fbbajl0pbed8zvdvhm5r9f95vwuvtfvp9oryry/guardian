package net.minecraft.world.level.chunk;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.levelgen.Beardifier;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import net.minecraft.world.level.levelgen.blending.Blender;

public class GridChunkGenerator extends ChunkGenerator {
    public static final MapCodec<GridChunkGenerator> CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                BiomeSource.CODEC.fieldOf("biome_source").forGetter(gridChunkGenerator -> gridChunkGenerator.biomeSource),
                NoiseGeneratorSettings.CODEC.fieldOf("settings").forGetter(gridChunkGenerator -> gridChunkGenerator.settings),
                Codec.INT.fieldOf("spacing").forGetter(gridChunkGenerator -> gridChunkGenerator.spacing),
                Codec.INT.fieldOf("width").forGetter(gridChunkGenerator -> gridChunkGenerator.width),
                Codec.INT.fieldOf("y").forGetter(gridChunkGenerator -> gridChunkGenerator.y),
                Codec.BOOL.fieldOf("lines").forGetter(gridChunkGenerator -> gridChunkGenerator.lines)
            )
            .apply(instance, instance.stable(GridChunkGenerator::new))
    );
    private final Holder<NoiseGeneratorSettings> settings;
    private final int spacing;
    private final int width;
    private final int y;
    private final boolean lines;

    public GridChunkGenerator(BiomeSource biomeSource, Holder<NoiseGeneratorSettings> holder, int i, int j, int k, boolean bl) {
        super(biomeSource);
        this.settings = holder;
        this.spacing = i;
        this.width = j;
        this.y = k;
        this.lines = bl;
    }

    @Override
    protected MapCodec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    @Override
    public NoiseGeneratorSettings getNoiseGeneratorSettings() {
        return this.settings.value();
    }

    @Override
    public void applyCarvers(
        WorldGenRegion worldGenRegion, long l, RandomState randomState, BiomeManager biomeManager, StructureManager structureManager, ChunkAccess chunkAccess
    ) {
    }

    @Override
    public void buildSurface(WorldGenRegion worldGenRegion, StructureManager structureManager, RandomState randomState, ChunkAccess chunkAccess) {
        WorldGenerationContext worldGenerationContext = new WorldGenerationContext(this, worldGenRegion);
        this.buildSurface(
            chunkAccess,
            worldGenerationContext,
            randomState,
            structureManager,
            worldGenRegion.getBiomeManager(),
            worldGenRegion.registryAccess().lookupOrThrow(Registries.BIOME),
            Blender.of(worldGenRegion)
        );
    }

    @VisibleForTesting
    public void buildSurface(
        ChunkAccess chunkAccess,
        WorldGenerationContext worldGenerationContext,
        RandomState randomState,
        StructureManager structureManager,
        BiomeManager biomeManager,
        Registry<Biome> registry,
        Blender blender
    ) {
        NoiseChunk noiseChunk = chunkAccess.getOrCreateNoiseChunk(chunkAccessx -> this.createNoiseChunk(chunkAccessx, structureManager, blender, randomState));
        NoiseGeneratorSettings noiseGeneratorSettings = this.settings.value();
        randomState.surfaceSystem()
            .buildSurface(
                randomState,
                biomeManager,
                registry,
                noiseGeneratorSettings.useLegacyRandomSource(),
                worldGenerationContext,
                chunkAccess,
                noiseChunk,
                noiseGeneratorSettings.surfaceRule()
            );
    }

    @Override
    public void spawnOriginalMobs(WorldGenRegion worldGenRegion) {
    }

    @Override
    public int getGenDepth() {
        return 384;
    }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Blender blender, RandomState randomState, StructureManager structureManager, ChunkAccess chunkAccess) {
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        Heightmap heightmap = chunkAccess.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
        Heightmap heightmap2 = chunkAccess.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);
        BlockState blockState = this.settings.value().defaultBlock();

        for (int i = 0; i < 16; i++) {
            for (int j = 0; j < 16; j++) {
                if (this.isSolid(i, j)) {
                    chunkAccess.setBlockState(mutableBlockPos.set(i, this.y, j), blockState);
                    heightmap.update(i, this.y, j, blockState);
                    heightmap2.update(i, this.y, j, blockState);
                }
            }
        }

        return CompletableFuture.completedFuture(chunkAccess);
    }

    private boolean isSolid(int i, int j) {
        boolean bl = i % this.spacing < this.width;
        boolean bl2 = j % this.spacing < this.width;
        return this.lines ? bl || bl2 : bl && bl2;
    }

    private NoiseChunk createNoiseChunk(ChunkAccess chunkAccess, StructureManager structureManager, Blender blender, RandomState randomState) {
        return NoiseChunk.forChunk(
            chunkAccess,
            randomState,
            Beardifier.forStructuresInChunk(structureManager, chunkAccess.getPos()),
            this.settings.value(),
            (i, j, k) -> new Aquifer.FluidStatus(-64, Blocks.AIR.defaultBlockState()),
            blender
        );
    }

    @Override
    public int getSeaLevel() {
        return -63;
    }

    @Override
    public int getMinY() {
        return -64;
    }

    @Override
    public int getBaseHeight(int i, int j, Heightmap.Types types, LevelHeightAccessor levelHeightAccessor, RandomState randomState) {
        return this.isSolid(i, j) ? this.y : this.getMinY();
    }

    @Override
    public NoiseColumn getBaseColumn(int i, int j, LevelHeightAccessor levelHeightAccessor, RandomState randomState) {
        return this.isSolid(i, j) ? this.hitColumn() : this.missColumn();
    }

    private NoiseColumn hitColumn() {
        NoiseColumn noiseColumn = this.missColumn();
        noiseColumn.setBlock(this.y, this.settings.value().defaultBlock());
        return noiseColumn;
    }

    private NoiseColumn missColumn() {
        BlockState[] blockStates = new BlockState[this.getGenDepth()];
        Arrays.fill(blockStates, Blocks.AIR.defaultBlockState());
        return new NoiseColumn(this.getMinY(), blockStates);
    }

    @Override
    public void addDebugScreenInfo(List<String> list, RandomState randomState, BlockPos blockPos) {
    }
}

