package net.minecraft.server.world.chunk;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Long2ObjectHashMap;
import net.minecraft.util.ProgressListener;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkSource;
import net.minecraft.world.chunk.EmptyChunk;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.storage.ChunkStorage;
import net.minecraft.world.storage.exception.SessionLockException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServerChunkCache implements ChunkSource {
    private static final Logger LOGGER = LogManager.getLogger();
    private Set chunksToUnload = Collections.newSetFromMap(new ConcurrentHashMap());
    private WorldChunk empty;
    private ChunkSource generator;
    private ChunkStorage storage;
    public boolean forceLoad = true;
    private Long2ObjectHashMap chunksByPos = new Long2ObjectHashMap();
    private List chunks = Lists.newArrayList();
    private ServerWorld world;

    public ServerChunkCache(ServerWorld var1, ChunkStorage var2, ChunkSource var3) {
        this.empty = new EmptyChunk(var1, 0, 0);
        this.world = var1;
        this.storage = var2;
        this.generator = var3;
    }

    @Override
    public boolean hasChunk(int var1, int var2) {
        return this.chunksByPos.contains(ChunkPos.toLong(var1, var2));
    }

    public List getChunks() {
        return this.chunks;
    }

    public void unloadChunk(int var1, int var2) {
        if (this.world.dimension.hasSpawnPoint()) {
            BlockPos var3 = this.world.getSpawnPoint();
            int var4 = var1 * 16 + 8 - var3.getX();
            int var5 = var2 * 16 + 8 - var3.getZ();
            short var6 = 128;
            if (var4 < -var6 || var4 > var6 || var5 < -var6 || var5 > var6) {
                this.chunksToUnload.add(ChunkPos.toLong(var1, var2));
            }
        } else {
            this.chunksToUnload.add(ChunkPos.toLong(var1, var2));
        }
    }

    public void unloadAllChunks() {
        for (WorldChunk var2 : this.chunks) {
            this.unloadChunk(var2.chunkX, var2.chunkZ);
        }
    }

    @Override
    public WorldChunk loadChunk(int var1, int var2) {
        long var3 = ChunkPos.toLong(var1, var2);
        this.chunksToUnload.remove(var3);
        WorldChunk var5 = (WorldChunk)this.chunksByPos.get(var3);
        if (var5 == null) {
            var5 = this.loadChunkFromStorage(var1, var2);
            if (var5 == null) {
                if (this.generator == null) {
                    var5 = this.empty;
                } else {
                    try {
                        var5 = this.generator.getChunk(var1, var2);
                    } catch (Throwable var9) {
                        CrashReport var7 = CrashReport.of(var9, "Exception generating new chunk");
                        CrashReportCategory var8 = var7.addCategory("Chunk to be generated");
                        var8.add("Location", String.format("%d,%d", var1, var2));
                        var8.add("Position hash", var3);
                        var8.add("Generator", this.generator.getDebugInfo());
                        throw new CrashException(var7);
                    }
                }
            }

            this.chunksByPos.put(var3, var5);
            this.chunks.add(var5);
            var5.load();
            var5.populate(this, this, var1, var2);
        }

        return var5;
    }

    @Override
    public WorldChunk getChunk(int var1, int var2) {
        WorldChunk var3 = (WorldChunk)this.chunksByPos.get(ChunkPos.toLong(var1, var2));
        if (var3 == null) {
            return !this.world.isSearchingSpawnPoint() && !this.forceLoad ? this.empty : this.loadChunk(var1, var2);
        } else {
            return var3;
        }
    }

    private WorldChunk loadChunkFromStorage(int var1, int var2) {
        if (this.storage == null) {
            return null;
        }

        try {
            WorldChunk var3 = this.storage.loadChunk(this.world, var1, var2);
            if (var3 != null) {
                var3.setLastSaveTime(this.world.getTime());
                if (this.generator != null) {
                    this.generator.placeStructures(var3, var1, var2);
                }
            }

            return var3;
        } catch (Exception var4) {
            LOGGER.error("Couldn't load chunk", var4);
            return null;
        }
    }

    private void saveEntities(WorldChunk var1) {
        if (this.storage != null) {
            try {
                this.storage.saveEntities(this.world, var1);
            } catch (Exception var3) {
                LOGGER.error("Couldn't save entities", var3);
            }
        }
    }

    private void saveChunk(WorldChunk var1) {
        if (this.storage != null) {
            try {
                var1.setLastSaveTime(this.world.getTime());
                this.storage.saveChunk(this.world, var1);
            } catch (IOException var3) {
                LOGGER.error("Couldn't save chunk", var3);
            } catch (SessionLockException var4) {
                LOGGER.error("Couldn't save chunk; already in use by another instance of Minecraft?", var4);
            }
        }
    }

    @Override
    public void populateChunk(ChunkSource var1, int var2, int var3) {
        WorldChunk var4 = this.getChunk(var2, var3);
        if (!var4.isTerrainPopulated()) {
            var4.populateLight();
            if (this.generator != null) {
                this.generator.populateChunk(var1, var2, var3);
                var4.markDirty();
            }
        }
    }

    @Override
    public boolean populateChunkAfterTerrain(ChunkSource var1, WorldChunk var2, int var3, int var4) {
        if (this.generator != null && this.generator.populateChunkAfterTerrain(var1, var2, var3, var4)) {
            WorldChunk var5 = this.getChunk(var3, var4);
            var5.markDirty();
            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean save(boolean var1, ProgressListener var2) {
        int var3 = 0;

        for (int var4 = 0; var4 < this.chunks.size(); var4++) {
            WorldChunk var5 = (WorldChunk)this.chunks.get(var4);
            if (var1) {
                this.saveEntities(var5);
            }

            if (var5.shouldSave(var1)) {
                this.saveChunk(var5);
                var5.setDirty(false);
                if (++var3 == 24 && !var1) {
                    return false;
                }
            }
        }

        return true;
    }

    @Override
    public void flush() {
        if (this.storage != null) {
            this.storage.flush();
        }
    }

    @Override
    public boolean tick() {
        if (!this.world.savingDisabled) {
            for (int var1 = 0; var1 < 100; var1++) {
                if (!this.chunksToUnload.isEmpty()) {
                    Long var2 = (Long)this.chunksToUnload.iterator().next();
                    WorldChunk var3 = (WorldChunk)this.chunksByPos.get(var2);
                    if (var3 != null) {
                        var3.unload();
                        this.saveChunk(var3);
                        this.saveEntities(var3);
                        this.chunksByPos.remove(var2);
                        this.chunks.remove(var3);
                    }

                    this.chunksToUnload.remove(var2);
                }
            }

            if (this.storage != null) {
                this.storage.tick();
            }
        }

        return this.generator.tick();
    }

    @Override
    public boolean shouldSave() {
        return !this.world.savingDisabled;
    }

    @Override
    public String getDebugInfo() {
        return "ServerChunkCache: " + this.chunksByPos.size() + " Drop: " + this.chunksToUnload.size();
    }

    @Override
    public List getSpawnEntries(MobCategory var1, BlockPos var2) {
        return this.generator.getSpawnEntries(var1, var2);
    }

    @Override
    public BlockPos findNearestStructure(World var1, String var2, BlockPos var3) {
        return this.generator.findNearestStructure(var1, var2, var3);
    }

    @Override
    public int size() {
        return this.chunksByPos.size();
    }

    @Override
    public void placeStructures(WorldChunk var1, int var2, int var3) {
    }

    @Override
    public WorldChunk getChunk(BlockPos var1) {
        return this.getChunk(var1.getX() >> 4, var1.getZ() >> 4);
    }
}

