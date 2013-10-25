package net.minecraft.world.chunk;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.EntityCategory;
import net.minecraft.util.ProgressListener;
import net.minecraft.util.collection.LongObjectStorage;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ClientChunkProvider implements ChunkProvider {
    private static final Logger LOGGER = LogManager.getLogger();
    private Chunk emptyChunk;
    private LongObjectStorage chunkStorage = new LongObjectStorage();
    private List chunks = new ArrayList();
    private World world;

    public ClientChunkProvider(World var1) {
        this.emptyChunk = new EmptyChunk(var1, 0, 0);
        this.world = var1;
    }

    @Override
    public boolean chunkExists(int var1, int var2) {
        return true;
    }

    public void unloadChunk(int var1, int var2) {
        Chunk var3 = this.getChunk(var1, var2);
        if (!var3.isEmpty()) {
            var3.unloadFromWorld();
        }

        this.chunkStorage.remove(ChunkPos.getIdFromCoords(var1, var2));
        this.chunks.remove(var3);
    }

    @Override
    public Chunk getOrGenerateChunk(int var1, int var2) {
        Chunk var3 = new Chunk(this.world, var1, var2);
        this.chunkStorage.set(ChunkPos.getIdFromCoords(var1, var2), var3);
        this.chunks.add(var3);
        var3.loaded = true;
        return var3;
    }

    @Override
    public Chunk getChunk(int var1, int var2) {
        Chunk var3 = (Chunk)this.chunkStorage.get(ChunkPos.getIdFromCoords(var1, var2));
        return var3 == null ? this.emptyChunk : var3;
    }

    @Override
    public boolean saveChunks(boolean var1, ProgressListener var2) {
        return true;
    }

    @Override
    public void flushChunks() {
    }

    @Override
    public boolean tickChunks() {
        long var1 = System.currentTimeMillis();

        for (Chunk var4 : this.chunks) {
            var4.populateBlockEntities(System.currentTimeMillis() - var1 > 5L);
        }

        if (System.currentTimeMillis() - var1 > 100L) {
            LOGGER.info("Warning: Clientside chunk ticking took {} ms", new Object[]{System.currentTimeMillis() - var1});
        }

        return false;
    }

    @Override
    public boolean isSavingEnabled() {
        return false;
    }

    @Override
    public void decorateChunk(ChunkProvider var1, int var2, int var3) {
    }

    @Override
    public String getChunkProviderName() {
        return "MultiplayerChunkCache: " + this.chunkStorage.getUsedEntriesCount() + ", " + this.chunks.size();
    }

    @Override
    public List method_3865(EntityCategory var1, int var2, int var3, int var4) {
        return null;
    }

    @Override
    public Vec3i getFeatureLocation(World var1, String var2, int var3, int var4, int var5) {
        return null;
    }

    @Override
    public int getLoadedChunksCount() {
        return this.chunks.size();
    }

    @Override
    public void method_4702(int var1, int var2) {
    }
}

