package net.minecraft.world.chunk;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.entity.EntityCategory;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ProgressListener;
import net.minecraft.util.collection.LongObjectStorage;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;
import net.minecraft.world.level.storage.WorldSaveException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServerChunkProvider implements ChunkProvider {
    private static final Logger LOGGER = LogManager.getLogger();
    private Set chunksToUnload = Collections.newSetFromMap(new ConcurrentHashMap());
    private Chunk empty;
    private ChunkProvider chunkGenerator;
    private ChunkStorage chunkWriter;
    public boolean canGenerateChunks = true;
    private LongObjectStorage chunkStorage = new LongObjectStorage();
    private List chunks = new ArrayList();
    private ServerWorld world;

    public ServerChunkProvider(ServerWorld var1, ChunkStorage var2, ChunkProvider var3) {
        this.empty = new EmptyChunk(var1, 0, 0);
        this.world = var1;
        this.chunkWriter = var2;
        this.chunkGenerator = var3;
    }

    @Override
    public boolean chunkExists(int var1, int var2) {
        return this.chunkStorage.contains(ChunkPos.getIdFromCoords(var1, var2));
    }

    public List getChunks() {
        return this.chunks;
    }

    public void scheduleUnload(int var1, int var2) {
        if (this.world.dimension.containsWorldSpawn()) {
            BlockPos var3 = this.world.getWorldSpawnPos();
            int var4 = var1 * 16 + 8 - var3.x;
            int var5 = var2 * 16 + 8 - var3.z;
            short var6 = 128;
            if (var4 < -var6 || var4 > var6 || var5 < -var6 || var5 > var6) {
                this.chunksToUnload.add(ChunkPos.getIdFromCoords(var1, var2));
            }
        } else {
            this.chunksToUnload.add(ChunkPos.getIdFromCoords(var1, var2));
        }
    }

    public void unloadAll() {
        for (Chunk var2 : this.chunks) {
            this.scheduleUnload(var2.chunkX, var2.chunkZ);
        }
    }

    @Override
    public Chunk getOrGenerateChunk(int var1, int var2) {
        long var3 = ChunkPos.getIdFromCoords(var1, var2);
        this.chunksToUnload.remove(var3);
        Chunk var5 = (Chunk)this.chunkStorage.get(var3);
        if (var5 == null) {
            var5 = this.loadChunk(var1, var2);
            if (var5 == null) {
                if (this.chunkGenerator == null) {
                    var5 = this.empty;
                } else {
                    try {
                        var5 = this.chunkGenerator.getChunk(var1, var2);
                    } catch (Throwable var9) {
                        CrashReport var7 = CrashReport.create(var9, "Exception generating new chunk");
                        CrashReportSection var8 = var7.addElement("Chunk to be generated");
                        var8.add("Location", String.format("%d,%d", var1, var2));
                        var8.add("Position hash", var3);
                        var8.add("Generator", this.chunkGenerator.getChunkProviderName());
                        throw new CrashException(var7);
                    }
                }
            }

            this.chunkStorage.set(var3, var5);
            this.chunks.add(var5);
            var5.loadToWorld();
            var5.decorateChunk(this, this, var1, var2);
        }

        return var5;
    }

    @Override
    public Chunk getChunk(int var1, int var2) {
        Chunk var3 = (Chunk)this.chunkStorage.get(ChunkPos.getIdFromCoords(var1, var2));
        if (var3 == null) {
            return !this.world.field_4523 && !this.canGenerateChunks ? this.empty : this.getOrGenerateChunk(var1, var2);
        } else {
            return var3;
        }
    }

    private Chunk loadChunk(int var1, int var2) {
        if (this.chunkWriter == null) {
            return null;
        }

        try {
            Chunk var3 = this.chunkWriter.loadChunk(this.world, var1, var2);
            if (var3 != null) {
                var3.lastSaveTime = this.world.getLastUpdateTime();
                if (this.chunkGenerator != null) {
                    this.chunkGenerator.method_4702(var1, var2);
                }
            }

            return var3;
        } catch (Exception var4) {
            LOGGER.error("Couldn't load chunk", var4);
            return null;
        }
    }

    private void saveEntities(Chunk var1) {
        if (this.chunkWriter != null) {
            try {
                this.chunkWriter.writeEntities(this.world, var1);
            } catch (Exception var3) {
                LOGGER.error("Couldn't save entities", var3);
            }
        }
    }

    private void saveChunk(Chunk var1) {
        if (this.chunkWriter != null) {
            try {
                var1.lastSaveTime = this.world.getLastUpdateTime();
                this.chunkWriter.writeChunk(this.world, var1);
            } catch (IOException var3) {
                LOGGER.error("Couldn't save chunk", var3);
            } catch (WorldSaveException var4) {
                LOGGER.error("Couldn't save chunk; already in use by another instance of Minecraft?", var4);
            }
        }
    }

    @Override
    public void decorateChunk(ChunkProvider var1, int var2, int var3) {
        Chunk var4 = this.getChunk(var2, var3);
        if (!var4.terrainPopulated) {
            var4.populate();
            if (this.chunkGenerator != null) {
                this.chunkGenerator.decorateChunk(var1, var2, var3);
                var4.setModified();
            }
        }
    }

    @Override
    public boolean saveChunks(boolean var1, ProgressListener var2) {
        int var3 = 0;
        ArrayList var4 = Lists.newArrayList(this.chunks);

        for (int var5 = 0; var5 < var4.size(); var5++) {
            Chunk var6 = (Chunk)var4.get(var5);
            if (var1) {
                this.saveEntities(var6);
            }

            if (var6.shouldSave(var1)) {
                this.saveChunk(var6);
                var6.modified = false;
                if (++var3 == 24 && !var1) {
                    return false;
                }
            }
        }

        return true;
    }

    @Override
    public void flushChunks() {
        if (this.chunkWriter != null) {
            this.chunkWriter.save();
        }
    }

    @Override
    public boolean tickChunks() {
        if (!this.world.savingDisabled) {
            for (int var1 = 0; var1 < 100; var1++) {
                if (!this.chunksToUnload.isEmpty()) {
                    Long var2 = (Long)this.chunksToUnload.iterator().next();
                    Chunk var3 = (Chunk)this.chunkStorage.get(var2);
                    if (var3 != null) {
                        var3.unloadFromWorld();
                        this.saveChunk(var3);
                        this.saveEntities(var3);
                        this.chunks.remove(var3);
                    }

                    this.chunksToUnload.remove(var2);
                    this.chunkStorage.remove(var2);
                }
            }

            if (this.chunkWriter != null) {
                this.chunkWriter.method_3950();
            }
        }

        return this.chunkGenerator.tickChunks();
    }

    @Override
    public boolean isSavingEnabled() {
        return !this.world.savingDisabled;
    }

    @Override
    public String getChunkProviderName() {
        return "ServerChunkCache: " + this.chunkStorage.getUsedEntriesCount() + " Drop: " + this.chunksToUnload.size();
    }

    @Override
    public List method_3865(EntityCategory var1, int var2, int var3, int var4) {
        return this.chunkGenerator.method_3865(var1, var2, var3, var4);
    }

    @Override
    public Vec3i getFeatureLocation(World var1, String var2, int var3, int var4, int var5) {
        return this.chunkGenerator.getFeatureLocation(var1, var2, var3, var4, var5);
    }

    @Override
    public int getLoadedChunksCount() {
        return this.chunkStorage.getUsedEntriesCount();
    }

    @Override
    public void method_4702(int var1, int var2) {
    }
}

