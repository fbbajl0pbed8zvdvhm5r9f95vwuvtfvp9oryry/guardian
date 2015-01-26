package net.minecraft.client.world.chunk;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.util.Long2ObjectHashMap;
import net.minecraft.util.ProgressListener;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkSource;
import net.minecraft.world.chunk.EmptyChunk;
import net.minecraft.world.chunk.WorldChunk;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ClientChunkCache implements ChunkSource {
    private static final Logger LOGGER = LogManager.getLogger();
    private WorldChunk empty;
    private Long2ObjectHashMap<WorldChunk> chunksByPos = new Long2ObjectHashMap<>();
    private List<WorldChunk> chunks = Lists.newArrayList();
    private World world;

    public ClientChunkCache(World world) {
        this.empty = new EmptyChunk(world, 0, 0);
        this.world = world;
    }

    @Override
    public boolean hasChunk(int i, int j) {
        return true;
    }

    public void unloadChunk(int i, int j) {
        WorldChunk worldChunk = this.getChunk(i, j);
        if (!worldChunk.isEmpty()) {
            worldChunk.unload();
        }

        this.chunksByPos.remove(ChunkPos.toLong(i, j));
        this.chunks.remove(worldChunk);
    }

    public WorldChunk loadChunk(int i, int j) {
        WorldChunk worldChunk = new WorldChunk(this.world, i, j);
        this.chunksByPos.put(ChunkPos.toLong(i, j), worldChunk);
        this.chunks.add(worldChunk);
        worldChunk.setLoaded(true);
        return worldChunk;
    }

    @Override
    public WorldChunk getChunk(int i, int j) {
        WorldChunk worldChunk = this.chunksByPos.get(ChunkPos.toLong(i, j));
        return worldChunk == null ? this.empty : worldChunk;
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
        long l = System.currentTimeMillis();

        for (WorldChunk worldChunk : this.chunks) {
            worldChunk.tick(System.currentTimeMillis() - l > 5L);
        }

        if (System.currentTimeMillis() - l > 100L) {
            LOGGER.info("Warning: Clientside chunk ticking took {} ms", new Object[]{System.currentTimeMillis() - l});
        }

        return false;
    }

    @Override
    public boolean shouldSave() {
        return false;
    }

    @Override
    public void populateChunk(ChunkSource chunkSource, int i, int j) {
    }

    @Override
    public boolean populateChunkAfterTerrain(ChunkSource chunkSource, WorldChunk worldChunk, int i, int j) {
        return false;
    }

    @Override
    public String getDebugInfo() {
        return "MultiplayerChunkCache: " + this.chunksByPos.size() + ", " + this.chunks.size();
    }

    @Override
    public List<Biome.SpawnEntry> getSpawnEntries(MobCategory mobCategory, BlockPos blockPos) {
        return null;
    }

    @Override
    public BlockPos findNearestStructure(World world, String string, BlockPos blockPos) {
        return null;
    }

    @Override
    public int size() {
        return this.chunks.size();
    }

    @Override
    public void placeStructures(WorldChunk worldChunk, int i, int j) {
    }

    @Override
    public WorldChunk getChunk(BlockPos blockPos) {
        return this.getChunk(blockPos.getX() >> 4, blockPos.getZ() >> 4);
    }
}

