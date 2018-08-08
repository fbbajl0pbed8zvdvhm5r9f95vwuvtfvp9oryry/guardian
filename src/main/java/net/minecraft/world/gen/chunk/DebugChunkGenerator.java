package net.minecraft.world.gen.chunk;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.WorldGenRegion;
import net.minecraft.world.gen.chunk.settings.DebugGeneratorSettings;

public class DebugChunkGenerator extends AbstractChunkGenerator<DebugGeneratorSettings> {
    private static final List<BlockState> BLOCK_STATES = StreamSupport.stream(Registry.BLOCK.spliterator(), false)
        .flatMap(block -> block.stateDefinition().all().stream())
        .collect(Collectors.toList());
    private static final int GRID_LENGTH = MathHelper.ceil(MathHelper.sqrt(BLOCK_STATES.size()));
    private static final int GRID_WIDTH = MathHelper.ceil((float)BLOCK_STATES.size() / GRID_LENGTH);
    protected static final BlockState AIR = Blocks.AIR.defaultState();
    protected static final BlockState BARRIER = Blocks.BARRIER.defaultState();
    private final DebugGeneratorSettings settings;

    public DebugChunkGenerator(WorldAccess worldAccess, BiomeSource biomeSource, DebugGeneratorSettings debugGeneratorSettings) {
        super(worldAccess, biomeSource);
        this.settings = debugGeneratorSettings;
    }

    @Override
    public void generate(ChunkAccess chunkAccess) {
        ChunkPos chunkPos = chunkAccess.getPos();
        int i = chunkPos.x;
        int j = chunkPos.z;
        Biome[] biomes = this.biomeSource.getBiomes(i * 16, j * 16, 16, 16);
        chunkAccess.setBiomes(biomes);
        chunkAccess.addHeightMaps(HeightMap.Type.WORLD_SURFACE_WORLDGEN, HeightMap.Type.OCEAN_FLOOR_WORLDGEN);
        chunkAccess.setStatus(ChunkStatus.BASE);
    }

    @Override
    public void carve(WorldGenRegion worldGenRegion, GenerationStep.Carving carving) {
    }

    public DebugGeneratorSettings getSettings() {
        return this.settings;
    }

    @Override
    public double[] getSurfaceNoise(int i, int j) {
        return new double[0];
    }

    @Override
    public int getSpawnHeight() {
        return this.world.getSeaLevel() + 1;
    }

    @Override
    public void decorate(WorldGenRegion worldGenRegion) {
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        int i = worldGenRegion.getChunkX();
        int j = worldGenRegion.getChunkZ();

        for (int k = 0; k < 16; k++) {
            for (int l = 0; l < 16; l++) {
                int m = (i << 4) + k;
                int n = (j << 4) + l;
                worldGenRegion.setBlockState(mutable.set(m, 60, n), BARRIER, 2);
                BlockState blockState = getBlockState(m, n);
                if (blockState != null) {
                    worldGenRegion.setBlockState(mutable.set(m, 70, n), blockState, 2);
                }
            }
        }
    }

    @Override
    public void populate(WorldGenRegion worldGenRegion) {
    }

    public static BlockState getBlockState(int i, int j) {
        BlockState blockState = AIR;
        if (i > 0 && j > 0 && i % 2 != 0 && j % 2 != 0) {
            i /= 2;
            j /= 2;
            if (i <= GRID_LENGTH && j <= GRID_WIDTH) {
                int k = MathHelper.abs(i * GRID_LENGTH + j);
                if (k < BLOCK_STATES.size()) {
                    blockState = BLOCK_STATES.get(k);
                }
            }
        }

        return blockState;
    }

    @Override
    public List<Biome.SpawnEntry> getSpawnEntries(MobCategory mobCategory, BlockPos blockPos) {
        Biome biome = this.world.getBiome(blockPos);
        return biome.getSpawnEntries(mobCategory);
    }

    @Override
    public int tickSpawners(World world, boolean bl, boolean bl2) {
        return 0;
    }
}

