package net.minecraft.client.world.chunk;

import com.google.common.base.MoreObjects;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Utils;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.chunk.ChunkSource;
import net.minecraft.world.chunk.EmptyChunk;
import net.minecraft.world.chunk.WorldChunk;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ClientChunkCache implements ChunkSource {
    private static final Logger LOGGER = LogManager.getLogger();
    private final WorldChunk empty;
    private final Long2ObjectMap<WorldChunk> chunks = Long2ObjectMaps.synchronize(new Long2ObjectOpenHashMap<WorldChunk>(8192) {
        @Override
        protected void rehash(int i) {
            if (i > this.key.length) {
                super.rehash(i);
            }
        }
    });
    private final World world;

    public ClientChunkCache(World world) {
        this.empty = new EmptyChunk(world, 0, 0);
        this.world = world;
    }

    public void unloadChunk(int i, int j) {
        WorldChunk worldChunk = this.getChunk(i, j);
        if (!worldChunk.isEmpty()) {
            worldChunk.unload();
        }

        this.chunks.remove(ChunkPos.toLong(i, j));
    }

    @Nullable
    @Override
    public WorldChunk getLoadedChunk(int i, int j) {
        return this.chunks.get(ChunkPos.toLong(i, j));
    }

    public WorldChunk loadChunk(int i, int j) {
        WorldChunk worldChunk = new WorldChunk(this.world, i, j, new Biome[256]);
        this.chunks.put(ChunkPos.toLong(i, j), worldChunk);
        worldChunk.setLoaded(true);
        return worldChunk;
    }

    @Override
    public WorldChunk getChunk(int i, int j) {
        return MoreObjects.firstNonNull(this.getLoadedChunk(i, j), this.empty);
    }

    @Override
    public ChunkAccess getChunkForWorldGen(int i, int j) {
        ChunkAccess chunkAccess = this.chunks.get(ChunkPos.toLong(i, j));
        return chunkAccess != null ? chunkAccess : this.empty;
    }

    @Override
    public boolean tick() {
        long l = Utils.getTimeMillis();

        for (WorldChunk worldChunk : this.chunks.values()) {
            worldChunk.tick(Utils.getTimeMillis() - l > 5L);
        }

        if (Utils.getTimeMillis() - l > 100L) {
            LOGGER.info("Warning: Clientside chunk ticking took {} ms", Utils.getTimeMillis() - l);
        }

        return false;
    }

    @Override
    public String getDebugInfo() {
        return "MultiplayerChunkCache: " + this.chunks.size() + ", " + this.chunks.size();
    }

    @Override
    public ChunkGenerator<?> getGenerator() {
        return null;
    }

    @Override
    public boolean doesChunkExist(int i, int j) {
        return this.chunks.containsKey(ChunkPos.toLong(i, j));
    }
}

