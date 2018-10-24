package net.minecraft.world.gen.chunk;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.chunk.ChunkAccess;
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
    }

    @Override
    public void m_64016995(ChunkAccess chunkAccess) {
        chunkAccess.addHeightMaps(HeightMap.Type.WORLD_SURFACE_WORLDGEN, HeightMap.Type.OCEAN_FLOOR_WORLDGEN);
    }

    @Override
    protected void m_77550574(ChunkAccess chunkAccess) {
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
    protected void generate(int i, int j, ChunkAccess chunkAccess) {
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
}

