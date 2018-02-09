package net.minecraft.server.world.chunk;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.Map;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.chunk.WorldChunk;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ChunkMap extends Long2ObjectOpenHashMap<WorldChunk> {
    private static final Logger LOGGER = LogManager.getLogger();

    public ChunkMap(int i) {
        super(i);
    }

    public WorldChunk put(long l, WorldChunk worldChunk) {
        WorldChunk worldChunk2 = super.put(l, worldChunk);
        ChunkPos chunkPos = new ChunkPos(l);

        for (int i = chunkPos.x - 1; i <= chunkPos.x + 1; i++) {
            for (int j = chunkPos.z - 1; j <= chunkPos.z + 1; j++) {
                if (i != chunkPos.x || j != chunkPos.z) {
                    long m = ChunkPos.toLong(i, j);
                    WorldChunk worldChunk3 = this.get(m);
                    if (worldChunk3 != null) {
                        worldChunk.addToCache();
                        worldChunk3.addToCache();
                    }
                }
            }
        }

        return worldChunk2;
    }

    public WorldChunk put(Long long_, WorldChunk worldChunk) {
        return this.put(long_.longValue(), worldChunk);
    }

    public WorldChunk remove(long l) {
        WorldChunk worldChunk = (WorldChunk)super.remove(l);
        ChunkPos chunkPos = new ChunkPos(l);

        for (int i = chunkPos.x - 1; i <= chunkPos.x + 1; i++) {
            for (int j = chunkPos.z - 1; j <= chunkPos.z + 1; j++) {
                if (i != chunkPos.x || j != chunkPos.z) {
                    WorldChunk worldChunk2 = this.get(ChunkPos.toLong(i, j));
                    if (worldChunk2 != null) {
                        worldChunk2.removeFromCache();
                    }
                }
            }
        }

        return worldChunk;
    }

    public WorldChunk remove(Object object) {
        return this.remove(((Long)object).longValue());
    }

    @Override
    public void putAll(Map<? extends Long, ? extends WorldChunk> map) {
        throw new RuntimeException("Not yet implemented");
    }

    @Override
    public boolean remove(Object object, Object object2) {
        throw new RuntimeException("Not yet implemented");
    }
}

