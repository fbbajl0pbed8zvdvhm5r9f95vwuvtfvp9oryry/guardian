package net.minecraft.world.level.levelgen;

import com.mojang.serialization.Codec;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.resources.RegistryLookupCodec;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureFeatureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.FixedBiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;

public class DebugLevelSource extends ChunkGenerator {
    public static final Codec<DebugLevelSource> CODEC = RegistryLookupCodec.create(Registry.BIOME_REGISTRY)
        .xmap(DebugLevelSource::new, DebugLevelSource::biomes)
        .stable()
        .codec();
    /**
     * A list of all valid block states.
     */
    private static final List<BlockState> ALL_BLOCKS = StreamSupport.stream(Registry.BLOCK.spliterator(), false)
        .flatMap(block -> block.getStateDefinition().getPossibleStates().stream())
        .collect(Collectors.toList());
    private static final int GRID_WIDTH = Mth.ceil(Mth.sqrt(ALL_BLOCKS.size()));
    private static final int GRID_HEIGHT = Mth.ceil((float)ALL_BLOCKS.size() / GRID_WIDTH);
    protected static final BlockState AIR = Blocks.AIR.defaultBlockState();
    protected static final BlockState BARRIER = Blocks.BARRIER.defaultBlockState();
    private final Registry<Biome> biomes;

    public DebugLevelSource(Registry<Biome> biomes) {
        super(new FixedBiomeSource(biomes.getOrThrow(Biomes.PLAINS)), new StructureSettings(false));
        this.biomes = biomes;
    }

    public Registry<Biome> biomes() {
        return this.biomes;
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ChunkGenerator withSeed(long seed) {
        return this;
    }

    /**
     * Generate the SURFACE part of a chunk
     */
    @Override
    public void buildSurfaceAndBedrock(WorldGenRegion level, ChunkAccess chunk) {
    }

    @Override
    public void applyCarvers(long seed, BiomeManager biomeManager, ChunkAccess chunk, GenerationStep.Carving carving) {
    }

    @Override
    public void applyBiomeDecoration(WorldGenRegion region, StructureFeatureManager structureManager) {
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        int i = region.getCenterX();
        int j = region.getCenterZ();

        for (int k = 0; k < 16; k++) {
            for (int l = 0; l < 16; l++) {
                int m = (i << 4) + k;
                int n = (j << 4) + l;
                region.setBlock(mutableBlockPos.set(m, 60, n), BARRIER, 2);
                BlockState blockState = getBlockStateFor(m, n);
                if (blockState != null) {
                    region.setBlock(mutableBlockPos.set(m, 70, n), blockState, 2);
                }
            }
        }
    }

    @Override
    public void fillFromNoise(LevelAccessor levelAccessor, StructureFeatureManager structureFeatureManager, ChunkAccess chunkAccess) {
    }

    @Override
    public int getBaseHeight(int i, int j, Heightmap.Types types) {
        return 0;
    }

    @Override
    public BlockGetter getBaseColumn(int i, int j) {
        return new NoiseColumn(new BlockState[0]);
    }

    public static BlockState getBlockStateFor(int chunkX, int chunkZ) {
        BlockState blockState = AIR;
        if (chunkX > 0 && chunkZ > 0 && chunkX % 2 != 0 && chunkZ % 2 != 0) {
            chunkX /= 2;
            chunkZ /= 2;
            if (chunkX <= GRID_WIDTH && chunkZ <= GRID_HEIGHT) {
                int i = Mth.abs(chunkX * GRID_WIDTH + chunkZ);
                if (i < ALL_BLOCKS.size()) {
                    blockState = ALL_BLOCKS.get(i);
                }
            }
        }

        return blockState;
    }
}

