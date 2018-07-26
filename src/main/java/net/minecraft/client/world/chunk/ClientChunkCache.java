package net.minecraft.client.world.chunk;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.function.BooleanSupplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Utils;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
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
        WorldChunk worldChunk = this.chunks.remove(ChunkPos.toLong(i, j));
        if (worldChunk != null) {
            worldChunk.unload();
        }
    }

    @Nullable
    @Override
    public WorldChunk getChunk(int i, int j, boolean bl, boolean bl2) {
        WorldChunk worldChunk = this.chunks.get(ChunkPos.toLong(i, j));
        return bl2 && worldChunk == null ? this.empty : worldChunk;
    }

    public WorldChunk replaceChunk(int i, int j, PacketByteBuf packetByteBuf, int k, boolean bl) {
        synchronized (this.chunks) {
            long l = ChunkPos.toLong(i, j);
            WorldChunk worldChunk = this.chunks.computeIfAbsent(l, long_ -> new WorldChunk(this.world, i, j, new Biome[256]));
            worldChunk.update(packetByteBuf, k, bl);
            worldChunk.setLoaded(true);
            return worldChunk;
        }
    }

    @Override
    public boolean tick(BooleanSupplier booleanSupplier) {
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
}

