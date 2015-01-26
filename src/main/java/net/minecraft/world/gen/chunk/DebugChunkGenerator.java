package net.minecraft.world.gen.chunk;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.util.ProgressListener;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.BlockStateStorage;
import net.minecraft.world.chunk.ChunkSource;
import net.minecraft.world.chunk.WorldChunk;

public class DebugChunkGenerator implements ChunkSource {
    private static final List<BlockState> BLOCK_STATES = Lists.newArrayList();
    private static final int GRID_LENGTH;
    private static final int GRID_WIDTH;
    private final World world;

    public DebugChunkGenerator(World world) {
        this.world = world;
    }

    @Override
    public WorldChunk getChunk(int i, int j) {
        BlockStateStorage blockStateStorage = new BlockStateStorage();

        for (int k = 0; k < 16; k++) {
            for (int l = 0; l < 16; l++) {
                int m = i * 16 + k;
                int n = j * 16 + l;
                blockStateStorage.set(k, 60, l, Blocks.BARRIER.defaultState());
                BlockState blockState = getBlockState(m, n);
                if (blockState != null) {
                    blockStateStorage.set(k, 70, l, blockState);
                }
            }
        }

        WorldChunk worldChunk = new WorldChunk(this.world, blockStateStorage, i, j);
        worldChunk.populateHeightMap();
        Biome[] biomes = this.world.getBiomeSource().getBiomes(null, i * 16, j * 16, 16, 16);
        byte[] bs = worldChunk.getBiomes();

        for (int o = 0; o < bs.length; o++) {
            bs[o] = (byte)biomes[o].id;
        }

        worldChunk.populateHeightMap();
        return worldChunk;
    }

    public static BlockState getBlockState(int i, int j) {
        BlockState blockState = null;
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
    public boolean hasChunk(int i, int j) {
        return true;
    }

    @Override
    public void populateChunk(ChunkSource chunkSource, int i, int j) {
    }

    @Override
    public boolean populateChunkAfterTerrain(ChunkSource chunkSource, WorldChunk worldChunk, int i, int j) {
        return false;
    }

    @Override
    public boolean save(boolean bl, ProgressListener progressListener) {
        return true;
    }

    @Override
    public void flush() {
    }

    @Override
    public boolean tick() {
        return false;
    }

    @Override
    public boolean shouldSave() {
        return true;
    }

    @Override
    public String getDebugInfo() {
        return "DebugLevelSource";
    }

    @Override
    public List<Biome.SpawnEntry> getSpawnEntries(MobCategory mobCategory, BlockPos blockPos) {
        Biome biome = this.world.getBiome(blockPos);
        return biome.getSpawnEntries(mobCategory);
    }

    @Override
    public BlockPos findNearestStructure(World world, String string, BlockPos blockPos) {
        return null;
    }

    @Override
    public int size() {
        return 0;
    }

    @Override
    public void placeStructures(WorldChunk worldChunk, int i, int j) {
    }

    @Override
    public WorldChunk getChunk(BlockPos blockPos) {
        return this.getChunk(blockPos.getX() >> 4, blockPos.getZ() >> 4);
    }

    static {
        for (Block block : Block.REGISTRY) {
            BLOCK_STATES.addAll(block.stateDefinition().all());
        }

        GRID_LENGTH = MathHelper.ceil(MathHelper.sqrt(BLOCK_STATES.size()));
        GRID_WIDTH = MathHelper.ceil((float)BLOCK_STATES.size() / GRID_LENGTH);
    }
}

