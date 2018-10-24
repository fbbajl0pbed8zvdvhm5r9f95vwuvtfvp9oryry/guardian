package net.minecraft.client.world.chunk;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.function.BooleanSupplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.unmapped.C_04050123;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.chunk.ChunkSource;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.EmptyChunk;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.WorldChunkSection;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ClientChunkCache extends ChunkSource {
    private static final Logger LOGGER = LogManager.getLogger();
    private final WorldChunk empty;
    private final C_04050123 f_07270262;
    private final Long2ObjectMap<WorldChunk> chunks = Long2ObjectMaps.synchronize(new Long2ObjectOpenHashMap<WorldChunk>(8192) {
        @Override
        protected void rehash(int i) {
            if (i > this.key.length) {
                super.rehash(i);
            }
        }
    });

    public ClientChunkCache(World world) {
        this.empty = new EmptyChunk(world, 0, 0);
        this.f_07270262 = new C_04050123(this, world.getDimension().hasSkyLight());
    }

    @Override
    public C_04050123 m_42492483() {
        return this.f_07270262;
    }

    public void unloadChunk(int i, int j) {
        WorldChunk worldChunk = this.chunks.remove(ChunkPos.toLong(i, j));
        if (worldChunk != null) {
            worldChunk.unload();
        }
    }

    @Nullable
    public WorldChunk getChunk(int i, int j, ChunkStatus chunkStatus, boolean bl) {
        WorldChunk worldChunk = this.chunks.get(ChunkPos.toLong(i, j));
        return bl && worldChunk == null ? this.empty : worldChunk;
    }

    public void replaceChunk(World world, int i, int j, PacketByteBuf packetByteBuf, int k, boolean bl) {
        long l = ChunkPos.toLong(i, j);
        WorldChunk worldChunk;
        synchronized (this.chunks) {
            worldChunk = this.chunks.computeIfAbsent(l, lx -> new WorldChunk(world, i, j, new Biome[256]));
            worldChunk.update(packetByteBuf, k, bl);
            worldChunk.setLoaded(true);
        }

        WorldChunkSection[] worldChunkSections = worldChunk.getSections();
        C_04050123 c_04050123 = this.m_42492483();

        for (int m = 0; m < worldChunkSections.length; m++) {
            WorldChunkSection worldChunkSection = worldChunkSections[m];
            c_04050123.m_45169760(i, m, j, worldChunkSection == WorldChunk.EMPTY || worldChunkSection.isEmpty());
        }
    }

    @Override
    public void tick(BooleanSupplier booleanSupplier) {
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
    public void m_52243058(LightType lightType, int i, int j, int k) {
        Minecraft.getInstance().worldRenderer.notifyRegionChanged(i << 4, j << 4, k << 4, (i << 4) + 15, (j << 4) + 15, (k << 4) + 15);
    }
}

