package net.minecraft.world.chunk;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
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

public class ServerChunkProvider implements ChunkProvider {
    private Set chunksToUnload = new HashSet();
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
            var5 = this.method_2129(var1, var2);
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
            if (var5 != null) {
                var5.loadToWorld();
            }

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

    private Chunk method_2129(int var1, int var2) {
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
            var4.printStackTrace();
            return null;
        }
    }

    private void method_2126(Chunk var1) {
        if (this.chunkWriter != null) {
            try {
                this.chunkWriter.writeEntities(this.world, var1);
            } catch (Exception var3) {
                var3.printStackTrace();
            }
        }
    }

    private void method_2128(Chunk var1) {
        if (this.chunkWriter != null) {
            try {
                var1.lastSaveTime = this.world.getLastUpdateTime();
                this.chunkWriter.writeChunk(this.world, var1);
            } catch (IOException var3) {
                var3.printStackTrace();
            } catch (WorldSaveException var4) {
                var4.printStackTrace();
            }
        }
    }

    @Override
    public void decorateChunk(ChunkProvider var1, int var2, int var3) {
        Chunk var4 = this.getChunk(var2, var3);
        if (!var4.terrainPopulated) {
            var4.terrainPopulated = true;
            if (this.chunkGenerator != null) {
                this.chunkGenerator.decorateChunk(var1, var2, var3);
                var4.setModified();
            }
        }
    }

    @Override
    public boolean saveChunks(boolean var1, ProgressListener var2) {
        int var3 = 0;

        for (int var4 = 0; var4 < this.chunks.size(); var4++) {
            Chunk var5 = (Chunk)this.chunks.get(var4);
            if (var1) {
                this.method_2126(var5);
            }

            if (var5.shouldSave(var1)) {
                this.method_2128(var5);
                var5.modified = false;
                if (++var3 == 24 && !var1) {
                    return false;
                }
            }
        }

        if (var1) {
            if (this.chunkWriter == null) {
                return true;
            }

            this.chunkWriter.save();
        }

        return true;
    }

    @Override
    public boolean tickChunks() {
        if (!this.world.savingDisabled) {
            for (int var1 = 0; var1 < 100; var1++) {
                if (!this.chunksToUnload.isEmpty()) {
                    Long var2 = (Long)this.chunksToUnload.iterator().next();
                    Chunk var3 = (Chunk)this.chunkStorage.get(var2);
                    var3.unloadFromWorld();
                    this.method_2128(var3);
                    this.method_2126(var3);
                    this.chunksToUnload.remove(var2);
                    this.chunkStorage.remove(var2);
                    this.chunks.remove(var3);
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

