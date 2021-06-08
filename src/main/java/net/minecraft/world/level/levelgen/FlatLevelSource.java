package net.minecraft.world.level.levelgen;

import com.mojang.serialization.Codec;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureFeatureManager;
import net.minecraft.world.level.biome.FixedBiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;

public class FlatLevelSource extends ChunkGenerator {
    public static final Codec<FlatLevelSource> CODEC = FlatLevelGeneratorSettings.CODEC
        .fieldOf("settings")
        .xmap(FlatLevelSource::new, FlatLevelSource::settings)
        .codec();
    private final FlatLevelGeneratorSettings settings;

    public FlatLevelSource(FlatLevelGeneratorSettings settings) {
        super(new FixedBiomeSource(settings.getBiomeFromSettings()), new FixedBiomeSource(settings.getBiome()), settings.structureSettings(), 0L);
        this.settings = settings;
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    @Override
    public ChunkGenerator withSeed(long seed) {
        return this;
    }

    public FlatLevelGeneratorSettings settings() {
        return this.settings;
    }

    /**
     * Generate the SURFACE part of a chunk
     */
    @Override
    public void buildSurfaceAndBedrock(WorldGenRegion level, ChunkAccess chunk) {
    }

    @Override
    public int getSpawnHeight(LevelHeightAccessor level) {
        return level.getMinBuildHeight() + Math.min(level.getHeight(), this.settings.getLayers().size());
    }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Executor executor, StructureFeatureManager structureManager, ChunkAccess chunk) {
        List<BlockState> list = this.settings.getLayers();
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        Heightmap heightmap = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
        Heightmap heightmap2 = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);

        for (int i = 0; i < Math.min(chunk.getHeight(), list.size()); i++) {
            BlockState blockState = list.get(i);
            if (blockState != null) {
                int j = chunk.getMinBuildHeight() + i;

                for (int k = 0; k < 16; k++) {
                    for (int l = 0; l < 16; l++) {
                        chunk.setBlockState(mutableBlockPos.set(k, j, l), blockState, false);
                        heightmap.update(k, j, l, blockState);
                        heightmap2.update(k, j, l, blockState);
                    }
                }
            }
        }

        return CompletableFuture.completedFuture(chunk);
    }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types heightmap, LevelHeightAccessor level) {
        List<BlockState> list = this.settings.getLayers();

        for (int i = Math.min(list.size(), level.getMaxBuildHeight()) - 1; i >= 0; i--) {
            BlockState blockState = list.get(i);
            if (blockState != null && heightmap.isOpaque().test(blockState)) {
                return level.getMinBuildHeight() + i + 1;
            }
        }

        return level.getMinBuildHeight();
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor level) {
        return new NoiseColumn(
            level.getMinBuildHeight(),
            this.settings
                .getLayers()
                .stream()
                .limit(level.getHeight())
                .map(blockState -> blockState == null ? Blocks.AIR.defaultBlockState() : blockState)
                .toArray(BlockState[]::new)
        );
    }
}

