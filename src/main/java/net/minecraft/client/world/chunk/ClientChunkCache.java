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
import net.minecraft.world.chunk.ChunkSource;
import net.minecraft.world.chunk.EmptyChunk;
import net.minecraft.world.chunk.WorldChunk;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ClientChunkCache implements ChunkSource {
    private static final Logger LOGGER = LogManager.getLogger();
    private WorldChunk empty;
    private Long2ObjectHashMap chunksByPos = new Long2ObjectHashMap();
    private List chunks = Lists.newArrayList();
    private World world;

    public ClientChunkCache(World var1) {
        this.empty = new EmptyChunk(var1, 0, 0);
        this.world = var1;
    }

    @Override
    public boolean hasChunk(int var1, int var2) {
        return true;
    }

    public void unloadChunk(int var1, int var2) {
        WorldChunk var3 = this.getChunk(var1, var2);
        if (!var3.isEmpty()) {
            var3.unload();
        }

        this.chunksByPos.remove(ChunkPos.toLong(var1, var2));
        this.chunks.remove(var3);
    }

    @Override
    public WorldChunk loadChunk(int var1, int var2) {
        WorldChunk var3 = new WorldChunk(this.world, var1, var2);
        this.chunksByPos.put(ChunkPos.toLong(var1, var2), var3);
        this.chunks.add(var3);
        var3.setLoaded(true);
        return var3;
    }

    @Override
    public WorldChunk getChunk(int var1, int var2) {
        WorldChunk var3 = (WorldChunk)this.chunksByPos.get(ChunkPos.toLong(var1, var2));
        return var3 == null ? this.empty : var3;
    }

    @Override
    public boolean save(boolean var1, ProgressListener var2) {
        return true;
    }

    @Override
    public void flush() {
    }

    @Override
    public boolean tick() {
        long var1 = System.currentTimeMillis();

        for (WorldChunk var4 : this.chunks) {
            var4.tick(System.currentTimeMillis() - var1 > 5L);
        }

        if (System.currentTimeMillis() - var1 > 100L) {
            LOGGER.info("Warning: Clientside chunk ticking took {} ms", new Object[]{System.currentTimeMillis() - var1});
        }

        return false;
    }

    @Override
    public boolean shouldSave() {
        return false;
    }

    @Override
    public void populateChunk(ChunkSource var1, int var2, int var3) {
    }

    @Override
    public boolean populateChunkAfterTerrain(ChunkSource var1, WorldChunk var2, int var3, int var4) {
        return false;
    }

    @Override
    public String getDebugInfo() {
        return "MultiplayerChunkCache: " + this.chunksByPos.size() + ", " + this.chunks.size();
    }

    @Override
    public List getSpawnEntries(MobCategory var1, BlockPos var2) {
        return null;
    }

    @Override
    public BlockPos findNearestStructure(World var1, String var2, BlockPos var3) {
        return null;
    }

    @Override
    public int size() {
        return this.chunks.size();
    }

    @Override
    public void placeStructures(WorldChunk var1, int var2, int var3) {
    }

    @Override
    public WorldChunk getChunk(BlockPos var1) {
        return this.getChunk(var1.getX() >> 4, var1.getZ() >> 4);
    }
}

