package net.minecraft.world.gen.chunk;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.WorldGenRegion;
import net.minecraft.world.gen.chunk.settings.DebugGeneratorSettings;

public class DebugChunkGenerator extends AbstractChunkGenerator<DebugGeneratorSettings> {
    private static final List<BlockState> BLOCK_STATES = StreamSupport.stream(Block.REGISTRY.spliterator(), false)
        .flatMap(block -> block.stateDefinition().all().stream())
        .collect(Collectors.toList());
    private static final int GRID_LENGTH = MathHelper.ceil(MathHelper.sqrt(BLOCK_STATES.size()));
    private static final int GRID_WIDTH = MathHelper.ceil((float)BLOCK_STATES.size() / GRID_LENGTH);
    protected static final BlockState AIR = Blocks.AIR.defaultState();
    protected static final BlockState BARRIER = Blocks.BARRIER.defaultState();
    private final DebugGeneratorSettings settings;

    public DebugChunkGenerator(World world, BiomeSource biomeSource, DebugGeneratorSettings debugGeneratorSettings) {
        super(world, biomeSource);
        this.settings = debugGeneratorSettings;
    }

    @Override
    public void generate(ChunkAccess chunkAccess) {
        ChunkPos chunkPos = chunkAccess.getPos();
        int i = chunkPos.x;
        int j = chunkPos.z;
        Biome[] biomes = this.biomeSource.getBiomes(i * 16, j * 16, 16, 16);
        chunkAccess.setBiomes(biomes);
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int k = 0; k < 16; k++) {
            for (int l = 0; l < 16; l++) {
                int m = i * 16 + k;
                int n = j * 16 + l;
                chunkAccess.setBlockState(mutable.set(k, 60, l), BARRIER);
                BlockState blockState = getBlockState(m, n);
                if (blockState != null) {
                    chunkAccess.setBlockState(mutable.set(k, 70, l), blockState);
                }
            }
        }

        chunkAccess.addHeightMaps(HeightMap.Type.LIQUID, HeightMap.Type.SOLID);
        chunkAccess.setStatus(ChunkStatus.BASE);
    }

    @Override
    public void carve(WorldGenRegion worldGenRegion) {
    }

    public DebugGeneratorSettings getSettings() {
        return this.settings;
    }

    @Override
    public void decorate(WorldGenRegion worldGenRegion) {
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
}

