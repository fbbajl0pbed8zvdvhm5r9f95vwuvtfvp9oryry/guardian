package net.minecraft.world.gen.chunk;

import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.BlockStateStorage;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.chunk.WorldChunk;

public class DebugChunkGenerator implements ChunkGenerator {
    private static final List<BlockState> BLOCK_STATES = Lists.newArrayList();
    private static final int GRID_LENGTH;
    private static final int GRID_WIDTH;
    protected static final BlockState AIR = Blocks.AIR.defaultState();
    protected static final BlockState BARRIER = Blocks.BARRIER.defaultState();
    private final World world;

    public DebugChunkGenerator(World world) {
        this.world = world;
    }

    @Override
    public WorldChunk generateChunk(int i, int j) {
        BlockStateStorage blockStateStorage = new BlockStateStorage();

        for (int k = 0; k < 16; k++) {
            for (int l = 0; l < 16; l++) {
                int m = i * 16 + k;
                int n = j * 16 + l;
                blockStateStorage.set(k, 60, l, BARRIER);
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
            bs[o] = (byte)Biome.getId(biomes[o]);
        }

        worldChunk.populateHeightMap();
        return worldChunk;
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
    public void populateChunk(int i, int j) {
    }

    @Override
    public boolean populateChunkAfterTerrain(WorldChunk worldChunk, int i, int j) {
        return false;
    }

    @Override
    public List<Biome.SpawnEntry> getSpawnEntries(MobCategory mobCategory, BlockPos blockPos) {
        Biome biome = this.world.getBiome(blockPos);
        return biome.getSpawnEntries(mobCategory);
    }

    @Nullable
    @Override
    public BlockPos findNearestStructure(World world, String string, BlockPos blockPos, boolean bl) {
        return null;
    }

    @Override
    public boolean isInsideStructure(World world, String string, BlockPos blockPos) {
        return false;
    }

    @Override
    public void placeStructures(WorldChunk worldChunk, int i, int j) {
    }

    static {
        for (Block block : Block.REGISTRY) {
            BLOCK_STATES.addAll(block.stateDefinition().all());
        }

        GRID_LENGTH = MathHelper.ceil(MathHelper.sqrt(BLOCK_STATES.size()));
        GRID_WIDTH = MathHelper.ceil((float)BLOCK_STATES.size() / GRID_LENGTH);
    }
}

